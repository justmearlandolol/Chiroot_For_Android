package id.chiroot.android.core.session

import id.chiroot.android.core.model.AdminAccessState
import id.chiroot.android.core.model.SessionState
import id.chiroot.android.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * DEBUG PREVIEW ONLY — never included in release builds.
 *
 * Provides a fake signed-in sample profile so the Settings "Akun" layout can
 * be reviewed without a real backend. The profile is explicitly marked as
 * sample data and must never be treated as a real user identity.
 */
class PreviewSessionRepository : SessionRepository {
    override val sessionState: StateFlow<SessionState> = MutableStateFlow(
        SessionState.SignedIn(
            UserProfile(
                displayName = "Preview User",
                email = "preview@example.com",
                bio = "Sample profile shown in debug builds only.",
                isSample = true,
            ),
        ),
    )
}

/**
 * DEBUG PREVIEW ONLY — never included in release builds.
 *
 * Reports verified admin so the Admin Studio entry layout can be reviewed.
 * Production code must verify privileges from a trusted backend source.
 */
class PreviewAdminAccessRepository : AdminAccessRepository {
    override val adminAccess: StateFlow<AdminAccessState> =
        MutableStateFlow(AdminAccessState.VerifiedAdmin)
}
