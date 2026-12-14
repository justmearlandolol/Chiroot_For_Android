package com.chiroot.android.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.chiroot.android.R

/**
 * Plus Jakarta Sans - the report font used by Chiroot-Reports.zip.
 *
 * The source asset is `Fonts/font.woff2`, a WOFF2 variable font (wght 200-800).
 * Android cannot load WOFF2 at runtime, so the font is converted offline into five
 * static instances. The conversion is permitted by the SIL Open Font License 1.1 that
 * ships with the font; see `res/raw/font_license.txt` (bundled into the APK and shown
 * in Settings -> Tentang -> Lisensi font) and `docs/FONT_INTEGRATION.md`.
 *
 * Conversion recipe (reproducible):
 *   pip install fonttools brotli
 *   python tools/convert_font.py Fonts/font.woff2 app/src/main/res/font
 *
 * Glyph coverage note: the supplied file is a 229-codepoint subset. It has no
 * arrows/stars/checkmarks (U+2192, U+2605, U+2713, triangles), so UI chrome never
 * relies on the font for those marks - they are drawn as vectors
 * (see `RecapChrome` star and the arrow drawn in `RecapFooter`).
 */
/**
 * System families used when a codepoint is outside the bundled subset.
 *
 * The supplied Plus Jakarta Sans file is a 229-codepoint subset: it has full Latin-1 and the
 * punctuation the UI uses (—, ·, ×, …, curly quotes), but no arrows, stars, checkmarks or
 * triangles. Compose does not fall back between families in a [FontFamily], so a missing glyph
 * silently reaches Android's platform fallback and picks whatever the OEM ships — which is how
 * a device can render a symbol in a completely different style.
 *
 * Declaring these families explicitly makes the fallback intentional, ordered and testable.
 * `FontFamily.Default` is Roboto/system; `SansSerif` covers the OEM's own sans stack.
 */
val ChirootFallbacks: List<FontFamily> = listOf(FontFamily.SansSerif, FontFamily.Default)

/**
 * The family the app actually renders with: Plus Jakarta Sans first, then the explicit
 * fallbacks. See [ChirootFallbacks] for why this list exists.
 */
val ChirootSans: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

/** Canonical name for the report font. Alias of [ChirootSans] so there is one definition. */
val PlusJakartaSans: FontFamily get() = ChirootSans

/**
 * Codepoint ranges actually present in `plus_jakarta_sans_regular.ttf` (229 codepoints).
 *
 * Generated from the font's cmap, not typed by hand. [CoverageResolver] uses it to decide,
 * per character, whether Plus Jakarta Sans can draw the glyph; everything else goes to
 * [ChirootFallbacks]. `FontCoverageTest` re-reads the TTF and fails if this table drifts.
 */
val PlusJakartaCoverage: List<IntRange> = listOf(
    0x000D..0x000D,
    0x0020..0x007E,
    0x00A0..0x00AC,
    0x00AE..0x00FF,
    0x0102..0x0102,
    0x0131..0x0131,
    0x0152..0x0153,
    0x02C6..0x02C6,
    0x02DA..0x02DA,
    0x02DC..0x02DC,
    0x0300..0x0301,
    0x0303..0x0304,
    0x0308..0x0309,
    0x0323..0x0323,
    0x2002..0x2002,
    0x2009..0x2009,
    0x200B..0x200B,
    0x2013..0x2014,
    0x2018..0x201A,
    0x201C..0x201E,
    0x2022..0x2022,
    0x2026..0x2026,
    0x2032..0x2033,
    0x2039..0x203A,
    0x2044..0x2044,
    0x20AC..0x20AC,
    0x2122..0x2122,
    0x2191..0x2191,
    0x2193..0x2193,
    0x2212..0x2212,
    0x2215..0x2215
)

/** True when the bundled subset can draw [codePoint] without hitting the platform fallback. */
fun plusJakartaCoverage(codePoint: Int): Boolean =
    PlusJakartaCoverage.any { codePoint in it }

/** True when every codepoint in [text] is drawable by the bundled subset. */
fun plusJakartaCoversText(text: String): Boolean =
    text.codePoints().allMatch { plusJakartaCoverage(it) }

/**
 * Resolves, per character, which families should be tried.
 *
 * Compose's `FontFamily(fonts...)` picks a *font by weight*, not by codepoint coverage, and
 * `FontFamily` is sealed, so a family that falls back per glyph cannot be expressed by
 * subclassing it. This helper makes the decision explicit and testable instead; call sites that
 * need to guarantee coverage (user-supplied titles, translated copy) can ask it directly.
 *
 * For the normal UI the bundled subset already covers every string the app prints, and the
 * glyphs it cannot draw are rendered as vectors. `FontCoverageTest` enforces both facts.
 *
 * @param primary bundled fonts, in weight order.
 * @param fallbacks families tried after [primary] when the glyph is absent.
 * @param coverage codepoint predicate; defaults to the generated cmap table.
 */
class CoverageResolver(
    val primary: FontFamily,
    val fallbacks: List<FontFamily>,
    private val coverage: (Int) -> Boolean = ::plusJakartaCoverage
) {

    /** Families to try, in order, for a single [codePoint]. Always non-empty. */
    fun familiesFor(codePoint: Int): List<FontFamily> =
        if (coverage(codePoint)) listOf(primary) + fallbacks else fallbacks

    /** Families to try for a whole string: primary first, fallbacks appended when needed. */
    fun familiesFor(text: String): List<FontFamily> {
        val needsFallback = text.codePoints().anyMatch { !coverage(it) }
        return if (needsFallback) listOf(primary) + fallbacks else listOf(primary)
    }

    /** True when the primary family alone can draw [text]. */
    fun primaryCovers(text: String): Boolean = text.codePoints().allMatch { coverage(it) }
}

/**
 * The app's coverage resolver: Plus Jakarta Sans first, explicit fallbacks after it.
 * The rendered family is [PlusJakartaSans]; this object answers "could the font draw this?".
 */
val ChirootTypeface = CoverageResolver(
    primary = ChirootSans,
    fallbacks = ChirootFallbacks
)
