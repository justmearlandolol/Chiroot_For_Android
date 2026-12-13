package com.chiroot.android.data.repository

/**
 * Single, swappable repository instance.
 *
 * Kept deliberately tiny: no DI framework in a refinement task. Replace [current]
 * with the Supabase-backed implementation once the backend contract is approved.
 */
object RepositoryProvider {
    @Volatile
    var current: ChirootRepository = DemoChirootRepository()

    /** True while the demo repository serves content; the UI surfaces a "Mode demo" chip. */
    val isDemo: Boolean get() = current is DemoChirootRepository
}
