package id.chiroot.android.core.designsystem

import androidx.compose.ui.graphics.Color

/**
 * Chiroot color tokens.
 *
 * Identity: near-black backgrounds/surfaces, gold/warm-yellow primary accent,
 * warm-white text, muted gray secondary text. Red is reserved for destructive
 * and logout warning states. Purple/violet is intentionally NOT used.
 */
object ChirootColors {

    // Brand accent (gold / warm yellow)
    val Gold = Color(0xFFF5C542)
    val GoldSoft = Color(0xFFE9B949)
    val GoldDark = Color(0xFF8A6D1F)
    val OnGold = Color(0xFF20180A)

    // Text
    val WarmWhite = Color(0xFFF5EFE3)
    val MutedGray = Color(0xFFA39D92)

    // Destructive / warning only
    val Danger = Color(0xFFE5484D)
    val DangerContainer = Color(0xFF3A1517)
    val DangerLight = Color(0xFFB3261E)

    // Dark surfaces (default design target)
    val BackgroundDark = Color(0xFF0A0A0A)
    val SurfaceDark = Color(0xFF121212)
    val SurfaceContainerDark = Color(0xFF171717)
    val SurfaceContainerHighDark = Color(0xFF1D1D1D)
    val SurfaceContainerHighestDark = Color(0xFF262626)
    val OutlineDark = Color(0xFF2E2E2E)

    // Light surfaces (token architecture ready; Dark remains the target)
    val BackgroundLight = Color(0xFFFFFBF0)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceContainerLight = Color(0xFFF7F1E3)
    val SurfaceContainerHighLight = Color(0xFFF1E9D8)
    val SurfaceContainerHighestLight = Color(0xFFE7DCC6)
    val OutlineLight = Color(0xFFD8CFBC)
    val OnBackgroundLight = Color(0xFF1C1A15)
    val OnSurfaceLight = Color(0xFF1C1A15)
    val MutedGrayLight = Color(0xFF6E6759)

    // Cover placeholder palette (warm tones only, no purple)
    val CoverGold = Color(0xFFB98A2F)
    val CoverOlive = Color(0xFF5F6B3A)
    val CoverCream = Color(0xFFC9BFA5)
    val CoverCharcoal = Color(0xFF3A3A3A)
    val CoverRust = Color(0xFF9C4A2F)

    val CoverPalette: List<Color> = listOf(
        CoverGold,
        CoverOlive,
        CoverCream,
        CoverCharcoal,
        CoverRust,
    )
}
