package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepo: CategoryRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    val expenses = expenseRepository
        .getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getAllCategoriesWithTail(): Flow<List<Category>> {
        val userId = authRepo.getCurrentUser()?.uid ?: ""
        return categoryRepo.getAllCategories(userId).map { list ->
            list + Category(
                categoryId = -1,
                userId = "",
                name = "Add Category",
                icon = "",
                color = ""
            )
        }
    }

    fun getAllCategories(): Flow<List<Category>> {
        val userId = authRepo.getCurrentUser()?.uid ?: ""
        return categoryRepo.getAllCategories(userId)
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentExpense = MutableStateFlow<Expense?>(null)
    val currentExpense: StateFlow<Expense?> = _currentExpense.asStateFlow()

    fun loadExpense(id: Int) {
        viewModelScope.launch {
            _currentExpense.value = expenseRepository.getExpense(id)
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
        endTime: OffsetDateTime? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                expenseRepository.insertExpense(
                    Expense(
                        expenseId = 0,
                        categoryId = categoryId,
                        value = amount,
                        createdAt = OffsetDateTime.now(),
                        description = description,
                        photoUrl = photoUrl,
                        recurrence = recurrence,
                        date = date,
                        startTime = startTime,
                        endTime = endTime
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseRepository.deleteExpense(expense)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseRepository.updateExpense(expense)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}