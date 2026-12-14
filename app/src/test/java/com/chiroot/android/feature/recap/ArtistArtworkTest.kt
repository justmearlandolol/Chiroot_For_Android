package com.chiroot.android.feature.recap

import com.chiroot.android.feature.recap.yearly.ArtistPortraits
import com.chiroot.android.feature.recap.yearly.artistArtFor
import com.chiroot.android.feature.recap.yearly.coverFor
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Artist artwork must never be borrowed from a song.
 *
 * The previous implementation passed `topTracks[index].title` into the artists row, so HONNE
 * rendered with the artwork of "Day 1". Visually plausible, semantically wrong. These tests
 * pin the distinction: a song's artwork is not an artist portrait, and the two lookups are
 * separate functions with separate sources.
 */
class ArtistArtworkTest {

    private val artistNames = listOf("HONNE", "Her's", "Lily Allen", "Malcolm Todd", "Coldplay")

    @Test
    fun `no artist resolves to a track cover`() {
        artistNames.forEach { artist ->
            // The regression was positional: the artists slide looked up the track at the same
            // index. The artist lookup must therefore never resolve a cover by itself.
            assertNull("artist name resolved as a song cover: $artist", coverFor(artist))
        }
    }

    @Test
    fun `artist lookup is case and whitespace insensitive`() {
        // Empty registry today, so this asserts the normalisation path does not throw and
        // returns the same answer for equivalent inputs.
        val variants = listOf(" honne ", "HONNE", "Honne")
        val results = variants.map { artistArtFor(it) }
        assertTrue(results.distinct().size == 1)
    }

    @Test
    fun `blank artist names never resolve`() {
        assertNull(artistArtFor(""))
        assertNull(artistArtFor("   "))
    }

    @Test
    fun `portrait registry only contains real drawables`() {
        // Once a portrait ships, this guarantees it points at a real resource and a unique key.
        val keys = ArtistPortraits.map { it.artistKey }
        assertTrue("duplicate artist keys", keys.distinct().size == keys.size)
        ArtistPortraits.forEach { portrait ->
            assertTrue("blank key", portrait.artistKey.isNotBlank())
            assertTrue("missing drawable for ${portrait.artistKey}", portrait.drawable != 0)
            assertNotNull(portrait.artistKey.trim())
        }
    }

    @Test
    fun `song covers are unaffected by the artist split`() {
        assertNotNull(coverFor("Day 1"))
        assertNotNull(coverFor("Hymn for the Weekend"))
        // An artist name is not a song title, so it must not resolve as one either.
        assertNull(coverFor("HONNE"))
    }
}
