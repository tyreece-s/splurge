package com.group3.splurge.ui.components.auth

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

/**
 * Returns a lambda that launches the Google account picker and delivers an ID token
 * for Firebase [com.google.firebase.auth.GoogleAuthProvider] sign-in.
 *
 * Requires [R.string.default_web_client_id] from `google-services.json` (Web client / type 3).
 */
@Composable
fun rememberGoogleSignInLauncher(
    webClientId: String,
    onIdToken: (String) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    val googleSignInClient = remember(webClientId) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(activity, options)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data == null) {
            onError("Google sign-in was cancelled.")
            return@rememberLauncherForActivityResult
        }
        try {
            val account = GoogleSignIn
                .getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                onIdToken(idToken)
            } else {
                onError("Could not get Google sign-in token. Check Firebase Google setup.")
            }
        } catch (e: ApiException) {
            val message = when (e.statusCode) {
                10 -> "Google sign-in is not configured (check SHA-1 and google-services.json)."
                12501 -> "Google sign-in was cancelled."
                else -> e.message ?: "Google sign-in failed."
            }
            onError(message)
        }
    }

    return {
        launcher.launch(googleSignInClient.signInIntent)
    }
}
