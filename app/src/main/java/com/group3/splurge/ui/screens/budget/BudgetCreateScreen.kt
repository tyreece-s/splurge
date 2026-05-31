package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.onColorFor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.viewmodel.BudgetViewModel
import java.time.LocalDate

@Composable
fun BudgetCreateScreen(
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
){
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    var budgetMinValue by remember { mutableStateOf("") }
    var budgetMaxValue by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showBudgetMinValuePicker by remember { mutableStateOf(false) }
    var showBudgetMaxValuePicker by remember { mutableStateOf(false) }

    var budgetMinValueError by remember { mutableStateOf<String?>(null) }
    var budgetMaxValueError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    BudgetCreateContent(
        budgetMinValue = budgetMinValue,
        budgetMaxValue = budgetMaxValue,
        selectedCategory = selectedCategory,
        categories = categories,

        screenTitle = "Add Budget",
        buttonText = "Save Budget",

        showCategoryPicker = showCategoryPicker,
        showBudgetMinValuePicker = showBudgetMinValuePicker,
        showBudgetMaxValuePicker = showBudgetMaxValuePicker,

        budgetMinValueError = budgetMinValueError,
        budgetMaxValueError = budgetMaxValueError,
        categoryError = categoryError,

        onCategoryClick = { showCategoryPicker = true },
        onBudgetMinValueClick = { showBudgetMinValuePicker = true },
        onBudgetMaxValueClick = { showBudgetMaxValuePicker = true },

        onDismissBudgetMinValuePicker = {showBudgetMinValuePicker = false},
        onDismissBudgetMaxValuePicker = {showBudgetMaxValuePicker = false},
        onDismissCategoryPicker = {showCategoryPicker = false},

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
        onCategorySelected = { category ->
            if (category.categoryId == -1){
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
            val currentDate = LocalDate.now()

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
                viewModel.addBudget(
                    categoryId = selectedCategory!!.categoryId,
                    minValue = minValue,
                    maxValue = maxValue,
                    year = currentDate.year,
                    month = currentDate.monthValue
                )

                navController.popBackStack()
            }
        },
        onNavigateBack = {
            navController.popBackStack()
        },
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetCreateContent(
    budgetMinValue: String,
    budgetMaxValue: String,
    selectedCategory: Category?,
    categories: List<Category>,

    screenTitle: String,
    buttonText: String,

    showCategoryPicker: Boolean,
    showBudgetMinValuePicker: Boolean,
    showBudgetMaxValuePicker: Boolean,

    budgetMinValueError: String?,
    budgetMaxValueError: String?,
    categoryError: String?,

    onBudgetMinValueClick: () -> Unit,
    onBudgetMaxValueClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onSaveClick: () -> Unit,

    onBudgetMinValueConfirmed: (String) -> Unit,
    onBudgetMaxValueConfirmed: (String) -> Unit,
    onDismissBudgetMinValuePicker: () -> Unit,
    onDismissBudgetMaxValuePicker: () -> Unit,

    onCategorySelected: (Category) -> Unit,

    onDismissCategoryPicker: () -> Unit,

    onNavigateBack: () -> Unit
) {
    // Banner + save button take on the selected category's colour, falling back to the
    // theme primary while nothing is chosen.
    val accentColor = selectedCategory
        ?.color
        ?.takeIf { it.isNotBlank() }
        ?.let { hexToColor(it) }
        ?: MaterialTheme.colorScheme.primary
    val onAccentColor = onColorFor(accentColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    accentColor,
                    shape = RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = onAccentColor
                    )
                }

                Text(
                    text = screenTitle,
                    color = onAccentColor,
                    style = AppTypography.titleMedium
                )

                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-60).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            FormRow(
                title = "Budget Min Value",
                description = if (budgetMinValue.isBlank()) "Enter value here" else "R$budgetMinValue",
                icon = Icons.Default.AccountBalanceWallet,
                errorMessage = budgetMinValueError,
                onClick = onBudgetMinValueClick
            )

            FormRow(
                title = "Budget Max Value",
                description = if (budgetMaxValue.isBlank()) "Enter value here" else "R$budgetMaxValue",
                icon = Icons.Default.AccountBalanceWallet,
                errorMessage = budgetMaxValueError,
                onClick = onBudgetMaxValueClick
            )

            FormRow(
                title = "Category",
                description = selectedCategory?.name ?: "Select category",
                icon = Icons.Default.Category,
                errorMessage = categoryError,
                onClick = onCategoryClick
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            onClick = onSaveClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = onAccentColor
            )
        ) {
            Text(
                text = buttonText,
                color = onAccentColor,
                style = AppTypography.bodyMedium
            )
        }
    }
    if (showBudgetMinValuePicker) {
        BottomSheetField(
            name = "Budget Min Value",
            title = "Enter Min Budget Value",
            initialValue = budgetMinValue,
            onDismiss = onDismissBudgetMinValuePicker,
            onConfirm = { value ->
                val cleanValue = value.toDoubleOrNull()

                if (cleanValue != null) {
                    onBudgetMinValueConfirmed(value)
                }
            }
        )
    }

    if (showBudgetMaxValuePicker) {
        BottomSheetField(
            name = "Budget Max Value",
            title = "Enter Max Budget Value",
            initialValue = budgetMaxValue,
            onDismiss = onDismissBudgetMaxValuePicker,
            onConfirm = { value ->
                val cleanValue = value.toDoubleOrNull()

                if (cleanValue != null) {
                    onBudgetMaxValueConfirmed(value)
                }
            }
        )
    }

    if (showCategoryPicker) {
        BottomSheetPicker(
            title = "Select Category",
            items = categories,
            onDismissRequest = onDismissCategoryPicker
        ) { category ->
            if (category.categoryId == -1) {
                PickerItem(
                    label = category.name,
                    icon = Icons.Outlined.AddBox,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { onCategorySelected(category) }
                )
            } else {
                PickerItem(
                    label = category.name,
                    icon = textToIcon(category.icon),
                    color = hexToColor(category.color),
                    onClick = { onCategorySelected(category) }
                )
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun BudgetCreateScreenPreview() {
//    SplurgeTheme {
//        BudgetCreateContent(
//            budgetValue = "2500",
//            selectedCategory = CategoryUiModel("Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
//            showCategoryPicker = false,
//            showBudgetValuePicker = false,
//            onBudgetValueClick = {},
//            onCategoryClick = {},
//            onSaveClick = {},
//            onBudgetValueConfirmed = {},
//            onCategorySelected = {},
//            onDismissCategoryPicker = {},
//            onDismissBudgetValuePicker = {},
//            onNavigateBack = {}
//        )
//    }
//}