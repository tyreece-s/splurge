package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Expense
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val dataSync: DataSyncRepository,
    private val authRepository: AuthRepository,
    private val achievementService: AchievementService,
) {
    fun getExpensesForUser(userId: String): Flow<List<Expense>> =
        expenseDao.getExpensesForUser(userId)

    suspend fun getExpenseForUser(expenseId: Int, userId: String): Expense? =
        expenseDao.getExpenseForUser(expenseId, userId)

    suspend fun insertExpense(expense: Expense): Long {
        val rowId = expenseDao.insertExpense(expense)
        val saved = expense.copy(expenseId = rowId.toInt())
        val userId = authRepository.currentUserIdOrNull()
        if (userId != null) {
            dataSync.notifyLocalDataChanged(userId)
            if (!dataSync.pushExpense(saved, userId)) {
                dataSync.markPendingUpload(userId)
            }
            runCatching { achievementService.onExpenseAdded(userId, saved) }
        }
        return rowId
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
        val userId = authRepository.currentUserIdOrNull()
        if (expense.expenseId > 0 && userId != null) {
            dataSync.notifyLocalDataChanged(userId)
            dataSync.deleteExpenseRemote(expense.expenseId, userId)
        }
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
        authRepository.currentUserIdOrNull()?.let { userId ->
            dataSync.notifyLocalDataChanged(userId)
            if (!dataSync.pushExpense(expense, userId)) {
                dataSync.markPendingUpload(userId)
            }
            if (expense.photoUrl != null) runCatching { achievementService.onPhotoAddedToExpense(userId) }
        }
    }
}
