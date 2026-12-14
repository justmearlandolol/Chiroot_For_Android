package com.chiroot.android.feature.recap.yearly

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.chiroot.android.data.model.YearlyRecap
import kotlinx.coroutines.delay

/**
 * Interactive yearly recap.
 *
 * Behaviour contract (docs/YEARLY_RECAP_SPEC.md):
 *  - 9 slides, published order, tap right two-thirds / swipe left = next,
 *    left third / swipe right = previous;
 *  - progress rail taps jump to a slide;
 *  - optional auto-advance uses each slide's `data-duration`, pauses on leaving the
 *    app, and can be toggled by the user; the outro never advances;
 *  - reduced motion disables auto-advance and slide transitions;
 *  - TalkBack: controls labelled, each slide has a spoken title + key metrics.
 */
@Composable
fun YearlyRecapPlayer(
    recap: YearlyRecap,
    reduceMotion: Boolean,
    onExit: () -> Unit,
    onOpenPlayer: (() -> Unit)?,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    preview: Boolean = false
) {
    var index by remember { mutableIntStateOf(initialIndex.coerceIn(0, YearlySlide.COUNT - 1)) }
    var autoAdvance by remember { mutableStateOf(!reduceMotion) }
    var paused by remember { mutableStateOf(false) }
    val slide = YearlySlide.all[index]
    val animation = rememberSlideAnimation(slideIndex = index, reduceMotion = reduceMotion)

    BackHandler(enabled = true) {
        if (index > 0) index -= 1 else onExit()
    }

    LaunchedEffect(index, autoAdvance, paused, reduceMotion) {
        val duration = slide.durationMillis
        if (!autoAdvance || paused || reduceMotion || duration <= 0L) return@LaunchedEffect
        delay(duration)
        if (index < YearlySlide.COUNT - 1) index += 1
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) paused = true
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Tap zones: left third previous, right two thirds next.
        Row(
            Modifier
                .fillMaxSize()
                .padding(top = 74.dp, bottom = 52.dp)
        ) {
            Box(
                Modifier
                    .weight(0.34f)
                    .fillMaxSize()
                    .clickable(enabled = index > 0) { index -= 1 }
                    .pointerInput(index) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            if (dragAmount > 70f && index > 0) index -= 1
                        }
                    }
                    .semantics { contentDescription = "Slide sebelumnya" }
            )
            Box(
                Modifier
                    .weight(0.66f)
                    .fillMaxSize()
                    .clickable(enabled = index < YearlySlide.COUNT - 1) { index += 1 }
                    .pointerInput(index) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            if (dragAmount < -70f && index < YearlySlide.COUNT - 1) index += 1
                        }
                    }
                    .semantics { contentDescription = "Slide berikutnya" }
            )
        }

        if (reduceMotion) {
            SlideHost(
                slide = slide,
                recap = recap,
                animation = animation,
                index = index,
                preview = preview,
                onOpenPlayer = onOpenPlayer,
                onSelect = { index = it }
            )
        } else {
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(initialOffsetX = { it / 5 * direction }) + fadeIn()) togetherWith
                        (slideOutHorizontally(targetOffsetX = { -it / 7 * direction }) + fadeOut())
                },
                label = "yearly-slide"
            ) { animatedIndex ->
                SlideHost(
                    slide = YearlySlide.all[animatedIndex],
                    recap = recap,
                    animation = animation,
                    index = animatedIndex,
                    preview = preview,
                    onOpenPlayer = onOpenPlayer,
                    onSelect = { index = it }
                )
            }
        }

        // Floating chrome, placed just BELOW the progress rail so the rail stays fully
        // tappable and nothing covers the artwork's headline area.
        val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = topInset + 20.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (preview) {
                Text(
                    text = "PREVIEW",
                    color = Color(0xFF14110B),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            if (!reduceMotion) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.32f))
                        .clickable { autoAdvance = !autoAdvance }
                        .semantics {
                            contentDescription = if (autoAdvance) {
                                "Jeda putar otomatis"
                            } else {
                                "Lanjutkan putar otomatis"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (autoAdvance) PauseGlyph() else PlayGlyph()
                }
                Spacer(Modifier.width(6.dp))
            }
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(onClick = onExit)
                    .semantics { contentDescription = "Tutup recap" },
                contentAlignment = Alignment.Center
            ) {
                CloseGlyph()
            }
        }
    }
}

@Composable
internal fun SlideHost(
    slide: YearlySlide,
    recap: YearlyRecap,
    animation: SlideAnimation,
    index: Int,
    preview: Boolean,
    onOpenPlayer: (() -> Unit)?,
    onSelect: (Int) -> Unit,
    chromeInsets: androidx.compose.foundation.layout.PaddingValues? = null
) {
    YearlySlideFrame(
        slideIndex = index,
        totalSlides = YearlySlide.COUNT,
        footerLabel = slide.footerLabel,
        background = slide.background,
        onSelectSlide = onSelect,
        preview = preview,
        // Yellow slides need black chrome: the reference switches rail/footer ink.
        ink = if (slide.isLightStage) Color(0xFF101013) else Color.White,
        insets = chromeInsets
    ) {
        when (slide) {
            YearlySlide.Hero -> HeroSlide(recap, animation)
            YearlySlide.Minutes -> MinutesSlide(recap, animation)
            YearlySlide.TopSongs -> TopSongsSlide(recap, animation)
            YearlySlide.TopArtists -> TopArtistsSlide(recap, animation)
            YearlySlide.TopSong -> TopSongSlide(recap, animation)
            YearlySlide.Words -> WordsSlide(recap, animation)
            YearlySlide.Evolution -> EvolutionSlide(recap, animation)
            YearlySlide.Months -> MonthsSlide(recap, animation)
            YearlySlide.Outro -> OutroSlide(recap, animation, onOpenPlayer)
        }
    }
}

@Composable
private fun CloseGlyph() {
    Canvas(Modifier.size(20.dp)) {
        val stroke = size.width * 0.10f
        drawLine(
            color = Color.White,
            start = Offset(size.width * 0.18f, size.height * 0.18f),
            end = Offset(size.width * 0.82f, size.height * 0.82f),
            strokeWidth = stroke
        )
        drawLine(
            color = Color.White,
            start = Offset(size.width * 0.82f, size.height * 0.18f),
            end = Offset(size.width * 0.18f, size.height * 0.82f),
            strokeWidth = stroke
        )
    }
}

@Composable
private fun PauseGlyph() {
    Canvas(Modifier.size(22.dp)) {
        val barWidth = size.width * 0.16f
        val barHeight = size.height * 0.5f
        val top = (size.height - barHeight) / 2f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(size.width * 0.29f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(barWidth / 2f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(size.width * 0.55f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(barWidth / 2f)
        )
    }
}

@Composable
private fun PlayGlyph() {
    Canvas(Modifier.size(22.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.30f, size.height * 0.18f)
            lineTo(size.width * 0.82f, size.height * 0.50f)
            lineTo(size.width * 0.30f, size.height * 0.82f)
            close()
        }
        drawPath(path, Color.White)
    }
}
