package com.example.interbank.feature.accounts.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accounts.domain.Account
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Mock implementation of [AccountsDataSource] simulating `obtenerCuentas` and `actualizarCuentas`.
 *
 * Returns a fixed list of 5 accounts covering a range of balance cases:
 * - High positive balance
 * - Low positive balance
 * - Zero balance
 * - Negative/overdrawn balance
 * - Mid positive balance
 */
class FakeAccountsDataSource @Inject constructor() : AccountsDataSource {

    private val mockAccounts: List<Account> = listOf(
        Account(
            accountId = "ACC-001",
            accountName = "Cuenta Corriente",
            accountNumber = "1234567890",
            balance = 5_250.75,
            currency = "PEN"
        ),
        Account(
            accountId = "ACC-002",
            accountName = "Cuenta de Ahorros",
            accountNumber = "9876543210",
            balance = 120.00,
            currency = "PEN"
        ),
        Account(
            accountId = "ACC-003",
            accountName = "Cuenta Empresarial",
            accountNumber = "5555000111",
            balance = 0.00,
            currency = "USD"
        ),
        Account(
            accountId = "ACC-004",
            accountName = "Cuenta Digital",
            accountNumber = "3333444455",
            balance = -85.50,
            currency = "PEN"
        ),
        Account(
            accountId = "ACC-005",
            accountName = "Cuenta Sueldo",
            accountNumber = "1111222233",
            balance = 2_800.00,
            currency = "PEN"
        )
    )

    override suspend fun getAccounts(): OperationResult<List<Account>> {
        delay(3_000L)
        return OperationResult.Success(mockAccounts)
    }

    override suspend fun refreshAccounts(): OperationResult<List<Account>> {
        delay(3_000L)
        return OperationResult.Success(mockAccounts)
    }
}
