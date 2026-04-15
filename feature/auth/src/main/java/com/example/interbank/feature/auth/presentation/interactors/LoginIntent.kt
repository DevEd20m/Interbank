package com.example.interbank.feature.auth.presentation

import com.example.interbank.core.common.mvi.UiIntent

sealed interface LoginIntent : UiIntent {
    data class UpdateUsername(val value: String) : LoginIntent
    data class UpdatePassword(val value: String) : LoginIntent
    data object Submit : LoginIntent
    data object ClearErrors : LoginIntent
}
