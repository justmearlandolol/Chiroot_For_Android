package id.chiroot.android.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import id.chiroot.android.core.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = ChirootColors.Gold,
    onPrimary = ChirootColors.OnGold,
    primaryContainer = ChirootColors.GoldDark,
    onPrimaryContainer = ChirootColors.WarmWhite,
    secondary = ChirootColors.GoldSoft,
    onSecondary = ChirootColors.OnGold,
    background = ChirootColors.BackgroundDark,
    onBackground = ChirootColors.WarmWhite,
    surface = ChirootColors.SurfaceDark,
    onSurface = ChirootColors.WarmWhite,
    surfaceContainer = ChirootColors.SurfaceContainerDark,
    surfaceContainerHigh = ChirootColors.SurfaceContainerHighDark,
    surfaceContainerHighest = ChirootColors.SurfaceContainerHighestDark,
    onSurfaceVariant = ChirootColors.MutedGray,
    outline = ChirootColors.OutlineDark,
    outlineVariant = ChirootColors.OutlineDark,
    error = ChirootColors.Danger,
    onError = ChirootColors.WarmWhite,
    errorContainer = ChirootColors.DangerContainer,
    onErrorContainer = ChirootColors.WarmWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = ChirootColors.GoldDark,
    onPrimary = ChirootColors.WarmWhite,
    primaryContainer = ChirootColors.Gold,
    onPrimaryContainer = ChirootColors.OnGold,
    secondary = ChirootColors.GoldDark,
    onSecondary = ChirootColors.WarmWhite,
    background = ChirootColors.BackgroundLight,
    onBackground = ChirootColors.OnBackgroundLight,
    surface = ChirootColors.SurfaceLight,
    onSurface = ChirootColors.OnSurfaceLight,
    surfaceContainer = ChirootColors.SurfaceContainerLight,
    surfaceContainerHigh = ChirootColors.SurfaceContainerHighLight,
    surfaceContainerHighest = ChirootColors.SurfaceContainerHighestLight,
    onSurfaceVariant = ChirootColors.MutedGrayLight,
    outline = ChirootColors.OutlineLight,
    outlineVariant = ChirootColors.OutlineLight,
    error = ChirootColors.DangerLight,
    onError = ChirootColors.WarmWhite,
)

/**
 * Chiroot theme. Dark is the initial design target; Light and System are fully
 * tokenized so they can be refined without restructuring the UI.
 */
@Composable
fun ChirootTheme(
    themeMode: ThemeMode = ThemeMode.Dark,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.Dark -> true
        ThemeMode.Light -> false
        ThemeMode.System -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = ChirootTypography,
        content = content,
    )
}
