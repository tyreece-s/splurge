package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.entities.UserAchievement
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserAchievementRepository @Inject constructor(
    private val userAchievementDao: UserAchievementDao,
    private val dataSync: DataSyncRepository
) {
    fun getAchievementsForUser(userId: String): Flow<List<UserAchievement>> =
        userAchievementDao.getAchievementsForUser(userId)

    suspend fun getAchievement(userId: String, key: String): UserAchievement? =
        userAchievementDao.getAchievement(userId, key)

    suspend fun upsertAchievement(achievement: UserAchievement) {
        userAchievementDao.upsertAchievement(achievement)
        dataSync.pushUserAchievement(achievement)
    }

    suspend fun deleteAchievement(achievement: UserAchievement) {
        userAchievementDao.deleteAchievement(achievement)
        dataSync.deleteUserAchievementRemote(achievement.achievementId, achievement.userId)
    }
}
