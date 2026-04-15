package com.example.interbank.feature.accounts.presentation

import com.example.interbank.feature.accounts.domain.Account

sealed interface AccountsMutation {
    data class SetLoading(val isLoading: Boolean) : AccountsMutation
    data class SetRefreshing(val isRefreshing: Boolean) : AccountsMutation
    data class SetAccounts(val accounts: List<Account>) : AccountsMutation
    data class SetInitialLoadError(val message: String) : AccountsMutation
    data class SetRefreshError(val message: String) : AccountsMutation
    data object ClearError : AccountsMutation
    data class ShowErrorDialog(val config: ErrorDialogConfig) : AccountsMutation
}
