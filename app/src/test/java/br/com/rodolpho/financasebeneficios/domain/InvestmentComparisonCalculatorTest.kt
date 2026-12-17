package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InvestmentComparisonCalculatorTest {
    @Test fun comparesAllProductsByNetAmount() {
        val result = InvestmentComparisonCalculator.calculate(
            InvestmentComparisonInput(10000.0, 24, InvestmentIndexer.CDI, 100.0, 13.0, 4.5),
            updatedAt = 123L
        )
        assertEquals(5, result.options.size)
        val netAmounts = result.options.map { it.result.netAmount }
        assertEquals(netAmounts.maxOrNull()!!, result.best.result.netAmount, 0.000001)
        assertEquals(netAmounts.minOrNull()!!, result.worst.result.netAmount, 0.000001)
        assertTrue(result.options.zipWithNext().all { (left, right) ->
            left.result.netAmount >= right.result.netAmount
        })
        assertTrue(result.differenceAmount >= 0.0)
        assertEquals(123L, result.updatedAt)
    }

    @Test fun cdbEquivalentMatchesBestTaxExemptNetResultEvenWhenUsingCdi() {
        val input = InvestmentComparisonInput(10000.0, 24, InvestmentIndexer.CDI, 100.0, 13.0, 4.5)
        val result = InvestmentComparisonCalculator.calculate(input)
        assertTrue(result.best.type == FixedIncomeType.LCI || result.best.type == FixedIncomeType.LCA)
        assertTrue(result.cdbEquivalentPercent > input.cdiAnnualPercent)

        val equivalentCdb = FixedIncomeCalculator.calculate(
            FixedIncomeInput(
                FixedIncomeType.CDB, input.principal, 100.0,
                result.cdbEquivalentPercent, input.months, input.ipcaAnnualPercent
            )
        )
        assertEquals(result.best.result.netAmount, equivalentCdb.netAmount, 0.000001)
    }

    @Test fun treasuryWinsWhenNetAmountsTieToTheCent() {
        val result = InvestmentComparisonCalculator.calculate(
            InvestmentComparisonInput(10000.0, 12, InvestmentIndexer.PREFIXADO, 0.0, 0.0, 0.0)
        )
        assertTrue(result.options.indexOfFirst { it.type == FixedIncomeType.TESOURO_DIRETO } < result.options.indexOfFirst { it.type == FixedIncomeType.CDB })
    }

    @Test fun ipcaPlusRateIsCompounded() {
        val result = InvestmentComparisonCalculator.calculate(
            InvestmentComparisonInput(10000.0, 12, InvestmentIndexer.IPCA, 6.0, 13.0, 4.0)
        )
        assertTrue(result.options.filter { it.type != FixedIncomeType.POUPANCA }.all { kotlin.math.abs(it.annualRatePercent - 10.24) < 0.0001 })
    }

    @Test fun prefixRateIsUsedAsAnnualEffectiveRate() {
        val result = InvestmentComparisonCalculator.calculate(
            InvestmentComparisonInput(10000.0, 12, InvestmentIndexer.PREFIXADO, 12.5, 13.0, 4.0)
        )
        assertTrue(result.options.filter { it.type != FixedIncomeType.POUPANCA }.all { kotlin.math.abs(it.annualRatePercent - 12.5) < 0.0001 })
    }
}
