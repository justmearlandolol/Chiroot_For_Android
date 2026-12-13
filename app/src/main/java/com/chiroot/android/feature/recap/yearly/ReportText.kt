package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Type ramp measured from the nine `yearly-0*.png` references.
 *
 * Each size below is derived from a measured cap height in the PNGs (see
 * `docs/TYPOGRAPHY_SPEC.md`). Cap heights, not nominal CSS `clamp()` values, are the
 * authority: the published PNGs do not reproduce the CSS media queries exactly, so
 * matching the pixels is what makes the native render look identical.
 *
 * Reference frame: 864px wide capture of a 360dp viewport (DPR 2.4), cap height is
 * 0.745em for Plus Jakarta Sans, so `sp = capPx / 2.4 / 0.745`.
 */
object ReportType {
    /** Slide 1 headline "2025 / RECAP": 34.2dp cap -> 45sp, line-height 0.90. */
    val HeroTitle = TextStyle(fontSize = 45.sp, lineHeight = 41.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.35).sp)

    /** Slide 2 big number: 72dp digit height -> 95sp, line-height 0.84. */
    val BigNumber = TextStyle(fontSize = 95.sp, lineHeight = 80.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-4.75).sp)

    /** Big-number unit ("MENIT"): 7sp cap -> ~13sp with .16em tracking. */
    val BigNumberUnit = TextStyle(fontSize = 13.sp, lineHeight = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.1.sp)

    /** Section headings: 20dp cap -> 26.8sp, uppercase, line-height 1.0. */
    val H2 = TextStyle(fontSize = 26.8.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.54).sp)

    /** H2 sub line: 4.4dp cap -> ~11sp, uppercase. */
    val H2Sub = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.44.sp)

    /** Eyebrow / kicker above content: 5.4dp cap -> ~10sp, .22em tracking. */
    val Kicker = TextStyle(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.2.sp)

    /** Hero subtitle ("JANUARI - DESEMBER - 9.063 menit didengarkan"). */
    val HeroSub = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.39.sp)

    /** Hero pill / badge text. */
    val Pill = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.66.sp)

    /** Body copy under the big number. */
    val Lead = TextStyle(fontSize = 13.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)

    /** Ranked row title. */
    val RowTitle = TextStyle(fontSize = 14.6.sp, lineHeight = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.15).sp)

    /** Ranked row secondary line (artist / minutes). */
    val RowSub = TextStyle(fontSize = 11.6.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold)

    /** Ranked row metric on the right ("876x"). */
    val RowMetric = TextStyle(fontSize = 12.2.sp, lineHeight = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.24.sp)

    /** Rank numeral on the left of a row. */
    val Rank = TextStyle(fontSize = 17.sp, lineHeight = 20.sp, fontWeight = FontWeight.ExtraBold)

    /** Stat card label. */
    val StatLabel = TextStyle(fontSize = 9.6.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.35.sp)

    /** Stat card value. */
    val StatValue = TextStyle(fontSize = 24.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.48).sp)

    /** Evolution row key. */
    val EvoKey = TextStyle(fontSize = 11.8.sp, lineHeight = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.18.sp)

    /** Evolution row value. */
    val EvoValue = TextStyle(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)

    /** Evolution delta chip. */
    val EvoDelta = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold)

    /** "Words" card word. */
    val WordTitle = TextStyle(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.2).sp)

    /** "Words" card description. */
    val WordBody = TextStyle(fontSize = 11.3.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold)

    /** Footnote under charts/lists. */
    val Footnote = TextStyle(fontSize = 11.3.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)

    /** Chart value above a bar. */
    val BarValue = TextStyle(fontSize = 9.4.sp, lineHeight = 11.sp, fontWeight = FontWeight.ExtraBold)

    /** Chart month label under a bar. */
    val BarLabel = TextStyle(fontSize = 9.8.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.59.sp)

    /** Poster title (slide 5). */
    val PosterTitle = TextStyle(fontSize = 30.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp)

    /** Poster artist line. */
    val PosterArtist = TextStyle(fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)

    /** Poster metric key / value. */
    val PosterKey = TextStyle(fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)

    /** Poster metric value. */
    val PosterValue = TextStyle(fontSize = 20.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold)

    /** Outro column heading. */
    val OutroKey = TextStyle(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)

    /** Outro list row. */
    val OutroRow = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)

    /** Outro minutes number. */
    val OutroNumber = TextStyle(fontSize = 47.sp, lineHeight = 48.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.9).sp)

    /** Outro note under the number. */
    val OutroNote = TextStyle(fontSize = 11.5.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold)

    /** Outro primary button label. */
    val DoneLabel = TextStyle(fontSize = 14.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.3.sp)
}

/**
 * Uppercase helper. Compose has no `text-transform`, so labels are uppercased at the call
 * site; keeping it explicit avoids surprising casing changes in Indonesian copy.
 */
@Composable
fun ReportLabel(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = 1
) {
    Text(
        text = text.uppercase(),
        style = style,
        color = color,
        modifier = modifier,
        textAlign = align,
        maxLines = maxLines
    )
}

/**
 * Arrow used in the footer hint: the supplied font subset has no U+2192, so the glyph is
 * drawn as two lines instead of risking a tofu box.
 */
@Composable
fun InlineArrow(color: Color, width: Dp = 9.dp) {
    Canvas(Modifier.size(width = width, height = width * 0.8f)) {
        val y = size.height / 2f
        val stroke = 1.1.dp.toPx()
        drawLine(color, Offset(0f, y), Offset(size.width, y), stroke)
        drawLine(color, Offset(size.width * 0.6f, y - size.height * 0.32f), Offset(size.width, y), stroke)
        drawLine(color, Offset(size.width * 0.6f, y + size.height * 0.32f), Offset(size.width, y), stroke)
    }
}
