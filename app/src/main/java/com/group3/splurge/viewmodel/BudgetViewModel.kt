package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val authRepo: AuthRepository
) : ViewModel() {

    val budgets = budgetRepository.getAllBudgets()
        .stateIn(
            scope=viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun addBudget(
        categoryId: Int,
        value: Double,
        year: Int,
        month: Int
    ){
        viewModelScope.launch {
            val budget = Budget(
                budgetId = 0, // 0 is passed , because room will automatically assign ID
                categoryId = categoryId,
                value = value,
                year = year,
                month = month
            )
            budgetRepository.insertBudget(budget)
        }
    }

    fun updateBudget(budget: Budget) {
        viewModelScope.launch {
            budgetRepository.updateBudget(budget)
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budget)
        }
    }

    fun getAllCategories(): Flow<List<Category>> {
        val userId = authRepo.getCurrentUser()?.uid!!

        return categoryDao.getUserCategories(userId).map { list ->
            list + Category(
                categoryId = -1,
                userId = "",
                name = "Add Category",
                icon = "",
                color = ""
            )
        }
    }

    val expenses = expenseDao.getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

}