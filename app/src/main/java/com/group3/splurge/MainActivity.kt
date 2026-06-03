package com.group3.splurge

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.sync.AchievementUnlockNotifier
import com.group3.splurge.data.sync.ConnectivitySyncTrigger
import com.group3.splurge.navigation.NavGraph
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.common.AchievementUnlockToastHost
import com.group3.splurge.ui.components.common.BottomNavBar
import com.group3.splurge.ui.models.AchievementUiModel
import com.group3.splurge.ui.theme.SplurgeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var achievementUnlockNotifier: AchievementUnlockNotifier

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var connectivitySyncTrigger: ConnectivitySyncTrigger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        connectivitySyncTrigger.register()
        enableEdgeToEdge()
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", systemDark)) }
            SplurgeTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var unlockToast by remember { mutableStateOf<AchievementUiModel?>(null) }

                LaunchedEffect(achievementUnlockNotifier) {
                    achievementUnlockNotifier.unlocks.collect { achievement ->
                        unlockToast = achievement
                    }
                }

                DisposableEffect(authRepository) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_START) {
                            authRepository.syncOnAppForeground()
                        }
                    }
                    ProcessLifecycleOwner.get().lifecycle.addObserver(observer)
                    onDispose {
                        ProcessLifecycleOwner.get().lifecycle.removeObserver(observer)
                    }
                }

                val showBottomBar = currentRoute in listOf(
                    Screen.Home.route,
                    Screen.Expenses.route,
                    Screen.Budgets.route,
                    Screen.Achievements.route,
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (showBottomBar) {
                                BottomNavBar(
                                    currentRoute = currentRoute,
                                    onNavigate = { route ->
                                        navController.navigate(route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        NavGraph(
                            navController = navController,
                            onThemeChange = {
                                isDarkTheme = it
                                prefs.edit().putBoolean("dark_theme", it).apply()
                            },
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    AchievementUnlockToastHost(
                        achievement = unlockToast,
                        onDismiss = { unlockToast = null },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (showBottomBar) 88.dp else 24.dp)
                    )
                }
            }
        }
    }
}
