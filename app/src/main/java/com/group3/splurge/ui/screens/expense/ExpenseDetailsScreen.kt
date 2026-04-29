package com.group3.splurge.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.models.CategoryUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Composable
public fun ExpenseDetailsScreen(
    expenseId: Int,
    onNavigateBack: () -> Unit = {},
    onEditExpense: (Int) -> Unit = {},
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val expense by viewModel.currentExpense.collectAsState()
    val categories by viewModel.getAllCategoriesWithTail().collectAsState(initial = emptyList())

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
    val category = categories.find { it.categoryId == loadedExpense.categoryId }!!

    val categoryUiModel = CategoryUiModel(
        label = category.name,
        icon = textToIcon(category.icon),
        color = hexToColor(category.color)
    )

    ExpenseDetailsContent(
        category = categoryUiModel,
        expense = loadedExpense,
        onNavigateBack = onNavigateBack,
        onEditExpense = onEditExpense,
        onDeleteConfirm = {
            viewModel.deleteExpense(loadedExpense)
            onNavigateBack()
        }
    )
}

@Composable
fun ExpenseDetailsContent(
    category: CategoryUiModel,
    expense: Expense,
    onNavigateBack: () -> Unit,
    onEditExpense: (Int) -> Unit,
    onDeleteConfirm: () -> Unit
) {
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(category.label, style = AppTypography.titleMedium)
                Text(
                    expense.createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                    style = AppTypography.bodySmall
                )
            }

            Box {
                IconButton(onClick = { showOptionsMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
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
                        text = { Text("Delete") },
                        onClick = {
                            showOptionsMenu = false
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "ZAR ${"%.2f".format(expense.value)}",
                style = AppTypography.headlineLarge,
                color = category.color
            )

            if (expense.recurrence != Recurrence.NEVER) {
                Text(
                    text = "/ ${expense.recurrence.name.lowercase()}",
                    style = AppTypography.labelLarge,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Description",
                style = AppTypography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp)
            )

            Text(
                text = expense.description ?: "None provided.",
                style = AppTypography.bodySmall,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp, bottom = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Attachment",
                style = AppTypography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp)
            )

            if (!expense.photoUrl.isNullOrBlank())
            {
                AsyncImage(
                    model = expense.photoUrl,
                    contentDescription = "Expense attachment",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = "None provided.",
                    style = AppTypography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp, bottom = 10.dp)
                )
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
        onNavigateBack = { },
        onEditExpense = { },
        onDeleteConfirm = { }
    )
}