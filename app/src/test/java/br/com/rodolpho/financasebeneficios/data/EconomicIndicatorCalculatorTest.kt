package br.com.rodolpho.financasebeneficios.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EconomicIndicatorCalculatorTest {
    @Test
    fun composesTwelveMonthlyInflationRates() {
        val result = EconomicIndicatorCalculator.ipcaAccumulated12Months(List(12) { 0.5 })
        val expected = (1.005.pow(12) - 1.0) * 100.0
        assertEquals(expected, result, 0.0000001)
    }

    @Test
    fun rejectsIncompleteSeries() {
        assertThrows(IllegalArgumentException::class.java) {
            EconomicIndicatorCalculator.ipcaAccumulated12Months(List(11) { 0.5 })
        }
    }

    @Test
    fun rejectsInvalidMonthlyRate() {
        assertThrows(IllegalArgumentException::class.java) {
            EconomicIndicatorCalculator.ipcaAccumulated12Months(List(12) { if (it == 4) -100.0 else 0.2 })
        }
    }

    private fun Double.pow(exponent: Int): Double = kotlin.math.pow(this, exponent.toDouble())
}
