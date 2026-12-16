package br.com.rodolpho.financasebeneficios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.runtime.livedata.observeAsState
import androidx.work.WorkManager
import br.com.rodolpho.financasebeneficios.data.CardCatalogJson
import br.com.rodolpho.financasebeneficios.data.EconomicIndicatorsWorker
import br.com.rodolpho.financasebeneficios.domain.CardCatalog
import br.com.rodolpho.financasebeneficios.domain.CreditCard
import br.com.rodolpho.financasebeneficios.domain.BenefitCatalog
import br.com.rodolpho.financasebeneficios.domain.InvestmentCalculator
import br.com.rodolpho.financasebeneficios.domain.InvestmentInput
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeCalculator
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeInput
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeResult
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeType
import br.com.rodolpho.financasebeneficios.domain.InputNumberParser
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EconomicIndicatorsWorker.schedule(applicationContext)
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
                1 -> CardsScreen()
                2 -> FixedIncomeScreen(padding)
                3 -> SimulatorScreen(padding)
                else -> BenefitsScreen()
            }
        }
    }
}

@Composable
private fun DashboardScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val refreshWork by WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkLiveData("economic-indicators-daily-refresh")
        .observeAsState()
    val refreshState = refreshWork?.firstOrNull()?.state
    val initialRefreshWork by WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkLiveData("economic-indicators-initial-refresh")
        .observeAsState()
    val initialRefreshState = initialRefreshWork?.firstOrNull()?.state
    val indicators = remember(refreshState, initialRefreshState) {
        context.getSharedPreferences("finance_indicators", android.content.Context.MODE_PRIVATE)
    }
    val selic = indicators.getString("selic_value", null)
    val selicDate = indicators.getString("selic_date", null)
    val ipca = indicators.getString("ipca_12m_value", null)
    val ipcaDate = indicators.getString("ipca_date", null)
    val lastUpdate = indicators.getLong("last_successful_update", 0L)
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
            InfoCard(
                "Indicadores econômicos (Banco Central)",
                "Meta Selic: ${selic?.let { "%.2f%%".format(Locale("pt", "BR"), it.toDouble()) } ?: "aguardando primeira atualização"} (referência: ${selicDate ?: "—"}). IPCA acumulado em 12 meses: ${ipca?.let { "%.2f%%".format(Locale("pt", "BR"), it.toDouble()) } ?: "aguardando primeira atualização"} (último mês: ${ipcaDate ?: "—"})."
            )
        }
        item {
            Text(
                if (lastUpdate > 0L) "Última sincronização concluída: ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(lastUpdate))}. A atualização automática ocorre diariamente quando houver conexão." else "Aguardando sincronização inicial dos indicadores. É necessária conexão com a internet.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        item {
            Text(
                "Atenção: os dados da planilha são referência histórica e não representam ofertas ou regras vigentes.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun CardsScreen() {
    val context = LocalContext.current
    val cards = remember(context) {
        runCatching {
            val first = context.assets.open("cards_part1.json").bufferedReader().use { it.readText() }
            val second = context.assets.open("cards_part2.json").bufferedReader().use { it.readText() }
            CardCatalogJson.parse(first) + CardCatalogJson.parse(second)
        }.getOrElse { emptyList() }
    }
    var query by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    val brands = remember(cards) { CardCatalog.brands(cards) }
    val filtered = remember(cards, query, selectedBrand) {
        CardCatalog.filter(cards, query = query, brand = selectedBrand)
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Catálogo de cartões", style = MaterialTheme.typography.headlineSmall)
        Text("${cards.size} registros importados da planilha", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar cartão, banco, bandeira ou categoria") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedBrand == null, onClick = { selectedBrand = null }, label = { Text("Todas") })
            brands.forEach { brand ->
                FilterChip(selected = selectedBrand == brand, onClick = {
                    selectedBrand = if (selectedBrand == brand) null else brand
                }, label = { Text(brand) })
            }
        }
        Text("${filtered.size} resultado(s)", style = MaterialTheme.typography.labelMedium)
        if (cards.isEmpty()) {
            Text("Não foi possível carregar a base local de cartões.", color = MaterialTheme.colorScheme.error)
        } else if (filtered.isEmpty()) {
            Text("Nenhum cartão encontrado. Altere a busca ou o filtro.")
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { card -> CreditCardItem(card) }
            }
        }
        Text(
            "Fonte: planilha Cartões e Investimentos (15/12/2026). Os dados podem estar desatualizados; confirme anuidade e condições diretamente com o emissor.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CreditCardItem(card: CreditCard) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(card.name, style = MaterialTheme.typography.titleMedium)
            Text(listOfNotNull(card.issuer, card.brand, card.tier).joinToString(" • ").ifBlank { "Emissor não informado" },
                style = MaterialTheme.typography.bodySmall)
            Text("Anuidade: ${card.annualFee ?: "Não informado"}", style = MaterialTheme.typography.bodyMedium)
            card.feeCost?.let { Text("Custo informado: $it", style = MaterialTheme.typography.bodyMedium) }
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
                    fun number(value: String) = InputNumberParser.parse(value)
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
private fun FixedIncomeScreen(padding: PaddingValues) {
    var type by remember { mutableStateOf(FixedIncomeType.CDB) }
    var principal by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("12") }
    var days by remember { mutableStateOf("365") }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<FixedIncomeResult?>(null) }
    val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Simulador de renda fixa", style = MaterialTheme.typography.headlineSmall) }
        item {
            Text("Tipo de aplicação", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FixedIncomeType.values().forEach { option ->
                    FilterChip(
                        selected = type == option,
                        onClick = { type = option; result = null },
                        label = { Text(option.name) }
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = principal, onValueChange = { principal = it },
                label = { Text("Valor aplicado (R$)") }, modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                value = rate, onValueChange = { rate = it },
                label = { Text("Taxa efetiva anual (%)") }, modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                value = days, onValueChange = { days = it },
                label = { Text("Prazo em dias corridos") }, modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        item {
            Button(onClick = {
                try {
                    fun number(value: String) = InputNumberParser.parse(value)
                    result = FixedIncomeCalculator.calculate(
                        FixedIncomeInput(type, number(principal), number(rate), days.trim().toInt())
                    )
                    error = null
                } catch (exception: Exception) {
                    error = exception.message ?: "Confira os valores informados."
                    result = null
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Simular rendimento líquido") }
        }
        if (error != null) item { Text(error!!, color = MaterialTheme.colorScheme.error) }
        result?.let { value ->
            item { InfoCard("Montante bruto estimado", currency.format(value.grossAmount)) }
            item { InfoCard("Rendimento bruto", currency.format(value.grossProfit)) }
            item { InfoCard("IOF estimado", currency.format(value.iof)) }
            item { InfoCard("Imposto de renda estimado", currency.format(value.incomeTax)) }
            item { InfoCard("Montante líquido estimado", currency.format(value.netAmount)) }
            item { InfoCard("Rendimento líquido", currency.format(value.netProfit)) }
            item { InfoCard("Retorno líquido no período", "%.2f%%".format(value.effectiveNetReturnPercent)) }
        }
        item {
            Text(
                "Estimativa didática com taxa fixa e capitalização por dias corridos/365. CDB aplica IOF (até 29 dias) e tabela regressiva de IR; LCI/LCA são tratadas como isentas neste modelo. Não representa oferta real, CDI variável, carência, liquidez, taxas, garantias ou regras futuras. Confirme as condições com a instituição antes de investir.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun BenefitsScreen() {
    val uriHandler = LocalUriHandler.current
    var query by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val brands = remember { BenefitCatalog.brands() }
    val categories = remember { BenefitCatalog.categories() }
    val filtered = remember(query, selectedBrand, selectedCategory) {
        BenefitCatalog.filter(query, selectedBrand, selectedCategory)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Benefícios por bandeira", style = MaterialTheme.typography.headlineSmall) }
        item {
            Text("Catálogo inicial baseado em páginas e guias oficiais. A elegibilidade pode variar por emissor, variante, país e regulamento vigente.",
                style = MaterialTheme.typography.bodySmall)
        }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Buscar benefício ou serviço") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
        }
        item { Text("Bandeira", style = MaterialTheme.typography.labelLarge) }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedBrand == null, onClick = { selectedBrand = null }, label = { Text("Todas") })
                brands.forEach { brand ->
                    FilterChip(selected = selectedBrand == brand, onClick = {
                        selectedBrand = if (selectedBrand == brand) null else brand
                    }, label = { Text(brand) })
                }
            }
        }
        item { Text("Categoria", style = MaterialTheme.typography.labelLarge) }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Todas") })
                categories.forEach { category ->
                    FilterChip(selected = selectedCategory == category, onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    }, label = { Text(category) })
                }
            }
        }
        item { Text("${filtered.size} benefício(s)", style = MaterialTheme.typography.labelMedium) }
        if (filtered.isEmpty()) {
            item { Text("Nenhum benefício encontrado para os filtros selecionados.") }
        } else {
            items(filtered) { benefit ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(benefit.name, style = MaterialTheme.typography.titleMedium)
                        Text("${benefit.brand} • ${benefit.category}", style = MaterialTheme.typography.labelMedium)
                        Text(benefit.description, style = MaterialTheme.typography.bodyMedium)
                        Text("Elegibilidade indicada: ${benefit.eligibility}", style = MaterialTheme.typography.bodySmall)
                        Text("Fonte: ${benefit.sourceName} • verificada em ${benefit.checkedOn}",
                            style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { runCatching { uriHandler.openUri(benefit.sourceUrl) } }) {
                            Text("Consultar fonte oficial")
                        }
                    }
                }
            }
        }
        item {
            Text("Importante: este catálogo não substitui o regulamento nem confirma a elegibilidade do cartão específico. Benefícios, franquias e condições podem mudar; confirme com a bandeira e com o emissor antes de utilizar.",
                style = MaterialTheme.typography.bodySmall)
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
