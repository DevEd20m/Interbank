package com.example.interbank.feature.auth.domain

import com.example.interbank.core.common.result.OperationResult
import com.example.interbank.feature.auth.data.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var useCase: LoginUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = LoginUseCase(repository)
    }

    // ---- Empty field validation ----

    @Test
    fun `returns Error when username is blank`() = runTest {
        val result = useCase("", "passTest1")
        assertTrue(result is OperationResult.Error)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `returns Error when password is blank`() = runTest {
        val result = useCase("userTest1", "")
        assertTrue(result is OperationResult.Error)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `returns Error when both fields are blank`() = runTest {
        val result = useCase("", "")
        assertTrue(result is OperationResult.Error)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `returns Error when username is only whitespace`() = runTest {
        val result = useCase("   ", "passTest1")
        assertTrue(result is OperationResult.Error)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    // ---- Delegation to repository ----

    @Test
    fun `delegates to repository when both fields are non-blank`() = runTest {
        coEvery { repository.login("userTest1", "passTest1") } returns OperationResult.Success(Unit)
        useCase("userTest1", "passTest1")
        coVerify(exactly = 1) { repository.login("userTest1", "passTest1") }
    }

    @Test
    fun `propagates Success result from repository`() = runTest {
        coEvery { repository.login(any(), any()) } returns OperationResult.Success(Unit)
        val result = useCase("userTest1", "passTest1")
        assertTrue(result is OperationResult.Success)
    }

    @Test
    fun `propagates Error result from repository`() = runTest {
        coEvery { repository.login(any(), any()) } returns
            OperationResult.Error("Usuario y/o contraseña incorrectos")
        val result = useCase("wrong", "creds")
        assertTrue(result is OperationResult.Error)
        assertEquals("Usuario y/o contraseña incorrectos", (result as OperationResult.Error).message)
    }
}
