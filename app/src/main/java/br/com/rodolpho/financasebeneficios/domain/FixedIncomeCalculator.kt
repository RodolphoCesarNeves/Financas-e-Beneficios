package br.com.rodolpho.financasebeneficios.domain

import kotlin.math.pow

enum class FixedIncomeType(val label: String) {
    CDB("CDB"), LCI("LCI"), LCA("LCA"), TESOURO_DIRETO("Tesouro Direto"), POUPANCA("Poupança")
}

data class FixedIncomeInput(
    val type: FixedIncomeType,
    val principal: Double,
    val cdiPercent: Double,
    val cdiAnnualPercent: Double,
    val months: Int,
    val annualInflationPercent: Double
)

data class FixedIncomeResult(
    val grossAmount: Double,
    val grossProfit: Double,
    val iof: Double,
    val incomeTax: Double,
    val netAmount: Double,
    val netProfit: Double,
    val effectiveNetReturnPercent: Double,
    val grossMonthlyAverage: Double,
    val grossDailyAverage: Double,
    val netMonthlyAverage: Double,
    val netDailyAverage: Double,
    val realNetMonthlyReturnPercent: Double,
    val incomeTaxPercent: Double,
    val annualRatePercent: Double
)

/** Simulação aproximada com CDI anual efetivo convertido em taxa anual equivalente.
 * CDI pós-fixado real é apurado diariamente; o resultado é uma projeção, não cotação.
 */
object FixedIncomeCalculator {
    private val iofPercentByDay = listOf(
        96.0, 93.0, 90.0, 86.0, 83.0, 80.0, 76.0, 73.0, 70.0, 66.0,
        63.0, 60.0, 56.0, 53.0, 50.0, 46.0, 43.0, 40.0, 36.0, 33.0,
        30.0, 26.0, 23.0, 20.0, 16.0, 13.0, 10.0, 6.0, 3.0, 0.0
    )

    fun incomeTaxPercent(type: FixedIncomeType, months: Int): Double {
        if (type == FixedIncomeType.LCI || type == FixedIncomeType.LCA || type == FixedIncomeType.POUPANCA) return 0.0
        val days = months * 30
        return when {
            days <= 180 -> 22.5
            days <= 360 -> 20.0
            days <= 720 -> 17.5
            else -> 15.0
        }
    }

    fun calculate(input: FixedIncomeInput): FixedIncomeResult {
        require(input.principal > 0.0 && input.principal.isFinite()) { "Aplicação deve ser maior que zero." }
        require(input.cdiPercent >= 0.0 && input.cdiPercent.isFinite()) { "Percentual do CDI inválido." }
        require(input.cdiAnnualPercent >= 0.0 && input.cdiAnnualPercent.isFinite()) { "CDI anual inválido." }
        require(input.months > 0) { "Prazo deve ser maior que zero." }
        require(input.annualInflationPercent > -100.0 && input.annualInflationPercent.isFinite()) { "Inflação anual inválida." }

        val annualRate = input.cdiAnnualPercent * input.cdiPercent / 100.0
        val months = input.months
        val days = months * 30
        val monthlyRate = (1.0 + annualRate / 100.0).pow(1.0 / 12.0) - 1.0
        val gross = input.principal * (1.0 + monthlyRate).pow(months)
        val profit = (gross - input.principal).coerceAtLeast(0.0)
        val taxable = input.type == FixedIncomeType.CDB || input.type == FixedIncomeType.TESOURO_DIRETO
        val iofPercent = if (days in 1..29) iofPercentByDay[days - 1] else 0.0
        val iof = if (taxable) profit * iofPercent / 100.0 else 0.0
        val taxPercent = incomeTaxPercent(input.type, months)
        val incomeTax = (profit - iof).coerceAtLeast(0.0) * taxPercent / 100.0
        val net = gross - iof - incomeTax
        val netProfit = net - input.principal
        val inflationMonthly = (1.0 + input.annualInflationPercent / 100.0).pow(1.0 / 12.0) - 1.0
        val realMonthly = if (net > 0.0) {
            ((net / input.principal).pow(1.0 / months) / (1.0 + inflationMonthly) - 1.0) * 100.0
        } else 0.0
        val totalDays = months * 30.0

        return FixedIncomeResult(
            grossAmount = gross,
            grossProfit = profit,
            iof = iof,
            incomeTax = incomeTax,
            netAmount = net,
            netProfit = netProfit,
            effectiveNetReturnPercent = (net / input.principal - 1.0) * 100.0,
            grossMonthlyAverage = profit / months,
            grossDailyAverage = profit / totalDays,
            netMonthlyAverage = netProfit / months,
            netDailyAverage = netProfit / totalDays,
            realNetMonthlyReturnPercent = realMonthly,
            incomeTaxPercent = taxPercent,
            annualRatePercent = annualRate
        )
    }
}
