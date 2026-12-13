package id.chiroot.android.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.core.model.AdminAccessState
import id.chiroot.android.ui.components.ChirootLogoMark
import id.chiroot.android.ui.components.SectionCard

/**
 * Settings tab D: Tentang.
 *
 * About + credits. The Admin Studio entry is rendered ONLY when admin
 * privileges have been verified from a trusted source
 * ([AdminAccessState.VerifiedAdmin]); it stays hidden for
 * unauthenticated / non-admin / unknown states.
 */
@Composable
fun AboutTab(
    adminAccess: AdminAccessState,
    onOpenCatalogStudio: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(ChirootDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing),
    ) {
        SectionCard(
            title = "About Chiroot",
            icon = Icons.Filled.Info,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    ChirootLogoMark(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Chiroot", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "v1.0.0 (Android)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            CreditRow(label = "Developer", value = "Arlando D.A")
            CreditRow(label = "Website Designer", value = "Mancaw | Figma")
            CreditRow(label = "Illustrator", value = "Nuclear | Open Source Audio Player")
            CreditRow(label = "Special Thanks", value = "ChirootDevTeam")
        }

        if (adminAccess == AdminAccessState.VerifiedAdmin) {
            SectionCard(
                title = "Admin Studio",
                icon = Icons.Filled.AdminPanelSettings,
            ) {
                Text(
                    text = "Admin Studio and the full Admin Panel remain website-only. " +
                        "These entries open the existing website destination.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onOpenCatalogStudio,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text(text = "Open Catalog Studio")
                    }
                    OutlinedButton(
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = "Full Admin Panel")
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}
