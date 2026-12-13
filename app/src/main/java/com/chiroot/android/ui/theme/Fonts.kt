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
val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)
