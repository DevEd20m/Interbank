## Why

The multi-module scaffold is in place but `feature:auth` is an empty shell. The banking challenge requires a fully functional login screen as the app's entry point — username/password inputs with character validation, mock authentication with a 3-second loader, error handling, and session initialization. Without this, no other feature can be reached.

## What Changes

- Implement the complete login screen in `feature:auth` with MVI pattern (Intent, UiState, UiEffect, Mutation, Reducer, ViewModel)
- Create `LoginUseCase` in `feature:auth/domain` that validates credentials against mock valid pairs
- Create `FakeAuthDataSource` and `AuthRepository` in `feature:auth/data` simulating `iniciarSesion` with 3-second delay
- Add input validation: reject emojis and unsupported special characters
- Wire session start on successful login via `SessionManager.startSession()`
- Navigate to Accounts screen on success, show error dialog on failure
- Create Hilt modules to provide data source, repository, and use case

## Capabilities

### New Capabilities
- `login-screen`: Login UI with username/password fields, validation, fullscreen loader, error display, and navigation on success
- `auth-data-layer`: FakeAuthDataSource implementing `iniciarSesion` mock, AuthRepository, and credential validation logic
- `auth-domain-layer`: LoginUseCase orchestrating credential validation and returning OperationResult

### Modified Capabilities
- `session-management`: SessionManager.startSession() is invoked on login success; recordActivity() on protected navigation entry

## Impact

- **feature:auth**: All three layers populated (presentation, domain, data)
- **core:common**: Uses MviViewModel, OperationResult, SessionManager (no changes to these modules)
- **core:navigation**: Uses Route.Login and Route.Accounts (no changes)
- **core:designsystem**: Uses InterbankButton, InterbankTextField (no changes)
- **core:ui**: Uses FullScreenLoader, ErrorDialog (no changes)
- **app/MainActivity**: Login route wired to actual screen composable instead of placeholder
