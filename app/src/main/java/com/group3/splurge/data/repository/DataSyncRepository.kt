package com.group3.splurge.data.repository

import android.util.Log
import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.remote.model.RemoteBudget
import com.group3.splurge.data.remote.model.RemoteCategory
import com.group3.splurge.data.remote.model.RemoteExpense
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
    private val syncPreferences: SyncPreferences
) {
    @Volatile
    private var syncedUserId: String? = null

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    /**
     * Once per app session: pull remote into Room; upload pending or seed when remote is empty.
     */
    suspend fun syncOnLogin(userId: String) {
        if (userId.isBlank()) return
        if (syncedUserId == userId && !syncPreferences.hasPendingUpload(userId)) return

        _isSyncing.value = true
        try {
            var remoteCategories = pullCategories(userId)
            var remoteExpenses = pullExpenses(userId)
            var remoteBudgets = pullBudgets(userId)
            val localHasData = categoryDao.getCategoriesForUserOnce(userId).isNotEmpty()
            val hasPending = syncPreferences.hasPendingUpload(userId)
            var didUpload = false

            when {
                hasPending -> {
                    Log.d(TAG, "Uploading pending local changes for $userId")
                    pushUnsyncedLocal(userId, remoteCategories, remoteExpenses, remoteBudgets)
                    syncPreferences.clearPendingUpload(userId)
                    didUpload = true
                }
                !remoteHasData(remoteCategories, remoteExpenses, remoteBudgets) && localHasData -> {
                    Log.d(TAG, "Remote empty — uploading local seed for $userId")
                    pushUnsyncedLocal(userId, remoteCategories, remoteExpenses, remoteBudgets)
                    didUpload = true
                }
            }

            // Re-pull after upload so merge includes rows we just pushed (fixes offline → reopen).
            if (didUpload) {
                remoteCategories = pullCategories(userId)
                remoteExpenses = pullExpenses(userId)
                remoteBudgets = pullBudgets(userId)
            }

            if (remoteHasData(remoteCategories, remoteExpenses, remoteBudgets)) {
                Log.d(TAG, "Merging remote data into Room for $userId")
                mergeRemoteToLocal(remoteCategories, remoteExpenses, remoteBudgets)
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

    /** Uploads pending rows before sign-out; skips when nothing is pending. */
    suspend fun syncBeforeLogout(userId: String) {
        if (userId.isBlank() || !syncPreferences.hasPendingUpload(userId)) return

        _isSyncing.value = true
        try {
            Log.d(TAG, "Uploading pending data before logout for $userId")
            val remoteCategories = pullCategories(userId)
            val remoteExpenses = pullExpenses(userId)
            val remoteBudgets = pullBudgets(userId)
            pushUnsyncedLocal(userId, remoteCategories, remoteExpenses, remoteBudgets)
            syncPreferences.clearPendingUpload(userId)
            val freshCategories = pullCategories(userId)
            val freshExpenses = pullExpenses(userId)
            val freshBudgets = pullBudgets(userId)
            if (remoteHasData(freshCategories, freshExpenses, freshBudgets)) {
                mergeRemoteToLocal(freshCategories, freshExpenses, freshBudgets)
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

    private fun remoteHasData(
        remoteCategories: List<RemoteCategory>,
        remoteExpenses: List<RemoteExpense>,
        remoteBudgets: List<RemoteBudget>
    ): Boolean =
        remoteCategories.isNotEmpty() || remoteExpenses.isNotEmpty() || remoteBudgets.isNotEmpty()

    private suspend fun mergeRemoteToLocal(
        remoteCategories: List<RemoteCategory>,
        remoteExpenses: List<RemoteExpense>,
        remoteBudgets: List<RemoteBudget>
    ) {
        remoteCategories.map { it.toLocal() }.forEach { categoryDao.upsertCategory(it) }
        remoteExpenses.map { it.toLocal() }.forEach { expenseDao.upsertExpense(it) }
        remoteBudgets.map { it.toLocal() }.forEach { budgetDao.upsertBudget(it) }
    }

    private suspend fun pushUnsyncedLocal(
        userId: String,
        remoteCategories: List<RemoteCategory>,
        remoteExpenses: List<RemoteExpense>,
        remoteBudgets: List<RemoteBudget>
    ) {
        val remoteCategoryMap = remoteCategories.associateBy { it.categoryId }
        categoryDao.getCategoriesForUserOnce(userId).forEach { local ->
            val remote = remoteCategoryMap[local.categoryId]
            if (remote == null || categoryDiffers(local, remote)) {
                pushCategory(local)
            }
        }

        val remoteExpenseMap = remoteExpenses.associateBy { it.expenseId }
        expenseDao.getExpensesForUserOnce(userId).forEach { local ->
            val remote = remoteExpenseMap[local.expenseId]
            if (remote == null || expenseDiffers(local, remote)) {
                pushExpense(local, userId)
            }
        }

        val remoteBudgetMap = remoteBudgets.associateBy { it.budgetId }
        budgetDao.getBudgetsForUserOnce(userId).forEach { local ->
            val remote = remoteBudgetMap[local.budgetId]
            if (remote == null || budgetDiffers(local, remote)) {
                pushBudget(local, userId)
            }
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

    companion object {
        private const val TAG = "DataSyncRepository"
    }
}
