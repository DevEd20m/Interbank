package com.example.interbank.feature.auth.data

import com.example.interbank.core.common.result.OperationResult
import javax.inject.Inject

/**
 * Contract for the authentication data source.
 */
interface AuthDataSource {
    suspend fun login(username: String, password: String): OperationResult<Unit>
}
