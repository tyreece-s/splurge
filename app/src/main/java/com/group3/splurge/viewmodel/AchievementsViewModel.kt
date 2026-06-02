package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import com.group3.splurge.ui.models.AchievementUiModel
import com.group3.splurge.ui.models.ActivityUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor() : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _activityEntries = MutableStateFlow<List<ActivityUiModel>>(emptyList())
    val activityEntries: StateFlow<List<ActivityUiModel>> = _activityEntries.asStateFlow()

    private val _achievements = MutableStateFlow<List<AchievementUiModel>>(emptyList())
    val achievements: StateFlow<List<AchievementUiModel>> = _achievements.asStateFlow()
}
