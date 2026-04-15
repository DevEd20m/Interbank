package com.example.interbank.feature.auth.data

import com.example.interbank.core.common.result.OperationResult
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Mock implementation of [AuthDataSource] simulating `iniciarSesion`.
 *
 * Applies a 3-second simulated network delay and validates credentials
 * against exactly 3 hardcoded valid pairs from the challenge brief.
 */
class FakeAuthDataSource @Inject constructor() : AuthDataSource {

    private val validCredentials = setOf(
        "userTest1" to "passTest1",
        "User@test" to "TestPass_",
        "user123&" to "123456"
    )

    override suspend fun login(username: String, password: String): OperationResult<Unit> {
        delay(3_000L)
        return if (username to password in validCredentials) {
            OperationResult.Success(Unit)
        } else {
            OperationResult.Error("Usuario y/o contraseña incorrectos")
        }
    }
}
