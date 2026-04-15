## Context

`feature:auth` is complete and initializes the session on successful login. The scaffold provides `MviViewModel`, `OperationResult`, `SessionManager`, `FullScreenLoader`, `ErrorDialog`, `InlineErrorItem`, `InterbankCard`, `Route.Accounts`, `Route.AccountDetail`, and `AccountDetailNavArgs`. The `feature:accounts` module has empty `presentation/`, `domain/`, `data/` packages. The Accounts NavHost destination is currently a placeholder screen.

The Accounts screen is the protected home — every re-entry (foreground resume, navigation back from detail) must validate the session.

**Pre-agreed decisions from exploration phase:**
1. Session expiry on entry → navigate to Login + show "Tu sesión ha expirado", back stack cleared
2. Single `ErrorDialog` component reused for both error cases — same design, different text/action
3. Pull-to-refresh disabled while initial load or refresh is in progress
4. Multiple mock accounts covering: high positive balance, low positive balance, zero balance, negative balance, different account types
5. `feature:accounts` emits `NavigateToDetail(account)` effect — NavHost in `app` maps it to `Route.AccountDetail`
6. Retry is unlimited — initial load error dialog always has "Reintentar" which re-dispatches `LoadAccounts`

## Goals / Non-Goals

**Goals:**
- Implement Accounts screen with MVI: `AccountsIntent`, `AccountsUiState`, `AccountsEffect`, `AccountsMutation`, `AccountsReducer`, `AccountsViewModel`
- Session validation on screen entry and `recordActivity()` when valid
- Session expiry → navigate to Login + "Tu sesión ha expirado" (back stack cleared)
- Initial load: call `obtenerCuentas`, show 3-second loader, display account list on success
- Initial load error: clear list, show `InlineErrorItem` + show `ErrorDialog` ("Ha ocurrido un error, vuelve a intentarlo." / "Reintentar") — retry re-dispatches `LoadAccounts`, unlimited retries
- Pull-to-refresh: call `actualizarCuentas`, refresh disabled while loading
- Pull-to-refresh error: show `ErrorDialog` ("Vuelve a intentarlo" / "Aceptar"), clear list, show `InlineErrorItem` ("No se han podido cargar las cuentas, inténtelo de nuevo.")
- Account list cards navigate via effect, not direct route call from feature module
- ≥80% test coverage on domain and presentation logic

**Non-Goals:**
- Account search or filtering
- Pagination or infinite scroll
- Account balance formatting beyond basic currency display
- Real-time balance updates

## Decisions

### D1: MVI contracts for Accounts

- `AccountsIntent`: sealed interface — `LoadAccounts`, `RefreshAccounts`, `SelectAccount(account: Account)`, `RetryLoad`, `DismissError`
- `AccountsUiState`: data class — `accounts: List<Account>`, `isLoading: Boolean`, `isRefreshing: Boolean`, `errorMessage: String?`, `showErrorDialog: Boolean`, `errorDialogConfig: ErrorDialogConfig?`
- `AccountsEffect`: sealed interface — `NavigateToDetail(account: Account)`, `NavigateToLogin(message: String)`
- `AccountsMutation`: sealed interface — `SetLoading`, `SetRefreshing`, `SetAccounts`, `SetInitialLoadError(message)`, `SetRefreshError(message)`, `ClearError`, `ShowErrorDialog(config: ErrorDialogConfig)`
- `AccountsReducer`: pure function producing new `AccountsUiState` from each mutation

`ErrorDialogConfig` is a simple data class: `title: String?, message: String, buttonText: String`. Reuses the existing `ErrorDialog` composable — same component, different content per error scenario.

**Rationale**: Two distinct error intents (`RetryLoad`, `DismissError`) keep the ViewModel logic clean. The `ErrorDialogConfig` data class makes the dialog fully data-driven without needing separate effect types for each dialog variant.

### D2: Session guard — validate on LaunchedEffect, redirect with message

**Decision**: `AccountsViewModel` exposes a `validateSession()` function called from the composable's `LaunchedEffect(Unit)`. If `sessionManager.isSessionValid()` returns `false`, emit `AccountsEffect.NavigateToLogin("Tu sesión ha expirado")`. If valid, call `sessionManager.recordActivity()` then dispatch `AccountsIntent.LoadAccounts`.

**Rationale**: Tying session validation to `LaunchedEffect` on composition ensures it's checked on every entry (initial + back-from-detail). The ViewModel owns the logic, the composable simply calls `viewModel.validateSession()` and reacts to the effect.

### D3: Two error states — same dialog component, different data

| Scenario | Dialog message | Button text | Button action |
|----------|---------------|-------------|---------------|
| Initial load error | "Ha ocurrido un error, vuelve a intentarlo." | "Reintentar" | Dispatch `RetryLoad` → re-runs `LoadAccounts` |
| Refresh error | "Vuelve a intentarlo" | "Aceptar" | Dispatch `DismissError` → clears dialog |

Both use `ErrorDialog(title, message, buttonText, onAction, onDismiss)`. The `ErrorDialogConfig` in state drives which version is shown. This approach means zero extra composables and no conditional in the ViewModel — just different data in state.

### D4: Pull-to-refresh disabled while loading

**Decision**: `AccountsUiState` carries both `isLoading` and `isRefreshing`. The `PullRefreshState` (or `PullToRefreshBox`) is gated by `!uiState.isLoading && !uiState.isRefreshing` — swipe is ignored (indicator doesn't trigger callback) while either flag is true.

### D5: Mock accounts — multiple cases

`FakeAccountsDataSource` returns a fixed list of mock `Account` objects:
1. **Cuenta Corriente** — `ACC-001`, number `1234567890`, PEN 5,250.75 (high positive)
2. **Cuenta de Ahorros** — `ACC-002`, number `9876543210`, PEN 120.00 (low positive)
3. **Cuenta Empresarial** — `ACC-003`, number `5555000111`, USD 0.00 (zero balance)
4. **Cuenta Digital** — `ACC-004`, number `3333444455`, PEN -85.50 (negative/overdrawn)
5. **Cuenta Sueldo** — `ACC-005`, number `1111222233`, PEN 2,800.00 (mid positive)

`actualizarCuentas` returns the same list (simulates a refresh). Both apply `delay(3000)`.

### D6: Navigation — effect-driven, app resolves route

`AccountsViewModel` emits `AccountsEffect.NavigateToDetail(account)` when the user taps a card. The `AccountsScreen` composable collects this effect and invokes a `onNavigateToDetail: (Account) -> Unit` lambda received as a parameter. The `app` module's NavHost passes a lambda that maps `Account` → `Route.AccountDetail(...)` and calls `navController.navigate(...)`.

**Rationale**: `feature:accounts` stays decoupled from `core:navigation` route construction. Dependency direction is preserved: features know effects, app knows routes.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Session validation in `LaunchedEffect` triggers on every recomposition if key is wrong | Use `LaunchedEffect(Unit)` (key = Unit) so it fires exactly once per composition lifecycle |
| Unlimited retries could loop on a persistent error | Acceptable — the fake source always returns the same result, no infinite loop risk |
| `isLoading` and `isRefreshing` as separate flags can get out of sync | Reducer must always set both to false at end of each load/refresh cycle — covered by tests |
| Account domain model exposed across module boundary via effect | `Account` is a domain entity in `feature:accounts/domain` — app module needs to depend on `:feature:accounts` which it already does |
