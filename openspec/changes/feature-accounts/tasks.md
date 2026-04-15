## 1. Domain Models (feature:accounts/domain)

- [x] 1.1 Create `Account` data class: `accountId: String`, `accountName: String`, `accountNumber: String`, `balance: Double`, `currency: String`

## 2. Data Layer (feature:accounts/data)

- [x] 2.1 Create `AccountsDataSource` interface with `suspend fun getAccounts(): OperationResult<List<Account>>` and `suspend fun refreshAccounts(): OperationResult<List<Account>>`
- [x] 2.2 Create `FakeAccountsDataSource` implementing `AccountsDataSource` — `delay(3000)` on both methods, returns fixed list of 5 mock accounts covering high positive, low positive, zero, negative, and mid positive balances
- [x] 2.3 Create `AccountsRepository` with constructor-injected `AccountsDataSource`, delegating `getAccounts()` and `refreshAccounts()` to the data source
- [x] 2.4 Create `AccountsDataModule` Hilt module binding `AccountsDataSource` to `FakeAccountsDataSource`

## 3. Domain Layer (feature:accounts/domain)

- [x] 3.1 Create `GetAccountsUseCase` with constructor-injected `AccountsRepository`, `suspend operator fun invoke(): OperationResult<List<Account>>` delegating to `getAccounts()`
- [x] 3.2 Create `RefreshAccountsUseCase` with constructor-injected `AccountsRepository`, `suspend operator fun invoke(): OperationResult<List<Account>>` delegating to `refreshAccounts()`

## 4. MVI Contracts (feature:accounts/presentation)

- [x] 4.1 Create `AccountsIntent` sealed interface: `LoadAccounts`, `RefreshAccounts`, `SelectAccount(account: Account)`, `RetryLoad`, `DismissError`
- [x] 4.2 Create `ErrorDialogConfig` data class: `title: String?`, `message: String`, `buttonText: String`
- [x] 4.3 Create `AccountsUiState` data class: `accounts: List<Account>`, `isLoading: Boolean`, `isRefreshing: Boolean`, `errorMessage: String?`, `showErrorDialog: Boolean`, `errorDialogConfig: ErrorDialogConfig?` — with sensible defaults
- [x] 4.4 Create `AccountsEffect` sealed interface: `NavigateToDetail(account: Account)`, `NavigateToLogin(message: String)`
- [x] 4.5 Create `AccountsMutation` sealed interface: `SetLoading(isLoading: Boolean)`, `SetRefreshing(isRefreshing: Boolean)`, `SetAccounts(accounts: List<Account>)`, `SetInitialLoadError(message: String)`, `SetRefreshError(message: String)`, `ClearError`, `ShowErrorDialog(config: ErrorDialogConfig)`
- [x] 4.6 Create `AccountsReducer` implementing `Reducer<AccountsUiState, AccountsMutation>` with pure state transitions for every mutation

## 5. ViewModel (feature:accounts/presentation)

- [x] 5.1 Create `AccountsViewModel` extending `MviViewModel<AccountsUiState, AccountsIntent, AccountsEffect>` with `@HiltViewModel` — inject `GetAccountsUseCase`, `RefreshAccountsUseCase`, `SessionManager`, `AccountsReducer`
- [x] 5.2 Implement `validateSession()` — if invalid emit `NavigateToLogin("Tu sesión ha expirado")`, if valid call `recordActivity()` then dispatch `LoadAccounts`
- [x] 5.3 Implement `handleIntent` for `LoadAccounts` — set loading, call `GetAccountsUseCase`, on success set accounts, on error set initial load error state + show error dialog config ("Ha ocurrido un error, vuelve a intentarlo." / "Reintentar")
- [x] 5.4 Implement `handleIntent` for `RefreshAccounts` — guard: ignore if `isLoading || isRefreshing`, set refreshing, call `RefreshAccountsUseCase`, on success set accounts + clear refresh flag, on error set refresh error state + show error dialog config ("Vuelve a intentarlo" / "Aceptar")
- [x] 5.5 Implement `handleIntent` for `SelectAccount` — emit `NavigateToDetail(account)`
- [x] 5.6 Implement `handleIntent` for `RetryLoad` — clear error dialog, dispatch `LoadAccounts`
- [x] 5.7 Implement `handleIntent` for `DismissError` — clear error dialog state

## 6. Accounts Screen Composable (feature:accounts/presentation)

- [x] 6.1 Create `AccountsScreen` composable receiving `viewModel: AccountsViewModel` (via `hiltViewModel()`), `onNavigateToDetail: (Account) -> Unit`, `onNavigateToLogin: (String) -> Unit`
- [x] 6.2 Call `viewModel.validateSession()` in `LaunchedEffect(Unit)` on composition
- [x] 6.3 Collect `AccountsEffect` — map `NavigateToDetail` to `onNavigateToDetail` callback, map `NavigateToLogin` to `onNavigateToLogin` callback
- [x] 6.4 Implement `FullScreenLoader` controlled by `uiState.isLoading`
- [x] 6.5 Implement pull-to-refresh wrapping the account list — refresh gesture disabled when `uiState.isLoading || uiState.isRefreshing`
- [x] 6.6 Implement lazy account list using `InterbankCard` per account, dispatching `SelectAccount(account)` on tap — show account name, number, balance, and currency
- [x] 6.7 Implement `InlineErrorItem` shown when `uiState.errorMessage != null` and account list is empty
- [x] 6.8 Implement `ErrorDialog` shown when `uiState.showErrorDialog && uiState.errorDialogConfig != null` — button action dispatches `RetryLoad` or `DismissError` based on `errorDialogConfig`

## 7. App Wiring (app module)

- [x] 7.1 Replace `PlaceholderScreen("Accounts")` in `MainActivity` NavHost with `AccountsScreen`, passing `onNavigateToDetail` lambda that maps `Account` to `Route.AccountDetail(...)` and calls `navController.navigate()`
- [x] 7.2 Pass `onNavigateToLogin` lambda to `AccountsScreen` that navigates to `Route.Login` clearing the back stack and passes the message for display

## 8. Unit Tests

- [x] 8.1 Write unit tests for `GetAccountsUseCase` — delegates to repository, propagates Success and Error results
- [x] 8.2 Write unit tests for `RefreshAccountsUseCase` — delegates to repository, propagates Success and Error results
- [x] 8.3 Write unit tests for `AccountsReducer` — every mutation produces correct state transition, deterministic
- [x] 8.4 Write unit tests for `AccountsViewModel` — valid session loads accounts, expired session emits NavigateToLogin, LoadAccounts success sets accounts, LoadAccounts failure shows correct dialog config, RefreshAccounts ignored while loading, RefreshAccounts success updates list, RefreshAccounts failure shows correct dialog config, RetryLoad re-dispatches load, DismissError clears dialog
- [x] 8.5 Write unit tests for `FakeAccountsDataSource` — returns all 5 accounts, covers all balance cases, delay is applied

## 9. Verification

- [x] 9.1 Run `./gradlew :feature:accounts:testDebugUnitTest` to verify all tests pass
- [x] 9.2 Run `./gradlew build` to verify full project compiles
