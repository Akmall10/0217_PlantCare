package com.example.plantcare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PlantCareLightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = GreenOnPrimary,
    primaryContainer = GreenPrimaryContainer,
    onPrimaryContainer = GreenOnPrimaryContainer,
    secondary = GreenSecondary,
    onSecondary = GreenOnSecondary,
    secondaryContainer = GreenSecondaryContainer,
    onSecondaryContainer = GreenOnSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = AmberOnTertiaryContainer,
    error = RedError,
    onError = RedOnError,
    errorContainer = RedErrorContainer,
    onErrorContainer = RedOnErrorContainer,
    background = GreenBackground,
    onBackground = GreenOnBackground,
    surface = WhiteSurface,
    onSurface = GreenOnSurface,
    surfaceVariant = GreenSurfaceVariant,
    onSurfaceVariant = GreenOnSurfaceVariant,
    surfaceContainer = Color(0xFFF0F7EE),
    surfaceContainerHigh = Color(0xFFE2EFE0),
    surfaceContainerHighest = Color(0xFFD4E7D2),
    outline = GreenOutline
)

@Composable
fun PlantCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PlantCareLightColorScheme,
        shapes = PlantCareShapes,
        typography = Typography,
        content = content
    )
}
