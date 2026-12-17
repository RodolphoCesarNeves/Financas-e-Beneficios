package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardCatalogTest {
    private val cards = listOf(
        CreditCard("Cartão Alfa", "Banco A", "VISA", "Infinite", "Sim", "R$ 1.200"),
        CreditCard("Cartão Beta", "Banco B", "MASTER", "Black", "Não", null),
        CreditCard("Cartão Gama", "Banco A", "VISA", "Gold", "Não", null)
    )

    @Test fun searchMatchesNameIssuerAndFee() {
        assertEquals(1, CardCatalog.filter(cards, query = "alfa").size)
        assertEquals(2, CardCatalog.filter(cards, query = "Banco A").size)
        assertEquals(1, CardCatalog.filter(cards, query = "1.200").size)
    }

    @Test fun filtersCanBeCombined() {
        val result = CardCatalog.filter(cards, brand = "VISA", issuer = "Banco A")
        assertEquals(2, result.size)
        assertTrue(result.all { it.brand == "VISA" && it.issuer == "Banco A" })
    }

    @Test fun filtersByTierAndKeepsUnknownFeeDataAvailable() {
        val result = CardCatalog.filter(cards, tier = "Black")
        assertEquals(1, result.size)
        assertEquals("Cartão Beta", result.first().name)
    }

    @Test fun filtersCardsByAnnualFeeStatusAndWaiver() {
        val verifiedFree = cards[1].copy(sourceUrl = "https://issuer.example/card", checkedOn = "16/12/2026")
        val verifiedPaid = cards[0].copy(sourceUrl = "https://issuer.example/card", checkedOn = "16/12/2026")
        val verifiedWaiver = CreditCard("Cartão Delta", "Banco D", "VISA", "Black", "Sim", "R$ 600", feeWaiver = "Gasto mensal de R$ 5 mil", sourceUrl = "https://issuer.example/card", checkedOn = "16/12/2026")
        val unverified = cards[2]
        val cardsWithWaiver = listOf(verifiedFree, verifiedPaid, verifiedWaiver, unverified)
        assertEquals(1, CardCatalog.filter(cardsWithWaiver, feeStatus = "Sem anuidade").size)
        assertEquals(1, CardCatalog.filter(cardsWithWaiver, feeStatus = "Com possibilidade de isenção").size)
        assertEquals(1, CardCatalog.filter(cardsWithWaiver, feeStatus = "Com anuidade").size)
        assertEquals(1, CardCatalog.filter(cardsWithWaiver, feeStatus = "Não informado").size)
    }

    @Test fun blankQueryReturnsAllAndBrandListIsDistinct() {
        assertEquals(3, CardCatalog.filter(cards, query = " ").size)
        assertEquals(listOf("MASTER", "VISA"), CardCatalog.brands(cards))
    }
}