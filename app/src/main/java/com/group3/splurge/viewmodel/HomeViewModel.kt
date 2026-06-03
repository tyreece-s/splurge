@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.BudgetRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.DataSyncRepository
import com.group3.splurge.data.repository.ExpenseRepository
import com.group3.splurge.ui.models.BudgetUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val authRepo: AuthRepository,
    private val categoryRepo: CategoryRepository,
    private val budgetRepo: BudgetRepository,
    private val dataSync: DataSyncRepository
) : ViewModel() {
    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    val isSyncing: StateFlow<Boolean> = dataSync.isSyncing

    val expenses = authRepo.activeUserIdState()
        .flatMapLatest { userId ->
            if (userId.isNullOrBlank()) flowOf(emptyList())
            else expenseRepository.getExpensesForUser(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            authRepo.syncLocalUserIfLoggedIn()
        }
        viewModelScope.launch {
            authRepo.activeUserIdState().collect { userId ->
                _displayName.value = if (userId.isNullOrBlank()) {
                    "there"
                } else {
                    authRepo.resolveDisplayName().ifBlank { "there" }
                }
            }
        }
    }

    fun getAllCategories(): Flow<List<Category>> =
        authRepo.activeUserIdState().flatMapLatest { userId ->
            if (userId.isNullOrBlank()) flowOf(emptyList())
            else categoryRepo.getAllCategories(userId)
        }

    fun logout(onLoggedOut: () -> Unit = {}) {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            try {
                authRepo.logout()
                onLoggedOut()
            } finally {
                _isLoggingOut.value = false
            }
        }
    }

    val budgetUiModels = authRepo.activeUserIdState()
        .flatMapLatest { userId ->
            if (userId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                combine(
                    budgetRepo.getBudgetsForUser(userId),
                    categoryRepo.getAllCategories(userId),
                    expenseRepository.getExpensesForUser(userId)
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
                            isActive = budget.year == currentDate.year &&
                                budget.month == currentDate.monthValue,
                            spentAmount = spentAmount,
                            budgetMaxAmount = budget.maxValue,
                            budgetMinAmount = budget.minValue,
                            iconName = category.icon,
                            iconColorHex = category.color
                        )
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )
}
