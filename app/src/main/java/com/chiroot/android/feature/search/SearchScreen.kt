package com.chiroot.android.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.LoadState
import com.chiroot.android.data.model.fold
import com.chiroot.android.data.model.SearchResults
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.EmptyState
import com.chiroot.android.ui.components.ErrorState
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.MediaCard
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.components.SkeletonSearch
import com.chiroot.android.ui.components.TrackRow
import com.chiroot.android.ui.theme.ChirootColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Search.
 *
 * Debounced (280 ms) so the skeleton does not flash on every keystroke, with three
 * distinct states: idle suggestions, skeleton while a query is in flight, and
 * results / empty / error. The field is focused on first entry.
 */
@Composable
fun SearchScreen(
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: SearchViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = insets.calculateTopPadding() + 14.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "SEARCH",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(8.dp))
            SearchField(
                query = query,
                onQueryChange = {
                    query = it
                    vm.submit(it)
                },
                focusRequester = focusRequester
            )
            Spacer(Modifier.height(12.dp))
            if (query.isBlank()) {
                SuggestionRow(onPick = {
                    query = it
                    vm.submit(it)
                })
            }
        }

        Spacer(Modifier.height(8.dp))

        if (query.isBlank()) {
            EmptyState(
                title = "Mulai dari nama lagu, artis, atau playlist",
                message = "Hasil akan muncul di sini. Riwayat pencarian belum disimpan di perangkat."
            )
        } else {
            state.fold(
                loading = { SearchSkeleton() },
                empty = {
                    EmptyState(
                        title = "Tidak ada hasil untuk \"$query\"",
                        message = "Coba kata kunci lain atau periksa ejaan."
                    )
                },
                failure = { message ->
                    ErrorState(message = message, onRetry = { vm.submit(query) })
                },
                success = { results -> Results(results = results, onOpenPlaylist = onOpenPlaylist) }
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 18.dp)
            .semantics { contentDescription = "Kolom pencarian" },
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp
            ),
            cursorBrush = SolidColor(ChirootColors.Gold),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            decorationBox = { inner ->
                if (query.isBlank()) {
                    Text(
                        text = "Cari di Chiroot",
                        color = ChirootColors.TextTertiary,
                        fontSize = 16.sp
                    )
                }
                inner()
            }
        )
    }
}

@Composable
private fun SuggestionRow(onPick: (String) -> Unit) {
    val suggestions = listOf("Hindia", "Tulus", "Late Night")
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        suggestions.forEach { suggestion ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onPick(suggestion) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = suggestion,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun Results(
    results: SearchResults,
    onOpenPlaylist: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 110.dp)
    ) {
        if (results.artists.isNotEmpty()) {
            item(key = "artists-label") {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(
                        text = "ARTIS",
                        color = ChirootColors.Gold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            item(key = "artists-row") {
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results.artists, key = { it.id }) { artist ->
                        MediaCard(
                            title = artist.name,
                            subtitle = "${artist.monthlyPlays}x diputar",
                            seed = artist.name
                        )
                    }
                }
            }
        }
        if (results.playlists.isNotEmpty()) {
            item(key = "playlist-label") {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(
                        text = "PLAYLIST",
                        color = ChirootColors.Gold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            items(results.playlists, key = { it.id }) { playlist ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TrackRow(
                        title = playlist.name,
                        artistName = "${playlist.trackCount} lagu",
                        seed = playlist.name,
                        onClick = { onOpenPlaylist(playlist.id) }
                    )
                }
            }
        }
        if (results.tracks.isNotEmpty()) {
            item(key = "track-label") {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(
                        text = "LAGU",
                        color = ChirootColors.Gold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            items(results.tracks, key = { it.id }) { track ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TrackRow(
                        title = track.title,
                        artistName = track.artistName,
                        seed = track.title,
                        trailing = track.durationLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSkeleton() {
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        SkeletonScreen(contentDescription = "Mencari") {
            Box(Modifier.padding(horizontal = 20.dp)) {
                SkeletonSearch()
            }
        }
    }
}

/**
 * Debounced search view model. Keeps the last query so retry re-runs the same one,
 * and cancels the previous job so results can never arrive out of order.
 */
class SearchViewModel : ViewModel() {

    private val _state = MutableStateFlow<LoadState<SearchResults>>(LoadState.Loading)
    val state: StateFlow<LoadState<SearchResults>> = _state.asStateFlow()

    private var job: Job? = null
    private var lastQuery: String = ""

    fun submit(query: String) {
        lastQuery = query
        job?.cancel()
        if (query.isBlank()) {
            _state.value = LoadState.Loading
            return
        }
        job = viewModelScope.launch {
            // Debounce: while typing, previous results stay visible instead of
            // flashing a skeleton, then the skeleton appears only for a real wait.
            delay(280)
            val hasCachedResults = _state.value is LoadState.Success<*>
            if (!hasCachedResults) {
                _state.value = LoadState.Loading
            }
            runCatching { RepositoryProvider.current.search(query) }
                .onSuccess { results ->
                    _state.value = if (results.isEmpty) {
                        LoadState.Empty("Tidak ada hasil untuk \"$query\".")
                    } else {
                        LoadState.Success(results)
                    }
                }
                .onFailure { error ->
                    _state.value = LoadState.Failure(error.message ?: "Pencarian gagal.")
                }
        }
    }

    fun retry() = submit(lastQuery)
}
