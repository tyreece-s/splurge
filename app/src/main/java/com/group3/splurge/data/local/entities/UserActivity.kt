package com.group3.splurge.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.OffsetDateTime

@Entity(
    tableName = "user_activity",
    indices = [Index(value = ["user_id", "activity_date"], unique = true)]
)
data class UserActivity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "activity_date")
    val activityDate: OffsetDateTime = OffsetDateTime.now()
)