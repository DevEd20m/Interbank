## ADDED Requirements

### Requirement: Movement domain entity defines movement data model
`feature:account-detail/domain` SHALL define a `Movement` data class: `movementId: String`, `description: String`, `date: String`, `amount: Double`.

#### Scenario: Movement entity used across all layers
- **WHEN** data is retrieved from the data source
- **THEN** it SHALL be mapped to `Movement` entities before reaching domain or presentation

### Requirement: MovementsDataSource interface defines retrieval contracts
`feature:account-detail/data` SHALL define a `MovementsDataSource` interface:
- `suspend fun getMovements(accountId: String): OperationResult<List<Movement>>`
- `suspend fun refreshMovements(accountId: String): OperationResult<List<Movement>>`

#### Scenario: Data source interface is consumed by MovementsRepository
- **WHEN** the repository needs to fetch or refresh movements
- **THEN** it SHALL call the data source without knowing the implementation

### Requirement: FakeMovementsDataSource provides realistic mock movements
`FakeMovementsDataSource` SHALL implement `MovementsDataSource` and return a list of 6 mock `Movement` objects after `delay(3000)`, covering both positive and negative amounts and varying descriptions. Both `getMovements` and `refreshMovements` apply the delay.

#### Scenario: getMovements returns 6 movements after delay
- **WHEN** `getMovements(accountId)` is called
- **THEN** it SHALL suspend for approximately 3 seconds
- **THEN** it SHALL return `OperationResult.Success` with 6 movements

#### Scenario: Mock movements include both positive and negative amounts
- **WHEN** movements are loaded
- **THEN** at least one movement SHALL have a positive `amount`
- **THEN** at least one movement SHALL have a negative `amount`

### Requirement: MovementsRepository wraps data source
`MovementsRepository` SHALL delegate `getMovements` and `refreshMovements` to `MovementsDataSource`.

#### Scenario: Repository delegates to data source
- **WHEN** either method is called on the repository
- **THEN** it SHALL delegate to the data source and return its result

### Requirement: Account detail data layer provides via Hilt
A Hilt module SHALL bind `MovementsDataSource` to `FakeMovementsDataSource`.

#### Scenario: Hilt provides FakeMovementsDataSource
- **WHEN** the application requests a `MovementsDataSource` instance
- **THEN** Hilt SHALL provide a `FakeMovementsDataSource` instance
