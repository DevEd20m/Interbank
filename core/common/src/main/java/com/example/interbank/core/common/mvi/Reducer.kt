package com.example.interbank.core.common.mvi

/**
 * Pure function contract for reducing state given a mutation.
 *
 * The Reducer takes the current state and a mutation (the result of processing an intent)
 * and produces a new state. Reducers are purely synchronous and deterministic:
 * - No I/O
 * - No coroutine launches
 * - No side effects
 * - Same inputs always produce the same output
 *
 * @param STATE The UiState type for this feature.
 * @param MUTATION The mutation type representing state change triggers.
 */
fun interface Reducer<STATE : UiState, MUTATION> {
    fun reduce(currentState: STATE, mutation: MUTATION): STATE
}
