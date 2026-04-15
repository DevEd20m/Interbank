package com.example.interbank.core.common.mvi

/**
 * Marker interface for all one-shot UI effects in the MVI pattern.
 * Effects represent side effects like navigation, snackbars, or share actions.
 * Each feature defines its own sealed interface implementing this interface.
 */
interface UiEffect
