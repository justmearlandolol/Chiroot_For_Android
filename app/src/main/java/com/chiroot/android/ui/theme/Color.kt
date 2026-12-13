package com.chiroot.android.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Chiroot identity palette.
 *
 * Near-black surfaces, warm white type, muted gray secondary, gold accent.
 * There is intentionally NO purple/violet accent in the app chrome.
 * (The yearly recap slides use their own editorial palettes from `yearly.html`
 * / `report.css`; those are immutable report artwork, not app branding.)
 */
object ChirootColors {
    val Black = Color(0xFF08080A)
    val Surface = Color(0xFF101012)
    val SurfaceElevated = Color(0xFF17171A)
    val SurfaceHigh = Color(0xFF1F1F23)
    val Outline = Color(0xFF2A2A2F)

    val WarmWhite = Color(0xFFF6F1E7)
    val TextSecondary = Color(0xFF9C978C)
    val TextTertiary = Color(0xFF6E6A62)

    val Gold = Color(0xFFE9B949)
    val GoldBright = Color(0xFFF6CE72)
    val GoldDeep = Color(0xFF9C7626)
    val OnGold = Color(0xFF1A1408)

    val Error = Color(0xFFE0644F)
}

/**
 * Editorial palettes for the yearly recap. Values are lifted from the published
 * report CSS / PNG references so the native render matches the web report.
 */
object RecapPalette {
    // Slide 1 + 7 + 9 (hero / evolution / outro)
    val HeroInk = Color(0xFF000000)
    val HeroMagenta = Color(0xFFD81B60)
    val HeroPink = Color(0xFFE91E63)
    val HeroOrange = Color(0xFFFF7043)
    val HeroAmber = Color(0xFFFFA726)

    // Slide 2 (minutes) — teal/green tunnel
    val MinutesBg = Color(0xFF062E2C)
    val MinutesTeal = Color(0xFF14C2B4)
    val MinutesMint = Color(0xFF3EE0A6)
    val MinutesBlue = Color(0xFF1E88A8)
    val MinutesDeep = Color(0xFF0B3B3A)

    // Slide 3 (top songs) — burnt orange / red
    val SongsBg = Color(0xFFC7391B)
    val SongsBgDeep = Color(0xFF8E2410)
    val SongsLeaf = Color(0xFF6FA82E)
    val SongsLeafDeep = Color(0xFF3C6B18)

    // Slide 4 (top artists) — violet/blue/teal frame artwork. Report artwork only.
    val ArtistsBg = Color(0xFF1B1F6B)
    val ArtistsViolet = Color(0xFF6A3FD4)
    val ArtistsBlue = Color(0xFF2F6BD8)
    val ArtistsTeal = Color(0xFF35BFC2)
    val ArtistsMint = Color(0xFF4FD46B)
    val ArtistsPink = Color(0xFFD4468E)

    // Slide 5 (top song) — rainbow stripes on yellow stage
    val TopSongBg = Color(0xFFF2C21A)
    val TopSongGreen = Color(0xFF38B44A)
    val TopSongTeal = Color(0xFF17BFA6)
    val TopSongBlue = Color(0xFF3A63D0)
    val TopSongViolet = Color(0xFF6B49D8)

    // Slide 6 (words) — warm yellow
    val WordsBg = Color(0xFFF0C220)
    val WordsCobalt = Color(0xFF2C5BE0)
    val WordsIndigo = Color(0xFF6B49D8)
    val WordsMintSquare = Color(0xFF35C7A6)

    // Slide 8 (month by month) — green
    val MonthsBg = Color(0xFF0E8A3C)
    val MonthsLime = Color(0xFF9CCB2E)
    val MonthsDeep = Color(0xFF075723)
    val MonthsBar = Color(0xFFEDF5EC)
}
