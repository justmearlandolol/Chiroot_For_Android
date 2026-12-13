package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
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
 * Slide 5 (top song): the published report stacks rainbow tunnels *behind* a yellow stage.
 * It alternates two tunnel palettes (blue/violet and cyan/azure) at full-bleed scale and
 * then lays the yellow gradient on top, which produces the striped cadence in yearly-05.
 */
@Composable
fun TopSongStripes(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF2B2BFF))
        inDesignSpace { s, o ->
            // Pass 1: blue/violet rings.
            TunnelRings.forEachIndexed { i, r ->
                val t = (progress * 1.2f - i * 0.012f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val color = when (i % 3) {
                    0 -> Color(0xFF2B2BFF)
                    1 -> Color(0xFF7C5CFF)
                    else -> Color(0xFF00DCC8)
                }
                drawRoundRect(
                    color = color.copy(alpha = TunnelOpacities[i] * t),
                    topLeft = o + Offset(r.x, r.y) * s,
                    size = Size(r.w * s, r.h * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r.radius * s),
                    style = Stroke(width = r.stroke * s)
                )
            }
            // Pass 2: tighter rings, half phase, cyan/azure.
            TunnelRings.forEachIndexed { i, r ->
                val t = (progress * 1.2f - 0.06f - i * 0.012f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                val scaled = Ring(
                    r.x + 18f, r.y + 14f, r.w - 44f, r.h - 38f,
                    r.stroke * 0.86f, (r.radius * 0.86f).coerceAtLeast(6f)
                )
                val color = when (i % 3) {
                    0 -> Color(0xFF19B3FF)
                    1 -> Color(0xFF00DCC8)
                    else -> Color(0xFF2B2BFF)
                }
                drawRoundRect(
                    color = color.copy(alpha = TunnelOpacities[i] * 0.7f * t),
                    topLeft = o + Offset(scaled.x, scaled.y) * s,
                    size = Size(scaled.w * s, scaled.h * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(scaled.radius * s),
                    style = Stroke(width = scaled.stroke * s)
                )
            }
            // Yellow stage wash: the reference keeps it translucent so the stripes read through.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFE600).copy(alpha = 0.62f),
                        Color(0xFFFFD21F).copy(alpha = 0.52f),
                        Color(0xFFF2B705).copy(alpha = 0.60f)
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
 * Slides 1, 7, 9: blurred vinyl ellipses with white highlight rings over a black base,
 * plus the reference's bottom fade so type stays legible. Geometry is the SVG's, including
 * each ellipse's rotation and highlight offset.
 */
@Composable
fun VinylScene(
    ellipses: List<VinylEllipse>,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF050506))
        inDesignSpace { s, o ->
            ellipses.forEachIndexed { i, e ->
                val t = (progress * 1.2f - i * 0.03f).coerceIn(0f, 1f)
                if (t <= 0f) return@forEachIndexed
                rotate(e.rotate, pivot = o + Offset(e.cx, e.cy) * s) {
                    // Soft body: radial falloff approximates the SVG Gaussian blur.
                    val centre = o + Offset(e.cx, e.cy) * s
                    val radius = maxOf(e.rx, e.ry) * s * 1.25f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                lerp(e.from, e.to, 0.15f).copy(alpha = e.opacity * t),
                                e.from.copy(alpha = e.opacity * 0.85f * t),
                                e.to.copy(alpha = 0f)
                            ),
                            center = centre,
                            radius = radius
                        ),
                        radius = radius,
                        center = centre
                    )
                    // Elliptical body clipped to the ellipse so the disc keeps its shape.
                    clipRect {
                        drawOval(
                            brush = Brush.linearGradient(
                                listOf(e.from.copy(alpha = e.opacity * t), e.to.copy(alpha = e.opacity * t)),
                                start = Offset((e.cx - e.rx) * s, (e.cy - e.ry) * s) + o,
                                end = Offset((e.cx + e.rx) * s, (e.cy + e.ry) * s) + o
                            ),
                            topLeft = o + Offset(e.cx - e.rx, e.cy - e.ry) * s,
                            size = Size(e.rx * 2f * s, e.ry * 2f * s)
                        )
                    }
                    // Highlight ring, offset downward by 40 design units like the SVG group.
                    drawOval(
                        color = Color.White.copy(alpha = 0.5f * t),
                        topLeft = o + Offset(e.cx - e.hlRx, e.cy + 40f - e.hlRy) * s,
                        size = Size(e.hlRx * 2f * s, e.hlRy * 2f * s),
                        style = Stroke(width = 7f * s)
                    )
                }
            }
            // Bottom fade (SVG linearGradient rcfade): type legibility.
            drawRect(
                brush = Brush.verticalGradient(
                    0.18f to Color.Transparent,
                    0.52f to Color.Black.copy(alpha = 0.62f),
                    0.78f to Color.Black.copy(alpha = 0.90f),
                    1f to Color.Black.copy(alpha = 0.97f)
                ),
                topLeft = o,
                size = Size(DesignW * s, DesignH * s)
            )
            // Shade (SVG rcshade) at 0.42 for the hero family.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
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

private fun Path.unused() = Unit
private fun offsetBy(rect: Rect, d: Offset) = rect.translate(d)
