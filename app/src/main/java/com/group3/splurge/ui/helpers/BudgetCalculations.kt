package com.group3.splurge.ui.helpers

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import kotlin.math.abs

const val APPROACHING_MAX_THRESHOLD = 0.85

enum class BudgetCardStatus {
    BELOW_MIN,
    IN_GOAL,
    APPROACHING_MAX,
    OVER_BUDGET
}

fun calculateBudgetCardStatus(
    spentAmount: Double,
    budgetMinAmount: Double,
    budgetMaxAmount: Double
): BudgetCardStatus {
    if (budgetMaxAmount <= 0) return BudgetCardStatus.IN_GOAL
    return when {
        spentAmount > budgetMaxAmount -> BudgetCardStatus.OVER_BUDGET
        spentAmount < budgetMinAmount -> BudgetCardStatus.BELOW_MIN
        spentAmount >= budgetMaxAmount * APPROACHING_MAX_THRESHOLD -> BudgetCardStatus.APPROACHING_MAX
        else -> BudgetCardStatus.IN_GOAL
    }
}

fun calculateTotalBudgetStatus(
    totalSpent: Double,
    totalBudget: Double
): BudgetCardStatus {
    if (totalBudget <= 0) return BudgetCardStatus.IN_GOAL
    return when {
        totalSpent > totalBudget -> BudgetCardStatus.OVER_BUDGET
        totalSpent >= totalBudget * APPROACHING_MAX_THRESHOLD -> BudgetCardStatus.APPROACHING_MAX
        else -> BudgetCardStatus.IN_GOAL
    }
}

val BudgetApproachingColor = Color(0xFFF59E0B)

@Composable
fun budgetStatusColor(
    status: BudgetCardStatus,
    categoryColor: Color = MaterialTheme.colorScheme.primary
): Color = when (status) {
    BudgetCardStatus.OVER_BUDGET -> MaterialTheme.colorScheme.error
    BudgetCardStatus.BELOW_MIN -> MaterialTheme.colorScheme.tertiary
    BudgetCardStatus.APPROACHING_MAX -> BudgetApproachingColor
    BudgetCardStatus.IN_GOAL -> categoryColor
}

fun budgetCardStatusText(
    status: BudgetCardStatus,
    spentAmount: Double,
    budgetMaxAmount: Double
): String {
    val remaining = budgetMaxAmount - spentAmount
    return when (status) {
        BudgetCardStatus.OVER_BUDGET -> "R${abs(remaining).toInt()} over limit"
        BudgetCardStatus.BELOW_MIN -> "Below minimum goal"
        BudgetCardStatus.APPROACHING_MAX -> "Approaching max · R${remaining.toInt()} left"
        BudgetCardStatus.IN_GOAL -> "R${remaining.toInt()} remaining"
    }
}

fun budgetTotalRemainingText(
    status: BudgetCardStatus,
    totalSpent: Double,
    totalBudget: Double
): String {
    val remaining = totalBudget - totalSpent
    return when (status) {
        BudgetCardStatus.OVER_BUDGET -> "R${abs(remaining).toInt()} over"
        else -> "R${remaining.toInt()} left"
    }
}

fun daysRemainingInMonth(
    month: Int,
    year: Int,
    today: LocalDate = LocalDate.now()
): Int {
    val monthStart = LocalDate.of(year, month, 1)
    val monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth())
    return when {
        today.isAfter(monthEnd) -> 0
        today.isBefore(monthStart) -> monthStart.lengthOfMonth()
        else -> monthEnd.dayOfMonth - today.dayOfMonth + 1
    }
}

fun formatDailySpendMessage(
    remaining: Double,
    month: Int,
    year: Int,
    today: LocalDate = LocalDate.now()
): String? {
    if (remaining <= 0) return null
    val days = daysRemainingInMonth(month, year, today)
    if (days <= 0) return null
    val daily = (remaining / days).toInt().coerceAtLeast(1)
    return when (days) {
        1 -> "You can spend R$daily today"
        else -> "You can spend R$daily/day till the end of the month"
    }
}
