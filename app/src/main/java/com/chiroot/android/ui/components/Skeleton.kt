package com.chiroot.android.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chiroot.android.ui.theme.ChirootColors

/**
 * Reusable skeleton / shimmer system.
 *
 * Rules (docs/SKELETON_LOADING_SPEC.md):
 *  1. Geometry must match the content it replaces — no generic grey boxes.
 *  2. Shimmer is a restrained black-and-gold tonal sweep, never a bright flash.
 *  3. Reduced motion renders a static tonal block.
 *  4. Placeholders are hidden from the a11y tree; the container announces once.
 */

@Immutable
data class SkeletonStyle(
    val base: Color = ChirootColors.SurfaceElevated,
    val highlight: Color = ChirootColors.Gold.copy(alpha = 0.14f),
    val durationMillis: Int = 1500,
    val bandFraction: Float = 0.5f,
    val staticAlphaTint: Color = ChirootColors.SurfaceHigh
)

val LocalSkeletonStyle: ProvidableCompositionLocal<SkeletonStyle> =
    staticCompositionLocalOf { SkeletonStyle() }

/** Set from the system animator scale (or the in-app toggle). */
val LocalReduceMotion = compositionLocalOf { false }

@Composable
fun ChirootSkeletonTheme(
    reduceMotion: Boolean = false,
    style: SkeletonStyle = SkeletonStyle(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalSkeletonStyle provides style,
        LocalReduceMotion provides reduceMotion,
        content = content
    )
}

/** Wraps a skeleton screen with one spoken loading label. */
@Composable
fun SkeletonScreen(
    modifier: Modifier = Modifier,
    contentDescription: String = "Memuat konten",
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .clearAndSetSemantics { this.contentDescription = contentDescription }
            .semantics(mergeDescendants = true) { },
        contentAlignment = Alignment.TopStart
    ) {
        content()
    }
}

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    style: SkeletonStyle = LocalSkeletonStyle.current
) {
    val reduceMotion = LocalReduceMotion.current
    val phase: Float = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(style.durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweep"
        )
        animated
    }

    Box(
        modifier
            .clip(shape)
            .background(if (reduceMotion) style.staticAlphaTint else style.base)
            .drawWithCache {
                val width = size.width
                val band = width * style.bandFraction
                val brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, style.highlight, Color.Transparent),
                    start = Offset(-band, 0f),
                    end = Offset(0f, size.height.coerceAtLeast(1f))
                )
                onDrawBehind {
                    if (reduceMotion || width <= 0f || size.height <= 0f) return@onDrawBehind
                    val travel = width + band * 2f
                    val x = -band + travel * phase
                    drawRect(
                        brush = brush,
                        topLeft = Offset(x, 0f),
                        size = Size(band, size.height)
                    )
                }
            }
    )
}

@Composable
fun SkeletonCircle(size: Dp, modifier: Modifier = Modifier) {
    SkeletonBlock(modifier.size(size), shape = CircleShape)
}

