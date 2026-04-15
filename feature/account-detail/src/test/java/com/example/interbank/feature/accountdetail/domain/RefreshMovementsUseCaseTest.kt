package com.example.interbank.feature.accountdetail.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.accountdetail.data.MovementsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RefreshMovementsUseCaseTest {

    private lateinit var repository: MovementsRepository
    private lateinit var useCase: RefreshMovementsUseCase

    private val mockMovements = listOf(
        Movement("MOV-001", "Transferencia", "25 Nov 2021", 6.10)
    )

    @Before
    fun setup() {
        repository = mockk()
        useCase = RefreshMovementsUseCase(repository)
    }

    @Test
    fun `invoke delegates to repository refreshMovements`() = runTest {
        coEvery { repository.refreshMovements("ACC-001") } returns OperationResult.Success(mockMovements)
        useCase("ACC-001")
        coVerify(exactly = 1) { repository.refreshMovements("ACC-001") }
    }

    @Test
    fun `invoke propagates Success result`() = runTest {
        coEvery { repository.refreshMovements(any()) } returns OperationResult.Success(mockMovements)
        val result = useCase("ACC-001")
        assertTrue(result is OperationResult.Success)
        assertEquals(mockMovements, (result as OperationResult.Success).data)
    }

    @Test
    fun `invoke propagates Error result`() = runTest {
        coEvery { repository.refreshMovements(any()) } returns OperationResult.Error("Timeout")
        val result = useCase("ACC-001")
        assertTrue(result is OperationResult.Error)
    }
}
