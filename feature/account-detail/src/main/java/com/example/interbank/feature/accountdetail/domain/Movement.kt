package com.example.interbank.feature.accountdetail.domain

/**
 * Domain entity representing a single bank account movement.
 * Positive [amount] = income, negative [amount] = expense.
 */
data class Movement(
    val movementId: String,
    val description: String,
    val date: String,
    val amount: Double
)
