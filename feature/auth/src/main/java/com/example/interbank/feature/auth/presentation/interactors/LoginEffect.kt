package com.example.interbank.feature.auth.presentation

import com.example.interbank.core.common.mvi.UiEffect

sealed interface LoginEffect : UiEffect {
    data object NavigateToAccounts : LoginEffect
}
