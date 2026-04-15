## 1. Data Layer (feature:auth/data)

- [x] 1.1 Create `AuthDataSource` interface with `suspend fun login(username: String, password: String): OperationResult<Unit>`
- [x] 1.2 Create `FakeAuthDataSource` implementing `AuthDataSource` — `delay(3000)`, validate against 3 hardcoded credential pairs, return `OperationResult.Success(Unit)` or `OperationResult.Error("Usuario y/o contraseña incorrectos")`
- [x] 1.3 Create `AuthRepository` with constructor-injected `AuthDataSource`, exposing `suspend fun login(username: String, password: String): OperationResult<Unit>` that delegates to data source
- [x] 1.4 Create `AuthDataModule` Hilt module binding `AuthDataSource` to `FakeAuthDataSource`

## 2. Domain Layer (feature:auth/domain)

- [x] 2.1 Create `LoginUseCase` with constructor-injected `AuthRepository` and `suspend operator fun invoke(username: String, password: String): OperationResult<Unit>`
- [x] 2.2 Implement non-empty validation in `LoginUseCase` — return `OperationResult.Error` if username or password is blank, without calling repository

## 3. MVI Contracts (feature:auth/presentation)

- [x] 3.1 Create `LoginIntent` sealed interface: `UpdateUsername(value: String)`, `UpdatePassword(value: String)`, `Submit`, `ClearErrors`
- [x] 3.2 Create `LoginUiState` data class: `username`, `password`, `isLoading`, `errorMessage`, `usernameError`, `passwordError` — all with sensible defaults — plus derived property `val isSubmitEnabled: Boolean = username.isNotBlank() && password.isNotBlank()`
- [x] 3.3 Create `LoginEffect` sealed interface: `NavigateToAccounts`
- [x] 3.4 Create `LoginMutation` sealed interface: `SetLoading(isLoading: Boolean)`, `SetCredentials(username, password)`, `SetError(message)`, `SetFieldError(usernameError, passwordError)`, `ClearErrors`
- [x] 3.5 Create `LoginReducer` implementing `Reducer<LoginUiState, LoginMutation>` with pure state transitions for each mutation

## 4. ViewModel (feature:auth/presentation)

- [x] 4.1 Create `LoginViewModel` extending `MviViewModel<LoginUiState, LoginIntent, LoginEffect>` with `@HiltViewModel` — inject `LoginUseCase`, `SessionManager`, and `LoginReducer`
- [x] 4.2 Implement `handleIntent` for `UpdateUsername` — apply character filtering regex `[a-zA-Z0-9@._&]`, update state via `LoginMutation.SetCredentials`
- [x] 4.3 Implement `handleIntent` for `UpdatePassword` — apply same character filtering, update state via `LoginMutation.SetCredentials`
- [x] 4.4 Implement `handleIntent` for `Submit` — set loading, call `LoginUseCase`, on success call `sessionManager.startSession()` and emit `LoginEffect.NavigateToAccounts`, on error set error message via mutation

## 5. Login Screen Composable (feature:auth/presentation)

- [x] 5.1 Create `LoginScreen` composable receiving `viewModel: LoginViewModel` via `hiltViewModel()`, collecting `uiState` and `effect`
- [x] 5.2 Implement username `InterbankTextField` bound to `uiState.username`, dispatching `LoginIntent.UpdateUsername` on change
- [x] 5.3 Implement password `InterbankTextField` with `PasswordVisualTransformation`, bound to `uiState.password`, dispatching `LoginIntent.UpdatePassword` on change
- [x] 5.4 Implement `InterbankButton` dispatching `LoginIntent.Submit` on click, with `enabled = uiState.isSubmitEnabled && !uiState.isLoading` (reactive: disabled until both fields are non-empty, and during loading)
- [x] 5.5 Implement `FullScreenLoader` controlled by `uiState.isLoading`
- [x] 5.6 Implement error display: show `ErrorDialog` or inline message when `uiState.errorMessage` is non-null
- [x] 5.7 Collect `LoginEffect.NavigateToAccounts` and navigate via `navController`, removing Login from back stack

## 6. App Wiring

- [x] 6.1 Replace `PlaceholderScreen("Login")` in `MainActivity`'s NavHost with actual `LoginScreen` composable, passing navigation callback

## 7. Unit Tests

- [x] 7.1 Write unit tests for `FakeAuthDataSource` — all 3 valid pairs succeed, invalid fails, correct error message, delay is executed
- [x] 7.2 Write unit tests for `LoginUseCase` — empty username error, empty password error, valid credentials forwarded to repository, repository error propagated
- [x] 7.3 Write unit tests for `LoginReducer` — each mutation produces correct state transition, reducer is deterministic
- [x] 7.4 Write unit tests for `LoginViewModel` — submit with valid creds emits loading+success+effect, submit with invalid creds emits loading+error, update username/password filters characters and updates state, session starts on success
- [x] 7.5 Write unit tests for character filtering logic — allowed chars pass, emojis dropped, unsupported special chars dropped
- [x] 7.6 Write unit tests for `LoginUiState.isSubmitEnabled` — false when both empty, false when only username filled, false when only password filled, true when both non-empty, returns to false when a field is cleared

## 8. Verification

- [x] 8.1 Run `./gradlew :feature:auth:testDebugUnitTest` to verify all tests pass
- [x] 8.2 Run `./gradlew build` to verify full project compiles
