package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.group3.splurge.data.local.entities.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query(
        """
        SELECT expenses.* FROM expenses
        INNER JOIN categories ON expenses.category_id = categories.category_id
        WHERE categories.user_id = :userId
        """
    )
    fun getExpensesForUser(userId: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE category_id = :categoryId")
    fun getExpensesInCategory(categoryId: Int): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE expense_id = :expenseId")
    suspend fun getExpense(expenseId: Int): Expense?

    @Query(
        """
        SELECT expenses.* FROM expenses
        INNER JOIN categories ON expenses.category_id = categories.category_id
        WHERE expenses.expense_id = :expenseId AND categories.user_id = :userId
        LIMIT 1
        """
    )
    suspend fun getExpenseForUser(expenseId: Int, userId: String): Expense?

    @Query(
        """
        SELECT expenses.* FROM expenses
        INNER JOIN categories ON expenses.category_id = categories.category_id
        WHERE categories.user_id = :userId
        """
    )
    suspend fun getExpensesForUserOnce(userId: String): List<Expense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: Expense)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)
}