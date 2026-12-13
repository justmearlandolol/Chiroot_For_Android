package id.chiroot.android

import id.chiroot.android.core.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {

    @Test
    fun playlistById_returnsKnownPlaylist() {
        val playlist = SampleData.playlistById("p1")
        assertNotNull(playlist)
        assertEquals("Late Night Crate", playlist!!.title)
    }

    @Test
    fun playlistById_returnsNullForUnknownId() {
        assertNull(SampleData.playlistById("does-not-exist"))
    }

    @Test
    fun tracksFor_returnsTracksInPlaylistOrder() {
        val playlist = SampleData.playlistById("p1")!!
        val tracks = SampleData.tracksFor(playlist)
        assertEquals(playlist.trackIds.size, tracks.size)
        assertEquals("Harvey", tracks.first().title)
    }

    @Test
    fun search_matchesSampleTrack() {
        val results = SampleData.searchTracks("Harvey")
        assertTrue(results.any { it.title == "Harvey" })
    }

    @Test
    fun search_blankQuery_returnsEmpty() {
        assertTrue(SampleData.searchTracks("   ").isEmpty())
        assertTrue(SampleData.searchPlaylists("").isEmpty())
    }

    @Test
    fun formatDuration_formatsMinutesAndSeconds() {
        assertEquals("3:34", SampleData.formatDuration(214))
        assertEquals("1:05", SampleData.formatDuration(65))
    }
}
