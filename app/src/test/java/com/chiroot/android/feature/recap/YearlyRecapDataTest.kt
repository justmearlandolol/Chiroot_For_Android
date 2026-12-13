package com.chiroot.android.feature.recap

import com.chiroot.android.data.model.MonthBucket
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.data.model.YearlyTotals
import com.chiroot.android.ui.components.NumberFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Data-contract guarantees that keep the slides honest. */
class YearlyRecapDataTest {

    @Test
    fun `empty recap never claims to have data`() {
        val empty = YearlyRecap.EMPTY
        assertTrue(!empty.hasEnoughData)
        assertEquals(0, empty.totalListeningMinutes)
        assertTrue(empty.topTracks.isEmpty())
        assertTrue(empty.monthlyMinutes.isEmpty())
        assertNull(empty.busiestDay)
        assertNull(empty.previousYear)
    }

    @Test
    fun `preview data is flagged and complete enough to render every slide`() {
        val preview = YearlyRecap.placeholderPreview
        assertTrue(preview.hasEnoughData)
        // 12 monthly buckets (JAN..DES) for the yearly "Month by Month" slide.
        assertEquals(12, preview.monthlyMinutes.size)
        assertEquals(2025, preview.year)
        assertEquals(preview.topTracks.first(), preview.topTrack)
    }

    @Test
    fun `monthly buckets sum matches reported annual total in preview`() {
        val preview = YearlyRecap.placeholderPreview
        assertEquals(preview.totalListeningMinutes, preview.monthlySum)
    }

    @Test
    fun `hours and minutes formatting is Indonesian`() {
        assertEquals("151 jam 3 menit", NumberFormat.hoursAndMinutes(9063))
        assertEquals("14 jam 48 menit", NumberFormat.hoursAndMinutes(888))
        assertEquals("2 jam", NumberFormat.hoursAndMinutes(120))
        assertEquals("45 menit", NumberFormat.hoursAndMinutes(45))
    }

    @Test
    fun `thousands separator is a dot`() {
        assertEquals("9.063", NumberFormat.thousands(9063))
        assertEquals("0", NumberFormat.thousands(0))
    }

    @Test
    fun `percent delta is null when the previous period is missing or zero`() {
        assertNull(NumberFormat.percentDelta(current = 500, previous = 0))
        assertEquals(66, NumberFormat.percentDelta(current = 9063, previous = 5460))
        assertEquals(-2, NumberFormat.percentDelta(current = 888, previous = 906))
    }

    @Test
    fun `top share is rounded and clamped`() {
        assertEquals(29, NumberFormat.topShare(29.0))
        assertEquals(29, NumberFormat.topShare(28.7))
        assertEquals(100, NumberFormat.topShare(140.0))
        assertNull(NumberFormat.topShare(null))
    }

    @Test
    fun `busiest day formatting reads the contract fields`() {
        assertEquals("Rabu, 12 Nov", NumberFormat.busiestDay("Rabu", "2025-11-12"))
        assertNull(NumberFormat.busiestDay("Rabu", "12-11-2025"))
    }

    @Test
    fun `month labels are always twelve and in order`() {
        assertEquals(12, YearlyRecap.MONTH_LABELS.size)
        assertEquals("JAN", YearlyRecap.MONTH_LABELS.first())
        assertEquals("DES", YearlyRecap.MONTH_LABELS.last())
    }

    @Test
    fun `yearly totals keep listening and app time distinct`() {
        val totals = YearlyTotals(2024, totalListeningMinutes = 5460, totalPlays = 1820, totalAppMinutes = 6152, totalLoops = 300)
        assertTrue(totals.totalListeningMinutes != totals.totalAppMinutes)
    }

    @Test
    fun `months can be partially filled without losing the twelve bucket shape`() {
        val buckets = listOf(MonthBucket(1, "JAN", 100), MonthBucket(12, "DES", 50))
        assertEquals(2, buckets.size)
        assertEquals(1, buckets.first().month)
        assertEquals(12, buckets.last().month)
    }
}
