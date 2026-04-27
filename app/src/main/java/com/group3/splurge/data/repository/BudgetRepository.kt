package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.entities.Budget
import javax.inject.Inject

class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
){
    fun getAllBudgets() = budgetDao.getAllBudgets()

    fun observeBudget(budgetId: Int) = budgetDao.observeBudget(budgetId)

    fun getBudget(budgetId: Int) = budgetDao.getBudget(budgetId)

    fun getBudgetsForCategory(categoryId: Int) =
        budgetDao.getBudgetsForCategory(categoryId)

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