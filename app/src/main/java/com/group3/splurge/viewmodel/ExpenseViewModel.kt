package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject
import androidx.room.Update

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                expenseDao.getAllExpenses().collect { expenseList ->
                    _expenses.value = expenseList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _isLoading.value = false
            }
        }
    }

    fun saveExpense(
        amount: Double,
        categoryId: Int,
        description: String,
        recurrence: Recurrence = Recurrence.NEVER
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentExpenses = _expenses.value
                val nextId = (currentExpenses.maxOfOrNull { it.expenseId } ?: 0) + 1

                val expense = Expense(
                    expenseId = nextId,
                    categoryId = categoryId,
                    value = amount,
                    createdAt = OffsetDateTime.now(),
                    description = description,
                    photoUrl = null,
                    recurrence = recurrence
                )
                expenseDao.insertExpense(expense)
                loadExpenses()  // refreshes list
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
                expenseDao.deleteExpense(expense)
                loadExpenses()  // refreshes list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseDao.updateExpense(expense)
                loadExpenses()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}