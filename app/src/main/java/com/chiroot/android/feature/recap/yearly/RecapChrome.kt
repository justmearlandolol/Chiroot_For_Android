package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared frame for every recap slide: safe areas on all four edges, a nine-segment
 * progress rail, and the footer chrome ("TAP / → UNTUK LANJUT" + slide label).
 *
 * Content is drawn edge-to-edge *behind* the chrome, exactly like the web report.
 */
@Composable
fun YearlySlideFrame(
    slideIndex: Int,
    totalSlides: Int,
    footerLabel: String,
    background: Color,
    onSelectSlide: (Int) -> Unit,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    ink: Color = Color.White,
    /**
     * Chrome insets. Production uses the window's safe drawing insets; the render harness
     * passes an explicit value because a Robolectric activity has no real window insets and
     * would otherwise draw the rail/footer under the status bar - or not at all.
     */
    insets: PaddingValues? = null,
    content: @Composable () -> Unit
) {
    val windowInsets = WindowInsets.safeDrawing.asPaddingValues()
    val insets = insets ?: windowInsets
    Box(
        modifier
            .fillMaxSize()
            .background(background)
    ) {
        content()

        Column(
            Modifier
                .fillMaxSize()
                .padding(
                    start = RailInset,
                    end = RailInset,
                    top = insets.calculateTopPadding() + 10.dp,
                    bottom = insets.calculateBottomPadding() + 8.dp
                )
        ) {
            RecapProgressRail(
                current = slideIndex,
                total = totalSlides,
                onSelect = onSelectSlide,
                ink = ink
            )
            Spacer(Modifier.weight(1f))
            RecapFooterRow(label = footerLabel, preview = preview, ink = ink)
        }
    }
}

/** Nine tappable segments; the a11y node announces position, segments are labelled. */
@Composable
fun RecapProgressRail(
    current: Int,
    total: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    ink: Color = Color.White
) {
    Row(
        modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Progres recap, slide ${current + 1} dari $total"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val filled = index <= current
            Box(
                Modifier
                    .weight(1f)
                    .height(3.dp)
                    .padding(horizontal = 2.dp)
                    .background(
                        when {
                            !filled -> ink.copy(alpha = 0.26f)
                            index < current -> ink.copy(alpha = 0.96f)
                            // Current segment: white in the reference, black on yellow slides.
                            else -> ink
                        },
                        RoundedCornerShape(99.dp)
                    )
                    .semantics {
                        contentDescription = if (filled) {
                            "Slide ${index + 1}, sudah dilewati"
                        } else {
                            "Slide ${index + 1}, belum dilewati"
                        }
                    }
                    .clickable(onClickLabel = "Buka slide ${index + 1}") { onSelect(index) }
            )
        }
    }
}

@Composable
fun RecapFooterRow(
    label: String,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    ink: Color = Color.White
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 26dp outlined star, matching the report's footer glyph. Drawn as a vector
        // because the supplied font subset has no U+2605.
        Box(
            Modifier
                .size(StarSize)
                .clip(CircleShape)
                .border(1.4.dp, ink.copy(alpha = 0.82f), CircleShape)
                .semantics { contentDescription = "Star" },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(13.dp)) {
                val path = Path().apply {
                    val w = size.width
                    val h = size.height
                    moveTo(w * 0.5f, 0f)
                    lineTo(w * 0.62f, h * 0.34f)
                    lineTo(w, h * 0.36f)
                    lineTo(w * 0.70f, h * 0.60f)
                    lineTo(w * 0.80f, h)
                    lineTo(w * 0.50f, h * 0.76f)
                    lineTo(w * 0.20f, h)
                    lineTo(w * 0.30f, h * 0.60f)
                    lineTo(w * 0f, h * 0.36f)
                    lineTo(w * 0.38f, h * 0.34f)
                    close()
                }
                drawPath(path, ink.copy(alpha = 0.92f))
            }
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (preview) "PREVIEW · DATA DESAIN" else "TAP / ",
                color = ink.copy(alpha = 0.42f),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.26.sp
            )
            if (!preview) {
                // Arrow drawn natively: the font subset has no U+2192.
                Canvas(Modifier.size(width = 9.dp, height = 8.dp)) {
                    val y = size.height / 2f
                    drawLine(ink.copy(alpha = 0.42f), Offset(0f, y), Offset(size.width, y), 1.1.dp.toPx())
                    drawLine(
                        ink.copy(alpha = 0.42f),
                        Offset(size.width * 0.62f, y - size.height * 0.30f),
                        Offset(size.width, y),
                        1.1.dp.toPx()
                    )
                    drawLine(
                        ink.copy(alpha = 0.42f),
                        Offset(size.width * 0.62f, y + size.height * 0.30f),
                        Offset(size.width, y),
                        1.1.dp.toPx()
                    )
                }
                Text(
                    text = " UNTUK LANJUT",
                    color = ink.copy(alpha = 0.42f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.26.sp
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = label.uppercase(),
            color = ink.copy(alpha = 0.78f),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.47.sp,
            modifier = Modifier.widthIn(min = 66.dp),
            textAlign = TextAlign.End
        )
    }
}

/** Rail side inset measured from the references: 34dp on a 360dp-wide screen. */
val RailInset = 16.dp

/** Footer star diameter from the references (26dp). */
val StarSize = 26.dp

/** Uppercase eyebrow used at the top of several slides. */
@Composable
fun SlideEyebrow(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 11
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        modifier = modifier.semantics { heading() }
    )
}

/** Shared "no data" card so every slide fails honestly and consistently. */
@Composable
fun SlideNotice(
    text: String,
    modifier: Modifier = Modifier,
    dark: Boolean = false
) {
    Box(
        modifier
            .fillMaxWidth()
            .background(
                if (dark) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.13f),
                androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = text,
            color = if (dark) Color.Black.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.90f),
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}
