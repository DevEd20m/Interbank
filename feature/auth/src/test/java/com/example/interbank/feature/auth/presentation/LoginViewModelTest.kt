package com.example.interbank.feature.auth.presentation

import app.cash.turbine.test
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.core.testing.MainDispatcherRule
import com.example.interbank.feature.auth.domain.LoginUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var loginUseCase: LoginUseCase
    private lateinit var sessionManager: SessionManager
    private lateinit var reducer: LoginReducer
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        loginUseCase = mockk()
        sessionManager = mockk(relaxed = true)
        reducer = LoginReducer()
        viewModel = LoginViewModel(loginUseCase, sessionManager, reducer)
    }

    // ---- Submit: success ----

    @Test
    fun `Submit with valid credentials sets loading then emits NavigateToAccounts`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Success(Unit)
        viewModel.processIntent(LoginIntent.UpdateUsername("userTest1"))
        viewModel.processIntent(LoginIntent.UpdatePassword("passTest1"))

        viewModel.effect.test {
            viewModel.processIntent(LoginIntent.Submit)
            val effect = awaitItem()
            assertTrue(effect is LoginEffect.NavigateToAccounts)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Submit success calls sessionManager startSession`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Success(Unit)
        viewModel.processIntent(LoginIntent.UpdateUsername("userTest1"))
        viewModel.processIntent(LoginIntent.UpdatePassword("passTest1"))
        viewModel.processIntent(LoginIntent.Submit)

        verify { sessionManager.startSession() }
    }

    @Test
    fun `Submit success clears isLoading after navigation`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Success(Unit)
        viewModel.processIntent(LoginIntent.UpdateUsername("userTest1"))
        viewModel.processIntent(LoginIntent.UpdatePassword("passTest1"))
        viewModel.processIntent(LoginIntent.Submit)

        assertFalse(viewModel.uiState.value.isLoading)
    }

    // ---- Submit: failure ----

    @Test
    fun `Submit with invalid credentials sets errorMessage and clears loading`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns
            OperationResult.Error("Usuario y/o contraseña incorrectos")
        viewModel.processIntent(LoginIntent.UpdateUsername("wrong"))
        viewModel.processIntent(LoginIntent.UpdatePassword("creds"))
        viewModel.processIntent(LoginIntent.Submit)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Usuario y/o contraseña incorrectos", state.errorMessage)
    }

    @Test
    fun `Submit does NOT call sessionManager on failure`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Error("Error")
        viewModel.processIntent(LoginIntent.UpdateUsername("wrong"))
        viewModel.processIntent(LoginIntent.UpdatePassword("creds"))
        viewModel.processIntent(LoginIntent.Submit)

        coVerify(exactly = 0) { sessionManager.startSession() }
    }

    // ---- UpdateUsername character filtering ----

    @Test
    fun `UpdateUsername filters emojis`() = runTest {
        viewModel.processIntent(LoginIntent.UpdateUsername("user😀name"))
        assertEquals("username", viewModel.uiState.value.username)
    }

    @Test
    fun `UpdateUsername filters unsupported special characters`() = runTest {
        viewModel.processIntent(LoginIntent.UpdateUsername("user#name!"))
        assertEquals("username", viewModel.uiState.value.username)
    }

    @Test
    fun `UpdateUsername allows all valid chars`() = runTest {
        viewModel.processIntent(LoginIntent.UpdateUsername("User@test.1_&"))
        assertEquals("User@test.1_&", viewModel.uiState.value.username)
    }

    // ---- UpdatePassword character filtering ----

    @Test
    fun `UpdatePassword filters emojis`() = runTest {
        viewModel.processIntent(LoginIntent.UpdatePassword("pass🔑word"))
        assertEquals("password", viewModel.uiState.value.password)
    }

    @Test
    fun `UpdatePassword filters unsupported chars`() = runTest {
        viewModel.processIntent(LoginIntent.UpdatePassword("pass#123!"))
        assertEquals("pass123", viewModel.uiState.value.password)
    }

    // ---- UpdateUsername/Password clears error ----

    @Test
    fun `UpdateUsername clears existing errorMessage`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Error("Error")
        viewModel.processIntent(LoginIntent.UpdateUsername("u"))
        viewModel.processIntent(LoginIntent.UpdatePassword("p"))
        viewModel.processIntent(LoginIntent.Submit)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.processIntent(LoginIntent.UpdateUsername("newUser"))
        assertNull(viewModel.uiState.value.errorMessage)
    }

    // ---- ClearErrors ----

    @Test
    fun `ClearErrors clears errorMessage`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns OperationResult.Error("Error")
        viewModel.processIntent(LoginIntent.UpdateUsername("u"))
        viewModel.processIntent(LoginIntent.UpdatePassword("p"))
        viewModel.processIntent(LoginIntent.Submit)

        viewModel.processIntent(LoginIntent.ClearErrors)
        assertNull(viewModel.uiState.value.errorMessage)
    }
}
