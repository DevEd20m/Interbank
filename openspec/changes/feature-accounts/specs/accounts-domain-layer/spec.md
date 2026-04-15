## ADDED Requirements

### Requirement: GetAccountsUseCase fetches the account list
`GetAccountsUseCase` in `feature:accounts/domain` SHALL receive `AccountsRepository` via constructor injection and expose `suspend operator fun invoke(): OperationResult<List<Account>>` delegating to `accountsRepository.getAccounts()`.

#### Scenario: Use case delegates to repository for initial load
- **WHEN** `getAccountsUseCase()` is invoked
- **THEN** it SHALL call `accountsRepository.getAccounts()`
- **THEN** it SHALL return the repository's `OperationResult` unmodified

### Requirement: RefreshAccountsUseCase refreshes the account list
`RefreshAccountsUseCase` in `feature:accounts/domain` SHALL receive `AccountsRepository` via constructor injection and expose `suspend operator fun invoke(): OperationResult<List<Account>>` delegating to `accountsRepository.refreshAccounts()`.

#### Scenario: Use case delegates to repository for refresh
- **WHEN** `refreshAccountsUseCase()` is invoked
- **THEN** it SHALL call `accountsRepository.refreshAccounts()`
- **THEN** it SHALL return the repository's `OperationResult` unmodified

### Requirement: Domain use cases are independently testable
Both use cases SHALL be testable with mock repositories, without Hilt, Android framework, or UI dependencies.

#### Scenario: Unit test verifies delegation
- **WHEN** each use case is instantiated with a mock `AccountsRepository`
- **THEN** tests SHALL verify the correct repository method is called and the result is returned as-is
