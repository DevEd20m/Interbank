package com.example.interbank.feature.auth.presentation

import com.example.interbank.core.common.mvi.Reducer
import javax.inject.Inject

/**
 * Pure reducer for [LoginUiState]. No side effects, no coroutines — only deterministic
 * state transitions from [LoginMutation].
 */
class LoginReducer @Inject constructor() : Reducer<LoginUiState, LoginMutation> {

    override fun reduce(
        currentState: LoginUiState,
        mutation: LoginMutation
    ): LoginUiState = when (mutation) {
        is LoginMutation.SetLoading -> currentState.copy(isLoading = mutation.isLoading)

        is LoginMutation.SetCredentials -> currentState.copy(
            username = mutation.username,
            password = mutation.password,
            errorMessage = null  // clear error when user types
        )

        is LoginMutation.SetError -> currentState.copy(
            isLoading = false,
            errorMessage = mutation.message
        )

        is LoginMutation.SetFieldError -> currentState.copy(
            usernameError = mutation.usernameError,
            passwordError = mutation.passwordError
        )

        is LoginMutation.ClearErrors -> currentState.copy(
            errorMessage = null,
            usernameError = null,
            passwordError = null
        )
    }
}
