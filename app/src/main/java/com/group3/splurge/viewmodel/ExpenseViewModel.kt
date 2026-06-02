@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.group3.splurge.util.withSaveLoadingFeedback
import java.time.OffsetDateTime
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepo: CategoryRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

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

    fun getAllCategoriesWithTail(): Flow<List<Category>> =
        authRepo.currentUserIdFlow().flatMapLatest { userId ->
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                categoryRepo.getAllCategories(userId).map { list ->
                    list + Category(
                        categoryId = -1,
                        userId = "",
                        name = "Add",
                        icon = "",
                        color = ""
                    )
                }
            }
        }

    fun getAllCategories(): Flow<List<Category>> =
        authRepo.currentUserIdFlow().flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else categoryRepo.getAllCategories(userId)
        }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _currentExpense = MutableStateFlow<Expense?>(null)
    val currentExpense: StateFlow<Expense?> = _currentExpense.asStateFlow()

    fun loadExpense(id: Int) {
        viewModelScope.launch {
            val userId = authRepo.currentUserIdOrNull() ?: return@launch
            _currentExpense.value = expenseRepository.getExpenseForUser(id, userId)
        }
    }

    fun saveExpense(
        amount: Double,
        categoryId: Int,
        date: OffsetDateTime,
        description: String?,
        recurrence: Recurrence,
        photoUrl: String?,
        startTime: OffsetDateTime? = null,
        endTime: OffsetDateTime? = null,
        onComplete: () -> Unit = {}
    ) {
        val userId = authRepo.currentUserIdOrNull() ?: return
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    val ownedCategory = categoryRepo.getCategoryForUser(categoryId, userId)
                        ?: return@withSaveLoadingFeedback
                    val now = OffsetDateTime.now()
                    val expenseDate = if (date.toLocalDate() == now.toLocalDate()) now else date
                    expenseRepository.insertExpense(
                        Expense(
                            expenseId = 0,
                            categoryId = ownedCategory.categoryId,
                            value = amount,
                            createdAt = now,
                            description = description,
                            photoUrl = photoUrl,
                            recurrence = recurrence,
                            date = expenseDate,
                            startTime = startTime,
                            endTime = endTime
                        )
                    )
                },
                onComplete = onComplete
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            val userId = authRepo.currentUserIdOrNull() ?: return@launch
            val owned = expenseRepository.getExpenseForUser(expense.expenseId, userId) ?: return@launch
            try {
                expenseRepository.deleteExpense(owned)
            } catch (e: Exception) {
                android.util.Log.e("ExpenseViewModel", "Delete expense failed: ${e.message}")
            }
        }
    }

    fun updateExpense(
        expense: Expense,
        onComplete: () -> Unit = {}
    ) {
        val userId = authRepo.currentUserIdOrNull() ?: return
        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isSaving.value = it },
                block = {
                    val existing = expenseRepository.getExpenseForUser(expense.expenseId, userId)
                        ?: return@withSaveLoadingFeedback
                    val ownedCategory = categoryRepo.getCategoryForUser(expense.categoryId, userId)
                        ?: return@withSaveLoadingFeedback
                    expenseRepository.updateExpense(
                        existing.copy(
                            categoryId = ownedCategory.categoryId,
                            value = expense.value,
                            description = expense.description,
                            photoUrl = expense.photoUrl,
                            recurrence = expense.recurrence,
                            date = expense.date,
                            startTime = expense.startTime,
                            endTime = expense.endTime
                        )
                    )
                },
                onComplete = onComplete
            )
        }
    }
}
