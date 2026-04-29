package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.BudgetRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.ExpenseRepository
import com.group3.splurge.ui.models.BudgetUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val authRepo: AuthRepository,
    private val categoryRepo: CategoryRepository,
    private val budgetRepo: BudgetRepository
    ) : ViewModel() {
    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    val expenses = expenseRepository
        .getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadDisplayName()
    }

    fun getAllCategories(): Flow<List<Category>> {
        val userId = authRepo.getCurrentUser()?.uid ?: ""
        return categoryRepo.getAllCategories(userId)
    }

    fun loadDisplayName() {
        viewModelScope.launch {
            _displayName.value = authRepo.getCurrentUser()?.displayName ?: "there"
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
        }
    }

    val budgetUiModels = combine(
        budgetRepo.getAllBudgets(),
        getAllCategories(),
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
                isActive = budget.year == currentDate.year &&
                        budget.month == currentDate.monthValue,
                spentAmount = spentAmount,
                budgetMaxAmount = budget.maxValue,
                budgetMinAmount = budget.minValue,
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