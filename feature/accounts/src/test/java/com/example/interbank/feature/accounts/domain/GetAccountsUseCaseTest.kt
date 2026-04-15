package com.example.interbank.feature.accounts.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accounts.data.AccountsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAccountsUseCaseTest {

    private lateinit var repository: AccountsRepository
    private lateinit var useCase: GetAccountsUseCase

    private val mockAccounts = listOf(
        Account("ACC-001", "Cuenta Corriente", "1234567890", 5250.75, "PEN"),
        Account("ACC-002", "Cuenta de Ahorros", "9876543210", 120.00, "PEN")
    )

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetAccountsUseCase(repository)
    }

    @Test
    fun `invoke delegates to repository getAccounts`() = runTest {
        coEvery { repository.getAccounts() } returns OperationResult.Success(mockAccounts)

        useCase()

        coVerify(exactly = 1) { repository.getAccounts() }
    }

    @Test
    fun `invoke propagates Success result from repository`() = runTest {
        coEvery { repository.getAccounts() } returns OperationResult.Success(mockAccounts)

        val result = useCase()

        assertTrue(result is OperationResult.Success)
        assertEquals(mockAccounts, (result as OperationResult.Success).data)
    }

    @Test
    fun `invoke propagates Error result from repository`() = runTest {
        coEvery { repository.getAccounts() } returns OperationResult.Error("Network failure")

        val result = useCase()

        assertTrue(result is OperationResult.Error)
        assertEquals("Network failure", (result as OperationResult.Error).message)
    }
}
