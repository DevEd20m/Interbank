package com.example.interbank.feature.accounts.domain

/**
 * Domain entity representing a bank account.
 * Used across all layers of feature:accounts.
 */
data class Account(
    val accountId: String,
    val accountName: String,
    val accountNumber: String,
    val balance: Double,
    val currency: String
)
