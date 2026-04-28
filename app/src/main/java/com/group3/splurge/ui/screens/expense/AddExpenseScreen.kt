package com.group3.splurge.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.models.RecurrenceUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onNavigateBack: () -> Unit = {},
    // viewModel: ExpenseViewModel = hiltViewModel()
) {
    var amount: Double? by remember { mutableStateOf(null) }
    var categoryId: Int? by remember { mutableStateOf(null) }
    var description: String? by remember { mutableStateOf(null) }
    var recurrenceOption: Recurrence by remember { mutableStateOf(Recurrence.NEVER) }

    var categoryName: String? by remember { mutableStateOf(null) }
    var recurrenceFormatted: String by remember { mutableStateOf("Never") }
    var formattedAmount: String? by remember { mutableStateOf(null) }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showAmountSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var showRecurrencePicker by remember { mutableStateOf(false) }

    val currentDate = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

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
            .background(MaterialTheme.colorScheme.background) // TODO: Use theme colors
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFD7C4FF), shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)) // TODO: Use theme colors
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White // TODO: Use theme colors
                )

                Text(
                    text = "Add Expense",
                    color = Color.White, // TODO: Use theme colors
                    style = AppTypography.titleMedium
                )

                Spacer(modifier = Modifier.size(24.dp))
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
                description = formattedAmount ?: "Enter an amount",
                onClick = { showAmountSheet = true }
            )

            FormRow(
                title = "Category",
                icon = Icons.Outlined.Category,
                description = categoryName ?: "Select a category",
                onClick = { showCategoryPicker = true }
            )

            FormRow(
                title = "Date",
                icon = Icons.Outlined.CalendarToday,
                description = currentDate,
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
                // TODO
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary, // TODO: Use them colors
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant // TODO: Use them colors
            )
        ) {
            Text(
                text = "Save Expense",
                color = MaterialTheme.colorScheme.onPrimary, // TODO: Use them colors
                style = AppTypography.bodyMedium
            )
        }
    }

    if (showAmountSheet) {
        BottomSheetField(
            name = "Amount",
            title = "Enter An Amount",
            onDismiss = {
                // TODO
            },
            onConfirm = {
                // TODO
            }
        )
    }

    if (showCategoryPicker) {
        BottomSheetPicker(
            title = "Select Category",
            items = sampleCategories,
            onDismissRequest = {
                // TODO
            }
        ) { item ->
            PickerItem(
                label = item.label,
                icon = item.icon,
                color = item.color,
                onClick = {
                    // TODO
                }
            )
        }
    }

    // TODO: Date picker

    if (showDescriptionSheet) {
        BottomSheetField(
            name = "Description",
            title = "Enter a Description",
            onDismiss = {
                // TODO
            },
            onConfirm = {
                // TODO
            }
        )
    }

    if (showRecurrencePicker) {
        BottomSheetPicker(
            title = "Choose Recurrence Period",
            items = recurrenceOptions,
            onDismissRequest = {
                // TODO
            }
        ) { item ->
            PickerItem(
                label = item.label,
                icon = item.icon,
                onClick = {
                    // TODO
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