package com.example.interbank.feature.accounts.presentation

import com.example.interbank.core.common.mvi.UiIntent
import com.example.interbank.feature.accounts.domain.Account

sealed interface AccountsIntent : UiIntent {
    data object LoadAccounts : AccountsIntent
    data object RefreshAccounts : AccountsIntent
    data class SelectAccount(val account: Account) : AccountsIntent
    data object RetryLoad : AccountsIntent
    data object DismissError : AccountsIntent
}
