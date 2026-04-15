## MODIFIED Requirements

### Requirement: SessionManager tracks session via timestamps
`SessionManager` in `core:common` SHALL validate session at every protected screen entry point including Account Detail. `recordActivity()` is called on every valid entry to extend the session.

#### Scenario: Session validated on Account Detail entry
- **WHEN** the Account Detail screen is entered and `isSessionValid()` returns `true`
- **THEN** `recordActivity()` SHALL be called before loading movements
- **WHEN** the Account Detail screen is entered and `isSessionValid()` returns `false`
- **THEN** the screen SHALL emit a navigation effect redirecting to Login with "Tu sesión ha expirado"
