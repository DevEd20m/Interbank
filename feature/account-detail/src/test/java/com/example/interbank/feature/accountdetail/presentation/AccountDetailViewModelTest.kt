package com.example.interbank.feature.accountdetail.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.core.common.session.SessionManager
import com.example.interbank.core.testing.MainDispatcherRule
import com.example.interbank.feature.accountdetail.domain.GetMovementsUseCase
import com.example.interbank.feature.accountdetail.domain.Movement
import com.example.interbank.feature.accountdetail.domain.RefreshMovementsUseCase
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
class AccountDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getMovementsUseCase: GetMovementsUseCase
    private lateinit var refreshMovementsUseCase: RefreshMovementsUseCase
    private lateinit var sessionManager: SessionManager
    private lateinit var reducer: AccountDetailReducer
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: AccountDetailViewModel

    private val mockMovements = listOf(
        Movement("MOV-001", "Transferencia recibida", "25 Nov 2021", 6.10),
        Movement("MOV-002", "Plin", "25 Nov 2021", -10.00),
        Movement("MOV-003", "Yape", "24 Nov 2021", 150.00),
        Movement("MOV-004", "Retiro en cajero", "23 Nov 2021", -200.00),
        Movement("MOV-005", "Depósito en cuenta", "22 Nov 2021", 500.00),
        Movement("MOV-006", "Pago de servicio", "21 Nov 2021", -85.50)
    )

    @Before
    fun setup() {
        getMovementsUseCase = mockk()
        refreshMovementsUseCase = mockk()
        sessionManager = mockk(relaxed = true)
        reducer = AccountDetailReducer()
        savedStateHandle = SavedStateHandle(
            mapOf(
                "accountId" to "ACC-001",
                "accountName" to "Cuenta Corriente",
                "accountNumber" to "1234567890",
                "balance" to 5250.75
            )
        )
        viewModel = AccountDetailViewModel(
            savedStateHandle, getMovementsUseCase,
            refreshMovementsUseCase, sessionManager, reducer
        )
    }

    // ---- SavedStateHandle extraction ----

    @Test
    fun `account fields extracted from SavedStateHandle correctly`() {
        assertEquals("ACC-001", viewModel.accountId)
        assertEquals("Cuenta Corriente", viewModel.accountName)
        assertEquals("1234567890", viewModel.accountNumber)
        assertEquals(5250.75, viewModel.balance, 0.001)
    }

    // ---- Session validation ----

    @Test
    fun `validateSession - valid session records activity and loads movements`() = runTest {
        every { sessionManager.isSessionValid() } returns true
        coEvery { getMovementsUseCase(any()) } returns OperationResult.Success(mockMovements)

        viewModel.validateSession()

        verify { sessionManager.recordActivity() }
        assertEquals(mockMovements, viewModel.uiState.value.movements)
    }

    @Test
    fun `validateSession - expired session emits NavigateToLogin`() = runTest {
        every { sessionManager.isSessionValid() } returns false

        viewModel.effect.test {
            viewModel.validateSession()
            val effect = awaitItem()
            assertTrue(effect is AccountDetailEffect.NavigateToLogin)
            assertEquals("Tu sesión ha expirado", (effect as AccountDetailEffect.NavigateToLogin).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `validateSession - expired session does NOT call recordActivity`() = runTest {
        every { sessionManager.isSessionValid() } returns false
        viewModel.validateSession()
        verify(exactly = 0) { sessionManager.recordActivity() }
    }

    // ---- LoadMovements ----

    @Test
    fun `LoadMovements success sets movements and clears loading`() = runTest {
        coEvery { getMovementsUseCase(any()) } returns OperationResult.Success(mockMovements)
        viewModel.processIntent(AccountDetailIntent.LoadMovements)
        assertEquals(mockMovements, viewModel.uiState.value.movements)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `LoadMovements failure shows Reintentar error dialog`() = runTest {
        coEvery { getMovementsUseCase(any()) } returns OperationResult.Error("Network error")
        viewModel.processIntent(AccountDetailIntent.LoadMovements)
        val state = viewModel.uiState.value
        assertTrue(state.showErrorDialog)
        assertEquals("Ha ocurrido un error, vuelve a intentarlo.", state.errorDialogConfig?.message)
        assertEquals("Reintentar", state.errorDialogConfig?.buttonText)
    }

    // ---- RefreshMovements ----

    @Test
    fun `RefreshMovements success updates movements list`() = runTest {
        coEvery { refreshMovementsUseCase(any()) } returns OperationResult.Success(mockMovements)
        viewModel.processIntent(AccountDetailIntent.RefreshMovements)
        assertEquals(mockMovements, viewModel.uiState.value.movements)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `RefreshMovements failure shows Aceptar error dialog`() = runTest {
        coEvery { refreshMovementsUseCase(any()) } returns OperationResult.Error("Timeout")
        viewModel.processIntent(AccountDetailIntent.RefreshMovements)
        val state = viewModel.uiState.value
        assertTrue(state.showErrorDialog)
        assertEquals("Vuelve a intentarlo", state.errorDialogConfig?.message)
        assertEquals("Aceptar", state.errorDialogConfig?.buttonText)
    }

    @Test
    fun `RefreshMovements ignored while isLoading`() = runTest {
        coEvery { getMovementsUseCase(any()) } coAnswers {
            kotlinx.coroutines.delay(10_000)
            OperationResult.Success(mockMovements)
        }
        coEvery { refreshMovementsUseCase(any()) } returns OperationResult.Success(mockMovements)
        viewModel.processIntent(AccountDetailIntent.LoadMovements)
        viewModel.processIntent(AccountDetailIntent.RefreshMovements)
        coVerify(exactly = 0) { refreshMovementsUseCase(any()) }
    }

    // ---- RetryLoad ----

    @Test
    fun `RetryLoad clears error and re-dispatches LoadMovements`() = runTest {
        coEvery { getMovementsUseCase(any()) } returns OperationResult.Error("Error")
        viewModel.processIntent(AccountDetailIntent.LoadMovements)
        assertTrue(viewModel.uiState.value.showErrorDialog)

        coEvery { getMovementsUseCase(any()) } returns OperationResult.Success(mockMovements)
        viewModel.processIntent(AccountDetailIntent.RetryLoad)

        assertFalse(viewModel.uiState.value.showErrorDialog)
        assertEquals(mockMovements, viewModel.uiState.value.movements)
        coVerify(exactly = 2) { getMovementsUseCase(any()) }
    }

    // ---- DismissError ----

    @Test
    fun `DismissError clears error dialog state`() = runTest {
        coEvery { getMovementsUseCase(any()) } returns OperationResult.Error("Error")
        viewModel.processIntent(AccountDetailIntent.LoadMovements)
        assertTrue(viewModel.uiState.value.showErrorDialog)

        viewModel.processIntent(AccountDetailIntent.DismissError)
        assertFalse(viewModel.uiState.value.showErrorDialog)
        assertNull(viewModel.uiState.value.errorDialogConfig)
    }

    // ---- ShareAccountInfo ----

    @Test
    fun `ShareAccountInfo emits ShareText effect with all account fields`() = runTest {
        viewModel.effect.test {
            viewModel.processIntent(AccountDetailIntent.ShareAccountInfo)
            val effect = awaitItem()
            assertTrue(effect is AccountDetailEffect.ShareText)
            val text = (effect as AccountDetailEffect.ShareText).text
            assertTrue(text.contains("Cuenta Corriente"))
            assertTrue(text.contains("1234567890"))
            assertTrue(text.contains("5250"))
            cancelAndIgnoreRemainingEvents()
        }
    }
}
