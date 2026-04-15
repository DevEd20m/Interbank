package com.example.interbank.feature.accountdetail.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accountdetail.domain.Movement
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Mock implementation of [MovementsDataSource] simulating `obtenerMovimientos`.
 *
 * Returns 6 realistic movements covering both income (positive) and expense (negative) cases.
 * Applies a 3-second simulated delay on both operations.
 */
class FakeMovementsDataSource @Inject constructor() : MovementsDataSource {

    private val mockMovements = listOf(
        Movement("MOV-001", "Transferencia recibida", "25 Nov 2021", +6.10),
        Movement("MOV-002", "Plin", "25 Nov 2021", -10.00),
        Movement("MOV-003", "Yape", "24 Nov 2021", +150.00),
        Movement("MOV-004", "Retiro en cajero", "23 Nov 2021", -200.00),
        Movement("MOV-005", "Depósito en cuenta", "22 Nov 2021", +500.00),
        Movement("MOV-006", "Pago de servicio", "21 Nov 2021", -85.50)
    )

    override suspend fun getMovements(accountId: String): OperationResult<List<Movement>> {
        delay(3_000L)
        return OperationResult.Success(mockMovements)
    }

    override suspend fun refreshMovements(accountId: String): OperationResult<List<Movement>> {
        delay(3_000L)
        return OperationResult.Success(mockMovements)
    }
}
