package com.chiroot.android.feature.recap.yearly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiroot.android.core.time.RecapSchedule
import com.chiroot.android.data.model.YearlyRecap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

/** Data-source seam so tests can supply deterministic payloads. */
fun interface YearlyRecapSource {
    suspend fun load(year: Int): YearlyRecap?
}

/**
 * Loads the yearly recap for the currently open window.
 *
 * Contract:
 *  - a year is only loaded while its window is open (23:56 WIB 31 Dec + 3 days);
 *  - outside the window the screen shows the window rule, never fake data;
 *  - `null` from the source or `hasEnoughData = false` → designed empty state;
 *  - failures surface a retry; the skeleton never spins forever.
 */
class YearlyRecapViewModel(
    private val source: YearlyRecapSource,
    private val clock: () -> Instant = Instant::now
) : ViewModel() {

    private val _state = MutableStateFlow<YearlyRecapUiState>(YearlyRecapUiState.Loading)
    val state: StateFlow<YearlyRecapUiState> = _state.asStateFlow()

    private var openYear: Int? = null

    init {
        load()
    }

    fun load() {
        val now = clock()
        val year = RecapSchedule.visibleYear(now)
        if (year == null) {
            _state.value = YearlyRecapUiState.Empty(
                year = now.atZone(RecapSchedule.JakartaZone).year - 1,
                reason = "Recap tahunan hanya terbuka 3 hari mulai 23:56 WIB tanggal 31 Desember."
            )
            return
        }
        openYear = year
        _state.value = YearlyRecapUiState.Loading
        viewModelScope.launch {
            runCatching { source.load(year) }
                .onSuccess { recap ->
                    _state.value = when {
                        recap == null -> YearlyRecapUiState.Empty(year)
                        !recap.hasEnoughData -> YearlyRecapUiState.Empty(year)
                        else -> YearlyRecapUiState.Ready(recap)
                    }
                }
                .onFailure { error ->
                    _state.value = YearlyRecapUiState.Failed(
                        error.message ?: "Gagal memuat recap tahunan."
                    )
                }
        }
    }

    /** Exposed for tests. */
    internal fun requestedYear(): Int? = openYear
}
