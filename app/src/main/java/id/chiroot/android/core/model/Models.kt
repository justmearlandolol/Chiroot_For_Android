package id.chiroot.android.core.model

/**
 * Core domain models for the Chiroot Android foundation scaffold.
 *
 * These are plain data holders. They intentionally do NOT talk to Supabase or any
 * backend in this phase; sample/preview content lives in
 * [id.chiroot.android.core.data.sample.SampleData] and is clearly marked as such.
 */

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    /** True for scaffold sample data. Never true for production content. */
    val isSample: Boolean = true,
)

data class Playlist(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val trackIds: List<String>,
    /** Deterministic index into the cover placeholder palette. */
    val coverSeed: Int,
    val isSample: Boolean = true,
)

data class UserProfile(
    val displayName: String,
    val email: String,
    val bio: String,
    /** True only for debug-preview sample profiles. Never ship demo identity in release. */
    val isSample: Boolean,
)

/** Theme choice stored locally on the device (DataStore). Dark is the design target. */
enum class ThemeMode {
    Dark,
    Light,
    System,
}

/** Player presentation mode. Local preference only in this phase. */
enum class PlayerMode {
    Gramophone,
    CoverArt,
}

data class PlaybackPreferences(
    val playerMode: PlayerMode = PlayerMode.CoverArt,
    val coverArtInPlayer: Boolean = true,
    val autoPlay: Boolean = true,
    val disablePreloader: Boolean = false,
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.Dark,
    val playback: PlaybackPreferences = PlaybackPreferences(),
)

/**
 * Authentication state as observed by the UI.
 *
 * Production builds only ever produce [SignedOut] until a real, trusted
 * authentication implementation exists. Debug builds may produce [SignedIn]
 * with a sample profile (see debug source set).
 */
sealed interface SessionState {
    data object SignedOut : SessionState

    data class SignedIn(val profile: UserProfile) : SessionState
}

/**
 * Admin privilege state as observed by the UI.
 *
 * The Admin Studio entry is shown ONLY for [VerifiedAdmin]. Production builds
 * report [Unknown] (entry hidden) until privileges can be verified from a
 * trusted backend source. Never trust a client-side role flag alone.
 */
sealed interface AdminAccessState {
    data object Unknown : AdminAccessState

    data object NotAdmin : AdminAccessState

    data object VerifiedAdmin : AdminAccessState
}
