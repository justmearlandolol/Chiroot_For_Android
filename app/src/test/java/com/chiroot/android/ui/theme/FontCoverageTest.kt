package com.chiroot.android.ui.theme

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
}
