package com.chiroot.android.feature.recap

import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.YearlyRecapSource
import com.chiroot.android.feature.recap.yearly.YearlyRecapUiState
import com.chiroot.android.feature.recap.yearly.YearlyRecapViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * State-machine tests for the recap surface.
 *
 * The dispatcher is created from the test scheduler inside each test so viewModelScope
 * work is drained by `advanceUntilIdle()` (a dispatcher with its own scheduler would
 * not be driven by the test).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class YearlyRecapViewModelTest {

    private val jakarta = ZoneId.of("Asia/Jakarta")

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun instant(year: Int, month: Int, day: Int, hour: Int, minute: Int) =
        LocalDateTime.of(year, month, day, hour, minute).atZone(jakarta).toInstant()

    @Test
    fun `ready state when data has enough content`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.placeholderPreview.copy(year = it) },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        advanceUntilIdle()
        val state = vm.state.value
        assertTrue(state is YearlyRecapUiState.Ready)
        assertEquals(2027, (state as YearlyRecapUiState.Ready).recap.year)
    }

    @Test
    fun `empty state when source returns null`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { null },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Empty)
    }

    @Test
    fun `empty state when hasEnoughData is false`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.EMPTY.copy(year = it) },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Empty)
    }

    @Test
    fun `failure state carries the message and retry recovers`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        var attempts = 0
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource {
                attempts += 1
                if (attempts == 1) error("jaringan putus") else YearlyRecap.placeholderPreview
            },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        advanceUntilIdle()
        assertEquals("jaringan putus", (vm.state.value as YearlyRecapUiState.Failed).message)

        vm.load()
        advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Ready)
    }

    @Test
    fun `outside the window nothing is loaded and the rule is explained`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        var called = false
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource {
                called = true
                YearlyRecap.placeholderPreview
            },
            clock = { instant(2028, 6, 1, 12, 0) }
        )
        advanceUntilIdle()
        assertFalse(called)
        val state = vm.state.value as YearlyRecapUiState.Empty
        assertTrue(state.reason.contains("3 hari"))
    }

    @Test
    fun `loads the year that is currently open`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.placeholderPreview.copy(year = it) },
            clock = { instant(2028, 1, 2, 10, 0) }
        )
        advanceUntilIdle()
        assertEquals(2027, vm.requestedYear())
    }
}
