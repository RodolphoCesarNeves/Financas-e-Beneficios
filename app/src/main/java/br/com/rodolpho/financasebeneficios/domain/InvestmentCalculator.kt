package br.com.rodolpho.financasebeneficios.domain

import kotlin.math.pow

data class InvestmentInput(
    val initialAmount: Double,
    val monthlyContribution: Double,
    val annualRatePercent: Double,
    val months: Int,
    val incomeTaxPercent: Double = 15.0,
    val annualInflationPercent: Double = 0.0
)

data class InvestmentResult(
    val totalInvested: Double,
    val grossAmount: Double,
    val grossProfit: Double,
    val estimatedTax: Double,
    val netAmount: Double,
    val netProfit: Double,
    val realAnnualizedReturnPercent: Double
)

/**
 * Motor introdutório para taxa efetiva anual fixa e aportes no fim de cada mês.
 * Não representa ainda regras específicas de CDI diário, Tesouro, fundos, FGTS ou poupança.
 */
object InvestmentCalculator {
    fun calculate(input: InvestmentInput): InvestmentResult {
        require(input.initialAmount >= 0.0 && input.initialAmount.isFinite()) { "Valor inicial inválido." }
        require(input.monthlyContribution >= 0.0 && input.monthlyContribution.isFinite()) { "Aporte mensal inválido." }
        require(input.annualRatePercent > -100.0 && input.annualRatePercent.isFinite()) { "Taxa anual inválida." }
        require(input.months > 0) { "Prazo deve ser maior que zero." }
        require(input.incomeTaxPercent in 0.0..100.0 && input.incomeTaxPercent.isFinite()) { "Alíquota inválida." }
        require(input.annualInflationPercent > -100.0 && input.annualInflationPercent.isFinite()) { "Inflação inválida." }

        val monthlyRate = (1.0 + input.annualRatePercent / 100.0).pow(1.0 / 12.0) - 1.0
        var balance = input.initialAmount
        repeat(input.months) {
            balance *= (1.0 + monthlyRate)
            balance += input.monthlyContribution
            require(balance.isFinite()) { "Resultado da simulação excede o limite numérico." }
        }
        val invested = input.initialAmount + input.monthlyContribution * input.months
        require(invested.isFinite()) { "Total investido excede o limite numérico." }
        val profit = (balance - invested).coerceAtLeast(0.0)
        val tax = profit * input.incomeTaxPercent / 100.0
        val net = balance - tax
        val years = input.months / 12.0
        val inflationFactor = (1.0 + input.annualInflationPercent / 100.0).pow(years)
        val realNet = net / inflationFactor
        val realAnnualized = if (years > 0.0 && invested > 0.0) {
            ((realNet / invested).pow(1.0 / years) - 1.0) * 100.0
        } else 0.0
        require(tax.isFinite() && net.isFinite() && realAnnualized.isFinite()) {
            "Resultado da simulação excede o limite numérico."
        }

        return InvestmentResult(
            totalInvested = invested,
            grossAmount = balance,
            grossProfit = balance - invested,
            estimatedTax = tax,
            netAmount = net,
            netProfit = net - invested,
            realAnnualizedReturnPercent = realAnnualized
        )
    }
}
