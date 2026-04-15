## ADDED Requirements

### Requirement: Login screen displays username and password fields with a login button
The login screen SHALL display an `InterbankTextField` for username, an `InterbankTextField` for password (with visual transformation for masking), and an `InterbankButton` labeled "Iniciar sesión".

#### Scenario: Login screen initial state
- **WHEN** the login screen is displayed
- **THEN** the username field SHALL be empty
- **THEN** the password field SHALL be empty
- **THEN** the login button SHALL be disabled
- **THEN** no error messages SHALL be visible

### Requirement: Login button is reactive and only enabled when acceptance criteria are met
The login button SHALL be disabled by default and SHALL only become enabled when **both** username and password fields contain at least one character. The button SHALL return to disabled state if either field is cleared back to empty.

#### Scenario: Button enables when both fields have input
- **WHEN** the user has typed at least one character in both the username and password fields
- **THEN** the login button SHALL be enabled

#### Scenario: Button stays disabled when only one field has input
- **WHEN** the user has typed in the username field but the password field is empty
- **THEN** the login button SHALL remain disabled
- **WHEN** the user has typed in the password field but the username field is empty
- **THEN** the login button SHALL remain disabled

#### Scenario: Button disables when a field is cleared
- **WHEN** the login button is enabled (both fields non-empty)
- **THEN** the user clears the username field
- **THEN** the login button SHALL become disabled

### Requirement: Username and password fields reject emojis and unsupported special characters
Both input fields SHALL silently filter out any characters not matching the allowed set `[a-zA-Z0-9@._&]`. Invalid characters SHALL NOT appear in the field.

#### Scenario: User types an emoji in the username field
- **WHEN** the user types "user😀name" in the username field
- **THEN** the field SHALL display "username" (emoji silently dropped)

#### Scenario: User types allowed special characters
- **WHEN** the user types "User@test" in the username field
- **THEN** the field SHALL display "User@test" (all characters allowed)

#### Scenario: User types unsupported special characters
- **WHEN** the user types "user#name!" in the username field
- **THEN** the field SHALL display "username" (# and ! are not in the allowed set)

### Requirement: Login button triggers authentication with fullscreen loader
When the user taps the login button, the system SHALL display a `FullScreenLoader` for the duration of the authentication request (simulated 3-second delay).

#### Scenario: User submits valid credentials
- **WHEN** the user enters "userTest1" and "passTest1" and taps login
- **THEN** a fullscreen loader SHALL appear
- **THEN** after approximately 3 seconds, the loader SHALL disappear
- **THEN** the user SHALL be navigated to the Accounts screen

#### Scenario: User submits invalid credentials
- **WHEN** the user enters "wrongUser" and "wrongPass" and taps login
- **THEN** a fullscreen loader SHALL appear
- **THEN** after approximately 3 seconds, the loader SHALL disappear
- **THEN** an error message "Usuario y/o contraseña incorrectos" SHALL be displayed

### Requirement: Login error is displayed as a dialog or inline message
On authentication failure, the screen SHALL display the error message "Usuario y/o contraseña incorrectos". The error SHALL be clearable when the user modifies either input field.

#### Scenario: Error clears when user modifies credentials
- **WHEN** an authentication error is displayed
- **THEN** the user modifies the username or password field
- **THEN** the error message SHALL be cleared

### Requirement: Login screen follows MVI pattern
The login screen SHALL use `LoginIntent`, `LoginUiState`, `LoginEffect`, `LoginMutation`, `LoginReducer`, and `LoginViewModel` following the project's MVI architecture.

#### Scenario: UI dispatches intents and renders from state
- **WHEN** the user interacts with the login screen
- **THEN** the composable SHALL dispatch `LoginIntent` instances via `viewModel.processIntent()`
- **THEN** the composable SHALL render UI exclusively from `LoginUiState`
- **THEN** the composable SHALL NOT contain business logic

### Requirement: Navigation to Accounts on successful login
On successful authentication, the `LoginViewModel` SHALL emit a `LoginEffect.NavigateToAccounts` effect. The screen composable SHALL collect this effect and navigate to `Route.Accounts`.

#### Scenario: Successful login navigates to Accounts
- **WHEN** authentication succeeds
- **THEN** `LoginEffect.NavigateToAccounts` SHALL be emitted
- **THEN** the NavHost SHALL navigate to the Accounts screen
- **THEN** the Login screen SHALL be removed from the back stack (user cannot press back to return to login)
