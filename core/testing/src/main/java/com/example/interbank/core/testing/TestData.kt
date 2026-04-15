package com.example.interbank.core.testing

/**
 * Factory functions for creating test instances of shared domain objects.
 * Default values are sensible and overridable via named parameters.
 */
object TestData {

    fun account(
        accountId: String = "ACC-001",
        accountName: String = "Cuenta Corriente",
        accountNumber: String = "1234567890",
        balance: Double = 5_250.75,
        currency: String = "PEN"
    ): TestAccount = TestAccount(
        accountId = accountId,
        accountName = accountName,
        accountNumber = accountNumber,
        balance = balance,
        currency = currency
    )

    fun movement(
        movementId: String = "MOV-001",
        description: String = "Transferencia recibida",
        amount: Double = 150.00,
        date: String = "2026-04-14",
        isIncome: Boolean = true
    ): TestMovement = TestMovement(
        movementId = movementId,
        description = description,
        amount = amount,
        date = date,
        isIncome = isIncome
    )

    fun credential(
        username: String = "userTest1",
        password: String = "passTest1"
    ): TestCredential = TestCredential(
        username = username,
        password = password
    )

    val validCredentials: List<TestCredential> = listOf(
        TestCredential("userTest1", "passTest1"),
        TestCredential("User@test", "TestPass_"),
        TestCredential("user123&", "123456")
    )
}

data class TestAccount(
    val accountId: String,
    val accountName: String,
    val accountNumber: String,
    val balance: Double,
    val currency: String
)

data class TestMovement(
    val movementId: String,
    val description: String,
    val amount: Double,
    val date: String,
    val isIncome: Boolean
)

data class TestCredential(
    val username: String,
    val password: String
)
