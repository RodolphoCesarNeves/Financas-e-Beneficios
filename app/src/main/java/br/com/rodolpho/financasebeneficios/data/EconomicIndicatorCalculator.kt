package br.com.rodolpho.financasebeneficios.data

object EconomicIndicatorCalculator {
    /**
     * Compõe as variações mensais do IPCA para obter o acumulado de 12 meses.
     * Os valores recebidos são percentuais mensais, conforme SGS série 433.
     */
    fun ipcaAccumulated12Months(monthlyPercentages: List<Double>): Double {
        require(monthlyPercentages.size == 12) { "São necessárias exatamente 12 variações mensais." }
        require(monthlyPercentages.all { it.isFinite() && it > -100.0 }) {
            "As variações mensais do IPCA devem ser finitas e maiores que -100%."
        }
        return (monthlyPercentages.fold(1.0) { acc, value ->
            acc * (1.0 + value / 100.0)
        } - 1.0) * 100.0
    }
}
