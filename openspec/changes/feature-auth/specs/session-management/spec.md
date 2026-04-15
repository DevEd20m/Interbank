## MODIFIED Requirements

### Requirement: SessionManager tracks session via timestamps
`SessionManager` in `core:common` SHALL store a `lastActivityTimestamp: Long` and provide:
- `fun startSession()` — records current time as session start
- `fun isSessionValid(): Boolean` — returns `true` if `clock.now() - lastActivityTimestamp < SESSION_DURATION_MS` (2 minutes = 120_000ms)
- `fun recordActivity()` — updates `lastActivityTimestamp` to current time
- `fun clearSession()` — invalidates the session

#### Scenario: Session is started on successful login
- **WHEN** `LoginViewModel` processes a successful authentication result
- **THEN** `SessionManager.startSession()` SHALL be called before navigating to Accounts

#### Scenario: Session is valid after login
- **WHEN** `startSession()` has been called on successful login
- **THEN** `isSessionValid()` SHALL return `true` immediately after

#### Scenario: recordActivity is called on protected navigation entry
- **WHEN** a user navigates to a protected screen and `isSessionValid()` returns `true`
- **THEN** `recordActivity()` SHALL be called to extend the session timestamp
