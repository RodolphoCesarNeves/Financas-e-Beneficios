package br.com.rodolpho.financasebeneficios.domain

import kotlin.math.pow

enum class InvestmentIndexer(val label: String) {
    CDI("CDI"), IPCA("IPCA + taxa real"), PREFIXADO("Prefixado")
}

data class InvestmentComparisonInput(
    val principal: Double,
    val months: Int,
    val indexer: InvestmentIndexer,
    val rate: Double,
    val cdiAnnualPercent: Double,
    val ipcaAnnualPercent: Double
)

data class InvestmentOptionResult(
    val type: FixedIncomeType,
    val annualRatePercent: Double,
    val result: FixedIncomeResult
)

data class InvestmentComparisonResult(
    val options: List<InvestmentOptionResult>,
    val best: InvestmentOptionResult,
    val worst: InvestmentOptionResult,
    val differenceAmount: Double,
    val differencePercent: Double,
    val cdbEquivalentPercent: Double,
    val updatedAt: Long?
)

/** Comparativo estimado; todas as opções usam a mesma premissa de indexador informada. */
object InvestmentComparisonCalculator {
    fun calculate(input: InvestmentComparisonInput, updatedAt: Long? = null): InvestmentComparisonResult {
        require(input.principal > 0.0 && input.principal.isFinite())
        require(input.months > 0)
        require(input.rate >= 0.0 && input.rate.isFinite())
        require(input.cdiAnnualPercent >= 0.0 && input.cdiAnnualPercent.isFinite())
        require(input.ipcaAnnualPercent > -100.0 && input.ipcaAnnualPercent.isFinite())

        val annualRate = when (input.indexer) {
            InvestmentIndexer.CDI -> input.cdiAnnualPercent * input.rate / 100.0
            InvestmentIndexer.IPCA -> ((1.0 + input.ipcaAnnualPercent / 100.0) * (1.0 + input.rate / 100.0) - 1.0) * 100.0
            InvestmentIndexer.PREFIXADO -> input.rate
        }
        val types = listOf(
            FixedIncomeType.CDB, FixedIncomeType.LCI, FixedIncomeType.LCA,
            FixedIncomeType.TESOURO_DIRETO, FixedIncomeType.POUPANCA
        )
        val options = types.map { type ->
            val calculated = FixedIncomeCalculator.calculate(
                FixedIncomeInput(type, input.principal, 100.0, annualRate, input.months, input.ipcaAnnualPercent)
            )
            InvestmentOptionResult(type, annualRate, calculated)
        }.sortedByDescending { it.result.netAmount }
        val best = options.first()
        val worst = options.last()
        val difference = best.result.netAmount - worst.result.netAmount
        val cdbNet = options.first { it.type == FixedIncomeType.CDB }.result.netAmount
        val cdbEquivalent = if (input.indexer == InvestmentIndexer.CDI && input.cdiAnnualPercent > 0.0) {
            annualRate / input.cdiAnnualPercent * 100.0
        } else {
            // Equivalent gross annual CDB rate found by bisection against the best net amount.
            var low = 0.0
            var high = 1000.0
            repeat(80) {
                val mid = (low + high) / 2.0
                val candidate = FixedIncomeCalculator.calculate(
                    FixedIncomeInput(FixedIncomeType.CDB, input.principal, 100.0, mid, input.months, input.ipcaAnnualPercent)
                ).netAmount
                if (candidate < best.result.netAmount) low = mid else high = mid
            }
            high
        }
        return InvestmentComparisonResult(
            options, best, worst, difference,
            if (worst.result.netAmount > 0.0) difference / worst.result.netAmount * 100.0 else 0.0,
            cdbEquivalent, updatedAt
        )
    }
}
