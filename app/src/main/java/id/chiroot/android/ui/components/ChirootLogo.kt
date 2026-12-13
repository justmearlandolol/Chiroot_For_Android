package id.chiroot.android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import id.chiroot.android.R

/**
 * Chiroot logo (starburst mascot on lime). The artwork already includes its
 * rounded corners, so it is displayed as-is. Used for the launcher-style
 * About card and avatar placeholders.
 */
@Composable
fun ChirootLogoMark(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.chiroot_logo),
        contentDescription = "Chiroot logo",
        modifier = modifier,
        contentScale = ContentScale.FillBounds,
    )
}
