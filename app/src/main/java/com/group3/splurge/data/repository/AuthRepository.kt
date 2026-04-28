package com.group3.splurge.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val userDao: UserDao
) {
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun login(emailOrUsername: String, password: String): Result<FirebaseUser> {
        return try {
            // Determine if input is email or username
            val email = if (emailOrUsername.contains("@")) {
                emailOrUsername
            } else {
                // Username — look up email from Room
                val localUser = userDao.getUserByDisplayName(emailOrUsername)
                    ?: return Result.failure(
                        Exception("No account found. Please use your email to sign in on a new device.")
                    )
                localUser.email
            }

            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            // Upsert user to Room
            val displayName = firebaseUser.displayName
                ?: userDao.getUser(firebaseUser.uid)?.displayName
                ?: email // fallback if displayName somehow not set

            val existingUser = userDao.getUser(firebaseUser.uid)
            if (existingUser == null) {
                userDao.insertUser(
                    User(
                        userId = firebaseUser.uid,
                        email = firebaseUser.email ?: email,
                        displayName = displayName
                    )
                )
            }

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

            // Set displayName on Firebase profile so it's available on future logins
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            // Save user to Room
            userDao.insertUser(
                User(
                    userId = firebaseUser.uid,
                    email = email,
                    displayName = displayName
                )
            )

            Result.success(firebaseUser)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Register error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun logout() {
        auth.signOut()
    }

}