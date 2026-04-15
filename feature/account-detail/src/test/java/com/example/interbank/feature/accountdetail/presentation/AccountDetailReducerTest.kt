package com.example.interbank.feature.accountdetail.presentation

import com.example.interbank.feature.accountdetail.domain.Movement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AccountDetailReducerTest {

    private lateinit var reducer: AccountDetailReducer
    private val initial = AccountDetailUiState()
    private val mockMovements = listOf(
        Movement("MOV-001", "Transferencia", "25 Nov 2021", 6.10),
        Movement("MOV-002", "Plin", "25 Nov 2021", -10.00)
    )

    @Before
    fun setup() {
        reducer = AccountDetailReducer()
    }

    @Test
    fun `SetLoading true sets isLoading`() {
        assertTrue(reducer.reduce(initial, AccountDetailMutation.SetLoading(true)).isLoading)
    }

    @Test
    fun `SetLoading false clears isLoading`() {
        val state = initial.copy(isLoading = true)
        assertFalse(reducer.reduce(state, AccountDetailMutation.SetLoading(false)).isLoading)
    }

    @Test
    fun `SetRefreshing true sets isRefreshing`() {
        assertTrue(reducer.reduce(initial, AccountDetailMutation.SetRefreshing(true)).isRefreshing)
    }

    @Test
    fun `SetMovements sets movements and clears all loading and error state`() {
        val state = initial.copy(
            isLoading = true, isRefreshing = true,
            errorMessage = "err", showErrorDialog = true,
            errorDialogConfig = ErrorDialogConfig(message = "err", buttonText = "OK")
        )
        val result = reducer.reduce(state, AccountDetailMutation.SetMovements(mockMovements))
        assertEquals(mockMovements, result.movements)
        assertFalse(result.isLoading)
        assertFalse(result.isRefreshing)
        assertNull(result.errorMessage)
        assertFalse(result.showErrorDialog)
        assertNull(result.errorDialogConfig)
    }

    @Test
    fun `SetLoadError clears movements and loading, sets errorMessage`() {
        val state = initial.copy(movements = mockMovements, isLoading = true)
        val result = reducer.reduce(state, AccountDetailMutation.SetLoadError("Load failed"))
        assertTrue(result.movements.isEmpty())
        assertFalse(result.isLoading)
        assertEquals("Load failed", result.errorMessage)
    }

    @Test
    fun `SetRefreshError clears movements and refreshing, sets errorMessage`() {
        val state = initial.copy(movements = mockMovements, isRefreshing = true)
        val result = reducer.reduce(state, AccountDetailMutation.SetRefreshError("Refresh failed"))
        assertTrue(result.movements.isEmpty())
        assertFalse(result.isRefreshing)
        assertEquals("Refresh failed", result.errorMessage)
    }

    @Test
    fun `ClearError clears all error state`() {
        val state = initial.copy(
            errorMessage = "err", showErrorDialog = true,
            errorDialogConfig = ErrorDialogConfig(message = "err", buttonText = "OK")
        )
        val result = reducer.reduce(state, AccountDetailMutation.ClearError)
        assertNull(result.errorMessage)
        assertFalse(result.showErrorDialog)
        assertNull(result.errorDialogConfig)
    }

    @Test
    fun `ShowErrorDialog sets showErrorDialog and config`() {
        val config = ErrorDialogConfig(message = "Error", buttonText = "Reintentar")
        val result = reducer.reduce(initial, AccountDetailMutation.ShowErrorDialog(config))
        assertTrue(result.showErrorDialog)
        assertEquals(config, result.errorDialogConfig)
    }

    @Test
    fun `reducer is deterministic`() {
        val mutation = AccountDetailMutation.SetMovements(mockMovements)
        assertEquals(reducer.reduce(initial, mutation), reducer.reduce(initial, mutation))
    }
}
