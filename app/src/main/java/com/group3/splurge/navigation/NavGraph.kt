package com.group3.splurge.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.group3.splurge.ui.screens.auth.LoginScreen
import com.group3.splurge.ui.screens.auth.SignupScreen
import com.group3.splurge.viewmodel.AuthViewModel
import com.group3.splurge.ui.screens.expense.AddExpenseScreen
import com.group3.splurge.ui.screens.expense.ExpenseOverviewScreen

// Defines all routes in Splurge

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = hiltViewModel()

    val startDestination = if (authViewModel.isUserLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Auth screens
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Signup.route) {
            SignupScreen(navController = navController)
        }

        // Main screens
        composable(Screen.Home.route) {
            PlaceholderScreen("Dashboard", navController = navController)
        }

        // TODO: Add new screens here as they are built
        // Expense screens
        composable(Screen.Expenses.route) {
            ExpenseOverviewScreen(
                onNavigateToAddExpense = { navController.navigate(Screen.AddExpense.route) }
            )
        }


        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        // composable(Screen.Budgets.route) { PlaceholderScreen("Budgets") }
        // composable(Screen.Achievements.route) { PlaceholderScreen("Achievements") }
    }
}

// TODO: Delete this once we have screens
@Composable
fun PlaceholderScreen(
    name: String,
    navController: NavHostController? = null
) {
    val authViewModel: AuthViewModel = hiltViewModel()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        if (navController != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                authViewModel.logout()
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }) {
                Text("Logout")
            }
        }
    }
}