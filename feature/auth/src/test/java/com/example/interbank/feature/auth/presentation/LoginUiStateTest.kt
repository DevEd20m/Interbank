package com.example.interbank.feature.auth.presentation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUiStateTest {

    // ---- isSubmitEnabled ----

    @Test
    fun `isSubmitEnabled is false when both fields are empty`() {
        val state = LoginUiState(username = "", password = "")
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled is false when only username is filled`() {
        val state = LoginUiState(username = "userTest1", password = "")
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled is false when only password is filled`() {
        val state = LoginUiState(username = "", password = "passTest1")
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled is true when both fields have content`() {
        val state = LoginUiState(username = "userTest1", password = "passTest1")
        assertTrue(state.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled returns false when username is cleared after both were filled`() {
        val filled = LoginUiState(username = "userTest1", password = "passTest1")
        assertTrue(filled.isSubmitEnabled)
        val cleared = filled.copy(username = "")
        assertFalse(cleared.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled returns false when password is cleared after both were filled`() {
        val filled = LoginUiState(username = "userTest1", password = "passTest1")
        assertTrue(filled.isSubmitEnabled)
        val cleared = filled.copy(password = "")
        assertFalse(cleared.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled is false when username is only whitespace`() {
        val state = LoginUiState(username = "   ", password = "passTest1")
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `isSubmitEnabled is false when password is only whitespace`() {
        val state = LoginUiState(username = "userTest1", password = "   ")
        assertFalse(state.isSubmitEnabled)
    }
}
