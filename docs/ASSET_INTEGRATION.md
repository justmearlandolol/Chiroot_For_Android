# Cover artwork integration

## What was actually available

The `Chiroot-Reports.zip` contents referenced in the brief list
`Reports/assets/covers/harvey.jpg`, `smile.jpg`, `sweet-boy.jpg`,
`hymn-for-the-weekend.jpg`, `day-1.png` and `Reports/assets/font.woff2`.

In this workspace the upload contains **`Fonts/font.woff2` + `Fonts/font-license.txt`**
(pushed to the branch) and the rendered PNGs `yearly-01..09.png`. The `covers/`
directory itself is not present, so the original cover image files could not be copied
byte-for-byte.

Rather than inventing artwork, the covers are extracted **from the published renders**,
which are the highest-fidelity record of those same images that the package contains.
This is recorded honestly here and in the implementation report.

## Extraction

Source: `yearly-03.png` (864×1728, a 2.4× capture of a 360dp viewport) and
`yearly-05.png` for the poster crop.

| Output | Source region | Stored at | Size |
|---|---|---|---|
| `cover_day_1.png` | `yearly-03` row 1 tile, `y 588–663`, `x 118–193` (76px, inner 70px after corner trim) | `res/drawable-nodpi` | 192×192 |
| `cover_harvey.png` | `yearly-03` row 2 tile | `res/drawable-nodpi` | 192×192 |
| `cover_smile.png` | `yearly-03` row 3 tile | `res/drawable-nodpi` | 192×192 |
| `cover_sweet_boy.png` | `yearly-03` row 4 tile | `res/drawable-nodpi` | 192×192 |
| `cover_hymn.png` | `yearly-03` row 5 tile | `res/drawable-nodpi` | 192×192 |
| `cover_day_1_large.png` | `yearly-05` poster art, `y 468–859`, `x 234–663` | `res/drawable-nodpi` | 430×392 |

Tiles were upscaled with Lanczos from 70×70 to 192×192. That is an honest upscale of the
only source available; it is sharp at the 34dp row size and acceptable at the 214dp poster
size. If the original `covers/` files are supplied later, drop them in at the same names
and the app picks them up with no code change — `ReportCover` maps song title → drawable.

## Mapping rules

`ReportCovers.kt` maps a track title to artwork through a normalised key:

| Song | Key |
|---|---|
| Day 1 | `day 1` |
| Harvey | `harvey` |
| Smile | `smile` |
| Sweet Boy | `sweet boy` |
| Hymn for the Weekend | `hymn for the weekend` |

Anything else (a real user's own top songs) falls back to `MonogramTile`, a two-tone tile
with the title's initials. This is deliberate: showing the Day 1 artwork next to an
unrelated song would be wrong, and fabricating album art would be worse.

Artist rows (slide 4) use the artwork of the same-position top track, matching the
published report, which also repeats the song covers for the artist list.

## Artwork ported from the published SVG

The report draws each slide backdrop as inline SVG on a 1080×1920 viewBox. Those blocks
were ported to Compose `Canvas` in `ReportArtwork.kt`, preserving:

* the 13 nested tunnel rectangles with their exact offsets, stroke widths and radii
  (slides 2, 4, 5);
* the pixel chevron's 14 squares with their exact positions and opacities (slides 3, 6, 8);
* the blurred vinyl ellipses with their per-ellipse rotation, opacity and highlight-ring
  offset (slides 1, 7, 9);
* the bottom fade and shade gradients.
