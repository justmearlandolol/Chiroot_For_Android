package id.chiroot.android.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.chiroot.android.di.AppGraph
import id.chiroot.android.feature.discover.DiscoverScreen
import id.chiroot.android.feature.home.HomeScreen
import id.chiroot.android.feature.library.LibraryScreen
import id.chiroot.android.feature.playlist.PlaylistDetailScreen
import id.chiroot.android.feature.playlist.PlaylistListScreen
import id.chiroot.android.feature.search.SearchScreen
import id.chiroot.android.feature.settings.SettingsScreen

@Composable
fun ChirootNavHost(
    navController: NavHostController,
    graph: AppGraph,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = ChirootRoute.Home,
        modifier = modifier,
    ) {
        composable(ChirootRoute.Home) {
            HomeScreen(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(ChirootRoute.playlistDetail(playlistId))
                },
            )
        }
        composable(ChirootRoute.Discover) {
            DiscoverScreen(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(ChirootRoute.playlistDetail(playlistId))
                },
            )
        }
        composable(ChirootRoute.Search) {
            SearchScreen(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(ChirootRoute.playlistDetail(playlistId))
                },
            )
        }
        composable(ChirootRoute.Library) {
            LibraryScreen(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(ChirootRoute.playlistDetail(playlistId))
                },
                onOpenAllPlaylists = {
                    navController.navigate(ChirootRoute.PlaylistList)
                },
            )
        }
        composable(ChirootRoute.Settings) {
            SettingsScreen(graph = graph)
        }
        composable(ChirootRoute.PlaylistList) {
            PlaylistListScreen(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(ChirootRoute.playlistDetail(playlistId))
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = ChirootRoute.PlaylistDetail,
            arguments = listOf(
                navArgument("playlistId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getString("playlistId").orEmpty()
            PlaylistDetailScreen(
                playlistId = playlistId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
