## ADDED Requirements

### Requirement: Routes are defined as a sealed class in core:navigation
`core:navigation` SHALL define a `Route` sealed class (or sealed interface) with entries for each screen:
- `Route.Login` — no arguments
- `Route.Accounts` — no arguments
- `Route.AccountDetail` — accepts an `AccountDetailNavArgs` data class as its navigation argument

#### Scenario: Route.Login has no arguments
- **WHEN** navigating to `Route.Login`
- **THEN** no arguments SHALL be required

### Requirement: AccountDetailNavArgs provides a typed navigation contract
`core:navigation` SHALL define an `AccountDetailNavArgs` data class containing `accountId: String`, `accountName: String`, `accountNumber: String`, and `balance: Double`. This model is the single typed contract for passing account data to the detail screen.

#### Scenario: Route.AccountDetail carries AccountDetailNavArgs
- **WHEN** navigating to `Route.AccountDetail`
- **THEN** an `AccountDetailNavArgs` instance SHALL be serialized into the navigation arguments
- **THEN** the destination ViewModel SHALL recover the `AccountDetailNavArgs` via `SavedStateHandle`

### Requirement: Navigation uses Jetpack Navigation Compose
The `app` module SHALL set up a `NavHost` with Jetpack Navigation Compose, registering composable destinations for each `Route`.

#### Scenario: NavHost registers all routes
- **WHEN** the app is launched
- **THEN** the `NavHost` SHALL have registered destinations for Login, Accounts, and Account Detail

### Requirement: Account detail receives data via AccountDetailNavArgs not shared mutable state
Account detail screen SHALL receive its data exclusively through an `AccountDetailNavArgs` instance recovered via `SavedStateHandle`. No shared mutable global state (singletons, shared ViewModels) SHALL be used to pass account data between screens.

#### Scenario: Account detail ViewModel reads AccountDetailNavArgs from SavedStateHandle
- **WHEN** the Account Detail ViewModel is created
- **THEN** it SHALL read an `AccountDetailNavArgs` instance from `SavedStateHandle`
- **THEN** it SHALL NOT depend on any shared mutable state holder
