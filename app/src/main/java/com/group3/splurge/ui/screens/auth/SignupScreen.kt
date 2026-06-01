package com.group3.splurge.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import com.group3.splurge.R
import com.group3.splurge.ui.components.auth.rememberGoogleSignInLauncher
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.group3.splurge.navigation.Screen
import com.group3.splurge.ui.components.auth.AuthGradientButton
import com.group3.splurge.ui.components.auth.AuthHeader
import com.group3.splurge.ui.components.auth.AuthPasswordField
import com.group3.splurge.ui.components.auth.AuthTextField
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.AuthViewModel
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.HorizontalDivider
import com.group3.splurge.ui.components.auth.GoogleSignInButton

@Composable
fun SignupScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Signup.route) { inclusive = true }
            }
        }
    }

    val webClientId = stringResource(R.string.default_web_client_id)
    val startGoogleSignIn = rememberGoogleSignInLauncher(
        webClientId = webClientId,
        onIdToken = { viewModel.signInWithGoogle(it) },
        onError = { viewModel.reportError(it) }
    )

    SignupScreenContent(
        displayName = displayName,
        email = email,
        password = password,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onDisplayNameChange = { displayName = it; viewModel.clearError() },
        onEmailChange = { email = it; viewModel.clearError() },
        onPasswordChange = { password = it; viewModel.clearError() },
        onRegisterClick = { viewModel.register(email, password, displayName) },
        onGoogleSignInClick = startGoogleSignIn,
        onLoginClick = { navController.popBackStack() }
    )
}

@Composable
fun SignupScreenContent(
    displayName: String,
    email: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onGoogleSignInClick: () -> Unit = {},
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .padding(top = 60.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AuthHeader()

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Create your account",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = "Username",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email Address",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            isError = errorMessage != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthPasswordField(
            value = password,
            onValueChange = onPasswordChange,
            isError = errorMessage != null
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Minimum 8 characters, including at least one symbol (!@#\$*)",
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        AuthGradientButton(
            text = "Sign Up",
            onClick = onRegisterClick,
            isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                text = "OR CONTINUE WITH",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
                letterSpacing = 0.5.sp
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        GoogleSignInButton(
            onClick = onGoogleSignInClick,
            text = "Sign up with Google",
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onLoginClick) {
            Text(
                buildAnnotatedString {
                    withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                        append("Already have an account? ")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append("Login")
                    }
                },
                fontSize = 13.sp
            )
        }

        Text(
            text = "By signing up, you agree to our Terms of Service and Privacy Policy.",
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SignupScreenPreview() {
    SplurgeTheme {
        SignupScreenContent(
            displayName = "",
            email = "",
            password = "",
            isLoading = false,
            errorMessage = null,
            onDisplayNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onRegisterClick = {},
            onGoogleSignInClick = {},
            onLoginClick = {}
        )
    }
}