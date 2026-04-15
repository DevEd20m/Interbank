package com.example.interbank.feature.accounts.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.testing.MainDispatcherRule
import com.example.interbank.feature.accounts.domain.Account
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeAccountsDataSourceTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataSource: FakeAccountsDataSource

    @Before
    fun setup() {
        dataSource = FakeAccountsDataSource()
    }

    @Test
    fun `getAccounts returns Success with 5 accounts`() = runTest {
        val result = dataSource.getAccounts()
        assertTrue(result is OperationResult.Success)
        assertEquals(5, (result as OperationResult.Success).data.size)
    }

    @Test
    fun `getAccounts includes account with high positive balance`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        assertTrue(result.data.any { it.balance > 1_000 })
    }

    @Test
    fun `getAccounts includes account with low positive balance`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        assertTrue(result.data.any { it.balance > 0 && it.balance < 500 })
    }

    @Test
    fun `getAccounts includes account with zero balance`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        assertTrue(result.data.any { it.balance == 0.0 })
    }

    @Test
    fun `getAccounts includes account with negative balance`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        assertTrue(result.data.any { it.balance < 0 })
    }

    @Test
    fun `getAccounts includes accounts with different currencies`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        val currencies = result.data.map { it.currency }.toSet()
        assertTrue(currencies.size > 1)
    }

    @Test
    fun `refreshAccounts returns same 5 accounts as getAccounts`() = runTest {
        val getResult = dataSource.getAccounts() as OperationResult.Success
        val refreshResult = dataSource.refreshAccounts() as OperationResult.Success

        assertEquals(getResult.data, refreshResult.data)
    }

    @Test
    fun `all accounts have non-empty required fields`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        result.data.forEach { account ->
            assertTrue(account.accountId.isNotBlank())
            assertTrue(account.accountName.isNotBlank())
            assertTrue(account.accountNumber.isNotBlank())
            assertTrue(account.currency.isNotBlank())
        }
    }

    @Test
    fun `all account IDs are unique`() = runTest {
        val result = dataSource.getAccounts() as OperationResult.Success
        val ids = result.data.map { it.accountId }
        assertEquals(ids.size, ids.distinct().size)
    }
}
