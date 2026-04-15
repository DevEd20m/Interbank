## ADDED Requirements

### Requirement: Accounts screen validates session on entry
The Accounts screen SHALL validate the session via `SessionManager.isSessionValid()` every time it is composed. If the session is invalid, it SHALL emit `AccountsEffect.NavigateToLogin("Tu sesión ha expirado")` and navigate to the Login screen clearing the back stack.

#### Scenario: Valid session allows screen to load
- **WHEN** the Accounts screen is entered and `isSessionValid()` returns `true`
- **THEN** `recordActivity()` SHALL be called
- **THEN** `AccountsIntent.LoadAccounts` SHALL be dispatched
- **THEN** the account list loading sequence SHALL begin

#### Scenario: Expired session redirects to Login
- **WHEN** the Accounts screen is entered and `isSessionValid()` returns `false`
- **THEN** `AccountsEffect.NavigateToLogin("Tu sesión ha expirado")` SHALL be emitted
- **THEN** the NavHost SHALL navigate to Login
- **THEN** the back stack SHALL be cleared so the user cannot press back to Accounts
- **THEN** the message "Tu sesión ha expirado" SHALL be visible on or after reaching the Login screen

### Requirement: Accounts screen loads account list on entry
On successful session validation, the Accounts screen SHALL call `obtenerCuentas`, show a `FullScreenLoader` for the duration of the request, and display the account list on success.

#### Scenario: Initial load succeeds
- **WHEN** `LoadAccounts` is dispatched after valid session check
- **THEN** `isLoading` SHALL be `true` and a `FullScreenLoader` SHALL be visible
- **THEN** after the simulated delay, `isLoading` SHALL be `false`
- **THEN** the account list SHALL display all returned accounts as `InterbankCard` items

### Requirement: Initial load error shows dialog and inline item with unlimited retry
When `obtenerCuentas` fails, the Accounts screen SHALL clear the account list, show an `InlineErrorItem` with "No se pudo obtener las cuentas", and show an `ErrorDialog` with message "Ha ocurrido un error, vuelve a intentarlo." and button "Reintentar". The retry SHALL re-execute `LoadAccounts`. This cycle repeats indefinitely until success.

#### Scenario: Initial load error shows dialog and inline item
- **WHEN** `LoadAccounts` results in an error
- **THEN** the account list SHALL be cleared
- **THEN** `InlineErrorItem("No se pudo obtener las cuentas")` SHALL be visible
- **THEN** an `ErrorDialog` with message "Ha ocurrido un error, vuelve a intentarlo." and button "Reintentar" SHALL appear

#### Scenario: Tapping Reintentar retries the load
- **WHEN** the user taps "Reintentar" in the error dialog
- **THEN** the dialog SHALL be dismissed
- **THEN** `LoadAccounts` SHALL be dispatched again
- **THEN** the fullscreen loader SHALL reappear

#### Scenario: Retry is unlimited
- **WHEN** a retry load also fails
- **THEN** the error dialog SHALL appear again with the same text and retry button

### Requirement: Pull-to-refresh reloads the account list
The Accounts screen SHALL support pull-to-refresh triggering `RefreshAccounts`. Each refresh SHALL call `actualizarCuentas` with a 3-second simulated delay.

#### Scenario: Successful pull-to-refresh updates the list
- **WHEN** the user performs a pull-to-refresh gesture
- **THEN** `isRefreshing` SHALL be `true` and a refresh indicator SHALL be visible
- **THEN** after the simulated delay, `isRefreshing` SHALL be `false`
- **THEN** the account list SHALL reflect the refreshed data

### Requirement: Pull-to-refresh is disabled while a load or refresh is in progress
The pull-to-refresh gesture SHALL be non-functional while `isLoading` or `isRefreshing` is `true`.

#### Scenario: Swipe ignored during active loading
- **WHEN** `isLoading` is `true`
- **THEN** a pull-to-refresh gesture SHALL be ignored and SHALL NOT dispatch `RefreshAccounts`

#### Scenario: Swipe ignored during active refresh
- **WHEN** `isRefreshing` is `true`
- **THEN** a pull-to-refresh gesture SHALL be ignored and SHALL NOT dispatch `RefreshAccounts`

### Requirement: Pull-to-refresh error shows dialog and inline item, no retry
When `actualizarCuentas` fails, the Accounts screen SHALL clear the list, show `InlineErrorItem` with "No se han podido cargar las cuentas, inténtelo de nuevo.", and show `ErrorDialog` with message "Vuelve a intentarlo" and button "Aceptar". Tapping "Aceptar" dismisses the dialog without retrying.

#### Scenario: Pull-to-refresh error shows correct dialog
- **WHEN** `RefreshAccounts` results in an error
- **THEN** `isRefreshing` SHALL be set to `false`
- **THEN** the account list SHALL be cleared
- **THEN** `InlineErrorItem("No se han podido cargar las cuentas, inténtelo de nuevo.")` SHALL be visible
- **THEN** `ErrorDialog` with message "Vuelve a intentarlo" and button "Aceptar" SHALL appear

#### Scenario: Tapping Aceptar dismisses the dialog
- **WHEN** the user taps "Aceptar" in the refresh error dialog
- **THEN** the dialog SHALL be dismissed
- **THEN** no automatic retry SHALL occur

### Requirement: Tapping an account navigates to Account Detail via effect
Tapping an account card SHALL dispatch `AccountsIntent.SelectAccount(account)`. The ViewModel SHALL emit `AccountsEffect.NavigateToDetail(account)`. The screen composable SHALL invoke a navigation callback received as a lambda parameter — it SHALL NOT construct navigation routes directly.

#### Scenario: Account tap emits NavigateToDetail effect
- **WHEN** the user taps an account card
- **THEN** `AccountsEffect.NavigateToDetail(account)` SHALL be emitted
- **THEN** the composable's `onNavigateToDetail` callback SHALL be invoked with the tapped account

### Requirement: Accounts screen follows MVI pattern
The screen SHALL use `AccountsIntent`, `AccountsUiState`, `AccountsEffect`, `AccountsMutation`, `AccountsReducer`, and `AccountsViewModel`.

#### Scenario: UI dispatches intents and renders from state
- **WHEN** the user interacts with the Accounts screen
- **THEN** the composable SHALL dispatch `AccountsIntent` values via `viewModel.processIntent()`
- **THEN** the composable SHALL render exclusively from `AccountsUiState`
- **THEN** the composable SHALL NOT contain business logic
