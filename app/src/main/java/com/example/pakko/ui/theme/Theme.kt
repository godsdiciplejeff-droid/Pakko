package com.example.pakko.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PakkoOrangeDeep,
    onPrimary = Color.White,
    primaryContainer = PakkoOrangeSoft,
    onPrimaryContainer = OutForDeliveryContent,
    secondary = Ink,                 // selected filter chips ("All")
    onSecondary = Color.White,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = Ink,
    tertiary = PakkoOrange,          // brand accent (logo, active nav, unread dots)
    onTertiary = Color.White,
    background = Background,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceWhite,
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = SurfaceMuted,
    surfaceContainerHighest = SurfaceMuted,
    outline = OutlineStrong,
    outlineVariant = Outline,
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFF8C1D18),
)

private val DarkColorScheme = darkColorScheme(
    primary = PakkoOrangeLight,
    onPrimary = Color(0xFF3A1100),
    primaryContainer = OutForDeliveryContainerDark,
    onPrimaryContainer = OutForDeliveryContentDark,
    secondary = InkDark,
    onSecondary = BackgroundDark,
    secondaryContainer = SurfaceMutedDark,
    onSecondaryContainer = InkDark,
    tertiary = PakkoOrangeLight,
    onTertiary = Color(0xFF3A1100),
    background = BackgroundDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceMutedDark,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceMutedDark,
    surfaceContainerHighest = SurfaceMutedDark,
    outline = OutlineStrongDark,
    outlineVariant = OutlineDark,
)

/**
 * Pakko brand theme. Dynamic (wallpaper) color is intentionally not used so the
 * orange brand palette is always shown.
 */
@Composable
fun PakkoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalStatusPalette provides if (darkTheme) DarkStatusPalette else LightStatusPalette,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
