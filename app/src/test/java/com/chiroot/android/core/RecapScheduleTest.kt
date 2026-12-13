package com.chiroot.android.core

import com.chiroot.android.core.time.RecapSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class RecapScheduleTest {

    private val jakarta = ZoneId.of("Asia/Jakarta")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int) =
        LocalDateTime.of(year, month, day, hour, minute).atZone(jakarta).toInstant()

    @Test
    fun `closed one minute before 23 56 on 31 December`() {
        val now = at(2027, 12, 31, 23, 55)
        assertNull(RecapSchedule.visibleYear(now))
    }

    @Test
    fun `opens exactly at 23 56 on 31 December`() {
        val now = at(2027, 12, 31, 23, 56)
        assertEquals(2027, RecapSchedule.visibleYear(now))
    }

    @Test
    fun `stays open through the 3 day window`() {
        assertEquals(2027, RecapSchedule.visibleYear(at(2028, 1, 3, 23, 55)))
    }

    @Test
    fun `closes at 23 56 on 3 January`() {
        assertNull(RecapSchedule.visibleYear(at(2028, 1, 3, 23, 56)))
    }

    @Test
    fun `window is exactly three days long`() {
        val window = RecapSchedule.yearlyWindow(2027)
        assertEquals(3L * 24 * 60 * 60 * 1000, window.closesAt.toEpochMilli() - window.opensAt.toEpochMilli())
    }

    @Test
    fun `no window is open mid year`() {
        assertNull(RecapSchedule.visibleYear(at(2028, 6, 15, 12, 0)))
    }

    @Test
    fun `only one yearly window can be open at a time`() {
        for (month in 1..12) {
            for (day in listOf(1, 15, 28)) {
                val now = at(2028, month, day, 12, 0)
                val matches = listOf(2027, 2028, 2029).count { RecapSchedule.isVisible(now, it) }
                assertTrue("at most one window", matches <= 1)
            }
        }
    }

    @Test
    fun `availability label uses the closing date`() {
        val label = RecapSchedule.availabilityLabel(at(2028, 1, 1, 0, 30))
        assertEquals("Tersedia sampai 3/1 23:56 WIB", label)
    }

    @Test
    fun `millis until close is zero outside the window`() {
        assertEquals(0L, RecapSchedule.millisUntilClose(at(2028, 7, 1, 10, 0)))
        assertFalse(RecapSchedule.millisUntilClose(at(2028, 1, 2, 0, 0)) == 0L)
    }
}
