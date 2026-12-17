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
    val checkedOn: String? = null
)

object CardCatalog {
    fun filter(cards: List<CreditCard>, query: String = "", brand: String? = null, issuer: String? = null): List<CreditCard> {
        val q = query.trim().lowercase()
        return cards.filter { card ->
            val matchesQuery = q.isEmpty() || listOfNotNull(card.name, card.issuer, card.brand, card.tier, card.feeCost)
                .any { it.lowercase().contains(q) }
            val matchesBrand = brand.isNullOrBlank() || card.brand.equals(brand, ignoreCase = true)
            val matchesIssuer = issuer.isNullOrBlank() || card.issuer.equals(issuer, ignoreCase = true)
            matchesQuery && matchesBrand && matchesIssuer
        }.sortedWith(compareBy<CreditCard> { it.issuer.orEmpty().lowercase() }.thenBy { it.name.lowercase() })
    }

    fun brands(cards: List<CreditCard>): List<String> =
        cards.mapNotNull { it.brand?.takeIf(String::isNotBlank) }.distinctBy { it.lowercase() }.sorted()

    fun issuers(cards: List<CreditCard>): List<String> =
        cards.mapNotNull { it.issuer?.takeIf(String::isNotBlank) }.distinctBy { it.lowercase() }.sorted()
}