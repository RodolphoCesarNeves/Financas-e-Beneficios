package br.com.rodolpho.financasebeneficios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import br.com.rodolpho.financasebeneficios.domain.InvestmentCalculator
import br.com.rodolpho.financasebeneficios.domain.InvestmentInput
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FinanceBenefitsApp() }
    }
}

private data class Destination(val label: String, val icon: ImageVector)
private val destinations = listOf(
    Destination("Início", Icons.Default.Dashboard),
    Destination("Cartões", Icons.Default.CreditCard),
    Destination("Renda fixa", Icons.Default.AccountBalance),
    Destination("Simulador", Icons.Default.Calculate),
    Destination("Benefícios", Icons.Default.CardGiftcard)
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FinanceBenefitsApp() {
    var selected by remember { mutableIntStateOf(0) }
    MaterialTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Finanças & Benefícios") }) },
            bottomBar = {
                NavigationBar {
                    destinations.forEachIndexed { index, destination ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> DashboardScreen(padding)
                1 -> ModuleScreen("Cartões", "Catálogo de emissores, cartões, anuidade, isenção, pontuação, cashback e salas VIP.")
                2 -> ModuleScreen("Renda fixa", "Ranking de CDB, LCI, LCA, Tesouro e fundos com prazo, carência, liquidez, risco e retorno líquido.")
                3 -> SimulatorScreen(padding)
                else -> ModuleScreen("Benefícios", "Consulta de benefícios Visa, Mastercard e Elo por categoria, com condições e fonte oficial.")
            }
        }
    }
}

@Composable
private fun DashboardScreen(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Seu painel financeiro", style = MaterialTheme.typography.headlineSmall)
            Text("Fundação inicial do aplicativo", style = MaterialTheme.typography.bodyMedium)
        }
        item { InfoCard("Cartões", "Catálogo e regras de anuidade serão carregados da base estruturada.") }
        item { InfoCard("Renda fixa", "Ofertas só serão exibidas como atuais quando houver fonte e data de atualização válidas.") }
        item { InfoCard("Simulador", "Já permite simular taxa anual fixa, valor inicial e aportes mensais.") }
        item { InfoCard("Benefícios", "Benefícios e elegibilidade serão organizados por bandeira e categoria.") }
        item {
            Text(
                "Atenção: os dados da planilha são referência histórica e não representam ofertas ou regras vigentes.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SimulatorScreen(padding: PaddingValues) {
    var initial by remember { mutableStateOf("10000") }
    var monthly by remember { mutableStateOf("500") }
    var rate by remember { mutableStateOf("12") }
    var months by remember { mutableStateOf("12") }
    var tax by remember { mutableStateOf("15") }
    var inflation by remember { mutableStateOf("4") }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<br.com.rodolpho.financasebeneficios.domain.InvestmentResult?>(null) }
    val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Simulador inicial", style = MaterialTheme.typography.headlineSmall) }
        item {
            OutlinedTextField(initial, { initial = it }, label = { Text("Investimento inicial (R$)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(monthly, { monthly = it }, label = { Text("Aporte mensal (R$)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(rate, { rate = it }, label = { Text("Taxa efetiva anual (%)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(months, { months = it }, label = { Text("Prazo (meses)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(tax, { tax = it }, label = { Text("IR estimado sobre lucro (%)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(inflation, { inflation = it }, label = { Text("Inflação anual estimada (%)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Button(
                onClick = {
                    fun number(value: String) = value.trim().replace(",", ".").toDouble()
                    try {
                        result = InvestmentCalculator.calculate(
                            InvestmentInput(number(initial), number(monthly), number(rate), months.toInt(), number(tax), number(inflation))
                        )
                        error = null
                    } catch (exception: Exception) {
                        error = exception.message ?: "Confira os valores informados."
                        result = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Calcular investimento") }
        }
        if (error != null) item { Text(error!!, color = MaterialTheme.colorScheme.error) }
        result?.let { calculation ->
            item { InfoCard("Total aportado", currency.format(calculation.totalInvested)) }
            item { InfoCard("Montante bruto estimado", currency.format(calculation.grossAmount)) }
            item { InfoCard("Lucro bruto estimado", currency.format(calculation.grossProfit)) }
            item { InfoCard("IR estimado", currency.format(calculation.estimatedTax)) }
            item { InfoCard("Montante líquido estimado", currency.format(calculation.netAmount)) }
            item { InfoCard("Lucro líquido estimado", currency.format(calculation.netProfit)) }
            item { InfoCard("Retorno real anualizado aproximado", "%.2f%%".format(calculation.realAnnualizedReturnPercent)) }
        }
        item {
            Text(
                "Modelo simplificado: taxa anual efetiva fixa, aporte no fim de cada mês e alíquota informada pelo usuário. Não aplica automaticamente tabela regressiva, IOF, come-cotas, taxas do Tesouro ou regras próprias de FGTS/poupança/fundos.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ModuleScreen(title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        InfoCard(title, description)
        Text(
            "Este módulo está na fundação técnica. A implementação completa depende da importação, validação e atualização das fontes de dados.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
