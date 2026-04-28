package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel

@Composable
fun BudgetCreateScreen(
    viewModel: BudgetViewModel = hiltViewModel()
){
    var budgetValue by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CategoryUiModel?>(null) }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showBudgetValuePicker by remember { mutableStateOf(false) }

    BudgetCreateContent(
        budgetValue = budgetValue,
        selectedCategory = selectedCategory,
        showCategoryPicker = showCategoryPicker,
        showBudgetValuePicker = showBudgetValuePicker,

        onCategoryClick = { showCategoryPicker = true },
        onBudgetValueClick = { showBudgetValuePicker = true },

        onDismissBudgetValuePicker = {showBudgetValuePicker = false},
        onDismissCategoryPicker = {showCategoryPicker = false},

        onBudgetValueConfirmed = { value ->
            budgetValue = value
            showBudgetValuePicker = false
        },
        onCategorySelected = { category ->
            selectedCategory = category
            showCategoryPicker = false
        },

        onSaveClick = {
            val value = budgetValue.toDoubleOrNull()
            if (value != null && selectedCategory != null) {
                // viewModel.addBudget(...)
            }
        }

    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetCreateContent(
    budgetValue: String,
    selectedCategory: CategoryUiModel?,
    showCategoryPicker: Boolean,
    showBudgetValuePicker: Boolean,

    onBudgetValueClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onSaveClick: () -> Unit,

    onBudgetValueConfirmed: (String) -> Unit,
    onCategorySelected: (CategoryUiModel) -> Unit,

    onDismissBudgetValuePicker: () -> Unit,
    onDismissCategoryPicker: () -> Unit
) {
    val categories = listOf(
        CategoryUiModel("1", "Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
        CategoryUiModel("2", "Shopping", Icons.Default.ShoppingBag, Color(0xFF2563EB)),
        CategoryUiModel("3", "Transport", Icons.Default.DirectionsCar, Color(0xFF7C3AED))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ){
        Text("Add Budget", style = AppTypography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        FormRow(
            title = "Budget Value",
            description = if (budgetValue.isBlank()) "Enter Value Here" else "ZAR $budgetValue",
            icon = Icons.Default.AccountBalanceWallet,
            onClick = onBudgetValueClick
        )

        FormRow(
            title = "Category",
            description = selectedCategory?.label ?: "Select category",
            icon = Icons.Default.Category,
            onClick = onCategoryClick
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onSaveClick) {
            Text("Save Budget")
        }
    }
    if (showBudgetValuePicker) {
        BottomSheetField(
            name = "Budget Value",
            title = "Enter Budget Value",
            initialValue = budgetValue,
            onDismiss = onDismissBudgetValuePicker,
            onConfirm = { value ->
                val cleanValue = value.toDoubleOrNull()

                if (cleanValue != null) {
                    onBudgetValueConfirmed(value)
                }
            }
        )
    }

    if (showCategoryPicker){
        BottomSheetPicker(
            title = "Select Category",
            items = categories,
            onDismissRequest = onDismissCategoryPicker
        ) { category ->
            PickerItem(
                label = category.label,
                icon = category.icon,
                color = category.color,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun BudgetCreateScreenPreview() {
    SplurgeTheme {
        BudgetCreateContent(
            budgetValue = "2500",
            selectedCategory = CategoryUiModel(
                "1", "Food", Icons.Default.Restaurant, Color(0xFFEA580C)
            ),
            showCategoryPicker = false,
            showBudgetValuePicker = false,
            onBudgetValueClick = {},
            onCategoryClick = {},
            onSaveClick = {},
            onBudgetValueConfirmed = {},
            onCategorySelected = {},
            onDismissCategoryPicker = {},
            onDismissBudgetValuePicker = {}
        )
    }
}