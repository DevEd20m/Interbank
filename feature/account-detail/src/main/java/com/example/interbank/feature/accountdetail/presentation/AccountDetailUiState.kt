package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.core.common.mvi.UiState
import com.example.interbank.feature.accountdetail.domain.Movement

data class AccountDetailUiState(
    val movements: List<Movement> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val showErrorDialog: Boolean = false,
    val errorDialogConfig: ErrorDialogConfig? = null
) : UiState
