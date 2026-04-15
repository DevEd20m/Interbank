package com.example.interbank.feature.accounts.presentation

import com.example.interbank.core.common.mvi.UiState
import com.example.interbank.feature.accounts.domain.Account

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val showErrorDialog: Boolean = false,
    val errorDialogConfig: ErrorDialogConfig? = null
) : UiState
