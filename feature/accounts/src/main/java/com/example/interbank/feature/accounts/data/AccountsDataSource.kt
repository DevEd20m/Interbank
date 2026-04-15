package com.example.interbank.feature.accounts.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accounts.domain.Account

/**
 * Contract for retrieving bank accounts from a data source.
 */
interface AccountsDataSource {
    suspend fun getAccounts(): OperationResult<List<Account>>
    suspend fun refreshAccounts(): OperationResult<List<Account>>
}
