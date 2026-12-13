package com.chiroot.android.feature.recap.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiroot.android.ui.components.GoldStar
import com.chiroot.android.ui.theme.ChirootColors
import com.chiroot.android.ui.theme.RecapPalette

/**
 * Discoverable recap entry.
 *
 * Product rule: no sixth bottom-nav destination. The card appears inside Home,
 * Library, and Settings only while the 3-day window is open, and states the rule
 * in plain language so users know why it disappeared later.
 */
@Composable
fun RecapEntryCard(
    year: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2A1020), Color(0xFF0A0A0C))
                )
            )
            .border(1.dp, ChirootColors.Gold.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (compact) 13.dp else 17.dp)
            .semantics {
                contentDescription = "Buka Yearly Recap $year. Tersedia 3 hari mulai 23:56 WIB."
            }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(if (compact) 40.dp else 50.dp)
                    .clip(CircleShape)
                    .background(RecapPalette.HeroMagenta.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                GoldStar(
                    size = if (compact) 17.dp else 21.dp,
                    color = Color.White
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "YEARLY RECAP $year",
                    color = ChirootColors.Gold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Lihat lagi setahun kamu di Chiroot",
                    color = ChirootColors.WarmWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (!compact) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "9 slide · buka 23:56 WIB, tampil 3 hari",
                        color = ChirootColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            GoldStar(size = 14.dp)
        }
    }
}
