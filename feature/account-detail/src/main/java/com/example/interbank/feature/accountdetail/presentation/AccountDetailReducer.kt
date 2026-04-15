package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.core.common.mvi.Reducer
import javax.inject.Inject

class AccountDetailReducer @Inject constructor() :
    Reducer<AccountDetailUiState, AccountDetailMutation> {

    override fun reduce(
        currentState: AccountDetailUiState,
        mutation: AccountDetailMutation
    ): AccountDetailUiState = when (mutation) {
        is AccountDetailMutation.SetLoading ->
            currentState.copy(isLoading = mutation.isLoading)

        is AccountDetailMutation.SetRefreshing ->
            currentState.copy(isRefreshing = mutation.isRefreshing)

        is AccountDetailMutation.SetMovements -> currentState.copy(
            movements = mutation.movements,
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            showErrorDialog = false,
            errorDialogConfig = null
        )

        is AccountDetailMutation.SetLoadError -> currentState.copy(
            movements = emptyList(),
            isLoading = false,
            errorMessage = mutation.message
        )

        is AccountDetailMutation.SetRefreshError -> currentState.copy(
            movements = emptyList(),
            isRefreshing = false,
            errorMessage = mutation.message
        )

        is AccountDetailMutation.ClearError -> currentState.copy(
            errorMessage = null,
            showErrorDialog = false,
            errorDialogConfig = null
        )

        is AccountDetailMutation.ShowErrorDialog -> currentState.copy(
            showErrorDialog = true,
            errorDialogConfig = mutation.config
        )
    }
}
