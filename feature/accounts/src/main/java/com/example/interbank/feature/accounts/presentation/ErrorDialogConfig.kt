package com.example.interbank.feature.accounts.presentation

/**
 * Data-driven configuration for [ErrorDialog].
 * Reuses the same dialog composable for both initial-load and refresh error cases,
 * with different text and action semantics per scenario.
 */
data class ErrorDialogConfig(
    val title: String? = null,
    val message: String,
    val buttonText: String
)
