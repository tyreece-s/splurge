package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.UserActivity
import kotlinx.coroutines.flow.Flow
import java.time.OffsetDateTime

@Dao
interface UserActivityDao {
    @Query("SELECT * FROM user_activity WHERE user_id = :userId")
    fun getActivityForUser(userId: String): Flow<List<UserActivity>>

    @Query("SELECT * FROM user_activity WHERE user_id = :userId AND activity_date = :date LIMIT 1")
    suspend fun getActivityOnDate(userId: String, date: OffsetDateTime): UserActivity?

    @Query("SELECT * FROM user_activity WHERE user_id = :userId")
    suspend fun getActivityForUserOnce(userId: String): List<UserActivity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: UserActivity)

    @Delete
    suspend fun deleteActivity(activity: UserActivity)
}