package com.example.interbank.feature.auth.presentation

sealed interface LoginMutation {
    data class SetLoading(val isLoading: Boolean) : LoginMutation
    data class SetCredentials(val username: String, val password: String) : LoginMutation
    data class SetError(val message: String) : LoginMutation
    data class SetFieldError(
        val usernameError: String?,
        val passwordError: String?
    ) : LoginMutation
    data object ClearErrors : LoginMutation
}
