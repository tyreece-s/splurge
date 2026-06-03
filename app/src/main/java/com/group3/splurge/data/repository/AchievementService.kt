package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.UserAchievement
import com.group3.splurge.data.local.entities.UserActivity
import com.group3.splurge.data.sync.AchievementUnlockNotifier
import com.group3.splurge.ui.models.AchievementUiModel
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementService @Inject constructor(
    private val userAchievementRepository: UserAchievementRepository,
    private val userActivityRepository: UserActivityRepository,
    private val unlockNotifier: AchievementUnlockNotifier,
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

        val budgetsByMonth = allBudgets
            .groupBy { YearMonth.of(it.year, it.month) }
            .filterKeys { it.isBefore(now) }

        if (budgetsByMonth.isEmpty()) return

        val sortedMonths = budgetsByMonth.keys.sortedDescending()
        var streak = 0
        for (yearMonth in sortedMonths) {
            val monthBudgets = budgetsByMonth[yearMonth] ?: break
            val monthStart = yearMonth.atDay(1)
            val monthEnd = yearMonth.atEndOfMonth().plusDays(1)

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
            val progress = (count * 100 / threshold).coerceIn(0, 100)
            upsertProgress(userId, key, progress)
        }
    }

    private suspend fun trackActivity(userId: String) {
        val todayDate = LocalDate.now()
        val todayUtcMidnight = todayDate.atStartOfDay(ZoneOffset.UTC).toOffsetDateTime()
        userActivityRepository.upsertActivity(
            UserActivity(
                id = AchievementIds.activityId(userId, todayDate),
                userId = userId,
                activityDate = todayUtcMidnight
            )
        )
    }

    private suspend fun unlock(userId: String, key: String) {
        val existing = userAchievementRepository.getAchievement(userId, key)
        if (existing != null && existing.progress >= 100) return
        upsertProgress(userId, key, 100)
    }

    private suspend fun upsertProgress(userId: String, key: String, progress: Int) {
        val existing = userAchievementRepository.getAchievement(userId, key)
        if (existing != null && existing.progress >= 100 && progress < 100) return

        val justUnlocked = progress >= 100 && (existing == null || existing.progress < 100)

        val achievementId = AchievementIds.achievementId(userId, key)
        if (existing != null && existing.achievementId != achievementId) {
            userAchievementRepository.deleteAchievement(existing)
        }

        userAchievementRepository.upsertAchievement(
            UserAchievement(
                achievementId = achievementId,
                userId = userId,
                achievementKey = key,
                progress = progress,
                timeAchieved = if (progress >= 100) {
                    OffsetDateTime.now()
                } else {
                    existing?.timeAchieved ?: OffsetDateTime.now()
                }
            )
        )

        if (justUnlocked) {
            AchievementUiModel.all[key]?.let { unlockNotifier.notifyUnlocked(it) }
        }
    }
}
