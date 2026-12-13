package id.chiroot.android.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** Navigation routes. Five top-level destinations mirror the Chiroot website. */
object ChirootRoute {
    const val Home = "home"
    const val Discover = "discover"
    const val Search = "search"
    const val Library = "library"
    const val Settings = "settings"
    const val PlaylistList = "playlists"
    const val PlaylistDetail = "playlist/{playlistId}"

    fun playlistDetail(playlistId: String): String = "playlist/$playlistId"
}

data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

val TopLevelDestinations: List<TopLevelDestination> = listOf(
    TopLevelDestination(ChirootRoute.Home, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    TopLevelDestination(ChirootRoute.Discover, "Discover", Icons.Outlined.Explore, Icons.Filled.Explore),
    TopLevelDestination(ChirootRoute.Search, "Search", Icons.Outlined.Search, Icons.Filled.Search),
    TopLevelDestination(ChirootRoute.Library, "Library", Icons.Outlined.LibraryBooks, Icons.Filled.LibraryBooks),
    TopLevelDestination(ChirootRoute.Settings, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
)

/**
 * Maps any current route (including nested routes such as playlist detail)
 * to the top-level destination that should appear selected.
 */
fun selectedTopLevelRoute(currentRoute: String?): String {
    return when {
        currentRoute == null -> ChirootRoute.Home
        currentRoute.startsWith("playlist/") || currentRoute == ChirootRoute.PlaylistList ->
            ChirootRoute.Library
        TopLevelDestinations.any { it.route == currentRoute } -> currentRoute
        else -> ChirootRoute.Home
    }
}
