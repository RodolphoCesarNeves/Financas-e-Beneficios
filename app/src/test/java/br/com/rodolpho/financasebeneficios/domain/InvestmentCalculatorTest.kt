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

    @Test
    fun rejectsNonFiniteInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(Double.POSITIVE_INFINITY, 0.0, 10.0, 12))
        }
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(100.0, Double.NaN, 10.0, 12))
        }
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(100.0, 0.0, Double.POSITIVE_INFINITY, 12))
        }
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(100.0, 0.0, 10.0, 12, annualInflationPercent = Double.NaN))
        }
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(100.0, 0.0, 10.0, 12, incomeTaxPercent = Double.POSITIVE_INFINITY))
        }
    }

    @Test
    fun rejectsOverflowingSimulationResults() {
        assertThrows(IllegalArgumentException::class.java) {
            InvestmentCalculator.calculate(InvestmentInput(Double.MAX_VALUE, Double.MAX_VALUE, 0.0, 2, 0.0, 0.0))
        }
    }
}
