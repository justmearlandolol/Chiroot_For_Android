package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.GoldButton
import com.chiroot.android.ui.components.GoldStar
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.SkeletonBlock
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.theme.ChirootColors

/**
 * Skeleton for the recap surface. Mirrors the real slide rhythm: progress rail,
 * eyebrow, display headline, pill, then five ranked rows. Never a spinner.
 */
@Composable
fun RecapSkeleton(
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        Box(Modifier.fillMaxSize()) {
        SkeletonScreen(
            modifier = modifier
                .fillMaxSize()
                .background(ChirootColors.Black),
            contentDescription = "Memuat recap tahunan"
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(insets)
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row {
                    repeat(9) {
                        SkeletonBlock(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .padding(horizontal = 2.dp),
                            RoundedCornerShape(2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(46.dp))
                SkeletonBlock(
                    Modifier
                        .width(150.dp)
                        .height(12.dp),
                    RoundedCornerShape(4.dp)
                )
                Spacer(Modifier.height(20.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.62f)
                        .height(54.dp),
                    RoundedCornerShape(10.dp)
                )
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.46f)
                        .height(54.dp),
                    RoundedCornerShape(10.dp)
                )
                Spacer(Modifier.height(16.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.82f)
                        .height(14.dp),
                    RoundedCornerShape(4.dp)
                )
                Spacer(Modifier.height(18.dp))
                SkeletonBlock(
                    Modifier
                        .width(240.dp)
                        .height(34.dp),
                    RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(44.dp))
                repeat(5) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SkeletonBlock(Modifier.size(42.dp), RoundedCornerShape(8.dp))
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            SkeletonBlock(
                                Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(14.dp),
                                RoundedCornerShape(4.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            SkeletonBlock(
                                Modifier
                                    .fillMaxWidth(0.4f)
                                    .height(11.dp),
                                RoundedCornerShape(4.dp)
                            )
                        }
                        SkeletonBlock(
                            Modifier
                                .width(40.dp)
                                .height(13.dp),
                            RoundedCornerShape(4.dp)
                        )
                    }
                    Spacer(Modifier.height(17.dp))
                }
            }
        }
            Box(
                Modifier
                    .padding(insets)
                    .padding(10.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ChirootColors.SurfaceElevated)
                    .clickable(onClick = onExit)
                    .semantics { contentDescription = "Tutup recap" },
                contentAlignment = Alignment.Center
            ) {
                GoldStar(size = 16.dp, color = ChirootColors.WarmWhite)
            }
        }
    }
}

@Composable
fun RecapEmpty(
    year: Int,
    reason: String,
    onExit: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    RecapMessage(
        modifier = modifier,
        onExit = onExit,
        title = "Recap $year belum siap",
        message = reason,
        actionLabel = "Coba lagi",
        onAction = onRetry
    )
}

@Composable
fun RecapError(
    message: String,
    onExit: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    RecapMessage(
        modifier = modifier,
        onExit = onExit,
        title = "Tidak bisa memuat recap",
        message = message,
        actionLabel = "Coba lagi",
        onAction = onRetry
    )
}

@Composable
private fun RecapMessage(
    onExit: () -> Unit,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Box(
        modifier
            .fillMaxSize()
            .background(ChirootColors.Black)
            .padding(insets)
    ) {
        Box(
            Modifier
                .padding(10.dp)
                .size(38.dp)
                .clip(CircleShape)
                .background(ChirootColors.SurfaceElevated)
                .clickable(onClick = onExit)
                .semantics { contentDescription = "Tutup recap" },
            contentAlignment = Alignment.Center
        ) {
            GoldStar(size = 16.dp, color = ChirootColors.WarmWhite)
        }
        Column(
            Modifier
                .align(Alignment.Center)
                .widthIn(max = 420.dp)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(ChirootColors.Gold.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                GoldStar(size = 20.dp)
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                color = ChirootColors.WarmWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = message,
                color = ChirootColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            GoldButton(label = actionLabel, onClick = onAction)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Recap tahunan hanya terbuka 3 hari, mulai 23:56 WIB tanggal 31 Desember.",
                color = ChirootColors.TextTertiary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Dispatch by state; keeps the host dumb. */
@Composable
fun YearlyRecapScreen(
    state: YearlyRecapUiState,
    reduceMotion: Boolean,
    onExit: () -> Unit,
    onRetry: () -> Unit,
    onOpenPlayer: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    when (state) {
        YearlyRecapUiState.Loading -> RecapSkeleton(onExit = onExit, modifier = modifier)
        is YearlyRecapUiState.Empty -> RecapEmpty(
            year = state.year,
            reason = state.reason,
            onExit = onExit,
            onRetry = onRetry,
            modifier = modifier
        )
        is YearlyRecapUiState.Failed -> RecapError(
            message = state.message,
            onExit = onExit,
            onRetry = onRetry,
            modifier = modifier
        )
        is YearlyRecapUiState.Ready -> YearlyRecapPlayer(
            recap = state.recap,
            reduceMotion = reduceMotion,
            onExit = onExit,
            onOpenPlayer = onOpenPlayer,
            modifier = modifier
        )
    }
}
