package id.chiroot.android

import id.chiroot.android.core.navigation.WindowWidthSizeClass
import id.chiroot.android.core.navigation.calculateWindowSizeClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowSizeClassTest {

    @Test
    fun phoneWidth_isCompact() {
        assertEquals(
            WindowWidthSizeClass.Compact,
            calculateWindowSizeClass(360).width,
        )
        assertEquals(
            WindowWidthSizeClass.Compact,
            calculateWindowSizeClass(599).width,
        )
    }

    @Test
    fun mediumWidth_isMedium() {
        assertEquals(
            WindowWidthSizeClass.Medium,
            calculateWindowSizeClass(600).width,
        )
        assertEquals(
            WindowWidthSizeClass.Medium,
            calculateWindowSizeClass(839).width,
        )
    }

    @Test
    fun tabletWidth_isExpandedAndTablet() {
        val sizeClass = calculateWindowSizeClass(840)
        assertEquals(WindowWidthSizeClass.Expanded, sizeClass.width)
        assertTrue(sizeClass.isTablet)
    }

    @Test
    fun phoneWidth_isNotTablet() {
        assertFalse(calculateWindowSizeClass(360).isTablet)
    }
}
