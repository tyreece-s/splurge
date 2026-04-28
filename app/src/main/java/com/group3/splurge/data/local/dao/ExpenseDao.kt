package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.Expense
import kotlinx.coroutines.flow.Flow
import androidx.room.Update

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE category_id = :categoryId")
    fun getExpensesInCategory(categoryId: Int): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE expense_id = :expenseId")
    suspend fun getExpense(expenseId: Int): Expense?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)
}