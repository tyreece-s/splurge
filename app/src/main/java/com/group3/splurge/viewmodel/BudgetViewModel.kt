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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.group3.splurge.util.withSaveLoadingFeedback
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

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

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
        month: Int,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    val budget = Budget(
                        budgetId = 0,
                        categoryId = categoryId,
                        minValue = minValue,
                        maxValue = maxValue,
                        year = year,
                        month = month
                    )
                    budgetRepository.insertBudget(budget)
                },
                onComplete = onComplete
            )
        }
    }

    fun updateBudget(
        budget: Budget,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    budgetRepository.updateBudget(budget)
                },
                onComplete = onComplete
            )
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
                            it.date.year == budget.year &&
                            it.date.monthValue == budget.month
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