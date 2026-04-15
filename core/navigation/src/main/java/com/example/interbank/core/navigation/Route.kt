package com.example.interbank.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe route definitions for all screens in the app.
 * Used with Jetpack Navigation Compose for type-safe navigation.
 */
sealed interface Route {

    @Serializable
    data object Login : Route

    @Serializable
    data object Accounts : Route

    @Serializable
    data class AccountDetail(
        val accountId: String,
        val accountName: String,
        val accountNumber: String,
        val balance: Double
    ) : Route
}
