package com.chiroot.android.feature.recap.yearly

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Per-slide choreography.
 *
 * Timeline (non-reduced motion):
 *  0 ms   artwork starts drawing (900 ms)
 * 180 ms  rows/cards stagger in (620 ms, 70 ms apart)
 * 320 ms  headline numbers roll up (760 ms)
 *
 * Reduced motion renders the final state immediately: no animation, no offsets.
 * Keeping all timing here means the slides stay declarative and the reduced-motion
 * path is a single flag rather than five conditionals per screen.
 */
class SlideAnimation internal constructor(val reduceMotion: Boolean) {

    internal val artwork = Animatable(if (reduceMotion) 1f else 0f)
    internal val rows = Animatable(if (reduceMotion) 1f else 0f)
    internal val counter = Animatable(if (reduceMotion) 1f else 0f)

    /** 0..1 for artwork drawing. */
    val artworkProgress: Float get() = artwork.value

    /** 0..1 for the staggered row entrance. */
    val rowProgress: Float get() = rows.value

    /** 0..1 for counter roll-up. */
    val counterProgress: Float get() = counter.value

    /** Applies the roll-up to an integer metric. */
    fun count(target: Int): Int = (target.toFloat() * counterProgress).toInt()

    /**
     * 0..1 progress for a specific row. [index] decides the stagger delay.
     */
    fun row(index: Int): Float {
        if (reduceMotion) return 1f
        val stagger = 0.12f
        val start = (index.coerceAtLeast(0) * stagger).coerceAtMost(0.8f)
        return ((rowProgress - start) / (1f - start).coerceAtLeast(0.2f)).coerceIn(0f, 1f)
    }

    internal suspend fun run() {
        if (reduceMotion) return
        artwork.animateTo(1f, tween(900, easing = LinearOutSlowInEasing))
    }

    internal suspend fun runRows() {
        if (reduceMotion) return
        rows.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
    }

    internal suspend fun runCounter() {
        if (reduceMotion) return
        counter.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
    }
}

@Composable
fun rememberSlideAnimation(slideIndex: Int, reduceMotion: Boolean): SlideAnimation {
    val animation = remember(slideIndex, reduceMotion) { SlideAnimation(reduceMotion) }
    LaunchedEffect(slideIndex, reduceMotion) {
        animation.run()
        animation.runRows()
        animation.runCounter()
    }
    return animation
}

/**
 * Fade + rise entrance used by ranked rows, cards and stat tiles.
 *
 * Opacity and offset only — no layout changes — so the list never reflows while
 * animating and TalkBack reads the final positions.
 */
fun Modifier.slideIn(progress: Float, distance: Int = 14): Modifier = graphicsLayer {
    val clamped = progress.coerceIn(0f, 1f)
    alpha = clamped
    translationY = (1f - clamped) * distance.dp.toPx()
}
