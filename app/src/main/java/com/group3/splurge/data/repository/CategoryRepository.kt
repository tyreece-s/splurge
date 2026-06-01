package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.entities.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category)
    }

    fun getAllCategories(userId: String): Flow<List<Category>> {
        return categoryDao.getUserCategories(userId)
    }

    suspend fun getCategoryForUser(categoryId: Int, userId: String): Category? =
        categoryDao.getCategoryForUser(categoryId, userId)
}
