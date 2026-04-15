package com.example.interbank.feature.auth.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.auth.data.AuthRepository
import javax.inject.Inject

/**
 * Orchestrates login: validates non-empty fields, then delegates to [AuthRepository].
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        username: String,
        password: String
    ): OperationResult<Unit> {
        if (username.isBlank() || password.isBlank()) {
            return OperationResult.Error("Usuario y contraseña son requeridos")
        }
        return authRepository.login(username, password)
    }
}
