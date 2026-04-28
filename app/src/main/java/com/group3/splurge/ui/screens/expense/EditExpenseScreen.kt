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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetDatePicker
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.models.RecurrenceUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseScreen(
    expense: Expense,
    onNavigateBack: () -> Unit = {},
    onAddCategory: () -> Unit = {},
    viewModel: ExpenseViewModel = viewModel()
) {
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    var amount: Double? by remember { mutableStateOf(expense.value) }
    var categoryId: Int? by remember { mutableStateOf(expense.categoryId) }
    var description: String? by remember { mutableStateOf(expense.description) }
    var recurrenceOption: Recurrence by remember { mutableStateOf(expense.recurrence) }
    var date: OffsetDateTime by remember { mutableStateOf(expense.createdAt) }

    var amountFormatted: String? by remember { mutableStateOf(
        "R${String.format("%.2f", expense.value)}"
    )}

    var categoryName: String? by remember { mutableStateOf(
        categories.find { c -> c.categoryId == categoryId }?.name
    )}

    var recurrenceFormatted: String by remember {
        mutableStateOf(
            when (expense.recurrence) {
                Recurrence.NEVER -> "Never"
                Recurrence.DAILY -> "Daily"
                Recurrence.WEEKLY -> "Weekly"
                Recurrence.MONTHLY -> "Monthly"
                Recurrence.YEARLY -> "Yearly"
                else -> "Never"
            }
        )
    }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showAmountSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var showRecurrencePicker by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    var amountError: String? by remember { mutableStateOf(null) }
    var categoryError: String? by remember { mutableStateOf(null) }

    val recurrenceOptions = listOf(
        RecurrenceUiModel("Never", Icons.Outlined.Close, Recurrence.NEVER),
        RecurrenceUiModel("Daily", Icons.Outlined.EventRepeat, Recurrence.DAILY),
        RecurrenceUiModel("Weekly", Icons.Outlined.EventRepeat, Recurrence.WEEKLY),
        RecurrenceUiModel("Monthly", Icons.Outlined.EventRepeat, Recurrence.MONTHLY),
        RecurrenceUiModel("Yearly", Icons.Outlined.EventRepeat, Recurrence.YEARLY)
    )

    val sampleCategories = listOf(
        CategoryUiModel("Food", Icons.Default.Restaurant, Color(0xFFEA580C)),
        CategoryUiModel("Shopping", Icons.Default.ShoppingBag, Color(0xFF2563EB)),
        CategoryUiModel("Transport", Icons.Default.DirectionsCar, Color(0xFF7C3AED)),
        CategoryUiModel("Leisure", Icons.Default.Movie, Color(0xFFDB2777)),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFD7C4FF), shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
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
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "Edit Expense",
                    color = Color.White,
                    style = AppTypography.titleMedium
                )

                IconButton(onClick = { showDeleteConfirmation = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-60).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            FormRow(
                title = "Amount",
                icon = Icons.Outlined.Money,
                description = amountFormatted ?: "Enter an amount",
                errorMessage = amountError,
                onClick = { showAmountSheet = true }
            )

            FormRow(
                title = "Category",
                icon = Icons.Outlined.Category,
                description = categoryName ?: "Select a category",
                errorMessage = categoryError,
                onClick = { showCategoryPicker = true }
            )

            FormRow(
                title = "Date",
                icon = Icons.Outlined.CalendarToday,
                description = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                onClick = { showDatePicker = true }
            )

            FormRow(
                title = "Description",
                icon = Icons.Outlined.Description,
                description = description ?: "Optional",
                onClick = { showDescriptionSheet = true }
            )

            FormRow(
                title = "Recurrence",
                icon = Icons.Outlined.Autorenew,
                description = recurrenceFormatted,
                onClick = { showRecurrencePicker = true }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            onClick = {
                var hasError = false
                if (amount == null) {
                    amountError = "Please enter an amount"
                    hasError = true
                }
                if (categoryId == null) {
                    categoryError = "Please pick a category"
                    hasError = true
                }

                if (!hasError) {
                    val updatedExpense = expense.copy(
                        value = amount ?: 0.0,
                        categoryId = categoryId ?: 0,
                        description = description,
                        recurrence = recurrenceOption,
                        createdAt = date
                    )
                    viewModel.updateExpense(updatedExpense)
                    onNavigateBack()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "Update Expense",
                color = MaterialTheme.colorScheme.onPrimary,
                style = AppTypography.bodyMedium
            )
        }

        if (showAmountSheet) {
            BottomSheetField(
                name = "Amount",
                title = "Enter An Amount",
                initialValue = amount?.toString() ?: "",
                onDismiss = {
                    if (amount == null) {
                        amountError = "Please enter an amount"
                    }
                    showAmountSheet = false
                },
                onConfirm = { input ->
                    if (input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amount = input.toDoubleOrNull()
                        amountFormatted = "R${String.format("%.2f", amount)}"
                        amountError = null
                    } else {
                        amountError = "Please enter a valid number"
                    }
                    showAmountSheet = false
                }
            )
        }

        if (showCategoryPicker) {
            BottomSheetPicker(
                title = "Select Category",
                items = categories,
                onDismissRequest = {
                    if (categoryId == null) {
                        categoryError = "Please pick a category"
                    }
                    showCategoryPicker = false
                }
            ) { item ->
                if (item.categoryId == -1)
                {
                    PickerItem(
                        label = item.name,
                        icon = Icons.Outlined.AddBox,
                        color = Color.DarkGray, // TODO: Use them colors
                        onClick = {
                            onAddCategory()
                        }
                    )
                } else {
                    PickerItem(
                        label = item.name,
                        icon = textToIcon(item.icon),
                        color = hexToColor(item.color),
                        onClick = {
                            categoryId = item.categoryId
                            categoryName = item.name
                            categoryError = null
                            showCategoryPicker = false
                        }
                    )
                }
            }
        }

        if (showDatePicker) {
            BottomSheetDatePicker(
                title = "Pick a date",
                initialDate = date,
                onDismiss = {
                    showDatePicker = false
                },
                onConfirm = {
                    date = it
                    showDatePicker = false
                }
            )
        }

        if (showDescriptionSheet) {
            BottomSheetField(
                name = "Description",
                title = "Enter a Description",
                initialValue = description ?: "",
                singleLine = false,
                onDismiss = { showDescriptionSheet = false },
                onConfirm = {
                    description = it
                    showDescriptionSheet = false
                }
            )
        }

        if (showRecurrencePicker) {
            BottomSheetPicker(
                title = "Choose Recurrence Period",
                items = recurrenceOptions,
                onDismissRequest = { showRecurrencePicker = false }
            ) { item ->
                PickerItem(
                    label = item.label,
                    icon = item.icon,
                    onClick = {
                        recurrenceOption = item.recurrence
                        recurrenceFormatted = item.label
                        showRecurrencePicker = false
                    }
                )
            }
        }

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text("Delete Expense") },
                text = {Text(
                    "Are you sure you want to delete this expense? This action cannot be undone."
                )},
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteExpense(expense)
                            showDeleteConfirmation = false
                            onNavigateBack()
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditExpenseScreenPreview() {
    SplurgeTheme {
        EditExpenseScreen(
            expense = Expense(
                expenseId = 1,
                categoryId = 1,
                value = 185.00,
                createdAt = OffsetDateTime.now(),
                description = "Lunch at The Grind",
                photoUrl = null,
                recurrence = Recurrence.NEVER
            )
        )
    }
}