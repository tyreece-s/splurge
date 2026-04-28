package com.group3.splurge.ui.screens.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.BudgetViewModel

@Composable
fun BudgetIndexScreen(
    navController : NavController,
    viewModel: BudgetViewModel = hiltViewModel()
){
    val budgets by viewModel.budgets.collectAsState()
    

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ){
        Text(
            text="Budgets",
            style = AppTypography.headlineMedium
        )

        Button(
            onClick = {
                navController.navigate(Screen.BudgetCreate.route)
            }
        ) {
            Text("Create Budget")
        }
        LazyColumn{
            items(budgets){
                budget -> Text(
                    text = "Category ${budget.categoryId} - R${budget.value} - ${budget.month}/${budget.year}",
                    style = AppTypography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetIndexScreenPreview() {
    SplurgeTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Budgets",
                style = AppTypography.headlineMedium
            )

            Text(
                text = "Category 1 - R2500.0 - 4/2026",
                style = AppTypography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}