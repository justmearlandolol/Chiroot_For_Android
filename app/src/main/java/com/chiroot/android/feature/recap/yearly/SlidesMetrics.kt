package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat
import com.chiroot.android.ui.theme.RecapPalette

/**
 * Slide 2 — My Minutes Listened (yearly-02.png).
 *
 * Teal tunnel, oversized counter, and a 2x2 stat grid for app time, plays, loops,
 * and unique artists. "Minutes listened" and "time in app" stay visibly distinct.
 */
@Composable
fun MinutesSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        TunnelBackdrop(progress = animation.artworkProgress)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 70.dp)
                    .background(
                        RecapPalette.MinutesBg.copy(alpha = 0.50f),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                SlideEyebrow(text = "MY MINUTES LISTENED", color = Color.White.copy(alpha = 0.94f))
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = NumberFormat.thousands(animation.count(recap.totalListeningMinutes)),
                        color = Color.White,
                        fontSize = if (stageWidth < 380.dp) 58.sp else 76.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 66.sp,
                        letterSpacing = (-2).sp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "MENIT",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Setara ${NumberFormat.hoursAndMinutes(recap.totalListeningMinutes)} di dalam app — " +
                        "dari buka Chiroot sampai lagu terakhir, digabung dari semua device yang login.",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "WAKTU DI APP",
                        value = "${NumberFormat.thousands(recap.totalAppHours)}jam",
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(0))
                    )
                    StatTile(
                        label = "LAGU DIPUTAR",
                        value = NumberFormat.thousands(recap.totalPlays),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(1))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "DI-LOOP ULANG",
                        value = NumberFormat.thousands(recap.totalLoops),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(2))
                    )
                    StatTile(
                        label = "ARTIS UNIK",
                        value = NumberFormat.thousands(recap.uniqueArtistCount),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(3))
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$label: $value"
            }
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )
    }
}

/**
 * Slide 3 — My Top Songs (yearly-03.png).
 *
 * Five ranked rows ordered by listening minutes; the right column shows plays,
 * matching the published report.
 */
@Composable
fun TopSongsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(RecapPalette.SongsBg)
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            BlockChevron(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight * 0.34f),
                columns = 11,
                rows = 4,
                colors = listOf(
                    RecapPalette.SongsLeaf,
                    RecapPalette.SongsLeafDeep,
                    Color(0xFF9CCC4A),
                    Color(0xFF4E7C22)
                ),
                progress = animation.artworkProgress
            )
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(top = stageHeight * 0.27f, bottom = 74.dp)
            ) {
                Text(
                    text = "MY TOP SONGS",
                    color = Color.White,
                    fontSize = if (stageWidth < 380.dp) 34.sp else 44.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "TAHUN ${recap.year} · DIURUTKAN DARI MENIT DENGAR",
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(16.dp))
                if (recap.topTracks.isEmpty()) {
                    SlideNotice("Belum ada lagu yang cukup sering diputar tahun ini.")
                } else {
                    recap.topTracks.take(5).forEachIndexed { index, track ->
                        RankedSongRow(
                            rank = track.rank,
                            title = track.title,
                            artist = track.artistName,
                            metric = "${NumberFormat.thousands(track.plays)}x",
                            seed = track.title,
                            modifier = Modifier.slideIn(animation.row(index))
                        )
                        if (index != recap.topTracks.take(5).lastIndex) Spacer(Modifier.height(9.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RankedSongRow(
    rank: Int,
    title: String,
    artist: String,
    metric: String,
    seed: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.11f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Peringkat $rank, $title oleh $artist, $metric"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = rank.toString(),
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(22.dp)
        )
        com.chiroot.android.ui.components.CoverArt(
            seed = seed,
            modifier = Modifier
                .width(42.dp)
                .height(42.dp),
            cornerRadius = 8.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = artist,
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 12.sp,
                maxLines = 1
            )
        }
        Text(
            text = metric,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
