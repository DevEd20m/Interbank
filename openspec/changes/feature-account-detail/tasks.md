## 1. Domain Models (feature:account-detail/domain)

- [x] 1.1 Create `Movement` data class: `movementId: String`, `description: String`, `date: String`, `amount: Double`

## 2. Data Layer (feature:account-detail/data)

- [x] 2.1 Create `MovementsDataSource` interface: `suspend fun getMovements(accountId: String): OperationResult<List<Movement>>` and `suspend fun refreshMovements(accountId: String): OperationResult<List<Movement>>`
- [x] 2.2 Create `FakeMovementsDataSource` — `delay(3000)` on both methods, returns 6 mock movements with mixed positive/negative amounts and varied descriptions (e.g., Transferencia, Plin, Yape, Retiro, Depósito, Pago de servicio)
- [x] 2.3 Create `MovementsRepository` with constructor-injected `MovementsDataSource`, delegating both methods
- [x] 2.4 Create `MovementsDataModule` Hilt module binding `MovementsDataSource` to `FakeMovementsDataSource`

## 3. Domain Layer (feature:account-detail/domain)

- [x] 3.1 Create `GetMovementsUseCase` with `suspend operator fun invoke(accountId: String): OperationResult<List<Movement>>` delegating to `getMovements`
- [x] 3.2 Create `RefreshMovementsUseCase` with `suspend operator fun invoke(accountId: String): OperationResult<List<Movement>>` delegating to `refreshMovements`

## 4. MVI Contracts (feature:account-detail/presentation)

- [x] 4.1 Create `AccountDetailIntent` sealed interface: `LoadMovements`, `RefreshMovements`, `RetryLoad`, `DismissError`, `ShareAccountInfo`
- [x] 4.2 Create `ErrorDialogConfig` data class (local copy): `title: String?`, `message: String`, `buttonText: String`
- [x] 4.3 Create `AccountDetailUiState` data class: `movements: List<Movement>`, `isLoading: Boolean`, `isRefreshing: Boolean`, `errorMessage: String?`, `showErrorDialog: Boolean`, `errorDialogConfig: ErrorDialogConfig?`
- [x] 4.4 Create `AccountDetailEffect` sealed interface: `ShareText(text: String)`, `NavigateToLogin(message: String)`
- [x] 4.5 Create `AccountDetailMutation` sealed interface: `SetLoading`, `SetRefreshing`, `SetMovements`, `SetLoadError`, `SetRefreshError`, `ClearError`, `ShowErrorDialog`
- [x] 4.6 Create `AccountDetailReducer` implementing `Reducer<AccountDetailUiState, AccountDetailMutation>`

## 5. ViewModel (feature:account-detail/presentation)

- [x] 5.1 Create `AccountDetailViewModel` with `@HiltViewModel` + `SavedStateHandle` injection — extract `accountId`, `accountName`, `accountNumber`, `balance` as immutable properties; inject `GetMovementsUseCase`, `RefreshMovementsUseCase`, `SessionManager`, `AccountDetailReducer`
- [x] 5.2 Implement `validateSession()` — if invalid emit `NavigateToLogin("Tu sesión ha expirado")`, if valid call `recordActivity()` then dispatch `LoadMovements`
- [x] 5.3 Implement `handleIntent` for `LoadMovements` — set loading, call `GetMovementsUseCase(accountId)`, on success set movements, on error set load error + show dialog ("Ha ocurrido un error, vuelve a intentarlo." / "Reintentar")
- [x] 5.4 Implement `handleIntent` for `RefreshMovements` — guard `isLoading || isRefreshing`, set refreshing, call `RefreshMovementsUseCase(accountId)`, on success set movements, on error set refresh error + show dialog ("Vuelve a intentarlo" / "Aceptar")
- [x] 5.5 Implement `handleIntent` for `RetryLoad` — clear error + re-dispatch `LoadMovements`
- [x] 5.6 Implement `handleIntent` for `DismissError` — clear error dialog
- [x] 5.7 Implement `handleIntent` for `ShareAccountInfo` — build share text and emit `ShareText` effect
- [x] 5.8 Expose `formattedBalance: String` computed from `currency` (from `Route.AccountDetail`) and `balance`

## 6. Account Detail Screen Composable (feature:account-detail/presentation)

- [x] 6.1 Create `AccountDetailScreen` composable receiving `navArgs: Route.AccountDetail`, `onNavigateToLogin: (String) -> Unit`, `onNavigateBack: () -> Unit`, `viewModel: AccountDetailViewModel`
- [x] 6.2 Call `viewModel.validateSession()` in `LaunchedEffect(Unit)`
- [x] 6.3 Collect `AccountDetailEffect` — `ShareText` → launch `Intent.ACTION_SEND` via `LocalContext.current`, `NavigateToLogin` → invoke `onNavigateToLogin` callback
- [x] 6.4 Implement account header card: account name, formatted balance, account number, "Copiar" button dispatching `ShareAccountInfo`
- [x] 6.5 Implement `FullScreenLoader` controlled by `uiState.isLoading`
- [x] 6.6 Implement pull-to-refresh wrapping movements list — disabled when `isLoading || isRefreshing`
- [x] 6.7 Implement lazy movements list: each row shows description (left), date below description, amount right-aligned colored by sign
- [x] 6.8 Implement `InlineErrorItem` when `errorMessage != null` and movements list is empty
- [x] 6.9 Implement `ErrorDialog` driven by `errorDialogConfig` — "Reintentar" dispatches `RetryLoad`, "Aceptar" dispatches `DismissError`
- [x] 6.10 Add back navigation via top app bar back button dispatching `onNavigateBack`

## 7. App Wiring

- [x] 7.1 Replace `PlaceholderScreen("Account Detail: ...")` in `MainActivity` with `AccountDetailScreen`, passing `navArgs`, `onNavigateToLogin` (clears stack to Login), `onNavigateBack` (`navController.popBackStack()`)

## 8. Unit Tests

- [x] 8.1 Write unit tests for `GetMovementsUseCase` — delegates to repository, propagates Success and Error
- [x] 8.2 Write unit tests for `RefreshMovementsUseCase` — delegates to repository, propagates Success and Error
- [x] 8.3 Write unit tests for `AccountDetailReducer` — every mutation produces correct state transition
- [x] 8.4 Write unit tests for `AccountDetailViewModel` — valid session loads movements, expired session emits NavigateToLogin, load success, load failure shows correct dialog, refresh ignored while loading, refresh failure shows Aceptar dialog, retry re-dispatches load, dismiss clears dialog, ShareAccountInfo emits ShareText with all account fields
- [x] 8.5 Write unit tests for `FakeMovementsDataSource` — 6 movements, positive and negative amounts present

## 9. Verification

- [x] 9.1 Run `./gradlew :feature:account-detail:testDebugUnitTest`
- [x] 9.2 Run `./gradlew build` to verify full project compiles
