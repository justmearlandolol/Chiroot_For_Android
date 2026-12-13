package com.chiroot.android.feature.recap.yearly

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat

/**
 * Slide 8 - Month by Month (yearly-08.png).
 *
 * The only monthly view in the app: twelve bars, tallest = 100%, labels under each bar and
 * the value above it. Measured from the reference: h2 168dp, chart block 255..417dp
 * (162dp tall), footnote 513dp, 12dp gutter.
 */
@Composable
fun MonthsSlide(
    recap: YearlyRecap,
    animation: SlideAnimation,
    modifier: Modifier = Modifier
) {
    val buckets = recap.monthlyMinutes
    val max = buckets.maxOfOrNull { it.listeningMinutes }?.coerceAtLeast(1) ?: 1
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(reportBackground(Color(0xFF18B75B), Color(0xFF187D44), Color(0xFF126337)))
        )
        PixelChevron(
            colors = listOf(
                Color(0xFFE9FF4D), Color(0xFF7CFF9A), Color(0xFF00513A), Color(0xFFD5FF00)
            ),
            progress = animation.artworkProgress,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(152.dp))
            ReportLabel(
                text = "Month by Month",
                style = ReportType.H2,
                color = Color.White,
                modifier = Modifier
                    .slideIn(animation.row(0))
                    .semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            ReportLabel(
                text = "Menit dengar per bulan",
                style = ReportType.H2Sub,
                color = Color.White.copy(alpha = 0.80f),
                modifier = Modifier.slideIn(animation.row(0))
            )
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .slideIn(animation.row(1)),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                buckets.forEachIndexed { index, bucket ->
                    val fraction = bucket.listeningMinutes.toFloat() / max
                    val animated by animateFloatAsState(
                        targetValue = if (animation.reduceMotion) fraction else fraction * animation.row(1),
                        animationSpec = tween(520, easing = androidx.compose.animation.core.LinearOutSlowInEasing),
                        label = "bar-${bucket.month}"
                    )
                    MonthBar(
                        label = bucket.label,
                        minutes = bucket.listeningMinutes,
                        fraction = animated,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Total ${NumberFormat.thousands(recap.totalListeningMinutes)} menit · " +
                    "${NumberFormat.thousands(recap.totalPlays)} putaran · " +
                    "${recap.uniqueTrackCount} lagu berbeda.",
                style = ReportType.Footnote,
                color = Color.White.copy(alpha = 0.86f),
                modifier = Modifier.slideIn(animation.row(2))
            )
        }
    }
}

@Composable
private fun MonthBar(
    label: String,
    minutes: Int,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxHeight()
            .semantics {
                contentDescription = "$label, ${NumberFormat.thousands(minutes)} menit"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fixed rows for the value and the label, flexible row for the bar itself. Using
        // weights guarantees the label is never clipped, whatever the bar height is.
        Text(
            text = if (minutes > 0) NumberFormat.thousands(minutes) else "0",
            style = ReportType.BarValue,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
        Spacer(Modifier.height(5.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction.coerceIn(0.03f, 1f))
                    .clip(
                        RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp)
                    )
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.98f), Color.White.copy(alpha = 0.55f))
                        )
                    )
            )
        }
        Spacer(Modifier.height(6.dp))
        ReportLabel(
            text = label,
            style = ReportType.BarLabel.copy(fontSize = 8.6.sp, letterSpacing = 0.1.sp),
            color = Color.White.copy(alpha = 0.85f),
            align = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1
        )
    }
}

/** Width helper kept for the tablet layout: bars stay readable up to 560dp. */
internal val ChartMaxWidth = 560.dp
