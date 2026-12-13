package com.chiroot.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.ui.theme.ChirootColors

/**
 * Cover artwork placeholder.
 *
 * `Chiroot-Reports.zip` (covers/ + PNG references) was missing from the uploads, so
 * the app ships NO fake album artwork. Instead each item gets a deterministic
 * black-and-gold tonal tile derived from its id, which reads as an intentional
 * "vinyl sleeve" while real artwork is wired through
 * [com.chiroot.android.data.model.Track.coverUrl] in a later data pass.
 */
@Composable
fun CoverArt(
    seed: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val hash = seed.fold(31) { acc, c -> acc * 31 + c.code }
    val shift = (hash and 0xFF) / 255f
    val start = lerp(ChirootColors.SurfaceHigh, ChirootColors.GoldDeep, 0.22f + shift * 0.42f)
    val end = lerp(ChirootColors.Black, ChirootColors.SurfaceElevated, 0.30f + shift * 0.35f)
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(start, end)))
            .border(1.dp, Color.White.copy(alpha = 0.05f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = seed.take(1).uppercase(),
            color = ChirootColors.WarmWhite.copy(alpha = 0.5f),
            fontSize = 26.sp,
            style = MaterialTheme.typography.displaySmall
        )
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * f,
        green = a.green + (b.green - a.green) * f,
        blue = a.blue + (b.blue - a.blue) * f,
        alpha = a.alpha + (b.alpha - a.alpha) * f
    )
}

@Composable
fun MediaCard(
    title: String,
    subtitle: String?,
    seed: String,
    modifier: Modifier = Modifier,
    width: Dp = 150.dp,
    onClick: () -> Unit = {}
) {
    Column(
        modifier
            .width(width)
            .clickable(onClick = onClick)
            .semantics { contentDescription = listOfNotNull(title, subtitle).joinToString(", ") }
    ) {
        CoverArt(
            seed = seed,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TrackRow(
    title: String,
    artistName: String,
    seed: String,
    modifier: Modifier = Modifier,
    index: Int? = null,
    trailing: String? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = buildString {
                    if (index != null) append("$index. ")
                    append(title)
                    append(", oleh $artistName")
                    if (trailing != null) append(", $trailing")
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (index != null) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = ChirootColors.TextTertiary,
                modifier = Modifier.width(22.dp)
            )
        }
        CoverArt(
            seed = seed,
            modifier = Modifier.size(48.dp),
            cornerRadius = 8.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = artistName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailing.isNullOrBlank()) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = trailing,
                style = MaterialTheme.typography.bodySmall,
                color = ChirootColors.TextTertiary
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (action != null && onAction != null) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelLarge,
                color = ChirootColors.Gold,
                modifier = Modifier
                    .clickable(onClick = onAction)
                    .padding(4.dp)
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GoldStar(size = 26.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            GoldButton(label = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tidak bisa memuat",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        GoldButton(label = "Coba lagi", onClick = onRetry)
    }
}

@Composable
fun GoldButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ChirootColors.Gold)
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = ChirootColors.OnGold
        )
    }
}

/** Chiroot's four-point "vinyl sparkle" star, drawn as a path (no icon dependency). */
@Composable
fun GoldStar(
    size: Dp,
    modifier: Modifier = Modifier,
    color: Color = ChirootColors.Gold
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(
            color = color.copy(alpha = 0.14f),
            radius = w * 0.62f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            quadraticBezierTo(w * 0.57f, h * 0.43f, w, h / 2f)
            quadraticBezierTo(w * 0.57f, h * 0.57f, w / 2f, h)
            quadraticBezierTo(w * 0.43f, h * 0.57f, 0f, h / 2f)
            quadraticBezierTo(w * 0.43f, h * 0.43f, w / 2f, 0f)
            close()
        }
        drawPath(path, color)
    }
}
