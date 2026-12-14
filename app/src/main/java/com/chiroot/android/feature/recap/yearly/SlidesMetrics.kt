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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat

/**
 * Slide 2 - Minutes (yearly-02.png).
 *
 * Measured positions: kicker 30dp, big number digits 48..120dp, lead copy 132..161dp,
 * and the 2x2 stat grid pinned to the bottom (rows ending 664dp and 604dp on a 720dp
 * viewport, i.e. 9dp gap).
 */
@Composable
fun MinutesSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        MinutesTunnel(
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight
            val tight = stageWidth < 360.dp || stageHeight < 640.dp
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 15.dp, end = 15.dp, top = 26.dp, bottom = 44.dp)
            ) {
                ReportLabel(
                    text = "My minutes listened",
                    style = ReportType.Kicker,
                    color = Color.White.copy(alpha = 0.82f),
                    modifier = Modifier.slideIn(animation.row(0))
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .slideIn(animation.row(1)),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = NumberFormat.thousands(recap.totalListeningMinutes),
                        style = if (tight) {
                            ReportType.BigNumber.copy(fontSize = 66.sp, lineHeight = 60.sp)
                        } else {
                            ReportType.BigNumber.copy(fontSize = 78.sp, lineHeight = 68.sp)
                        },
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.widthIn(min = 8.dp))
                    ReportLabel(
                        text = "MENIT",
                        style = ReportType.BigNumberUnit,
                        color = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = ReportCopy.minutesLead(recap),
                    style = ReportType.Lead,
                    color = Color.White.copy(alpha = 0.86f),
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .slideIn(animation.row(2))
                )
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    StatCard(
                        label = "WAKTU DI APP",
                        value = "${NumberFormat.thousands(recap.totalAppHours)}jam",
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(3))
                    )
                    StatCard(
                        label = "LAGU DIPUTAR",
                        value = NumberFormat.thousands(recap.totalPlays),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(3))
                    )
                }
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    StatCard(
                        label = "DI-LOOP ULANG",
                        value = NumberFormat.thousands(recap.totalLoops),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(4))
                    )
                    StatCard(
                        label = "ARTIS UNIK",
                        value = NumberFormat.thousands(recap.uniqueArtistCount),
                        modifier = Modifier
                            .weight(1f)
                            .slideIn(animation.row(4))
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .padding(horizontal = 11.dp, vertical = 11.dp)
    ) {
        ReportLabel(
            text = label,
            style = ReportType.StatLabel,
            color = Color.White.copy(alpha = 0.70f)
        )
        Spacer(Modifier.height(4.dp))
        Text(text = value, style = ReportType.StatValue, color = Color.White, maxLines = 1)
    }
}

/**
 * Slide 3 - Top Songs (yearly-03.png).
 *
 * Reference geometry: h2 at 183dp, sub at 213dp, first row 240dp, row height 42.5dp with
 * a 13.3dp gap, 34dp cover tiles and 16dp gutter.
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
                .background(reportBackground(Color(0xFFD34E15), Color(0xFFB02409), Color(0xFF8C1E08)))
        )
        PixelChevron(
            colors = listOf(
                Color(0xFF8FE04A), Color(0xFF2F9B2A), Color(0xFF0F5C16), Color(0xFFFFD447)
            ),
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(166.dp))
            ReportLabel(
                text = "My Top Songs",
                style = ReportType.H2,
                color = Color.White,
                modifier = Modifier
                    .slideIn(animation.row(0))
                    .semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            ReportLabel(
                text = "TAHUN ${recap.year} · diurutkan dari menit dengar",
                style = ReportType.H2Sub,
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.slideIn(animation.row(0))
            )
            Spacer(Modifier.height(14.dp))
            recap.topTracks.take(5).forEachIndexed { index, track ->
                TrackRow(
                    rank = track.rank,
                    title = track.title,
                    subtitle = track.artistName,
                    metric = "${NumberFormat.thousands(track.plays)}x",
                    artwork = RowArtwork.Track(track.title),
                    modifier = Modifier.slideIn(animation.row(index + 1))
                )
                if (index < 4) Spacer(Modifier.height(13.dp))
            }
        }
    }
}

/**
 * Which artwork a ranked row shows.
 *
 * Explicit on purpose: the artists slide used to pass a *track* title and silently borrowed
 * cover art, which produced correct-looking rows with the wrong image.
 */
