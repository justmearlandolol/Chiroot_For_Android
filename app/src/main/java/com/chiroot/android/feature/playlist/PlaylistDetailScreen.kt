package com.chiroot.android.feature.playlist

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.fold
import com.chiroot.android.data.model.PlaylistDetail
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.ui.LoadableViewModel
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.CoverArt
import com.chiroot.android.ui.components.EmptyState
import com.chiroot.android.ui.components.ErrorState
import com.chiroot.android.ui.components.GoldButton
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.SkeletonBlock
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.components.SkeletonTrackRow
import com.chiroot.android.ui.components.TrackRow
import com.chiroot.android.ui.theme.ChirootColors
import java.util.concurrent.TimeUnit

/**
 * Playlist detail: header art, title, meta, two actions, then the tracklist.
 *
 * Actions stay honest: "Putar" is disabled with an explanation because no real
 * playback engine is wired in this phase (no fake mini-player either).
 */
@Composable
fun PlaylistDetailScreen(
    playlistId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: PlaylistViewModel = viewModel(key = playlistId, factory = PlaylistViewModel.factory(playlistId))
    val state by vm.state.collectAsStateWithLifecycle()
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = insets.calculateTopPadding() + 8.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .semantics { contentDescription = "Kembali" }
                ) {
                    Text(
                        text = "Kembali",
                        color = ChirootColors.Gold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            state.fold(
                loading = { PlaylistSkeleton() },
                empty = { message ->
                    EmptyState(
                        title = "Playlist kosong",
                        message = message,
                        actionLabel = "Kembali",
                        onAction = onBack
                    )
                },
                failure = { message -> ErrorState(message = message, onRetry = vm::retry) },
                success = { detail -> PlaylistContent(detail) }
            )
        }
    }
}

@Composable
private fun PlaylistContent(detail: PlaylistDetail) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = insets.calculateBottomPadding() + 100.dp
        )
    ) {
        item(key = "header") {
            Column(Modifier.padding(horizontal = 20.dp)) {
                CoverArt(
                    seed = detail.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    cornerRadius = 18.dp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = detail.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.displaySmall
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = buildString {
                        detail.ownerName?.let { append("$it · ") }
                        append("${detail.tracks.size} lagu · ${duration(detail.totalDurationMs)}")
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                detail.description?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoldButton(label = "Putar", onClick = {})
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 20.dp, vertical = 13.dp)
                    ) {
                        Text(
                            text = "Acak",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pemutar musik belum aktif di versi ini, jadi tombol Putar belum memutar audio.",
                    color = ChirootColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(18.dp))
            }
        }
        itemsIndexed(detail.tracks, key = { _, track -> track.id }) { index, track ->
            Box(Modifier.padding(horizontal = 20.dp)) {
                TrackRow(
                    title = track.title,
                    artistName = track.artistName,
                    seed = track.title,
                    index = index + 1,
                    trailing = track.durationLabel
                )
            }
        }
    }
}

@Composable
private fun PlaylistSkeleton() {
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        SkeletonScreen(contentDescription = "Memuat playlist") {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(18.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.55f)
                        .height(26.dp),
                    RoundedCornerShape(6.dp)
                )
                Spacer(Modifier.height(10.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.35f)
                        .height(13.dp),
                    RoundedCornerShape(5.dp)
                )
                Spacer(Modifier.height(18.dp))
                SkeletonBlock(
                    Modifier
                        .width(120.dp)
                        .height(44.dp),
                    RoundedCornerShape(22.dp)
                )
                Spacer(Modifier.height(16.dp))
                repeat(6) { SkeletonTrackRow() }
            }
        }
    }
}

private fun duration(ms: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
    return "sekitar $minutes menit"
}

class PlaylistViewModel(private val id: String) : LoadableViewModel<PlaylistDetail>(
    isEmpty = { it.tracks.isEmpty() },
    emptyMessage = "Playlist ini belum punya lagu."
) {
    override suspend fun fetch(): PlaylistDetail = RepositoryProvider.current.playlist(id)

    companion object {
        fun factory(id: String) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = PlaylistViewModel(id) as T
        }
    }
}
