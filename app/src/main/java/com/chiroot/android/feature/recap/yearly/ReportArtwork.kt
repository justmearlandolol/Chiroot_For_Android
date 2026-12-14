package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntSize

/**
 * Artwork ported 1:1 from the SVG blocks embedded in the published `yearly.html`.
 *
 * The web report draws each slide backdrop as an inline SVG on a 1080x1920 viewBox with
 * `preserveAspectRatio="xMidYMid slice"`. Every function here works in that same
 * 1080x1920 design space and is scaled to the composable with [DesignScale], so ring
 * counts, stroke widths, blur extents and rotations match the reference instead of
 * being re-invented. Blurred glows (the SVG `feGaussianBlur stdDeviation=22` ellipses)
 * become radial [Brush]es, which is how Compose expresses the same soft falloff.
 */
internal const val DesignW = 1080f
internal const val DesignH = 1920f

/** Maps the 1080x1920 design space onto the actual canvas, cropping like `slice`. */
private inline fun DrawScope.inDesignSpace(block: DrawScope.(Float, Offset) -> Unit) {
    val scale = maxOf(size.width / DesignW, size.height / DesignH)
    val origin = Offset(
        x = (size.width - DesignW * scale) / 2f,
        y = (size.height - DesignH * scale) / 2f
    )
    block(scale, origin)
}

/**
 * The report's depth tunnel: seven nested rounded rectangles, alternating stroke colours,
 * shrinking toward the centre. Used by slides 2, 4 and 5 (the published report reuses the
 * same generator with the palette of each slide).
 */
private val TunnelRings = listOf(
    Ring(0f, 0f, 1080f, 1920f, 30f, 24f),
    Ring(40f, 31f, 1000f, 1858f, 29f, 23f),
    Ring(80f, 62f, 920f, 1795f, 28f, 22f),
    Ring(120f, 94f, 840f, 1733f, 27f, 21f),
    Ring(160f, 125f, 760f, 1670f, 26f, 20f),
    Ring(200f, 156f, 680f, 1608f, 25f, 19f),
    Ring(240f, 187f, 600f, 1546f, 24f, 18f),
    Ring(280f, 218f, 520f, 1483f, 23f, 17f),
    Ring(320f, 250f, 440f, 1421f, 22f, 16f),
    Ring(360f, 281f, 360f, 1358f, 21f, 15f),
    Ring(400f, 312f, 280f, 1296f, 20f, 14f),
    Ring(440f, 343f, 200f, 1234f, 19f, 13f),
    Ring(480f, 374f, 120f, 1171f, 18f, 12f)
)

private data class Ring(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val stroke: Float,
    val radius: Float
)

private val TunnelOpacities = listOf(
    0.95f, 0.90f, 0.85f, 0.80f, 0.75f, 0.70f, 0.65f, 0.60f, 0.55f, 0.50f, 0.45f, 0.40f, 0.35f
)

/** Slide 2 (minutes): teal/green tunnel on a near-black base. */
@Composable
fun MinutesTunnel(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF04100E))
        inDesignSpace { s, o ->
            TunnelRings.forEachIndexed { i, r ->
                val t = (progress * 1.15f - i * 0.012f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val color = when (i % 3) {
                    0 -> Color(0xFF2FF5A0)
                    1 -> Color(0xFF0F7F5C)
                    else -> Color(0xFF1EE6FF)
                }
                drawRoundRect(
                    color = color.copy(alpha = TunnelOpacities[i] * t),
                    topLeft = o + Offset(r.x, r.y) * s,
                    size = Size(r.w * s, r.h * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r.radius * s),
                    style = Stroke(width = r.stroke * s)
                )
            }
            // Base gradient wash + bottom shade, as in the SVG.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f),
                        Color.Black.copy(alpha = 0.05f),
                        Color.Black.copy(alpha = 0.55f)
                    ),
                    startY = 0f,
                    endY = DesignH * s
                ),
                topLeft = o,
                size = Size(DesignW * s, DesignH * s)
            )
        }
    }
}

