package com.example.interbank.feature.auth.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginReducerTest {

    private lateinit var reducer: LoginReducer
    private val initial = LoginUiState()

    @Before
    fun setup() {
        reducer = LoginReducer()
    }

    @Test
    fun `SetLoading true sets isLoading true`() {
        val result = reducer.reduce(initial, LoginMutation.SetLoading(true))
        assertTrue(result.isLoading)
    }

    @Test
    fun `SetLoading false sets isLoading false`() {
        val state = initial.copy(isLoading = true)
        val result = reducer.reduce(state, LoginMutation.SetLoading(false))
        assertFalse(result.isLoading)
    }

    @Test
    fun `SetCredentials updates username and password`() {
        val result = reducer.reduce(initial, LoginMutation.SetCredentials("user", "pass"))
        assertEquals("user", result.username)
        assertEquals("pass", result.password)
    }

    @Test
    fun `SetCredentials clears errorMessage`() {
        val state = initial.copy(errorMessage = "Some error")
        val result = reducer.reduce(state, LoginMutation.SetCredentials("u", "p"))
        assertNull(result.errorMessage)
    }

    @Test
    fun `SetError sets errorMessage and sets isLoading false`() {
        val state = initial.copy(isLoading = true)
        val result = reducer.reduce(state, LoginMutation.SetError("Wrong creds"))
        assertEquals("Wrong creds", result.errorMessage)
        assertFalse(result.isLoading)
    }

    @Test
    fun `SetFieldError sets usernameError and passwordError`() {
        val result = reducer.reduce(
            initial,
            LoginMutation.SetFieldError("User required", "Pass required")
        )
        assertEquals("User required", result.usernameError)
        assertEquals("Pass required", result.passwordError)
    }

    @Test
    fun `SetFieldError can set null values`() {
        val state = initial.copy(usernameError = "err", passwordError = "err")
        val result = reducer.reduce(state, LoginMutation.SetFieldError(null, null))
        assertNull(result.usernameError)
        assertNull(result.passwordError)
    }

    @Test
    fun `ClearErrors clears all error fields`() {
        val state = initial.copy(
            errorMessage = "Error",
            usernameError = "User error",
            passwordError = "Pass error"
        )
        val result = reducer.reduce(state, LoginMutation.ClearErrors)
        assertNull(result.errorMessage)
        assertNull(result.usernameError)
        assertNull(result.passwordError)
    }

    @Test
    fun `reducer is deterministic - same inputs produce same output`() {
        val mutation = LoginMutation.SetCredentials("user", "pass")
        val result1 = reducer.reduce(initial, mutation)
        val result2 = reducer.reduce(initial, mutation)
        assertEquals(result1, result2)
    }
}
