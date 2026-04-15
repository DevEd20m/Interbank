package com.example.interbank.feature.accounts.presentation

import com.example.interbank.core.common.mvi.UiEffect
import com.example.interbank.feature.accounts.domain.Account

sealed interface AccountsEffect : UiEffect {
    data class NavigateToDetail(val account: Account) : AccountsEffect
    data class NavigateToLogin(val message: String) : AccountsEffect
}
