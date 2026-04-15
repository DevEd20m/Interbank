package com.example.interbank.feature.auth.presentation

import com.example.interbank.core.common.mvi.MviViewModel
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.feature.auth.domain.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Allowed character set for username and password fields. */
private val ALLOWED_CHARS_REGEX = Regex("[^a-zA-Z0-9@._&]")

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager,
    private val reducer: LoginReducer
) : MviViewModel<LoginUiState, LoginIntent, LoginEffect>(
    initialState = LoginUiState()
) {

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UpdateUsername -> handleUpdateUsername(intent.value)
            is LoginIntent.UpdatePassword -> handleUpdatePassword(intent.value)
            is LoginIntent.Submit -> handleSubmit()
            is LoginIntent.ClearErrors -> updateState { reducer.reduce(it, LoginMutation.ClearErrors) }
        }
    }

    private fun handleUpdateUsername(raw: String) {
        val filtered = raw.replace(ALLOWED_CHARS_REGEX, "")
        updateState {
            reducer.reduce(it, LoginMutation.SetCredentials(filtered, it.password))
        }
    }

    private fun handleUpdatePassword(raw: String) {
        val filtered = raw.replace(ALLOWED_CHARS_REGEX, "")
        updateState {
            reducer.reduce(it, LoginMutation.SetCredentials(it.username, filtered))
        }
    }

    private suspend fun handleSubmit() {
        val current = uiState.value
        if (!current.isSubmitEnabled || current.isLoading) return

        updateState { reducer.reduce(it, LoginMutation.SetLoading(true)) }

        when (val result = loginUseCase(current.username, current.password)) {
            is OperationResult.Success -> {
                sessionManager.startSession()
                emitEffect(LoginEffect.NavigateToAccounts)
                updateState { reducer.reduce(it, LoginMutation.SetLoading(false)) }
            }
            is OperationResult.Error -> {
                updateState { reducer.reduce(it, LoginMutation.SetError(result.message)) }
            }
        }
    }
}
