package com.example.interbank.feature.accounts.presentation

import app.cash.turbine.test
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.core.testing.MainDispatcherRule
import com.example.interbank.feature.accounts.domain.Account
import com.example.interbank.feature.accounts.domain.GetAccountsUseCase
import com.example.interbank.feature.accounts.domain.RefreshAccountsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getAccountsUseCase: GetAccountsUseCase
    private lateinit var refreshAccountsUseCase: RefreshAccountsUseCase
    private lateinit var sessionManager: SessionManager
    private lateinit var reducer: AccountsReducer
    private lateinit var viewModel: AccountsViewModel

    private val mockAccounts = listOf(
        Account("ACC-001", "Cuenta Corriente", "1234567890", 5250.75, "PEN"),
        Account("ACC-002", "Cuenta de Ahorros", "9876543210", 120.00, "PEN"),
        Account("ACC-003", "Cuenta Empresarial", "5555000111", 0.00, "USD"),
        Account("ACC-004", "Cuenta Digital", "3333444455", -85.50, "PEN"),
        Account("ACC-005", "Cuenta Sueldo", "1111222233", 2800.00, "PEN")
    )

    @Before
    fun setup() {
        getAccountsUseCase = mockk()
        refreshAccountsUseCase = mockk()
        sessionManager = mockk(relaxed = true)
        reducer = AccountsReducer()
        viewModel = AccountsViewModel(getAccountsUseCase, refreshAccountsUseCase, sessionManager, reducer)
    }

    // ---- Session validation ----

    @Test
    fun `validateSession - valid session records activity and dispatches LoadAccounts`() = runTest {
        every { sessionManager.isSessionValid() } returns true
        coEvery { getAccountsUseCase() } returns OperationResult.Success(mockAccounts)

        viewModel.validateSession()

        verify { sessionManager.recordActivity() }
        assertEquals(mockAccounts, viewModel.uiState.value.accounts)
    }

    @Test
    fun `validateSession - expired session emits NavigateToLogin effect`() = runTest {
        every { sessionManager.isSessionValid() } returns false

        viewModel.effect.test {
            viewModel.validateSession()
            val effect = awaitItem()
            assertTrue(effect is AccountsEffect.NavigateToLogin)
            assertEquals("Tu sesión ha expirado", (effect as AccountsEffect.NavigateToLogin).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `validateSession - expired session does NOT call recordActivity`() = runTest {
        every { sessionManager.isSessionValid() } returns false

        viewModel.validateSession()

        verify(exactly = 0) { sessionManager.recordActivity() }
    }

    // ---- LoadAccounts ----

    @Test
    fun `LoadAccounts success sets accounts in state`() = runTest {
        coEvery { getAccountsUseCase() } returns OperationResult.Success(mockAccounts)

        viewModel.processIntent(AccountsIntent.LoadAccounts)

        assertEquals(mockAccounts, viewModel.uiState.value.accounts)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `LoadAccounts failure shows initial load error dialog config`() = runTest {
        coEvery { getAccountsUseCase() } returns OperationResult.Error("Error de red")

        viewModel.processIntent(AccountsIntent.LoadAccounts)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.showErrorDialog)
        assertEquals("Ha ocurrido un error, vuelve a intentarlo.", state.errorDialogConfig?.message)
        assertEquals("Reintentar", state.errorDialogConfig?.buttonText)
        assertTrue(state.accounts.isEmpty())
    }

    // ---- RefreshAccounts ----

    @Test
    fun `RefreshAccounts success updates account list`() = runTest {
        coEvery { refreshAccountsUseCase() } returns OperationResult.Success(mockAccounts)

        viewModel.processIntent(AccountsIntent.RefreshAccounts)

        assertEquals(mockAccounts, viewModel.uiState.value.accounts)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `RefreshAccounts failure shows refresh error dialog config`() = runTest {
        coEvery { refreshAccountsUseCase() } returns OperationResult.Error("Timeout")

        viewModel.processIntent(AccountsIntent.RefreshAccounts)

        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertTrue(state.showErrorDialog)
        assertEquals("Vuelve a intentarlo", state.errorDialogConfig?.message)
        assertEquals("Aceptar", state.errorDialogConfig?.buttonText)
    }

    @Test
    fun `RefreshAccounts is ignored while isLoading is true`() = runTest {
        // Put ViewModel in loading state by using a suspended use case
        coEvery { getAccountsUseCase() } coAnswers {
            kotlinx.coroutines.delay(10_000)
            OperationResult.Success(mockAccounts)
        }
        coEvery { refreshAccountsUseCase() } returns OperationResult.Success(mockAccounts)

        viewModel.processIntent(AccountsIntent.LoadAccounts)
        viewModel.processIntent(AccountsIntent.RefreshAccounts)

        coVerify(exactly = 0) { refreshAccountsUseCase() }
    }

    // ---- SelectAccount ----

    @Test
    fun `SelectAccount emits NavigateToDetail effect with correct account`() = runTest {
        val account = mockAccounts.first()

        viewModel.effect.test {
            viewModel.processIntent(AccountsIntent.SelectAccount(account))
            val effect = awaitItem()
            assertTrue(effect is AccountsEffect.NavigateToDetail)
            assertEquals(account, (effect as AccountsEffect.NavigateToDetail).account)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ---- RetryLoad ----

    @Test
    fun `RetryLoad clears error dialog and re-dispatches LoadAccounts`() = runTest {
        // First load fails
        coEvery { getAccountsUseCase() } returns OperationResult.Error("Error")
        viewModel.processIntent(AccountsIntent.LoadAccounts)
        assertTrue(viewModel.uiState.value.showErrorDialog)

        // Second load succeeds after retry
        coEvery { getAccountsUseCase() } returns OperationResult.Success(mockAccounts)
        viewModel.processIntent(AccountsIntent.RetryLoad)

        assertFalse(viewModel.uiState.value.showErrorDialog)
        assertEquals(mockAccounts, viewModel.uiState.value.accounts)
        coVerify(exactly = 2) { getAccountsUseCase() }
    }

    // ---- DismissError ----

    @Test
    fun `DismissError clears error dialog state`() = runTest {
        coEvery { getAccountsUseCase() } returns OperationResult.Error("Error")
        viewModel.processIntent(AccountsIntent.LoadAccounts)
        assertTrue(viewModel.uiState.value.showErrorDialog)

        viewModel.processIntent(AccountsIntent.DismissError)

        assertFalse(viewModel.uiState.value.showErrorDialog)
        assertNull(viewModel.uiState.value.errorDialogConfig)
    }
}
