package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    content: @Composable () -> Unit
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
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
                    start = 20.dp,
                    end = 20.dp,
                    top = insets.calculateTopPadding() + 8.dp,
                    bottom = insets.calculateBottomPadding() + 8.dp
                )
        ) {
            RecapProgressRail(
                current = slideIndex,
                total = totalSlides,
                onSelect = onSelectSlide
            )
            Spacer(Modifier.weight(1f))
            RecapFooterRow(label = footerLabel, preview = preview)
        }
    }
}

/** Nine tappable segments; the a11y node announces position, segments are labelled. */
@Composable
fun RecapProgressRail(
    current: Int,
    total: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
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
                        if (filled) Color.White.copy(alpha = 0.96f)
                        else Color.White.copy(alpha = 0.26f)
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
    preview: Boolean = false
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.32f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(14.dp)) {
                val path = Path().apply {
                    val w = size.width
                    val h = size.height
                    moveTo(w / 2f, 0f)
                    quadraticBezierTo(w * 0.58f, h * 0.42f, w, h / 2f)
                    quadraticBezierTo(w * 0.58f, h * 0.58f, w / 2f, h)
                    quadraticBezierTo(w * 0.42f, h * 0.58f, 0f, h / 2f)
                    quadraticBezierTo(w * 0.42f, h * 0.42f, w / 2f, 0f)
                    close()
                }
                drawPath(path, Color.White)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = if (preview) "PREVIEW · DATA DESAIN" else "TAP / → UNTUK LANJUT",
            color = Color.White.copy(alpha = 0.70f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.2.sp
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = label.uppercase(),
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.widthIn(min = 62.dp),
            textAlign = TextAlign.End
        )
    }
}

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
