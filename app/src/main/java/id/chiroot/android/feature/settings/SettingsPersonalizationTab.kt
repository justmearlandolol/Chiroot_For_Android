package id.chiroot.android.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.designsystem.ChirootColors
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.core.model.PlayerMode
import id.chiroot.android.core.model.ThemeMode
import id.chiroot.android.core.model.UserPreferences
import id.chiroot.android.ui.components.PreferenceSwitchRow
import id.chiroot.android.ui.components.SectionCard

/**
 * Settings tab B: Personalization.
 *
 * Theme + playback preferences are real local preferences (DataStore).
 * They only affect local UI presentation in this phase.
 */
@Composable
fun PersonalizationTab(
    preferences: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPlayerModeChange: (PlayerMode) -> Unit,
    onCoverArtInPlayerChange: (Boolean) -> Unit,
    onAutoPlayChange: (Boolean) -> Unit,
    onDisablePreloaderChange: (Boolean) -> Unit,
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
            title = "Background & Appearance",
            icon = Icons.Filled.Palette,
        ) {
            Text(
                text = "Choose Chiroot's theme or follow your device setting.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ThemeOption(
                    label = "Dark",
                    icon = Icons.Filled.DarkMode,
                    previewColor = ChirootColors.BackgroundDark,
                    selected = preferences.themeMode == ThemeMode.Dark,
                    onSelect = { onThemeModeChange(ThemeMode.Dark) },
                    modifier = Modifier.weight(1f),
                )
                ThemeOption(
                    mode = ThemeMode.Light,
                    label = "Light",
                    icon = Icons.Filled.LightMode,
                    previewColor = ChirootColors.BackgroundLight,
                    selected = preferences.themeMode == ThemeMode.Light,
                    onSelect = { onThemeModeChange(ThemeMode.Light) },
                    modifier = Modifier.weight(1f),
                )
                ThemeOption(
                    mode = ThemeMode.System,
                    label = "System",
                    icon = Icons.Filled.SettingsBrightness,
                    previewColor = ChirootColors.SurfaceContainerHighestDark,
                    selected = preferences.themeMode == ThemeMode.System,
                    onSelect = { onThemeModeChange(ThemeMode.System) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        SectionCard(
            title = "Playback",
            icon = Icons.Filled.MusicNote,
        ) {
            Text(
                text = "Player Mode",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = preferences.playback.playerMode == PlayerMode.Gramophone,
                    onClick = { onPlayerModeChange(PlayerMode.Gramophone) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text(text = "Gramophone")
                }
                SegmentedButton(
                    selected = preferences.playback.playerMode == PlayerMode.CoverArt,
                    onClick = { onPlayerModeChange(PlayerMode.CoverArt) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text(text = "Cover Art")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            PreferenceSwitchRow(
                title = "Cover Art in Player",
                description = "Show album artwork in the player view.",
                checked = preferences.playback.coverArtInPlayer,
                onCheckedChange = onCoverArtInPlayerChange,
            )
            PreferenceSwitchRow(
                title = "Auto Play",
                description = "Play the next song automatically.",
                checked = preferences.playback.autoPlay,
                onCheckedChange = onAutoPlayChange,
            )
        }

        SectionCard(
            title = "Disable Preloader",
            icon = Icons.Filled.Bolt,
        ) {
            PreferenceSwitchRow(
                title = "Disable Preloader",
                description = "Skip the optional intro animation so Chiroot opens faster.",
                checked = preferences.playback.disablePreloader,
                onCheckedChange = onDisablePreloaderChange,
            )
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    icon: ImageVector,
    previewColor: Color,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(previewColor)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}
