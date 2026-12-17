package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class FeeWaiverGoalCalculatorTest {
    private fun goal(target: Double = 5000.0, achieved: Double = 2000.0) =
        FeeWaiverGoal("Cartão Black", FeeWaiverRequirement.SPENDING, target, achieved, "Mensal", "31/12/2026")

    @Test fun calculatesRemainingAmountAndProgress() {
        val result = FeeWaiverGoalCalculator.calculate(goal())
        assertEquals(3000.0, result.remainingAmount, 0.000001)
        assertEquals(40.0, result.progressPercent, 0.000001)
        assertFalse(result.isAchieved)
    }

    @Test fun marksGoalAsAchievedAtExactTarget() {
        val result = FeeWaiverGoalCalculator.calculate(goal(5000.0, 5000.0))
        assertEquals(0.0, result.remainingAmount, 0.0)
        assertEquals(100.0, result.progressPercent, 0.0)
        assertTrue(result.isAchieved)
    }

    @Test fun capsProgressAndRemainingAtZeroWhenTargetIsExceeded() {
        val result = FeeWaiverGoalCalculator.calculate(goal(5000.0, 6500.0))
        assertEquals(0.0, result.remainingAmount, 0.0)
        assertEquals(100.0, result.progressPercent, 0.0)
        assertTrue(result.isAchieved)
    }

    @Test fun supportsInvestmentRequirement() {
        val result = FeeWaiverGoalCalculator.calculate(
            FeeWaiverGoal("Visa Infinite", FeeWaiverRequirement.INVESTMENT, 50000.0, 25000.0, "Mensal", "")
        )
        assertEquals(50.0, result.progressPercent, 0.000001)
    }

    @Test fun rejectsInvalidGoals() {
        assertThrows(IllegalArgumentException::class.java) { FeeWaiverGoalCalculator.calculate(goal(0.0, 0.0)) }
        assertThrows(IllegalArgumentException::class.java) { FeeWaiverGoalCalculator.calculate(goal(5000.0, -1.0)) }
        assertThrows(IllegalArgumentException::class.java) {
            FeeWaiverGoalCalculator.calculate(goal().copy(cardName = " "))
        }
    }
}
