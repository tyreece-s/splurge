package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.dao.UserActivityDao
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.UserAchievement
import com.group3.splurge.data.local.entities.UserActivity
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementService @Inject constructor(
    private val userAchievementDao: UserAchievementDao,
    private val userActivityDao: UserActivityDao,
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
) {
    suspend fun onExpenseAdded(userId: String, expense: Expense) {
        trackActivity(userId)
        checkExpenseCountAchievements(userId)
        if (expense.photoUrl != null) unlock(userId, "first_photo")
    }

    suspend fun onPhotoAddedToExpense(userId: String) {
        unlock(userId, "first_photo")
    }

    suspend fun onBudgetAdded(userId: String) {
        unlock(userId, "first_budget")
    }

    suspend fun onCategoryAdded(userId: String) {
        unlock(userId, "custom_category")
    }

    suspend fun checkAllAchievements(userId: String) {
        checkExpenseCountAchievements(userId)
        checkPhotoAchievement(userId)
        checkBudgetAchievement(userId)
        checkCategoryAchievement(userId)
        checkBudgetStreakAchievements(userId)
    }

    suspend fun checkBudgetStreakAchievements(userId: String) {
        val allBudgets = budgetDao.getBudgetsForUserOnce(userId)
        if (allBudgets.isEmpty()) return

        val allExpenses = expenseDao.getExpensesForUserOnce(userId)
        val now = YearMonth.now()

        // Only look at months that are fully completed (before the current month)
        val budgetsByMonth = allBudgets
            .groupBy { YearMonth.of(it.year, it.month) }
            .filterKeys { it.isBefore(now) }

        if (budgetsByMonth.isEmpty()) return

        // Walk backwards from the most recent completed month, counting consecutive months
        // where every budget's category spending was within maxValue
        val sortedMonths = budgetsByMonth.keys.sortedDescending()
        var streak = 0
        for (yearMonth in sortedMonths) {
            val monthBudgets = budgetsByMonth[yearMonth] ?: break
            val monthStart = yearMonth.atDay(1)
            val monthEnd = yearMonth.atEndOfMonth().plusDays(1) // exclusive

            val allMet = monthBudgets.all { budget ->
                val spent = allExpenses
                    .filter { expense ->
                        expense.categoryId == budget.categoryId &&
                            expense.date.toLocalDate().let { d -> d >= monthStart && d < monthEnd }
                    }
                    .sumOf { it.value }
                spent <= budget.maxValue
            }

            if (allMet) streak++ else break
        }

        val tiers = listOf(
            1 to "one_budget_streak",
            3 to "three_budget_streak",
            12 to "12_budget_streak",
        )
        for ((goal, key) in tiers) {
            val progress = (streak * 100 / goal).coerceIn(0, 100)
            upsertProgress(userId, key, progress)
        }
    }

    private suspend fun checkPhotoAchievement(userId: String) {
        val hasPhoto = expenseDao.getExpensesForUserOnce(userId).any { it.photoUrl != null }
        if (hasPhoto) unlock(userId, "first_photo")
    }

    private suspend fun checkBudgetAchievement(userId: String) {
        val hasBudget = budgetDao.getBudgetsForUserOnce(userId).isNotEmpty()
        if (hasBudget) unlock(userId, "first_budget")
    }

    private suspend fun checkCategoryAchievement(userId: String) {
        val hasCategory = categoryDao.getCategoriesForUserOnce(userId).isNotEmpty()
        if (hasCategory) unlock(userId, "custom_category")
    }

    private suspend fun checkExpenseCountAchievements(userId: String) {
        val count = expenseDao.getExpensesForUserOnce(userId).size
        val thresholds = listOf(
            1 to "first_entry",
            5 to "five_entries",
            10 to "ten_entries",
            20 to "twenty_entries",
            50 to "fifty_entries",
            100 to "hundred_entries",
        )
        for ((threshold, key) in thresholds) {
            if (count >= threshold) unlock(userId, key)
        }
    }

    private suspend fun trackActivity(userId: String) {
        val todayDate = LocalDate.now()
        val todayUtcMidnight = todayDate.atStartOfDay(ZoneOffset.UTC).toOffsetDateTime()
        userActivityDao.upsertActivity(
            UserActivity(
                id = "${userId}_${todayDate}",
                userId = userId,
                activityDate = todayUtcMidnight
            )
        )
    }

    private suspend fun unlock(userId: String, key: String) {
        val existing = userAchievementDao.getAchievement(userId, key)
        if (existing != null && existing.progress >= 100) return
        upsertProgress(userId, key, 100)
    }

    // Upserts progress for an achievement. Will not downgrade a fully unlocked achievement.
    private suspend fun upsertProgress(userId: String, key: String, progress: Int) {
        val existing = userAchievementDao.getAchievement(userId, key)
        if (existing != null && existing.progress >= 100 && progress < 100) return
        userAchievementDao.upsertAchievement(
            UserAchievement(
                achievementId = "${userId}_${key}",
                userId = userId,
                achievementKey = key,
                progress = progress,
                timeAchieved = if (progress >= 100) OffsetDateTime.now()
                               else existing?.timeAchieved ?: OffsetDateTime.now()
            )
        )
    }
}