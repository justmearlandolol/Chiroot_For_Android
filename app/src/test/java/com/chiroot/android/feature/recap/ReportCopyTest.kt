package com.chiroot.android.feature.recap

import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.ReportCopy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the copy of all nine slides.
 *
 * These assertions are the cheap half of the visual gate: they catch a wrong number or a
 * silent wording change on the JVM, without waiting for a Robolectric render. The expensive
 * half (`tools/verify_renders.py`) checks that the composed tree actually printed these.
 */
class ReportCopyTest {

    private val preview = YearlyRecap.placeholderPreview

    @Test
    fun `outro note reports app hours like the reference`() {
        val note = ReportCopy.outroNote(preview)
        // 163 jam is totalAppMinutes/60. The bug this replaces printed 151 (listening hours).
        assertTrue("expected app hours, got: $note", note.contains("163 jam di Chiroot"))
        assertTrue("must not leak listening hours", !note.contains("151"))
        assertTrue("year and plays stay in the note", note.contains("2025") && note.contains("3.021"))
    }

    @Test
    fun `outro and evolution agree on app hours`() {
        val outro = ReportCopy.outroNote(preview)
        val appHours = preview.totalAppHours
        assertEquals(163, appHours)
        assertTrue(outro.contains("$appHours jam"))
    }

    @Test
    fun `minutes lead talks about listening time and is explicit`() {
        val lead = ReportCopy.minutesLead(preview)
        assertTrue(lead.contains("151 jam 3 menit"))
        assertTrue(lead.contains("di dalam app"))
        assertTrue("no fabricated device count", !lead.contains("1 device"))
    }

    @Test
    fun `busiest day note is null when there is no busiest day`() {
        assertNull(ReportCopy.busiestDayNote(YearlyRecap.EMPTY))
        val note = ReportCopy.busiestDayNote(preview)
        assertTrue(note != null && note.contains("Rabu, 12 Nov"))
    }

    @Test
    fun `months footnote reconciles the three numbers`() {
        val note = ReportCopy.monthsFootnote(preview)
        assertTrue(note, note.contains("9.063 menit"))
        assertTrue(note, note.contains("3.021 putaran"))
        assertTrue(note, note.contains("5 lagu berbeda"))
    }

    @Test
    fun `evolution note names the anchor artist and the device caveat`() {
        val note = ReportCopy.evolutionNote(preview)
        assertTrue(note.startsWith("Artis andalan: HONNE."))
        assertTrue(note.contains("device"))
    }

    @Test
    fun `hero copy matches the reference`() {
        assertEquals(
            "JANUARI — DESEMBER · 9.063 menit didengarkan",
            ReportCopy.heroSubtitle(preview)
        )
        assertEquals("3.021 kali putar · 5 lagu · 5 artis", ReportCopy.heroPill(preview))
        // Short screens drop the artist count rather than shrinking the pill.
        assertEquals("3.021 putar · 5 lagu", ReportCopy.heroPill(preview, tight = true))
    }

    @Test
    fun `top song share note rounds like the reference`() {
        assertEquals("TOP 29% DARI TOTAL WAKTU DENGAR KAMU", ReportCopy.topShareNote(preview))
        assertNull(ReportCopy.topShareNote(YearlyRecap.EMPTY))
    }

    @Test
    fun `no rendered copy uses a glyph the bundled font cannot draw`() {
        val strings = listOf(
            ReportCopy.outroNote(preview),
            ReportCopy.minutesLead(preview),
            ReportCopy.busiestDayNote(preview) ?: "",
            ReportCopy.monthsFootnote(preview),
            ReportCopy.evolutionNote(preview),
            ReportCopy.heroSubtitle(preview),
            ReportCopy.heroPill(preview),
            ReportCopy.topShareNote(preview) ?: ""
        )
        val forbidden = listOf('\u2192', '\u2605', '\u2606', '\u2713', '\u2726', '\u25B2', '\u25BC', '\u25C0', '\u25B6')
        strings.forEach { text ->
            forbidden.forEach { ch ->
                assertTrue("U+${ch.code.toString(16)} in \"$text\"", !text.contains(ch))
            }
        }
    }
}
