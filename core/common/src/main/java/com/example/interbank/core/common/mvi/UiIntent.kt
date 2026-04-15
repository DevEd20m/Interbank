package com.example.interbank.core.common.mvi

/**
 * Marker interface for all user intents in the MVI pattern.
 * Intents represent user actions (e.g., LoginIntent.Submit, AccountsIntent.Refresh).
 * Each feature defines its own sealed interface implementing this interface.
 */
interface UiIntent
