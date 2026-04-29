package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.CategoryRepository
import com.group3.splurge.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val authRepo: AuthRepository,
    private val categoryRepo: CategoryRepository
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
}