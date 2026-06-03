package com.group3.splurge.data.repository

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Tasks
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.entities.User
import com.group3.splurge.data.model.AuthUser
import com.group3.splurge.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transform
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Authentication via Supabase Auth only (no Firebase).
 * Google Sign-In supplies an ID token to Supabase; Play Services Auth is not Firebase Auth.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val supabase: SupabaseClient,
    private val userDao: UserDao,
    private val dataSync: DataSyncRepository,
    @ApplicationScope private val appScope: CoroutineScope,
    @ApplicationContext private val context: Context
) {
    private val auth get() = supabase.auth

    fun getCurrentUser(): AuthUser? = auth.currentUserOrNull()?.toAuthUser()

    fun currentUserIdOrNull(): String? = getCurrentUser()?.id

    /** Emits the signed-in Supabase user id, or empty string when logged out. Skips [SessionStatus.Initializing]. */
    fun currentUserIdFlow(): Flow<String> = auth.sessionStatus
        .transform { status ->
            when (status) {
                is SessionStatus.Initializing -> Unit
                is SessionStatus.Authenticated -> emit(status.session.user?.id.orEmpty())
                else -> emit("")
            }
        }
        .distinctUntilChanged()

    /** Wait until persisted session is loaded from storage (call before routing on cold start). */
    suspend fun awaitAuthReady() {
        auth.awaitInitialization()
    }

    /** Ensures a Room user row exists; does not pull remote data. */
    suspend fun syncLocalUserIfLoggedIn() {
        val authUser = getCurrentUser() ?: return
        upsertLocalUser(authUser)
    }

    /** Pull/merge (and upload if needed) in the background — does not block the UI. */
    fun scheduleBackgroundDataSync() {
        val userId = currentUserIdOrNull() ?: return
        appScope.launch {
            dataSync.syncOnLogin(userId)
        }
    }

    suspend fun login(emailOrUsername: String, password: String): Result<AuthUser> {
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

            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            val authUser = getCurrentUser()
                ?: return Result.failure(Exception("Sign-in succeeded but no session was returned."))

            upsertLocalUser(authUser, fallbackDisplayName = email)
            dataSync.resetSessionMarker()
            scheduleBackgroundDataSync()
            Result.success(authUser)
        } catch (e: Exception) {
            Log.e(TAG, "Login error: ${e.message}", e)
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun register(
        email: String,
        password: String,
        displayName: String
    ): Result<AuthUser> {
        return try {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                data = buildJsonObject {
                    put("display_name", displayName)
                }
            }

            val authUser = getCurrentUser()
            if (authUser != null) {
                upsertLocalUser(authUser, fallbackDisplayName = displayName)
                dataSync.resetSessionMarker()
                scheduleBackgroundDataSync()
                Result.success(authUser)
            } else {
                Result.failure(
                    Exception(
                        "Account created. If email confirmation is enabled in Supabase, " +
                            "confirm your email before signing in."
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Register error: ${e.message}", e)
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<AuthUser> {
        return try {
            auth.signInWith(IDToken) {
                this.idToken = idToken
                provider = Google
            }

            val authUser = getCurrentUser()
                ?: return Result.failure(Exception("Google sign-in succeeded but no session was returned."))

            val fallbackName = authUser.displayName
                ?: authUser.email?.substringBefore("@")
                ?: "User"
            upsertLocalUser(authUser, fallbackDisplayName = fallbackName)
            dataSync.resetSessionMarker()
            scheduleBackgroundDataSync()

            Result.success(authUser)
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in error: ${e.message}", e)
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun updateDisplayName(newName: String): Result<Unit> {
        return try {
            auth.updateUser {
                data = buildJsonObject { put("display_name", newName) }
            }
            currentUserIdOrNull()?.let { userDao.updateDisplayName(it, newName) }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Update display name error: ${e.message}", e)
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun logout() {
        currentUserIdOrNull()?.let { dataSync.syncBeforeLogout(it) }
        auth.signOut()
        signOutGoogleSilently()
        dataSync.clearSyncState()
    }

    private suspend fun upsertLocalUser(
        authUser: AuthUser,
        fallbackDisplayName: String = authUser.displayName ?: "User"
    ) {
        val displayName = authUser.displayName
            ?: userDao.getUser(authUser.id)?.displayName
            ?: fallbackDisplayName

        if (userDao.getUser(authUser.id) == null) {
            userDao.insertUser(
                User(
                    userId = authUser.id,
                    email = authUser.email ?: "",
                    displayName = displayName
                )
            )
        }
    }

    private fun UserInfo.toAuthUser(): AuthUser {
        val nameFromMetadata = userMetadata?.get("display_name")?.toString()?.trim('"')
        return AuthUser(
            id = id,
            email = email,
            displayName = nameFromMetadata?.takeIf { it.isNotBlank() }
        )
    }

    private fun signOutGoogleSilently() {
        try {
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
            Tasks.await(GoogleSignIn.getClient(context, options).signOut())
        } catch (e: Exception) {
            Log.w(TAG, "Google sign-out: ${e.message}")
        }
    }

    private fun mapAuthError(e: Exception): Exception = Exception(toUserFriendlyAuthMessage(e))

    private fun toUserFriendlyAuthMessage(e: Exception): String {
        if (isNetworkRelated(e)) {
            return "No internet connection. Check your Wi‑Fi or mobile data and try again."
        }

        if (e is AuthRestException) {
            return when (e.errorCode) {
                AuthErrorCode.EmailExists,
                AuthErrorCode.UserAlreadyExists ->
                    "An account with this email already exists. Try logging in."
                AuthErrorCode.InvalidCredentials ->
                    "Invalid email or password."
                AuthErrorCode.WeakPassword ->
                    "Password is too weak. Use at least 8 characters with a symbol (!@#\$*)."
                AuthErrorCode.EmailAddressNotAuthorized ->
                    "That email can't receive sign-up mail yet. In Supabase: Authentication → SMTP, " +
                        "set up custom SMTP (e.g. Resend), or use Google sign-in."
                AuthErrorCode.EmailProviderDisabled,
                AuthErrorCode.SignupDisabled ->
                    "Email sign-up is disabled in your Supabase project."
                AuthErrorCode.OverRequestRateLimit,
                AuthErrorCode.OverEmailSendRateLimit ->
                    "Too many attempts. Wait a minute and try again."
                else -> when (e.error) {
                    "email_address_invalid" ->
                        "Supabase rejected this email. On the free email plan you can only sign up " +
                            "addresses that can receive mail from your project. Fix: Authentication → " +
                            "Providers → Email → turn off Confirm email for dev, or add custom SMTP " +
                            "(Authentication → SMTP), or use Sign up with Google."
                    "User already registered", "email_exists" ->
                        "An account with this email already exists. Try logging in."
                    "Invalid login credentials" ->
                        "Invalid email or password."
                    else -> e.errorDescription.ifBlank { "Sign-up failed. Please try again." }
                }
            }
        }

        val firstLine = e.message?.lineSequence()?.first()?.trim().orEmpty()
        return when {
            firstLine.contains("Invalid login credentials", ignoreCase = true) ->
                "Invalid email or password."
            firstLine.contains("User already registered", ignoreCase = true) ||
                firstLine.contains("email_exists", ignoreCase = true) ->
                "An account with this email already exists. Try logging in."
            firstLine.contains("email_address_invalid", ignoreCase = true) ->
                "That email was rejected by Supabase. Set up SMTP or use Google sign-in (see team docs)."
            else -> firstLine.ifBlank { "Something went wrong. Please try again." }
                .substringBefore(" URL:")
                .substringBefore(" Headers:")
                .take(200)
        }
    }

    private fun isNetworkRelated(throwable: Throwable): Boolean {
        var current: Throwable? = throwable
        while (current != null) {
            when (current) {
                is UnknownHostException,
                is ConnectException,
                is SocketTimeoutException -> return true
                is IOException -> if (current !is java.io.InterruptedIOException) {
                    // Ktor/HTTP client wraps unreachable hosts as generic IO errors
                    val type = current.javaClass.name
                    if (type.contains("Timeout", ignoreCase = true) ||
                        type.contains("Connect", ignoreCase = true) ||
                        type.contains("Socket", ignoreCase = true)
                    ) {
                        return true
                    }
                }
            }
            val typeName = current.javaClass.name
            if (typeName.contains("HttpRequestTimeout", ignoreCase = true) ||
                typeName.contains("ConnectTimeout", ignoreCase = true) ||
                typeName.contains("SocketTimeout", ignoreCase = true) ||
                typeName.contains("UnresolvedAddress", ignoreCase = true)
            ) {
                return true
            }
            current = current.cause
        }

        val message = throwable.message?.lowercase().orEmpty()
        return message.contains("unable to resolve host") ||
            message.contains("failed to connect") ||
            message.contains("failed to lookup") ||
            message.contains("network is unreachable") ||
            message.contains("no address associated with hostname") ||
            (message.contains("timeout") && message.contains("connect"))
    }

    companion object {
        private const val TAG = "AuthRepository"
    }
}
