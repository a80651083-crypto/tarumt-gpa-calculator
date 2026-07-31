package com.tarumt.gpacalc.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Sampled from the TAR UMT student intranet Examination Result screen.
val TarumtBlue = Color(0xFF1A4FA0)
private val TarumtBlueLight = Color(0xFF4A7BD0)
private val TarumtBlueDark = Color(0xFF0D3272)

/**
 * The container roles are set explicitly, not just primary/secondary/tertiary -
 * otherwise components that default to a container colour (the FAB, filled
 * cards) fall back to Material's baseline purple and clash with the blue.
 */
private val LightColors = lightColorScheme(
    primary = TarumtBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E3FF),
    onPrimaryContainer = Color(0xFF001B3D),
    secondary = TarumtBlueLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE3F9),
    onSecondaryContainer = Color(0xFF151B2C),
    tertiary = TarumtBlueDark,
    onTertiary = Color.White,
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF1A1B20),
    surface = Color.White,
    onSurface = Color(0xFF1A1B20),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF44464F),
    // Cards default to surfaceContainerHighest - leave these unset and they
    // fall back to Material's baseline mauve.
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Color(0xFFF2F4FA),
    surfaceContainerHigh = Color(0xFFECEFF6),
    surfaceContainerHighest = Color(0xFFE7EAF2),
    outline = Color(0xFF757780),
    outlineVariant = Color(0xFFC4C6D0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAAC7FF),
    onPrimary = Color(0xFF002F65),
    primaryContainer = Color(0xFF00458E),
    onPrimaryContainer = Color(0xFFD7E3FF),
    secondary = Color(0xFFBFC6DC),
    onSecondary = Color(0xFF293042),
    secondaryContainer = Color(0xFF3F4759),
    onSecondaryContainer = Color(0xFFDCE3F9),
    tertiary = TarumtBlueLight,
    onTertiary = Color.White,
    background = Color(0xFF121316),
    onBackground = Color(0xFFE3E2E8),
    surface = Color(0xFF1A1B20),
    onSurface = Color(0xFFE3E2E8),
    surfaceVariant = Color(0xFF44464F),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceContainerLowest = Color(0xFF0D0E11),
    surfaceContainerLow = Color(0xFF1A1B20),
    surfaceContainer = Color(0xFF1E1F25),
    surfaceContainerHigh = Color(0xFF282A30),
    surfaceContainerHighest = Color(0xFF33353B),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44464F)
)

@Composable
fun GpaCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
