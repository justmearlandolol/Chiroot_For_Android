package com.chiroot.android.feature.recap.yearly

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/**
 * Per-slide choreography.
 *
 * Artwork draws itself, numbers count up, text settles last so the eye reads the
 * headline before the figures move. Reduced motion skips every animation and
 * renders final values immediately.
 */
class SlideAnimation internal constructor(val reduceMotion: Boolean) {

    internal val artwork = Animatable(if (reduceMotion) 1f else 0f)
    internal val counter = Animatable(if (reduceMotion) 1f else 0f)

    /** 0..1 for artwork drawing. */
    val artworkProgress: Float get() = artwork.value

    /** 0..1 for counter roll-up. */
    val counterProgress: Float get() = counter.value

    /** Applies the roll-up to an integer metric. */
    fun count(target: Int): Int = (target.toFloat() * counterProgress).toInt()

    internal suspend fun run() {
        if (reduceMotion) return
        artwork.animateTo(1f, tween(900, easing = LinearOutSlowInEasing))
        counter.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
    }
}

@Composable
fun rememberSlideAnimation(slideIndex: Int, reduceMotion: Boolean): SlideAnimation {
    val animation = remember(slideIndex, reduceMotion) { SlideAnimation(reduceMotion) }
    LaunchedEffect(slideIndex, reduceMotion) { animation.run() }
    return animation
}
