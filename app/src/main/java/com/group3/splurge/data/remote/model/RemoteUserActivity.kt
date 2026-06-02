package com.group3.splurge.data.remote.model

import com.group3.splurge.data.local.entities.UserActivity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class RemoteUserActivity(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("activity_date") val activityDate: String
)

fun UserActivity.toRemote(): RemoteUserActivity = RemoteUserActivity(
    id = id,
    userId = userId,
    activityDate = activityDate.toInstant().toString()
)

fun RemoteUserActivity.toLocal(): UserActivity = UserActivity(
    id = id,
    userId = userId,
    activityDate = OffsetDateTime.parse(activityDate)
)
