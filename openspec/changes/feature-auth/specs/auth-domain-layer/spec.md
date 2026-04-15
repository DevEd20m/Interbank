## ADDED Requirements

### Requirement: LoginUseCase orchestrates authentication
`LoginUseCase` in `feature:auth/domain` SHALL receive `AuthRepository` via constructor injection and expose `suspend operator fun invoke(username: String, password: String): OperationResult<Unit>`.

#### Scenario: Non-empty credentials are forwarded to repository
- **WHEN** `loginUseCase("userTest1", "passTest1")` is invoked
- **THEN** it SHALL call `authRepository.login("userTest1", "passTest1")`
- **THEN** it SHALL return the repository's `OperationResult`

### Requirement: LoginUseCase validates non-empty fields before calling repository
`LoginUseCase` SHALL check that both username and password are non-blank before calling the repository. If either is blank, it SHALL return `OperationResult.Error` with an appropriate message without calling the repository.

#### Scenario: Empty username returns error without calling repository
- **WHEN** `loginUseCase("", "passTest1")` is invoked
- **THEN** it SHALL return `OperationResult.Error` with message indicating username is required
- **THEN** it SHALL NOT call `authRepository.login()`

#### Scenario: Empty password returns error without calling repository
- **WHEN** `loginUseCase("userTest1", "")` is invoked
- **THEN** it SHALL return `OperationResult.Error` with message indicating password is required
- **THEN** it SHALL NOT call `authRepository.login()`

#### Scenario: Both fields blank returns error
- **WHEN** `loginUseCase("", "")` is invoked
- **THEN** it SHALL return `OperationResult.Error` with message indicating fields are required
- **THEN** it SHALL NOT call `authRepository.login()`

### Requirement: LoginUseCase is independently testable
`LoginUseCase` SHALL be testable with a mock `AuthRepository`, without Hilt, Android framework, or UI dependencies.

#### Scenario: Unit test verifies use case logic
- **WHEN** `LoginUseCase` is instantiated with a mock `AuthRepository`
- **THEN** tests SHALL verify validation behavior and repository delegation independently
