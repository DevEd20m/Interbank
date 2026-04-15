package com.example.interbank.feature.accountdetail.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accountdetail.domain.Movement
import javax.inject.Inject

class MovementsRepository @Inject constructor(
    private val dataSource: MovementsDataSource
) {
    suspend fun getMovements(accountId: String): OperationResult<List<Movement>> =
        dataSource.getMovements(accountId)

    suspend fun refreshMovements(accountId: String): OperationResult<List<Movement>> =
        dataSource.refreshMovements(accountId)
}
