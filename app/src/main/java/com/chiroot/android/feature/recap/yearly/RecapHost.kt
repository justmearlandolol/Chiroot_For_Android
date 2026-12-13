package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.ui.components.LocalReduceMotion
import java.time.Instant

/**
 * Recap entry point.
 *
 * Production mode talks to the repository and respects the recap window.
 * Preview mode renders [YearlyRecap.placeholderPreview] behind an explicit
 * "PREVIEW" badge so sample numbers can never pass as real statistics.
 */
@Composable
fun RecapHost(
    preview: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current

    if (preview) {
        YearlyRecapPlayer(
            recap = YearlyRecap.placeholderPreview,
            reduceMotion = reduceMotion,
            onExit = onExit,
            onOpenPlayer = null,
            preview = true,
            modifier = modifier.fillMaxSize().background(Color.Black)
        )
        return
    }

    val factory = remember {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = RepositoryProvider.current
                val source = YearlyRecapSource { year -> repo.yearlyRecap(year) }
                return YearlyRecapViewModel(source, clock = { Instant.now() }) as T
            }
        }
    }
    val vm: YearlyRecapViewModel = viewModel(factory = factory)
    val state by vm.state.collectAsStateWithLifecycle()

    YearlyRecapScreen(
        state = state,
        reduceMotion = reduceMotion,
        onExit = onExit,
        onRetry = vm::load,
        onOpenPlayer = null,
        modifier = modifier
    )
}

/** Year selection is only offered when the repository reports multiple years. */
object RecapYears {
    /**
     * Returns the years that can be offered, newest first.
     *
     * Product rule: the selector is rendered only when this list has more than one
     * entry. With no multi-year data the UI shows a single year and no selector.
     */
    fun selectable(available: List<Int>): List<Int> = available.sortedDescending().distinct()
}