internal sealed interface RowArtwork {
    /** Song row: resolves the report's cover art for this exact title, else a monogram. */
    data class Track(val title: String) : RowArtwork

    /** Artist row: portrait when one exists, else a monogram. Never a song cover. */
    data class Artist(val name: String) : RowArtwork
}

@Composable
internal fun TrackRow(
    rank: Int,
    title: String,
    subtitle: String,
    metric: String,
    modifier: Modifier = Modifier,
    artwork: RowArtwork = RowArtwork.Track(title),
    subMetric: String? = null
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.26f), RoundedCornerShape(13.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = rank.toString(),
            style = ReportType.Rank,
            color = Color.White.copy(alpha = 0.74f),
            modifier = Modifier.widthIn(min = 22.dp)
        )
        Spacer(Modifier.widthIn(min = 8.dp))
        when (artwork) {
            is RowArtwork.Track ->
                CoverArt(title = artwork.title, size = 34.dp, cornerRadius = 8.dp, seed = title)
            is RowArtwork.Artist ->
                ArtistArt(artistName = artwork.name, size = 34.dp, cornerRadius = 8.dp)
        }
        Spacer(Modifier.widthIn(min = 10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = ReportType.RowTitle,
                color = Color.White,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = ReportType.RowSub,
                color = Color.White.copy(alpha = 0.70f),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = metric, style = ReportType.RowMetric, color = Color.White, maxLines = 1)
            if (subMetric != null) {
                Text(
                    text = subMetric,
                    style = ReportType.RowSub,
                    color = Color.White.copy(alpha = 0.66f),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Slide 4 - Top Artists (yearly-04.png).
 *
 * Centered heading block over the artists tunnel; rows reuse the ranked row from slide 3
 * with a minutes sub-line, as in the reference.
 */
@Composable
fun TopArtistsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        ArtistsTunnel(
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(152.dp))
            ReportLabel(
                text = "My Top Artists",
                style = ReportType.H2,
                color = Color.White,
                align = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .slideIn(animation.row(0))
                    .semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            ReportLabel(
                text = "Siapa yang paling sering kamu putar",
                style = ReportType.H2Sub,
                color = Color.White.copy(alpha = 0.80f),
                align = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.slideIn(animation.row(0))
            )
            Spacer(Modifier.height(10.dp))
            recap.topArtists.take(5).forEachIndexed { index, artist ->
                TrackRow(
                    rank = artist.rank,
                    title = artist.name,
                    subtitle = "${NumberFormat.thousands(artist.listeningMinutes)} menit",
                    metric = "${NumberFormat.thousands(artist.plays)}x",
                    artwork = RowArtwork.Artist(artist.name),
                    modifier = Modifier
                        .widthIn(max = 316.dp)
                        .slideIn(animation.row(index + 1))
                )
                if (index < 4) Spacer(Modifier.height(13.dp))
            }
        }
    }
}

/**
 * Slide 5 - Top Song (yearly-05.png).
 *
 * Poster square 230dp (clamped from 46vw), centered; title at 354dp, metrics split by a
 * hairline, and a top-percent note. Uses the 430x392 artwork crop from the reference.
 */
@Composable
fun TopSongSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    val top = recap.topTrack
    Box(modifier.fillMaxSize()) {
        TopSongStripes(
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val stageWidth = maxWidth
            val poster = if (stageWidth < 360.dp) 176.dp else 214.dp
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(104.dp))
                ReportLabel(
                    text = "My Top Song",
                    style = ReportType.Kicker,
                    color = Color(0xFF14140F),
                    align = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.slideIn(animation.row(0))
                )
                Spacer(Modifier.height(10.dp))
                PosterArt(
                    artworkTitle = top?.title ?: "",
                    size = poster,
                    modifier = Modifier
                        .slideIn(animation.row(1))
                        .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = top?.title?.uppercase() ?: "—",
                    style = ReportType.PosterTitle,
                    color = Color(0xFF0D0D10),
                    maxLines = 1,
                    modifier = Modifier.slideIn(animation.row(2))
                )
                Spacer(Modifier.height(5.dp))
                ReportLabel(
                    text = top?.artistName ?: "",
                    style = ReportType.PosterArtist,
                    color = Color(0xFF0D0D10).copy(alpha = 0.78f),
                    align = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.slideIn(animation.row(2))
                )
                Spacer(Modifier.height(14.dp))
                Column(Modifier.widthIn(max = 320.dp).slideIn(animation.row(3))) {
                    PosterMetric(
                        key = "Total plays",
                        value = top?.let { NumberFormat.thousands(it.plays) } ?: "—"
                    )
                    PosterMetric(
                        key = "Di-loop",
                        value = top?.let { "${NumberFormat.thousands(it.loops)}x" } ?: "—"
                    )
                }
                Spacer(Modifier.height(14.dp))
                ReportLabel(
                    text = ReportCopy.topShareNote(recap)
                        ?: "Belum ada data untuk lagu nomor satu.",
                    style = ReportType.H2Sub,
                    color = Color(0xFF0D0D10).copy(alpha = 0.80f),
                    align = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.slideIn(animation.row(4)),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PosterMetric(key: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .border(
                width = 0.dp,
                color = Color.Transparent,
                shape = RoundedCornerShape(0.dp)
            )
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(1.5.dp)) {
            drawLine(
                color = Color.Black.copy(alpha = 0.28f),
                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                strokeWidth = size.height
            )
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReportLabel(
            text = key,
            style = ReportType.PosterKey,
            color = Color(0xFF0D0D10).copy(alpha = 0.72f),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = ReportType.PosterValue,
            color = Color(0xFF0D0D10)
        )
    }
}

/**
 * Slide 6 - Words (yearly-06.png).
 *
 * Chevron art on warm yellow; three stacked persona cards with a heavy left rule, then
 * the busiest-day footnote. Text is dark ink on yellow, matching the reference.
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
                .background(reportBackground(Color(0xFFDEC722), Color(0xFFDCB23A), Color(0xFFCE9F25)))
        )
        PixelChevron(
            colors = listOf(
                Color(0xFF2B2BFF), Color(0xFF7C5CFF), Color(0xFF00DCC8), Color(0xFF19B3FF)
            ),
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(215.dp))
            Text(
                text = "WORDS TO DESCRIBE\nAT THAT TIME",
                style = ReportType.H2,
                color = Color(0xFF0D0D10),
                modifier = Modifier
                    .slideIn(animation.row(0))
                    .semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            ReportLabel(
                text = "TAHUN ${recap.year}",
                style = ReportType.H2Sub,
                color = Color(0xFF0D0D10).copy(alpha = 0.74f),
                modifier = Modifier.slideIn(animation.row(0))
            )
            Spacer(Modifier.height(16.dp))
            recap.personaLabels.take(3).forEachIndexed { index, label ->
                WordCard(
                    word = label.code,
                    description = label.description,
                    modifier = Modifier.slideIn(animation.row(index + 1))
                )
                if (index < 2) Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(14.dp))
            ReportCopy.busiestDayNote(recap)?.let { note ->
                Text(
                    text = note,
                    style = ReportType.Footnote,
                    color = Color(0xFF0D0D10).copy(alpha = 0.84f),
                    modifier = Modifier.slideIn(animation.row(4))
                )
            }
        }
    }
}

@Composable
private fun WordCard(word: String, description: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.16f), RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .padding(start = 12.dp, top = 9.dp, end = 12.dp, bottom = 9.dp)
    ) {
        Box(
            Modifier
                .widthIn(min = 4.dp)
                .height(44.dp)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.widthIn(min = 10.dp))
        Column {
            ReportLabel(
                text = word,
                style = ReportType.WordTitle,
                color = Color(0xFF0D0D10)
            )
            Text(
                text = description,
                style = ReportType.WordBody,
                color = Color(0xFF0D0D10).copy(alpha = 0.82f)
            )
        }
    }
}

/** `2025-11-12` -> `12 Nov`; keeps the reference's compact footnote form. */
internal fun String.shortIdDate(): String {
    val parts = split("-")
    if (parts.size != 3) return this
    val month = parts[1].toIntOrNull() ?: return this
    val names = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    val day = parts[2].trimStart('0').ifBlank { "0" }
    return "$day ${names.getOrElse(month - 1) { "" }}".trim()
}
