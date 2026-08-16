package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EventHubColorScheme = darkColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = ElectricIndigoDark,
    onPrimaryContainer = Color.White,
    secondary = EmeraldSuccess,
    onSecondary = Color.Black,
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = Color.White,
    tertiary = AmberVibe,
    onTertiary = Color.Black,
    background = Slate950,
    onBackground = Color.White,
    surface = Slate900,
    onSurface = Slate200,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = SurfaceBorder,
    error = CrimsonSoldOut,
    onError = Color.White
)

@Composable
fun EventHubTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EventHubColorScheme,
        typography = Typography,
        content = content
    )
}

