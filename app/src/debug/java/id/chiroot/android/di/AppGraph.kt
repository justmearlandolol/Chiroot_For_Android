package id.chiroot.android.di

import android.content.Context
import id.chiroot.android.core.session.AdminAccessRepository
import id.chiroot.android.core.session.PreviewAdminAccessRepository
import id.chiroot.android.core.session.PreviewSessionRepository
import id.chiroot.android.core.session.SessionRepository
import id.chiroot.android.core.settings.DataStoreSettingsRepository
import id.chiroot.android.core.settings.SettingsRepository

/**
 * DEBUG-ONLY dependency graph (debug source set).
 *
 * Wires preview repositories so developers can see the signed-in Settings
 * layout and the Admin Studio entry while building the UI. This class lives in
 * the debug source set and is NEVER included in release builds (release uses
 * the release source set's AppGraph instead).
 *
 * WARNING: the preview admin state below exists only to demonstrate layout.
 * Production must verify admin privileges from a trusted backend source and
 * must never ship hardcoded demo privileges.
 */
class AppGraph(context: Context) {

    val settingsRepository: SettingsRepository =
        DataStoreSettingsRepository.create(context)

    val sessionRepository: SessionRepository = PreviewSessionRepository()

    val adminAccessRepository: AdminAccessRepository = PreviewAdminAccessRepository()
}
