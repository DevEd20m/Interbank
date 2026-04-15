package com.example.interbank.feature.auth.data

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
class FakeAuthDataSourceTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataSource: FakeAuthDataSource

    @Before
    fun setup() {
        dataSource = FakeAuthDataSource()
    }

    // ---- Valid credential pairs ----

    @Test
    fun `login succeeds with first valid pair - userTest1 passTest1`() = runTest {
        val result = dataSource.login("userTest1", "passTest1")
        assertTrue(result is OperationResult.Success)
    }

    @Test
    fun `login succeeds with second valid pair - User@test TestPass_`() = runTest {
        val result = dataSource.login("User@test", "TestPass_")
        assertTrue(result is OperationResult.Success)
    }

    @Test
    fun `login succeeds with third valid pair - user123& 123456`() = runTest {
        val result = dataSource.login("user123&", "123456")
        assertTrue(result is OperationResult.Success)
    }

    // ---- Invalid credentials ----

    @Test
    fun `login fails with wrong username`() = runTest {
        val result = dataSource.login("wrongUser", "passTest1")
        assertTrue(result is OperationResult.Error)
    }

    @Test
    fun `login fails with wrong password`() = runTest {
        val result = dataSource.login("userTest1", "wrongPass")
        assertTrue(result is OperationResult.Error)
    }

    @Test
    fun `login fails with empty credentials`() = runTest {
        val result = dataSource.login("", "")
        assertTrue(result is OperationResult.Error)
    }

    @Test
    fun `login failure returns correct spanish error message`() = runTest {
        val result = dataSource.login("bad", "creds") as OperationResult.Error
        assertEquals("Usuario y/o contraseña incorrectos", result.message)
    }

    // ---- Credential case sensitivity ----

    @Test
    fun `login fails when username case is wrong`() = runTest {
        val result = dataSource.login("USERTEST1", "passTest1")
        assertTrue(result is OperationResult.Error)
    }

    @Test
    fun `login fails when password case is wrong`() = runTest {
        val result = dataSource.login("userTest1", "PASSTEST1")
        assertTrue(result is OperationResult.Error)
    }
}
