@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.data.repository.UserAchievementRepository
import com.group3.splurge.data.repository.UserActivityRepository
import com.group3.splurge.ui.models.AchievementUiModel
import com.group3.splurge.ui.models.ActivityUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val achievementRepo: UserAchievementRepository,
    private val activityRepo: UserActivityRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    val achievements: StateFlow<List<AchievementUiModel>> = authRepo.currentUserIdFlow()
        .flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else achievementRepo.getAchievementsForUser(userId)
        }
        .map { dbRows ->
            val progressByKey = dbRows.associateBy { it.achievementKey }
            AchievementUiModel.all.map { (key, model) ->
                model.copy(progress = progressByKey[key]?.progress ?: 0)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activityEntries: StateFlow<List<ActivityUiModel>> = authRepo.currentUserIdFlow()
        .flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else activityRepo.getActivityForUser(userId)
        }
        .map { dbRows ->
            dbRows.map { ActivityUiModel(date = it.activityDate.toLocalDate(), hasActivity = true) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val isLoading: StateFlow<Boolean> = flowOf(false)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
}