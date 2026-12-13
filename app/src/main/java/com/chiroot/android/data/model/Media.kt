package com.chiroot.android.data.model

/** Shared media models for Home / Discover / Search / Playlist / Library. */
data class Track(
    val id: String,
    val title: String,
    val artistName: String,
    val albumName: String? = null,
    val durationMs: Long = 0L,
    val coverUrl: String? = null
) {
    val durationLabel: String
        get() {
            if (durationMs <= 0L) return "--:--"
            val totalSeconds = durationMs / 1000
            return String.format(
                java.util.Locale.US,
                "%d:%02d",
                totalSeconds / 60,
                totalSeconds % 60
            )
        }
}

data class Artist(
    val id: String,
    val name: String,
    val monthlyPlays: Int = 0,
    val imageUrl: String? = null
)

data class PlaylistSummary(
    val id: String,
    val name: String,
    val description: String? = null,
    val trackCount: Int = 0,
    val coverUrl: String? = null,
    val isPinned: Boolean = false
)

data class HomeFeed(
    val greetingName: String,
    val continueListening: List<Track> = emptyList(),
    val madeForYou: List<PlaylistSummary> = emptyList(),
    val recentlyAdded: List<Track> = emptyList(),
    val recapYear: Int? = null
)

data class DiscoverFeed(
    val hero: PlaylistSummary? = null,
    val shelves: List<Shelf> = emptyList()
)

data class Shelf(
    val id: String,
    val title: String,
    val items: List<ShelfItem>
)

data class ShelfItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val coverUrl: String? = null
)

data class PlaylistDetail(
    val id: String,
    val name: String,
    val description: String? = null,
    val ownerName: String? = null,
    val isPinned: Boolean = false,
    val tracks: List<Track> = emptyList()
) {
    val totalDurationMs: Long get() = tracks.sumOf { it.durationMs }
}

data class LibraryContent(
    val pinned: List<PlaylistSummary> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val recentlyPlayed: List<Track> = emptyList(),
    val recapYear: Int? = null
)

data class SearchResults(
    val query: String = "",
    val tracks: List<Track> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList()
) {
    val isEmpty: Boolean
        get() = tracks.isEmpty() && artists.isEmpty() && playlists.isEmpty()
}

data class UserProfile(
    val displayName: String,
    val email: String,
    val avatarSeed: String = displayName,
    val isAdmin: Boolean = false,
    val adminVerified: Boolean = false
) {
    /** Admin Studio is only exposed when the flag came from a trusted source. */
    val showAdminStudio: Boolean get() = isAdmin && adminVerified
}

/** Generic load state so every surface shares the same skeleton/empty/error behavior. */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Success<T>(val data: T, val isRefreshing: Boolean = false) : LoadState<T>
    data class Empty(val message: String) : LoadState<Nothing>
    data class Failure(val message: String) : LoadState<Nothing>
}

/**
 * Reads the payload without touching the generic type argument in an `is` check.
 *
 * Kotlin cannot write `is LoadState.Success` for a generic class, and a star
 * projection would erase the payload type, so screens go through this accessor.
 */
@Suppress("UNCHECKED_CAST")
fun <T> LoadState<T>.dataOrNull(): T? = (this as? LoadState.Success<T>)?.data

/** True only while a refresh keeps previously loaded content on screen. */
fun LoadState<*>.isRefreshingNow(): Boolean = (this as? LoadState.Success<*>)?.isRefreshing == true

/**
 * Exhaustive render dispatch.
 *
 * Kotlin cannot `is`-check a generic `Success`, so every screen folds the state
 * through this helper instead of casting.
 */
inline fun <T, R> LoadState<T>.fold(
    loading: () -> R,
    empty: (String) -> R,
    failure: (String) -> R,
    success: (T) -> R
): R = when (this) {
    is LoadState.Loading -> loading()
    is LoadState.Empty -> empty(message)
    is LoadState.Failure -> failure(message)
    is LoadState.Success -> success(data)
}

/** Playback snapshot. The mini-player only renders when [isActive]. */
data class PlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val trackId: String? = null,
    val title: String? = null,
    val artistName: String? = null,
    val progress: Float = 0f
) {
    companion object {
        val Idle = PlaybackState()
    }
}
