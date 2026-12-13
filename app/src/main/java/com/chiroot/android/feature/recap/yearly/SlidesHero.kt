package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat

/**
 * Slide 1 - Hero (yearly-01.png).
 *
 * Layout numbers come from the reference capture (360dp viewport, DPR 2.4):
 * eyebrow baseline 30dp, headline block 361..410dp with 34dp cap height, subtitle at
 * 452dp, pill at 486dp, all on a 16dp gutter.
 */
@Composable
fun HeroSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        VinylScene(
            ellipses = HeroVinyl,
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val tight = stageWidth < 350.dp
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 44.dp)
            ) {
                ReportLabel(
                    text = "Chiroot · Yearly Recap",
                    style = ReportType.Kicker,
                    color = Color.White.copy(alpha = 0.80f),
                    modifier = Modifier.slideIn(animation.row(0))
                )
                Box(Modifier.weight(1f))
                Column(Modifier.slideIn(animation.row(1))) {
                    Text(
                        text = recap.year.toString(),
                        style = ReportType.HeroTitle,
                        color = Color.White,
                        modifier = Modifier.semantics { heading() },
                        maxLines = 1
                    )
                    Text(
                        text = "RECAP",
                        style = ReportType.HeroTitle,
                        color = Color.White,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = heroSubtitle(recap),
                    style = ReportType.HeroSub,
                    color = Color.White.copy(alpha = 0.84f),
                    modifier = Modifier.slideIn(animation.row(2))
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier
                        .slideIn(animation.row(3))
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = heroPill(tight, recap),
                        style = ReportType.Pill,
                        color = Color.White
                    )
                }
                Spacer(Modifier.height(if (tight) 18.dp else 40.dp))
            }
        }
    }
}

private fun heroSubtitle(recap: YearlyRecap): String {
    val period = "JANUARI — DESEMBER"
    val minutes = NumberFormat.thousands(recap.totalListeningMinutes)
    return "$period · $minutes menit didengarkan"
}

private fun heroPill(tight: Boolean, recap: YearlyRecap): String {
    val plays = NumberFormat.thousands(recap.totalPlays)
    return if (tight) {
        "$plays putar · ${recap.uniqueTrackCount} lagu"
    } else {
        "$plays kali putar · ${recap.uniqueTrackCount} lagu · ${recap.uniqueArtistCount} artis"
    }
}

/**
 * Slide 7 - Evolution (yearly-07.png).
 *
 * Contact sheet positions: h2 214dp, sub 244dp, four rows starting 281dp with a 45dp
 * pitch, footnote 454dp. Rows use the reference's `1fr auto auto` grid: label, value,
 * delta chip.
 */
@Composable
fun EvolutionSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        VinylScene(
            ellipses = EvolutionVinyl,
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 200.dp, bottom = 44.dp)
        ) {
            ReportLabel(
                text = "My Evolution",
                style = ReportType.H2,
                color = Color.White,
                modifier = Modifier
                    .slideIn(animation.row(0))
                    .semantics { heading() }
            )
            Spacer(Modifier.height(6.dp))
            ReportLabel(
                text = "Dibanding periode sebelumnya",
                style = ReportType.H2Sub,
                color = Color.White.copy(alpha = 0.76f),
                modifier = Modifier.slideIn(animation.row(0))
            )
            Spacer(Modifier.height(18.dp))
            val previous = recap.previousYear
            EvoRow(
                label = "Menit dengar",
                value = NumberFormat.thousands(recap.totalListeningMinutes),
                delta = deltaLabel(recap.totalListeningMinutes, previous?.totalListeningMinutes),
                modifier = Modifier.slideIn(animation.row(1))
            )
            Spacer(Modifier.height(9.dp))
            EvoRow(
                label = "Total putar",
                value = NumberFormat.thousands(recap.totalPlays),
                delta = deltaLabel(recap.totalPlays, previous?.totalPlays),
                modifier = Modifier.slideIn(animation.row(2))
            )
            Spacer(Modifier.height(9.dp))
            EvoRow(
                label = "Waktu di app",
                value = "${NumberFormat.thousands(recap.totalAppHours)}jam",
                delta = deltaLabel(recap.totalAppMinutes, previous?.totalAppMinutes),
                modifier = Modifier.slideIn(animation.row(3))
            )
            Spacer(Modifier.height(9.dp))
            EvoRow(
                label = "Loop replay",
                value = "${NumberFormat.thousands(recap.totalLoops)}x",
                delta = recap.loopSharePercent?.let { "${it.toInt()}% dari putaran" } ?: "—",
                neutral = true,
                modifier = Modifier.slideIn(animation.row(4))
            )
            Spacer(Modifier.height(12.dp))
            val anchor = recap.topArtists.firstOrNull()?.name
            Text(
                text = buildString {
                    if (anchor != null) append("Artis andalan: $anchor. ")
                    append("Tiap device yang login dengan akun Google yang sama ikut menambah angka ini.")
                },
                style = ReportType.Footnote,
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.slideIn(animation.row(4))
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

/** Percentage delta vs the previous period, or an honest dash when there is no baseline. */
internal fun deltaLabel(current: Int, previous: Int?): String {
    if (previous == null || previous <= 0) return "—"
    val delta = (current - previous).toDouble() / previous * 100.0
    val rounded = kotlin.math.round(delta).toInt()
    val sign = if (rounded > 0) "+" else ""
    return "$sign$rounded%"
}

@Composable
private fun EvoRow(
    label: String,
    value: String,
    delta: String,
    modifier: Modifier = Modifier,
    neutral: Boolean = false
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = ReportType.EvoKey,
            color = Color.White.copy(alpha = 0.86f),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = ReportType.EvoValue,
            color = Color.White
        )
        Spacer(Modifier.widthIn(min = 10.dp))
        val up = delta.startsWith("+")
        val down = delta.startsWith("-")
        val (bg, fg) = when {
            neutral -> Color.White.copy(alpha = 0.14f) to Color.White
            up -> Color(0xFF2EF096).copy(alpha = 0.22f) to Color(0xFF9DFFCD)
            down -> Color(0xFFFF5A5A).copy(alpha = 0.20f) to Color(0xFFFFC0C0)
            else -> Color.White.copy(alpha = 0.14f) to Color.White.copy(alpha = 0.8f)
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(bg)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text = delta, style = ReportType.EvoDelta, color = fg, maxLines = 1)
        }
    }
}

