## Context

`feature:auth` and `feature:accounts` are fully implemented. The `feature:account-detail` module has empty `presentation/`, `domain/`, `data/` packages. The NavHost wires `Route.AccountDetail` with `AccountDetailNavArgs` fields (`accountId`, `accountName`, `accountNumber`, `balance`) — currently showing a placeholder. All core infrastructure is ready.

**Pre-agreed decisions from exploration phase:**
1. Movement fields: `movementId`, `description`, `date: String`, `amount: Double` — positive=income (green `S/ +6.10`), negative=expense (red `S/ -10.00`)
2. Error → `ErrorDialog` + `InlineErrorItem` + unlimited retry (same as Accounts initial load)
3. Pull-to-refresh for movements; disabled while `isLoading || isRefreshing`
4. "Copiar" button shares ALL account info as plain text via `Intent.ACTION_SEND` (ShareSheet)
5. Header: account name, balance with currency prefix, account number + "Copiar" button
6. Session validated on Account Detail entry — same pattern as Accounts

**Account data source**: `AccountDetailNavArgs` fields received via `SavedStateHandle` in ViewModel. No shared mutable state.

## Goals / Non-Goals

**Goals:**
- Account Detail screen with complete MVI: `AccountDetailIntent`, `AccountDetailUiState`, `AccountDetailEffect`, `AccountDetailMutation`, `AccountDetailReducer`, `AccountDetailViewModel`
- Account header from `SavedStateHandle`: name, balance formatted with currency prefix, account number
- "Copiar" button emits `ShareAccountInfo` effect → composable triggers `Intent.ACTION_SEND`
- Load movements on entry via `GetMovementsUseCase`, 3-second simulated delay
- Movement list items: description (left), date below description, amount (right, colored by sign)
- Pull-to-refresh via `RefreshMovementsUseCase`
- Error: `ErrorDialog` ("Ha ocurrido un error, vuelve a intentarlo." / "Reintentar") + `InlineErrorItem` + unlimited retry
- Session validation on entry via `LaunchedEffect(Unit)`, redirect to Login if expired
- ≥80% test coverage on domain and presentation logic

**Non-Goals:**
- Movement filtering, search, or pagination
- Movement categories or icons
- Account balance history chart
- Transaction receipts or details drill-down

## Decisions

### D1: Account data from SavedStateHandle — no shared state

**Decision**: `AccountDetailViewModel` receives `SavedStateHandle` via Hilt injection. The four `AccountDetailNavArgs` fields are extracted from `SavedStateHandle` directly in the ViewModel constructor and stored as immutable properties. The `AccountDetailUiState` only carries movements-related state; the account header data is exposed as separate ViewModel properties (not in state, since it never changes).

**Rationale**: Account data is immutable for the lifetime of this screen. Putting it in state would require a mutation just to initialize it. Separate ViewModel properties are simpler and type-safe. `SavedStateHandle` survives process death.

### D2: Movement entity and display formatting

**Decision**:
- `Movement` domain entity: `movementId: String`, `description: String`, `date: String`, `amount: Double`
- Display: `currency + " " + sign + formatted amount` (e.g., `S/ +6.10`, `US$ -10.00`)
- Color: `MaterialTheme.colorScheme.tertiary` (green-ish) for positive, `MaterialTheme.colorScheme.error` for negative
- Date shown below description in `onSurfaceVariant` color
- `accountId` is used as the key for `FakeMovementsDataSource` (each account gets a deterministic set of movements)

### D3: MVI contracts

- `AccountDetailIntent`: `LoadMovements`, `RefreshMovements`, `RetryLoad`, `DismissError`, `ShareAccountInfo`
- `AccountDetailUiState`: `movements: List<Movement>`, `isLoading: Boolean`, `isRefreshing: Boolean`, `errorMessage: String?`, `showErrorDialog: Boolean`, `errorDialogConfig: ErrorDialogConfig?`
- `AccountDetailEffect`: `ShareText(text: String)`, `NavigateToLogin(message: String)`
- `AccountDetailMutation`: `SetLoading`, `SetRefreshing`, `SetMovements`, `SetLoadError`, `SetRefreshError`, `ClearError`, `ShowErrorDialog`
- `AccountDetailReducer`: pure state transitions, same structure as `AccountsReducer`

**Note**: `ErrorDialogConfig` is reused from `feature:accounts`. Since both features are separate modules, duplicate the data class in `feature:account-detail` or extract to `core:common`. Decision: duplicate to keep modules independent (no cross-feature dependency).

### D4: Share via Intent.ACTION_SEND — effect-driven

**Decision**: On `ShareAccountInfo` intent, the ViewModel emits `AccountDetailEffect.ShareText` with the formatted plain text:
```
Cuenta: {accountName}
Número: {accountNumber}
Moneda: {currency}
Saldo: {formattedBalance}
```
The composable collects this effect and launches `Intent.ACTION_SEND` with `type = "text/plain"`. The composable owns the `Context` — the ViewModel stays Android-framework-free.

### D5: FakeMovementsDataSource — realistic mock data

Each account receives a deterministic list of 6 movements with mixed positive/negative amounts and different descriptions. The data source uses `delay(3000)` on both `getMovements` and `refreshMovements`. The `accountId` parameter is accepted but ignored (all accounts return the same mock list for simplicity).

### D6: Session guard — identical to Accounts pattern

`AccountDetailViewModel.validateSession()` called from `LaunchedEffect(Unit)`. If invalid → emit `NavigateToLogin("Tu sesión ha expirado")`. If valid → `recordActivity()` + dispatch `LoadMovements`.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| `ErrorDialogConfig` duplicated across feature modules | Acceptable for module independence; could be moved to `core:common` later |
| `SavedStateHandle` field extraction uses string keys — fragile if route field names change | Route fields are stable; document keys as constants in ViewModel |
| `Intent.ACTION_SEND` requires `Context` in composable | Composable obtains via `LocalContext.current` — standard pattern, no ViewModel pollution |
