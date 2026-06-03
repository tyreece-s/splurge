package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.entities.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val dataSync: DataSyncRepository,
    private val authRepository: AuthRepository,
    private val achievementService: AchievementService,
) {
    suspend fun insertCategory(category: Category): Long {
        val rowId = categoryDao.insertCategory(category)
        val saved = category.copy(categoryId = rowId.toInt())
        val userId = authRepository.currentUserIdOrNull()
        if (userId != null) {
            dataSync.notifyLocalDataChanged(userId)
            if (!dataSync.pushCategory(saved)) {
                dataSync.markPendingUpload(userId)
            }
            runCatching { achievementService.onCategoryAdded(userId) }
        }
        return rowId
    }

    fun getAllCategories(userId: String): Flow<List<Category>> =
        categoryDao.getUserCategories(userId)

    suspend fun getCategoryForUser(categoryId: Int, userId: String): Category? =
        categoryDao.getCategoryForUser(categoryId, userId)
}
