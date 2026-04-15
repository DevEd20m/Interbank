## 1. Gradle Module Structure & Version Catalog

- [x] 1.1 Update `gradle/libs.versions.toml` with all required dependencies: Hilt (android, compiler, navigation-compose), Navigation Compose, Coroutines (core, test), Kotlinx Serialization (core, json), Turbine, MockK, JaCoCo plugin
- [x] 1.2 Add Hilt and KSP Gradle plugins to root `build.gradle.kts` (apply false)
- [x] 1.3 Create directory structure for all 9 modules: `core/common`, `core/ui`, `core/designsystem`, `core/navigation`, `core/testing`, `feature/auth`, `feature/accounts`, `feature/account-detail`
- [x] 1.4 Create `build.gradle.kts` for each core module (`core:common`, `core:ui`, `core:designsystem`, `core:navigation`, `core:testing`) as Android library modules with appropriate dependencies
- [x] 1.5 Create `build.gradle.kts` for each feature module (`feature:auth`, `feature:accounts`, `feature:account-detail`) as Android library modules with dependencies on core modules and Hilt
- [x] 1.6 Update `app/build.gradle.kts` to depend on all feature and core modules, add Hilt plugin, and create `InterbankApplication` class with `@HiltAndroidApp`
- [x] 1.7 Update `settings.gradle.kts` to include all 9 modules
- [x] 1.8 Verify Gradle sync succeeds with all modules resolved

## 2. MVI Infrastructure (core:common)

- [x] 2.1 Create `UiState`, `UiIntent`, and `UiEffect` marker interfaces in `core:common`
- [x] 2.2 Create `Reducer<STATE : UiState, MUTATION>` functional interface with `fun reduce(currentState: STATE, mutation: MUTATION): STATE` — Reducer takes state + mutation (result of processing), NOT state + intent
- [x] 2.3 Create abstract `MviViewModel<STATE : UiState, INTENT : UiIntent, EFFECT : UiEffect>` extending ViewModel with `uiState: StateFlow<STATE>`, `effect: Flow<EFFECT>`, `processIntent()`, `emitEffect()`, and `updateState()` — ViewModel processes intents, produces mutations, and feeds them to the Reducer
- [x] 2.4 Create `OperationResult<T>` sealed class (Success/Error) in `core:common` as a layer-neutral result wrapper usable by repositories, use cases, and ViewModels

## 3. Session Management (core:common)

- [x] 3.1 Create `Clock` interface with `fun now(): Long` and `SystemClock` implementation using `System.currentTimeMillis()`
- [x] 3.2 Create `SessionManager` with `startSession()`, `isSessionValid()`, `recordActivity()`, `clearSession()` using `Clock` abstraction and 2-minute threshold (120_000ms)
- [x] 3.3 Provide `SessionManager` and `Clock` via Hilt in a `SessionModule`

## 4. Design System (core:designsystem)

- [x] 4.1 Create `Color.kt` with banking-appropriate color palette (primary, secondary, background, surface, error variants)
- [x] 4.2 Create `Type.kt` with professional typography definitions (headlineLarge through labelSmall)
- [x] 4.3 Create `Shape.kt` with rounded corner shape definitions
- [x] 4.4 Create `InterbankTheme` composable wrapping `MaterialTheme` with custom ColorScheme, Typography, and Shapes
- [x] 4.5 Create `InterbankButton` reusable composable with theme styling
- [x] 4.6 Create `InterbankTextField` reusable composable with error state support
- [x] 4.7 Create `InterbankCard` reusable composable for list items

## 5. Shared UI Components (core:ui)

- [x] 5.1 Create `FullScreenLoader` composable: fullscreen semi-transparent overlay with centered CircularProgressIndicator, controlled by `isLoading` parameter
- [x] 5.2 Create `ErrorDialog` composable: configurable title, message, button text, and onAction/onDismiss callbacks
- [x] 5.3 Create `InlineErrorItem` composable: centered error message styled as a list placeholder

## 6. Navigation Framework (core:navigation)

- [x] 6.1 Create `AccountDetailNavArgs` data class in `core:navigation` with `accountId: String`, `accountName: String`, `accountNumber: String`, `balance: Double`
- [x] 6.2 Create `Route` sealed class/interface with `Login`, `Accounts`, and `AccountDetail(navArgs: AccountDetailNavArgs)` entries
- [x] 6.3 Set up `NavHost` in `app` module's `MainActivity` with composable destinations for each Route (empty placeholder screens for now)
- [x] 6.4 Update `MainActivity` to use `InterbankTheme` and wire `NavHost` as the root content

## 7. Feature Module Package Structure

- [x] 7.1 Create empty package structure in `feature:auth` — `presentation/`, `domain/`, `data/` packages with placeholder `.gitkeep` or package-info files
- [x] 7.2 Create empty package structure in `feature:accounts` — `presentation/`, `domain/`, `data/` packages
- [x] 7.3 Create empty package structure in `feature:account-detail` — `presentation/`, `domain/`, `data/` packages

## 8. Test Infrastructure (core:testing)

- [x] 8.1 Create `FakeClock` implementing `Clock` with mutable `currentTimeMillis` and `advance(millis)` function
- [x] 8.2 Create `MainDispatcherRule` JUnit rule that sets `Dispatchers.Main` to `UnconfinedTestDispatcher`
- [x] 8.3 Create `TestData` object with factory functions for test accounts, movements, and credentials

## 9. Release Hardening

- [x] 9.1 Set `isMinifyEnabled = true` and `isShrinkResources = true` in app release build type
- [x] 9.2 Write ProGuard rules for Hilt (`@HiltViewModel`, `@AndroidEntryPoint`, `@Inject`), Compose R8 full-mode, and Kotlinx Serialization `@Serializable` (if used)
- [x] 9.3 Create DexGuard integration documentation: exact plugin artifact, `dexguard-project.txt` structure, targeted classes/packages, string encryption scope, tamper detection scope

## 10. Tests & Verification

- [x] 10.1 Write unit tests for `SessionManager` — valid session, expired session, never started, cleared session, boundary at exactly 2 minutes, `recordActivity()` updates timestamp
- [x] 10.2 Write unit tests for `MviViewModel` base class using a small fake concrete implementation (FakeIntent, FakeState, FakeEffect, FakeMutation, FakeReducer) — verify state emission via `uiState`, effect emission via `effect`, intent processing invokes correct logic, and Reducer is applied to produce new state
- [x] 10.3 Configure JaCoCo at root level with 80% minimum instruction coverage threshold for non-empty modules
- [x] 10.4 Run `./gradlew build` to verify all modules compile without errors
- [x] 10.5 Run `./gradlew test` to verify all unit tests pass
