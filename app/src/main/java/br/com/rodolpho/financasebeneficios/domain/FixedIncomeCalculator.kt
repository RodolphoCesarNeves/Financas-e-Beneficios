package br.com.rodolpho.financasebeneficios.domain

import kotlin.math.pow

enum class FixedIncomeType(val label: String) { CDB("CDB"), LCI("LCI"), LCA("LCA"), TESOURO_DIRETO("Tesouro Direto"), POUPANCA("Poupança") }

data class FixedIncomeInput(
    val type: FixedIncomeType,
    val principal: Double,
    val annualRatePercent: Double,
    val days: Int
)

data class FixedIncomeResult(
    val grossAmount: Double,
    val grossProfit: Double,
    val iof: Double,
    val incomeTax: Double,
    val netAmount: Double,
    val netProfit: Double,
    val effectiveNetReturnPercent: Double
)

/**
 * Estimativa para taxa anual efetiva fixa, capitalização por dias corridos/365.
 * Não é cotação de oferta nem motor de CDI/Tesouro; taxas e regras devem ser confirmadas.
 */
object FixedIncomeCalculator {
    private val iofPercentByDay = listOf(
        96.0, 93.0, 90.0, 86.0, 83.0, 80.0, 76.0, 73.0, 70.0, 66.0,
        63.0, 60.0, 56.0, 53.0, 50.0, 46.0, 43.0, 40.0, 36.0, 33.0,
        30.0, 26.0, 23.0, 20.0, 16.0, 13.0, 10.0, 6.0, 3.0, 0.0
    )

    fun calculate(input: FixedIncomeInput): FixedIncomeResult {
        require(input.principal > 0.0 && input.principal.isFinite()) { "Aplicação deve ser maior que zero." }
        require(input.annualRatePercent >= 0.0 && input.annualRatePercent.isFinite()) { "Taxa anual inválida." }
        require(input.days > 0) { "Prazo deve ser maior que zero." }

        val gross = input.principal * (1.0 + input.annualRatePercent / 100.0).pow(input.days / 365.0)
        val profit = (gross - input.principal).coerceAtLeast(0.0)
        val iofPercent = if (input.days < 30) iofPercentByDay[input.days - 1] else 0.0
        val taxable = input.type == FixedIncomeType.CDB || input.type == FixedIncomeType.TESOURO_DIRETO
        val iof = if (taxable) profit * iofPercent / 100.0 else 0.0
        val taxableProfit = (profit - iof).coerceAtLeast(0.0)
        val irPercent = when {
            input.days <= 180 -> 22.5
            input.days <= 360 -> 20.0
            input.days <= 720 -> 17.5
            else -> 15.0
        }
        val incomeTax = if (taxable) taxableProfit * irPercent / 100.0 else 0.0
        val net = gross - iof - incomeTax
        return FixedIncomeResult(
            grossAmount = gross,
            grossProfit = profit,
            iof = iof,
            incomeTax = incomeTax,
            netAmount = net,
            netProfit = net - input.principal,
            effectiveNetReturnPercent = (net / input.principal - 1.0) * 100.0
        )
    }
}
