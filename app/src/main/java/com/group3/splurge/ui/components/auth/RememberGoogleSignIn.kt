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
 * Launches the Google account picker and delivers an ID token for Supabase Auth
 * ([io.github.jan.supabase.auth.providers.builtin.IDToken] with [io.github.jan.supabase.auth.providers.Google]).
 *
 * [webClientId] must be the **Web client** OAuth id from Google Cloud (same id configured in Supabase Google provider).
 * Set `GOOGLE_WEB_CLIENT_ID` in `local.properties` — see `local.properties.example`.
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
                onError("Could not get Google sign-in token. Check GOOGLE_WEB_CLIENT_ID and Supabase Google provider.")
            }
        } catch (e: ApiException) {
            val message = when (e.statusCode) {
                10 -> "Google sign-in is not configured (check Web client id and Android SHA-1 in Google Cloud)."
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
