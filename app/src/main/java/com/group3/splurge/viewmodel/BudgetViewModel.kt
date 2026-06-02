@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.group3.splurge.util.withSaveLoadingFeedback
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val budgets = authRepo.currentUserIdFlow()
        .flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else budgetRepository.getBudgetsForUser(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000, replayExpirationMillis = Long.MAX_VALUE),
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
        val userId = authRepo.currentUserIdOrNull() ?: return
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    val ownedCategory = categoryRepository.getCategoryForUser(categoryId, userId)
                        ?: return@withSaveLoadingFeedback
                    val budget = Budget(
                        budgetId = 0,
                        categoryId = ownedCategory.categoryId,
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
        val userId = authRepo.currentUserIdOrNull() ?: return
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    val existing = budgetRepository.getBudgetForUser(budget.budgetId, userId)
                        ?: return@withSaveLoadingFeedback
                    val ownedCategory = categoryRepository.getCategoryForUser(budget.categoryId, userId)
                        ?: return@withSaveLoadingFeedback
                    budgetRepository.updateBudget(
                        existing.copy(
                            categoryId = ownedCategory.categoryId,
                            minValue = budget.minValue,
                            maxValue = budget.maxValue,
                            year = budget.year,
                            month = budget.month
                        )
                    )
                },
                onComplete = onComplete
            )
        }
    }

    fun deleteBudgetById(budgetId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val userId = authRepo.currentUserIdOrNull() ?: return@launch
            val budget = budgetRepository.getBudgetForUser(budgetId, userId) ?: return@launch
            budgetRepository.deleteBudget(budget)
        }
    }

    fun getAllCategories(): Flow<List<Category>> =
        authRepo.currentUserIdFlow().flatMapLatest { userId ->
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                categoryRepository.getAllCategories(userId).map { list ->
                    list + Category(
                        categoryId = -1,
                        userId = "",
                        name = "Add Category",
                        icon = "",
                        color = ""
                    )
                }
            }
        }

    val expenses = authRepo.currentUserIdFlow()
        .flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else expenseRepository.getExpensesForUser(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000, replayExpirationMillis = Long.MAX_VALUE),
            initialValue = emptyList()
        )

    val budgetUiModels = authRepo.currentUserIdFlow()
        .flatMapLatest { userId ->
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    budgetRepository.getBudgetsForUser(userId),
                    categoryRepository.getAllCategories(userId),
                    expenseRepository.getExpensesForUser(userId)
                ) { budgets, categories, expenses ->
                    buildBudgetUiModels(budgets, categories, expenses)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000, replayExpirationMillis = Long.MAX_VALUE),
            initialValue = emptyList()
        )

    private fun buildBudgetUiModels(
        budgets: List<Budget>,
        categories: List<Category>,
        expenses: List<com.group3.splurge.data.local.entities.Expense>
    ): List<BudgetUiModel> {
        val currentDate = LocalDate.now()

        return budgets.mapNotNull { budget ->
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
                isActive = budget.year == currentDate.year &&
                    budget.month == currentDate.monthValue,
                spentAmount = spentAmount,
                budgetMinAmount = budget.minValue,
                budgetMaxAmount = budget.maxValue,
                iconName = category.icon,
                iconColorHex = category.color
            )
        }
    }
}
