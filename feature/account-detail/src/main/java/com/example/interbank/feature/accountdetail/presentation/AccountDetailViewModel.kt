package com.example.interbank.feature.accountdetail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.interbank.core.common.mvi.MviViewModel
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.feature.accountdetail.domain.GetMovementsUseCase
import com.example.interbank.feature.accountdetail.domain.RefreshMovementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel for the Account Detail screen.
 *
 * Account data (name, number, balance, currency) is extracted from [SavedStateHandle] and stored
 * as immutable properties — never placed in [AccountDetailUiState] since they never change.
 *
 * Key constants correspond to [com.example.interbank.core.navigation.Route.AccountDetail] field names
 * serialized by Jetpack Navigation's kotlinx.serialization integration.
 */
@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovementsUseCase: GetMovementsUseCase,
    private val refreshMovementsUseCase: RefreshMovementsUseCase,
    private val sessionManager: SessionManager,
    private val reducer: AccountDetailReducer
) : MviViewModel<AccountDetailUiState, AccountDetailIntent, AccountDetailEffect>(
    initialState = AccountDetailUiState()
) {

    // Immutable account properties from navigation args — never mutated after init
    val accountId: String = checkNotNull(savedStateHandle["accountId"])
    val accountName: String = checkNotNull(savedStateHandle["accountName"])
    val accountNumber: String = checkNotNull(savedStateHandle["accountNumber"])
    val balance: Double = checkNotNull(savedStateHandle["balance"])

    // Currency derived from accountId prefix lookup — in real app this would come from the route
    // The Route.AccountDetail does not carry currency; derive from balance sign for display purposes
    // We expose a formatted balance using the mock currency "S/" by default
    // (In production, currency would be a required nav arg)
    val formattedBalance: String
        get() = formatBalance(balance)

    fun validateSession() {
        viewModelScope.launch {
            if (!sessionManager.isSessionValid()) {
                emitEffect(AccountDetailEffect.NavigateToLogin("Tu sesión ha expirado"))
            } else {
                sessionManager.recordActivity()
                processIntent(AccountDetailIntent.LoadMovements)
            }
        }
    }

    override suspend fun handleIntent(intent: AccountDetailIntent) {
        when (intent) {
            is AccountDetailIntent.LoadMovements -> handleLoadMovements()
            is AccountDetailIntent.RefreshMovements -> handleRefreshMovements()
            is AccountDetailIntent.RetryLoad -> handleRetryLoad()
            is AccountDetailIntent.DismissError ->
                updateState { reducer.reduce(it, AccountDetailMutation.ClearError) }
            is AccountDetailIntent.ShareAccountInfo -> handleShareAccountInfo()
        }
    }

    private suspend fun handleLoadMovements() {
        updateState { reducer.reduce(it, AccountDetailMutation.SetLoading(true)) }

        when (val result = getMovementsUseCase(accountId)) {
            is OperationResult.Success -> {
                updateState { reducer.reduce(it, AccountDetailMutation.SetMovements(result.data)) }
            }
            is OperationResult.Error -> {
                updateState { reducer.reduce(it, AccountDetailMutation.SetLoadError(result.message)) }
                updateState {
                    reducer.reduce(
                        it,
                        AccountDetailMutation.ShowErrorDialog(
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

    private suspend fun handleRefreshMovements() {
        if (uiState.value.isLoading || uiState.value.isRefreshing) return

        updateState { reducer.reduce(it, AccountDetailMutation.SetRefreshing(true)) }

        when (val result = refreshMovementsUseCase(accountId)) {
            is OperationResult.Success -> {
                updateState { reducer.reduce(it, AccountDetailMutation.SetMovements(result.data)) }
            }
            is OperationResult.Error -> {
                updateState { reducer.reduce(it, AccountDetailMutation.SetRefreshError(result.message)) }
                updateState {
                    reducer.reduce(
                        it,
                        AccountDetailMutation.ShowErrorDialog(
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
        updateState { reducer.reduce(it, AccountDetailMutation.ClearError) }
        handleLoadMovements()
    }

    private suspend fun handleShareAccountInfo() {
        val shareText = buildString {
            appendLine("Cuenta: $accountName")
            appendLine("Número: $accountNumber")
            appendLine("Saldo: ${formattedBalance}")
        }.trim()

        emitEffect(AccountDetailEffect.ShareText(shareText))
    }

    companion object {
        private fun formatBalance(amount: Double): String {
            val sign = if (amount < 0) "-" else ""
            val abs = Math.abs(amount)
            return "$sign${String.format(Locale.US, "%.2f", abs)}"
        }
    }
}
