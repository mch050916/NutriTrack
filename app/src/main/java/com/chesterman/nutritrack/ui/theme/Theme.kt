package com.chesterman.nutritrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Fresh-produce green palette (Material 3 tonal roles from a #3B7A4A seed).
private val Light = lightColorScheme(
    primary = Color(0xFF2F6A3E), onPrimary = Color.White,
    primaryContainer = Color(0xFFB2F2BA), onPrimaryContainer = Color(0xFF002109),
    secondary = Color(0xFF516351), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4E8D1), onSecondaryContainer = Color(0xFF0F1F11),
    tertiary = Color(0xFF39656D), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBDEAF3), onTertiaryContainer = Color(0xFF001F24),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7FBF2), onBackground = Color(0xFF181D18),
    surface = Color(0xFFF7FBF2), onSurface = Color(0xFF181D18),
    surfaceVariant = Color(0xFFDDE5DA), onSurfaceVariant = Color(0xFF414941),
    outline = Color(0xFF717970), outlineVariant = Color(0xFFC1C9BE),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF1F5EC),
    surfaceContainer = Color(0xFFEBEFE6), surfaceContainerHigh = Color(0xFFE6E9E1),
    surfaceContainerHighest = Color(0xFFE0E4DB),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF97D5A0), onPrimary = Color(0xFF003915),
    primaryContainer = Color(0xFF155228), onPrimaryContainer = Color(0xFFB2F2BA),
    secondary = Color(0xFFB8CCB6), onSecondary = Color(0xFF243425),
    secondaryContainer = Color(0xFF3A4B3A), onSecondaryContainer = Color(0xFFD4E8D1),
    tertiary = Color(0xFFA1CED7), onTertiary = Color(0xFF00363D),
    tertiaryContainer = Color(0xFF1F4D55), onTertiaryContainer = Color(0xFFBDEAF3),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101510), onBackground = Color(0xFFE0E4DB),
    surface = Color(0xFF101510), onSurface = Color(0xFFE0E4DB),
    surfaceVariant = Color(0xFF414941), onSurfaceVariant = Color(0xFFC1C9BE),
    outline = Color(0xFF8B9389), outlineVariant = Color(0xFF414941),
    surfaceContainerLowest = Color(0xFF0B0F0B), surfaceContainerLow = Color(0xFF181D18),
    surfaceContainer = Color(0xFF1C211C), surfaceContainerHigh = Color(0xFF262B26),
    surfaceContainerHighest = Color(0xFF313631),
)

@Composable
fun NutriTrackTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, content = content)
}
