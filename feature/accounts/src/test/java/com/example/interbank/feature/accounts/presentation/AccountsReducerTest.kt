package com.example.interbank.feature.accounts.presentation

import com.example.interbank.feature.accounts.domain.Account
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AccountsReducerTest {

    private lateinit var reducer: AccountsReducer

    private val initialState = AccountsUiState()
    private val mockAccounts = listOf(
        Account("ACC-001", "Cuenta Corriente", "1234567890", 5250.75, "PEN"),
        Account("ACC-004", "Cuenta Digital", "3333444455", -85.50, "PEN")
    )

    @Before
    fun setup() {
        reducer = AccountsReducer()
    }

    @Test
    fun `SetLoading true sets isLoading to true`() {
        val result = reducer.reduce(initialState, AccountsMutation.SetLoading(true))
        assertTrue(result.isLoading)
    }

    @Test
    fun `SetLoading false sets isLoading to false`() {
        val state = initialState.copy(isLoading = true)
        val result = reducer.reduce(state, AccountsMutation.SetLoading(false))
        assertFalse(result.isLoading)
    }

    @Test
    fun `SetRefreshing true sets isRefreshing to true`() {
        val result = reducer.reduce(initialState, AccountsMutation.SetRefreshing(true))
        assertTrue(result.isRefreshing)
    }

    @Test
    fun `SetRefreshing false sets isRefreshing to false`() {
        val state = initialState.copy(isRefreshing = true)
        val result = reducer.reduce(state, AccountsMutation.SetRefreshing(false))
        assertFalse(result.isRefreshing)
    }

    @Test
    fun `SetAccounts sets accounts and clears loading, refreshing, and error state`() {
        val state = initialState.copy(
            isLoading = true,
            isRefreshing = true,
            errorMessage = "Some error",
            showErrorDialog = true,
            errorDialogConfig = ErrorDialogConfig(message = "Error", buttonText = "OK")
        )

        val result = reducer.reduce(state, AccountsMutation.SetAccounts(mockAccounts))

        assertEquals(mockAccounts, result.accounts)
        assertFalse(result.isLoading)
        assertFalse(result.isRefreshing)
        assertNull(result.errorMessage)
        assertFalse(result.showErrorDialog)
        assertNull(result.errorDialogConfig)
    }

    @Test
    fun `SetInitialLoadError clears accounts, sets error message, clears loading`() {
        val state = initialState.copy(
            accounts = mockAccounts,
            isLoading = true
        )

        val result = reducer.reduce(state, AccountsMutation.SetInitialLoadError("Load failed"))

        assertTrue(result.accounts.isEmpty())
        assertFalse(result.isLoading)
        assertEquals("Load failed", result.errorMessage)
    }

    @Test
    fun `SetRefreshError clears accounts, sets error message, clears refreshing`() {
        val state = initialState.copy(
            accounts = mockAccounts,
            isRefreshing = true
        )

        val result = reducer.reduce(state, AccountsMutation.SetRefreshError("Refresh failed"))

        assertTrue(result.accounts.isEmpty())
        assertFalse(result.isRefreshing)
        assertEquals("Refresh failed", result.errorMessage)
    }

    @Test
    fun `ClearError clears errorMessage, showErrorDialog, and errorDialogConfig`() {
        val state = initialState.copy(
            errorMessage = "Error",
            showErrorDialog = true,
            errorDialogConfig = ErrorDialogConfig(message = "Error", buttonText = "OK")
        )

        val result = reducer.reduce(state, AccountsMutation.ClearError)

        assertNull(result.errorMessage)
        assertFalse(result.showErrorDialog)
        assertNull(result.errorDialogConfig)
    }

    @Test
    fun `ShowErrorDialog sets showErrorDialog true and stores config`() {
        val config = ErrorDialogConfig(message = "Ha ocurrido un error", buttonText = "Reintentar")

        val result = reducer.reduce(initialState, AccountsMutation.ShowErrorDialog(config))

        assertTrue(result.showErrorDialog)
        assertEquals(config, result.errorDialogConfig)
    }

    @Test
    fun `reducer is deterministic - same inputs always produce same output`() {
        val config = ErrorDialogConfig(message = "Error", buttonText = "OK")
        val mutation = AccountsMutation.ShowErrorDialog(config)

        val result1 = reducer.reduce(initialState, mutation)
        val result2 = reducer.reduce(initialState, mutation)

        assertEquals(result1, result2)
    }
}
