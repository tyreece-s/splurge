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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject
import kotlin.collections.plus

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

    fun getExpense(id: Int): Expense {
        return expenseDao.getExpense(id)
    }

    fun getAllCategories(): Flow<List<Category>> {
        // TODO: There should be some error handling here
        val userId = authRepo.getCurrentUser()?.uid!!

        // Dirty Trick, add an empty Category at the end of the list. This 'becomes' the
        // 'Add Category' PickerItem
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