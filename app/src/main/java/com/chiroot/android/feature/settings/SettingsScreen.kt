package com.chiroot.android.feature.settings

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiroot.android.data.model.fold
import com.chiroot.android.data.model.UserProfile
import com.chiroot.android.data.repository.RepositoryProvider
import com.chiroot.android.feature.recap.yearly.RecapEntryCard
import com.chiroot.android.ui.LoadableViewModel
import com.chiroot.android.ui.components.ChirootSkeletonTheme
import com.chiroot.android.ui.components.CoverArt
import com.chiroot.android.ui.components.ErrorState
import com.chiroot.android.ui.components.LocalReduceMotion
import com.chiroot.android.ui.components.SkeletonCircle
import com.chiroot.android.ui.components.SkeletonBlock
import com.chiroot.android.ui.components.SkeletonScreen
import com.chiroot.android.ui.theme.ChirootColors

/**
 * Settings.
 *
 * The information architecture is fixed to exactly four sections:
 *   1. Akun · 2. Personalization · 3. Data & Backup · 4. Tentang
 *
 * Admin Studio appears only when the profile reports a *verified* admin flag from
 * a trusted source; otherwise it is absent (not greyed out, not a placeholder).
 * Destructive actions (logout, reset crate, import/export ZIP, QR sign-in) are
 * rendered as disabled rows with an explicit reason because no production
 * implementation exists in this phase — nothing destructive is faked.
 */
@Composable
fun SettingsScreen(
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenRecapPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: SettingsViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = insets.calculateTopPadding() + 14.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "SETTINGS",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Pengaturan",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        state.fold(
            loading = { SettingsSkeleton() },
            empty = {
                SettingsBody(
                    profile = null,
                    recapYear = recapYear,
                    onOpenRecap = onOpenRecap,
                    onOpenRecapPreview = onOpenRecapPreview
                )
            },
            failure = { message -> ErrorState(message = message, onRetry = vm::retry) },
            success = { profile ->
                SettingsBody(
                    profile = profile,
                    recapYear = recapYear,
                    onOpenRecap = onOpenRecap,
                    onOpenRecapPreview = onOpenRecapPreview
                )
            }
        )
    }
}

@Composable
private fun SettingsBody(
    profile: UserProfile?,
    recapYear: Int?,
    onOpenRecap: () -> Unit,
    onOpenRecapPreview: () -> Unit
) {
    var darkTheme by rememberSaveable { mutableStateOf(true) }
    var coverArtInPlayer by rememberSaveable { mutableStateOf(true) }
    var autoPlay by rememberSaveable { mutableStateOf(true) }
    var preloader by rememberSaveable { mutableStateOf(true) }
    var playerMode by rememberSaveable { mutableStateOf("Gramophone") }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 18.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        // 1. AKUN
        item(key = "akun") {
            SettingsSection(title = "Akun") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverArt(
                        seed = profile?.avatarSeed ?: "C",
                        modifier = Modifier.size(58.dp),
                        cornerRadius = 30.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Belum masuk",
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = profile?.email ?: "Masuk untuk menyinkronkan pustaka",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                SettingsRow(label = "Edit profil", enabled = false, reason = "Belum tersedia")
                SettingsRow(label = "Ganti akun", enabled = false, reason = "Belum tersedia")
                SettingsRow(label = "Keluar", enabled = false, reason = "Belum tersedia")
                SettingsRow(
                    label = "Device Sign-In (QR)",
                    enabled = false,
                    reason = "Butuh kamera + backend"
                )
            }
        }

        // 2. PERSONALIZATION
        item(key = "personalization") {
            SettingsSection(title = "Personalization") {
                SettingsToggle(
                    label = "Tema gelap",
                    description = "Hitam-emas adalah identitas Chiroot",
                    checked = darkTheme,
                    onCheckedChange = { darkTheme = it }
                )
                SettingsRow(
                    label = "Player Mode",
                    value = playerMode,
                    onClick = {
                        playerMode = if (playerMode == "Gramophone") "Cover Art" else "Gramophone"
                    }
                )
                SettingsToggle(
                    label = "Cover art di player",
                    checked = coverArtInPlayer,
                    onCheckedChange = { coverArtInPlayer = it }
                )
                SettingsToggle(
                    label = "Auto play",
                    checked = autoPlay,
                    onCheckedChange = { autoPlay = it }
                )
                SettingsToggle(
                    label = "Preloader",
                    description = "Tampilkan skeleton saat memuat",
                    checked = preloader,
                    onCheckedChange = { preloader = it }
                )
            }
        }

        // 3. DATA & BACKUP
        item(key = "data") {
            SettingsSection(title = "Data & Backup") {
                SettingsRow(label = "Export ZIP", enabled = false, reason = "Belum tersedia")
                SettingsRow(label = "Import ZIP", enabled = false, reason = "Belum tersedia")
                if (recapYear != null) {
                    Spacer(Modifier.height(10.dp))
                    RecapEntryCard(year = recapYear, onClick = onOpenRecap, compact = true)
                }
                Spacer(Modifier.height(10.dp))
                RecapPreviewRow(onOpen = onOpenRecapPreview)
                Spacer(Modifier.height(10.dp))
                SettingsRow(
                    label = "Danger Zone · Reset Entire Crate",
                    enabled = false,
                    destructive = true,
                    reason = "Butuh konfirmasi + implementasi produksi"
                )
            }
        }

        // 4. TENTANG
        item(key = "tentang") {
            SettingsSection(title = "Tentang") {
                Text(
                    text = "Chiroot · pemutar piringan hitam digital. Dibuat untuk mendengarkan album " +
                        "seperti album, bukan seperti feed.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Build " + com.chiroot.android.BuildConfig.VERSION_NAME +
                        " · Yearly recap membuka 23:56 WIB tanggal 31 Desember selama 3 hari.",
                    color = ChirootColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(6.dp))
                // OFL 1.1 requires the copyright notice and licence to travel with the font;
                // making it reachable in-app is how that requirement is met here.
                FontLicenceRow()
            }
        }

        // Admin Studio — only when verified.
        if (profile?.showAdminStudio == true) {
            item(key = "admin") {
                SettingsSection(title = "Admin Studio") {
                    Text(
                        text = "Terverifikasi sebagai admin.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

/**
 * Expands the bundled SIL Open Font License text for Plus Jakarta Sans.
 *
 * The full licence lives in `res/raw/font_license.txt` and is bundled into the APK, so the
 * notice cannot drift from the shipped font.
 */
@Composable
private fun FontLicenceRow() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Lisensi font",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Plus Jakarta Sans · SIL Open Font License 1.1",
                    color = ChirootColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (expanded) "Tutup" else "Lihat",
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (expanded) {
            FontLicenceText()
        }
    }
}

/** Loads the licence from resources; kept separate so previews can stub it. */
@Composable
private fun FontLicenceText() {
    val context = LocalContext.current
    val text = remember {
        runCatching {
            context.resources.openRawResource(com.chiroot.android.R.raw.font_license)
                .bufferedReader()
                .use { it.readText() }
        }.getOrDefault("Lisensi font tidak dapat dimuat.")
    }
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp)
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp)
    ) {
        Text(
            text = text,
            color = ChirootColors.TextTertiary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    body: @Composable () -> Unit
) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title.uppercase(),
            color = ChirootColors.Gold,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ChirootColors.Outline, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            body()
        }
    }
}

