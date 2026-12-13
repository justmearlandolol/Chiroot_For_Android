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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.chiroot.android.core.designsystem.ChirootDimens
import id.chiroot.android.core.model.SessionState
import id.chiroot.android.core.model.UserProfile
import id.chiroot.android.ui.components.ChirootLogoMark
import id.chiroot.android.ui.components.SectionCard

/**
 * Settings tab A: Akun.
 *
 * Mirrors the website Settings "Akun" tab: banner + avatar + profile actions +
 * Device Sign-In. All actions are placeholders in this phase (no auth, no
 * camera/media permissions, no fake logins).
 */
@Composable
fun AccountTab(
    sessionState: SessionState,
    onEditBanner: () -> Unit,
    onEditProfile: () -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
    onOpenCamera: () -> Unit,
    onChooseQrImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(ChirootDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing),
    ) {
        when (sessionState) {
            is SessionState.SignedIn -> SignedInAccountContent(
                profile = sessionState.profile,
                onEditBanner = onEditBanner,
                onEditProfile = onEditProfile,
                onSwitchAccount = onSwitchAccount,
                onLogout = onLogout,
            )
            SessionState.SignedOut -> SignedOutAccountContent()
        }

        DeviceSignInCard(
            onOpenCamera = onOpenCamera,
            onChooseQrImage = onChooseQrImage,
        )
    }
}

@Composable
private fun SignedInAccountContent(
    profile: UserProfile,
    onEditBanner: () -> Unit,
    onEditProfile: () -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ChirootDimens.SectionSpacing)) {
        // Banner placeholder (no real banner image in this phase).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(ChirootDimens.CardRadius))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.BottomEnd,
        ) {
            OutlinedButton(
                onClick = onEditBanner,
                modifier = Modifier.padding(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Edit Banner")
            }
        }

        // Avatar + identity.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                ChirootLogoMark(
                    modifier = Modifier.size(40.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = profile.displayName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (profile.isSample) {
                    Text(
                        text = "Sample data (debug preview)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Button(
            onClick = onEditProfile,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Edit Profile")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onSwitchAccount,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.SwitchAccount,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Switch Account")
            }
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Log Out")
            }
        }

        if (profile.bio.isNotBlank()) {
            Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SignedOutAccountContent() {
    SectionCard(
        title = "Account",
        icon = Icons.Filled.Person,
    ) {
        Text(
            text = "You're signed out.",
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sign in on another device with a QR code, or wait for the " +
                "in-app sign-in flow. Nothing here is connected to a backend yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DeviceSignInCard(
    onOpenCamera: () -> Unit,
    onChooseQrImage: () -> Unit,
) {
    SectionCard(
        title = "Device Sign-In",
        icon = Icons.Filled.QrCodeScanner,
    ) {
        Text(
            text = "Scan the QR code shown on another device's Chiroot login screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onOpenCamera,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(text = "Open Camera")
            }
            OutlinedButton(
                onClick = onChooseQrImage,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Choose QR Image")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Placeholder only: no camera or media permission is requested, " +
                "and no login is performed in this build.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
        )
    }
}
