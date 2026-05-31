package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import com.group3.splurge.ui.components.common.LoadingOverlay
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
    val isSaving by viewModel.isSaving.collectAsState()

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

    var budgetMinValue by remember(budget.budgetId) {
        mutableStateOf(budget.minValue.toString())
    }

    var budgetMaxValue by remember(budget.budgetId) {
        mutableStateOf(budget.maxValue.toString())
    }

    var selectedCategory by remember(budget.budgetId, categories) {
        mutableStateOf(categories.find { it.categoryId == budget.categoryId })
    }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showBudgetMinValuePicker by remember { mutableStateOf(false) }
    var showBudgetMaxValuePicker by remember { mutableStateOf(false) }

    var budgetMinValueError by remember { mutableStateOf<String?>(null) }
    var budgetMaxValueError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }


    Box(modifier = Modifier.fillMaxSize()) {
    BudgetCreateContent(
        isSaving = isSaving,
        budgetMinValue = budgetMinValue,
        budgetMaxValue = budgetMaxValue,
        selectedCategory = selectedCategory,
        categories = categories,

        screenTitle = "Edit Budget",
        buttonText = "Update Budget",

        showCategoryPicker = showCategoryPicker,
        showBudgetMinValuePicker = showBudgetMinValuePicker,
        showBudgetMaxValuePicker = showBudgetMaxValuePicker,

        budgetMinValueError = budgetMinValueError,
        budgetMaxValueError = budgetMaxValueError,
        categoryError = categoryError,

        onCategoryClick = { showCategoryPicker = true },
        onBudgetMinValueClick = { showBudgetMinValuePicker = true },
        onBudgetMaxValueClick = { showBudgetMaxValuePicker = true },

        onDismissBudgetMinValuePicker = { showBudgetMinValuePicker = false },
        onDismissBudgetMaxValuePicker = { showBudgetMaxValuePicker = false },
        onDismissCategoryPicker = { showCategoryPicker = false },


        onBudgetMinValueConfirmed = { value ->
            budgetMinValue = value
            budgetMinValueError = null
            showBudgetMinValuePicker = false
        },

        onBudgetMaxValueConfirmed = { value ->
            budgetMaxValue = value
            budgetMaxValueError = null
            showBudgetMaxValuePicker = false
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
            val minValue = budgetMinValue.toDoubleOrNull()
            val maxValue = budgetMaxValue.toDoubleOrNull()

            budgetMinValueError = if (minValue == null) "Please enter a valid minimum value" else null
            budgetMaxValueError = if (maxValue == null) "Please enter a valid maximum value" else null
            categoryError = if (selectedCategory == null) "Please select a category" else null

            if (minValue != null && maxValue != null && minValue > maxValue) {
                budgetMinValueError = "Minimum cannot be greater than maximum"
                budgetMaxValueError = "Maximum must be greater than minimum"
            }

            if (
                minValue != null &&
                maxValue != null &&
                minValue <= maxValue &&
                selectedCategory != null
            ) {
                viewModel.updateBudget(
                    budget.copy(
                        categoryId = selectedCategory!!.categoryId,
                        minValue = minValue,
                        maxValue = maxValue
                    ),
                    onComplete = { navController.popBackStack() }
                )
            }
        },
        onNavigateBack = {
            navController.popBackStack()
        }
    )

        if (isSaving) {
            LoadingOverlay()
        }
    }
}