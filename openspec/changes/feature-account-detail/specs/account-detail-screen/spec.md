## ADDED Requirements

### Requirement: Account Detail screen validates session on entry
The Account Detail screen SHALL validate session via `SessionManager.isSessionValid()` on every entry. If expired, it SHALL emit `AccountDetailEffect.NavigateToLogin("Tu sesión ha expirado")` and navigate to Login clearing the back stack.

#### Scenario: Valid session proceeds to load movements
- **WHEN** the Account Detail screen is entered and session is valid
- **THEN** `recordActivity()` SHALL be called
- **THEN** `AccountDetailIntent.LoadMovements` SHALL be dispatched

#### Scenario: Expired session redirects to Login
- **WHEN** the Account Detail screen is entered and session is expired
- **THEN** `AccountDetailEffect.NavigateToLogin("Tu sesión ha expirado")` SHALL be emitted
- **THEN** navigation to Login SHALL clear the back stack

### Requirement: Account Detail screen shows account header from navigation arguments
The header SHALL display: account name, balance formatted with currency prefix (`S/ 1,000.80` or `US$ 0.00`), and account number. These values SHALL come from `AccountDetailNavArgs` recovered via `SavedStateHandle` — no shared mutable global state.

#### Scenario: Header displays all account fields
- **WHEN** the Account Detail screen is displayed
- **THEN** the account name SHALL be visible
- **THEN** the balance SHALL be formatted as `{currency} {sign}{amount}` (e.g., `S/ 1,000.80`, `PEN -85.50`)
- **THEN** the account number SHALL be visible

### Requirement: Copiar button shares all account information via Intent
Tapping "Copiar" SHALL dispatch `AccountDetailIntent.ShareAccountInfo`. The ViewModel SHALL emit `AccountDetailEffect.ShareText` with plain text containing account name, number, currency, and balance. The composable SHALL launch `Intent.ACTION_SEND` with `type = "text/plain"` to show the Android ShareSheet.

#### Scenario: Tapping Copiar shows ShareSheet with account info
- **WHEN** the user taps the "Copiar" button
- **THEN** `AccountDetailEffect.ShareText` SHALL be emitted
- **THEN** the composable SHALL trigger Android's native ShareSheet
- **THEN** the shared text SHALL contain the account name, number, currency, and balance

### Requirement: Account Detail loads movements list on entry
After session validation, the screen SHALL call `obtenerMovimientos`, show a `FullScreenLoader` for the duration, and display the movement list on success.

#### Scenario: Movements load succeeds
- **WHEN** `LoadMovements` is dispatched
- **THEN** `isLoading` SHALL be `true` and `FullScreenLoader` SHALL be visible
- **THEN** after the delay, `isLoading` SHALL be `false` and movements SHALL be displayed

### Requirement: Each movement item displays description, date, and colored amount
Each movement row SHALL show: `description` (left, primary text), `date` (below description, secondary color), and `amount` formatted as `{currency} +{value}` in green for positive or `{currency} -{value}` in red for negative (e.g., `S/ +6.10`, `S/ -10.00`).

#### Scenario: Positive amount displayed in green with plus sign
- **WHEN** a movement has `amount > 0`
- **THEN** the amount SHALL be displayed in green as `S/ +6.10`

#### Scenario: Negative amount displayed in red with minus sign
- **WHEN** a movement has `amount < 0`
- **THEN** the amount SHALL be displayed in red as `S/ -10.00`

### Requirement: Movements load error shows dialog and inline item with unlimited retry
On `obtenerMovimientos` failure, the screen SHALL show `InlineErrorItem` and `ErrorDialog` ("Ha ocurrido un error, vuelve a intentarlo." / "Reintentar"). "Reintentar" SHALL re-dispatch `LoadMovements`. This cycle SHALL repeat indefinitely.

#### Scenario: Error shows dialog with Reintentar
- **WHEN** `LoadMovements` fails
- **THEN** `ErrorDialog` with "Reintentar" SHALL appear
- **THEN** `InlineErrorItem` SHALL be visible
- **THEN** tapping "Reintentar" SHALL re-execute `LoadMovements`

### Requirement: Pull-to-refresh reloads movements
Pull-to-refresh SHALL dispatch `RefreshMovements`. The gesture SHALL be disabled while `isLoading || isRefreshing`.

#### Scenario: Pull-to-refresh ignored while loading
- **WHEN** `isLoading` is `true`
- **THEN** a pull-to-refresh gesture SHALL be ignored

### Requirement: Pull-to-refresh error matches Accounts refresh error pattern
On refresh failure, the screen SHALL show `ErrorDialog` ("Vuelve a intentarlo" / "Aceptar") + `InlineErrorItem`. "Aceptar" dismisses without retry.

#### Scenario: Refresh error shows Aceptar dialog
- **WHEN** `RefreshMovements` fails
- **THEN** `ErrorDialog` with "Aceptar" SHALL appear
- **THEN** tapping "Aceptar" SHALL dismiss the dialog without retrying
