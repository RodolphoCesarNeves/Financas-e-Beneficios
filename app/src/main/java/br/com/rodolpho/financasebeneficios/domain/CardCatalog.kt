package br.com.rodolpho.financasebeneficios.domain

data class CreditCard(
    val name: String,
    val issuer: String?,
    val brand: String?,
    val tier: String?,
    val annualFee: String?,
    val feeCost: String?,
    val acquisition: String? = null,
    val feeWaiver: String? = null,
    val sourceUrl: String? = null,
    val checkedOn: String? = null,
    val benefitsSummary: String? = null,
    val loungeVisits: String? = null
)

object CardCatalog {
    fun filter(cards: List<CreditCard>, query: String = "", brand: String? = null, issuer: String? = null, tier: String? = null, feeStatus: String? = null): List<CreditCard> {
        val q = query.trim().lowercase()
        return cards.filter { card ->
            val matchesQuery = q.isEmpty() || listOfNotNull(card.name, card.issuer, card.brand, card.tier, card.feeCost)
                .any { it.lowercase().contains(q) }
            val matchesBrand = brand.isNullOrBlank() || card.brand.equals(brand, ignoreCase = true)
            val matchesIssuer = issuer.isNullOrBlank() || card.issuer.equals(issuer, ignoreCase = true)
            val matchesTier = tier.isNullOrBlank() || card.tier.equals(tier, ignoreCase = true)
            val fee = card.annualFee.orEmpty().lowercase()
            val hasWaiver = !card.feeWaiver.isNullOrBlank()
            val feeVerified = !card.sourceUrl.isNullOrBlank() && !card.checkedOn.isNullOrBlank()
            val matchesFee = when (feeStatus) {
                "Sem anuidade" -> feeVerified && (fee.contains("não") || fee.contains("isenta"))
                "Com anuidade" -> feeVerified && fee.contains("sim") && !hasWaiver
                "Com possibilidade de isenção" -> feeVerified && fee.contains("sim") && hasWaiver
                "Não informado" -> !feeVerified || fee.isBlank() || fee.contains("não informado") || fee.contains("depende")
                else -> true
            }
            matchesQuery && matchesBrand && matchesIssuer && matchesTier && matchesFee
        }.sortedWith(compareBy<CreditCard> { it.issuer.orEmpty().lowercase() }.thenBy { it.name.lowercase() })
    }

    fun brands(cards: List<CreditCard>): List<String> =
        cards.mapNotNull { it.brand?.takeIf(String::isNotBlank) }.distinctBy { it.lowercase() }.sorted()

    fun issuers(cards: List<CreditCard>): List<String> =
        cards.mapNotNull { it.issuer?.takeIf(String::isNotBlank) }.distinctBy { it.lowercase() }.sorted()

    fun tiers(cards: List<CreditCard>): List<String> =
        cards.mapNotNull { it.tier?.takeIf(String::isNotBlank) }.distinctBy { it.lowercase() }.sorted()
}