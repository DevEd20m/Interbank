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

#### Scenario: Session is validated on every protected screen entry
- **WHEN** a protected screen (Accounts, Account Detail) is entered
- **THEN** `isSessionValid()` SHALL be called
- **THEN** if valid, `recordActivity()` SHALL be called to extend the session timestamp
- **THEN** if invalid, the screen SHALL emit a navigation effect to Login with message "Tu sesión ha expirado"

#### Scenario: Back stack is cleared on session expiry redirect
- **WHEN** session expiry is detected on a protected screen
- **THEN** navigation to Login SHALL clear the entire back stack
- **THEN** the user SHALL NOT be able to press back to reach the protected screen

#### Scenario: recordActivity is called on protected navigation entry
- **WHEN** a user navigates to a protected screen and `isSessionValid()` returns `true`
- **THEN** `recordActivity()` SHALL be called to extend the session timestamp
