package com.group3.splurge.data.repository

import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.entities.Category
import javax.inject.Inject
import javax.inject.Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category)
    }
}