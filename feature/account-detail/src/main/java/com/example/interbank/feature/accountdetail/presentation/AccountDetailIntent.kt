package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.core.common.mvi.UiIntent

sealed interface AccountDetailIntent : UiIntent {
    data object LoadMovements : AccountDetailIntent
    data object RefreshMovements : AccountDetailIntent
    data object RetryLoad : AccountDetailIntent
    data object DismissError : AccountDetailIntent
    data object ShareAccountInfo : AccountDetailIntent
}
