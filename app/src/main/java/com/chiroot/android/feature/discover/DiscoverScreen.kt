package com.chiroot.android.feature.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.DiscoverFeed
import com.chiroot.android.data.model.fold
import com.chiroot.android.data.model.isRefreshingNow
import com.chiroot.android.data.model.PlaylistSummary
import com.chiroot.android.data.model.Shelf
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.ui.LoadableViewModel
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.EmptyState
import com.chiroot.android.ui.components.ErrorState
import com.chiroot.android.ui.components.InlineRefreshIndicator
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.MediaCard
import com.chiroot.android.ui.components.SectionHeader
import com.chiroot.android.ui.components.SkeletonBlock
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.components.SkeletonShelf
import com.chiroot.android.ui.theme.ChirootColors
import com.chiroot.android.ui.theme.RecapPalette

/**
 * Discover: one editorial hero, then horizontal shelves.
 *
 * The hero keeps the near-black/gold language (a magenta-tinted vinyl wash, like
 * the report hero) rather than a stock gradient. Skeletons mirror the hero + two
 * shelves so nothing reflows when data lands.
 */
@Composable
fun DiscoverScreen(
    onOpenPlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: DiscoverViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val insets = WindowInsets.safeDrawing.asPaddingValues()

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
                text = "DISCOVER",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Jelajahi rak baru",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        InlineRefreshIndicator(active = state.isRefreshingNow())

        state.fold(
            loading = { DiscoverSkeleton() },
            empty = { message -> EmptyState(title = "Rak masih kosong", message = message) },
            failure = { message -> ErrorState(message = message, onRetry = vm::retry) },
            success = { feed -> DiscoverContent(feed = feed, onOpenPlaylist = onOpenPlaylist) }
        )
    }
}

@Composable
private fun DiscoverContent(
    feed: DiscoverFeed,
    onOpenPlaylist: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        feed.hero?.let { hero ->
            item(key = "hero") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    HeroBanner(hero = hero, onClick = { onOpenPlaylist(hero.id) })
                }
            }
        }
        items(feed.shelves, key = { it.id }) { shelf ->
            ShelfSection(shelf = shelf, onOpenPlaylist = onOpenPlaylist)
        }
    }
}

@Composable
private fun HeroBanner(hero: PlaylistSummary, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        RecapPalette.HeroMagenta.copy(alpha = 0.55f),
                        Color(0xFF0B0B0D)
                    )
                )
            )
            .clickable(onClick = onClick)
            .padding(20.dp)
            .semantics { contentDescription = "Playlist unggulan: ${hero.name}" },
        contentAlignment = Alignment.BottomStart
    ) {
        Column {
            Text(
                text = "PILIHAN EDITOR",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = hero.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() }
            )
            hero.description?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$it · ${hero.trackCount} lagu",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ShelfSection(shelf: Shelf, onOpenPlaylist: (String) -> Unit) {
    Column {
        Box(Modifier.padding(horizontal = 20.dp)) {
            SectionHeader(title = shelf.title)
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shelf.items, key = { it.id }) { item ->
                MediaCard(
                    title = item.title,
                    subtitle = item.subtitle,
                    seed = item.title,
                    onClick = { onOpenPlaylist(item.id) }
                )
            }
        }
    }
}

@Composable
private fun DiscoverSkeleton() {
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        SkeletonScreen(contentDescription = "Memuat jelajah") {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SkeletonBlock(
                            Modifier
                                .fillMaxWidth()
                                .height(196.dp),
                            RoundedCornerShape(20.dp)
                        )
                    }
                }
                item { Box(Modifier.padding(horizontal = 20.dp)) { SkeletonShelf() } }
                item { Box(Modifier.padding(horizontal = 20.dp)) { SkeletonShelf() } }
            }
        }
    }
}

class DiscoverViewModel : LoadableViewModel<DiscoverFeed>(
    isEmpty = { it.hero == null && it.shelves.isEmpty() },
    emptyMessage = "Belum ada rekomendasi. Coba lagi nanti."
) {
    override suspend fun fetch(): DiscoverFeed = RepositoryProvider.current.discover()
}
