package com.example.interbank.core.common.mvi

import app.cash.turbine.test
import com.example.interbank.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Tests for the [MviViewModel] base class using a small fake concrete implementation.
 * Verifies state emission, effect emission, intent processing, and reducer application.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // ---- Fake MVI types ----

    data class FakeState(val counter: Int = 0, val label: String = "") : UiState

    sealed interface FakeIntent : UiIntent {
        data class Increment(val amount: Int) : FakeIntent
        data class SetLabel(val label: String) : FakeIntent
        data object TriggerEffect : FakeIntent
    }

    sealed interface FakeEffect : UiEffect {
        data object ShowToast : FakeEffect
    }

    sealed interface FakeMutation {
        data class CounterChanged(val newCount: Int) : FakeMutation
        data class LabelChanged(val newLabel: String) : FakeMutation
    }

    // ---- Fake Reducer ----

    class FakeReducer : Reducer<FakeState, FakeMutation> {
        override fun reduce(currentState: FakeState, mutation: FakeMutation): FakeState {
            return when (mutation) {
                is FakeMutation.CounterChanged -> currentState.copy(counter = mutation.newCount)
                is FakeMutation.LabelChanged -> currentState.copy(label = mutation.newLabel)
            }
        }
    }

    // ---- Fake ViewModel ----

    class FakeViewModel : MviViewModel<FakeState, FakeIntent, FakeEffect>(
        initialState = FakeState()
    ) {
        val reducer = FakeReducer()

        override suspend fun handleIntent(intent: FakeIntent) {
            when (intent) {
                is FakeIntent.Increment -> {
                    val newCount = uiState.value.counter + intent.amount
                    val mutation = FakeMutation.CounterChanged(newCount)
                    updateState { reducer.reduce(it, mutation) }
                }
                is FakeIntent.SetLabel -> {
                    val mutation = FakeMutation.LabelChanged(intent.label)
                    updateState { reducer.reduce(it, mutation) }
                }
                is FakeIntent.TriggerEffect -> {
                    emitEffect(FakeEffect.ShowToast)
                }
            }
        }
    }

    // ---- Tests ----

    @Test
    fun `initial state is emitted correctly`() = runTest {
        val viewModel = FakeViewModel()
        assertEquals(FakeState(counter = 0, label = ""), viewModel.uiState.value)
    }

    @Test
    fun `processIntent updates state via reducer`() = runTest {
        val viewModel = FakeViewModel()

        viewModel.processIntent(FakeIntent.Increment(5))

        // State should be updated immediately (UnconfinedTestDispatcher)
        assertEquals(5, viewModel.uiState.value.counter)
    }

    @Test
    fun `multiple intents produce correct state sequence`() = runTest {
        val viewModel = FakeViewModel()

        viewModel.uiState.test {
            assertEquals(FakeState(counter = 0, label = ""), awaitItem()) // initial

            viewModel.processIntent(FakeIntent.Increment(3))
            assertEquals(FakeState(counter = 3, label = ""), awaitItem())

            viewModel.processIntent(FakeIntent.SetLabel("hello"))
            assertEquals(FakeState(counter = 3, label = "hello"), awaitItem())

            viewModel.processIntent(FakeIntent.Increment(2))
            assertEquals(FakeState(counter = 5, label = "hello"), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emitEffect sends one-shot effect`() = runTest {
        val viewModel = FakeViewModel()

        viewModel.effect.test {
            viewModel.processIntent(FakeIntent.TriggerEffect)
            assertEquals(FakeEffect.ShowToast, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `reducer is pure - same inputs produce same output`() {
        val reducer = FakeReducer()
        val state = FakeState(counter = 10, label = "test")
        val mutation = FakeMutation.CounterChanged(20)

        val result1 = reducer.reduce(state, mutation)
        val result2 = reducer.reduce(state, mutation)

        assertEquals(result1, result2)
        assertEquals(FakeState(counter = 20, label = "test"), result1)
    }
}
