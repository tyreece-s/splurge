package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.dao.UserActivityDao
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.UserAchievement
import com.group3.splurge.data.local.entities.UserActivity
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementService @Inject constructor(
    private val userAchievementDao: UserAchievementDao,
    private val userActivityDao: UserActivityDao,
    private val expenseDao: ExpenseDao,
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
        userAchievementDao.upsertAchievement(
            UserAchievement(
                achievementId = "${userId}_${key}",
                userId = userId,
                achievementKey = key,
                progress = 100,
                timeAchieved = OffsetDateTime.now()
            )
        )
    }
}