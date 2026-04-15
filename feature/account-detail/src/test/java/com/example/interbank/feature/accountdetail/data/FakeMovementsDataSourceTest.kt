package com.example.interbank.feature.accountdetail.data

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeMovementsDataSourceTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataSource: FakeMovementsDataSource

    @Before
    fun setup() {
        dataSource = FakeMovementsDataSource()
    }

    @Test
    fun `getMovements returns Success with 6 movements`() = runTest {
        val result = dataSource.getMovements("ACC-001")
        assertTrue(result is OperationResult.Success)
        assertEquals(6, (result as OperationResult.Success).data.size)
    }

    @Test
    fun `getMovements returns movements with positive amounts`() = runTest {
        val result = dataSource.getMovements("ACC-001") as OperationResult.Success
        assertTrue(result.data.any { it.amount > 0 })
    }

    @Test
    fun `getMovements returns movements with negative amounts`() = runTest {
        val result = dataSource.getMovements("ACC-001") as OperationResult.Success
        assertTrue(result.data.any { it.amount < 0 })
    }

    @Test
    fun `refreshMovements returns same movements as getMovements`() = runTest {
        val get = dataSource.getMovements("ACC-001") as OperationResult.Success
        val refresh = dataSource.refreshMovements("ACC-001") as OperationResult.Success
        assertEquals(get.data, refresh.data)
    }

    @Test
    fun `all movements have non-empty required fields`() = runTest {
        val result = dataSource.getMovements("ACC-001") as OperationResult.Success
        result.data.forEach { movement ->
            assertTrue(movement.movementId.isNotBlank())
            assertTrue(movement.description.isNotBlank())
            assertTrue(movement.date.isNotBlank())
        }
    }

    @Test
    fun `all movement IDs are unique`() = runTest {
        val result = dataSource.getMovements("ACC-001") as OperationResult.Success
        val ids = result.data.map { it.movementId }
        assertEquals(ids.size, ids.distinct().size)
    }
}
