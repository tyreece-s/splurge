package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repo: CategoryRepository
) : ViewModel() {
    fun addCategory(
        name: String,
        icon: String,
        color: String
    ) {
        viewModelScope.launch {
            val category = Category(
                categoryId = 0,
                userId = "",
                name = name,
                icon = icon,
                color = color
            )

            repo.insertCategory(category)
        }
    }
}