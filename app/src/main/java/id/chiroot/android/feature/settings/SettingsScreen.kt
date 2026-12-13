package id.chiroot.android.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.di.AppGraph
import id.chiroot.android.ui.components.PlaceholderDialog
import kotlinx.coroutines.launch

/** The four top-level Settings sections, mirroring the Chiroot website. */
private enum class SettingsTab(val label: String) {
    Account("Akun"),
    Personalization("Personalization"),
    DataBackup("Data & Backup"),
    About("Tentang"),
}

/** Dialogs shown by Settings. Every action behind them is a placeholder. */
private sealed interface SettingsDialog {
    data object EditBanner : SettingsDialog
    data object EditProfile : SettingsDialog
    data object SwitchAccount : SettingsDialog
    data object LogoutConfirm : SettingsDialog
    data object OpenCamera : SettingsDialog
    data object ChooseQrImage : SettingsDialog
    data object ExportConfirm : SettingsDialog
    data object ImportConfirm : SettingsDialog
    data object ResetConfirm : SettingsDialog
    data object CatalogStudio : SettingsDialog
    data object AdminPanel : SettingsDialog
}

private const val PLACEHOLDER_SUFFIX = " This is a placeholder in the foundation build; nothing was changed."

@Composable
fun SettingsScreen(
    graph: AppGraph,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(graph)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(
                    start = ChirootDimens.ScreenPadding,
                    end = ChirootDimens.ScreenPadding,
                    top = ChirootDimens.ScreenPadding,
                    bottom = 8.dp,
                ),
            )
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                SettingsTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(text = tab.label) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            when (SettingsTab.entries[selectedTabIndex]) {
                SettingsTab.Account -> AccountTab(
                    sessionState = uiState.sessionState,
                    onEditBanner = { dialog = SettingsDialog.EditBanner },
                    onEditProfile = { dialog = SettingsDialog.EditProfile },
                    onSwitchAccount = { dialog = SettingsDialog.SwitchAccount },
                    onLogout = { dialog = SettingsDialog.LogoutConfirm },
                    onOpenCamera = { dialog = SettingsDialog.OpenCamera },
                    onChooseQrImage = { dialog = SettingsDialog.ChooseQrImage },
                )
                SettingsTab.Personalization -> PersonalizationTab(
                    preferences = uiState.preferences,
                    onThemeModeChange = viewModel::onThemeModeChange,
                    onPlayerModeChange = viewModel::onPlayerModeChange,
                    onCoverArtInPlayerChange = viewModel::onCoverArtInPlayerChange,
                    onAutoPlayChange = viewModel::onAutoPlayChange,
                    onDisablePreloaderChange = viewModel::onDisablePreloaderChange,
                )
                SettingsTab.DataBackup -> DataBackupTab(
                    onExportZip = { dialog = SettingsDialog.ExportConfirm },
                    onImportZip = { dialog = SettingsDialog.ImportConfirm },
                    onResetCrate = { dialog = SettingsDialog.ResetConfirm },
                )
                SettingsTab.About -> AboutTab(
                    adminAccess = uiState.adminAccess,
                    onOpenCatalogStudio = { dialog = SettingsDialog.CatalogStudio },
                    onOpenAdminPanel = { dialog = SettingsDialog.AdminPanel },
                )
            }
        }
    }

    when (val currentDialog = dialog) {
        null -> Unit
        SettingsDialog.EditBanner -> PlaceholderDialog(
            title = "Edit Banner",
            message = "Banner editing is not available yet.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.EditProfile -> PlaceholderDialog(
            title = "Edit Profile",
            message = "Profile editing is not available yet.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.SwitchAccount -> PlaceholderDialog(
            title = "Switch Account",
            message = "Account switching is not available yet.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.LogoutConfirm -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(text = "Log out?") },
            text = {
                Text(
                    text = "You are about to log out of Chiroot on this device. " +
                        "This is a placeholder: confirming will not sign you out.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialog = null
                        showMessage("Log out is not wired up yet.$PLACEHOLDER_SUFFIX")
                    },
                ) {
                    Text(
                        text = "Log out",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(text = "Cancel")
                }
            },
        )
        SettingsDialog.OpenCamera -> PlaceholderDialog(
            title = "Open Camera",
            message = "QR device sign-in is not implemented yet. No camera permission " +
                "was requested and no login was performed.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.ChooseQrImage -> PlaceholderDialog(
            title = "Choose QR Image",
            message = "QR device sign-in is not implemented yet. No image was picked " +
                "and no login was performed.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.ExportConfirm -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(text = "Export collection?") },
            text = {
                Text(
                    text = "This would save all crate songs into a single ZIP file. " +
                        "Export is not implemented yet, so no file will be created.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialog = null
                        showMessage("Export is not wired up yet.$PLACEHOLDER_SUFFIX")
                    },
                ) {
                    Text(text = "Export ZIP")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(text = "Cancel")
                }
            },
        )
        SettingsDialog.ImportConfirm -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(text = "Import collection?") },
            text = {
                Text(
                    text = "This would restore songs from a ZIP backup file. " +
                        "Import is not implemented yet, so no file will be read.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialog = null
                        showMessage("Import is not wired up yet.$PLACEHOLDER_SUFFIX")
                    },
                ) {
                    Text(text = "Import ZIP")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(text = "Cancel")
                }
            },
        )
        SettingsDialog.ResetConfirm -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = {
                Text(
                    text = "Reset entire crate?",
                    color = MaterialTheme.colorScheme.error,
                )
            },
            text = {
                Text(
                    text = "This would permanently delete every song from this account's " +
                        "crate. Export a backup first. This is a placeholder: confirming " +
                        "will not delete anything.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialog = null
                        showMessage("Reset is not wired up yet.$PLACEHOLDER_SUFFIX")
                    },
                ) {
                    Text(
                        text = "Reset Entire Crate",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(text = "Cancel")
                }
            },
        )
        SettingsDialog.CatalogStudio -> PlaceholderDialog(
            title = "Admin Studio",
            message = "Admin Studio is website-only. This entry would open the existing " +
                "website destination once a verified route is supplied.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
        SettingsDialog.AdminPanel -> PlaceholderDialog(
            title = "Full Admin Panel",
            message = "The full Admin Panel is website-only. This entry would open the " +
                "existing website destination once a verified route is supplied.$PLACEHOLDER_SUFFIX",
            onDismiss = { dialog = null },
        )
    }
}
