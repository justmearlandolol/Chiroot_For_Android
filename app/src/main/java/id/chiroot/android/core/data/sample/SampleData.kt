package id.chiroot.android.core.data.sample

import id.chiroot.android.core.model.Playlist
import id.chiroot.android.core.model.Track

/**
 * PREVIEW / SAMPLE DATA ONLY.
 *
 * Everything in this file is fake scaffold content used to demonstrate layouts.
 * It is not production data, is not synced with Supabase, and must never be
 * treated as a user's real collection. Replace with repository-backed data in
 * a later phase.
 */
object SampleData {

    val tracks: List<Track> = listOf(
        Track(id = "t1", title = "Harvey", artist = "Her's", album = "1924", durationSeconds = 214),
        Track(id = "t2", title = "Midnight Crate", artist = "Sample Artist", album = "After Hours", durationSeconds = 187),
        Track(id = "t3", title = "Golden Hour", artist = "Sample Artist", album = "Sunroom", durationSeconds = 203),
        Track(id = "t4", title = "Static Bloom", artist = "Sample Artist", album = "Noise Garden", durationSeconds = 176),
        Track(id = "t5", title = "Paper Planes", artist = "Sample Artist", album = "Folded Letters", durationSeconds = 198),
        Track(id = "t6", title = "Neon Rain", artist = "Sample Artist", album = "City Lights", durationSeconds = 221),
        Track(id = "t7", title = "Slow Parade", artist = "Sample Artist", album = "Sunday", durationSeconds = 245),
        Track(id = "t8", title = "Copper Sky", artist = "Sample Artist", album = "Dusk", durationSeconds = 192),
        Track(id = "t9", title = "Velvet Static", artist = "Sample Artist", album = "After Hours", durationSeconds = 209),
    )

    val playlists: List<Playlist> = listOf(
        Playlist(
            id = "p1",
            title = "Late Night Crate",
            description = "Slow songs for after midnight.",
            category = "Chill",
            trackIds = listOf("t1", "t2", "t9", "t7"),
            coverSeed = 0,
        ),
        Playlist(
            id = "p2",
            title = "Golden Hour Mix",
            description = "Warm tracks for the last light of the day.",
            category = "Mix",
            trackIds = listOf("t3", "t8", "t5"),
            coverSeed = 1,
        ),
        Playlist(
            id = "p3",
            title = "Focus & Static",
            description = "Steady pulse for deep work sessions.",
            category = "Focus",
            trackIds = listOf("t4", "t6", "t2"),
            coverSeed = 2,
        ),
        Playlist(
            id = "p4",
            title = "Sunday Slowdown",
            description = "Easy listening, no rush.",
            category = "Chill",
            trackIds = listOf("t7", "t1", "t5", "t3"),
            coverSeed = 3,
        ),
    )

    /** Track shown in the persistent mini-player placeholder. */
    val miniPlayerTrack: Track = tracks.first { it.id == "t1" }

    val categories: List<String> = listOf("All", "Mix", "Focus", "Chill")

    fun playlistById(playlistId: String): Playlist? =
        playlists.firstOrNull { it.id == playlistId }

    fun trackById(trackId: String): Track? =
        tracks.firstOrNull { it.id == trackId }

    fun tracksFor(playlist: Playlist): List<Track> =
        playlist.trackIds.mapNotNull { trackById(it) }

    fun searchTracks(query: String): List<Track> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        return tracks.filter { track ->
            track.title.lowercase().contains(normalized) ||
                track.artist.lowercase().contains(normalized) ||
                track.album.lowercase().contains(normalized)
        }
    }

    fun searchPlaylists(query: String): List<Playlist> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        return playlists.filter { playlist ->
            playlist.title.lowercase().contains(normalized) ||
                playlist.description.lowercase().contains(normalized) ||
                playlist.category.lowercase().contains(normalized)
        }
    }

    fun formatDuration(durationSeconds: Int): String {
        val minutes = durationSeconds / 60
        val seconds = durationSeconds % 60
        return "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}
