package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.chiroot.android.ui.theme.RecapPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Native vector renditions of the report artwork.
 *
 * No bitmaps and no WebView: everything is Canvas drawing so it scales to any
 * density, tablet width, or landscape without quality loss, and the drawing
 * progress can be animated per slide.
 */

/** Slide 1 / 7 / 9: blurred vinyl discs with groove rings on black. */
@Composable
fun VinylBackdrop(
    modifier: Modifier = Modifier,
    progress: Float = 1f
) {
    Canvas(modifier.fillMaxSize()) {
        drawVinyl(
            cx = size.width * (0.80f - 0.10f * (1f - progress)),
            cy = size.height * 0.26f,
            radius = size.width * 0.80f,
            core = RecapPalette.HeroMagenta,
            glow = RecapPalette.HeroOrange
        )
        drawVinyl(
            cx = size.width * (0.18f + 0.10f * (1f - progress)),
            cy = size.height * 0.68f,
            radius = size.width * 0.70f,
            core = RecapPalette.HeroPink,
            glow = RecapPalette.HeroAmber,
            alpha = 0.55f * progress
        )
    }
}

private fun DrawScope.drawVinyl(
    cx: Float,
    cy: Float,
    radius: Float,
    core: Color,
    glow: Color,
    alpha: Float = 1f
) {
    for (step in 9 downTo 1) {
        val t = step / 9f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    core.copy(alpha = 0.10f * alpha),
                    glow.copy(alpha = 0.05f * alpha),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius * t
            ),
            radius = radius * t,
            center = Offset(cx, cy)
        )
    }
    for (ring in 1..5) {
        drawCircle(
            color = Color.White.copy(alpha = 0.05f * alpha),
            radius = radius * (0.38f + ring * 0.09f),
            center = Offset(cx, cy),
            style = Stroke(width = max(1.2f, radius * 0.006f))
        )
    }
    drawCircle(
        color = core.copy(alpha = 0.22f * alpha),
        radius = radius * 0.18f,
        center = Offset(cx, cy)
    )
}

/** Slide 2: receding tunnel of rounded frames (teal → mint → blue). */
@Composable
fun TunnelBackdrop(
    modifier: Modifier = Modifier,
    progress: Float = 1f
) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(
            Brush.verticalGradient(
                listOf(RecapPalette.MinutesBg, RecapPalette.MinutesDeep, Color.Black)
            )
        )
        val colors = listOf(
            RecapPalette.MinutesTeal,
            RecapPalette.MinutesMint,
            RecapPalette.MinutesBlue
        )
        val rings = 10
        val baseW = size.width * 1.04f
        val baseH = size.height * 0.92f
        for (i in 0 until rings) {
            val t = i / (rings - 1f)
            val depth = t * (0.45f + 0.55f * progress)
            val w = baseW * (1f - depth * 0.60f)
            val h = baseH * (1f - depth * 0.46f)
            val color = colors[i % colors.size].copy(alpha = 0.55f - t * 0.32f)
            val top = size.height * 0.28f - h * 0.28f
            drawRoundRect(
                color = color,
                topLeft = Offset((size.width - w) / 2f, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(w * 0.11f)
            )
        }
    }
}

/** Slide 3 / 6 / 8: mirrored translucent square chevron. */
@Composable
fun BlockChevron(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    progress: Float = 1f,
    columns: Int = 11,
    rows: Int = 4
) {
    Canvas(modifier.fillMaxSize()) {
        val cell = size.width / (columns + 2f)
        val startX = (size.width - cell * columns) / 2f
        val centre = (columns - 1) / 2f
        for (row in 0 until rows) {
            for (col in 0 until columns) {
                val distance = abs(col - centre) / centre
                val maxRow = (rows - 1) * (1f - distance).coerceIn(0f, 1f)
                if (row > maxRow + 0.01f) continue
                val appear = ((progress * (columns + rows)) - col - row).coerceIn(0f, 1f)
                if (appear <= 0f) continue
                val side = cell * (0.70f + 0.30f * appear)
                val x = startX + col * cell + (cell - side) / 2f
                val y = row * cell * 0.94f + (cell - side) / 2f
                drawRoundRect(
                    color = colors[(row + col) % colors.size].copy(alpha = 0.62f * appear),
                    topLeft = Offset(x, y),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(cell * 0.05f)
                )
            }
        }
    }
}

