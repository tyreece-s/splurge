package com.group3.splurge.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.OffsetDateTime

@Entity(tableName = "user_achievements")
data class UserAchievement(
    @PrimaryKey
    @ColumnInfo(name = "achievement_id")
    val achievementId: String,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "achievement_key")
    val achievementKey: String,

    @ColumnInfo(name = "progress")
    val progress: Int = 0,

    @ColumnInfo(name = "time_achieved")
    val timeAchieved: OffsetDateTime = OffsetDateTime.now()
)