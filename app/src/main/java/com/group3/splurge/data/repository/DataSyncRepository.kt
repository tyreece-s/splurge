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
import com.group3.splurge.data.remote.ReceiptPhotoUploader
import com.group3.splurge.data.remote.isLocalPhotoPath
import com.group3.splurge.data.remote.photoUrlForRemoteSync
import com.group3.splurge.data.remote.model.RemoteBudget
import com.group3.splurge.data.remote.model.RemoteCategory
import com.group3.splurge.data.remote.model.RemoteExpense
import com.group3.splurge.data.remote.model.RemoteUserAchievement
import com.group3.splurge.data.remote.model.RemoteUserActivity
import com.group3.splurge.data.remote.model.toLocal
import com.group3.splurge.data.remote.model.toRemote
import com.group3.splurge.data.sync.NetworkMonitor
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
    private val receiptPhotoUploader: ReceiptPhotoUploader,
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val userAchievementDao: UserAchievementDao,
    private val userActivityDao: UserActivityDao,
    private val syncPreferences: SyncPreferences,
    private val networkMonitor: NetworkMonitor
) {
    @Volatile
    private var syncedUserId: String? = null

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    suspend fun syncOnLogin(userId: String) {
        if (userId.isBlank()) return
        if (!networkMonitor.isOnline()) {
            Log.d(TAG, "Offline — using local Room data only")
            return
        }

        _isSyncing.value = true
        try {
            var remote = pullAllRemote(userId)
            val shouldUpload = syncPreferences.hasPendingUpload(userId) ||
                hasUnsyncedLocal(userId, remote)

            if (shouldUpload) {
                Log.d(TAG, "Uploading local changes for $userId")
                if (pushUnsyncedLocal(userId, remote)) {
                    syncPreferences.clearPendingUpload(userId)
                }
                remote = pullAllRemote(userId)
            }

            if (remoteHasData(remote)) {
                Log.d(TAG, "Merging remote data into Room for $userId")
                mergeRemoteToLocal(remote)
            }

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
        if (userId.isBlank() || !networkMonitor.isOnline()) return

        _isSyncing.value = true
        try {
            var remote = pullAllRemote(userId)
            val shouldUpload = syncPreferences.hasPendingUpload(userId) ||
                hasUnsyncedLocal(userId, remote)
            if (!shouldUpload) return

            Log.d(TAG, "Uploading pending data before logout for $userId")
            if (pushUnsyncedLocal(userId, remote)) {
                syncPreferences.clearPendingUpload(userId)
            }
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

    /** Call after any local Room write so the next sync uploads changes made offline. */
    fun notifyLocalDataChanged(userId: String) {
        markPendingUpload(userId)
    }

    fun hasPendingUpload(userId: String): Boolean = syncPreferences.hasPendingUpload(userId)

    suspend fun pushCategory(category: Category): Boolean {
        if (category.categoryId <= 0) return true
        val remote = category.toRemote()
        val upsert = runCatching {
            supabase.from(UserDataScope.CATEGORIES_TABLE).upsert(remote) {
                onConflict = "category_id"
            }
        }
        if (upsert.isSuccess) return true
        val insert = runCatching {
            supabase.from(UserDataScope.CATEGORIES_TABLE).insert(remote)
        }
        if (insert.isSuccess) return true
        insert.exceptionOrNull()?.let { logPushFailure(category.userId, "category", it) }
        return false
    }

    suspend fun deleteCategoryRemote(categoryId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.CATEGORIES_TABLE).delete {
                filter { eq("category_id", categoryId) }
            }
        }.onFailure { logPushFailure(userId, "category delete", it) }
    }

    suspend fun pushExpense(expense: Expense, userId: String): Boolean {
        if (expense.expenseId <= 0 || userId.isBlank()) return true

        val resolvedPhoto = receiptPhotoUploader.uploadLocalReceipt(
            expense.photoUrl,
            userId,
            expense.expenseId
        )
        if (expense.photoUrl.isLocalPhotoPath() && resolvedPhoto == null) {
            Log.w(TAG, "Receipt not uploaded yet for expense ${expense.expenseId}")
            markPendingUpload(userId)
            return false
        }

        val remote = expense.toRemote(userId).copy(photoUrl = resolvedPhoto)
        val upsert = runCatching {
            supabase.from(UserDataScope.EXPENSES_TABLE).upsert(remote) {
                onConflict = "expense_id"
            }
        }
        if (upsert.isSuccess) {
            Log.d(TAG, "Upserted expense ${expense.expenseId}")
            return true
        }
        val insert = runCatching {
            supabase.from(UserDataScope.EXPENSES_TABLE).insert(remote)
        }
        if (insert.isSuccess) {
            Log.d(TAG, "Inserted expense ${expense.expenseId} (upsert fallback)")
            return true
        }
        insert.exceptionOrNull()?.let { logPushFailure(userId, "expense", it) }
        upsert.exceptionOrNull()?.let {
            Log.e(TAG, "Expense upsert error: ${it.message}")
        }
        return false
    }

    suspend fun deleteExpenseRemote(expenseId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.EXPENSES_TABLE).delete {
                filter { eq("expense_id", expenseId) }
            }
        }.onFailure { logPushFailure(userId, "expense delete", it) }
    }

    suspend fun pushBudget(budget: Budget, userId: String): Boolean {
        if (budget.budgetId <= 0 || userId.isBlank()) return true
        val remote = budget.toRemote(userId)
        val upsert = runCatching {
            supabase.from(UserDataScope.BUDGETS_TABLE).upsert(remote) {
                onConflict = "budget_id"
            }
        }
        if (upsert.isSuccess) return true
        val insert = runCatching {
            supabase.from(UserDataScope.BUDGETS_TABLE).insert(remote)
        }
        if (insert.isSuccess) return true
        insert.exceptionOrNull()?.let { logPushFailure(userId, "budget", it) }
        return false
    }

    suspend fun deleteBudgetRemote(budgetId: Int, userId: String) {
        runCatching {
            supabase.from(UserDataScope.BUDGETS_TABLE).delete {
                filter { eq("budget_id", budgetId) }
            }
        }.onFailure { logPushFailure(userId, "budget delete", it) }
    }

    suspend fun pushUserAchievement(achievement: UserAchievement): Boolean {
        if (!isValidUuid(achievement.achievementId) || !isValidUuid(achievement.userId)) {
            Log.e(TAG, "Skip user_achievement push — invalid UUID id=${achievement.achievementId}")
            markPendingUpload(achievement.userId)
            return false
        }
        if (achievement.achievementKey.isBlank()) return true
        return pushAchievementOrActivityRow(
            achievement.toRemote(),
            achievement.userId
        )
    }

    suspend fun deleteUserAchievementRemote(achievementId: String, userId: String) {
        if (achievementId.isBlank()) return
        runCatching {
            supabase.from(UserDataScope.USER_ACHIEVEMENTS_TABLE).delete {
                filter { eq("achievement_id", achievementId) }
            }
        }.onFailure { logPushFailure(userId, "user_achievement delete", it) }
    }

    suspend fun pushUserActivity(activity: UserActivity): Boolean {
        if (!isValidUuid(activity.id) || !isValidUuid(activity.userId)) {
            Log.e(TAG, "Skip user_activity push — invalid UUID id=${activity.id}")
            markPendingUpload(activity.userId)
            return false
        }
        return pushAchievementOrActivityRow(
            activity.toRemote(),
            activity.userId,
            isActivity = true
        )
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
            categories = pullTable("categories") { pullCategories(userId) },
            expenses = pullTable("expenses") { pullExpenses(userId) },
            budgets = pullTable("budgets") { pullBudgets(userId) },
            achievements = pullTable("user_achievements") { pullUserAchievements(userId) },
            activities = pullTable("user_activity") { pullUserActivities(userId) }
        )

    private suspend fun <T> pullTable(table: String, block: suspend () -> List<T>): List<T> =
        runCatching { block() }.getOrElse { e ->
            Log.w(TAG, "Pull $table failed (other tables still sync): ${e.message}")
            emptyList()
        }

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
        remote.expenses.map { it.toLocal() }.forEach { remoteExpense ->
            val local = expenseDao.getExpense(remoteExpense.expenseId)
            // Room keeps the on-device photo path; Supabase https URL stays remote-only.
            val merged = remoteExpense.copy(
                photoUrl = local?.photoUrl?.takeIf { it.isNotBlank() } ?: remoteExpense.photoUrl
            )
            expenseDao.upsertExpense(merged)
        }
        remote.budgets.map { it.toLocal() }.forEach { budgetDao.upsertBudget(it) }
        remote.achievements.map { it.toLocal() }.forEach { userAchievementDao.upsertAchievement(it) }
        remote.activities.map { it.toLocal() }.forEach { userActivityDao.upsertActivity(it) }
    }

    private suspend fun pushUnsyncedLocal(userId: String, remote: RemoteSnapshot): Boolean {
        var allOk = true

        val remoteCategoryMap = remote.categories.associateBy { it.categoryId }
        categoryDao.getCategoriesForUserOnce(userId).forEach { local ->
            val r = remoteCategoryMap[local.categoryId]
            if (r == null || categoryDiffers(local, r)) {
                if (!pushCategory(local)) allOk = false
            }
        }

        val remoteExpenseMap = remote.expenses.associateBy { it.expenseId }
        expenseDao.getExpensesForUserOnce(userId).forEach { local ->
            val r = remoteExpenseMap[local.expenseId]
            if (r == null || expenseDiffers(local, r)) {
                if (!pushExpense(local, userId)) allOk = false
            }
        }

        val remoteBudgetMap = remote.budgets.associateBy { it.budgetId }
        budgetDao.getBudgetsForUserOnce(userId).forEach { local ->
            val r = remoteBudgetMap[local.budgetId]
            if (r == null || budgetDiffers(local, r)) {
                if (!pushBudget(local, userId)) allOk = false
            }
        }

        val remoteAchievementById = remote.achievements.associateBy { it.achievementId }
        val remoteAchievementByKey = remote.achievements.associateBy { it.achievementKey }
        userAchievementDao.getAchievementsForUserOnce(userId).forEach { local ->
            if (!isValidUuid(local.achievementId)) return@forEach
            val r = remoteAchievementById[local.achievementId]
                ?: remoteAchievementByKey[local.achievementKey]
            if (r == null || achievementDiffers(local, r)) {
                if (!pushUserAchievement(local)) allOk = false
            }
        }

        val remoteActivityById = remote.activities.associateBy { it.id }
        val remoteActivityByDate = remote.activities.associateBy { it.activityDate }
        userActivityDao.getActivityForUserOnce(userId).forEach { local ->
            if (!isValidUuid(local.id)) return@forEach
            val localDateIso = local.activityDate.toInstant().toString()
            val r = remoteActivityById[local.id]
                ?: remoteActivityByDate[localDateIso]
            if (r == null || activityDiffers(local, r)) {
                if (!pushUserActivity(local)) allOk = false
            }
        }

        return allOk
    }

    private suspend fun hasUnsyncedLocal(userId: String, remote: RemoteSnapshot): Boolean {
        val remoteCategoryMap = remote.categories.associateBy { it.categoryId }
        if (categoryDao.getCategoriesForUserOnce(userId).any { local ->
                val r = remoteCategoryMap[local.categoryId]
                r == null || categoryDiffers(local, r)
            }
        ) {
            return true
        }

        val remoteExpenseMap = remote.expenses.associateBy { it.expenseId }
        if (expenseDao.getExpensesForUserOnce(userId).any { local ->
                val r = remoteExpenseMap[local.expenseId]
                r == null || expenseDiffers(local, r) || local.photoUrl.isLocalPhotoPath()
            }
        ) {
            return true
        }

        val remoteBudgetMap = remote.budgets.associateBy { it.budgetId }
        if (budgetDao.getBudgetsForUserOnce(userId).any { local ->
                val r = remoteBudgetMap[local.budgetId]
                r == null || budgetDiffers(local, r)
            }
        ) {
            return true
        }

        return false
    }

    private suspend fun pushAchievementOrActivityRow(
        achievement: RemoteUserAchievement,
        userId: String
    ): Boolean = pushAchievementOrActivityRow(achievement, userId, isActivity = false)

    private suspend fun pushAchievementOrActivityRow(
        row: Any,
        userId: String,
        isActivity: Boolean
    ): Boolean {
        val entityLabel = if (isActivity) "user_activity" else "user_achievement"
        val table = if (isActivity) {
            UserDataScope.USER_ACTIVITY_TABLE
        } else {
            UserDataScope.USER_ACHIEVEMENTS_TABLE
        }
        val conflictColumn = if (isActivity) "id" else "achievement_id"

        val upsert = if (isActivity) {
            runCatching {
                supabase.from(table).upsert(row as RemoteUserActivity) {
                    onConflict = conflictColumn
                }
            }
        } else {
            runCatching {
                supabase.from(table).upsert(row as RemoteUserAchievement) {
                    onConflict = conflictColumn
                }
            }
        }
        if (upsert.isSuccess) {
            Log.d(TAG, "Upserted $entityLabel")
            return true
        }
        val insert = if (isActivity) {
            runCatching {
                supabase.from(table).insert(row as RemoteUserActivity)
            }
        } else {
            runCatching {
                supabase.from(table).insert(row as RemoteUserAchievement)
            }
        }
        if (insert.isSuccess) {
            Log.d(TAG, "Inserted $entityLabel (upsert fallback)")
            return true
        }
        insert.exceptionOrNull()?.let { logPushFailure(userId, entityLabel, it) }
        upsert.exceptionOrNull()?.let {
            Log.e(TAG, "Upsert error for $entityLabel: ${it.message}")
        }
        return false
    }

    private fun isValidUuid(value: String): Boolean =
        value.isNotBlank() && UUID_PATTERN.matches(value)

    private val UUID_PATTERN =
        Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    private fun photoDiffersForSync(local: String?, remote: String?): Boolean {
        if (local.isLocalPhotoPath() && remote.photoUrlForRemoteSync() == null) return false
        return local.photoUrlForRemoteSync() != remote.photoUrlForRemoteSync()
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
            photoDiffersForSync(local.photoUrl, remote.photoUrl) ||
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