/** Matches the Home hero card: cover 3:2, title line, subtitle line. */
@Composable
fun SkeletonHeroCard(modifier: Modifier = Modifier) {
    Column(modifier) {
        SkeletonBlock(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.55f),
            RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(14.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth(0.6f)
                .height(20.dp),
            RoundedCornerShape(6.dp)
        )
        Spacer(Modifier.height(9.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth(0.38f)
                .height(13.dp),
            RoundedCornerShape(5.dp)
        )
    }
}

/** Matches a horizontal shelf of 150dp square cards with 2 text lines. */
@Composable
fun SkeletonShelf(
    modifier: Modifier = Modifier,
    cardWidth: Dp = 150.dp,
    cards: Int = 3
) {
    Column(modifier) {
        SkeletonBlock(
            Modifier
                .width(132.dp)
                .height(18.dp),
            RoundedCornerShape(6.dp)
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(cards) {
                Column(Modifier.width(cardWidth)) {
                    SkeletonBlock(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    SkeletonBlock(
                        Modifier
                            .fillMaxWidth(0.92f)
                            .height(14.dp),
                        RoundedCornerShape(5.dp)
                    )
                    Spacer(Modifier.height(7.dp))
                    SkeletonBlock(
                        Modifier
                            .fillMaxWidth(0.55f)
                            .height(12.dp),
                        RoundedCornerShape(5.dp)
                    )
                }
            }
        }
    }
}

/** Matches TrackRow: 48dp art, two lines, trailing duration. */
@Composable
fun SkeletonTrackRow(modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeletonBlock(Modifier.size(48.dp), RoundedCornerShape(8.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            SkeletonBlock(
                Modifier
                    .fillMaxWidth(0.66f)
                    .height(14.dp),
                RoundedCornerShape(5.dp)
            )
            Spacer(Modifier.height(8.dp))
            SkeletonBlock(
                Modifier
                    .fillMaxWidth(0.4f)
                    .height(12.dp),
                RoundedCornerShape(5.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        SkeletonBlock(
            Modifier
                .width(34.dp)
                .height(12.dp),
            RoundedCornerShape(4.dp)
        )
    }
}

@Composable
fun SkeletonTrackList(modifier: Modifier = Modifier, count: Int = 6) {
    Column(modifier) {
        repeat(count) { SkeletonTrackRow() }
    }
}

/** Matches a square grid (Library albums / Search shelves). */
@Composable
fun SkeletonGrid(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    rows: Int = 3
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(columns) {
                    Column(Modifier.weight(1f)) {
                        SkeletonBlock(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        SkeletonBlock(
                            Modifier
                                .fillMaxWidth(0.8f)
                                .height(13.dp),
                            RoundedCornerShape(5.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Matches a playlist detail header: art, title, meta, action pills. */
@Composable
fun SkeletonPlaylistHeader(
    modifier: Modifier = Modifier,
    artSize: Dp = 190.dp
) {
    Column(modifier) {
        SkeletonBlock(Modifier.size(artSize), RoundedCornerShape(18.dp))
        Spacer(Modifier.height(18.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth(0.55f)
                .height(26.dp),
            RoundedCornerShape(6.dp)
        )
        Spacer(Modifier.height(10.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth(0.35f)
                .height(13.dp),
            RoundedCornerShape(5.dp)
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                SkeletonBlock(
                    Modifier
                        .width(118.dp)
                        .height(44.dp),
                    RoundedCornerShape(22.dp)
                )
            }
        }
    }
}

/** Matches Search: field, chips, then result rows. */
@Composable
fun SkeletonSearch(modifier: Modifier = Modifier) {
    Column(modifier) {
        SkeletonBlock(
            Modifier
                .fillMaxWidth()
                .height(52.dp),
            RoundedCornerShape(26.dp)
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) {
                SkeletonBlock(
                    Modifier
                        .width(92.dp)
                        .height(32.dp),
                    RoundedCornerShape(16.dp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        SkeletonTrackList(count = 5)
    }
}

/** Matches Settings/Profile: banner, avatar, name, list rows. */
@Composable
fun SkeletonSettings(modifier: Modifier = Modifier) {
    Column(modifier) {
        SkeletonBlock(
            Modifier
                .fillMaxWidth()
                .height(138.dp),
            RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonCircle(62.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.45f)
                        .height(18.dp),
                    RoundedCornerShape(5.dp)
                )
                Spacer(Modifier.height(9.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(13.dp),
                    RoundedCornerShape(5.dp)
                )
            }
        }
        Spacer(Modifier.height(26.dp))
        repeat(4) {
            SkeletonBlock(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

/**
 * Refresh affordance used while cached content stays on screen: a slim gold line
 * sweeping under the app bar. Deliberately not a full-screen skeleton.
 */
@Composable
fun InlineRefreshIndicator(
    modifier: Modifier = Modifier,
    active: Boolean
) {
    if (!active) return
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "refresh")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refresh-sweep"
    )
    val progress = if (reduceMotion) 0.34f else sweep
    Box(
        modifier
            .fillMaxWidth()
            .height(2.dp)
            .clearAndSetSemantics { contentDescription = "Menyegarkan" }
            .drawWithCache {
                val w = size.width
                val barW = w * 0.3f
                val x = (w - barW) * progress
                val brush = Brush.linearGradient(
                    listOf(Color.Transparent, ChirootColors.Gold, Color.Transparent)
                )
                onDrawBehind {
                    drawRect(brush = brush, topLeft = Offset(x, 0f), size = Size(barW, size.height))
                }
            }
    )
}
