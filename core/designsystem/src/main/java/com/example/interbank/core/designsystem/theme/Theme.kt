package com.example.interbank.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val InterbankColorScheme = lightColorScheme(
    primary = InterbankGreen,
    onPrimary = InterbankWhite,
    primaryContainer = InterbankGreenLight,
    onPrimaryContainer = InterbankGreenDark,
    secondary = InterbankBlue,
    onSecondary = InterbankWhite,
    secondaryContainer = InterbankBlueLight,
    onSecondaryContainer = InterbankBlueDark,
    background = InterbankOffWhite,
    onBackground = InterbankBlack,
    surface = InterbankSurface,
    onSurface = InterbankOnSurface,
    surfaceVariant = InterbankSurfaceVariant,
    onSurfaceVariant = InterbankOnSurfaceVariant,
    error = InterbankError,
    onError = InterbankWhite,
    errorContainer = InterbankErrorLight,
    onErrorContainer = InterbankError,
    outline = InterbankGray,
    outlineVariant = InterbankGrayLight
)

@Composable
fun InterbankTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = InterbankColorScheme,
        typography = InterbankTypography,
        shapes = InterbankShapes,
        content = content
    )
}
