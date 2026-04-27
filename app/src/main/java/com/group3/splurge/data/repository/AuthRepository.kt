package com.group3.splurge.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val userDao: UserDao
) {
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!
            Result.success(firebaseUser)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Login error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        displayName: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            // Save user details to Room
            val user = User(
                userId = firebaseUser.uid,
                email = email,
                displayName = displayName
            )
            userDao.insertUser(user)

            Result.success(firebaseUser)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Login error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun logout(userId: String) {
        auth.signOut()
        userDao.deleteUser(userId)
    }

}