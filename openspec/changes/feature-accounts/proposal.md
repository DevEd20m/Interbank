## Why

With `feature:auth` complete, the app needs its first protected screen. The Accounts screen is the home of the banking app — the first thing a logged-in user will see. Without it, the journey from login goes nowhere. This change fully implements `feature:accounts`: account list loading, error handling for both initial load and pull-to-refresh, session validation on entry, and navigation to Account Detail.

## What Changes

- Implement the complete Accounts screen in `feature:accounts` with MVI pattern (Intent, UiState, UiEffect, Mutation, Reducer, ViewModel)
- Create `GetAccountsUseCase` in `feature:accounts/domain` that fetches the account list via repository
- Create `FakeAccountsDataSource` and `AccountsRepository` in `feature:accounts/data` simulating `obtenerCuentas` and `actualizarCuentas` with 3-second delay and multiple mock accounts covering a range of balance cases
- Implement distinct error handling for initial load (dialog + inline item + unlimited retry) and pull-to-refresh (dialog + inline item, no retry)
- Pull-to-refresh is disabled while a load is already in progress
- Validate session on screen entry — redirect to Login with message "Tu sesión ha expirado" if session is invalid
- `feature:accounts` emits `NavigateToDetail(account)` effect; the NavHost in `app` resolves the route — `feature:accounts` does not construct navigation routes directly
- Wire Accounts composable destination in `app/MainActivity` replacing the placeholder

## Capabilities

### New Capabilities
- `accounts-screen`: Accounts list UI with session guard, pull-to-refresh, fullscreen loader, account cards, and error states
- `accounts-data-layer`: FakeAccountsDataSource with multiple mock accounts, AccountsRepository
- `accounts-domain-layer`: GetAccountsUseCase for initial load and refresh

### Modified Capabilities
- `session-management`: Session is validated on Accounts screen entry; recordActivity() is called when session is valid on protected screen entry

## Impact

- **feature:accounts**: All three layers populated (presentation, domain, data)
- **core:common**: Uses MviViewModel, OperationResult, SessionManager (no source changes)
- **core:navigation**: Uses Route.Accounts and AccountDetailNavArgs (no source changes)
- **core:designsystem**: Uses InterbankCard, InterbankTheme (no source changes)
- **core:ui**: Uses FullScreenLoader, ErrorDialog, InlineErrorItem (no source changes)
- **app/MainActivity**: Accounts and AccountDetail routes wired to actual composables; NavHost handles NavigateToDetail effect mapping to Route.AccountDetail
