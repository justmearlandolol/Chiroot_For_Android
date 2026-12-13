package id.chiroot.android.di

import android.content.Context
import id.chiroot.android.core.session.AdminAccessRepository
import id.chiroot.android.core.session.SessionRepository
import id.chiroot.android.core.session.SignedOutSessionRepository
import id.chiroot.android.core.session.UnknownAdminAccessRepository
import id.chiroot.android.core.settings.DataStoreSettingsRepository
import id.chiroot.android.core.settings.SettingsRepository

/**
 * Manual dependency graph (no DI framework in this phase).
 *
 * PRODUCTION graph: signed-out session, unknown admin access. No demo identity
 * or demo privileges are wired here. Debug builds use the debug source set's
 * AppGraph instead, which wires clearly-marked preview repositories.
 */
class AppGraph(context: Context) {

    val settingsRepository: SettingsRepository =
        DataStoreSettingsRepository.create(context)

    val sessionRepository: SessionRepository = SignedOutSessionRepository()

    val adminAccessRepository: AdminAccessRepository = UnknownAdminAccessRepository()
}
