package br.com.rodolpho.financasebeneficios.data

import br.com.rodolpho.financasebeneficios.domain.CreditCard
import org.json.JSONObject

object CardCatalogJson {
    fun parse(json: String): List<CreditCard> {
        val cards = JSONObject(json).getJSONArray("cards")
        return buildList {
            for (i in 0 until cards.length()) {
                val item = cards.getJSONObject(i)
                val name = item.optString("name").trim()
                if (name.isBlank()) continue
                add(CreditCard(name, item.stringOrNull("issuer"), item.stringOrNull("brand"),
                    item.stringOrNull("tier"), item.stringOrNull("annualFee"), item.stringOrNull("feeCost"),
                    item.stringOrNull("acquisition"), item.stringOrNull("feeWaiver"),
                    item.stringOrNull("sourceUrl"), item.stringOrNull("checkedOn"), item.stringOrNull("benefitsSummary"), item.stringOrNull("loungeVisits")))
            }
        }
    }

    private fun JSONObject.stringOrNull(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() && it != "null" }
}