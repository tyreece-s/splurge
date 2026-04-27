package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.viewmodel.BudgetViewModel

@Composable
fun BudgetIndexScreen(
    viewModel: BudgetViewModel = hiltViewModel()
){
    val budgets by viewModel.budgets.collectAsState()

    Column(
        modifier = Modifier.padding(16.dp)
    ){
        Text(
            text="Budgets",
            style = AppTypography.headlineMedium
        )

        LazyColumn{
            items(budgets){
                budget -> Text(
                    text = "Category \${budget.categoryId} - R\${budget.value} - \${budget.month}/\${budget.year}",
                    style = AppTypography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
    // this is for testing purposes only
    Button(
        onClick = {
            viewModel.addBudget(
                categoryId = 1,
                value = 2500.00,
                year = 2026,
                month = 4
            )
        }
    ) {
        Text("Add test budget")
    }
}