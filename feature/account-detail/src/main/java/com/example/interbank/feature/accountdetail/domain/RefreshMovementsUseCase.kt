package com.example.interbank.feature.accountdetail.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accountdetail.data.MovementsRepository
import javax.inject.Inject

class RefreshMovementsUseCase @Inject constructor(
    private val movementsRepository: MovementsRepository
) {
    suspend operator fun invoke(accountId: String): OperationResult<List<Movement>> =
        movementsRepository.refreshMovements(accountId)
}
