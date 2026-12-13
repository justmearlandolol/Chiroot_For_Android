package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.MonthBucket
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.CoverArt
import com.chiroot.android.ui.components.NumberFormat
import com.chiroot.android.ui.theme.RecapPalette

/**
 * Slide 4 — My Top Artists (yearly-04.png).
 *
 * Concentric colour frames with five ranked artist rows (minutes + plays).
 */
@Composable
fun TopArtistsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        ConcentricFrames(
            modifier = Modifier.fillMaxSize(),
            colors = listOf(
                RecapPalette.ArtistsPink,
                RecapPalette.ArtistsTeal,
                RecapPalette.ArtistsBlue,
                RecapPalette.ArtistsViolet,
                RecapPalette.ArtistsMint
            ),
            background = RecapPalette.ArtistsBg,
            progress = animation.artworkProgress,
            rings = 15
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 26.dp)
                    .padding(top = stageHeight * 0.17f, bottom = 74.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MY TOP ARTISTS",
                    color = Color.White,
                    fontSize = if (stageWidth < 380.dp) 32.sp else 40.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "SIAPA YANG PALING SERING KAMU PUTAR",
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(14.dp))
                if (recap.topArtists.isEmpty()) {
                    SlideNotice("Belum ada artis yang cukup sering diputar tahun ini.")
                } else {
                    recap.topArtists.take(5).forEachIndexed { index, artist ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .widthIn(max = 460.dp)
                                .slideIn(animation.row(index))
                                .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Peringkat ${artist.rank}, ${artist.name}, " +
                                        "${NumberFormat.thousands(artist.listeningMinutes)} menit, " +
                                        "${NumberFormat.thousands(artist.plays)} kali putar"
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = artist.rank.toString(),
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(20.dp)
                            )
                            CoverArt(
                                seed = artist.name,
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(40.dp),
                                cornerRadius = 8.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = artist.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${NumberFormat.thousands(artist.listeningMinutes)} menit",
                                    color = Color.White.copy(alpha = 0.80f),
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "${NumberFormat.thousands(artist.plays)}x",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (index != recap.topArtists.take(5).lastIndex) Spacer(Modifier.height(9.dp))
                    }
                }
            }
        }
    }
}

/**
 * Slide 5 — My Top Song (yearly-05.png).
 *
 * Rainbow bars, the artwork medallion, title/artist, dotted info rows
 * (total plays / loops) and the share-of-listening line.
 */
@Composable
fun TopSongSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    val song = recap.topTrack
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(RecapPalette.TopSongBg)
        )
        RainbowBars(
            modifier = Modifier.fillMaxSize(),
            colors = listOf(
                RecapPalette.TopSongGreen,
                RecapPalette.TopSongTeal,
                RecapPalette.TopSongBlue,
                RecapPalette.TopSongViolet,
                RecapPalette.TopSongBg
            ),
            progress = animation.artworkProgress
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 26.dp)
                    .padding(top = stageHeight * 0.14f, bottom = 74.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MY TOP SONG",
                    color = Color(0xFF14110B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.86f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .semantics { heading() }
                )
                Spacer(Modifier.height(14.dp))
                if (song == null) {
                    SlideNotice("Belum ada lagu andalan tahun ini.", dark = true)
                } else {
                    CoverArt(
                        seed = song.title,
                        modifier = Modifier
                            .widthIn(max = 230.dp)
                            .fillMaxWidth(0.64f)
                            .aspectRatio(1f)
                            .border(3.dp, Color(0xFF14110B), RoundedCornerShape(18.dp)),
                        cornerRadius = 16.dp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = song.title.uppercase(),
                        color = Color(0xFF14110B),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        lineHeight = 31.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = song.artistName.uppercase(),
                        color = Color(0xFF14110B).copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .background(Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        InfoLine("TOTAL PLAYS", NumberFormat.thousands(song.plays))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFF14110B).copy(alpha = 0.20f))
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoLine("DI-LOOP", "${NumberFormat.thousands(song.loops)}x")
                    }
                    Spacer(Modifier.height(12.dp))
                    val share = NumberFormat.topShare(song.shareOfListeningPercent)
                    Text(
                        text = if (share != null) {
                            "TOP $share% DARI TOTAL WAKTU DENGAR KAMU"
                        } else {
                            "DIURUTKAN DARI MENIT DENGAR"
                        },
                        color = Color(0xFF14110B).copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF14110B).copy(alpha = 0.86f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = Color(0xFF14110B),
            fontSize = 21.sp,
            fontWeight = FontWeight.Black
        )
    }
}

