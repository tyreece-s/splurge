package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.Budget
import kotlinx.coroutines.flow.Flow
import java.time.OffsetDateTime

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE category_id = :categoryId")
    fun getBudgetsForCategory(categoryId: Int): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE budget_id = :budgetId")
    fun getBudget(budgetId: Int): Budget

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBudget(budget: Budget)

    @Delete
    suspend fun deleteBudget(budget: Budget)
}