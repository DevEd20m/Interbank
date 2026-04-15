package com.example.interbank.core.common.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Base ViewModel implementing the MVI pattern.
 *
 * Serves as the lifecycle-aware host for:
 * - [uiState]: observable UI state as StateFlow
 * - [effect]: one-shot side effects (navigation, snackbars, etc.)
 * - [processIntent]: single entry point for UI events
 *
 * Flow:
 * UI dispatches Intent → ViewModel.processIntent() → calls use cases / async work
 * → produces Mutation → Reducer.reduce(state, mutation) → new UiState → UI renders
 *
 * Subclasses implement [handleIntent] to define how each intent is processed.
 *
 * @param STATE The UiState type for this feature.
 * @param INTENT The UiIntent type representing user actions.
 * @param EFFECT The UiEffect type for one-shot side effects.
 */
abstract class MviViewModel<STATE : UiState, INTENT : UiIntent, EFFECT : UiEffect>(
    initialState: STATE
) : ViewModel() {

    private val _uiState: MutableStateFlow<STATE> = MutableStateFlow(initialState)
    val uiState: StateFlow<STATE> = _uiState.asStateFlow()

    private val _effect: Channel<EFFECT> = Channel(Channel.BUFFERED)
    val effect: Flow<EFFECT> = _effect.receiveAsFlow()

    /**
     * Single entry point for the UI to dispatch user actions.
     */
    fun processIntent(intent: INTENT) {
        viewModelScope.launch {
            handleIntent(intent)
        }
    }

    /**
     * Subclasses implement this to handle each intent.
     * Typically calls use cases, performs async work, and then calls
     * [updateState] with a reducer lambda or [emitEffect] for side effects.
     */
    protected abstract suspend fun handleIntent(intent: INTENT)

    /**
     * Updates the current UI state using a reducer function.
     * The reducer receives the current state and returns a new state.
     */
    protected fun updateState(reducer: (STATE) -> STATE) {
        _uiState.value = reducer(_uiState.value)
    }

    /**
     * Emits a one-shot side effect to the UI (navigation, snackbar, etc.).
     */
    protected suspend fun emitEffect(effect: EFFECT) {
        _effect.send(effect)
    }
}
