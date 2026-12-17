package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class FixedIncomeCalculatorTest {
    @Test fun lciAndLcaAreTaxExemptInThisEstimate() {
        val lci = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.LCI, 10000.0, 12.0, 365))
        val lca = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.LCA, 10000.0, 12.0, 365))
        assertEquals(lci.grossAmount, lci.netAmount, 0.000001)
        assertEquals(lca.grossAmount, lca.netAmount, 0.000001)
        assertEquals(0.0, lci.iof, 0.0)
        assertEquals(0.0, lca.incomeTax, 0.0)
    }

    @Test fun cdbAppliesIofBeforeIncomeTaxWithinFirstMonth() {
        val result = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.CDB, 10000.0, 12.0, 10))
        assertTrue(result.iof > 0.0)
        assertTrue(result.incomeTax > 0.0)
        assertTrue(result.netAmount < result.grossAmount)
    }

    @Test fun cdbHasNoIofAfterThirtyDays() {
        val result = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.CDB, 10000.0, 12.0, 30))
        assertEquals(0.0, result.iof, 0.0)
    }

    @Test fun longerTermUsesLowerIncomeTaxBracket() {
        val short = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.CDB, 10000.0, 12.0, 180))
        val long = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.CDB, 10000.0, 12.0, 721))
        val shortTaxRate = short.incomeTax / (short.grossProfit - short.iof) * 100.0
        val longTaxRate = long.incomeTax / (long.grossProfit - long.iof) * 100.0
        assertEquals(22.5, shortTaxRate, 0.000001)
        assertEquals(15.0, longTaxRate, 0.000001)
    }

    @Test fun savingsIsTaxExemptInThisEstimate() {
        val result = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.POUPANCA, 10000.0, 6.0, 365))
        assertEquals(result.grossAmount, result.netAmount, 0.000001)
        assertEquals(0.0, result.iof, 0.0)
        assertEquals(0.0, result.incomeTax, 0.0)
    }

    @Test fun treasuryUsesRegressiveIncomeTaxAndIof() {
        val result = FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.TESOURO_DIRETO, 10000.0, 12.0, 10))
        assertTrue(result.iof > 0.0)
        assertTrue(result.incomeTax > 0.0)
    }

    @Test fun rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.CDB, 0.0, 10.0, 365))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FixedIncomeCalculator.calculate(FixedIncomeInput(FixedIncomeType.LCI, 1000.0, 10.0, 0))
        }
    }
}
