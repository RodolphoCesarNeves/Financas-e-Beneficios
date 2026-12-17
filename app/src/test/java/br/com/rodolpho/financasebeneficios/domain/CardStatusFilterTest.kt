package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardStatusFilterTest {
    @Test fun noStatusFiltersIncludeEveryCard() {
        assertTrue(CardStatusFilter.matches(false, false, false, false))
        assertTrue(CardStatusFilter.matches(true, true, false, false))
    }

    @Test fun favoriteFilterIncludesOnlyFavorites() {
        assertTrue(CardStatusFilter.matches(true, false, true, false))
        assertFalse(CardStatusFilter.matches(false, false, true, false))
    }

    @Test fun acquiredFilterIncludesOnlyAcquiredCards() {
        assertTrue(CardStatusFilter.matches(false, true, false, true))
        assertFalse(CardStatusFilter.matches(false, false, false, true))
    }

    @Test fun combinedFiltersRequireBothStatuses() {
        assertTrue(CardStatusFilter.matches(true, true, true, true))
        assertFalse(CardStatusFilter.matches(true, false, true, true))
        assertFalse(CardStatusFilter.matches(false, true, true, true))
    }
}
