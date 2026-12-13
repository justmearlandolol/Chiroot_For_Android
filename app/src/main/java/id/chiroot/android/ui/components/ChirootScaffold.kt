package id.chiroot.android.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.chiroot.android.core.navigation.ChirootNavHost
import id.chiroot.android.core.navigation.TopLevelDestinations
import id.chiroot.android.core.navigation.rememberChirootWindowSizeClass
import id.chiroot.android.core.navigation.selectedTopLevelRoute
import id.chiroot.android.di.AppGraph

/**
 * Adaptive app shell.
 *
 * Phone: bottom navigation bar with the five primary destinations
 * (Home, Discover, Search, Library, Settings) + persistent mini-player.
 * Tablet (expanded width): navigation rail + mini-player above content.
 */
@Composable
fun ChirootScaffold(
    graph: AppGraph,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val windowSizeClass = rememberChirootWindowSizeClass()
    val isTablet = windowSizeClass.isTablet

    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedRoute = selectedTopLevelRoute(backStackEntry?.destination?.route)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!isTablet) {
                Column {
                    MiniPlayer()
                    ChirootNavigationBar(
                        selectedRoute = selectedRoute,
                        onDestinationSelected = { route ->
                            navController.navigateToTopLevel(route)
                        },
                    )
                }
            }
        },
    ) { paddingValues ->
        if (isTablet) {
            Row(modifier = Modifier.padding(paddingValues)) {
                ChirootNavigationRail(
                    selectedRoute = selectedRoute,
                    onDestinationSelected = { route ->
                        navController.navigateToTopLevel(route)
                    },
                )
                Column(modifier = Modifier.weight(1f)) {
                    ChirootNavHost(
                        navController = navController,
                        graph = graph,
                        modifier = Modifier.weight(1f),
                    )
                    MiniPlayer()
                }
            }
        } else {
            ChirootNavHost(
                navController = navController,
                graph = graph,
                modifier = Modifier.padding(paddingValues),
            )
        }
    }
}

private fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun ChirootNavigationBar(
    selectedRoute: String,
    onDestinationSelected: (String) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        TopLevelDestinations.forEach { destination ->
            val selected = destination.route == selectedRoute
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationSelected(destination.route) },
                modifier = Modifier.testTag("nav_${destination.route}"),
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.icon,
                        contentDescription = destination.label,
                    )
                },
                label = { Text(text = destination.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun ChirootNavigationRail(
    selectedRoute: String,
    onDestinationSelected: (String) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        TopLevelDestinations.forEach { destination ->
            val selected = destination.route == selectedRoute
            NavigationRailItem(
                selected = selected,
                onClick = { onDestinationSelected(destination.route) },
                modifier = Modifier.testTag("nav_${destination.route}"),
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.icon,
                        contentDescription = destination.label,
                    )
                },
                label = { Text(text = destination.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
