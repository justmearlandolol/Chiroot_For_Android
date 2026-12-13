package id.chiroot.android.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.chiroot.android.core.data.sample.SampleData
import id.chiroot.android.core.model.Playlist
import id.chiroot.android.core.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val query: String = "",
    val tracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
)

/**
 * Search over SAMPLE data only. No backend search exists in this phase.
 */
class SearchViewModel : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = query
        .map { value ->
            SearchUiState(
                query = value,
                tracks = SampleData.searchTracks(value),
                playlists = SampleData.searchPlaylists(value),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState(),
        )

    fun onQueryChange(value: String) {
        query.value = value
    }
}
