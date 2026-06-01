package com.group3.splurge.data.repository

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.entities.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    @ApplicationContext private val context: Context
) {
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun currentUserIdOrNull(): String? = getCurrentUser()?.uid

    /** Emits the signed-in Firebase uid, or empty string when logged out. */
    fun currentUserIdFlow(): Flow<String> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid.orEmpty())
        }
        auth.addAuthStateListener(listener)
        listener.onAuthStateChanged(auth)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /** Ensures a Room user row exists when Firebase already has a persisted session. */
    suspend fun syncLocalUserIfLoggedIn() {
        val firebaseUser = getCurrentUser() ?: return
        val fallbackName = firebaseUser.displayName
            ?: firebaseUser.email?.substringBefore("@")
            ?: "User"
        upsertLocalUser(firebaseUser, fallbackDisplayName = fallbackName)
    }

    suspend fun login(emailOrUsername: String, password: String): Result<FirebaseUser> {
        return try {
            val email = if (emailOrUsername.contains("@")) {
                emailOrUsername
            } else {
                val localUser = userDao.getUserByDisplayName(emailOrUsername)
                    ?: return Result.failure(
                        Exception("No account found. Please use your email to sign in on a new device.")
                    )
                localUser.email
            }

            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            upsertLocalUser(firebaseUser, fallbackDisplayName = email)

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

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            upsertLocalUser(firebaseUser, fallbackDisplayName = displayName)

            Result.success(firebaseUser)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Register error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user!!

            val fallbackName = firebaseUser.displayName
                ?: firebaseUser.email?.substringBefore("@")
                ?: "User"
            upsertLocalUser(firebaseUser, fallbackDisplayName = fallbackName)

            Result.success(firebaseUser)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Google sign-in error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun logout() {
        auth.signOut()
        try {
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
            GoogleSignIn.getClient(context, options).signOut().await()
        } catch (e: Exception) {
            android.util.Log.w("AuthRepository", "Google sign-out: ${e.message}")
        }
    }

    private suspend fun upsertLocalUser(
        firebaseUser: FirebaseUser,
        fallbackDisplayName: String
    ) {
        val displayName = firebaseUser.displayName
            ?: userDao.getUser(firebaseUser.uid)?.displayName
            ?: fallbackDisplayName

        if (userDao.getUser(firebaseUser.uid) == null) {
            userDao.insertUser(
                User(
                    userId = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    displayName = displayName
                )
            )
        }
    }
}
