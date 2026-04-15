## ADDED Requirements

### Requirement: FakeClock enables deterministic time testing
`core:testing` SHALL provide a `FakeClock` implementing `Clock` with:
- `var currentTimeMillis: Long` — mutable time value
- `fun advance(millis: Long)` — advances `currentTimeMillis` by the given amount

#### Scenario: FakeClock returns controlled time
- **WHEN** `FakeClock.currentTimeMillis` is set to `1000`
- **THEN** `FakeClock.now()` SHALL return `1000`

#### Scenario: FakeClock advances time
- **WHEN** `FakeClock.advance(60_000)` is called from initial time `0`
- **THEN** `FakeClock.now()` SHALL return `60_000`

### Requirement: MainDispatcherRule replaces Main dispatcher in tests
`core:testing` SHALL provide a `MainDispatcherRule` JUnit rule that sets `Dispatchers.Main` to `UnconfinedTestDispatcher` before each test and resets it after.

#### Scenario: ViewModel tests run without Android Main dispatcher
- **WHEN** a ViewModel test uses `MainDispatcherRule`
- **THEN** coroutines launched in `Dispatchers.Main` SHALL execute immediately
- **THEN** no `Dispatchers.Main` initialization error SHALL occur

### Requirement: Shared test data factories provide consistent fake data
`core:testing` SHALL provide factory functions for creating test instances of shared domain objects (accounts, movements, credentials) with sensible defaults.

#### Scenario: Test account factory creates valid accounts
- **WHEN** `TestData.account()` is called
- **THEN** it SHALL return an account instance with all required fields populated
- **THEN** default values SHALL be overridable via named parameters

### Requirement: Coverage reporting is configured with 80% minimum threshold
JaCoCo coverage SHALL be configured at the root project level. The coverage threshold SHALL enforce a minimum of 80% instruction coverage for all non-empty modules.

#### Scenario: Build fails if coverage drops below 80%
- **WHEN** `./gradlew jacocoTestCoverageVerification` is run
- **THEN** it SHALL fail if any configured module has less than 80% instruction coverage
