package com.chiroot.android.feature.recap

import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.ReportCover
import com.chiroot.android.feature.recap.yearly.coverFor
import com.chiroot.android.feature.recap.yearly.deltaLabel
import com.chiroot.android.feature.recap.yearly.shortIdDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Guards the asset mapping and the copy that mirrors the published report. */
class ReportAssetsTest {

    @Test
    fun `all five report tracks resolve to the shipped cover art`() {
        val expected = listOf("Day 1", "Harvey", "Smile", "Sweet Boy", "Hymn for the Weekend")
        expected.forEach { title ->
            assertNotNull("no artwork mapped for $title", coverFor(title))
        }
        assertEquals(5, ReportCover.entries.size)
    }

    @Test
    fun `cover lookup is case and whitespace insensitive`() {
        assertEquals(ReportCover.DayOne, coverFor("  day 1 "))
        assertEquals(ReportCover.HymnForTheWeekend, coverFor("HYMN FOR THE WEEKEND"))
    }

    @Test
    fun `tracks outside the report never borrow someone else's artwork`() {
        assertNull(coverFor("Some Other Song"))
        assertNull(coverFor(""))
    }

    @Test
    fun `every cover drawable id is distinct`() {
        val ids = ReportCover.entries.map { it.drawable }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `preview mirrors the published reference totals`() {
        val preview = YearlyRecap.placeholderPreview
        assertEquals(9063, preview.totalListeningMinutes)
        assertEquals(3021, preview.totalPlays)
        assertEquals(477, preview.totalLoops)
        // 163 jam in the reference; the app must not print a different number.
        assertEquals(163, preview.totalAppHours)
        assertEquals(5, preview.topTracks.size)
        assertEquals(12, preview.monthlyMinutes.size)
        assertEquals(9063, preview.monthlySum)
    }

    @Test
    fun `evolution deltas round to the reference percentages`() {
        val preview = YearlyRecap.placeholderPreview
        val previous = requireNotNull(preview.previousYear)
        assertEquals("+66%", deltaLabel(preview.totalListeningMinutes, previous.totalListeningMinutes))
        assertEquals("+66%", deltaLabel(preview.totalPlays, previous.totalPlays))
        assertEquals("+59%", deltaLabel(preview.totalAppMinutes, previous.totalAppMinutes))
    }

    @Test
    fun `missing baseline shows a dash instead of a fabricated delta`() {
        assertEquals("—", deltaLabel(100, null))
        assertEquals("—", deltaLabel(100, 0))
    }

    @Test
    fun `busiest day is printed in the reference's short form`() {
        assertEquals("12 Nov", "2025-11-12".shortIdDate())
        assertEquals("1 Jan", "2026-01-01".shortIdDate())
        assertEquals("not-a-date", "not-a-date".shortIdDate())
    }
}
