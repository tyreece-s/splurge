package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.BudgetRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.ExpenseRepository
import com.group3.splurge.ui.models.BudgetUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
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
        maxValue: Double,
        minValue: Double,
        year: Int,
        month: Int
    ){
        viewModelScope.launch {
            val budget = Budget(
                budgetId = 0, // 0 is passed , because room will automatically assign ID
                categoryId = categoryId,
                minValue = minValue,
                maxValue = maxValue,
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

    fun deleteBudgetById(budgetId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val budget = budgetRepository.getBudget(budgetId)
            budgetRepository.deleteBudget(budget)
        }
    }

    fun getAllCategories(): Flow<List<Category>> {
        val userId = authRepo.getCurrentUser()?.uid!!

        return categoryRepository.getAllCategories(userId).map { list ->
            list + Category(
                categoryId = -1,
                userId = "",
                name = "Add Category",
                icon = "",
                color = ""
            )
        }
    }

    val expenses = expenseRepository.getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val budgetUiModels = combine(
        budgetRepository.getAllBudgets(),
        categoryRepository.getAllCategories(authRepo.getCurrentUser()?.uid ?: ""),
        expenseRepository.getAllExpenses()
    ) { budgets, categories, expenses ->

        val currentDate = LocalDate.now()

        budgets.mapNotNull { budget ->
            val category = categories.find { it.categoryId == budget.categoryId }
                ?: return@mapNotNull null

            val spentAmount = expenses
                .filter {
                    it.categoryId == budget.categoryId &&
                            it.createdAt.year == budget.year &&
                            it.createdAt.monthValue == budget.month
                }
                .sumOf { it.value }

            BudgetUiModel(
                budgetId = budget.budgetId,
                categoryId = budget.categoryId,
                categoryName = category.name,
                month = budget.month,
                year = budget.year,
                isActive = budget.year == currentDate.year && budget.month == currentDate.monthValue,
                spentAmount = spentAmount,
                budgetMinAmount = budget.minValue,
                budgetMaxAmount = budget.maxValue,
                iconName = category.icon,
                iconColorHex = category.color
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}