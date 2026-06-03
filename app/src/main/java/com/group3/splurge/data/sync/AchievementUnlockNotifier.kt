package com.group3.splurge.data.sync

import com.group3.splurge.ui.models.AchievementUiModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementUnlockNotifier @Inject constructor() {
    private val _unlocks = MutableSharedFlow<AchievementUiModel>(extraBufferCapacity = 8)
    val unlocks: SharedFlow<AchievementUiModel> = _unlocks.asSharedFlow()

    fun notifyUnlocked(achievement: AchievementUiModel) {
        _unlocks.tryEmit(achievement)
    }
}
