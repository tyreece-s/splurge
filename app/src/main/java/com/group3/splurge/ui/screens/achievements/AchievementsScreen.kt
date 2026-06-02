package com.group3.splurge.ui.screens.achievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.ui.components.achievements.AchievementCard
import com.group3.splurge.ui.components.achievements.ActivityMatrixCard
import com.group3.splurge.ui.components.common.LoadingSpinner
import com.group3.splurge.ui.components.common.SplurgeCenteredTopBar
import com.group3.splurge.ui.models.AchievementUiModel
import com.group3.splurge.ui.models.ActivityUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.AchievementsViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    val activityEntries by viewModel.activityEntries.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    AchievementsScreenContent(
        activityEntries = activityEntries,
        achievements = achievements,
        isLoading = isLoading
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AchievementsScreenContent(
    activityEntries: List<ActivityUiModel>,
    achievements: List<AchievementUiModel>,
    isLoading: Boolean
) {
    val today = LocalDate.now()

    Scaffold(
        topBar = { SplurgeCenteredTopBar(title = "Your Achievements") },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        )
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSpinner()
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = paddingValues.calculateBottomPadding() + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Monthly Streak",
                            style = AppTypography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    item {
                        ActivityMatrixCard(
                            entries = activityEntries,
                            year = today.year,
                            month = today.monthValue
                        )
                    }
                    item {
                        Text(
                            text = "Your Achievements",
                            style = AppTypography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(achievements) { achievement ->
                        AchievementCard(
                            achievement = achievement,
                            isUnlocked = achievement.progress >= 100,
                            progress = achievement.progress
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AchievementsScreenPreview() {
    val today = LocalDate.now()
    val activityEntries = buildList {
        listOf(1, 3, 5, 7, 10, 11, 12, 15, 16, 20, 21, 22, 25, 28).forEach { day ->
            if (day <= today.lengthOfMonth()) {
                add(ActivityUiModel(LocalDate.of(today.year, today.month, day), hasActivity = true))
            }
        }
        listOf(2, 4, 6, 8, 9, 13, 14).forEach { day ->
            if (day <= today.lengthOfMonth()) {
                add(ActivityUiModel(LocalDate.of(today.year, today.month, day), hasActivity = false))
            }
        }
    }
    val achievements = listOf(
        AchievementUiModel(
            name = "First Entry",
            icon = Icons.Filled.EmojiEvents,
            description = "Enter your first expense into the app",
            tint = Color(0xFFFFD700),
            progress = 100
        ),
        AchievementUiModel(
            name = "First Budget",
            icon = Icons.Filled.EmojiEvents,
            description = "Enter your first budget",
            tint = Color(0xFFFFD700),
            progress = 100
        ),
        AchievementUiModel(
            name = "5 Entries",
            icon = Icons.Filled.EmojiEvents,
            description = "Enter five expenses",
            tint = Color(0xFF64B5F6),
            progress = 60
        ),
        AchievementUiModel(
            name = "Master of Coin",
            icon = Icons.Filled.EmojiEvents,
            description = "Meet all your budgets for a year",
            tint = Color(0xEEFFD700),
            progress = 25
        )
    )

    SplurgeTheme {
        AchievementsScreenContent(
            activityEntries = activityEntries,
            achievements = achievements,
            isLoading = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AchievementsScreenLoadingPreview() {
    SplurgeTheme {
        AchievementsScreenContent(
            activityEntries = emptyList(),
            achievements = emptyList(),
            isLoading = true
        )
    }
}
