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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel
import java.time.LocalDate

@Composable
fun BudgetCreateScreen(
    navController: NavController,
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
            val currentDate = LocalDate.now()

            if (value != null && selectedCategory != null) {
                viewModel.addBudget(
                    categoryId = 0, // need to wire this up to the correct category ID
                    value = value,
                    year = currentDate.year,
                    month = currentDate.monthValue
                )
            }

            navController.popBackStack()
        },
        onNavigateBack = {
            navController.popBackStack()
        },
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
    onDismissCategoryPicker: () -> Unit,

    onNavigateBack: () -> Unit
) {
    val categories = listOf(
        CategoryUiModel("Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
        CategoryUiModel("Shopping", Icons.Default.ShoppingBag, Color(0xFF2563EB)),
        CategoryUiModel("Transport", Icons.Default.DirectionsCar, Color(0xFF7C3AED)),
        CategoryUiModel("Leisure", Icons.Default.Movie, Color(0xFFDB2777)),
        CategoryUiModel("Health", Icons.Default.MedicalServices, Color(0xFF16A34A)),
        CategoryUiModel("Home", Icons.Default.Home, Color(0xFF4F46E5)),
        CategoryUiModel("Education", Icons.Default.School, Color(0xFFD97706)),
        CategoryUiModel("Travel", Icons.Default.Flight, Color(0xFF0891B2)),
        CategoryUiModel("Sports", Icons.Default.FitnessCenter, Color(0xFFDC2626)),
        CategoryUiModel("Finance", Icons.Default.AccountBalance, Color(0xFF059669)),
        CategoryUiModel("Bills", Icons.Default.Payments, Color(0xFF6366F1))
    )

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
                    Color(0xFFD7C4FF),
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
                        tint = Color.White
                    )
                }

                Text(
                    text = "Add Budget",
                    color = Color.White,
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
                title = "Budget Value",
                description = if (budgetValue.isBlank()) "Enter value here" else "R$budgetValue",
                icon = Icons.Default.AccountBalanceWallet,
                onClick = onBudgetValueClick
            )

            FormRow(
                title = "Category",
                description = selectedCategory?.label ?: "Select category",
                icon = Icons.Default.Category,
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
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Save Budget",
                color = MaterialTheme.colorScheme.onPrimary,
                style = AppTypography.bodyMedium
            )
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
            selectedCategory = CategoryUiModel("Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
            showCategoryPicker = false,
            showBudgetValuePicker = false,
            onBudgetValueClick = {},
            onCategoryClick = {},
            onSaveClick = {},
            onBudgetValueConfirmed = {},
            onCategorySelected = {},
            onDismissCategoryPicker = {},
            onDismissBudgetValuePicker = {},
            onNavigateBack = {}
        )
    }
}