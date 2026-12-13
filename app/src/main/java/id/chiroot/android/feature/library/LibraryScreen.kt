package id.chiroot.android.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.data.sample.SampleData
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.ui.components.EmptyState
import id.chiroot.android.ui.components.PlaylistRow
import id.chiroot.android.ui.components.ScreenHeader

/**
 * Library screen (scaffold): playlists + empty states for Liked / Downloads.
 */
@Composable
fun LibraryScreen(
    onOpenPlaylist: (String) -> Unit,
    onOpenAllPlaylists: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(ChirootDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing),
    ) {
        item {
            ScreenHeader(
                title = "Library",
                subtitle = "Your collection. (Sample data preview)",
            )
        }

        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = "Your playlists", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onOpenAllPlaylists) {
                        Text(text = "See all")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                SampleData.playlists.take(3).forEach { playlist ->
                    PlaylistRow(
                        playlist = playlist,
                        onClick = { onOpenPlaylist(playlist.id) },
                    )
                }
            }
        }

        item {
            Column {
                Text(text = "Liked songs", style = MaterialTheme.typography.titleLarge)
                EmptyState(
                    icon = Icons.Filled.Favorite,
                    title = "No liked songs yet",
                    message = "Songs you like will appear here. (Placeholder)",
                )
            }
        }

        item {
            Column {
                Text(text = "Downloads", style = MaterialTheme.typography.titleLarge)
                EmptyState(
                    icon = Icons.Filled.Download,
                    title = "Nothing downloaded",
                    message = "Offline downloads are not available yet. (Placeholder)",
                )
            }
        }
    }
}