@Composable
private fun SettingsRow(
    label: String,
    enabled: Boolean = true,
    value: String? = null,
    destructive: Boolean = false,
    reason: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled && onClick != null) { onClick?.invoke() }
            .padding(vertical = 11.dp)
            .semantics {
                contentDescription = buildString {
                    append(label)
                    if (value != null) append(", $value")
                    if (!enabled) append(", belum tersedia")
                    if (reason != null) append(", $reason")
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = when {
                    destructive -> ChirootColors.Error.copy(alpha = if (enabled) 1f else 0.55f)
                    enabled -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.bodyLarge
            )
            if (!enabled && reason != null) {
                Text(
                    text = reason,
                    color = ChirootColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        value?.let {
            Text(
                text = it,
                color = ChirootColors.Gold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge
            )
            description?.let {
                Text(
                    text = it,
                    color = ChirootColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ChirootColors.OnGold,
                checkedTrackColor = ChirootColors.Gold,
                uncheckedThumbColor = ChirootColors.TextSecondary,
                uncheckedTrackColor = ChirootColors.SurfaceHigh
            )
        )
    }
}

/**
 * Design-preview entry for the recap. Kept in Settings (not the nav bar) and
 * always labelled "Preview" because it renders sample data.
 */
@Composable
private fun RecapPreviewRow(onOpen: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ChirootColors.Gold.copy(alpha = 0.10f))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics {
                contentDescription = "Buka pratinjau desain Yearly Recap dengan data contoh"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Pratinjau desain Yearly Recap",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Memakai angka contoh, bukan statistik kamu",
                color = ChirootColors.TextTertiary,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            text = "PREVIEW",
            color = ChirootColors.Gold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun SettingsSkeleton() {
    ChirootSkeletonTheme(reduceMotion = LocalReduceMotion.current) {
        SkeletonScreen(contentDescription = "Memuat pengaturan") {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonCircle(58.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        SkeletonBlock(
                            Modifier
                                .fillMaxWidth(0.4f)
                                .height(18.dp),
                            RoundedCornerShape(5.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        SkeletonBlock(
                            Modifier
                                .fillMaxWidth(0.6f)
                                .height(12.dp),
                            RoundedCornerShape(5.dp)
                        )
                    }
                }
                Spacer(Modifier.height(26.dp))
                repeat(5) {
                    SkeletonBlock(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

class SettingsViewModel : LoadableViewModel<UserProfile>(
    emptyMessage = "Profil belum tersedia"
) {
    override suspend fun fetch(): UserProfile = RepositoryProvider.current.profile()
}
