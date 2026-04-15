# Engineering Guidelines

## Mandatory architecture
- Kotlin
- Jetpack Compose for presentation
- Multi-module architecture by features
- Explicit Clean Architecture inside each feature
- Hilt for dependency injection
- MVI for presentation state management
- Repository pattern
- Data sources in data layer
- Use cases in domain layer
- SOLID principles
- Reusable composables for shared UI
- Release hardening with ProGuard / R8
- DexGuard integration is mandatory if license and tooling are available in the current environment

## Mandatory presentation model
- Do not use classic MVVM as the presentation pattern
- Presentation must follow MVI
- Each feature must define:
  - Intent
  - UiState
  - UiEffect
  - Reducer
  - ViewModel
- ViewModel must be used only as the lifecycle-aware host for MVI state, intent processing, and side effects
- UI must render from state and dispatch intents, not contain business logic

## Module direction
- `app`
- `core:common`
- `core:ui`
- `core:designsystem`
- `core:navigation`
- `core:testing`
- `feature:auth`
- `feature:accounts`
- `feature:account-detail`

## Feature internal structure
Each feature module must contain its own internal layers:
- `presentation`
- `domain`
- `data`

Example:
- `feature:auth:presentation`
- `feature:auth:domain`
- `feature:auth:data`

or, if implemented as a single feature module, it must still contain:
- `presentation/`
- `domain/`
- `data/`

## Architectural intent
- Every layer must be independently testable
- Business rules must live outside the UI layer
- UI must depend on state + intent + effect contracts
- Navigation and session validation should be easy to reason about
- Avoid hidden coupling between features
- Prefer feature isolation over global package grouping

## Code quality principles
- Clear, intention-revealing names
- Small, focused classes
- Single responsibility per class
- Small functions with understandable names
- Avoid ambiguous abbreviations
- Prefer explicit return types in public APIs and important contracts
- Prefer explicit types in state holders, reducers, contracts, mappers, repositories, use cases, and dependency injection providers
- Local type inference is allowed only when the type is obvious
- Keep composables reusable and side-effect aware
- Avoid generic names like `data`, `value`, `item`, `manager`, or `model` unless the context is precise