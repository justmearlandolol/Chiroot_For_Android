package com.chiroot.android.feature.recap

import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.YearlyRecapSource
import com.chiroot.android.feature.recap.yearly.YearlyRecapUiState
import com.chiroot.android.feature.recap.yearly.YearlyRecapViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class YearlyRecapViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val jakarta = ZoneId.of("Asia/Jakarta")

    private fun instant(year: Int, month: Int, day: Int, hour: Int, minute: Int) =
        LocalDateTime.of(year, month, day, hour, minute).atZone(jakarta).toInstant()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `ready state when data has enough content`() = runTest(dispatcher) {
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.placeholderPreview.copy(year = it) },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        testScheduler.advanceUntilIdle()
        val state = vm.state.value
        assertTrue(state is YearlyRecapUiState.Ready)
        assertEquals(2027, (state as YearlyRecapUiState.Ready).recap.year)
    }

    @Test
    fun `empty state when source returns null`() = runTest(dispatcher) {
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { null },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        testScheduler.advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Empty)
    }

    @Test
    fun `empty state when hasEnoughData is false`() = runTest(dispatcher) {
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.EMPTY.copy(year = it) },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        testScheduler.advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Empty)
    }

    @Test
    fun `failure state carries the message and allows retry`() = runTest(dispatcher) {
        var attempts = 0
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource {
                attempts += 1
                if (attempts == 1) error("jaringan putus") else YearlyRecap.placeholderPreview
            },
            clock = { instant(2028, 1, 1, 0, 30) }
        )
        testScheduler.advanceUntilIdle()
        assertEquals("jaringan putus", (vm.state.value as YearlyRecapUiState.Failed).message)

        vm.load()
        testScheduler.advanceUntilIdle()
        assertTrue(vm.state.value is YearlyRecapUiState.Ready)
    }

    @Test
    fun `outside the window nothing is loaded and the rule is explained`() = runTest(dispatcher) {
        var called = false
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource {
                called = true
                YearlyRecap.placeholderPreview
            },
            clock = { instant(2028, 6, 1, 12, 0) }
        )
        testScheduler.advanceUntilIdle()
        assertTrue(!called)
        val state = vm.state.value as YearlyRecapUiState.Empty
        assertTrue(state.reason.contains("3 hari"))
    }

    @Test
    fun `loads the year that is currently open`() = runTest(dispatcher) {
        val vm = YearlyRecapViewModel(
            source = YearlyRecapSource { YearlyRecap.placeholderPreview.copy(year = it) },
            clock = { instant(2028, 1, 2, 10, 0) }
        )
        testScheduler.advanceUntilIdle()
        assertEquals(2027, vm.requestedYear())
    }
}
