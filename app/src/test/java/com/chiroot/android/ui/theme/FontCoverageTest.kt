package com.chiroot.android.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.Charset

/**
 * The supplied report font is a 229-codepoint subset with no arrows, stars or checkmarks.
 * These tests keep the app honest about that: UI copy must not rely on glyphs the font
 * cannot draw, because a missing glyph renders as tofu on device.
 */
class FontCoverageTest {

    private val sourceRoot = File("src/main/java/com/chiroot/android")

    /** Codepoints verified absent from `Fonts/font.woff2`'s cmap. */
    private val unsupported = listOf(
        '\u2192', // right arrow
        '\u2605', // black star
        '\u2713', // check
        '\u25B2', '\u25BC', '\u25C0', '\u25B6' // triangles
    )

    /**
     * Only what can reach the screen matters: string literals and Text(text = ...) arguments.
     * The arrows that appear in KDoc are documentation, not rendered glyphs.
     */
    @Test
    fun `rendered literals contain no glyph the font cannot render`() {
        assertTrue("source root missing: ${sourceRoot.absolutePath}", sourceRoot.isDirectory)
        val literal = Regex("\"([^\"\\n]*)\"")
        val offenders = mutableListOf<String>()
        sourceRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val source = file.readText(Charset.defaultCharset())
                val body = stripComments(source)
                literal.findAll(body).forEach { match ->
                    val text = match.groupValues[1]
                    unsupported.forEach { ch ->
                        if (text.contains(ch)) {
                            offenders += "${file.name}: \"$text\" contains U+${ch.code.toString(16)}"
                        }
                    }
                }
            }
        assertTrue("rendered copy uses unsupported glyphs: $offenders", offenders.isEmpty())
    }

    private fun stripComments(source: String): String {
        val noBlock = source.replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
        return noBlock.replace(Regex("//.*"), "")
    }

    /**
     * The coverage table in `Fonts.kt` decides which characters route to the fallback family.
     * If it drifts from the actual TTF, the app routes glyphs to the wrong font: either a tofu
     * box (table says covered, font cannot draw) or an off-brand glyph (table says missing,
     * font could have drawn it). This test re-reads the font's cmap and compares.
     */
    @Test
    fun `plus jakarta coverage table matches the shipped font`() {
        val font = File("src/main/res/font/plus_jakarta_sans_regular.ttf")
        assertTrue("font missing", font.isFile)
        val actual = readCmap(font)
        assertTrue("cmap looks empty (${actual.size} codepoints)", actual.size > 200)

        val inTable = PlusJakartaCoverage.flatMap { it.toList() }.toSet()
        val wrong = actual.filterNot { it in inTable }.take(10)
        assertTrue("font can draw codepoints the table omits: $wrong", wrong.isEmpty())

        val extra = inTable.filterNot { it in actual }.take(10)
        assertTrue("table claims codepoints the font lacks: $extra", extra.isEmpty())
        assertEquals(actual.size, inTable.size)
    }

    @Test
    fun `fallback family is used for glyphs the subset lacks`() {
        // Latin and the punctuation the UI prints stay on the report font.
        assertTrue(plusJakartaCoversText("Chiroot · 9.063 — 2025 ×"))
        // Arrows, stars, checks, sparkles and triangles are outside the subset.
        listOf('\u2192', '\u2605', '\u2713', '\u2726', '\u25B6').forEach { ch ->
            assertFalse("U+${ch.code.toString(16)} should not be covered", plusJakartaCoverage(ch.code))
        }
    }

    @Test
    fun `coverage resolver routes each character to a real family`() {
        val family = ChirootTypeface
        // Covered: primary first, fallbacks after.
        val latin = family.familiesFor("Angka 9.063")
        assertEquals(1 + ChirootFallbacks.size, latin.size)
        assertEquals(ChirootSans, latin.first())
        // Not covered: fallbacks only, so the missing glyph cannot reach the primary family.
        val arrow = family.familiesFor('\u2192'.code)
        assertEquals(ChirootFallbacks, arrow)
        assertTrue("fallbacks must be declared", ChirootFallbacks.isNotEmpty())
        // A string the primary can draw needs no fallback family at all.
        assertTrue(family.primaryCovers("Chiroot · 9.063 — 2025"))
        assertFalse(family.primaryCovers("Chiroot \u2192"))
    }

    @Test
    fun `font resources are present for every weight the theme uses`() {
        val fontDir = File("src/main/res/font")
        assertTrue(fontDir.isDirectory)
        val expected = listOf("regular", "medium", "semibold", "bold", "extrabold")
        expected.forEach { weight ->
            val file = fontDir.resolve("plus_jakarta_sans_$weight.ttf")
            assertTrue("missing $weight font", file.isFile)
            assertTrue("$weight font looks empty", file.length() > 20_000)
        }
    }

    @Test
    fun `the licence text ships with the app`() {
        val licence = File("src/main/res/raw/font_license.txt")
        assertTrue("font licence missing", licence.isFile)
        val text = licence.readText()
        assertTrue("copyright line missing", text.contains("Plus Jakarta Sans Project Authors"))
        assertTrue("OFL header missing", text.contains("SIL OPEN FONT LICENSE Version 1.1"))
        assertFalse("licence was truncated", text.length < 3_000)
    }

    @Test
    fun `report cover art ships at the documented sizes`() {
        val dir = File("src/main/res/drawable-nodpi")
        listOf(
            "cover_day_1.png", "cover_harvey.png", "cover_smile.png",
            "cover_sweet_boy.png", "cover_hymn.png", "cover_day_1_large.png"
        ).forEach { name ->
            val file = dir.resolve(name)
            assertTrue("missing cover $name", file.isFile)
            assertTrue("$name is suspiciously small", file.length() > 10_000)
        }
    }

    /** Reads the format-4 cmap of a TrueType font: the codepoints the font can actually draw. */
    private fun readCmap(file: File): List<Int> {
        val data = file.readBytes()
        fun u16(at: Int) = ((data[at].toInt() and 0xFF) shl 8) or (data[at + 1].toInt() and 0xFF)
        fun u32(at: Int) = (u16(at) shl 16) or u16(at + 2)
        val tables = u16(4)
        var cmapOffset = -1
        for (i in 0 until tables) {
            val record = 12 + i * 16
            val tag = String(data, record, 4, Charsets.US_ASCII)
            if (tag == "cmap") cmapOffset = u32(record + 8)
        }
        assertTrue("no cmap table", cmapOffset >= 0)
        val subTables = u16(cmapOffset + 2)
        var best = -1
        for (i in 0 until subTables) {
            val record = cmapOffset + 4 + i * 8
            val platform = u16(record)
            val encoding = u16(record + 2)
            val offset = cmapOffset + u32(record + 4)
            val format = u16(offset)
            val unicode = platform == 3 && encoding == 1
            if (format == 4 && unicode) best = offset
        }
        assertTrue("no unicode cmap", best >= 0)
        val segCount = u16(best + 6) / 2
        val endBase = best + 14
        val startBase = endBase + segCount * 2 + 2
        val codes = mutableListOf<Int>()
        for (i in 0 until segCount) {
            val end = u16(endBase + i * 2)
            val start = u16(startBase + i * 2)
            if (start == 0xFFFF || start > end) continue
            (start..end).forEach { codes += it }
        }
        return codes
    }
}
