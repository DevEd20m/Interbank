package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.feature.accountdetail.domain.Movement

sealed interface AccountDetailMutation {
    data class SetLoading(val isLoading: Boolean) : AccountDetailMutation
    data class SetRefreshing(val isRefreshing: Boolean) : AccountDetailMutation
    data class SetMovements(val movements: List<Movement>) : AccountDetailMutation
    data class SetLoadError(val message: String) : AccountDetailMutation
    data class SetRefreshError(val message: String) : AccountDetailMutation
    data object ClearError : AccountDetailMutation
    data class ShowErrorDialog(val config: ErrorDialogConfig) : AccountDetailMutation
}
