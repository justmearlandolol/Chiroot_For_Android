package id.chiroot.android.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Database
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.ui.components.SectionCard

/**
 * Settings tab C: Data & Backup.
 *
 * Export / Import / Reset are placeholder actions in this phase: they show
 * explanatory confirmation UI only. Nothing is exported, imported, or deleted.
 */
@Composable
fun DataBackupTab(
    onExportZip: () -> Unit,
    onImportZip: () -> Unit,
    onResetCrate: () -> Unit,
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
            title = "Collection Backup",
            icon = Icons.Filled.Database,
        ) {
            Text(
                text = "Export collection",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Save all crate songs into a single ZIP file.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onExportZip,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Export ZIP")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Import collection",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pulihkan lagu dari file ZIP backup.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onImportZip,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.FileUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Import ZIP")
            }
        }

        SectionCard(
            title = "Danger Zone",
            icon = Icons.Filled.Warning,
            titleColor = MaterialTheme.colorScheme.error,
            borderColor = MaterialTheme.colorScheme.error,
        ) {
            Text(
                text = "Permanently delete every song from this account's crate. " +
                    "Export a backup first.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onResetCrate,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text = "Reset Entire Crate")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Placeholder only: this action never deletes data in this build. " +
                    "Any future implementation must require explicit confirmation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
