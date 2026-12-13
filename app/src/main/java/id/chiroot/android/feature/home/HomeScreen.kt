package id.chiroot.android.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.data.sample.SampleData
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.ui.components.PlaylistCard
import id.chiroot.android.ui.components.ScreenHeader
import id.chiroot.android.ui.components.TrackRow

/**
 * Home screen (scaffold). Content is sample/preview data only.
 */
@Composable
fun HomeScreen(
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(ChirootDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing),
    ) {
        item {
            ScreenHeader(
                title = "Welcome to Chiroot",
                subtitle = "Your crate, your sound. (Sample data preview)",
            )
        }

        item {
            Column {
                Text(text = "Jump back in", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(SampleData.playlists, key = { it.id }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onClick = { onOpenPlaylist(playlist.id) },
                        )
                    }
                }
            }
        }

        item {
            Column {
                Text(text = "Recently played", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                SampleData.tracks.take(5).forEachIndexed { index, track ->
                    TrackRow(track = track, index = index)
                }
            }
        }
    }
}
