package com.enzatech.habitos.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.enzatech.habitos.data.prefs.AccentKey

// Light palette tokens (Part 6)
val LightBackground = Color(0xFFF6F4EF)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF232733)
val LightOnSurfaceVariant = Color(0xFF5E6472)
val LightPrimary = Color(0xFF4F5FC9)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightNowMarker = Color(0xFFE8694F)
val LightSuccess = Color(0xFF4FAE87)
val LightWarning = Color(0xFFE9A93B)
val LightOutline = Color(0xFFD9D5CA)
val LightTrack = Color(0xFFE6E2D8)

// Dark palette tokens (Part 6)
val DarkBackground = Color(0xFF12151C)
val DarkSurface = Color(0xFF1B202B)
val DarkOnSurface = Color(0xFFECEEF4)
val DarkOnSurfaceVariant = Color(0xFFA3A9B8)
val DarkPrimary = Color(0xFF8E9BFF)
val DarkOnPrimary = Color(0xFF12151C)
val DarkNowMarker = Color(0xFFF08A73)
val DarkSuccess = Color(0xFF6BC7A1)
val DarkWarning = Color(0xFFF0BC62)
val DarkOutline = Color(0xFF2C3340)
val DarkTrack = Color(0xFF2C3340)

// Life-area accent and chip colours (Part 6)
object AreaPalette {
    val StudyAccent = Color(0xFF7C9BE8)
    val StudyLightFill = Color(0xFFDCE6FB)
    val StudyLightText = Color(0xFF1F3A7A)

    val HealthAccent = Color(0xFF4FAE87)
    val HealthLightFill = Color(0xFFDDF0E6)
    val HealthLightText = Color(0xFF1E5A3E)

    val SocialAccent = Color(0xFFE58AA8)
    val SocialLightFill = Color(0xFFFBE3EA)
    val SocialLightText = Color(0xFF7A2A45)

    val RestAccent = Color(0xFF5DB5B0)
    val RestLightFill = Color(0xFFD8F0EE)
    val RestLightText = Color(0xFF145A57)

    val FunAccent = Color(0xFFE9A93B)
    val FunLightFill = Color(0xFFFCEBC8)
    val FunLightText = Color(0xFF6B4A0F)

    val ChoresAccent = Color(0xFF9A93D6)
    val ChoresLightFill = Color(0xFFE9E6F5)
    val ChoresLightText = Color(0xFF3E3A6B)
}

/**
 * Extended semantic colour tokens exposed through [LocalHabitOSColors].
 */
@Immutable
data class HabitOSColors(
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val nowMarker: Color,
    val success: Color,
    val warning: Color,
    val outline: Color,
    val track: Color,
    val isDark: Boolean,
)

val LightHabitOSColors = HabitOSColors(
    background = LightBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    nowMarker = LightNowMarker,
    success = LightSuccess,
    warning = LightWarning,
    outline = LightOutline,
    track = LightTrack,
    isDark = false,
)

val DarkHabitOSColors = HabitOSColors(
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    nowMarker = DarkNowMarker,
    success = DarkSuccess,
    warning = DarkWarning,
    outline = DarkOutline,
    track = DarkTrack,
    isDark = true,
)

object AccentPresets {
    fun primary(key: AccentKey, isDark: Boolean): Color = when (key) {
        AccentKey.INDIGO -> if (isDark) DarkPrimary else LightPrimary
        AccentKey.TEAL -> if (isDark) Color(0xFF67C7C1) else Color(0xFF1B7D78)
        AccentKey.ROSE -> if (isDark) Color(0xFFF090AE) else Color(0xFFB8456A)
        AccentKey.AMBER -> if (isDark) DarkWarning else Color(0xFF9C650D)
        AccentKey.SAGE -> if (isDark) DarkSuccess else Color(0xFF2D7D5C)
        AccentKey.SLATE -> if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    }

    fun onPrimary(isDark: Boolean): Color = if (isDark) DarkOnPrimary else LightOnPrimary
}

fun habitOSColorsFor(
    darkTheme: Boolean,
    accentKey: AccentKey = AccentKey.INDIGO,
): HabitOSColors {
    val base = if (darkTheme) DarkHabitOSColors else LightHabitOSColors
    return base.copy(
        primary = AccentPresets.primary(accentKey, isDark = darkTheme),
        onPrimary = AccentPresets.onPrimary(isDark = darkTheme),
    )
}

val LocalHabitOSColors = staticCompositionLocalOf { LightHabitOSColors }

/**
 * Chip background for a life-area accent (18% opacity per design spec).
 */
fun areaChipBackgroundColor(accent: Color): Color = accent.copy(alpha = 0.18f)

/**
 * High-contrast chip text colour for [accent] in light or dark mode.
 */
fun areaChipTextColor(accent: Color, isDark: Boolean): Color {
    return when (accent) {
        AreaPalette.StudyAccent -> if (isDark) AreaPalette.StudyLightFill else AreaPalette.StudyLightText
        AreaPalette.HealthAccent -> if (isDark) AreaPalette.HealthLightFill else AreaPalette.HealthLightText
        AreaPalette.SocialAccent -> if (isDark) AreaPalette.SocialLightFill else AreaPalette.SocialLightText
        AreaPalette.RestAccent -> if (isDark) AreaPalette.RestLightFill else AreaPalette.RestLightText
        AreaPalette.FunAccent -> if (isDark) AreaPalette.FunLightFill else AreaPalette.FunLightText
        AreaPalette.ChoresAccent -> if (isDark) AreaPalette.ChoresLightFill else AreaPalette.ChoresLightText
        else -> {
            if (isDark) {
                lerp(accent, Color(0xFFF2F4F8), 0.72f)
            } else {
                lerp(accent, Color(0xFF1C202A), 0.68f)
            }
        }
    }
}

/**
 * Parses a #RRGGBB or #AARRGGBB hex string into a Compose [Color].
 */
fun parseHexColor(hex: String, fallback: Color = LightPrimary): Color {
    val cleaned = hex.removePrefix("#")
    val parsed = cleaned.toLongOrNull(16) ?: return fallback
    return when (cleaned.length) {
        6 -> Color((0xFF000000L or parsed).toInt())
        8 -> Color(parsed.toInt())
        else -> fallback
    }
}
