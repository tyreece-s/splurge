package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE user_id = :userId")
    fun getUserCategories(userId: String): Flow<List<Category>>

    @Query(
        """
        SELECT * FROM categories
        WHERE category_id = :categoryId AND user_id = :userId
        LIMIT 1
        """
    )
    suspend fun getCategoryForUser(categoryId: Int, userId: String): Category?

    @Query("SELECT * FROM categories WHERE user_id = :userId")
    suspend fun getCategoriesForUserOnce(userId: String): List<Category>

    @Query("SELECT COUNT(*) FROM categories WHERE user_id = :userId")
    suspend fun countCategoriesForUser(userId: String): Int

    /** Owner of the most recently created category — offline fallback when prefs/session are missing. */
    @Query(
        """
        SELECT user_id FROM categories
        ORDER BY category_id DESC
        LIMIT 1
        """
    )
    suspend fun getLatestCategoryOwnerId(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: Category)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: Category): Long

    @Query("DELETE FROM categories WHERE user_id = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Delete
    suspend fun deleteCategory(category: Category)
}