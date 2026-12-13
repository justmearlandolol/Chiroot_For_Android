package com.chiroot.android.feature.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.HomeFeed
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
import com.chiroot.android.ui.components.SkeletonHeroCard
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.components.SkeletonShelf
import com.chiroot.android.ui.components.SkeletonTrackRow
import com.chiroot.android.ui.components.TrackRow
import com.chiroot.android.ui.components.CoverArt
import com.chiroot.android.ui.theme.ChirootColors

/**
 * Home.
 *
 * Refinement notes:
 *  - greeting is real (no time-of-day cliché), demo content is labelled elsewhere;
 *  - hero continues the most recent track, then shelves for made-for-you and recent;
 *  - the yearly recap card only appears while its 3-day window is open (no nav item);
 *  - skeletons match the exact geometry of each finished section.
 */
@Composable
fun HomeScreen(
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: HomeViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HomeHeader(onOpenSearch = onOpenSearch)
        InlineRefreshIndicator(active = state.isRefreshingNow())

        state.fold(
            loading = { HomeSkeleton() },
            empty = { message ->
                EmptyState(
                    title = "Belum ada apa-apa di sini",
                    message = message,
                    actionLabel = "Cari musik",
                    onAction = onOpenSearch
                )
            },
            failure = { message -> ErrorState(message = message, onRetry = vm::retry) },
            success = { feed ->
                HomeContent(
                    feed = feed,
                    recapYear = recapYear,
                    onOpenRecap = onOpenRecap,
                    onOpenPlaylist = onOpenPlaylist
                )
            }
        )
    }
}

@Composable
private fun HomeHeader(onOpenSearch: () -> Unit) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = insets.calculateTopPadding() + 14.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "CHIROOT",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Malam ini mau dengar apa?",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(ChirootColors.Gold.copy(alpha = 0.12f))
                .clickable(onClick = onOpenSearch)
                .padding(horizontal = 14.dp, vertical = 9.dp)
                .semantics { contentDescription = "Buka pencarian" }
        ) {
            Text(
                text = "Cari",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun HomeContent(
    feed: HomeFeed,
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenPlaylist: (String) -> Unit
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 18.dp,
            bottom = insets.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        if (recapYear != null) {
            item(key = "recap-entry") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    RecapEntryCard(year = recapYear, onClick = onOpenRecap)
                }
            }
        }

        if (feed.continueListening.isNotEmpty()) {
            item(key = "continue-title") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Lanjutkan dengar")
                }
            }
            item(key = "continue-hero") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    val track = feed.continueListening.first()
                    Column {
                        CoverArt(
                            seed = track.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            cornerRadius = 18.dp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = track.title,
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${track.artistName} · ${track.durationLabel}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        if (feed.madeForYou.isNotEmpty()) {
            item(key = "made-title") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Dibuat untuk kamu", action = "Lihat semua") {}
                }
            }
            item(key = "made-row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(feed.madeForYou, key = { it.id }) { playlist ->
                        MediaCard(
                            title = playlist.name,
                            subtitle = "${playlist.trackCount} lagu",
                            seed = playlist.name,
                            onClick = { onOpenPlaylist(playlist.id) }
                        )
                    }
                }
            }
        }

        if (feed.recentlyAdded.isNotEmpty()) {
            item(key = "recent-title") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Baru ditambahkan")
                }
            }
            itemsIndexed(feed.recentlyAdded, key = { _, track -> track.id }) { index, track ->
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
}

@Composable
private fun HomeSkeleton() {
    ChirootSkeletonTheme(
        reduceMotion = LocalReduceMotion.current
    ) {
        SkeletonScreen(contentDescription = "Memuat beranda") {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                item { Box(Modifier.padding(horizontal = 20.dp)) { SkeletonHeroCard() } }
                item { Box(Modifier.padding(horizontal = 20.dp)) { SkeletonShelf() } }
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        repeat(4) { SkeletonTrackRow() }
                    }
                }
            }
        }
    }
}

class HomeViewModel : LoadableViewModel<HomeFeed>(
    isEmpty = { it.continueListening.isEmpty() && it.madeForYou.isEmpty() },
    emptyMessage = "Putar lagu pertama kamu untuk mengisi beranda."
) {
    override suspend fun fetch(): HomeFeed = RepositoryProvider.current.home()
}
