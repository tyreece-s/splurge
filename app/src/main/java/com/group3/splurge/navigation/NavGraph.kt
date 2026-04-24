package com.group3.splurge.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

// Defines all routes in Splurge

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        // Auth screens
        composable(Screen.Login.route) {
            PlaceholderScreen("Login")
        }
        composable(Screen.Signup.route) {
            PlaceholderScreen("Sign Up")
        }

        // Main screens
        composable(Screen.Home.route) {
            PlaceholderScreen("Dashboard")
        }

        // TODO: Add new screens here as they are built
        // composable(Screen.Expenses.route) { PlaceholderScreen("Expenses") }
        // composable(Screen.Budgets.route) { PlaceholderScreen("Budgets") }
        // composable(Screen.Achievements.route) { PlaceholderScreen("Achievements") }
    }
}

// TODO: Delete this once we have screens
@Composable
fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}