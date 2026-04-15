package com.example.interbank.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.interbank.core.designsystem.component.InterbankButton
import com.example.interbank.core.designsystem.component.InterbankTextField
import com.example.interbank.core.ui.ErrorDialog
import com.example.interbank.core.ui.FullScreenLoader

/**
 * Login screen — entry point of the app.
 *
 * Renders exclusively from [LoginUiState]. Dispatches [LoginIntent] for all user actions.
 * Collects [LoginEffect] for navigation — never constructs routes directly.
 *
 * @param onNavigateToAccounts Called when login succeeds; resolved by the NavHost.
 */
@Composable
fun LoginScreen(
    onNavigateToAccounts: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Collect one-shot navigation effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToAccounts -> onNavigateToAccounts()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "Bienvenido",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ingresa tus credenciales para continuar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Username field
            InterbankTextField(
                value = uiState.username,
                onValueChange = { viewModel.processIntent(LoginIntent.UpdateUsername(it)) },
                label = "Usuario",
                isError = uiState.usernameError != null,
                errorMessage = uiState.usernameError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            InterbankTextField(
                value = uiState.password,
                onValueChange = { viewModel.processIntent(LoginIntent.UpdatePassword(it)) },
                label = "Contraseña",
                isError = uiState.passwordError != null,
                errorMessage = uiState.passwordError,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Login button — reactive: enabled only when both fields have content and not loading
            InterbankButton(
                text = "Iniciar sesión",
                onClick = { viewModel.processIntent(LoginIntent.Submit) },
                enabled = uiState.isSubmitEnabled && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Fullscreen loader overlay during auth request
        FullScreenLoader(isLoading = uiState.isLoading)
    }

    // Error dialog on authentication failure
    if (uiState.errorMessage != null) {
        ErrorDialog(
            message = uiState.errorMessage!!,
            buttonText = "Aceptar",
            onAction = { viewModel.processIntent(LoginIntent.ClearErrors) },
            onDismiss = { viewModel.processIntent(LoginIntent.ClearErrors) }
        )
    }
}
