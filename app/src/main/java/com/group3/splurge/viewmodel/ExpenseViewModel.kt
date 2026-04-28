package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentExpense = MutableStateFlow<Expense?>(null)
    val currentExpense: StateFlow<Expense?> = _currentExpense.asStateFlow()

    val categories: StateFlow<List<Category>> = flow {
        val userId = authRepo.getCurrentUser()?.uid ?: return@flow
        categoryDao.getUserCategories(userId).collect { list ->
            emit(list + Category(
                categoryId = -1,
                userId = "",
                name = "Add Category",
                icon = "",
                color = ""
            ))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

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

    fun loadExpense(id: Int) {
        viewModelScope.launch {
            _currentExpense.value = expenseDao.getExpense(id)
        }
    }

    fun saveExpense(
        amount: Double,
        categoryId: Int,
        description: String?,
        recurrence: Recurrence,
        photoUrl: String?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val expense = Expense(
                    expenseId = 0,
                    categoryId = categoryId,
                    value = amount,
                    createdAt = OffsetDateTime.now(),
                    description = description,
                    photoUrl = photoUrl,
                    recurrence = recurrence
                )
                expenseDao.insertExpense(expense)
                loadExpenses()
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
                loadExpenses()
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