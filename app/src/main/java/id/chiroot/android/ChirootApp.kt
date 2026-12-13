package id.chiroot.android

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.chiroot.android.di.AppGraph
import id.chiroot.android.ui.components.ChirootScaffold

/**
 * Root composable. Kept separate from MainActivity so UI tests can launch the
 * full app shell without an Activity.
 */
@Composable
fun ChirootApp(
    graph: AppGraph,
    modifier: Modifier = Modifier,
) {
    ChirootScaffold(graph = graph, modifier = modifier)
}
