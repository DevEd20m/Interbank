## ADDED Requirements

### Requirement: FullScreenLoader displays a centered loading indicator
`core:ui` SHALL provide a `FullScreenLoader` composable that displays a fullscreen semi-transparent overlay with a centered circular progress indicator.

#### Scenario: Loader covers entire screen
- **WHEN** `FullScreenLoader` is composed with `isLoading = true`
- **THEN** it SHALL display a fullscreen overlay that blocks interaction with underlying content
- **THEN** it SHALL show a centered `CircularProgressIndicator`

#### Scenario: Loader is hidden when not loading
- **WHEN** `FullScreenLoader` is composed with `isLoading = false`
- **THEN** it SHALL NOT render the overlay or progress indicator

### Requirement: ErrorDialog displays configurable error messages
`core:ui` SHALL provide an `ErrorDialog` composable with configurable title, message, and button text/action.

#### Scenario: Error dialog shows message and action button
- **WHEN** `ErrorDialog` is composed with a message and button text
- **THEN** it SHALL display the message text
- **THEN** it SHALL display a button with the provided text
- **THEN** clicking the button SHALL invoke the provided callback

#### Scenario: Error dialog is dismissible
- **WHEN** the dialog's action button is clicked
- **THEN** the dialog SHALL dismiss after invoking the callback

### Requirement: InlineErrorItem displays error message in a list
`core:ui` SHALL provide an `InlineErrorItem` composable that renders an error message as a list item placeholder.

#### Scenario: Inline error shows message text
- **WHEN** `InlineErrorItem` is composed with a message
- **THEN** it SHALL display the error message centered within the available space
- **THEN** it SHALL use the theme's error styling
