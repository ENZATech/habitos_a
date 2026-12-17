package com.enzatech.habitos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.enzatech.habitos.data.prefs.AccentKey

// Error slots intentionally reuse warm amber (never red, per Part 6).
private fun habitOSLightColorScheme(primary: Color = LightPrimary): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = LightOnPrimary,
    primaryContainer = if (primary == LightPrimary) Color(0xFFE1E5FA) else primary.copy(alpha = 0.16f),
    onPrimaryContainer = if (primary == LightPrimary) Color(0xFF1A256E) else LightOnSurface,
    secondary = LightSuccess,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = AreaPalette.HealthLightFill,
    onSecondaryContainer = AreaPalette.HealthLightText,
    tertiary = LightWarning,
    onTertiary = LightOnSurface,
    tertiaryContainer = AreaPalette.FunLightFill,
    onTertiaryContainer = AreaPalette.FunLightText,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightTrack,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = LightBackground,
    surfaceContainerHigh = Color(0xFFEEECE5),
    surfaceContainerHighest = LightTrack,
    outline = LightOutline,
    outlineVariant = LightTrack,
    error = LightWarning,
    onError = LightOnSurface,
    errorContainer = AreaPalette.FunLightFill,
    onErrorContainer = AreaPalette.FunLightText,
)

private fun habitOSDarkColorScheme(primary: Color = DarkPrimary): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = DarkOnPrimary,
    primaryContainer = if (primary == DarkPrimary) Color(0xFF2A346E) else primary.copy(alpha = 0.22f),
    onPrimaryContainer = if (primary == DarkPrimary) Color(0xFFE1E5FA) else DarkOnSurface,
    secondary = DarkSuccess,
    onSecondary = DarkOnPrimary,
    secondaryContainer = Color(0xFF1E4A38),
    onSecondaryContainer = AreaPalette.HealthLightFill,
    tertiary = DarkWarning,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = Color(0xFF543C11),
    onTertiaryContainer = AreaPalette.FunLightFill,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkTrack,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0E1117),
    surfaceContainerLow = DarkBackground,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF222836),
    surfaceContainerHighest = DarkTrack,
    outline = DarkOutline,
    outlineVariant = DarkTrack,
    error = DarkWarning,
    onError = DarkOnPrimary,
    errorContainer = Color(0xFF543C11),
    onErrorContainer = AreaPalette.FunLightFill,
)

object HabitOSTheme {
    val colors: HabitOSColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHabitOSColors.current
}

@Composable
fun HabitOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentKey: AccentKey = AccentKey.INDIGO,
    content: @Composable () -> Unit,
) {
    val habitOSColors = habitOSColorsFor(darkTheme = darkTheme, accentKey = accentKey)
    val colorScheme = if (darkTheme) {
        habitOSDarkColorScheme(habitOSColors.primary)
    } else {
        habitOSLightColorScheme(habitOSColors.primary)
    }

    CompositionLocalProvider(LocalHabitOSColors provides habitOSColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HabitOSTypography,
            shapes = HabitOSShapes,
            content = content,
        )
    }
}
