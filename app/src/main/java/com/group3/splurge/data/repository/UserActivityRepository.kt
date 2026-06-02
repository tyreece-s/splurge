package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.UserActivityDao
import com.group3.splurge.data.local.entities.UserActivity
import kotlinx.coroutines.flow.Flow
import java.time.OffsetDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserActivityRepository @Inject constructor(
    private val userActivityDao: UserActivityDao,
    private val dataSync: DataSyncRepository
) {
    fun getActivityForUser(userId: String): Flow<List<UserActivity>> =
        userActivityDao.getActivityForUser(userId)

    suspend fun getActivityOnDate(userId: String, date: OffsetDateTime): UserActivity? =
        userActivityDao.getActivityOnDate(userId, date)

    suspend fun upsertActivity(activity: UserActivity) {
        userActivityDao.upsertActivity(activity)
        dataSync.pushUserActivity(activity)
    }

    suspend fun deleteActivity(activity: UserActivity) {
        userActivityDao.deleteActivity(activity)
        dataSync.deleteUserActivityRemote(activity.id, activity.userId)
    }
}
