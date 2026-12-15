package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class InvestmentCalculatorTest {
    @Test
    fun zeroRateAccumulatesPrincipalAndContributions() {
        val result = InvestmentCalculator.calculate(InvestmentInput(1000.0, 100.0, 0.0, 12, 0.0, 0.0))
        assertEquals(2200.0, result.totalInvested, 0.0001)
        assertEquals(2200.0, result.grossAmount, 0.0001)
        assertEquals(0.0, result.netProfit, 0.0001)
    }

    @Test
    fun positiveRateProducesPositiveGrossProfit() {
        val result = InvestmentCalculator.calculate(InvestmentInput(10000.0, 500.0, 12.0, 12, 15.0, 4.0))
        assertEquals(16000.0, result.totalInvested, 0.0001)
        assert(result.grossAmount > result.totalInvested)
        assert(result.estimatedTax > 0.0)
        assert(result.netAmount < result.grossAmount)
    }

    @Test
    fun invalidDurationIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(100.0, 0.0, 10.0, 0))
        }
    }

    @Test
    fun negativePrincipalIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(-1.0, 0.0, 10.0, 12))
        }
    }
}
