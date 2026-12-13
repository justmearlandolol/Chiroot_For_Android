package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.chiroot.android.R
import com.chiroot.android.data.model.YearlyTrack

/**
 * Cover art shipped with the report.
 *
 * The five artworks used by the published yearly report (day-1, harvey, smile,
 * sweet-boy, hymn-for-the-weekend) are extracted from the yearly-03 and yearly-05
 * renders at the largest size the package contains. The source cover image files were
 * not part of the upload, so the rendered pixels are the highest-fidelity source
 * available; re-drawing them would be inventing artwork. See docs/ASSET_INTEGRATION.md
 * for provenance and the exact extraction boxes.
 *
 * Only known report tracks get artwork. A real recap with other songs falls back to the
 * deterministic monogram tile, so we never show the wrong cover next to a title.
 */
enum class ReportCover(val drawable: Int, val songKey: String) {
    DayOne(R.drawable.cover_day_1, "day 1"),
    Harvey(R.drawable.cover_harvey, "harvey"),
    Smile(R.drawable.cover_smile, "smile"),
    SweetBoy(R.drawable.cover_sweet_boy, "sweet boy"),
    HymnForTheWeekend(R.drawable.cover_hymn, "hymn for the weekend")
}

/** Highest-resolution artwork available for the poster slide. */
val DayOneLarge = R.drawable.cover_day_1_large

/**
 * Resolves artwork for a track title, or null when the title is not one of the report's
 * five sampled songs.
 */
fun coverFor(title: String): ReportCover? {
    val normalised = title.trim().lowercase()
    return ReportCover.entries.firstOrNull { it.songKey == normalised }
}

@Composable
fun CoverArt(
    title: String,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    seed: String = title
) {
    val cover = coverFor(title)
    val shape = RoundedCornerShape(cornerRadius)
    if (cover != null) {
        Image(
            painter = painterResource(cover.drawable),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF0A0A0C))
        )
    } else {
        MonogramTile(text = seed, size = size, modifier = modifier, cornerRadius = cornerRadius)
    }
}

/**
 * Deliberate fallback for tracks the report has no artwork for: a two-tone tile with the
 * initials. It is obviously a placeholder - no fabricated album art.
 */
@Composable
fun MonogramTile(
    text: String,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp
) {
    val initials = text.split(' ')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(Color(0xFF15151A), Color(0xFF262631)))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White.copy(alpha = 0.62f),
            fontSize = (size.value * 0.30f).sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
    }
}

private val Float.sp get() = androidx.compose.ui.unit.TextUnit(this, androidx.compose.ui.unit.TextUnitType.Sp)

/** Convenience for slide 3 / 4 rows: 34dp tile, 8dp radius (measured). */
@Composable
fun RowCover(track: YearlyTrack, modifier: Modifier = Modifier) =
    CoverArt(title = track.title, size = 34.dp, modifier = modifier, cornerRadius = 8.dp, seed = track.title)

/** Convenience for the artist rows, which use the top track's cover. */
@Composable
fun RowCoverFor(name: String, artworkSeed: String, modifier: Modifier = Modifier) =
    CoverArt(title = artworkSeed, size = 34.dp, modifier = modifier, cornerRadius = 8.dp, seed = name)

@Composable
fun PosterArt(artworkTitle: String, size: Dp, modifier: Modifier = Modifier) {
    val cover = coverFor(artworkTitle)
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0A0C)),
        contentAlignment = Alignment.Center
    ) {
        if (cover != null) {
            Image(
                painter = painterResource(cover.drawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            MonogramTile(text = artworkTitle, size = size, cornerRadius = 14.dp)
        }
    }
}
