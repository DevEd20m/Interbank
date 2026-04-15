## Context

The multi-module scaffold is fully set up with 9 Gradle modules, MVI base classes, session management, design system, navigation routes, and shared UI components. The `feature:auth` module currently has empty `presentation/`, `domain/`, `data/` packages. All core infrastructure (`MviViewModel`, `OperationResult`, `SessionManager`, `InterbankTheme`, `FullScreenLoader`, `ErrorDialog`, `InterbankButton`, `InterbankTextField`, `Route`) is ready for consumption.

The login screen is the app's sole entry point — the only way to reach Accounts and Account Detail.

**Challenge constraints**:
- Inputs must reject emojis/unsupported special characters
- Mock `iniciarSesion` service with 3-second simulated delay
- 3 valid credential pairs (userTest1/passTest1, User@test/TestPass_, user123&/123456)
- On success: navigate to Accounts
- On error: show "Usuario y/o contraseña incorrectos"
- Session initialized on login success (2-minute timestamp-based, no timer)

## Goals / Non-Goals

**Goals:**
- Implement Login screen composable with username + password fields using design system components
- Create MVI contracts: `LoginIntent`, `LoginUiState`, `LoginEffect`, `LoginMutation`, `LoginReducer`
- Create `LoginViewModel` extending `MviViewModel` as lifecycle-aware host
- Create `LoginUseCase` in domain layer orchestrating authentication
- Create `AuthRepository` and `FakeAuthDataSource` in data layer with mock credential validation
- Input validation: regex-based filter rejecting emojis and control characters
- Wire FullScreenLoader (3-second delay), ErrorDialog, and navigation to Accounts
- Start session via `SessionManager.startSession()` on login success
- Provide all dependencies via Hilt modules
- Achieve ≥80% test coverage on domain and presentation logic

**Non-Goals:**
- Real API integration (Retrofit/Ktor) — only mock data sources
- Biometric/SSO authentication
- Remember me / saved credentials
- Password visibility toggle beyond standard material conventions

## Decisions

### D1: MVI contracts for Login

**Decision**: Define the following:
- `LoginIntent`: sealed interface with `UpdateUsername(value)`, `UpdatePassword(value)`, `Submit`
- `LoginUiState`: data class with `username: String`, `password: String`, `isLoading: Boolean`, `errorMessage: String?`, `usernameError: String?`, `passwordError: String?`, and a derived property `isSubmitEnabled: Boolean = username.isNotBlank() && password.isNotBlank()`
- `LoginEffect`: sealed interface with `NavigateToAccounts`
- `LoginMutation`: sealed interface with `SetLoading`, `SetCredentials(username, password)`, `SetError(message)`, `SetFieldError(usernameError, passwordError)`, `ClearErrors`
- `LoginReducer`: pure function reducing `LoginUiState + LoginMutation → LoginUiState`

The `isSubmitEnabled` property is derived directly from state — no additional mutation needed. The composable binds `enabled = uiState.isSubmitEnabled` to the button. This keeps the enabling logic centralized in the state contract, not scattered across the UI or ViewModel.

**Rationale**: Intents are user actions only. Mutations are the result of processing those intents (after use case calls). Reducer is deterministic and testable. Deriving `isSubmitEnabled` from state means the button always reflects the true form validity without extra logic in the composable.

### D2: Input validation — dual-layer

**Decision**: Two validation layers:
1. **Character filtering** (presentation layer): Regex filter applied via `VisualTransformation` or `onValueChange` guard that rejects emojis and unsupported characters. Allowed: `[a-zA-Z0-9@._&]`. Applied as the user types — invalid chars are silently dropped.
2. **Credential validation** (domain layer): `LoginUseCase` checks non-empty fields before calling repository.

**Alternatives considered**:
- **Only validate on submit**: Allows invalid chars to appear in the field, poor UX
- **Show error per keystroke**: Noisy, distracting

**Rationale**: Silent character filtering provides the cleanest UX. Domain validation ensures empty fields are caught before the mock service call.

### D3: Auth data layer — FakeAuthDataSource behind AuthRepository

**Decision**:
- `AuthDataSource` interface in `data/` with `suspend fun login(username: String, password: String): OperationResult<Unit>`
- `FakeAuthDataSource` implementation: applies `delay(3000)` then checks against the 3 hardcoded credential pairs. Returns `Success(Unit)` or `Error("Usuario y/o contraseña incorrectos")`.
- `AuthRepository` wraps the data source — single method `login(username, password)`. In this challenge it's a thin pass-through, but maintains Clean Architecture for interview readability.

**Rationale**: Repository pattern is required by engineering guidelines even when it's a thin wrapper. The interface makes swapping to a real API trivial.

### D4: LoginUseCase — orchestration in domain layer

**Decision**: `LoginUseCase(authRepository)` single `suspend operator fun invoke(username, password): OperationResult<Unit>`:
1. Validates non-empty username and password
2. Calls `authRepository.login(username, password)`
3. Returns the `OperationResult`

**Rationale**: Keeps business rules (validation) outside the ViewModel and composable. The ViewModel's `handleIntent` calls the use case and maps the result to mutations/effects.

### D5: Session initialization on login success

**Decision**: `LoginViewModel` receives `SessionManager` via constructor injection. On `LoginUseCase` returning `Success`:
1. Call `sessionManager.startSession()`
2. Emit `LoginEffect.NavigateToAccounts`

**Rationale**: Session starts exactly once on successful login. The ViewModel is the right place since it has access to both use case result and session manager.

### D6: Wiring in MainActivity — replace placeholder

**Decision**: Replace the `PlaceholderScreen("Login")` composable in `MainActivity`'s NavHost with the actual `LoginScreen` composable from `feature:auth`. Import and call it with a `navController` callback for navigation.

**Rationale**: Minimal change to the app module — just replacing the placeholder with the real screen.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Character regex might be too restrictive and reject valid characters some users expect | The allowed set `[a-zA-Z0-9@._&]` matches all 3 valid credential pairs; easy to widen |
| FakeAuthDataSource hardcodes credentials — easy to discover via decompilation | DexGuard string encryption scope already targets `feature.auth.data.**` per scaffold docs |
| SessionManager is a singleton — if cleared externally during login, race condition possible | Login flow is synchronous: use case → result → startSession() → navigate. No concurrent access |
| 3-second delay is hardcoded in data source — not configurable | Acceptable for interview; easy to extract to config later |
