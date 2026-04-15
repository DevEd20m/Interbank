## Context

The project is a default Android Studio template with a single `:app` module containing `MainActivity`, theme boilerplate, and example tests. No architecture, no DI, no navigation, no multi-module setup. The project targets an interview-ready banking challenge with three screens (Login, Accounts, Account Detail), requiring MVI presentation, Clean Architecture per feature, Hilt DI, and 80% test coverage.

This change creates the entire multi-module foundation before any feature is implemented.

**Current state**: 1 module, 6 Kotlin files (all boilerplate), AGP 8.11.2, Kotlin 2.0.21, Compose BOM 2024.09.00.

## Goals / Non-Goals

**Goals:**
- Establish 9 Gradle modules with correct dependency graph
- Provide reusable base MVI contracts and `MviViewModel` so features follow a consistent pattern
- Create session management infrastructure (timestamp-based, no timer) with testable `Clock` abstraction
- Build shared design system and UI components used across all features
- Set up type-safe navigation routes
- Configure test infrastructure (dispatchers, fakes, coverage tooling)
- Enable ProGuard/R8 for release builds with library-specific rules
- Document DexGuard intended integration
- Leave feature modules as empty shells with correct package structure

**Non-Goals:**
- Implement any feature screen (Login, Accounts, Account Detail) — those are separate changes
- Create convention Gradle plugins — we'll use shared build logic via `buildSrc` or direct configuration to keep the project interview-reviewable
- Set up CI/CD pipelines
- Integrate a real API client (Retrofit/Ktor) — mock data sources will be created per feature
- Build a production-grade design system — pragmatic Material 3 theming is sufficient

## Decisions

### D1: Module structure — 9 Gradle modules with package-based layer separation

**Decision**: Use 9 Gradle modules. Inside each feature module, separate layers via packages (`presentation/`, `domain/`, `data/`) rather than sub-modules.

**Alternatives considered**:
- **Sub-modules per layer** (`feature:auth:presentation`, `feature:auth:domain`, `feature:auth:data`): Enforces compiler-level boundaries but triples the module count to 15+, adds significant Gradle boilerplate, increases build complexity
- **Single monolithic module**: Simpler Gradle config but no isolation, no parallel builds, no enforcement of feature boundaries

**Rationale**: 9 modules provides meaningful isolation between features while keeping the project manageable for interview review. Package-based layers are sufficient for a project of this size and can be upgraded to sub-modules if the project grows.

### D2: MVI base classes in `core:common`

**Decision**: Create abstract `MviViewModel<STATE : UiState, INTENT : UiIntent, EFFECT : UiEffect>` in `core:common` that provides:
- `uiState: StateFlow<STATE>` — current UI state
- `effect: SharedFlow<EFFECT>` — one-shot side effects (navigation, snackbars, etc.)
- `processIntent(intent: INTENT)` — single entry point from UI. Intents represent user actions (e.g., `LoginIntent.Submit`, `AccountsIntent.Refresh`)
- Protected `fun updateState(reducer: (STATE) -> STATE)` — for subclasses to update state
- Protected `fun emitEffect(effect: EFFECT)` — for subclasses to emit one-shot side effects

**Reducer semantics**: Each feature defines a `Reducer<STATE : UiState, MUTATION>` functional interface with `fun reduce(currentState: STATE, mutation: MUTATION): STATE`. The Reducer takes **state + mutation** (the result of processing an intent), NOT state + intent. Intents are processed by the ViewModel (which may call use cases, perform async work), and the resulting mutations are fed to the Reducer to produce new state. This keeps Reducers as purely synchronous, deterministic state transformations.

**Flow**: `UI dispatches Intent → ViewModel.processIntent() → calls use cases / async work → produces Mutation → Reducer.reduce(state, mutation) → new UiState → UI renders`

Each feature defines its own `Intent`, `UiState`, `UiEffect`, `Mutation`, `Reducer`, and `ViewModel` classes. The ViewModel serves as the lifecycle-aware host for MVI state, intent processing, and side effects.

**Alternatives considered**:
- **Reducer takes STATE + INTENT**: Mixes async intent processing with synchronous state transitions; Reducer would need to handle side-effect-producing intents, violating purity
- **No base class (each feature implements MVI from scratch)**: More repetition, risk of inconsistency
- **Third-party MVI library (Orbit, MVIKotlin)**: Adds dependency, may not match exact contract requirements

**Rationale**: A thin base class provides consistency without over-abstraction. Separating Intent (user action) from Mutation (state change trigger) keeps Reducers pure and testable. Interview reviewers can trace the entire MVI flow in each feature without needing external library knowledge.

### D2b: OperationResult as a layer-neutral result wrapper

**Decision**: Create `OperationResult<T>` sealed class (`Success<T>` / `Error`) in `core:common`. This is a layer-neutral result wrapper usable by repositories, use cases, and ViewModels alike.

**Alternatives considered**:
- **`DataResult<T>`**: Implies data-layer specificity; misleading when used in domain or presentation
- **Kotlin `Result<T>`**: Built-in but cannot carry domain-specific error metadata and has inline class restrictions

