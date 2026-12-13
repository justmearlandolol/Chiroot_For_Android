package id.chiroot.android.core.session

import id.chiroot.android.core.model.AdminAccessState
import id.chiroot.android.core.model.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Source of truth for authentication state.
 *
 * Production implementation ([SignedOutSessionRepository]) reports signed-out
 * until a real authentication flow exists. Debug builds wire a preview
 * implementation from the debug source set instead (see
 * `app/src/debug/.../PreviewRepositories.kt`).
 */
interface SessionRepository {
    val sessionState: StateFlow<SessionState>
}

class SignedOutSessionRepository : SessionRepository {
    override val sessionState: StateFlow<SessionState> =
        MutableStateFlow(SessionState.SignedOut)
}

/**
 * Source of truth for admin privilege verification.
 *
 * The Admin Studio entry must only appear for [AdminAccessState.VerifiedAdmin],
 * verified from a trusted backend source. Production reports
 * [AdminAccessState.Unknown] so the entry stays hidden.
 */
interface AdminAccessRepository {
    val adminAccess: StateFlow<AdminAccessState>
}

class UnknownAdminAccessRepository : AdminAccessRepository {
    override val adminAccess: StateFlow<AdminAccessState> =
        MutableStateFlow(AdminAccessState.Unknown)
}
