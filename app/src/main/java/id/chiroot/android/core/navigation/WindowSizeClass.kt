package id.chiroot.android.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Minimal width-based window size class used for adaptive layouts.
 *
 * Phone (< 600dp): bottom navigation bar.
 * Tablet (>= 840dp): navigation rail.
 * Medium (600–839dp): bottom navigation bar with wider content.
 */
enum class WindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

data class ChirootWindowSizeClass(val width: WindowWidthSizeClass) {
    val isTablet: Boolean
        get() = width == WindowWidthSizeClass.Expanded
}

fun calculateWindowSizeClass(screenWidthDp: Int): ChirootWindowSizeClass {
    val width = when {
        screenWidthDp < 600 -> WindowWidthSizeClass.Compact
        screenWidthDp < 840 -> WindowWidthSizeClass.Medium
        else -> WindowWidthSizeClass.Expanded
    }
    return ChirootWindowSizeClass(width)
}

@Composable
fun rememberChirootWindowSizeClass(): ChirootWindowSizeClass {
    val configuration = LocalConfiguration.current
    return remember(configuration.screenWidthDp) {
        calculateWindowSizeClass(configuration.screenWidthDp)
    }
}
