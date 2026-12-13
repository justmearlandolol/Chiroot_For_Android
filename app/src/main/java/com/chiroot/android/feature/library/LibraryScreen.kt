package com.chiroot.android.feature.library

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.LibraryContent
import com.chiroot.android.data.model.fold
import com.chiroot.android.data.model.isRefreshingNow
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.feature.recap.yearly.RecapEntryCard
import com.chiroot.android.ui.LoadableViewModel
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.EmptyState
import com.chiroot.android.ui.components.ErrorState
import com.chiroot.android.ui.components.InlineRefreshIndicator
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.MediaCard
import com.chiroot.android.ui.components.SectionHeader
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.components.SkeletonShelf
import com.chiroot.android.ui.components.SkeletonTrackRow
import com.chiroot.android.ui.components.TrackRow
import com.chiroot.android.ui.theme.ChirootColors

/** Filter chips keep the library scannable without adding a nav destination. */
private enum class LibraryFilter(val label: String) {
    Playlists("Playlist"),
    Artists("Artis"),
    Recent("Terakhir")
}

/**
 * Library: pinned shelf, filterable collection, and the second recap entry point
 * (again only while the 3-day window is open; still no 6th nav item).
 */
@Composable
fun LibraryScreen(
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: LibraryViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.Playlists.name) }
    val currentFilter = LibraryFilter.entries.firstOrNull { it.name == filter } ?: LibraryFilter.Playlists

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = insets.calculateTopPadding() + 14.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "LIBRARY",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Koleksi kamu",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryFilter.entries.forEach { item ->
                    val selected = item == currentFilter
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) ChirootColors.Gold else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { filter = item.name }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .semantics { contentDescription = "Filter ${item.label}" }
                    ) {
                        Text(
                            text = item.label,
                            color = if (selected) ChirootColors.OnGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
        InlineRefreshIndicator(active = state.isRefreshingNow())

        state.fold(
            loading = { LibrarySkeleton() },
            empty = { message ->
                EmptyState(
                    title = "Pustaka masih kosong",
                    message = message,
                    actionLabel = "Jelajahi musik",
                    onAction = {}
                )
            },
            failure = { message -> ErrorState(message = message, onRetry = vm::retry) },
            success = { content ->
                LibraryContentList(
                    content = content,
                    filter = currentFilter,
                    recapYear = recapYear,
                    onOpenRecap = onOpenRecap,
                    onOpenPlaylist = onOpenPlaylist
                )
            }
        )
    }
}

@Composable
private fun LibraryContentList(
    content: LibraryContent,
    filter: LibraryFilter,
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenPlaylist: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        if (recapYear != null) {
            item(key = "recap") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    RecapEntryCard(year = recapYear, onClick = onOpenRecap, compact = true)
                }
            }
        }

        when (filter) {
            LibraryFilter.Playlists -> {
                if (content.pinned.isNotEmpty()) {
                    item(key = "pinned-title") {
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            SectionHeader(title = "Disematkan")
                        }
                    }
                    item(key = "pinned-row") {
                        androidx.compose.foundation.lazy.LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(content.pinned, key = { it.id }) { playlist ->
                                MediaCard(
                                    title = playlist.name,
                                    subtitle = "${playlist.trackCount} lagu",
                                    seed = playlist.name,
                                    width = 138.dp,
                                    onClick = { onOpenPlaylist(playlist.id) }
                                )
                            }
                        }
                    }
                }
                item(key = "all-title") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "Semua playlist")
                    }
                }
                items(content.playlists, key = { it.id }) { playlist ->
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

            LibraryFilter.Artists -> {
                item(key = "artists-title") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "Artis")
                    }
                }
                items(content.artists, key = { it.id }) { artist ->
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        TrackRow(
                            title = artist.name,
                            artistName = "${artist.monthlyPlays}x diputar",
                            seed = artist.name
                        )
                    }
                }
            }

            LibraryFilter.Recent -> {
                item(key = "recent-title") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "Terakhir diputar")
                    }
                }
                items(content.recentlyPlayed, key = { it.id }) { track ->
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
}

@Composable
private fun LibrarySkeleton() {
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        SkeletonScreen(contentDescription = "Memuat pustaka") {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                SkeletonShelf(cards = 2)
                Spacer(Modifier.height(24.dp))
                repeat(5) { SkeletonTrackRow() }
            }
        }
    }
}

class LibraryViewModel : LoadableViewModel<LibraryContent>(
    isEmpty = { it.playlists.isEmpty() && it.artists.isEmpty() },
    emptyMessage = "Simpan playlist pertamamu untuk mengisi pustaka."
) {
    override suspend fun fetch(): LibraryContent = RepositoryProvider.current.library()
}
