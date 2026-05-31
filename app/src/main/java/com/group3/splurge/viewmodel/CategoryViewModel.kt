package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import com.group3.splurge.util.withSaveLoadingFeedback
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepo: CategoryRepository,
    private val authRepo: AuthRepository
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun addCategory(
        name: String,
        icon: String,
        color: String,
        onComplete: () -> Unit = {}
    ) {
        // TODO: There should be some error handling here
        val userId = authRepo.getCurrentUser()?.uid

        viewModelScope.launch {
            withSaveLoadingFeedback(
                setLoading = { _isLoading.value = it },
                block = {
                    val category = Category(
                        categoryId = 0,
                        userId = userId!!,
                        name = name,
                        icon = icon,
                        color = color
                    )
                    categoryRepo.insertCategory(category)
                },
                onComplete = onComplete
            )
        }
    }
}