/**
 * Slide 9 - Outro (yearly-09.png).
 *
 * Two ranked columns at 73dp, minutes at 346dp, note at 394dp, full-width white pill
 * button. Footer hint is intentionally empty on this slide, as in the reference.
 */
@Composable
fun OutroSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    onOpenPlayer: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        VinylScene(
            ellipses = OutroVinyl,
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .slideIn(animation.row(0)),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutroColumn(
                    title = "Top Artists",
                    rows = recap.topArtists.take(5).map { it.name },
                    modifier = Modifier.weight(1f)
                )
                OutroColumn(
                    title = "Top Songs",
                    rows = recap.topTracks.take(5).map { it.title },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.slideIn(animation.row(2))
            ) {
                ReportLabel(
                    text = "Minutes listened",
                    style = ReportType.OutroKey,
                    color = Color.White.copy(alpha = 0.66f),
                    align = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = NumberFormat.thousands(recap.totalListeningMinutes),
                    style = ReportType.OutroNumber,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "TAHUN ${recap.year} · ${recap.totalListeningHours} jam di Chiroot · " +
                    "${NumberFormat.thousands(recap.totalPlays)} putaran",
                style = ReportType.OutroNote,
                color = Color.White.copy(alpha = 0.76f),
                modifier = Modifier.slideIn(animation.row(3))
            )
            Spacer(Modifier.height(26.dp))
            Box(
                Modifier
                    .slideIn(animation.row(4))
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White)
                    .clickable(enabled = onOpenPlayer != null) { onOpenPlayer?.invoke() }
                    .padding(horizontal = 30.dp, vertical = 15.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Buka Player",
                        style = ReportType.DoneLabel,
                        color = Color(0xFF08080A)
                    )
                    Spacer(Modifier.widthIn(min = 7.dp))
                    SparkGlyph()
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun OutroColumn(
    title: String,
    rows: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        ReportLabel(
            text = title,
            style = ReportType.OutroKey,
            color = Color.White.copy(alpha = 0.62f)
        )
        Spacer(Modifier.height(7.dp))
        rows.forEachIndexed { index, row ->
            Row(Modifier.padding(vertical = 2.dp)) {
                Text(
                    text = "${index + 1}",
                    style = ReportType.OutroRow,
                    color = Color.White.copy(alpha = 0.55f)
                )
                Spacer(Modifier.widthIn(min = 6.dp))
                Text(
                    text = row,
                    style = ReportType.OutroRow,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Four-point sparkle from the reference's "Buka Player ✦" label (the font has no U+2726). */
@Composable
private fun SparkGlyph() {
    androidx.compose.foundation.Canvas(Modifier.height(12.dp).widthIn(min = 12.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx, cy - r)
            quadraticBezierTo(cx + r * 0.12f, cy - r * 0.12f, cx + r, cy)
            quadraticBezierTo(cx + r * 0.12f, cy + r * 0.12f, cx, cy + r)
            quadraticBezierTo(cx - r * 0.12f, cy + r * 0.12f, cx - r, cy)
            quadraticBezierTo(cx - r * 0.12f, cy - r * 0.12f, cx, cy - r)
            close()
        }
        drawPath(path, Color(0xFF08080A))
    }
}
