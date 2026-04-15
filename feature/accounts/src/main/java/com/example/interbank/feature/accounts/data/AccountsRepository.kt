package com.example.interbank.feature.accounts.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accounts.domain.Account
import javax.inject.Inject

/**
 * Repository for account operations. Delegates to [AccountsDataSource].
 *
 * Maintains the Clean Architecture boundary — domain use cases depend on this
 * repository, not on the data source directly.
 */
class AccountsRepository @Inject constructor(
    private val dataSource: AccountsDataSource
) {
    suspend fun getAccounts(): OperationResult<List<Account>> = dataSource.getAccounts()

    suspend fun refreshAccounts(): OperationResult<List<Account>> = dataSource.refreshAccounts()
}
