package id.chiroot.android.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.ui.components.EmptyState
import id.chiroot.android.ui.components.PlaylistRow
import id.chiroot.android.ui.components.ScreenHeader
import id.chiroot.android.ui.components.TrackRow

/**
 * Search screen (scaffold). Filters sample data locally; no backend search.
 */
@Composable
fun SearchScreen(
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(ChirootDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing),
    ) {
        item {
            Column {
                ScreenHeader(
                    title = "Search",
                    subtitle = "Search sample data. (Preview only)",
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "Songs, artists, playlists") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                        )
                    },
                    singleLine = true,
                )
            }
        }

        if (uiState.query.isBlank()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Search,
                    title = "Start searching",
                    message = "Type to search sample songs and playlists.",
                )
            }
        } else if (uiState.tracks.isEmpty() && uiState.playlists.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results",
                    message = "No sample songs or playlists match \"${uiState.query}\".",
                )
            }
        } else {
            if (uiState.playlists.isNotEmpty()) {
                item {
                    Text(text = "Playlists", style = MaterialTheme.typography.titleLarge)
                }
                items(uiState.playlists, key = { it.id }) { playlist ->
                    PlaylistRow(
                        playlist = playlist,
                        onClick = { onOpenPlaylist(playlist.id) },
                    )
                }
            }
            if (uiState.tracks.isNotEmpty()) {
                item {
                    Text(text = "Songs", style = MaterialTheme.typography.titleLarge)
                }
                items(uiState.tracks, key = { it.id }) { track ->
                    TrackRow(track = track)
                }
            }
        }
    }
}
