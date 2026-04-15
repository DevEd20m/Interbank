## ADDED Requirements

### Requirement: Base MVI contracts are defined in core:common
The `core:common` module SHALL provide marker interfaces `UiState`, `UiIntent`, and `UiEffect` that all feature-specific MVI types extend.

#### Scenario: Feature defines typed MVI contracts
- **WHEN** a feature creates its MVI types
- **THEN** its Intent type SHALL implement `UiIntent`
- **THEN** its State type SHALL implement `UiState`
- **THEN** its Effect type SHALL implement `UiEffect`

### Requirement: Reducer is defined as a pure function contract
The `core:common` module SHALL define a `Reducer<STATE : UiState, MUTATION>` functional interface with a single function `fun reduce(currentState: STATE, mutation: MUTATION): STATE`. The Reducer takes state + mutation (the result of processing an intent), NOT state + intent. Each feature defines its own `Mutation` sealed type representing the possible state changes.

#### Scenario: Reducer produces new state from a mutation without side effects
- **WHEN** a `Reducer` is invoked with a current state and a mutation
- **THEN** it SHALL return a new state instance derived from the mutation
- **THEN** it SHALL NOT perform any I/O, coroutine launches, or side effects
- **THEN** the same state + mutation inputs SHALL always produce the same output (deterministic)

### Requirement: MviViewModel provides lifecycle-aware MVI hosting
The `core:common` module SHALL provide an abstract `MviViewModel<STATE : UiState, INTENT : UiIntent, EFFECT : UiEffect>` extending `androidx.lifecycle.ViewModel` that:
- Exposes `uiState: StateFlow<STATE>` for the current UI state
- Exposes `effect: SharedFlow<EFFECT>` for one-shot side effects
- Provides `fun processIntent(intent: INTENT)` as the single entry point for UI events
- Provides a protected `fun emitEffect(effect: EFFECT)` for subclasses to emit side effects
- Provides a protected `fun updateState(reducer: (STATE) -> STATE)` for subclasses to update state

#### Scenario: UI collects state and dispatches intents
- **WHEN** a Composable screen renders
- **THEN** it SHALL collect `uiState` as a Compose state
- **THEN** it SHALL dispatch user actions via `processIntent(intent)`
- **THEN** it SHALL NOT contain business logic

#### Scenario: ViewModel processes intents, produces mutations, and reduces state
- **WHEN** `processIntent` is called with an intent
- **THEN** the ViewModel SHALL process the intent (potentially calling use cases, performing async work)
- **THEN** it SHALL produce a mutation representing the result of that processing
- **THEN** it SHALL pass the mutation to the Reducer to compute the new state
- **THEN** it SHALL update `uiState` with the Reducer's output via `updateState`
- **THEN** it SHALL emit navigation/one-shot events via `emitEffect` when appropriate

### Requirement: Each feature ViewModel is independently testable
Every feature ViewModel SHALL be testable in isolation with mocked/faked use cases, without requiring Android framework classes.

#### Scenario: ViewModel test uses faked dependencies
- **WHEN** a ViewModel unit test is written
- **THEN** all use cases and repositories SHALL be replaceable by fakes or mocks
- **THEN** the test SHALL verify state transitions by collecting `uiState`
- **THEN** the test SHALL verify side effects by collecting `effect`
