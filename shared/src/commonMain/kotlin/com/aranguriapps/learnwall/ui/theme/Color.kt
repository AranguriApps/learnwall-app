package com.aranguriapps.learnwall.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

internal val LightColors =
    lightColorScheme(
        primary = Color(0xFF2E9E5B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCDEFD9),
        onPrimaryContainer = Color(0xFF0B3A1F),
        secondary = Color(0xFFF5A524),
        onSecondary = Color(0xFF2B1A00),
        // Material uses secondaryContainer for selected chips, segmented buttons and navigation indicators.
        secondaryContainer = Color(0xFFDDF2E4),
        onSecondaryContainer = Color(0xFF0B3A1F),
        tertiary = Color(0xFF7F52FF),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE9E1FF),
        onTertiaryContainer = Color(0xFF24105E),
        background = Color(0xFFFAF8F3),
        onBackground = Color(0xFF18201B),
        surface = Color(0xFFFAF8F3),
        onSurface = Color(0xFF18201B),
        surfaceVariant = Color(0xFFF1EEE6),
        onSurfaceVariant = Color(0xFF5B645E),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6F3EC),
        surfaceContainer = Color(0xFFF1EEE6),
        surfaceContainerHigh = Color(0xFFEBE7DE),
        surfaceContainerHighest = Color(0xFFE5E1D7),
        outline = Color(0xFFD9D4C7),
        outlineVariant = Color(0xFFE6E2D8),
        error = Color(0xFFD64545),
        onError = Color(0xFFFFFFFF),
    )

internal val DarkColors =
    darkColorScheme(
        primary = Color(0xFF5FD38D),
        onPrimary = Color(0xFF00391A),
        primaryContainer = Color(0xFF1F4D33),
        onPrimaryContainer = Color(0xFFCDEFD9),
        secondary = Color(0xFFFFC062),
        onSecondary = Color(0xFF3D2800),
        secondaryContainer = Color(0xFF234431),
        onSecondaryContainer = Color(0xFFCDEFD9),
        tertiary = Color(0xFFB9A3FF),
        onTertiary = Color(0xFF24105E),
        tertiaryContainer = Color(0xFF33236E),
        onTertiaryContainer = Color(0xFFE9E1FF),
        background = Color(0xFF0F1411),
        onBackground = Color(0xFFE6EAE6),
        surface = Color(0xFF0F1411),
        onSurface = Color(0xFFE6EAE6),
        surfaceVariant = Color(0xFF1E2621),
        onSurfaceVariant = Color(0xFFA9B2AC),
        surfaceContainerLowest = Color(0xFF0A0E0C),
        surfaceContainerLow = Color(0xFF161D19),
        surfaceContainer = Color(0xFF1E2621),
        surfaceContainerHigh = Color(0xFF252E28),
        surfaceContainerHighest = Color(0xFF2D3730),
        outline = Color(0xFF3A443E),
        outlineVariant = Color(0xFF2C3530),
        error = Color(0xFFFF8A80),
        onError = Color(0xFF5C0000),
    )

/** Subject and avatar palette. The database stores the index (0–7), never the color. */
val SubjectPalette: List<Color> =
    listOf(
        Color(0xFF2E9E5B),
        Color(0xFF3B82F6),
        Color(0xFF7F52FF),
        Color(0xFFF5A524),
        Color(0xFFE5484D),
        Color(0xFF14B8A6),
        Color(0xFFEC4899),
        Color(0xFF64748B),
    )

/** Returns the palette color for a stored index, falling back to the first one when out of range. */
fun paletteColor(index: Int): Color = SubjectPalette.getOrElse(index) { SubjectPalette.first() }

private const val DARK_LUMINANCE = 0.5f

private val ColorScheme.isDark: Boolean get() = background.luminance() < DARK_LUMINANCE

/** Soft amber for points, streaks and the "not logged yet" card. */
val ColorScheme.amberContainer: Color get() = if (isDark) Color(0xFF4A3500) else Color(0xFFFDEBC8)

val ColorScheme.onAmberContainer: Color get() = if (isDark) Color(0xFFFDEBC8) else Color(0xFF3D2800)

/** Heatmap greens for 0, 1, 2 and 3+ entries. */
val ColorScheme.heatmapLevels: List<Color>
    get() =
        if (isDark) {
            listOf(Color(0xFF1E2621), Color(0xFF1F4D33), Color(0xFF2C7A4D), Color(0xFF5FD38D))
        } else {
            listOf(Color(0xFFEBEDE6), Color(0xFFB6E3C6), Color(0xFF6CC793), Color(0xFF2E9E5B))
        }
