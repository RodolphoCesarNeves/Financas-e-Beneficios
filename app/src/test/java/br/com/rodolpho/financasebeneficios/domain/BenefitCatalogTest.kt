package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BenefitCatalogTest {
    @Test fun includesTheThreeCardNetworks() {
        assertEquals(setOf("Visa", "Mastercard", "Elo"), BenefitCatalog.brands().toSet())
    }

    @Test fun filtersByBrandAndCategory() {
        val visaTravel = BenefitCatalog.filter(brand = "Visa", category = "Viagem")
        assertTrue(visaTravel.isNotEmpty())
        assertTrue(visaTravel.all { it.brand == "Visa" && it.category == "Viagem" })
    }

    @Test fun searchesAcrossBenefitNamesAndDescriptions() {
        assertTrue(BenefitCatalog.filter(query = "Priority Pass").any { it.brand == "Elo" })
        assertTrue(BenefitCatalog.filter(query = "concierge").size >= 2)
    }

    @Test fun expandedCatalogIncludesTravelProtectionsAcrossNetworks() {
        assertTrue(BenefitCatalog.all().size >= 25)
        assertTrue(BenefitCatalog.filter(query = "atraso de bagagem").isNotEmpty())
        assertTrue(BenefitCatalog.filter(query = "Transfer Aeroporto", brand = "Elo").isNotEmpty())
    }

    @Test fun filtersBenefitsByCardTier() {
        assertTrue(BenefitCatalog.filter(brand = "Visa", tier = "Infinite").isNotEmpty())
        assertTrue(BenefitCatalog.filter(brand = "Mastercard", tier = "Black").isNotEmpty())
    }

    @Test fun everyBenefitHasOfficialSourceAndEligibilityNote() {
        assertTrue(BenefitCatalog.all().all {
            it.sourceUrl.startsWith("https://") && it.sourceName.isNotBlank() &&
                it.checkedOn.isNotBlank() && it.eligibility.isNotBlank()
        })
    }
}
