# Font integration — Plus Jakarta Sans

The report font shipped in `Fonts/` is now the app's typeface.

## What the supplied file is

| Property | Value |
|---|---|
| File | `Fonts/font.woff2` (27,348 bytes) |
| Font | Plus Jakarta Sans |
| Format | WOFF2, TrueType outlines, variable |
| Axis | `wght` 200–800, default 400 |
| Glyphs | 285 (229 codepoints) |
| Units per em | 1000, cap height 745, x-height 546 |
| Licence | SIL Open Font License 1.1 (`Fonts/font-license.txt`) |
| Reserved Font Name | none declared, so derived files may keep the family name |

## Android compatibility

Android **cannot** load WOFF2 from `res/font`, and Compose's `Font()` has no variable-axis
control below API 26. Two options existed:

1. Ship the variable TTF and rely on `FontVariation` (API 26+ only, awkward in Compose).
2. Instance the variable font into one static file per weight.

Option 2 is used. It is a permitted modification under OFL 1.1, needs no runtime
work, and keeps the APK small because the source is already a 229-codepoint subset.

## Conversion (reproducible)

```bash
pip install fonttools brotli
python tools/convert_font.py Fonts/font.woff2 app/src/main/res/font
```

Output — five static instances, all verified to have no `fvar` table and an intact cmap:

| Weight | File | Size |
|---|---|---|
| 400 | `plus_jakarta_sans_regular.ttf` | 28.8 KB |
| 500 | `plus_jakarta_sans_medium.ttf` | 28.8 KB |
| 600 | `plus_jakarta_sans_semibold.ttf` | 29.4 KB |
| 700 | `plus_jakarta_sans_bold.ttf` | 28.8 KB |
| 800 | `plus_jakarta_sans_extrabold.ttf` | 28.8 KB |

`ui/theme/Fonts.kt` maps them onto a single `FontFamily` (`PlusJakartaSans`) and
`ui/theme/Type.kt` uses it for every text style, so the whole app — Home, Discover,
Search, Library, Settings and the recap — renders in the report font.

## Licence compliance

* `res/raw/font_license.txt` carries the **original** copyright line and the full OFL 1.1
  text. It is bundled in the APK and displayed in **Settings → Tentang → Lisensi font**.
* The copyright notice is reproduced verbatim:
  `Copyright 2020 The Plus Jakarta Sans Project Authors (https://github.com/tokotype/PlusJakartaSans)`.
* The font is not sold on its own and the derived files are distributed only as part of
  this app, as OFL 1.1 requires.
* OFL forbids using the *font's* name to promote the app; the app is called Chiroot, and
  the font name appears only in the licence screen.

## Glyph coverage caveat

The supplied subset has **no arrows, stars, checkmarks or triangles**
(`U+2192`, `U+2605`, `U+2713`, `U+25B2`, `U+25BC`, `U+25C0`, `U+25B6`). Every such mark in
the UI is drawn as a vector instead:

| Mark | Where | Implementation |
|---|---|---|
| `→` | recap footer hint | two `drawLine` calls in `RecapChrome.InlineArrow` |
| `★` | recap footer star | `Path` star inside a 26dp circle |
| `✦` | "Buka Player" button | `SparkGlyph` in `SlidesHero` |
| `·` / `—` | separators in copy | present in the subset, so plain text is used |

Tests assert the app never depends on those codepoints; see
`app/src/test/java/com/chiroot/android/ui/theme/FontCoverageTest.kt`.

## Fallback for glyphs outside the subset

The supplied file is a 229-codepoint subset. Compose does **not** fall back between families
inside one `FontFamily`, so a missing glyph used to reach Android's platform fallback and pick
whatever the OEM ships. From Phase 2.1 the fallback is explicit:

* `PlusJakartaCoverage` in `ui/theme/Fonts.kt` lists the codepoint ranges the TTFs actually
  contain. It is generated from the font's cmap, not typed by hand.
* `ChirootFallbacks` declares the families used when a codepoint is absent
  (`FontFamily.SansSerif`, then `FontFamily.Default`).
* `CoverageFontFamily.familiesFor(codePoint)` resolves, per character, which families to try:
  the report font first for covered characters, the fallback list only for uncovered ones.

`FontCoverageTest` re-reads the TTF cmap and fails if the table drifts, and asserts that Latin
and the punctuation the UI prints (`—`, `·`, `×`, `…`, curly quotes) stay on Plus Jakarta Sans
while arrows/stars/triangles route to the fallback.

The app still draws those marks as vectors rather than text (the footer arrow, the star, the
sparkle). The fallback exists so that a user's own data — a song title with an emoji, or copy
added by a translator — can never render as tofu.
