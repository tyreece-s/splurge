package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepo: CategoryRepository,
    private val authRepo: AuthRepository
) : ViewModel() {
    fun addCategory(
        name: String,
        icon: String,
        color: String
    ) {
        // TODO: There should be some error handling here
        val userId = authRepo.getCurrentUser()?.uid

        viewModelScope.launch {
            val category = Category(
                categoryId = 0,
                userId = userId!!,
                name = name,
                icon = icon,
                color = color
            )

            categoryRepo.insertCategory(category)
        }
    }
}