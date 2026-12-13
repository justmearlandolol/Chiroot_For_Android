package com.chiroot.android.feature.recap

import com.chiroot.android.feature.recap.yearly.YearlySlide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the published slide order so a refactor can't silently reshuffle the report.
 * Order comes from yearly.html / yearly-01..09.png.
 */
class YearlySlideOrderTest {

    @Test
    fun `there are exactly nine slides`() {
        assertEquals(9, YearlySlide.COUNT)
        assertEquals(9, YearlySlide.all.size)
    }

    @Test
    fun `slides are in the published order`() {
        assertEquals(
            listOf(
                "Hero",
                "Minutes",
                "TopSongs",
                "TopArtists",
                "TopSong",
                "Words",
                "Evolution",
                "Months",
                "Outro"
            ),
            YearlySlide.all.map { it.name }
        )
    }

    @Test
    fun `durations match the report data-duration values`() {
        assertEquals(
            listOf(5600L, 8600L, 9000L, 8800L, 8800L, 9000L, 9000L, 9000L, 0L),
            YearlySlide.all.map { it.durationMillis }
        )
    }

    @Test
    fun `final slide never auto advances`() {
        assertEquals(0L, YearlySlide.Outro.durationMillis)
        assertTrue(YearlySlide.all.dropLast(1).all { it.durationMillis > 0L })
    }

    @Test
    fun `footer labels match the report chrome`() {
        assertEquals("Recap", YearlySlide.Hero.footerLabel)
        assertEquals("Minutes", YearlySlide.Minutes.footerLabel)
        assertEquals("Top Songs", YearlySlide.TopSongs.footerLabel)
        assertEquals("Top Artists", YearlySlide.TopArtists.footerLabel)
        assertEquals("Top Song", YearlySlide.TopSong.footerLabel)
        assertEquals("Words", YearlySlide.Words.footerLabel)
        assertEquals("Evolution", YearlySlide.Evolution.footerLabel)
        assertEquals("Timeline", YearlySlide.Months.footerLabel)
        assertEquals("Recap", YearlySlide.Outro.footerLabel)
    }

    @Test
    fun `every slide has a spoken title for screen readers`() {
        assertTrue(YearlySlide.all.all { it.spokenTitle.isNotBlank() })
    }
}
