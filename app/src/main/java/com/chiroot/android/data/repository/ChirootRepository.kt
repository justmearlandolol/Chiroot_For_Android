package com.chiroot.android.data.repository

import com.chiroot.android.data.model.Artist
import com.chiroot.android.data.model.DiscoverFeed
import com.chiroot.android.data.model.HomeFeed
import com.chiroot.android.data.model.LibraryContent
import com.chiroot.android.data.model.PlaylistDetail
import com.chiroot.android.data.model.PlaylistSummary
import com.chiroot.android.data.model.SearchResults
import com.chiroot.android.data.model.Shelf
import com.chiroot.android.data.model.ShelfItem
import com.chiroot.android.data.model.Track
import com.chiroot.android.data.model.UserProfile
import com.chiroot.android.data.model.YearlyRecap
import kotlinx.coroutines.delay

/**
 * Repository boundary.
 *
 * No Supabase client is wired in this task: the brief forbids schema/RLS changes
 * and the repo had no data layer. This interface is the seam so a real
 * implementation replaces [DemoChirootRepository] without touching composables.
 */
interface ChirootRepository {
    suspend fun home(): HomeFeed
    suspend fun discover(): DiscoverFeed
    suspend fun search(query: String): SearchResults
    suspend fun playlist(id: String): PlaylistDetail
    suspend fun library(): LibraryContent
    suspend fun profile(): UserProfile
    suspend fun playlists(): List<PlaylistSummary>
    suspend fun yearlyRecap(year: Int): YearlyRecap?
}

/**
 * In-memory demo repository used by the debug app and previews.
 *
 * The UI labels demo content ("Mode demo") so it can't be mistaken for a real
 * library, and [yearlyRecap] always returns null: recap statistics are never
 * fabricated. Design previews use [YearlyRecap.placeholderPreview] explicitly.
 */
class DemoChirootRepository : ChirootRepository {

    private val tracks = listOf(
        Track("t1", "Day 1", "HONNE", durationMs = 219_000),
        Track("t2", "Harvey", "Her's", durationMs = 231_000),
        Track("t3", "Smile", "Lily Allen", durationMs = 205_000),
        Track("t4", "Sweet Boy", "Malcolm Todd", durationMs = 198_000),
        Track("t5", "Hymn for the Weekend", "Coldplay", durationMs = 258_000),
        Track("t6", "Rumah Ke Rumah", "Hindia", durationMs = 266_000),
        Track("t7", "Pilu Membiru", "Kunto Aji", durationMs = 243_000),
        Track("t8", "Dan", "Sheila On 7", durationMs = 240_000),
        Track("t9", "Melukis Senja", "Budi Doremi", durationMs = 232_000),
        Track("t10", "Hati-Hati di Jalan", "Tulus", durationMs = 251_000)
    )

    private val playlists = listOf(
        PlaylistSummary("p1", "Late Night Spin", "Piringan hitam untuk lewat tengah malam", 24, isPinned = true),
        PlaylistSummary("p2", "Kerja Santai", "Fokus tanpa distraksi", 38),
        PlaylistSummary("p3", "Nostalgia 2000an", "Lagu sekolah menengah", 51),
        PlaylistSummary("p4", "Hujan & Kopi", "Untuk sore yang pelan", 19),
        PlaylistSummary("p5", "Ruang Tamu", "Yang sering diputar orang rumah", 27, isPinned = true)
    )

    private val artists = listOf(
        Artist("a1", "HONNE", 82),
        Artist("a2", "Her's", 75),
        Artist("a3", "Lily Allen", 69),
        Artist("a4", "Hindia", 64),
        Artist("a5", "Tulus", 58),
        Artist("a6", "Coldplay", 47)
    )

    private val profile = UserProfile(
        displayName = "Erland",
        email = "erland@example.com",
        avatarSeed = "Erland"
    )

    private suspend fun settle() = delay(650)

    override suspend fun home(): HomeFeed {
        settle()
        return HomeFeed(
            greetingName = profile.displayName,
            continueListening = tracks.take(4),
            madeForYou = playlists.take(4),
            recentlyAdded = tracks.drop(4)
        )
    }

    override suspend fun discover(): DiscoverFeed {
        settle()
        return DiscoverFeed(
            hero = playlists.first(),
            shelves = listOf(
                Shelf(
                    "s1",
                    "Pilihan untuk kamu",
                    playlists.map { ShelfItem(it.id, it.name, it.description) }
                ),
                Shelf(
                    "s2",
                    "Artis yang kamu ikuti",
                    artists.map { ShelfItem(it.id, it.name, "${it.monthlyPlays}x diputar") }
                ),
                Shelf(
                    "s3",
                    "Baru di Chiroot",
                    tracks.take(6).map { ShelfItem(it.id, it.title, it.artistName) }
                )
            )
        )
    }

    override suspend fun search(query: String): SearchResults {
        delay(320)
        val q = query.trim()
        if (q.isEmpty()) return SearchResults()
        return SearchResults(
            query = q,
            tracks = tracks.filter { it.title.contains(q, true) || it.artistName.contains(q, true) },
            artists = artists.filter { it.name.contains(q, true) },
            playlists = playlists.filter { it.name.contains(q, true) }
        )
    }

    override suspend fun playlist(id: String): PlaylistDetail {
        settle()
        val summary = playlists.firstOrNull { it.id == id } ?: playlists.first()
        return PlaylistDetail(
            id = summary.id,
            name = summary.name,
            description = summary.description,
            ownerName = profile.displayName,
            isPinned = summary.isPinned,
            tracks = tracks.distinctBy { it.id }.sortedBy { "${id}${it.id}".hashCode() }.take(8)
        )
    }

    override suspend fun library(): LibraryContent {
        settle()
        return LibraryContent(
            pinned = playlists.filter { it.isPinned },
            playlists = playlists,
            artists = artists,
            recentlyPlayed = tracks.take(5)
        )
    }

    override suspend fun profile(): UserProfile {
        settle()
        return profile
    }

    override suspend fun playlists(): List<PlaylistSummary> {
        settle()
        return playlists
    }

    override suspend fun yearlyRecap(year: Int): YearlyRecap? {
        delay(500)
        // Never fabricate statistics: surface the honest empty state instead.
        return null
    }
}
