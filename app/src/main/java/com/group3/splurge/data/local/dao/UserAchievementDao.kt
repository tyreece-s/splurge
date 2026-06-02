package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.UserAchievement
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAchievementDao {
    @Query("SELECT * FROM user_achievements WHERE user_id = :userId")
    fun getAchievementsForUser(userId: String): Flow<List<UserAchievement>>

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND achievement_key = :key LIMIT 1")
    suspend fun getAchievement(userId: String, key: String): UserAchievement?

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId")
    suspend fun getAchievementsForUserOnce(userId: String): List<UserAchievement>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: UserAchievement)

    @Delete
    suspend fun deleteAchievement(achievement: UserAchievement)
}