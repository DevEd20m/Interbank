package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.core.common.mvi.UiEffect

sealed interface AccountDetailEffect : UiEffect {
    data class ShareText(val text: String) : AccountDetailEffect
    data class NavigateToLogin(val message: String) : AccountDetailEffect
}
