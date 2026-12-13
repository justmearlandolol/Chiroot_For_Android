package com.chiroot.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Chiroot is a dark-first product. Light mode is a warm-paper variant so the
 * Settings switch has a real, tested effect, but black-and-gold remains the
 * identity in both.
 */
private val DarkScheme = darkColorScheme(
    primary = ChirootColors.Gold,
    onPrimary = ChirootColors.OnGold,
    primaryContainer = ChirootColors.GoldDeep,
    onPrimaryContainer = ChirootColors.WarmWhite,
    secondary = ChirootColors.GoldBright,
    onSecondary = ChirootColors.OnGold,
    background = ChirootColors.Black,
    onBackground = ChirootColors.WarmWhite,
    surface = ChirootColors.Surface,
    onSurface = ChirootColors.WarmWhite,
    surfaceVariant = ChirootColors.SurfaceElevated,
    onSurfaceVariant = ChirootColors.TextSecondary,
    surfaceContainerHigh = ChirootColors.SurfaceHigh,
    outline = ChirootColors.Outline,
    outlineVariant = ChirootColors.Outline,
    error = ChirootColors.Error
)

private val LightScheme = darkColorScheme(
    primary = ChirootColors.GoldDeep,
    onPrimary = Color(0xFF201704),
    primaryContainer = Color(0xFFF3E3B8),
    onPrimaryContainer = Color(0xFF2A1F06),
    secondary = Color(0xFF7C6224),
    onSecondary = Color(0xFFFFF8E7),
    background = Color(0xFFFBF6EA),
    onBackground = Color(0xFF1B1710),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF1B1710),
    surfaceVariant = Color(0xFFF1EADB),
    onSurfaceVariant = Color(0xFF6A6152),
    surfaceContainerHigh = Color(0xFFF5EEDF),
    outline = Color(0xFFD8CEBA),
    outlineVariant = Color(0xFFE3DACA),
    error = Color(0xFFB3261E)
)

@Composable
fun ChirootTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = ChirootTypography,
        content = content
    )
}
