## ADDED Requirements

### Requirement: AuthDataSource interface defines the login contract
The `feature:auth` data layer SHALL define an `AuthDataSource` interface with a single suspend function: `suspend fun login(username: String, password: String): OperationResult<Unit>`.

#### Scenario: AuthDataSource interface is consumed by AuthRepository
- **WHEN** the `AuthRepository` needs to perform authentication
- **THEN** it SHALL call `AuthDataSource.login()` without knowing the implementation details

### Requirement: FakeAuthDataSource implements mock authentication
`FakeAuthDataSource` SHALL implement `AuthDataSource` and:
1. Apply a `delay(3000)` to simulate network latency
2. Check the provided credentials against exactly 3 valid pairs:
   - `userTest1` / `passTest1`
   - `User@test` / `TestPass_`
   - `user123&` / `123456`
3. Return `OperationResult.Success(Unit)` if credentials match
4. Return `OperationResult.Error("Usuario y/o contraseña incorrectos")` if credentials do not match

#### Scenario: Valid credentials succeed after delay
- **WHEN** `login("userTest1", "passTest1")` is called
- **THEN** the function SHALL suspend for approximately 3 seconds
- **THEN** it SHALL return `OperationResult.Success(Unit)`

#### Scenario: Invalid credentials fail after delay
- **WHEN** `login("wrong", "wrong")` is called
- **THEN** the function SHALL suspend for approximately 3 seconds
- **THEN** it SHALL return `OperationResult.Error("Usuario y/o contraseña incorrectos")`

#### Scenario: All three valid credential pairs are accepted
- **WHEN** `login` is called with each of the 3 valid credential pairs
- **THEN** each call SHALL return `OperationResult.Success(Unit)`

### Requirement: AuthRepository wraps AuthDataSource
`AuthRepository` SHALL receive `AuthDataSource` via constructor injection and expose `suspend fun login(username: String, password: String): OperationResult<Unit>` that delegates to the data source.

#### Scenario: Repository delegates to data source
- **WHEN** `authRepository.login(username, password)` is called
- **THEN** it SHALL delegate to `authDataSource.login(username, password)` and return its result

### Requirement: Auth data layer dependencies are provided via Hilt
A Hilt module in `feature:auth` SHALL provide:
- `AuthDataSource` bound to `FakeAuthDataSource`
- `AuthRepository` injectable via constructor injection

#### Scenario: Hilt provides AuthDataSource as FakeAuthDataSource
- **WHEN** the application requests an `AuthDataSource` instance
- **THEN** Hilt SHALL provide a `FakeAuthDataSource` instance
