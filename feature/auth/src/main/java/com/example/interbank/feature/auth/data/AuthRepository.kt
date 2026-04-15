package com.example.interbank.feature.auth.data

import com.example.interbank.core.common.result.OperationResult
import javax.inject.Inject

/**
 * Repository for authentication operations. Delegates to [AuthDataSource].
 */
class AuthRepository @Inject constructor(
    private val dataSource: AuthDataSource
) {
    suspend fun login(username: String, password: String): OperationResult<Unit> =
        dataSource.login(username, password)
}