/**
 * Slide 6 — Words To Describe (yearly-06.png).
 *
 * Persona labels only render when the data contract supplied them; the busiest-day
 * line is computed from real fields. No sample labels are hardcoded.
 */
@Composable
fun WordsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(RecapPalette.WordsBg)
        )
        BlockChevron(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            columns = 9,
            rows = 4,
            colors = listOf(
                RecapPalette.WordsCobalt,
                RecapPalette.WordsIndigo,
                RecapPalette.WordsMintSquare,
                Color(0xFF8FCB63)
            ),
            progress = animation.artworkProgress
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 26.dp)
                    .padding(top = stageHeight * 0.25f, bottom = 74.dp)
            ) {
                Text(
                    text = "WORDS TO DESCRIBE\nAT THAT TIME",
                    color = Color(0xFF14110B),
                    fontSize = if (stageWidth < 380.dp) 30.sp else 38.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 34.sp,
                    letterSpacing = (-1).sp,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "TAHUN ${recap.year}",
                    color = Color(0xFF14110B).copy(alpha = 0.75f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(16.dp))
                if (recap.personaLabels.isEmpty()) {
                    SlideNotice(
                        "Belum ada cukup pola dengar untuk memberi label tahun ini. " +
                            "Kami tidak mengarang kata-kata supaya recap tetap jujur.",
                        dark = true
                    )
                } else {
                    recap.personaLabels.take(3).forEachIndexed { index, persona ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .slideIn(animation.row(index))
                                .background(Color.White.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 15.dp, vertical = 13.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${persona.code}: ${persona.description}"
                                }
                        ) {
                            Text(
                                text = persona.code.uppercase(),
                                color = Color(0xFF14110B),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = persona.description,
                                color = Color(0xFF14110B).copy(alpha = 0.82f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        if (index != recap.personaLabels.take(3).lastIndex) {
                            Spacer(Modifier.height(11.dp))
                        }
                    }
                }
                recap.busiestDay?.let { day ->
                    NumberFormat.busiestDay(day.dayOfWeek, day.date)?.let { formatted ->
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Hari paling ramai: $formatted — ${day.listeningMinutes} menit.",
                            color = Color(0xFF14110B).copy(alpha = 0.86f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Slide 8 — Month by Month (yearly-08.png).
 *
 * The ONLY monthly breakdown allowed anywhere in the app. Always 12 buckets in
 * JAN..DES order; missing months are zero, not omitted.
 */
@Composable
fun MonthsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    val buckets: List<MonthBucket> = recap.monthsFilled()
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(RecapPalette.MonthsBg)
        )
        BlockChevron(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            columns = 10,
            rows = 4,
            colors = listOf(
                RecapPalette.MonthsLime,
                RecapPalette.MonthsDeep,
                Color(0xFF6FB43A)
            ),
            progress = animation.artworkProgress
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(top = stageHeight * 0.21f, bottom = 72.dp)
            ) {
                Text(
                    text = "MONTH BY MONTH",
                    color = Color.White,
                    fontSize = if (stageWidth < 380.dp) 32.sp else 42.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "MENIT DENGAR PER BULAN",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.3.sp
                )
                Spacer(Modifier.height(14.dp))
                if (buckets.all { it.listeningMinutes == 0 }) {
                    SlideNotice("Belum ada data bulanan untuk tahun ini.")
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        MonthBars(
                            modifier = Modifier.fillMaxSize(),
                            values = buckets.map { it.listeningMinutes },
                            barColor = RecapPalette.MonthsBar,
                            progress = animation.artworkProgress
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth()) {
                        buckets.forEach { bucket ->
                            Text(
                                text = bucket.label,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Total ${NumberFormat.thousands(recap.totalListeningMinutes)} menit · " +
                            "${NumberFormat.thousands(recap.totalPlays)} putaran · " +
                            "${recap.uniqueTrackCount} lagu berbeda.",
                        color = Color.White.copy(alpha = 0.94f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/** Guarantees exactly 12 JAN..DES buckets in order, filling gaps with zero. */
internal fun YearlyRecap.monthsFilled(): List<MonthBucket> {
    val byMonth = monthlyMinutes.associateBy { it.month }
    return (1..12).map { month ->
        byMonth[month] ?: MonthBucket(
            month = month,
            label = YearlyRecap.MONTH_LABELS[month - 1],
            listeningMinutes = 0
        )
    }
}
