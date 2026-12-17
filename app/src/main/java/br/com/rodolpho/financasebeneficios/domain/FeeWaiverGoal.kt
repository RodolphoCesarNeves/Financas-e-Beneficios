package br.com.rodolpho.financasebeneficios.domain

enum class FeeWaiverRequirement(val label: String) {
    SPENDING("Gastos no cartão"),
    INVESTMENT("Investimentos")
}

data class FeeWaiverGoal(
    val cardName: String,
    val requirement: FeeWaiverRequirement,
    val targetAmount: Double,
    val achievedAmount: Double,
    val period: String,
    val dueDate: String
)

data class FeeWaiverProgress(
    val remainingAmount: Double,
    val progressPercent: Double,
    val isAchieved: Boolean
)

object FeeWaiverGoalCalculator {
    fun calculate(goal: FeeWaiverGoal): FeeWaiverProgress {
        require(goal.cardName.isNotBlank()) { "Informe o cartão." }
        require(goal.targetAmount.isFinite() && goal.targetAmount > 0.0) {
            "A meta deve ser maior que zero."
        }
        require(goal.achievedAmount.isFinite() && goal.achievedAmount >= 0.0) {
            "O valor realizado não pode ser negativo."
        }
        require(goal.period.isNotBlank()) { "Informe o período de apuração." }

        val progress = (goal.achievedAmount / goal.targetAmount * 100.0).coerceIn(0.0, 100.0)
        return FeeWaiverProgress(
            remainingAmount = (goal.targetAmount - goal.achievedAmount).coerceAtLeast(0.0),
            progressPercent = progress,
            isAchieved = goal.achievedAmount >= goal.targetAmount
        )
    }
}
