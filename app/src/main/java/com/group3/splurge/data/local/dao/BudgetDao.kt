package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<Budget>>

    @Query(
        """
        SELECT budgets.* FROM budgets
        INNER JOIN categories ON budgets.category_id = categories.category_id
        WHERE categories.user_id = :userId
        """
    )
    fun getBudgetsForUser(userId: String): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE category_id = :categoryId")
    fun getBudgetsForCategory(categoryId: Int): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE budget_id = :budgetId")
    fun getBudget(budgetId: Int): Budget

    @Query(
        """
        SELECT budgets.* FROM budgets
        INNER JOIN categories ON budgets.category_id = categories.category_id
        WHERE budgets.budget_id = :budgetId AND categories.user_id = :userId
        LIMIT 1
        """
    )
    suspend fun getBudgetForUser(budgetId: Int, userId: String): Budget?

    @Query(
        """
        SELECT budgets.* FROM budgets
        INNER JOIN categories ON budgets.category_id = categories.category_id
        WHERE categories.user_id = :userId
        """
    )
    suspend fun getBudgetsForUserOnce(userId: String): List<Budget>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: Budget)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBudget(budget: Budget): Long

    @Delete
    suspend fun deleteBudget(budget: Budget)

    @Update
    suspend fun updateBudget(budget: Budget)

    @Query("SELECT * FROM budgets WHERE budget_id = :budgetId")
    fun observeBudget(budgetId: Int): Flow<Budget?>
}