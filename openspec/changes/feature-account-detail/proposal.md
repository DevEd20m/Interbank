## Why

With Login and Accounts fully implemented, the app needs its final screen: Account Detail. This screen completes the core banking flow — from authentication through account list to individual account inspection. It shows the selected account's header information, loads its movements list, and allows the user to share account details via Android's native ShareSheet.

## What Changes

- Implement the complete Account Detail screen in `feature:account-detail` with MVI pattern
- Create `GetMovementsUseCase` in `feature:account-detail/domain`
- Create `FakeMovementsDataSource` and `MovementsRepository` in `feature:account-detail/data` simulating `obtenerMovimientos` with 3-second delay and diverse mock movements
- Account header displays: account name, balance formatted with currency prefix (e.g., `S/ 1,000.80`), account number + "Copiar" button
- "Copiar" button shares ALL account information (name, number, currency, balance) as plain text via `Intent.ACTION_SEND` (Android native ShareSheet)
- Movements list: each item shows description, formatted date, and amount (green `+` for income, red `-` for expense)
- Pull-to-refresh for movements, disabled while any load is active
- Error dialog + inline item + unlimited retry (same pattern as Accounts initial load)
- Session validation on entry — redirect to Login with "Tu sesión ha expirado" if expired
- Wire Account Detail destination in `app/MainActivity` replacing the placeholder
- Account data received via `AccountDetailNavArgs` recovered from `SavedStateHandle`

## Capabilities

### New Capabilities
- `account-detail-screen`: Account Detail UI with header, movements list, pull-to-refresh, share action, error states, session guard
- `movements-data-layer`: FakeMovementsDataSource with diverse mock movements, MovementsRepository
- `movements-domain-layer`: GetMovementsUseCase, RefreshMovementsUseCase

### Modified Capabilities
- `session-management`: Session validated on Account Detail entry (same pattern as Accounts screen)

## Impact

- **feature:account-detail**: All three layers populated
- **core:common**: Uses MviViewModel, OperationResult, SessionManager (no changes)
- **core:navigation**: Uses `AccountDetailNavArgs` and `Route.AccountDetail` (no changes)
- **core:designsystem**: Uses InterbankCard, InterbankTheme (no changes)
- **core:ui**: Uses FullScreenLoader, ErrorDialog, InlineErrorItem (no changes)
- **app/MainActivity**: Account Detail route wired to actual composable; no more placeholder
