package com.example.interbank.feature.accountdetail.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accountdetail.domain.Movement

interface MovementsDataSource {
    suspend fun getMovements(accountId: String): OperationResult<List<Movement>>
    suspend fun refreshMovements(accountId: String): OperationResult<List<Movement>>
}
