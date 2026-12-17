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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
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
import br.com.rodolpho.financasebeneficios.domain.CardStatusFilter
import br.com.rodolpho.financasebeneficios.domain.CreditCard
import br.com.rodolpho.financasebeneficios.domain.BenefitCatalog
import br.com.rodolpho.financasebeneficios.domain.InvestmentCalculator
import br.com.rodolpho.financasebeneficios.domain.InvestmentInput
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeCalculator
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeInput
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeResult
import br.com.rodolpho.financasebeneficios.domain.FixedIncomeType
import br.com.rodolpho.financasebeneficios.domain.InputNumberParser
import br.com.rodolpho.financasebeneficios.domain.InvestmentComparisonCalculator
import br.com.rodolpho.financasebeneficios.domain.InvestmentComparisonInput
import br.com.rodolpho.financasebeneficios.domain.InvestmentComparisonResult
import br.com.rodolpho.financasebeneficios.domain.InvestmentIndexer
import org.json.JSONObject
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
    Destination("Investimentos", Icons.Default.AccountBalance),
    Destination("Benefícios", Icons.Default.CardGiftcard),
    Destination("Isenção", Icons.Default.Flag)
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
                1 -> CardsScreen(padding)
                2 -> SimulatorScreen(padding)
                3 -> BenefitsScreen(padding)
                else -> FeeWaiverGoalTrackerScreen(padding)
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
private fun CardsScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("card_overrides", android.content.Context.MODE_PRIVATE) }
    var revision by remember { mutableIntStateOf(0) }
    val builtInCards = remember(context) {
        runCatching {
            val first = context.assets.open("cards_part1.json").bufferedReader().use { it.readText() }
            val second = context.assets.open("cards_part2.json").bufferedReader().use { it.readText() }
            CardCatalogJson.parse(first) + CardCatalogJson.parse(second)
        }.getOrElse { emptyList() }
    }
    val customCards = remember(revision) {
        runCatching {
            val json = org.json.JSONObject(prefs.getString("custom_cards", "{\"cards\":[]}") ?: "{\"cards\":[]}")
            CardCatalogJson.parse(json.toString())
        }.getOrElse { emptyList() }
    }
    val cards = (builtInCards + customCards).filterNot { card ->
        val id = listOf(card.name, card.issuer.orEmpty(), card.brand.orEmpty(), card.tier.orEmpty()).joinToString("|")
        prefs.getBoolean("deleted:$id", false)
    }
    var query by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var selectedTier by remember { mutableStateOf<String?>(null) }
    var selectedIssuer by remember { mutableStateOf<String?>(null) }
    var selectedFeeStatus by remember { mutableStateOf<String?>(null) }
    var favoriteOnly by remember { mutableStateOf(false) }
    var acquiredOnly by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    val brands = remember(cards) { CardCatalog.brands(cards) }
    val tiers = remember(cards) { CardCatalog.tiers(cards) }
    val issuers = remember(cards) { CardCatalog.issuers(cards) }
    val filtered = remember(cards, query, selectedBrand, selectedTier, selectedIssuer, selectedFeeStatus, favoriteOnly, acquiredOnly, revision) {
        CardCatalog.filter(cards, query = query, brand = selectedBrand, issuer = selectedIssuer, tier = selectedTier, feeStatus = selectedFeeStatus)
            .filter { card ->
                val identity = listOf(card.name, card.issuer.orEmpty(), card.brand.orEmpty(), card.tier.orEmpty()).joinToString("|")
                CardStatusFilter.matches(
                    favorite = prefs.getBoolean("favorite:$identity", false),
                    acquired = prefs.getBoolean("acquired:$identity", false),
                    favoriteOnly = favoriteOnly,
                    acquiredOnly = acquiredOnly
                )
            }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item { Text("Catálogo de cartões", style = MaterialTheme.typography.headlineSmall) }
        item { Text("${cards.size} registros • ${filtered.size} resultado(s)", style = MaterialTheme.typography.bodySmall) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = favoriteOnly, onClick = { favoriteOnly = !favoriteOnly }, label = { Text("★ Favoritos") })
                FilterChip(selected = acquiredOnly, onClick = { acquiredOnly = !acquiredOnly }, label = { Text("✓ Adquiridos") })
            }
        }
        item { Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar cartão") } }
        item { OutlinedTextField(query, { query = it }, label = { Text("Buscar cartão, banco, bandeira ou categoria") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            Text("Bandeira", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedBrand == null, onClick = { selectedBrand = null }, label = { Text("Todas") })
                brands.forEach { brand -> FilterChip(selected = selectedBrand == brand, onClick = { selectedBrand = if (selectedBrand == brand) null else brand }, label = { Text(brand) }) }
            }
        }
        item {
            Text("Categoria do cartão", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedTier == null, onClick = { selectedTier = null }, label = { Text("Todas") })
                tiers.forEach { tier -> FilterChip(selected = selectedTier == tier, onClick = { selectedTier = if (selectedTier == tier) null else tier }, label = { Text(tier) }) }
            }
        }
        item {
            Text("Situação da anuidade", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Sem anuidade", "Com anuidade", "Com possibilidade de isenção", "Não informado").forEach { status ->
                    FilterChip(selected = selectedFeeStatus == status, onClick = { selectedFeeStatus = if (selectedFeeStatus == status) null else status }, label = { Text(status) })
                }
            }
        }
        item {
            Text("Banco ou emissor", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedIssuer == null, onClick = { selectedIssuer = null }, label = { Text("Todos") })
                issuers.forEach { issuer -> FilterChip(selected = selectedIssuer == issuer, onClick = { selectedIssuer = if (selectedIssuer == issuer) null else issuer }, label = { Text(issuer) }) }
            }
        }
        if (filtered.isEmpty()) item { Text("Nenhum cartão encontrado. Altere a busca ou cadastre um cartão.") }
        else items(filtered, key = { listOf(it.name, it.issuer, it.brand, it.tier).joinToString("|") }) {
            val card = it
            CreditCardItem(card, onSaved = { revision++ }, onDelete = {
                val id = listOf(card.name, card.issuer.orEmpty(), card.brand.orEmpty(), card.tier.orEmpty()).joinToString("|")
                val customRoot = runCatching { JSONObject(prefs.getString("custom_cards", null) ?: JSONObject().put("cards", org.json.JSONArray()).toString()) }.getOrElse { JSONObject().put("cards", org.json.JSONArray()) }
                val customArray = customRoot.optJSONArray("cards") ?: org.json.JSONArray()
                val isCustom = customCards.any { c -> listOf(c.name, c.issuer.orEmpty(), c.brand.orEmpty(), c.tier.orEmpty()).joinToString("|") == id }
                if (isCustom) {
                    val kept = org.json.JSONArray()
                    for (index in 0 until customArray.length()) {
                        val obj = customArray.optJSONObject(index) ?: continue
                        val objId = listOf(obj.optString("name"), obj.optString("issuer"), obj.optString("brand"), obj.optString("tier")).joinToString("|")
                        if (objId != id) kept.put(obj)
                    }
                    customRoot.put("cards", kept)
                    prefs.edit().putString("custom_cards", customRoot.toString()).apply()
                } else prefs.edit().putBoolean("deleted:$id", true).apply()
                revision++
            })
        }
        if (acquiredOnly) item {
            val acquiredCards = filtered.filter { card ->
                val id = listOf(card.name, card.issuer.orEmpty(), card.brand.orEmpty(), card.tier.orEmpty()).joinToString("|")
                prefs.getBoolean("acquired:$id", false)
            }
            val loungeTotal = acquiredCards.sumOf { card -> Regex("\\d+").find(card.loungeVisits.orEmpty())?.value?.toIntOrNull() ?: 0 }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Resumo dos cartões adquiridos", style = MaterialTheme.typography.titleMedium)
                    Text("Cartões adquiridos: ${acquiredCards.size}")
                    Text("Total de acessos a salas VIP informados: $loungeTotal")
                    Text("A soma considera o primeiro número de cada campo de salas VIP; confirme regras de convidados, períodos e limites com cada emissor.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Benefícios e condições devem ser confirmados com o emissor. Registros históricos não são confirmação de oferta atual.", style = MaterialTheme.typography.bodySmall) }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var issuer by remember { mutableStateOf("") }
        var brand by remember { mutableStateOf("Visa") }
        var tier by remember { mutableStateOf("Black") }
        var fee by remember { mutableStateOf("Não informado") }
        var feeCost by remember { mutableStateOf("") }
        var lounge by remember { mutableStateOf("") }
        var benefits by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Adicionar cartão") },
            text = {
                Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nome do cartão *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(issuer, { issuer = it }, label = { Text("Banco ou emissor *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(brand, { brand = it }, label = { Text("Bandeira (Visa, Mastercard, Elo...)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(tier, { tier = it }, label = { Text("Categoria (Black, Infinite, Gold...)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(fee, { fee = it }, label = { Text("Anuidade (Sim, Não, Não informado)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(feeCost, { feeCost = it }, label = { Text("Valor da anuidade") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(lounge, { lounge = it }, label = { Text("Acessos gratuitos a salas VIP (ex.: 6/ano)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(benefits, { benefits = it }, label = { Text("Outros benefícios e assinaturas") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    OutlinedTextField(source, { source = it }, label = { Text("URL da fonte oficial (opcional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && issuer.isNotBlank()) {
                        val key = listOf(name.trim(), issuer.trim(), brand.trim(), tier.trim()).joinToString("|")
                        val obj = org.json.JSONObject().put("name", name.trim()).put("issuer", issuer.trim())
                            .put("brand", brand.trim()).put("tier", tier.trim()).put("annualFee", fee.trim())
                            .put("feeCost", feeCost.trim()).put("loungeVisits", lounge.trim())
                            .put("benefitsSummary", benefits.trim()).put("sourceUrl", source.trim())
                            .put("checkedOn", "")
                        val root = runCatching { org.json.JSONObject(prefs.getString("custom_cards", "{\"cards\":[]}") ?: "{\"cards\":[]}") }.getOrElse { org.json.JSONObject().put("cards", org.json.JSONArray()) }
                        val array = root.optJSONArray("cards") ?: org.json.JSONArray()
                        val duplicate = (0 until array.length()).any { array.optJSONObject(it)?.optString("name") == name.trim() && array.optJSONObject(it)?.optString("issuer") == issuer.trim() }
                        if (!duplicate) {
                            array.put(obj); root.put("cards", array)
                            prefs.edit().putString("custom_cards", root.toString()).apply()
                            revision++
                            showAdd = false
                        }
                    }
                }) { Text("Salvar cartão") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CreditCardItem(card: CreditCard, onSaved: () -> Unit = {}, onDelete: () -> Unit = {}) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val identity = listOf(card.name, card.issuer.orEmpty(), card.brand.orEmpty(), card.tier.orEmpty()).joinToString("|")
    val prefs = remember { context.getSharedPreferences("card_overrides", android.content.Context.MODE_PRIVATE) }
    val saved = remember(card) { runCatching { JSONObject(prefs.getString(identity, "{}") ?: "{}") }.getOrElse { JSONObject() } }
    var annualFee by remember(card) { mutableStateOf(saved.optString("annualFee", card.annualFee.orEmpty())) }
    var feeCost by remember(card) { mutableStateOf(saved.optString("feeCost", card.feeCost.orEmpty())) }
    var acquisition by remember(card) { mutableStateOf(saved.optString("acquisition", card.acquisition.orEmpty())) }
    var feeWaiver by remember(card) { mutableStateOf(saved.optString("feeWaiver", card.feeWaiver.orEmpty())) }
    var benefitsSummary by remember(card) { mutableStateOf(saved.optString("benefitsSummary", card.benefitsSummary.orEmpty())) }
    var loungeVisits by remember(card) { mutableStateOf(saved.optString("loungeVisits", card.loungeVisits.orEmpty())) }
    var favorite by remember(card) { mutableStateOf(prefs.getBoolean("favorite:$identity", false)) }
    var acquired by remember(card) { mutableStateOf(prefs.getBoolean("acquired:$identity", false)) }
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    val tier = card.tier.orEmpty().lowercase()
    val feeText = annualFee.lowercase()
    val feeVerified = !card.sourceUrl.isNullOrBlank() && !card.checkedOn.isNullOrBlank()
    val feeColor = when {
        !feeVerified || feeWaiver.isNotBlank() || feeText.contains("depende") || feeText.contains("não informado") -> androidx.compose.ui.graphics.Color(0xFF8A5A00)
        feeText.contains("não") || feeText.contains("isenta") -> androidx.compose.ui.graphics.Color(0xFF1B5E20)
        else -> androidx.compose.ui.graphics.Color(0xFFB3261E)
    }
    val tierColor = when {
        tier.contains("black") || tier.contains("infinite") || tier.contains("nanquim") || tier.contains("diners") -> androidx.compose.ui.graphics.Color(0xFF242424)
        tier.contains("platinum") || tier.contains("platina") -> androidx.compose.ui.graphics.Color(0xFFE0E2E5)
        tier.contains("gold") || tier.contains("ouro") -> androidx.compose.ui.graphics.Color(0xFFFFE08A)
        else -> androidx.compose.ui.graphics.Color(0xFFDCEBFF)
    }
    val darkTier = tier.contains("black") || tier.contains("infinite") || tier.contains("nanquim") || tier.contains("diners")
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = tierColor)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(card.name, style = MaterialTheme.typography.titleMedium, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            Text(listOfNotNull(card.issuer, card.brand, card.tier).joinToString(" • ").ifBlank { "Emissor não informado" }, style = MaterialTheme.typography.bodySmall, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                TextButton(onClick = {
                    favorite = !favorite
                    prefs.edit().putBoolean("favorite:$identity", favorite).apply()
                    onSaved()
                }) { Text(if (favorite) "★ Favorito" else "☆ Favoritar", color = if (favorite) androidx.compose.ui.graphics.Color(0xFFFFB300) else MaterialTheme.colorScheme.primary) }
                TextButton(onClick = {
                    acquired = !acquired
                    prefs.edit().putBoolean("acquired:$identity", acquired).apply()
                    onSaved()
                }) { Text(if (acquired) "✓ Adquirido" else "Marcar adquirido", color = if (acquired) androidx.compose.ui.graphics.Color(0xFF1B5E20) else MaterialTheme.colorScheme.primary) }
            }
            Text("Anuidade: ${if (feeVerified) annualFee else "Não verificada (registro histórico: ${annualFee.ifBlank { "sem informação" }})"}", style = MaterialTheme.typography.bodyMedium, color = feeColor)
            if (feeCost.isNotBlank()) Text("Custo informado: $feeCost", style = MaterialTheme.typography.bodyMedium, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            if (acquisition.isNotBlank()) Text("Como solicitar: $acquisition", style = MaterialTheme.typography.bodySmall, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            if (feeWaiver.isNotBlank()) Text("Como obter isenção: $feeWaiver", style = MaterialTheme.typography.bodySmall, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            if (loungeVisits.isNotBlank()) Text("Salas VIP: $loungeVisits", style = MaterialTheme.typography.bodyMedium, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            if (benefitsSummary.isNotBlank()) Text("Outros benefícios: $benefitsSummary", style = MaterialTheme.typography.bodySmall, color = if (darkTier) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showEdit = true }) { Text("Editar informações") }
                TextButton(onClick = { showDelete = true }) { Text("Excluir registro", color = MaterialTheme.colorScheme.error) }
            }
            TextButton(onClick = { uriHandler.openUri(card.sourceUrl?.takeIf { it.startsWith("https://") } ?: ("https://www.google.com/search?q=" + android.net.Uri.encode("${card.name} ${card.issuer.orEmpty()} cartão anuidade oficial"))) }) { Text("Consultar fonte / pesquisar atualização") }
        }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Excluir ${card.name}?") },
            text = { Text("O registro será removido desta lista neste dispositivo. Favorito, status de adquirido e demais registros de outros cartões serão preservados.") },
            confirmButton = { TextButton(onClick = { showDelete = false; onDelete() }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancelar") } }
        )
    }
    if (showEdit) {
        var editFee by remember { mutableStateOf(annualFee) }
        var editCost by remember { mutableStateOf(feeCost) }
        var editAcquisition by remember { mutableStateOf(acquisition) }
        var editWaiver by remember { mutableStateOf(feeWaiver) }
        var editBenefits by remember { mutableStateOf(benefitsSummary) }
        var editLounge by remember { mutableStateOf(loungeVisits) }
        var editSource by remember { mutableStateOf(card.sourceUrl.orEmpty()) }
        var editCheckedOn by remember { mutableStateOf(card.checkedOn.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Editar ${card.name}") },
            text = { Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(editFee, { editFee = it }, label = { Text("Situação da anuidade") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editCost, { editCost = it }, label = { Text("Valor da anuidade") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editAcquisition, { editAcquisition = it }, label = { Text("Como solicitar") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editWaiver, { editWaiver = it }, label = { Text("Condições de isenção") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editLounge, { editLounge = it }, label = { Text("Acessos gratuitos a salas VIP") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editBenefits, { editBenefits = it }, label = { Text("Outros benefícios e assinaturas") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                OutlinedTextField(editSource, { editSource = it }, label = { Text("Fonte / URL oficial") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(editCheckedOn, { editCheckedOn = it }, label = { Text("Data da verificação") }, modifier = Modifier.fillMaxWidth())
            } },
            confirmButton = { TextButton(onClick = {
                annualFee = editFee; feeCost = editCost; acquisition = editAcquisition; feeWaiver = editWaiver
                benefitsSummary = editBenefits; loungeVisits = editLounge
                prefs.edit().putString(identity, JSONObject().put("annualFee", annualFee).put("feeCost", feeCost).put("acquisition", editAcquisition).put("feeWaiver", feeWaiver).put("benefitsSummary", benefitsSummary).put("loungeVisits", loungeVisits).put("sourceUrl", editSource).put("checkedOn", editCheckedOn).toString()).apply()
                showEdit = false
                onSaved()
            }) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SimulatorScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("finance_indicators", android.content.Context.MODE_PRIVATE) }
    val refresh by WorkManager.getInstance(context).getWorkInfosForUniqueWorkLiveData("economic-indicators-daily-refresh").observeAsState()
    val initial by WorkManager.getInstance(context).getWorkInfosForUniqueWorkLiveData("economic-indicators-initial-refresh").observeAsState()
    val revision = refresh?.firstOrNull()?.state to initial?.firstOrNull()?.state
    val cdiStored = remember(revision) { prefs.getString("cdi_annual_value", null)?.toDoubleOrNull() }
    val ipcaStored = remember(revision) { prefs.getString("ipca_12m_value", null)?.toDoubleOrNull() }
    val cdiAnnual = cdiStored ?: prefs.getString("selic_value", null)?.toDoubleOrNull() ?: 10.0
    val ipcaAnnual = ipcaStored ?: 4.5
    val cdiDate = prefs.getString("cdi_date", null)
    val ipcaDate = prefs.getString("ipca_date", null)
    val lastUpdate = prefs.getLong("last_successful_update", 0L)
    var compareAll by remember { mutableStateOf(false) }
    var indexer by remember { mutableStateOf(InvestmentIndexer.CDI) }
    var type by remember { mutableStateOf(FixedIncomeType.CDB) }
    var principal by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("100") }
    var months by remember { mutableStateOf("12") }
    var inflation by remember(ipcaStored) { mutableStateOf("%.2f".format(Locale.US, ipcaAnnual)) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<FixedIncomeResult?>(null) }
    var comparison by remember { mutableStateOf<InvestmentComparisonResult?>(null) }
    val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    val taxPercent = months.toIntOrNull()?.takeIf { it > 0 }?.let { FixedIncomeCalculator.incomeTaxPercent(type, it) } ?: 0.0
    val typeColor = when (type) {
        FixedIncomeType.CDB -> androidx.compose.ui.graphics.Color(0xFFDCEBFF)
        FixedIncomeType.LCI -> androidx.compose.ui.graphics.Color(0xFFDDF3E4)
        FixedIncomeType.LCA -> androidx.compose.ui.graphics.Color(0xFFFFE8C2)
        FixedIncomeType.TESOURO_DIRETO -> androidx.compose.ui.graphics.Color(0xFFE9DDF8)
        FixedIncomeType.POUPANCA -> androidx.compose.ui.graphics.Color(0xFFFFE0E0)
    }
    fun clearResults() { result = null; comparison = null; error = null }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { Text("Simulador de investimentos", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Simule uma modalidade ou compare todas pelo rendimento líquido estimado.", style = MaterialTheme.typography.bodyMedium) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !compareAll, onClick = { compareAll = false; clearResults() }, label = { Text("Individual") })
                FilterChip(selected = compareAll, onClick = { compareAll = true; clearResults() }, label = { Text("Todos / Comparar") })
            }
        }
        if (!compareAll) {
            item {
                Text("Tipo de investimento", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FixedIncomeType.values().forEach { option ->
                        FilterChip(selected = type == option, onClick = { type = option; clearResults() }, label = { Text(option.label) })
                    }
                }
            }
        }
        item { OutlinedTextField(principal, { principal = it; clearResults() }, label = { Text("Valor aplicado (R$)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            Text("Indexador / remuneração", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InvestmentIndexer.values().forEach { option ->
                    FilterChip(selected = indexer == option, onClick = {
                        indexer = option
                        rate = when(option) { InvestmentIndexer.CDI -> "100"; InvestmentIndexer.IPCA -> "6"; InvestmentIndexer.PREFIXADO -> "12.5" }
                        clearResults()
                    }, label = { Text(option.label) })
                }
            }
        }
        item {
            OutlinedTextField(rate, { rate = it; clearResults() }, label = {
                Text(when(indexer) {
                    InvestmentIndexer.CDI -> "Percentual do CDI (%)"
                    InvestmentIndexer.IPCA -> "Taxa real acima do IPCA (% a.a.)"
                    InvestmentIndexer.PREFIXADO -> "Taxa prefixada (% a.a.)"
                })
            }, supportingText = { Text(when(indexer) {
                InvestmentIndexer.CDI -> "Ex.: 90, 100, 105 ou 110 para % do CDI"
                InvestmentIndexer.IPCA -> "Ex.: IPCA + 6% ao ano"
                InvestmentIndexer.PREFIXADO -> "Ex.: 12,5% ao ano"
            }) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            Text("CDI anual de referência: ${"%.2f%%".format(Locale("pt", "BR"), cdiAnnual)} ${if (cdiStored == null) "(provisório)" else "(BCB)"} • consulta: ${cdiDate ?: "—"}",
                style = MaterialTheme.typography.bodySmall)
        }
        item { OutlinedTextField(months, { months = it; clearResults() }, label = { Text("Prazo do investimento (meses)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            OutlinedTextField(inflation, { inflation = it; clearResults() }, label = { Text("Inflação anual estimada (%)") },
                supportingText = { Text("IPCA 12 meses: ${"%.2f%%".format(Locale("pt", "BR"), ipcaAnnual)} ${if (ipcaStored == null) "(provisório)" else "(BCB)"} • referência: ${ipcaDate ?: "—"}") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        if (!compareAll) item { InfoCard("Imposto de renda estimado", "${"%.1f".format(Locale("pt", "BR"), taxPercent)}% • conforme tipo e prazo.") }
        item {
            Button(onClick = {
                try {
                    val amount = InputNumberParser.parse(principal)
                    val term = months.trim().toInt()
                    val rateValue = InputNumberParser.parse(rate)
                    val inflationValue = InputNumberParser.parse(inflation)
                    if (compareAll) {
                        comparison = InvestmentComparisonCalculator.calculate(
                            InvestmentComparisonInput(amount, term, indexer, rateValue, cdiAnnual, inflationValue),
                            updatedAt = lastUpdate.takeIf { it > 0L }
                        )
                        result = null
                    } else {
                        val annualRate = when(indexer) {
                            InvestmentIndexer.CDI -> cdiAnnual * rateValue / 100.0
                            InvestmentIndexer.IPCA -> ((1.0 + inflationValue / 100.0) * (1.0 + rateValue / 100.0) - 1.0) * 100.0
                            InvestmentIndexer.PREFIXADO -> rateValue
                        }
                        result = FixedIncomeCalculator.calculate(FixedIncomeInput(type, amount, 100.0, annualRate, term, inflationValue))
                        comparison = null
                    }
                    error = null
                } catch (exception: Exception) {
                    error = exception.message ?: "Confira os valores informados."
                    result = null; comparison = null
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (compareAll) "Comparar investimentos" else "Calcular investimento") }
        }
        if (error != null) item { Text(error!!, color = MaterialTheme.colorScheme.error) }
        comparison?.let { comp ->
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFDDF3E4))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Maior rendimento líquido: ${comp.best.type.label}", style = MaterialTheme.typography.titleMedium)
                        Text("Montante líquido: ${currency.format(comp.best.result.netAmount)}")
                        Text("Diferença para a opção menos rentável: ${currency.format(comp.differenceAmount)} (${"%.2f%%".format(Locale("pt", "BR"), comp.differencePercent)})")
                        Text("Taxa equivalente de CDB: ${"%.2f%% a.a.".format(Locale("pt", "BR"), comp.cdbEquivalentPercent)}")
                    }
                }
            }
            item { Text("Comparativo por rendimento líquido", style = MaterialTheme.typography.titleMedium) }
            items(comp.options) { option ->
                val rank = comp.options.indexOf(option)
                val bg = when {
                    rank == 0 -> androidx.compose.ui.graphics.Color(0xFFDDF3E4)
                    rank == comp.options.lastIndex -> androidx.compose.ui.graphics.Color(0xFFFFE0E0)
                    else -> androidx.compose.ui.graphics.Color(0xFFFFF1C2)
                }
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = bg)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${rank + 1}º • ${option.type.label}", style = MaterialTheme.typography.titleMedium)
                        Text("Montante líquido: ${currency.format(option.result.netAmount)}")
                        Text("Rendimento líquido: ${currency.format(option.result.netProfit)}")
                        Text("IR: ${currency.format(option.result.incomeTax)} • IOF: ${currency.format(option.result.iof)}")
                        Text("Taxa bruta equivalente: ${"%.2f%% a.a.".format(Locale("pt", "BR"), option.annualRatePercent)}")
                    }
                }
            }
            item { Text("Atualizado em: ${comp.updatedAt?.let { java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it)) } ?: "sem sincronização concluída; valores de referência provisórios"}", style = MaterialTheme.typography.bodySmall) }
        }
        result?.let { value ->
            item { Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = typeColor)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Premissas: ${type.label} • ${indexer.label} • $months meses")
                    Text("Taxa anual equivalente: ${"%.2f%%".format(Locale("pt", "BR"), value.annualRatePercent)}")
                }
            } }
            item { InfoCard("Montante bruto ao final do período", currency.format(value.grossAmount)) }
            item { InfoCard("Rendimento bruto total", currency.format(value.grossProfit)) }
            item { InfoCard("Rendimento bruto médio mensal", currency.format(value.grossMonthlyAverage)) }
            item { InfoCard("Rendimento bruto médio diário", currency.format(value.grossDailyAverage)) }
            item { InfoCard("IOF estimado", currency.format(value.iof)) }
            item { InfoCard("Imposto de renda estimado (${"%.1f".format(Locale("pt", "BR"), value.incomeTaxPercent)}%)", currency.format(value.incomeTax)) }
            item { InfoCard("Montante líquido ao final do período", currency.format(value.netAmount)) }
            item { InfoCard("Rendimento líquido total", currency.format(value.netProfit)) }
            item { InfoCard("Rendimento líquido médio mensal", currency.format(value.netMonthlyAverage)) }
            item { InfoCard("Rendimento líquido médio diário", currency.format(value.netDailyAverage)) }
            item { InfoCard("Rentabilidade líquida real mensal (após inflação)", "${"%.4f%%".format(Locale("pt", "BR"), value.realNetMonthlyReturnPercent)}") }
        }
        item {
            Text("Estimativas comparativas: taxas de referência são aplicadas às cinco modalidades para ilustrar o efeito tributário; não são ofertas de mercado. CDI é anualizado e projetado por meses. A simulação de Tesouro e poupança é simplificada e não contempla taxas, marcação a mercado, regras específicas ou liquidez. Valores provisórios são identificados e não substituem taxas oficiais atualizadas.",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BenefitsScreen(padding: PaddingValues) {
    val uriHandler = LocalUriHandler.current
    var query by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedTier by remember { mutableStateOf<String?>(null) }
    val brands = remember { BenefitCatalog.brands() }
    val categories = remember { BenefitCatalog.categories() }
    val tiers = remember { BenefitCatalog.tiers() }
    val filtered = remember(query, selectedBrand, selectedCategory, selectedTier) {
        BenefitCatalog.filter(query, selectedBrand, selectedCategory, selectedTier)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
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
        item { Text("Categoria do cartão", style = MaterialTheme.typography.labelLarge) }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedTier == null, onClick = { selectedTier = null }, label = { Text("Todas") })
                tiers.forEach { tier ->
                    FilterChip(selected = selectedTier == tier, onClick = { selectedTier = if (selectedTier == tier) null else tier }, label = { Text(tier) })
                }
            }
        }
        item { Text("Categoria do benefício", style = MaterialTheme.typography.labelLarge) }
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
                val benefitColor = when (benefit.brand) {
                    "Visa" -> androidx.compose.ui.graphics.Color(0xFFDCEBFF)
                    "Mastercard" -> androidx.compose.ui.graphics.Color(0xFFFFE2D9)
                    else -> androidx.compose.ui.graphics.Color(0xFFDDF3E4)
                }
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = benefitColor)) {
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
