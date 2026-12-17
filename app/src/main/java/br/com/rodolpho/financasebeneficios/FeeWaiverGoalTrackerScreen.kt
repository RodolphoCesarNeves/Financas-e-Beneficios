package br.com.rodolpho.financasebeneficios

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.rodolpho.financasebeneficios.domain.FeeWaiverGoal
import br.com.rodolpho.financasebeneficios.domain.FeeWaiverGoalCalculator
import br.com.rodolpho.financasebeneficios.domain.FeeWaiverRequirement
import br.com.rodolpho.financasebeneficios.domain.InputNumberParser
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FeeWaiverGoalTrackerScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("fee_waiver_goals", Context.MODE_PRIVATE)
    }
    var goals by remember(context) { mutableStateOf(loadGoals(preferences)) }
    var showAdd by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var achievedInput by remember { mutableStateOf("") }
    var updateError by remember { mutableStateOf<String?>(null) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Metas de isenção de anuidade", style = MaterialTheme.typography.headlineSmall) }
        item {
            Text(
                "Acompanhe gastos ou investimentos exigidos pelo emissor. O progresso é calculado sobre o valor que você informar como realizado.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item { Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar meta") } }
        if (goals.isEmpty()) {
            item { Text("Nenhuma meta cadastrada. Adicione um cartão e informe a regra de isenção.") }
        } else {
            items(goals.indices.toList(), key = { index -> "${goals[index].cardName}-$index" }) { index ->
                val goal = goals[index]
                val progress = FeeWaiverGoalCalculator.calculate(goal)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(goal.cardName, style = MaterialTheme.typography.titleMedium)
                        Text("${goal.requirement.label} • ${goal.period}", style = MaterialTheme.typography.labelMedium)
                        if (goal.dueDate.isNotBlank()) Text("Data limite: ${goal.dueDate}")
                        Text("Realizado: ${currency.format(goal.achievedAmount)} de ${currency.format(goal.targetAmount)}")
                        LinearProgressIndicator(
                            progress = (progress.progressPercent / 100.0).toFloat(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            if (progress.isAchieved) "Meta atingida" else "Faltam ${currency.format(progress.remainingAmount)} • ${"%.1f".format(Locale("pt", "BR"), progress.progressPercent)}%"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                editingIndex = index
                                achievedInput = goal.achievedAmount.toString()
                                updateError = null
                            }) { Text("Atualizar realizado") }
                            TextButton(onClick = {
                                goals = goals.filterIndexed { itemIndex, _ -> itemIndex != index }
                                saveGoals(preferences, goals)
                            }) { Text("Excluir") }
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Atenção: cadastre a regra conforme o contrato do emissor. Esta tela não consulta automaticamente faturas ou saldos de investimento e não confirma a concessão da isenção.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    if (showAdd) {
        var cardName by remember { mutableStateOf("") }
        var requirement by remember { mutableStateOf(FeeWaiverRequirement.SPENDING) }
        var target by remember { mutableStateOf("") }
        var achieved by remember { mutableStateOf("0") }
        var period by remember { mutableStateOf("Mensal") }
        var dueDate by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova meta de isenção") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cardName, { cardName = it }, label = { Text("Cartão / emissor") }, modifier = Modifier.fillMaxWidth())
                    Text("Critério")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeeWaiverRequirement.values().forEach { option ->
                            TextButton(onClick = { requirement = option }) {
                                Text(if (requirement == option) "✓ ${option.label}" else option.label)
                            }
                        }
                    }
                    OutlinedTextField(target, { target = it }, label = { Text("Valor exigido (R$)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(achieved, { achieved = it }, label = { Text("Valor já realizado (R$)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(period, { period = it }, label = { Text("Período (ex.: Mensal, anual)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Data limite (opcional)") }, modifier = Modifier.fillMaxWidth())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        val goal = FeeWaiverGoal(
                            cardName.trim(), requirement, InputNumberParser.parse(target),
                            InputNumberParser.parse(achieved), period.trim(), dueDate.trim()
                        )
                        FeeWaiverGoalCalculator.calculate(goal)
                        goals = goals + goal
                        saveGoals(preferences, goals)
                        showAdd = false
                    }.onFailure { error = it.message ?: "Revise os dados informados." }
                }) { Text("Salvar meta") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }

    editingIndex?.let { index ->
        if (index in goals.indices) {
            AlertDialog(
                onDismissRequest = { editingIndex = null },
                title = { Text("Atualizar valor realizado") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(goals[index].cardName)
                        OutlinedTextField(achievedInput, { achievedInput = it; updateError = null }, label = { Text("Valor realizado (R$)") }, modifier = Modifier.fillMaxWidth())
                        updateError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        runCatching {
                            val updated = goals[index].copy(achievedAmount = InputNumberParser.parse(achievedInput))
                            FeeWaiverGoalCalculator.calculate(updated)
                            goals = goals.toMutableList().also { it[index] = updated }
                            saveGoals(preferences, goals)
                            editingIndex = null
                        }.onFailure { updateError = it.message ?: "Revise o valor informado." }
                    }) { Text("Salvar") }
                },
                dismissButton = { TextButton(onClick = { editingIndex = null }) { Text("Cancelar") } }
            )
        }
    }
}

private fun loadGoals(preferences: SharedPreferences): List<FeeWaiverGoal> {
    val raw = preferences.getString("goals", "[]") ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            FeeWaiverGoal(
                cardName = item.optString("cardName"),
                requirement = FeeWaiverRequirement.valueOf(item.optString("requirement")),
                targetAmount = item.getDouble("targetAmount"),
                achievedAmount = item.getDouble("achievedAmount"),
                period = item.optString("period"),
                dueDate = item.optString("dueDate")
            ).also { FeeWaiverGoalCalculator.calculate(it) }
        }
    }.getOrDefault(emptyList())
}

private fun saveGoals(preferences: SharedPreferences, goals: List<FeeWaiverGoal>) {
    val array = JSONArray()
    goals.forEach { goal ->
        array.put(
            JSONObject()
                .put("cardName", goal.cardName)
                .put("requirement", goal.requirement.name)
                .put("targetAmount", goal.targetAmount)
                .put("achievedAmount", goal.achievedAmount)
                .put("period", goal.period)
                .put("dueDate", goal.dueDate)
        )
    }
    preferences.edit().putString("goals", array.toString()).apply()
}
