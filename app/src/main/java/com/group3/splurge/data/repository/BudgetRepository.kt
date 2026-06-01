package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.entities.Budget
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) {
    fun getBudgetsForUser(userId: String) = budgetDao.getBudgetsForUser(userId)

    suspend fun getBudgetForUser(budgetId: Int, userId: String): Budget? =
        budgetDao.getBudgetForUser(budgetId, userId)

    suspend fun insertBudget(budget: Budget) {
        budgetDao.insertBudget(budget)
    }

    suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget)
    }

    suspend fun deleteBudget(budget: Budget) {
        budgetDao.deleteBudget(budget)
    }
}
