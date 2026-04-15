package com.example.interbank.feature.accounts.presentation

import androidx.lifecycle.viewModelScope
import com.example.interbank.core.common.mvi.MviViewModel
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.feature.accounts.domain.GetAccountsUseCase
import com.example.interbank.feature.accounts.domain.RefreshAccountsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val refreshAccountsUseCase: RefreshAccountsUseCase,
    private val sessionManager: SessionManager,
    private val reducer: AccountsReducer
) : MviViewModel<AccountsUiState, AccountsIntent, AccountsEffect>(
    initialState = AccountsUiState()
) {

    /**
     * Called from the composable's LaunchedEffect on every screen entry.
     * Validates session — redirects to Login if expired, otherwise records activity
     * and starts the account list load.
     */
    fun validateSession() {
        viewModelScope.launch {
            if (!sessionManager.isSessionValid()) {
                emitEffect(AccountsEffect.NavigateToLogin("Tu sesión ha expirado"))
            } else {
                sessionManager.recordActivity()
                processIntent(AccountsIntent.LoadAccounts)
            }
        }
    }

    override suspend fun handleIntent(intent: AccountsIntent) {
        when (intent) {
            is AccountsIntent.LoadAccounts -> handleLoadAccounts()
            is AccountsIntent.RefreshAccounts -> handleRefreshAccounts()
            is AccountsIntent.SelectAccount -> emitEffect(AccountsEffect.NavigateToDetail(intent.account))
            is AccountsIntent.RetryLoad -> handleRetryLoad()
            is AccountsIntent.DismissError -> updateState { reducer.reduce(it, AccountsMutation.ClearError) }
        }
    }

    private suspend fun handleLoadAccounts() {
        updateState { reducer.reduce(it, AccountsMutation.SetLoading(true)) }

        when (val result = getAccountsUseCase()) {
            is OperationResult.Success -> {
                updateState { reducer.reduce(it, AccountsMutation.SetAccounts(result.data)) }
            }
            is OperationResult.Error -> {
                updateState { reducer.reduce(it, AccountsMutation.SetInitialLoadError(result.message)) }
                updateState {
                    reducer.reduce(
                        it,
                        AccountsMutation.ShowErrorDialog(
                            ErrorDialogConfig(
                                message = "Ha ocurrido un error, vuelve a intentarlo.",
                                buttonText = "Reintentar"
                            )
                        )
                    )
                }
            }
        }
    }

    private suspend fun handleRefreshAccounts() {
        // Guard: ignore if any load is already in progress
        if (uiState.value.isLoading || uiState.value.isRefreshing) return

        updateState { reducer.reduce(it, AccountsMutation.SetRefreshing(true)) }

        when (val result = refreshAccountsUseCase()) {
            is OperationResult.Success -> {
                updateState { reducer.reduce(it, AccountsMutation.SetAccounts(result.data)) }
            }
            is OperationResult.Error -> {
                updateState { reducer.reduce(it, AccountsMutation.SetRefreshError(result.message)) }
                updateState {
                    reducer.reduce(
                        it,
                        AccountsMutation.ShowErrorDialog(
                            ErrorDialogConfig(
                                message = "Vuelve a intentarlo",
                                buttonText = "Aceptar"
                            )
                        )
                    )
                }
            }
        }
    }

    private suspend fun handleRetryLoad() {
        updateState { reducer.reduce(it, AccountsMutation.ClearError) }
        handleLoadAccounts()
    }
}