/** Slide 4 / 5 / 8: concentric rounded frames in looping colours. */
@Composable
fun ConcentricFrames(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    background: Color,
    progress: Float = 1f,
    rings: Int = 14
) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(background)
        val step = size.width * 0.030f
        for (i in 0 until rings) {
            val inset = (rings - 1 - i) * step
            val w = size.width - inset * 2f
            val h = size.height - inset * 2f
            if (w <= 0f || h <= 0f) continue
            val appear = ((progress * (rings + 3)) - i).coerceIn(0f, 1f)
            if (appear <= 0f) continue
            drawRoundRect(
                color = colors[i % colors.size].copy(alpha = 0.92f * appear),
                topLeft = Offset(inset, inset),
                size = Size(w, h),
                cornerRadius = CornerRadius(min(w, h) * 0.09f),
                style = Stroke(width = step * 1.04f)
            )
        }
    }
}

/** Slide 5: vertical rainbow bar stack behind the featured song. */
@Composable
fun RainbowBars(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    progress: Float = 1f
) {
    Canvas(modifier.fillMaxSize()) {
        val bars = 24
        val barWidth = size.width / bars
        for (i in 0 until bars) {
            val appear = ((progress * 28f) - i).coerceIn(0f, 1f)
            if (appear <= 0f) continue
            val height = size.height * (0.34f + 0.22f * ((i * 37 % 9) / 8f))
            drawRect(
                color = colors[i % colors.size].copy(alpha = 0.5f * appear),
                topLeft = Offset(i * barWidth, (size.height - height) / 2f),
                size = Size(barWidth * 1.03f, height)
            )
        }
    }
}

/** Slide 8: twelve growing bars, one per month JAN..DES. */
@Composable
fun MonthBars(
    modifier: Modifier = Modifier,
    values: List<Int>,
    barColor: Color,
    progress: Float = 1f
) {
    Canvas(modifier.fillMaxSize()) {
        val count = values.size.coerceAtLeast(1)
        val gap = size.width * 0.016f
        val barWidth = (size.width - gap * (count + 1)) / count
        val peak = max(values.maxOrNull() ?: 1, 1)
        val top = size.height * 0.12f
        val bottom = size.height * 0.92f
        val chartHeight = bottom - top
        values.forEachIndexed { index, value ->
            val appear = ((progress * (count + 4)) - index).coerceIn(0f, 1f)
            val height = chartHeight * (value.toFloat() / peak) * appear
            if (height <= 0f) return@forEachIndexed
            val x = gap + index * (barWidth + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(barColor, barColor.copy(alpha = 0.78f)),
                    startY = bottom - height,
                    endY = bottom
                ),
                topLeft = Offset(x, bottom - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth * 0.32f)
            )
        }
        drawLine(
            color = barColor.copy(alpha = 0.30f),
            start = Offset(0f, bottom + 1f),
            end = Offset(size.width, bottom + 1f),
            strokeWidth = 1.4f
        )
    }
}

/** Slide 7: glow arcs suggesting upward movement. */
@Composable
fun EvolutionArcs(
    modifier: Modifier = Modifier,
    progress: Float = 1f
) {
    Canvas(modifier.fillMaxSize()) {
        for (i in 0..3) {
            rotate(degrees = -16f + i * 5f, pivot = Offset(size.width * 0.3f, size.height * 0.22f)) {
                drawOval(
                    color = if (i % 2 == 0) {
                        RecapPalette.HeroOrange.copy(alpha = 0.26f * progress)
                    } else {
                        RecapPalette.HeroMagenta.copy(alpha = 0.20f * progress)
                    },
                    topLeft = Offset(
                        size.width * (0.04f + i * 0.06f),
                        size.height * (0.06f + i * 0.05f)
                    ),
                    size = Size(size.width * 0.92f, size.height * 0.30f),
                    style = Stroke(width = size.width * 0.022f)
                )
            }
        }
    }
}
