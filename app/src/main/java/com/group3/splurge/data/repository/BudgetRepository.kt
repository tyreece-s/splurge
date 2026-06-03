package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.entities.Budget
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
    private val dataSync: DataSyncRepository,
    private val authRepository: AuthRepository,
    private val achievementService: AchievementService,
) {
    fun getBudgetsForUser(userId: String): Flow<List<Budget>> =
        budgetDao.getBudgetsForUser(userId)

    suspend fun getBudgetForUser(budgetId: Int, userId: String): Budget? =
        budgetDao.getBudgetForUser(budgetId, userId)

    suspend fun insertBudget(budget: Budget): Long {
        val rowId = budgetDao.insertBudget(budget)
        val saved = budget.copy(budgetId = rowId.toInt())
        authRepository.currentUserIdOrNull()?.let { userId ->
            dataSync.notifyLocalDataChanged(userId)
            if (!dataSync.pushBudget(saved, userId)) {
                dataSync.markPendingUpload(userId)
            }
            runCatching { achievementService.onBudgetAdded(userId) }
        }
        return rowId
    }

    suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget)
        authRepository.currentUserIdOrNull()?.let { userId ->
            dataSync.notifyLocalDataChanged(userId)
            if (!dataSync.pushBudget(budget, userId)) {
                dataSync.markPendingUpload(userId)
            }
        }
    }

    suspend fun deleteBudget(budget: Budget) {
        budgetDao.deleteBudget(budget)
        authRepository.currentUserIdOrNull()?.let { userId ->
            dataSync.notifyLocalDataChanged(userId)
            if (budget.budgetId > 0) {
                dataSync.deleteBudgetRemote(budget.budgetId, userId)
            }
        }
    }
}
