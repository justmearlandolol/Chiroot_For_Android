package id.chiroot.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.cos
import kotlin.math.sin

/**
 * Chiroot starburst logo mark, drawn with Canvas (no image asset needed).
 * Used for the launcher-style About card and avatar placeholders.
 */
@Composable
fun ChirootLogoMark(
    modifier: Modifier = Modifier,
    color: Color,
) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Chiroot logo"
        },
    ) {
        val center = size.minDimension / 2f
        val outerRadius = size.minDimension / 2f
        val innerRadius = outerRadius * 0.38f
        val points = 8
        val star = Path().apply {
            for (i in 0 until points * 2) {
                val radius = if (i % 2 == 0) outerRadius else innerRadius
                val angle = (Math.PI / points * i - Math.PI / 2).toFloat()
                val x = center + radius * cos(angle)
                val y = center + radius * sin(angle)
                if (i == 0) {
                    moveTo(x, y)
                } else {
                    lineTo(x, y)
                }
            }
            close()
        }
        drawPath(star, color)
    }
}
