package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE user_id = :userId")
    suspend fun getUser(userId: String): User?

    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE display_name = :displayName LIMIT 1")
    suspend fun getUserByDisplayName(displayName: String): User?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User)

    /**
     * Updates profile fields in place. 
     * SQLite implements REPLACE as DELETE + INSERT, which CASCADE-deletes categories/expenses/budgets.
     */
    @Upsert
    suspend fun upsertUser(user: User)

    @Query(
        """
        UPDATE users SET email = :email, display_name = :displayName
        WHERE user_id = :userId
        """
    )
    suspend fun updateUserProfile(userId: String, email: String, displayName: String)

    @Query("UPDATE users SET display_name = :newName WHERE user_id = :userId")
    suspend fun updateDisplayName(userId: String, newName: String)

    @Query("DELETE FROM users WHERE user_id = :userId")
    suspend fun deleteUser(userId: String)
}