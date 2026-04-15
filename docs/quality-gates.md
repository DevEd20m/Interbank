# Quality Gates

## Mandatory acceptance criteria
- Minimum test coverage: 80%
- All business-critical code must be unit tested
- Session expiration logic must be tested
- Login success and failure flows must be tested
- Accounts initial load success and failure must be tested
- Accounts refresh failure handling must be tested
- Account detail and movements logic must be testable
- Every feature must be testable in isolation
- Build must be maintainable and reviewable for interview discussion

## Testability rules
- No business logic directly inside composables
- ViewModels must be testable in isolation
- Reducers must be testable in isolation
- Use cases must be testable in isolation
- Repositories and data sources must be replaceable by fakes or mocks
- Time-based session validation must use a clock abstraction
- MVI state transitions must be deterministic and testable

## Code clarity rules
- Class names must be explicit and domain-oriented
- Function names must describe intent
- Variable names must be descriptive and unambiguous
- Avoid generic names like `data`, `item`, `value`, `manager`, or `handler` unless the context is precise
- Prefer explicit types in public APIs, state holders, contracts, reducers, mappers, repositories, use cases, and dependency injection providers
- Use local type inference only when the type is obvious
- Classes must have a single clear responsibility
- Functions should stay small and readable

## Security / hardening rules
- Release builds must enable ProGuard / R8
- Sensitive classes must be reviewed for obfuscation / hardening
- DexGuard configuration must be included if available in the environment
- If DexGuard cannot be executed in the current environment, document the exact intended integration, protected scope, and target classes
- Security hardening decisions must be explicit in the README

## Definition of done
- Feature implemented
- Tests passing
- Coverage threshold met
- README updated
- Architecture rationale explained
- MVI contracts are explicit and understandable
- Module boundaries are respected