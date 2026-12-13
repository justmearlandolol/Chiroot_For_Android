package id.chiroot.android.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.chiroot.android.di.AppGraph

@Composable
fun ChirootNavHost(
    navController: NavController,
    graph: AppGraph,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = ChirootRoute.Home,
        modifier = modifier,
    ) {
        composable(ChirootRoute.Home) {
            Text(text = "Home")
        }
        composable(ChirootRoute.Discover) {
            Text(text = "Discover")
        }
        composable(ChirootRoute.Search) {
            Text(text = "Search")
        }
        composable(ChirootRoute.Library) {
            Text(text = "Library")
        }
        composable(ChirootRoute.Settings) {
            Text(text = "Settings")
        }
        composable(ChirootRoute.PlaylistList) {
            Text(text = "Playlists")
        }
        composable(
            route = ChirootRoute.PlaylistDetail,
            arguments = listOf(
                navArgument("playlistId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            Text(text = "Playlist ${backStackEntry.arguments?.getString("playlistId").orEmpty()}")
        }
    }
}
