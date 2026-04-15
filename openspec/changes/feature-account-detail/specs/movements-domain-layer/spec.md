## ADDED Requirements

### Requirement: GetMovementsUseCase fetches the movements list
`GetMovementsUseCase` SHALL receive `MovementsRepository` and expose `suspend operator fun invoke(accountId: String): OperationResult<List<Movement>>` delegating to `getMovements(accountId)`.

#### Scenario: Use case delegates to repository
- **WHEN** `getMovementsUseCase(accountId)` is invoked
- **THEN** it SHALL call `movementsRepository.getMovements(accountId)` and return the result

### Requirement: RefreshMovementsUseCase refreshes movements
`RefreshMovementsUseCase` SHALL expose `suspend operator fun invoke(accountId: String): OperationResult<List<Movement>>` delegating to `refreshMovements(accountId)`.

#### Scenario: Refresh use case delegates to repository
- **WHEN** `refreshMovementsUseCase(accountId)` is invoked
- **THEN** it SHALL call `movementsRepository.refreshMovements(accountId)` and return the result

### Requirement: Domain use cases are independently testable
Both use cases SHALL be testable with mock repositories without Android framework dependencies.

#### Scenario: Unit tests verify delegation
- **WHEN** each use case is instantiated with a mock repository
- **THEN** tests SHALL verify the correct repository method is called and result returned
