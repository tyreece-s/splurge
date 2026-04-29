package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.navigation.Screen
import com.group3.splurge.viewmodel.BudgetViewModel

@Composable
fun BudgetEditScreen(
    budgetId: Int,
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgets.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    val budget = budgets.find { it.budgetId == budgetId }

    if (budget == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    var budgetValue by remember(budget.budgetId) {
        mutableStateOf(budget.value.toString())
    }

    var selectedCategory by remember(budget.budgetId, categories) {
        mutableStateOf(categories.find { it.categoryId == budget.categoryId })
    }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showBudgetValuePicker by remember { mutableStateOf(false) }

    var budgetValueError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    BudgetCreateContent(
        budgetValue = budgetValue,
        selectedCategory = selectedCategory,
        categories = categories,

        screenTitle = "Edit Budget",
        buttonText = "Update Budget",

        showCategoryPicker = showCategoryPicker,
        showBudgetValuePicker = showBudgetValuePicker,
        budgetValueError = budgetValueError,
        categoryError = categoryError,

        onCategoryClick = { showCategoryPicker = true },
        onBudgetValueClick = { showBudgetValuePicker = true },

        onDismissBudgetValuePicker = { showBudgetValuePicker = false },
        onDismissCategoryPicker = { showCategoryPicker = false },

        onBudgetValueConfirmed = { value ->
            budgetValue = value
            budgetValueError = null
            showBudgetValuePicker = false
        },

        onCategorySelected = { category: Category ->
            if (category.categoryId == -1) {
                showCategoryPicker = false
                navController.navigate(Screen.AddCategory.route)
            } else {
                selectedCategory = category
                categoryError = null
                showCategoryPicker = false
            }
        },

        onSaveClick = {
            val value = budgetValue.toDoubleOrNull()

            budgetValueError = if (value == null) "Please enter a valid budget value" else null
            categoryError = if (selectedCategory == null) "Please select a category" else null

            if (value != null && selectedCategory != null) {
                viewModel.updateBudget(
                    budget.copy(
                        categoryId = selectedCategory!!.categoryId,
                        value = value
                    )
                )

                navController.popBackStack()
            }
        },

        onNavigateBack = {
            navController.popBackStack()
        }
    )
}