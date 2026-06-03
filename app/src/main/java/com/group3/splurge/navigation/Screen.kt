package com.group3.splurge.navigation
import androidx.navigation.NavType
import androidx.navigation.navArgument

 /*
 Every screen in the app is defined here as an object inside a sealed class.
 The route param is what the navigation system uses as a unique identifier for each screen
 */

sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object Signup : Screen("signup")

    // Main
    object Home : Screen("home")
    object Expenses : Screen("expenses")
    object Achievements : Screen("achievements")
    object Settings : Screen("settings")
    object EditProfile : Screen("edit_profile")

    // budgets
    object Budgets : Screen("budgets")
    object BudgetCreate : Screen("budget_create")
    object BudgetDetails : Screen("budget_details/{budgetId}") {
        val arguments = listOf(navArgument("budgetId") { type = NavType.IntType })
        fun createRoute(budgetId: Int) = "budget_details/$budgetId"
    }
    object BudgetEdit : Screen("budget_edit/{budgetId}") {
        val arguments = listOf(navArgument("budgetId") { type = NavType.IntType })
        fun createRoute(budgetId: Int) = "budget_edit/$budgetId"
    }

    // expenses
    object AddExpense : Screen("add_expense")

    object EditExpense : Screen("edit_expense/{expenseId}") {
        val arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
        fun createRoute(expenseId: Int) = "edit_expense/$expenseId"
    }

    object ExpenseDetails : Screen("expense_details/{expenseId}") {
        val arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
        fun createRoute(expenseId: Int) = "expense_details/$expenseId"
    }

    // category
    object AddCategory : Screen("add_category")

//    object BudgetDetail : Screen("budget_detail/{budgetId}") {
//        fun createRoute(budgetId: Long) = "budget_detail/$budgetId"
//    }



}