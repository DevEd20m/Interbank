## ADDED Requirements

### Requirement: Account domain entity defines the account data model
`feature:accounts/domain` SHALL define an `Account` data class with fields: `accountId: String`, `accountName: String`, `accountNumber: String`, `balance: Double`, `currency: String`.

#### Scenario: Account entity is used across all layers of feature:accounts
- **WHEN** data is retrieved from the data source
- **THEN** it SHALL be mapped to `Account` domain entities before reaching the domain or presentation layer

### Requirement: AccountsDataSource interface defines retrieval contracts
`feature:accounts/data` SHALL define an `AccountsDataSource` interface with:
- `suspend fun getAccounts(): OperationResult<List<Account>>`
- `suspend fun refreshAccounts(): OperationResult<List<Account>>`

#### Scenario: Data source interface is consumed by AccountsRepository
- **WHEN** the repository needs to fetch or refresh accounts
- **THEN** it SHALL call the data source without knowing the implementation

### Requirement: FakeAccountsDataSource provides mock data with delay
`FakeAccountsDataSource` SHALL implement `AccountsDataSource` and return a fixed list of 5 mock `Account` objects after `delay(3000)` for both `getAccounts()` and `refreshAccounts()`. The mock list SHALL cover:
1. `ACC-001` — Cuenta Corriente, `1234567890`, PEN 5,250.75 (high positive)
2. `ACC-002` — Cuenta de Ahorros, `9876543210`, PEN 120.00 (low positive)
3. `ACC-003` — Cuenta Empresarial, `5555000111`, USD 0.00 (zero balance)
4. `ACC-004` — Cuenta Digital, `3333444455`, PEN -85.50 (negative/overdrawn)
5. `ACC-005` — Cuenta Sueldo, `1111222233`, PEN 2,800.00 (mid positive)

#### Scenario: getAccounts returns all 5 accounts after delay
- **WHEN** `getAccounts()` is called
- **THEN** it SHALL suspend for approximately 3 seconds
- **THEN** it SHALL return `OperationResult.Success` containing all 5 mock accounts

#### Scenario: refreshAccounts returns the same list after delay
- **WHEN** `refreshAccounts()` is called
- **THEN** it SHALL suspend for approximately 3 seconds
- **THEN** it SHALL return `OperationResult.Success` containing the same 5 mock accounts

### Requirement: AccountsRepository wraps data source
`AccountsRepository` SHALL receive `AccountsDataSource` via constructor injection and expose:
- `suspend fun getAccounts(): OperationResult<List<Account>>`
- `suspend fun refreshAccounts(): OperationResult<List<Account>>`

delegating each call to the data source.

#### Scenario: Repository delegates to data source
- **WHEN** `getAccounts()` or `refreshAccounts()` is called on the repository
- **THEN** it SHALL delegate to the corresponding data source method and return its result

### Requirement: Accounts data layer dependencies are provided via Hilt
A Hilt module in `feature:accounts` SHALL bind `AccountsDataSource` to `FakeAccountsDataSource` and make `AccountsRepository` injectable.

#### Scenario: Hilt provides AccountsDataSource as FakeAccountsDataSource
- **WHEN** the application requests an `AccountsDataSource` instance
- **THEN** Hilt SHALL provide a `FakeAccountsDataSource` instance
