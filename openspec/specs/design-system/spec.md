## ADDED Requirements

### Requirement: Interbank theme provides custom Material 3 styling
`core:designsystem` SHALL define an `InterbankTheme` composable that provides a custom `ColorScheme`, `Typography`, and `Shapes` configuration.

#### Scenario: App uses Interbank theme
- **WHEN** the app is launched
- **THEN** all screens SHALL render inside `InterbankTheme`
- **THEN** Material 3 components SHALL use the custom color scheme, typography, and shapes

### Requirement: Color palette reflects banking brand identity
The color scheme SHALL define at minimum: `primary`, `onPrimary`, `secondary`, `background`, `surface`, `error`, and `onError` colors suitable for a banking application (professional, trustworthy palette).

#### Scenario: Light theme colors are defined
- **WHEN** the light `ColorScheme` is used
- **THEN** all required color slots SHALL have explicitly defined values

### Requirement: Typography uses readable professional fonts
Typography SHALL define at minimum: `headlineLarge`, `headlineMedium`, `bodyLarge`, `bodyMedium`, `labelMedium`, and `labelSmall` text styles.

#### Scenario: Typography is consistently applied
- **WHEN** any text is rendered in the app
- **THEN** it SHALL use a style from the defined `Typography` object

### Requirement: Reusable composable components are available
`core:designsystem` SHALL provide the following reusable composables:
- `InterbankButton`: Styled primary action button
- `InterbankTextField`: Styled text input field with error state support
- `InterbankCard`: Styled card container for list items

#### Scenario: InterbankButton renders with theme styling
- **WHEN** `InterbankButton` is composed with a label and onClick
- **THEN** it SHALL render using the theme's primary color and typography

#### Scenario: InterbankTextField supports error display
- **WHEN** `InterbankTextField` is composed with `isError = true` and an error message
- **THEN** it SHALL display the error message below the field using the theme's error color