**Rationale**: `OperationResult` is semantically neutral — any layer can produce or consume it without naming confusion.

### D3: Session management — timestamp validation on protected entry points

**Decision**: `SessionManager` stores `lastActivityTimestamp: Long` and validates `clock.now() - lastActivityTimestamp < SESSION_DURATION_MS` (2 minutes). Validation occurs at:
1. Protected navigation entry points (entering Accounts, entering Account Detail)
2. App foreground/resume (via `Lifecycle` observer)
3. Meaningful protected actions (pull-to-refresh, submit)

NOT on every user interaction (typing, scrolling).

**Clock abstraction**: `Clock` interface with `fun now(): Long`. `SystemClock` implementation uses `System.currentTimeMillis()`. `FakeClock` in `core:testing` allows advancing time in tests.

**Alternatives considered**:
- **Timer-based (`CountDownTimer`, `Handler.postDelayed`)**: Explicitly forbidden by the challenge brief
- **Update timestamp on every interaction**: Noisy, hard to test, unclear semantics
- **WorkManager/AlarmManager**: Over-engineered for a 2-minute in-app session

**Rationale**: Validating at navigation entry points + resume is sufficient for a 2-minute session, is easy to test, and matches the challenge constraint of "session must expire after 2 minutes without using a timer."

### D4: Navigation — Compose Navigation with sealed route class, AccountDetailNavArgs, and SavedStateHandle

**Decision**: Use Jetpack Navigation Compose with a sealed `Route` class in `core:navigation`. Account detail receives its data via a dedicated `AccountDetailNavArgs` data class (containing `accountId: String`, `accountName: String`, `accountNumber: String`, `balance: Double`) that is serialized into navigation arguments and recovered via `SavedStateHandle` in the destination ViewModel. This avoids passing multiple loose fields and provides a single typed model for the navigation contract.

**Alternatives considered**:
- **Shared mutable global state (singleton/shared ViewModel)**: Creates hidden coupling between features, hard to test, violates feature isolation
- **Multiple loose navigation argument fields**: Works but scatters the navigation contract; harder to refactor
- **Parcelable full account object**: Works but couples navigation to full data class shape

**Rationale**: A dedicated `AccountDetailNavArgs` model + `SavedStateHandle` is the cleanest Compose approach — typed, cohesive, survives process death, and keeps features decoupled.

### D5: Design system — pragmatic Material 3

**Decision**: Create an Interbank theme with custom `ColorScheme`, `Typography`, and `Shapes`. Build three reusable components: `InterbankButton`, `InterbankTextField`, `InterbankCard`. Build three shared UI composables: `FullScreenLoader`, `ErrorDialog`, `InlineErrorItem`.

**Rationale**: No Figma design is available. A clean Material 3 theme with custom branding is sufficient for the interview, and the component library prevents ad-hoc styling in feature screens.

### D6: ProGuard/R8 rules — only for used libraries

**Decision**: Enable `isMinifyEnabled = true` and `isShrinkResources = true` for release build type. Write ProGuard rules only for libraries that are actually in the dependency graph:
- Hilt (keep `@AndroidEntryPoint`, `@HiltViewModel`, `@Inject` annotated classes)
- Kotlinx Serialization (keep `@Serializable` classes if used for navigation args)
- Compose (R8 full mode compatibility)

DexGuard: Document the exact Gradle plugin, configuration files, and obfuscation scope as a README section. Not executable without a commercial license.

**Alternatives considered**:
- **Generic "keep everything" rules**: Defeats the purpose of obfuscation
- **No ProGuard**: Explicitly prohibited by quality gates

### D7: Test infrastructure

**Decision**: `core:testing` provides:
- `MainDispatcherRule`: JUnit rule that replaces `Dispatchers.Main` with `UnconfinedTestDispatcher`
- `FakeClock`: Controllable `Clock` implementation for session tests
- `TestData`: Factory functions for test accounts, movements, credentials

Coverage tool: JaCoCo configured at root level with 80% minimum instruction coverage threshold.

**Alternatives considered**:
- **Kover**: Kotlin-native, simpler config, but JaCoCo has broader tooling support and is better understood by interviewers
- **No shared test module**: Each feature duplicates test utilities

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| 9 modules increase build time on first clean build | Parallel builds enabled by default in Gradle; incremental builds are fast after scaffold is set up |
| Base `MviViewModel` might over-constrain future features | Keep it thin — only StateFlow + SharedFlow + processIntent. Features can extend behavior without fighting the base class |
| JaCoCo 80% threshold might fail on empty feature modules | Configure coverage to include only modules with actual source code; exclude empty shells |
| ProGuard rules might break Hilt/Compose at runtime | Test release build early in `hardening-and-readme` change; add `-printusage` for debugging |
| `SavedStateHandle` navigation args have size limits | `AccountDetailNavArgs` only contains minimal fields (ID, name, number, balance) — well within the 512KB limit |