/** Slide 4 (top artists): violet / blue / magenta tunnel with a cool gradient overlay. */
@Composable
fun ArtistsTunnel(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF3B46FF))
        inDesignSpace { s, o ->
            TunnelRings.forEachIndexed { i, r ->
                val t = (progress * 1.15f - i * 0.012f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val color = when (i % 4) {
                    0 -> Color(0xFF19D3F3)
                    1 -> Color(0xFF5A2BFF)
                    2 -> Color(0xFFFF2FBF)
                    else -> Color(0xFF7EF6C8)
                }
                drawRoundRect(
                    color = color.copy(alpha = TunnelOpacities[i] * t),
                    topLeft = o + Offset(r.x, r.y) * s,
                    size = Size(r.w * s, r.h * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r.radius * s),
                    style = Stroke(width = r.stroke * s)
                )
            }
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFFF2FBF).copy(alpha = 0.25f), Color(0xFF7EF6C8).copy(alpha = 0.25f)),
                    start = Offset(DesignW * s, 0f),
                    end = Offset(0f, DesignH * s)
                ),
                topLeft = o,
                size = Size(DesignW * s, DesignH * s)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.55f)),
                    startY = 0f,
                    endY = DesignH * s
                ),
                topLeft = o,
                size = Size(DesignW * s, DesignH * s)
            )
        }
    }
}

/**
 * Slide 5 (top song): the reference's concentric rounded-rectangle bands.
 *
 * Ported 1:1 from the inline SVG in the published report (viewBox 1080x1920). The artwork is
 * **thirteen stroked rounded rects** whose stroke colours cycle blue / violet / cyan / azure,
 * each with its own opacity, plus a `rcshade` gradient at 0.16. The preview PNG shows vertical
 * stripe fields because the tunnel is cropped by `slice` and overlapped by the poster; there is
 * no second, shrunken tunnel pass.
 *
 * The previous implementation drew two interleaved passes with 0.88-0.92 alpha, which produced
 * a dense, muddy stripe field that did not match the reference.
 */
private val BandColors = listOf(
    Color(0xFF2B2BFF), // blue-violet
    Color(0xFF7C5CFF), // violet
    Color(0xFF00DCC8), // cyan
    Color(0xFF19B3FF)  // azure
)

@Composable
fun TopSongBands(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF2B2BFF))
        inDesignSpace { s, o ->
            TunnelRings.forEachIndexed { i, r ->
                val t = (progress * 1.25f - i * 0.014f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                drawRoundRect(
                    color = BandColors[i % BandColors.size].copy(alpha = TunnelOpacities[i] * t),
                    topLeft = o + Offset(r.x, r.y) * s,
                    size = Size(r.w * s, r.h * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r.radius * s),
                    style = Stroke(width = r.stroke * s)
                )
            }
            // rcshade at 0.16 - a light wash, not a heavy one: the bands must stay saturated.
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.25f * 0.16f),
                    0.45f to Color.Black.copy(alpha = 0.05f * 0.16f),
                    1f to Color.Black.copy(alpha = 0.55f * 0.16f)
                ),
                topLeft = o,
                size = Size(DesignW * s, DesignH * s)
            )
        }
    }
}

/**
 * Kept as an alias so existing call sites and the render harness keep compiling; the
 * implementation is now [TopSongBands]. Prefer [TopSongBands] in new code.
 */
@Composable
fun TopSongStripes(progress: Float, modifier: Modifier = Modifier) =
    TopSongBands(progress, modifier)

/** Slide 3 / 6 / 8: the pixel "chevron" of translucent squares hugging the top edge. */
@Composable
fun PixelChevron(colors: List<Color>, progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        inDesignSpace { s, o ->
            ChevronSquares.forEachIndexed { i, q ->
                val t = (progress * 1.3f - i * 0.018f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val c = colors[i % colors.size]
                drawRect(
                    color = c.copy(alpha = q.alpha * t),
                    topLeft = o + Offset(q.x, q.y) * s,
                    size = Size(q.size * s, q.size * s)
                )
            }
        }
    }
}

private data class Square(val x: Float, val y: Float, val size: Float, val alpha: Float)

