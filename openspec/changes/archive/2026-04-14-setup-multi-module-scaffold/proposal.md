## Why

The project is a green-field Android Studio scaffold with a single `:app` module, no dependency injection, no navigation, and no architecture beyond the default `MainActivity`. Before any feature can be built, the project needs a multi-module foundation with shared infrastructure: MVI base classes, design system, navigation routes, session management, and test utilities. Without this scaffold, every feature would be implemented ad-hoc, making it impossible to enforce Clean Architecture, MVI contracts, or the 80% coverage gate.

## What Changes

- Create 9 Gradle modules: `app`, `core:common`, `core:ui`, `core:designsystem`, `core:navigation`, `core:testing`, `feature:auth`, `feature:accounts`, `feature:account-detail`
- Update `settings.gradle.kts` to include all modules
- Extend `gradle/libs.versions.toml` with all required dependencies (Hilt, Navigation Compose, Coroutines, Kotlinx Serialization, Turbine, MockK, JaCoCo/Kover)
- Add Hilt Gradle plugin to root and `app` module; create `@HiltAndroidApp` application class
- Create base MVI infrastructure in `core:common`: `MviViewModel`, `UiState`, `UiIntent`, `UiEffect`, `Reducer` contracts
- Create `SessionManager` and `Clock` abstraction in `core:common` for timestamp-based session validation (validated on protected navigation entry points, app resume, and meaningful protected actions — not on every interaction)
- Create design system skeleton in `core:designsystem`: theme, colors, typography, reusable components (`InterbankButton`, `InterbankTextField`, `InterbankCard`)
- Create shared UI composables in `core:ui`: `FullScreenLoader`, `ErrorDialog`, `InlineErrorItem`
- Define navigation routes as sealed class in `core:navigation`
- Create test utilities in `core:testing`: `FakeClock`, `MainDispatcherRule`, shared test data
- Create empty feature modules with correct internal package structure (`presentation/`, `domain/`, `data/`)
- Enable ProGuard/R8 in release build type (`isMinifyEnabled = true`) with rules only for libraries actually used
- Document DexGuard intended integration (not executable without commercial license)

## Capabilities

### New Capabilities
- `multi-module-structure`: Gradle module setup with 9 modules, dependency graph, and convention build logic
- `mvi-infrastructure`: Base MVI contracts (Intent as user actions, UiState, UiEffect, Reducer with STATE+MUTATION semantics), lifecycle-aware MviViewModel, and layer-neutral OperationResult wrapper in core:common
- `session-management`: Timestamp-based session validation with Clock abstraction, validated on protected navigation entry points, app foreground/resume, and meaningful protected actions
- `design-system`: Material 3 theme, color palette, typography, and reusable composable components
- `shared-ui-components`: FullScreenLoader, ErrorDialog, and InlineErrorItem composables
- `navigation-framework`: Type-safe route definitions and NavHost setup
- `test-infrastructure`: FakeClock, MainDispatcherRule, shared test data factories, and coverage configuration
- `release-hardening`: ProGuard/R8 configuration for release builds and DexGuard integration documentation

### Modified Capabilities
_(none — green-field project)_

## Impact

- **Build system**: Moves from 1 module to 9 modules; build times will increase but parallel builds mitigate this
- **Dependencies**: Adds Hilt, Navigation Compose, Coroutines, Kotlinx Serialization to the dependency graph
- **All future features**: Every feature module depends on this scaffold — `core:common` for MVI, `core:ui` for shared components, `core:designsystem` for theme, `core:navigation` for routes, `core:testing` for test utilities
- **CI/CD**: Coverage reporting configuration (JaCoCo or Kover) must be set up at this stage to enforce the 80% gate from the start
- **Security**: Release build type becomes hardened with R8; DexGuard integration is documented but not executed
