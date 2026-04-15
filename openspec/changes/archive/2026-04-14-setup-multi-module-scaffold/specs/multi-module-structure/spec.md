## ADDED Requirements

### Requirement: Project defines 9 Gradle modules
The project SHALL contain exactly 9 Gradle modules: `app`, `core:common`, `core:ui`, `core:designsystem`, `core:navigation`, `core:testing`, `feature:auth`, `feature:accounts`, `feature:account-detail`.

#### Scenario: All modules are included in settings.gradle.kts
- **WHEN** the project is opened in Android Studio
- **THEN** `settings.gradle.kts` SHALL include all 9 modules
- **THEN** the Gradle sync SHALL complete without errors

### Requirement: Module dependency graph is acyclic and layered
The dependency graph SHALL follow these rules:
- `app` depends on all `feature:*` modules and all `core:*` modules
- Each `feature:*` module depends on `core:common`, `core:ui`, `core:designsystem`, and `core:navigation`
- `core:ui` depends on `core:designsystem`
- `core:testing` is used only in `testImplementation` scope
- No `feature:*` module SHALL depend on another `feature:*` module
- No `core:*` module SHALL depend on any `feature:*` module

#### Scenario: Feature modules are isolated from each other
- **WHEN** `feature:auth` is compiled
- **THEN** it SHALL NOT have any compile-time dependency on `feature:accounts` or `feature:account-detail`

#### Scenario: Core modules do not depend on features
- **WHEN** any `core:*` module is compiled
- **THEN** it SHALL NOT reference any class from any `feature:*` module

### Requirement: Feature modules contain internal Clean Architecture packages
Each feature module SHALL contain three top-level packages: `presentation/`, `domain/`, `data/`.

#### Scenario: Auth feature has correct package structure
- **WHEN** the `feature:auth` module source is inspected
- **THEN** it SHALL contain packages `presentation`, `domain`, and `data` under the feature's root package

#### Scenario: Accounts feature has correct package structure
- **WHEN** the `feature:accounts` module source is inspected
- **THEN** it SHALL contain packages `presentation`, `domain`, and `data` under the feature's root package

#### Scenario: Account-detail feature has correct package structure
- **WHEN** the `feature:account-detail` module source is inspected
- **THEN** it SHALL contain packages `presentation`, `domain`, and `data` under the feature's root package

### Requirement: Version catalog includes all required dependencies
The `gradle/libs.versions.toml` SHALL include entries for: Hilt (compiler + android), Hilt Navigation Compose, Navigation Compose, Coroutines (core + test), Kotlinx Serialization (if used for nav args), Turbine, MockK, and JaCoCo.

#### Scenario: Version catalog is complete
- **WHEN** any module's `build.gradle.kts` references a version catalog alias
- **THEN** the alias SHALL resolve to a valid dependency in `libs.versions.toml`
