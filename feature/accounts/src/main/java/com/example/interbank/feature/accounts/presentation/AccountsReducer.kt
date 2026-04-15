package com.example.interbank.feature.accounts.presentation

import com.example.interbank.core.common.mvi.Reducer
import javax.inject.Inject

/**
 * Pure reducer for [AccountsUiState].
 * Every mutation produces a deterministic new state — no side effects, no async work.
 */
class AccountsReducer @Inject constructor() : Reducer<AccountsUiState, AccountsMutation> {

    override fun reduce(
        currentState: AccountsUiState,
        mutation: AccountsMutation
    ): AccountsUiState = when (mutation) {
        is AccountsMutation.SetLoading -> currentState.copy(isLoading = mutation.isLoading)

        is AccountsMutation.SetRefreshing -> currentState.copy(isRefreshing = mutation.isRefreshing)

        is AccountsMutation.SetAccounts -> currentState.copy(
            accounts = mutation.accounts,
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            showErrorDialog = false,
            errorDialogConfig = null
        )

        is AccountsMutation.SetInitialLoadError -> currentState.copy(
            accounts = emptyList(),
            isLoading = false,
            errorMessage = mutation.message
        )

        is AccountsMutation.SetRefreshError -> currentState.copy(
            accounts = emptyList(),
            isRefreshing = false,
            errorMessage = mutation.message
        )

        is AccountsMutation.ClearError -> currentState.copy(
            errorMessage = null,
            showErrorDialog = false,
            errorDialogConfig = null
        )

        is AccountsMutation.ShowErrorDialog -> currentState.copy(
            showErrorDialog = true,
            errorDialogConfig = mutation.config
        )
    }
}
