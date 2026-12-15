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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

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
                3 -> ModuleScreen("Simulador", "Motor inicial de taxa anual fixa, valor inicial e aportes mensais. Regras tributárias específicas serão adicionadas por produto.")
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
        item { InfoCard("Simulador", "O motor inicial calcula cenários de taxa anual fixa, principal e aportes mensais.") }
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
