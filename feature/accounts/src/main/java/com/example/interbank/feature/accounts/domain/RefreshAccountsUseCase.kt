package com.example.interbank.feature.accounts.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accounts.data.AccountsRepository
import javax.inject.Inject

/**
 * Use case for pull-to-refresh (`actualizarCuentas`).
 */
class RefreshAccountsUseCase @Inject constructor(
    private val accountsRepository: AccountsRepository
) {
    suspend operator fun invoke(): OperationResult<List<Account>> =
        accountsRepository.refreshAccounts()
}
