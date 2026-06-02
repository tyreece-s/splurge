package com.group3.splurge.data.remote.model

import com.group3.splurge.data.local.entities.UserAchievement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class RemoteUserAchievement(
    @SerialName("achievement_id") val achievementId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("achievement_key") val achievementKey: String,
    @SerialName("time_achieved") val timeAchieved: String,
    val progress: Int = 0
)

fun UserAchievement.toRemote(): RemoteUserAchievement = RemoteUserAchievement(
    achievementId = achievementId,
    userId = userId,
    achievementKey = achievementKey,
    timeAchieved = timeAchieved.toInstant().toString(),
    progress = progress
)

fun RemoteUserAchievement.toLocal(): UserAchievement = UserAchievement(
    achievementId = achievementId,
    userId = userId,
    achievementKey = achievementKey,
    progress = progress,
    timeAchieved = OffsetDateTime.parse(timeAchieved)
)
