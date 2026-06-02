package com.group3.splurge.data.repository

import android.util.Log
import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.dao.UserActivityDao
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.UserAchievement
import com.group3.splurge.data.local.entities.UserActivity
import com.group3.splurge.data.remote.model.RemoteBudget
import com.group3.splurge.data.remote.model.RemoteCategory
import com.group3.splurge.data.remote.model.RemoteExpense
import com.group3.splurge.data.remote.model.RemoteUserAchievement
import com.group3.splurge.data.remote.model.RemoteUserActivity
import com.group3.splurge.data.remote.model.toLocal
import com.group3.splurge.data.remote.model.toRemote
import com.group3.splurge.data.sync.SyncPreferences
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room is the on-device source of truth for offline use.
 * On login / app start: pull from Supabase once per session; upload only pending or first-time seed.
 */
@Singleton
class DataSyncRepository @Inject constructor(
    private val supabase: SupabaseClient,
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val userAchievementDao: UserAchievementDao,
    private val userActivityDao: UserActivityDao,
    private val syncPreferences: SyncPreferences,
    private val achievementService: AchievementService,
) {
    @Volatile
    private var syncedUserId: String? = null

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    suspend fun syncOnLogin(userId: String) {
        if (userId.isBlank()) return
        if (syncedUserId == userId && !syncPreferences.hasPendingUpload(userId)) return

        _isSyncing.value = true
        try {
            var remote = pullAllRemote(userId)
            val localHasData = categoryDao.getCategoriesForUserOnce(userId).isNotEmpty()
            val hasPending = syncPreferences.hasPendingUpload(userId)
            var didUpload = false

            when {
                hasPending -> {
                    Log.d(TAG, "Uploading pending local changes for $userId")
                    pushUnsyncedLocal(userId, remote)
                    syncPreferences.clearPendingUpload(userId)
                    didUpload = true
                }
                !remoteHasData(remote) && localHasData -> {
                    Log.d(TAG, "Remote empty — uploading local seed for $userId")
                    pushUnsyncedLocal(userId, remote)
                    didUpload = true
                }
            }

            if (didUpload) {
                remote = pullAllRemote(userId)
            }

            if (remoteHasData(remote)) {
                Log.d(TAG, "Merging remote data into Room for $userId")
                mergeRemoteToLocal(remote)
            }

            achievementService.checkBudgetStreakAchievements(userId)
            syncedUserId = userId
        } catch (e: Exception) {
            if (isNetworkRelated(e)) {
                Log.w(TAG, "syncOnLogin skipped (offline): ${e.message}")
            } else {
                Log.e(TAG, "syncOnLogin failed: ${e.message}", e)
            }
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun syncBeforeLogout(userId: String) {
        if (userId.isBlank() || !syncPreferences.hasPendingUpload(userId)) return

        _isSyncing.value = true
        try {
            Log.d(TAG, "Uploading pending data before logout for $userId")
            var remote = pullAllRemote(userId)
            pushUnsyncedLocal(userId, remote)
            syncPreferences.clearPendingUpload(userId)
            remote = pullAllRemote(userId)
            if (remoteHasData(remote)) {
                mergeRemoteToLocal(remote)
            }
        } catch (e: Exception) {
            if (isNetworkRelated(e)) {
                Log.w(TAG, "syncBeforeLogout skipped (offline): ${e.message}")
            } else {
                Log.e(TAG, "syncBeforeLogout failed: ${e.message}", e)
            }
        } finally {
            _isSyncing.value = false
        }
    }

    fun resetSessionMarker() {
        syncedUserId = null
    }

    fun clearSyncState() {
        syncedUserId = null
        syncPreferences.clearAll()
    }

    fun markPendingUpload(userId: String) {
        syncPreferences.markPendingUpload(userId)
    }

    suspend fun pushCategory(category: Category) {
        if (category.categoryId <= 0) return
        runCatching {
            supabase.from(UserDataScope.CATEGORIES_TABLE).upsert(category.toRemote()) {
                onConflict = "category_id"
            }
        }.onFailure { logPushFailure(category.userId, "category", it) }
    }

    suspend fun deleteCategoryRemote(categoryId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.CATEGORIES_TABLE).delete {
                filter { eq("category_id", categoryId) }
            }
        }.onFailure { logPushFailure(userId, "category delete", it) }
    }

    suspend fun pushExpense(expense: Expense, userId: String) {
        if (expense.expenseId <= 0 || userId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.EXPENSES_TABLE).upsert(expense.toRemote(userId)) {
                onConflict = "expense_id"
            }
        }.onFailure { logPushFailure(userId, "expense", it) }
    }

    suspend fun deleteExpenseRemote(expenseId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.EXPENSES_TABLE).delete {
                filter { eq("expense_id", expenseId) }
            }
        }.onFailure { logPushFailure(userId, "expense delete", it) }
    }

    suspend fun pushBudget(budget: Budget, userId: String) {
        if (budget.budgetId <= 0 || userId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.BUDGETS_TABLE).upsert(budget.toRemote(userId)) {
                onConflict = "budget_id"
            }
        }.onFailure { logPushFailure(userId, "budget", it) }
    }

    suspend fun deleteBudgetRemote(budgetId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.BUDGETS_TABLE).delete {
                filter { eq("budget_id", budgetId) }
            }
        }.onFailure { logPushFailure(userId, "budget delete", it) }
    }

    suspend fun pushUserAchievement(achievement: UserAchievement) {
        if (achievement.achievementId.isBlank() || achievement.userId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.USER_ACHIEVEMENTS_TABLE).upsert(achievement.toRemote()) {
                onConflict = "achievement_id"
            }
        }.onFailure { logPushFailure(achievement.userId, "user_achievement", it) }
    }

    suspend fun deleteUserAchievementRemote(achievementId: String, userId: String) {
        if (achievementId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.USER_ACHIEVEMENTS_TABLE).delete {
                filter { eq("achievement_id", achievementId) }
            }
        }.onFailure { logPushFailure(userId, "user_achievement delete", it) }
    }

    suspend fun pushUserActivity(activity: UserActivity) {
        if (activity.id.isBlank() || activity.userId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.USER_ACTIVITY_TABLE).upsert(activity.toRemote()) {
                onConflict = "id"
            }
        }.onFailure { logPushFailure(activity.userId, "user_activity", it) }
    }

    suspend fun deleteUserActivityRemote(activityId: String, userId: String) {
        if (activityId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.USER_ACTIVITY_TABLE).delete {
                filter { eq("id", activityId) }
            }
        }.onFailure { logPushFailure(userId, "user_activity delete", it) }
    }

    private suspend fun pullAllRemote(userId: String): RemoteSnapshot =
        RemoteSnapshot(
            categories = pullCategories(userId),
            expenses = pullExpenses(userId),
            budgets = pullBudgets(userId),
            achievements = pullUserAchievements(userId),
            activities = pullUserActivities(userId)
        )

    private suspend fun pullCategories(userId: String): List<RemoteCategory> =
        supabase.from(UserDataScope.CATEGORIES_TABLE).select {
            filter { eq("user_id", userId) }
        }.decodeList()

    private suspend fun pullExpenses(userId: String): List<RemoteExpense> =
        supabase.from(UserDataScope.EXPENSES_TABLE).select {
            filter { eq("user_id", userId) }
        }.decodeList()

    private suspend fun pullBudgets(userId: String): List<RemoteBudget> =
        supabase.from(UserDataScope.BUDGETS_TABLE).select {
            filter { eq("user_id", userId) }
        }.decodeList()

    private suspend fun pullUserAchievements(userId: String): List<RemoteUserAchievement> =
        supabase.from(UserDataScope.USER_ACHIEVEMENTS_TABLE).select {
            filter { eq("user_id", userId) }
        }.decodeList()

    private suspend fun pullUserActivities(userId: String): List<RemoteUserActivity> =
        supabase.from(UserDataScope.USER_ACTIVITY_TABLE).select {
            filter { eq("user_id", userId) }
        }.decodeList()

    private fun remoteHasData(remote: RemoteSnapshot): Boolean =
        remote.categories.isNotEmpty() ||
            remote.expenses.isNotEmpty() ||
            remote.budgets.isNotEmpty() ||
            remote.achievements.isNotEmpty() ||
            remote.activities.isNotEmpty()

    private suspend fun mergeRemoteToLocal(remote: RemoteSnapshot) {
        remote.categories.map { it.toLocal() }.forEach { categoryDao.upsertCategory(it) }
        remote.expenses.map { it.toLocal() }.forEach { expenseDao.upsertExpense(it) }
        remote.budgets.map { it.toLocal() }.forEach { budgetDao.upsertBudget(it) }
        remote.achievements.map { it.toLocal() }.forEach { userAchievementDao.upsertAchievement(it) }
        remote.activities.map { it.toLocal() }.forEach { userActivityDao.upsertActivity(it) }
    }

    private suspend fun pushUnsyncedLocal(userId: String, remote: RemoteSnapshot) {
        val remoteCategoryMap = remote.categories.associateBy { it.categoryId }
        categoryDao.getCategoriesForUserOnce(userId).forEach { local ->
            val r = remoteCategoryMap[local.categoryId]
            if (r == null || categoryDiffers(local, r)) pushCategory(local)
        }

        val remoteExpenseMap = remote.expenses.associateBy { it.expenseId }
        expenseDao.getExpensesForUserOnce(userId).forEach { local ->
            val r = remoteExpenseMap[local.expenseId]
            if (r == null || expenseDiffers(local, r)) pushExpense(local, userId)
        }

        val remoteBudgetMap = remote.budgets.associateBy { it.budgetId }
        budgetDao.getBudgetsForUserOnce(userId).forEach { local ->
            val r = remoteBudgetMap[local.budgetId]
            if (r == null || budgetDiffers(local, r)) pushBudget(local, userId)
        }

        val remoteAchievementMap = remote.achievements.associateBy { it.achievementId }
        userAchievementDao.getAchievementsForUserOnce(userId).forEach { local ->
            val r = remoteAchievementMap[local.achievementId]
            if (r == null || achievementDiffers(local, r)) pushUserAchievement(local)
        }

        val remoteActivityMap = remote.activities.associateBy { it.id }
        userActivityDao.getActivityForUserOnce(userId).forEach { local ->
            val r = remoteActivityMap[local.id]
            if (r == null || activityDiffers(local, r)) pushUserActivity(local)
        }
    }

    private fun categoryDiffers(local: Category, remote: RemoteCategory): Boolean =
        local.name != remote.name ||
            local.icon != remote.icon ||
            local.color != remote.color

    private fun expenseDiffers(local: Expense, remote: RemoteExpense): Boolean {
        val remoteLocal = remote.toLocal()
        return local.value != remoteLocal.value ||
            local.description != remoteLocal.description ||
            local.categoryId != remoteLocal.categoryId ||
            local.recurrence != remoteLocal.recurrence ||
            local.photoUrl != remoteLocal.photoUrl ||
            !instantEquals(local.createdAt.toInstant(), remoteLocal.createdAt.toInstant()) ||
            !instantEquals(local.date.toInstant(), remoteLocal.date.toInstant()) ||
            !instantEquals(local.startTime?.toInstant(), remoteLocal.startTime?.toInstant()) ||
            !instantEquals(local.endTime?.toInstant(), remoteLocal.endTime?.toInstant())
    }

    private fun budgetDiffers(local: Budget, remote: RemoteBudget): Boolean {
        val remoteLocal = remote.toLocal()
        return local.categoryId != remoteLocal.categoryId ||
            local.minValue != remoteLocal.minValue ||
            local.maxValue != remoteLocal.maxValue ||
            local.year != remoteLocal.year ||
            local.month != remoteLocal.month
    }

    private fun achievementDiffers(local: UserAchievement, remote: RemoteUserAchievement): Boolean {
        val remoteLocal = remote.toLocal()
        return local.achievementKey != remoteLocal.achievementKey ||
            local.progress != remoteLocal.progress ||
            !instantEquals(local.timeAchieved.toInstant(), remoteLocal.timeAchieved.toInstant())
    }

    private fun activityDiffers(local: UserActivity, remote: RemoteUserActivity): Boolean {
        val remoteLocal = remote.toLocal()
        return !instantEquals(local.activityDate.toInstant(), remoteLocal.activityDate.toInstant())
    }

    private fun instantEquals(a: Instant?, b: Instant?): Boolean = when {
        a == null && b == null -> true
        a == null || b == null -> false
        else -> a == b
    }

    private fun logPushFailure(userId: String, entity: String, error: Throwable) {
        if (isNetworkRelated(error)) {
            Log.w(TAG, "Push $entity skipped (offline): ${error.message}")
        } else {
            Log.e(TAG, "Push $entity failed: ${error.message}", error)
        }
        markPendingUpload(userId)
    }

    private fun isNetworkRelated(throwable: Throwable): Boolean {
        var current: Throwable? = throwable
        while (current != null) {
            when (current) {
                is UnknownHostException,
                is ConnectException,
                is SocketTimeoutException -> return true
                is IOException -> {
                    val type = current.javaClass.name
                    if (type.contains("Timeout", ignoreCase = true) ||
                        type.contains("Connect", ignoreCase = true) ||
                        type.contains("Socket", ignoreCase = true)
                    ) {
                        return true
                    }
                }
            }
            current = current.cause
        }
        val message = throwable.message?.lowercase().orEmpty()
        return message.contains("unable to resolve host") ||
            message.contains("failed to connect") ||
            message.contains("network is unreachable")
    }

    private data class RemoteSnapshot(
        val categories: List<RemoteCategory>,
        val expenses: List<RemoteExpense>,
        val budgets: List<RemoteBudget>,
        val achievements: List<RemoteUserAchievement>,
        val activities: List<RemoteUserActivity>
    )

    companion object {
        private const val TAG = "DataSyncRepository"
    }
}
