package com.group3.splurge.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.group3.splurge.data.remote.toPhotoDisplayModel
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.onColorFor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
@Composable
public fun ExpenseDetailsScreen(
    expenseId: Int,
    onCloseExpense: () -> Unit = {},
    onEditExpense: (Int) -> Unit = {},
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val expense by viewModel.currentExpense.collectAsState()
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    LaunchedEffect(expenseId) {
        viewModel.loadExpense(expenseId)
    }

    if (expense == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val loadedExpense = expense!!
    val category = categories.find {
        it.categoryId > 0 && it.categoryId == loadedExpense.categoryId
    }
    if (category == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val categoryUiModel = CategoryUiModel(
        label = category.name,
        icon = textToIcon(category.icon),
        color = hexToColor(category.color)
    )

    ExpenseDetailsContent(
        category = categoryUiModel,
        expense = loadedExpense,
        onCloseExpense = onCloseExpense,
        onEditExpense = onEditExpense,
        onDeleteConfirm = {
            viewModel.deleteExpense(loadedExpense)
            onCloseExpense()
        }
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailsContent(
    category: CategoryUiModel,
    expense: Expense,
    onCloseExpense: () -> Unit,
    onEditExpense: (Int) -> Unit,
    onDeleteConfirm: () -> Unit
) {
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // The header is filled with the category colour, so its text/icons use a contrasting on-colour.
    val onHeaderColor = onColorFor(category.color)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    category.color.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCloseExpense) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = onHeaderColor)
                    }

                    Text(
                        text = "Expense Details",
                        color = onHeaderColor,
                        style = AppTypography.titleMedium
                    )

                    Box {
                        IconButton(onClick = { showOptionsMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = onHeaderColor)
                        }

                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    showOptionsMenu = false
                                    onEditExpense(expense.expenseId)
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showOptionsMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.label,
                        tint = onHeaderColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = category.label,
                        style = AppTypography.labelLarge,
                        color = onHeaderColor.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "R${"%.2f".format(expense.value)}",
                            style = AppTypography.headlineLarge,
                            color = onHeaderColor,
                            fontWeight = FontWeight.Bold
                        )
                        if (expense.recurrence != Recurrence.NEVER) {
                            Text(
                                text = "/ ${expense.recurrence.name.lowercase()}",
                                style = AppTypography.labelMedium,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                                color = onHeaderColor.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = expense.date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        style = AppTypography.bodySmall,
                        color = onHeaderColor.copy(alpha = 0.7f)
                    )
                    if (expense.startTime != null) {
                        val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
                        val timeLabel = if (expense.endTime != null) {
                            "${expense.startTime.format(timeFmt)} - ${expense.endTime.format(timeFmt)}"
                        } else {
                            expense.startTime.format(timeFmt)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = timeLabel,
                            style = AppTypography.bodySmall,
                            color = onHeaderColor.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Description",
                        style = AppTypography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = expense.description ?: "None provided.",
                        style = AppTypography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Attachment",
                        style = AppTypography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val photoModel = expense.photoUrl.toPhotoDisplayModel()
                    if (photoModel != null) {
                        AsyncImage(
                            model = photoModel,
                            contentDescription = "Expense attachment",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = "None provided.",
                            style = AppTypography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Expense?") },
                text = { Text("Are you sure you want to delete this expense? This cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            onDeleteConfirm()
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseDetailsContentPreview() {
    val category = CategoryUiModel("Food", Icons.Default.Restaurant, Color(0xFFEA580C))
    val expense = Expense(4, 5, 250.0, OffsetDateTime.now(), "Bought Food", null, Recurrence.DAILY)

    ExpenseDetailsContent(
        category = category,
        expense = expense,
        onCloseExpense = { },
        onEditExpense = { },
        onDeleteConfirm = { }
    )
}