/** Exact square list from the report SVG (slides 3, 6 and 8 share the geometry). */
private val ChevronSquares = listOf(
    Square(0f, 0f, 60f, 0.92f), Square(980f, 0f, 60f, 0.85f),
    Square(58f, 36f, 90f, 0.84f), Square(888f, 30f, 90f, 0.77f),
    Square(116f, 72f, 120f, 0.76f), Square(796f, 60f, 120f, 0.69f),
    Square(174f, 108f, 150f, 0.68f), Square(704f, 90f, 150f, 0.61f),
    Square(232f, 144f, 180f, 0.60f), Square(612f, 120f, 180f, 0.53f),
    Square(290f, 180f, 210f, 0.52f), Square(520f, 150f, 210f, 0.45f),
    Square(348f, 216f, 240f, 0.44f), Square(428f, 180f, 240f, 0.37f)
)

/**
 * Slides 1, 7, 9: blurred vinyl discs with a white highlight ring, over near-black.
 *
 * Ported from the report SVG, including the parts the first port missed:
 *
 *  * discs are filled with a *linear* gradient (`rg`, 45deg), not a radial one;
 *  * each disc sits in `<g filter="feGaussianBlur stdDeviation=22">`, so the disc has soft,
 *    feathered edges instead of a hard ellipse outline;
 *  * the highlight is a separate ellipse at `cy + 40`, `fill="none"`,
 *    `stroke="#ffffff" stroke-width="7"` inside a second `stdDeviation=7` blur;
 *  * one `rcshade` gradient at the SVG's own opacity closes the composition.
 *
 * Compose has no vector blur, so the blur is reproduced with concentric feathered passes:
 * a few broad low-alpha strokes for the 22 blur and a few tighter ones for the 7 blur. This
 * is an approximation - the silhouette is right and the falloff is smooth, but it is not a
 * true gaussian - so the harness records it as a known deviation.
 */
@Composable
fun VinylScene(
    ellipses: List<VinylEllipse>,
    progress: Float,
    modifier: Modifier = Modifier,
    shadeOpacity: Float = 0.42f
) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF050506))
        inDesignSpace { s, o ->
            ellipses.forEachIndexed { i, e ->
                val t = (progress * 1.2f - i * 0.03f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val centre = o + Offset(e.cx, e.cy) * s
                rotate(e.rotate, pivot = centre) {
                    // --- disc: linear gradient + feathered edge (blur 22) ---
                    val discTopLeft = o + Offset(e.cx - e.rx, e.cy - e.ry) * s
                    val discSize = Size(e.rx * 2f * s, e.ry * 2f * s)
                    val discBrush = Brush.linearGradient(
                        0f to e.from.copy(alpha = e.opacity * t),
                        1f to e.to.copy(alpha = e.opacity * t),
                        start = discTopLeft,
                        end = o + Offset(e.cx + e.rx, e.cy + e.ry) * s
                    )
                    // Feathered rim: wide, low-alpha strokes shrink the perceived edge hardness.
                    val feather = listOf(
                        0.30f to 1.00f, 0.24f to 0.94f, 0.19f to 0.88f,
                        0.15f to 0.82f, 0.11f to 0.76f, 0.08f to 0.70f
                    )
                    feather.forEach { (alpha, inset) ->
                        drawOval(
                            brush = discBrush,
                            topLeft = Offset(
                                discTopLeft.x + discSize.width * (1f - inset) / 2f,
                                discTopLeft.y + discSize.height * (1f - inset) / 2f
                            ),
                            size = Size(discSize.width * inset, discSize.height * inset),
                            alpha = alpha * t
                        )
                    }
                    // Solid core keeps the disc readable instead of becoming a grey blob.
                    drawOval(
                        brush = discBrush,
                        topLeft = Offset(
                            discTopLeft.x + discSize.width * 0.11f,
                            discTopLeft.y + discSize.height * 0.11f
                        ),
                        size = Size(discSize.width * 0.78f, discSize.height * 0.78f)
                    )

                    // --- highlight: fill=none, stroke 7, blur 7, opacity 0.5 ---
                    val hlTopLeft = o + Offset(e.cx - e.hlRx, e.cy + 40f - e.hlRy) * s
                    val hlSize = Size(e.hlRx * 2f * s, e.hlRy * 2f * s)
                    listOf(0.26f to 4f, 0.15f to 8f, 0.07f to 14f).forEach { (a, w) ->
                        drawOval(
                            color = Color.White.copy(alpha = a * t),
                            topLeft = hlTopLeft,
                            size = hlSize,
                            style = Stroke(width = w * s)
                        )
                    }
                }
            }
            if (shadeOpacity > 0f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f * shadeOpacity),
                        0.45f to Color.Black.copy(alpha = 0.05f * shadeOpacity),
                        1f to Color.Black.copy(alpha = 0.55f * shadeOpacity)
                    ),
                    topLeft = o,
                    size = Size(DesignW * s, DesignH * s)
                )
            }
        }
    }
}

