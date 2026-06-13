package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryCyan,
    secondary = SecondaryIndigo,
    tertiary = AccentOrange,
    background = DeepSpaceBackground,
    surface = CockpitSurface,
    onPrimary = DeepSpaceBackground,
    onSecondary = SlateTextPrimary,
    onTertiary = DeepSpaceBackground,
    onBackground = SlateTextPrimary,
    onSurface = SlateTextPrimary,
    error = ErrorGlow,
    surfaceVariant = BorderSlate,
    onSurfaceVariant = SlateTextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryCyan,
    secondary = SecondaryIndigo,
    tertiary = AccentOrange,
    background = DeepSpaceBackground, // Keep cohesive dark atmosphere
    surface = CockpitSurface,
    onPrimary = DeepSpaceBackground,
    onSecondary = SlateTextPrimary,
    onTertiary = DeepSpaceBackground,
    onBackground = SlateTextPrimary,
    onSurface = SlateTextPrimary,
    error = ErrorGlow,
    surfaceVariant = BorderSlate,
    onSurfaceVariant = SlateTextSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to dark theme for aviation cockpit vibe
    dynamicColor: Boolean = false, // Disable dynamic colors to maintain Aerospace palette branding
    content: @Composable () -> Unit
) {
    // We enforce our spectacular custom Aerospace palette for full high-fidelity feel!
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
