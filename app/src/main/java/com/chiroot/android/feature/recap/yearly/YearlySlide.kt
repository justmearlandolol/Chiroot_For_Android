package com.chiroot.android.feature.recap.yearly

import androidx.compose.ui.graphics.Color
import com.chiroot.android.ui.theme.RecapPalette

/**
 * Nine yearly recap slides in the exact published order
 * (yearly-01.png … yearly-09.png / `yearly.html`).
 *
 * [durationMillis] mirrors each slide's `data-duration`:
 * hero 5600, minutes 8600, songs 9000, artists 8800, top song 8800,
 * words 9000, evolution 9000, months 9000, outro 0 (never auto-advances).
 */
enum class YearlySlide(
    val footerLabel: String,
    val durationMillis: Long,
    val background: Color,
    val spokenTitle: String
) {
    Hero("Recap", 5_600L, Color.Black, "Pembuka recap tahunan"),
    Minutes("Minutes", 8_600L, RecapPalette.MinutesBg, "Menit yang kamu dengarkan"),
    TopSongs("Top Songs", 9_000L, RecapPalette.SongsBg, "Lagu paling sering kamu putar"),
    TopArtists("Top Artists", 8_800L, RecapPalette.ArtistsBg, "Artis paling sering kamu putar"),
    TopSong("Top Song", 8_800L, RecapPalette.TopSongBg, "Lagu nomor satu kamu"),
    Words("Words", 9_000L, RecapPalette.WordsBg, "Kata untuk menggambarkan tahun kamu"),
    Evolution("Evolution", 9_000L, Color.Black, "Evolusi dibanding tahun sebelumnya"),
    Months("Timeline", 9_000L, RecapPalette.MonthsBg, "Menit dengar per bulan"),
    Outro("Recap", 0L, Color.Black, "Ringkasan akhir tahun");

    /**
     * True for the yellow stages (top song, words). The published report flips the
     * progress rail and footer ink to near-black on those slides, so the chrome follows
     * the slide rather than being hard-coded white.
     */
    val isLightStage: Boolean get() = this == TopSong || this == Words

    /**
     * File name stem used by the render harness and by `yearly-0N.png`.
     * Keeping it here means the harness cannot drift from the slide list.
     */
    val fileStem: String
        get() = when (this) {
            Hero -> "01-hero"
            Minutes -> "02-minutes"
            TopSongs -> "03-top-songs"
            TopArtists -> "04-top-artists"
            TopSong -> "05-top-song"
            Words -> "06-words"
            Evolution -> "07-evolution"
            Months -> "08-months"
            Outro -> "09-outro"
        }

    companion object {
        val all: List<YearlySlide> = entries.toList()
        const val COUNT = 9
    }
}
