package com.chiroot.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiroot.android.data.model.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * One loading pipeline for every screen so the skeleton → content → empty/error
 * contract is identical everywhere and only needs to be tested once.
 *
 * Refresh keeps the previous [LoadState.Success] while a request is in flight
 * (flagged with `isRefreshing = true`) so cached content never flickers back to a
 * skeleton.
 */
abstract class LoadableViewModel<T>(
    private val isEmpty: (T) -> Boolean = { false },
    private val emptyMessage: String = "Belum ada data"
) : ViewModel() {

    private val _state = MutableStateFlow<LoadState<T>>(LoadState.Loading)
    val state: StateFlow<LoadState<T>> = _state.asStateFlow()

    protected abstract suspend fun fetch(): T

    init {
        load()
    }

    fun load() {
        // A star projection is required here: `is LoadState.Success<T>` is not
        // expressible because the payload type is erased.
        val cached = _state.value
        val hasCachedData = cached is LoadState.Success<*>
        if (hasCachedData) {
            @Suppress("UNCHECKED_CAST")
            val success = cached as LoadState.Success<T>
            _state.value = success.copy(isRefreshing = true)
        } else {
            _state.value = LoadState.Loading
        }
        viewModelScope.launch {
            runCatching { fetch() }
                .onSuccess { data ->
                    _state.value = if (isEmpty(data)) {
                        LoadState.Empty(emptyMessage)
                    } else {
                        LoadState.Success(data)
                    }
                }
                .onFailure { error ->
                    _state.value = LoadState.Failure(
                        error.message ?: "Terjadi kesalahan. Coba lagi."
                    )
                }
        }
    }

    fun retry() {
        _state.value = LoadState.Loading
        load()
    }
}
