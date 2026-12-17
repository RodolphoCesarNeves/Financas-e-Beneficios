package br.com.rodolpho.financasebeneficios.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CardCatalogJsonTest {
    @Test fun parsesCardBenefitsAndLoungeVisits() {
        val cards = CardCatalogJson.parse(
            """{"cards":[{"name":"Cartão Exemplo","issuer":"Banco Exemplo","brand":"Visa","tier":"Infinite","annualFee":"Sim","loungeVisits":"6 acessos/ano","benefitsSummary":"Streaming e concierge"}]}"""
        )
        assertEquals(1, cards.size)
        assertEquals("6 acessos/ano", cards.single().loungeVisits)
        assertEquals("Streaming e concierge", cards.single().benefitsSummary)
    }

    @Test fun ignoresCardsWithoutNames() {
        assertEquals(0, CardCatalogJson.parse("""{"cards":[{"name":" "},{"issuer":"Banco"}]}""").size)
    }

    @Test fun missingOptionalBenefitsRemainNull() {
        val card = CardCatalogJson.parse("""{"cards":[{"name":"Cartão","issuer":"Banco"}]}""").single()
        assertNull(card.loungeVisits)
        assertNull(card.benefitsSummary)
    }
}
