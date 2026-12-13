package com.chiroot.android.ui

import com.chiroot.android.ui.components.NumberFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumberFormatTest {

    @Test
    fun `groups thousands with dots`() {
        assertEquals("1.234.567", NumberFormat.thousands(1_234_567))
    }

    @Test
    fun `hours and minutes omits zero hours`() {
        assertEquals("9 menit", NumberFormat.hoursAndMinutes(9))
        assertEquals("1 jam", NumberFormat.hoursAndMinutes(60))
    }

    @Test
    fun `negative delta is signed`() {
        assertEquals(-2, NumberFormat.percentDelta(888, 906))
    }

    @Test
    fun `busiest day rejects malformed dates`() {
        assertNull(NumberFormat.busiestDay("Rabu", ""))
        assertNull(NumberFormat.busiestDay("Rabu", "2025/11/12"))
    }
}
