package com.group3.splurge.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import com.group3.splurge.ui.converters.textToIcon
import android.graphics.Color as AndroidColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: ExpenseViewModel = viewModel()
) {
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CategoryUiModel?>(null) }
    var description by remember { mutableStateOf("") }
    var showCategoryPicker by remember { mutableStateOf(false) }

    val currentDate = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

    // Sample categories using the new CategoryUiModel (icon as String, colorHex as String)
    val sampleCategories = listOf(
        CategoryUiModel("1", "Food", "restaurant", "#EA580C"),
        CategoryUiModel("2", "Shopping", "shopping_bag", "#2563EB"),
        CategoryUiModel("3", "Transport", "directions_car", "#7C3AED"),
        CategoryUiModel("4", "Leisure", "movie", "#DB2777"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top header bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Text(
                    text = "Add Expense",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = AppTypography.titleMedium
                )

                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Form card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-60).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            // Amount field
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Amount",
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { newAmount ->
                        if (newAmount.isEmpty() || newAmount.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                            amount = newAmount
                        }
                    },
                    placeholder = { Text("0.00") },
                    leadingIcon = { Text("R", color = MaterialTheme.colorScheme.primary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            FormRow(
                title = "Category",
                icon = Icons.Outlined.Category,
                description = selectedCategory?.label ?: "Select a category",
                onClick = { showCategoryPicker = true }
            )

            FormRow(
                title = "Date",
                icon = Icons.Outlined.CalendarToday,
                description = currentDate,
                onClick = { }
            )

            FormRow(
                title = "Description",
                icon = Icons.Outlined.Description,
                description = description.ifBlank { "Optional" },
                onClick = { }
            )
        }

        // Dscrpt input
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description (optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Save button
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            onClick = {
                val amountValue = amount.toDoubleOrNull()
                if (amountValue != null && selectedCategory != null) {
                    viewModel.saveExpense(
                        amount = amountValue,
                        categoryId = selectedCategory!!.id.toInt(),
                        description = description
                    )
                    onNavigateBack()
                }
            },
            enabled = amount.isNotBlank() && selectedCategory != null,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "Save Expense",
                color = MaterialTheme.colorScheme.onPrimary,
                style = AppTypography.bodyMedium
            )
        }
    }

    // Category picker bottom sheet
    if (showCategoryPicker) {
        BottomSheetPicker(
            title = "Select Category",
            items = sampleCategories,
            onDismissRequest = { showCategoryPicker = false }
        ) { category ->
            // Convert String icon to ImageVector using textToIcon
            // Convert String colorHex to Color using parseColor
            PickerItem(
                label = category.label,
                icon = textToIcon(category.icon),
                color = Color(AndroidColor.parseColor(category.colorHex)),
                onClick = {
                    selectedCategory = category
                    showCategoryPicker = false
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddExpenseScreenPreview() {
    SplurgeTheme {
        AddExpenseScreen()
    }
}