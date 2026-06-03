package com.group3.splurge.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.group3.splurge.ui.screens.auth.LoginScreen
import com.group3.splurge.ui.screens.auth.SignupScreen
import com.group3.splurge.ui.screens.budget.BudgetCreateScreen
import com.group3.splurge.ui.screens.budget.BudgetDetailsScreen
import com.group3.splurge.ui.screens.budget.BudgetEditScreen
import com.group3.splurge.ui.screens.budget.BudgetIndexScreen
import com.group3.splurge.ui.screens.category.AddCategoryScreen
import com.group3.splurge.ui.screens.expense.AddExpenseScreen
import com.group3.splurge.ui.screens.expense.ExpenseOverviewScreen
import com.group3.splurge.viewmodel.AuthViewModel
import com.group3.splurge.ui.screens.expense.EditExpenseScreen
import com.group3.splurge.ui.screens.expense.ExpenseDetailsScreen
import com.group3.splurge.ui.screens.achievements.AchievementsScreen
import com.group3.splurge.ui.screens.home.HomeScreen
import com.group3.splurge.ui.screens.settings.EditProfileScreen
import com.group3.splurge.ui.screens.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    onThemeChange: (Boolean) -> Unit,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    var isAuthReady by remember { mutableStateOf(false) }
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authViewModel.prepareSessionIfNeeded()
        startDestination = if (authViewModel.isUserLoggedIn()) {
            Screen.Home.route
        } else {
            Screen.Login.route
        }
        isAuthReady = true
    }

    if (!isAuthReady || startDestination == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!,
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
            HomeScreen(navController = navController)
        }

        composable(Screen.Expenses.route) {
            ExpenseOverviewScreen(
                onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                onNavigateToExpenseDetails = { expenseId ->
                    navController.navigate(Screen.ExpenseDetails.createRoute(expenseId))
                }
            )
        }

        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddCategory = { navController.navigate(Screen.AddCategory.route) }
            )
        }

        composable(
            route = Screen.EditExpense.route
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId")?.toIntOrNull() ?: 0

            EditExpenseScreen(
                expenseId = expenseId,
                onNavigateBack = { expenseId ->
                    navController.navigate(Screen.ExpenseDetails.createRoute(expenseId))
                },
                onAddCategory = { navController.navigate(Screen.AddCategory.route) }
            )
        }

        composable(
            route = Screen.ExpenseDetails.route
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId")?.toIntOrNull() ?: 0

            ExpenseDetailsScreen(
                expenseId = expenseId,
                onCloseExpense = { navController.navigate(Screen.Home.route) },
                onEditExpense = { expenseId ->
                    navController.navigate(Screen.EditExpense.createRoute(expenseId))
                }
            )
        }

        composable(Screen.AddCategory.route) {
            AddCategoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Achievements.route) {
            AchievementsScreen()
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                onThemeChange = onThemeChange,
                isDarkTheme = isDarkTheme
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController = navController)
        }

        // Budget Screens
        composable(Screen.Budgets.route) {
            BudgetIndexScreen(navController=navController)
        }

        composable(Screen.BudgetCreate.route) {
            BudgetCreateScreen(navController=navController)
        }

        composable(
            route = Screen.BudgetDetails.route,
            arguments = Screen.BudgetDetails.arguments
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getInt("budgetId") ?: 0

            BudgetDetailsScreen(
                budgetId = budgetId,
                navController = navController
            )
        }

        composable(
            route = Screen.BudgetEdit.route,
            arguments = Screen.BudgetEdit.arguments
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getInt("budgetId") ?: 0

            BudgetEditScreen(
                budgetId = budgetId,
                navController = navController
            )
        }
    }
}
