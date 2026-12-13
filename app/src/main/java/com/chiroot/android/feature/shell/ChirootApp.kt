package com.chiroot.android.feature.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.core.time.RecapSchedule
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.feature.discover.DiscoverScreen
import com.chiroot.android.feature.home.HomeScreen
import com.chiroot.android.feature.library.LibraryScreen
import com.chiroot.android.feature.playlist.PlaylistDetailScreen
import com.chiroot.android.feature.recap.yearly.RecapHost
import com.chiroot.android.feature.search.SearchScreen
import com.chiroot.android.feature.settings.SettingsScreen
import com.chiroot.android.ui.theme.ChirootColors
import kotlinx.coroutines.delay
import java.time.Instant

/**
 * Root shell: five destinations, a schedule-gated recap overlay, and an honest
 * "Mode demo" chip while the repository is in-memory.
 */
@Composable
fun ChirootApp() {
    var destination by rememberSaveable { mutableStateOf(Destination.Home.route) }
    var openPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var recapOpen by rememberSaveable { mutableStateOf(false) }
    var previewMode by remember { mutableStateOf(false) }

    // The recap is only offered while the yearly window is open: 23:56 WIB 31 Dec
    // and for the following 3 days. Checked on launch and each minute.
    var visibleRecapYear by remember { mutableStateOf(RecapSchedule.visibleYear(Instant.now())) }
    LaunchedEffect(Unit) {
        while (true) {
            visibleRecapYear = RecapSchedule.visibleYear(Instant.now())
            delay(60_000)
        }
    }

    val openRecap: (Boolean) -> Unit = { preview ->
        previewMode = preview
        recapOpen = true
    }

    if (recapOpen) {
        RecapHost(
            preview = previewMode,
            onExit = {
                recapOpen = false
                previewMode = false
            }
        )
        return
    }

    val current = Destination.fromRoute(destination)
    Box(
        Modifier
            .fillMaxSize()
            .background(ChirootColors.Black)
    ) {
        AnimatedContent(
            targetState = current,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "destination"
        ) { target ->
            when (target) {
                Destination.Home -> HomeScreen(
                    recapYear = visibleRecapYear,
                    onOpenRecap = { openRecap(false) },
                    onOpenPlaylist = { openPlaylistId = it },
                    onOpenSearch = { destination = Destination.Search.route }
                )
                Destination.Discover -> DiscoverScreen(
                    onOpenPlaylist = { openPlaylistId = it }
                )
                Destination.Search -> SearchScreen(
                    onOpenPlaylist = { openPlaylistId = it }
                )
                Destination.Library -> LibraryScreen(
                    recapYear = visibleRecapYear,
                    onOpenRecap = { openRecap(false) },
                    onOpenPlaylist = { openPlaylistId = it }
                )
                Destination.Settings -> SettingsScreen(
                    recapYear = visibleRecapYear,
                    onOpenRecap = { openRecap(false) },
                    onOpenRecapPreview = { openRecap(true) }
                )
            }
        }

        // Playlist detail is a modal sheet over the tab content.
        openPlaylistId?.let { id ->
            PlaylistDetailScreen(
                playlistId = id,
                onBack = { openPlaylistId = null }
            )
        }

        ChirootBottomBar(
            current = current,
            onSelect = { destination = it.route },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        if (RepositoryProvider.isDemo) {
            // Sits in the top inset area so it never overlaps headers or the recap card.
            val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
            DemoChip(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topInset + 6.dp, end = 14.dp)
            )
        }
    }
}

@Composable
private fun DemoChip(modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ChirootColors.Gold.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp)
            .semantics { contentDescription = "Mode demo, konten contoh" }
    ) {
        Text(
            text = "MODE DEMO",
            color = ChirootColors.Gold,
            fontSize = 9.sp,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

/**
 * Bottom navigation.
 *
 * Icons are drawn as tiny geometric glyphs (no icon font dependency): a circle,
 * a compass diamond, a magnifier, a shelf, and sliders. Active state is gold,
 * inactive is muted gray; never purple.
 */
@Composable
fun ChirootBottomBar(
    current: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Color(0xF00A0A0C))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 8.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destination.all.forEach { item ->
                val selected = item == current
                val alpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.55f,
                    label = "nav-alpha"
                )
                Column(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            role = Role.Tab,
                            onClickLabel = item.spokenLabel
                        ) { onSelect(item) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .semantics {
                            contentDescription = item.spokenLabel
                            role = Role.Tab
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NavGlyph(
                        destination = item,
                        tint = if (selected) ChirootColors.Gold else ChirootColors.WarmWhite.copy(alpha = alpha)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        color = if (selected) ChirootColors.Gold else ChirootColors.TextSecondary,
                        fontSize = 10.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(if (selected) ChirootColors.Gold else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavGlyph(destination: Destination, tint: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(21.dp)) {
        val w = size.width
        val h = size.height
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.085f)
        when (destination) {
            Destination.Home -> {
                drawCircle(color = tint, radius = w * 0.34f, center = center, style = stroke)
                drawCircle(color = tint, radius = w * 0.10f, center = center)
            }
            Destination.Discover -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.92f)
                    lineTo(w * 0.08f, h * 0.5f)
                    close()
                }
                drawPath(path, tint, style = stroke)
            }
            Destination.Search -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.28f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.42f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(w * 0.63f, h * 0.63f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.9f, h * 0.9f),
                    strokeWidth = w * 0.085f
                )
            }
            Destination.Library -> {
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.18f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.82f),
                    strokeWidth = w * 0.085f
                )
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.18f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.82f),
                    strokeWidth = w * 0.085f
                )
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.28f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.82f),
                    strokeWidth = w * 0.085f
                )
            }
            Destination.Settings -> {
                listOf(0.28f, 0.5f, 0.72f).forEachIndexed { i, y ->
                    drawLine(
                        color = tint,
                        start = androidx.compose.ui.geometry.Offset(w * 0.1f, h * y),
                        end = androidx.compose.ui.geometry.Offset(w * 0.9f, h * y),
                        strokeWidth = w * 0.075f
                    )
                    val knobX = if (i % 2 == 0) w * 0.36f else w * 0.64f
                    drawCircle(
                        color = tint,
                        radius = w * 0.09f,
                        center = androidx.compose.ui.geometry.Offset(knobX, h * y)
                    )
                    drawCircle(
                        color = ChirootColors.Black,
                        radius = w * 0.05f,
                        center = androidx.compose.ui.geometry.Offset(knobX, h * y)
                    )
                }
            }
        }
    }
}
