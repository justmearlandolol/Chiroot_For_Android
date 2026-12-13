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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat

/**
 * Slide 1 — Hero (yearly-01.png).
 *
 * Black vinyl artwork, "2025 / RECAP" stacked display type, period + minutes line,
 * and a bordered pill with plays / unique songs / unique artists.
 */
@Composable
fun HeroSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        VinylBackdrop(
            progress = animation.artworkProgress,
            modifier = Modifier.graphicsLayer {
                // Very slow scale-in; reads as the record settling, not as a zoom.
                val p = animation.artworkProgress
                scaleX = 0.94f + 0.06f * p
                scaleY = 0.94f + 0.06f * p
                alpha = 0.55f + 0.45f * p
            }
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val tight = stageWidth < 380.dp
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 26.dp, end = 26.dp, bottom = 74.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                SlideEyebrow(
                    text = "CHIROOT · YEARLY RECAP",
                    color = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.padding(bottom = 20.dp)
                )
                Text(
                    text = recap.year.toString(),
                    color = Color.White,
                    fontSize = if (tight) 62.sp else 80.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = (if (tight) 58 else 72).sp,
                    letterSpacing = (-2).sp,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "RECAP",
                    color = Color.White,
                    fontSize = if (tight) 62.sp else 80.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = (if (tight) 62 else 74).sp,
                    letterSpacing = (-2).sp
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "JANUARI — DESEMBER · ${NumberFormat.thousands(recap.totalListeningMinutes)} menit didengarkan",
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.38f),
                            RoundedCornerShape(30.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${NumberFormat.thousands(recap.totalPlays)} KALI PUTAR · " +
                            "${recap.uniqueTrackCount} LAGU · ${recap.uniqueArtistCount} ARTIS",
                        color = Color.White.copy(alpha = 0.96f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                }
            }
        }
    }
}

/**
 * Slide 7 — My Evolution (yearly-07.png).
 *
 * Four metric rows with YoY pills. When there is no previous year the comparison is
 * replaced with an explicit explanation — never an invented percentage.
 */
@Composable
fun EvolutionSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    val previous = recap.previousYear
    Box(modifier.fillMaxSize()) {
        EvolutionArcs(progress = animation.artworkProgress)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, bottom = 74.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "MY EVOLUTION",
                    color = Color.White,
                    fontSize = if (stageWidth < 380.dp) 38.sp else 50.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 50.sp,
                    letterSpacing = (-1).sp,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "DIBANDING PERIODE SEBELUMNYA",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(22.dp))

                if (previous == null) {
                    SlideNotice(
                        "Belum ada data tahun sebelumnya, jadi perbandingan year-over-year " +
                            "disembunyikan. Kami tidak mengarang persentase."
                    )
                } else {
                    EvolutionRow(
                        label = "MENIT DENGAR",
                        value = NumberFormat.thousands(recap.totalListeningMinutes),
                        delta = NumberFormat.percentDelta(recap.totalListeningMinutes, previous.totalListeningMinutes)
                    )
                    Spacer(Modifier.height(10.dp))
                    EvolutionRow(
                        label = "TOTAL PUTAR",
                        value = NumberFormat.thousands(recap.totalPlays),
                        delta = NumberFormat.percentDelta(recap.totalPlays, previous.totalPlays)
                    )
                    Spacer(Modifier.height(10.dp))
                    EvolutionRow(
                        label = "WAKTU DI APP",
                        value = "${NumberFormat.thousands(recap.totalAppHours)}jam",
                        delta = NumberFormat.percentDelta(recap.totalAppMinutes, previous.totalAppMinutes)
                    )
                    Spacer(Modifier.height(10.dp))
                    EvolutionRow(
                        label = "LOOP REPLAY",
                        value = "${NumberFormat.thousands(recap.totalLoops)}x",
                        delta = null,
                        badge = recap.loopSharePercent?.let { "${it.toInt()}% dari putaran" }
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = recap.topArtists.firstOrNull()?.let { "Artis andalan: ${it.name}." }
                        ?: "Belum ada artis andalan tahun ini.",
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun EvolutionRow(
    label: String,
    value: String,
    delta: Int?,
    badge: String? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = listOfNotNull(
                    label,
                    value,
                    delta?.let { if (it >= 0) "naik $it persen" else "turun ${-it} persen" },
                    badge
                ).joinToString(", ")
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.80f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.0.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Black
        )
        val token = badge ?: delta?.let { if (it >= 0) "+$it%" else "$it%" }
        if (token != null) {
            Spacer(Modifier.width(10.dp))
            val rising = delta != null && delta >= 0
            Box(
                Modifier
                    .background(
                        color = when {
                            badge != null -> Color.White.copy(alpha = 0.16f)
                            rising -> Color(0xFF1F7A4D).copy(alpha = 0.88f)
                            else -> Color(0xFF8E2A1E).copy(alpha = 0.88f)
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = token,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Slide 9 — Outro (yearly-09.png).
 *
 * Side-by-side top artists/songs, the big minutes total, and a player CTA that only
 * exists when real playback is available.
 */
@Composable
fun OutroSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    onOpenPlayer: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        VinylBackdrop(progress = animation.artworkProgress)
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(bottom = 70.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                TopList(
                    heading = "TOP ARTISTS",
                    items = recap.topArtists.map { it.name },
                    modifier = Modifier.weight(1f)
                )
                TopList(
                    heading = "TOP SONGS",
                    items = recap.topTracks.map { it.title },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(30.dp))
            Text(
                text = "MINUTES LISTENED",
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = NumberFormat.thousands(recap.totalListeningMinutes),
                color = Color.White,
                fontSize = 62.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 64.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "TAHUN ${recap.year} · ${recap.totalListeningHours} jam di Chiroot · " +
                    "${NumberFormat.thousands(recap.totalPlays)} putaran",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            if (onOpenPlayer != null) {
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White)
                        .clickable(onClick = onOpenPlayer)
                        .padding(horizontal = 30.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Buka Player ✦",
                        color = Color(0xFF0A0A0A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TopList(
    heading: String,
    items: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier.semantics(mergeDescendants = true) { }) {
        Text(
            text = heading,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        )
        Spacer(Modifier.height(10.dp))
        if (items.isEmpty()) {
            Text(
                text = "Belum ada data",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 13.sp
            )
        } else {
            items.take(5).forEachIndexed { index, name ->
                Text(
                    text = "${index + 1} $name",
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
