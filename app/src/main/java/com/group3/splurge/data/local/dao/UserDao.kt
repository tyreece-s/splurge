package com.group3.splurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>> // TODO: possibly dont need this

    @Query("SELECT * FROM users WHERE user_id = :userId")
    suspend fun getUser(userId: String): User?

    @Query("SELECT * FROM users WHERE display_name = :displayName LIMIT 1")
    suspend fun getUserByDisplayName(displayName: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("DELETE FROM users WHERE user_id = :userId")
    suspend fun deleteUser(userId: String)

}