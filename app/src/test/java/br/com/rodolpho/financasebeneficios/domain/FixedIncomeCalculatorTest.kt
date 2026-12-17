package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class FixedIncomeCalculatorTest {
    private fun input(type: FixedIncomeType, months: Int, cdiPercent: Double = 100.0) =
        FixedIncomeInput(type, 10000.0, cdiPercent, 10.0, months, 4.5)

    @Test fun lciAndLcaAreTaxExemptInThisEstimate() {
        val lci = FixedIncomeCalculator.calculate(input(FixedIncomeType.LCI, 12))
        val lca = FixedIncomeCalculator.calculate(input(FixedIncomeType.LCA, 12))
        assertEquals(lci.grossAmount, lci.netAmount, 0.000001)
        assertEquals(lca.grossAmount, lca.netAmount, 0.000001)
        assertEquals(0.0, lci.incomeTax, 0.0)
        assertEquals(0.0, lca.incomeTax, 0.0)
    }

    @Test fun cdbTaxRateFollowsTermBrackets() {
        assertEquals(22.5, FixedIncomeCalculator.incomeTaxPercent(FixedIncomeType.CDB, 6), 0.0)
        assertEquals(20.0, FixedIncomeCalculator.incomeTaxPercent(FixedIncomeType.CDB, 12), 0.0)
        assertEquals(17.5, FixedIncomeCalculator.incomeTaxPercent(FixedIncomeType.CDB, 18), 0.0)
        assertEquals(15.0, FixedIncomeCalculator.incomeTaxPercent(FixedIncomeType.CDB, 25), 0.0)
    }

    @Test fun percentageOfCdiScalesAnnualEquivalent() {
        val full = FixedIncomeCalculator.calculate(input(FixedIncomeType.CDB, 12, 100.0))
        val ninety = FixedIncomeCalculator.calculate(input(FixedIncomeType.CDB, 12, 90.0))
        assertEquals(10.0, full.annualRatePercent, 0.000001)
        assertEquals(9.0, ninety.annualRatePercent, 0.000001)
        assertTrue(full.grossAmount > ninety.grossAmount)
    }

    @Test fun returnsMonthlyAndDailyAveragesAndRealMonthlyReturn() {
        val result = FixedIncomeCalculator.calculate(input(FixedIncomeType.CDB, 12))
        assertEquals(result.grossProfit / 12.0, result.grossMonthlyAverage, 0.000001)
        assertEquals(result.grossProfit / 360.0, result.grossDailyAverage, 0.000001)
        assertEquals(result.netProfit / 12.0, result.netMonthlyAverage, 0.000001)
        assertEquals(result.netProfit / 360.0, result.netDailyAverage, 0.000001)
        assertTrue(result.realNetMonthlyReturnPercent < result.netMonthlyAverage)
    }

    @Test fun savingsAndLciLcaAreTaxExemptInThisEstimate() {
        val result = FixedIncomeCalculator.calculate(input(FixedIncomeType.POUPANCA, 12))
        assertEquals(result.grossAmount, result.netAmount, 0.000001)
        assertEquals(0.0, result.incomeTax, 0.0)
    }

    @Test fun savingsUsesItsOwnMonthlyRateRegardlessOfCdiPercentage() {
        val lowCdiPercent = FixedIncomeCalculator.calculate(input(FixedIncomeType.POUPANCA, 12, 10.0))
        val highCdiPercent = FixedIncomeCalculator.calculate(input(FixedIncomeType.POUPANCA, 12, 150.0))
        assertEquals(lowCdiPercent.netAmount, highCdiPercent.netAmount, 0.000001)
        assertEquals(6.167781186, lowCdiPercent.annualRatePercent, 0.00001)
    }

    @Test fun rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            FixedIncomeCalculator.calculate(input(FixedIncomeType.CDB, 0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FixedIncomeCalculator.calculate(input(FixedIncomeType.LCI, 12).copy(principal = 0.0))
        }
    }
}