/** One vinyl disc from the report SVG: geometry, rotation, opacity and its linear gradient. */
data class VinylEllipse(
    val cx: Float,
    val cy: Float,
    val rx: Float,
    val ry: Float,
    val hlRx: Float,
    val hlRy: Float,
    val rotate: Float,
    val opacity: Float,
    val from: Color,
    val to: Color
)

/** yearly-01 / yearly-09 hero discs. */
val HeroVinyl = listOf(
    VinylEllipse(209f, 167f, 641f, 218f, 398f, 74f, -19f, 0.93f, Color(0xFFFF2F7D), Color(0xFFB9104B)),
    VinylEllipse(147f, 532f, 648f, 222f, 402f, 75f, 10f, 0.76f, Color(0xFFFF7A2F), Color(0xFF5C0424)),
    VinylEllipse(160f, 645f, 516f, 185f, 320f, 63f, 9f, 0.84f, Color(0xFFFF2F7D), Color(0xFFB9104B)),
    VinylEllipse(838f, 969f, 599f, 254f, 371f, 87f, 7f, 0.80f, Color(0xFFFF7A2F), Color(0xFF5C0424))
)

/** yearly-09 outro repeats the hero art with slightly different discs. */
val OutroVinyl = listOf(
    VinylEllipse(209f, 171f, 405f, 141f, 251f, 48f, 0f, 0.94f, Color(0xFFFF2F7D), Color(0xFFB9104B)),
    VinylEllipse(212f, 463f, 505f, 137f, 313f, 46f, -3f, 0.99f, Color(0xFFFF7A2F), Color(0xFF5C0424)),
    VinylEllipse(249f, 788f, 603f, 216f, 374f, 74f, -32f, 0.88f, Color(0xFFFF2F7D), Color(0xFFB9104B)),
    VinylEllipse(693f, 886f, 448f, 220f, 278f, 75f, -27f, 0.90f, Color(0xFFFF7A2F), Color(0xFF5C0424))
)

/** yearly-07 evolution discs: red/orange, heavier red bias. */
val EvolutionVinyl = listOf(
    VinylEllipse(209f, 209f, 583f, 184f, 361f, 62f, -15f, 0.86f, Color(0xFFFF3B1F), Color(0xFFC9102F)),
    VinylEllipse(787f, 450f, 476f, 203f, 295f, 69f, -25f, 0.97f, Color(0xFFFF8A3D), Color(0xFF5C0424)),
    VinylEllipse(261f, 750f, 481f, 186f, 298f, 63f, 40f, 0.87f, Color(0xFFFF3B1F), Color(0xFFC9102F)),
    VinylEllipse(452f, 994f, 636f, 199f, 394f, 68f, 8f, 0.75f, Color(0xFFFF8A3D), Color(0xFF5C0424))
)

/** Vertical page wash used by slides 2/3/4/5/6/8 before artwork is enabled. */
fun reportBackground(start: Color, mid: Color, end: Color): Brush =
    Brush.verticalGradient(listOf(start, mid, end))

/** Exposed for tests: design-space helper arithmetic. */
internal fun designScale(canvas: IntSize): Float =
    maxOf(canvas.width / DesignW, canvas.height / DesignH)

/** Rect helper kept tiny; used by tests that assert cropping math. */
internal fun centerCropOffset(canvas: IntSize, scale: Float): Offset =
    Offset((canvas.width - DesignW * scale) / 2f, (canvas.height - DesignH * scale) / 2f)
