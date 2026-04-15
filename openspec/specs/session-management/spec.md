## ADDED Requirements

### Requirement: SessionManager tracks session via timestamps
`SessionManager` in `core:common` SHALL store a `lastActivityTimestamp: Long` and provide:
- `fun startSession()` — records current time as session start
- `fun isSessionValid(): Boolean` — returns `true` if `clock.now() - lastActivityTimestamp < SESSION_DURATION_MS` (2 minutes = 120_000ms)
- `fun recordActivity()` — updates `lastActivityTimestamp` to current time
- `fun clearSession()` — invalidates the session

#### Scenario: Session is valid within 2 minutes
- **WHEN** a session was started 1 minute and 59 seconds ago
- **THEN** `isSessionValid()` SHALL return `true`

#### Scenario: Session expires after 2 minutes
- **WHEN** a session was started 2 minutes and 1 second ago
- **THEN** `isSessionValid()` SHALL return `false`

#### Scenario: Session is invalid when never started
- **WHEN** no session has been started
- **THEN** `isSessionValid()` SHALL return `false`

#### Scenario: Session is invalid after clearing
- **WHEN** a valid session exists and `clearSession()` is called
- **THEN** `isSessionValid()` SHALL return `false`

### Requirement: Clock abstraction enables testable time
`core:common` SHALL define a `Clock` interface with `fun now(): Long`. A `SystemClock` implementation SHALL use `System.currentTimeMillis()`.

#### Scenario: SystemClock returns real time
- **WHEN** `SystemClock.now()` is called
- **THEN** it SHALL return the current system time in milliseconds

### Requirement: Session validation occurs at protected entry points
Session validity SHALL be checked at:
1. Protected navigation entry points (navigating to Accounts, Account Detail)
2. App foreground/resume (via `Lifecycle` observer or `ProcessLifecycleOwner`)
3. Meaningful protected actions (pull-to-refresh, form submission)

Session validation SHALL NOT occur on every user interaction (typing, scrolling, tapping non-protected UI).

#### Scenario: Expired session redirects to login on navigation
- **WHEN** a user navigates to a protected screen and `isSessionValid()` returns `false`
- **THEN** the system SHALL navigate to the Login screen
- **THEN** the system SHALL clear the navigation back stack

#### Scenario: Expired session redirects to login on app resume
- **WHEN** the app returns to the foreground and `isSessionValid()` returns `false`
- **THEN** the system SHALL navigate to the Login screen
- **THEN** the system SHALL clear the navigation back stack

#### Scenario: Valid session refreshes timestamp on protected action
- **WHEN** a user performs a protected action and `isSessionValid()` returns `true`
- **THEN** `recordActivity()` SHALL be called to update the timestamp
