package com.group3.splurge.navigation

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

    object Budgets : Screen("budgets")
    object BudgetCreate : Screen("budgets_create")

    // TODO: Add screens as they are built
    // object Expenses : Screen("expenses")
    // object AddExpense : Screen("add_expense")
    // object AddCategory : Screen("add_category")
    // object BudgetDetail : Screen("budget_detail/{budgetId}") {
    //     fun createRoute(budgetId: Long) = "budget_detail/$budgetId"
    // }
    // etc
}