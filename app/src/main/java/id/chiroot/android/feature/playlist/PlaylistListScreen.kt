package id.chiroot.android.feature.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.data.sample.SampleData
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.ui.components.PlaylistRow

/** Full playlist list (scaffold), reached from Library "See all". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistListScreen(
    onOpenPlaylist: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Playlists") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = ChirootDimens.ScreenPadding,
                end = ChirootDimens.ScreenPadding,
                top = ChirootDimens.ScreenPadding,
                bottom = ChirootDimens.ScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(SampleData.playlists, key = { it.id }) { playlist ->
                PlaylistRow(
                    playlist = playlist,
                    onClick = { onOpenPlaylist(playlist.id) },
                )
            }
        }
    }
}
