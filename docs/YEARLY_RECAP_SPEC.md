# Yearly Recap Spec (Android, native Compose)

Implementation: `app/src/main/java/com/chiroot/android/feature/recap/yearly/`

Reference: `yearly.html`, `report.css`, `preview.js`, `yearly-01.png` … `yearly-09.png`.
**Monthly is not implemented anywhere in this app.** The only monthly breakdown that
exists is slide 8 of the yearly recap.

## 1. Slide list (exact order)

| # | Slide | Palette | Data |
|---|---|---|---|
| 1 | Hero — "CHIROOT · YEARLY RECAP", year, Jan–Des, minutes, plays/songs/artists pill | black + magenta vinyl | totals |
| 2 | My Minutes Listened | teal tunnel | minutes, app time, plays, loops, artists |
| 3 | My Top Songs | burnt orange + green blocks | top 5 tracks (played count right) |
| 4 | My Top Artists | violet/teal concentric frames | top 5 artists (minutes + plays) |
| 5 | My Top Song | yellow + rainbow bars | featured track, plays, loops, share |
| 6 | Words To Describe At That Time | yellow + cobalt blocks | persona labels + busiest day |
| 7 | My Evolution | black + orange arcs | YoY deltas, or explicit "no data" |
| 8 | Month by Month | green | 12 buckets JAN..DES + totals |
| 9 | Outro | black + vinyl | top lists, minutes, player CTA |

Auto-advance durations mirror `data-duration`: 5600 / 8600 / 9000 / 8800 / 8800 /
9000 / 9000 / 9000 / 0. **Slide 9 never auto-advances.**

## 2. Interaction

- Tap right two-thirds or swipe left → next; tap left third or swipe right → previous.
- Progress rail: 9 segments; each segment is tappable and announced ("Slide 3, belum dilewati").
- Close button exits immediately; hardware Back steps back one slide first, then exits.
- Auto-advance is user-controllable (pause/resume button) and pauses automatically when
  the app leaves the foreground (lifecycle `ON_STOP`).
- Reduced motion (`ANIMATOR_DURATION_SCALE == 0`): no slide transition, no auto-advance,
  no counter animation, no shimmer — slides render final state instantly.

## 3. Motion

- Slide transitions: 1/5-width horizontal slide + fade, ~300 ms; direction follows intent.
- Artwork: progressive draw (tunnel/frames/chevron/bars scale in over 900 ms).
- Counters: 760 ms roll-up on slide 2 only.
- No parallax, no spring bounce, nothing that fights the artwork.

## 4. Accessibility

- Every slide has a spoken title and key metrics via merged semantics nodes.
- Progress exposes position; controls are labelled; the close button is first in order.
- Text scales: the layout uses `maxWidth`-aware font sizes and no fixed-height text
  containers, so 200 % font scaling does not clip headlines.

## 5. Typography

The report font **is** integrated: Plus Jakarta Sans from `Fonts/font.woff2`, converted to
five static weights and used across the whole app. Full procedure, licence handling and
glyph gaps: [`FONT_INTEGRATION.md`](FONT_INTEGRATION.md).

Sizes are not the CSS `clamp()` values — they are the cap heights measured from
`yearly-01..09.png`, converted to `sp`. The measurement table lives in
[`TYPOGRAPHY_SPEC.md`](TYPOGRAPHY_SPEC.md); `ReportType` in
`feature/recap/yearly/ReportText.kt` is the single source of truth in code.

Three marks the font subset cannot draw (arrow, star, sparkle) are vector primitives, not
text. `FontCoverageTest` fails the build if a rendered string ever uses one of those
codepoints.

## 6. Data honesty

- Slides render only fields from `YearlyReportDataContract`; absent data shows a
  designed notice, never a zero or a sample number.
- Persona labels render **only** when supplied by the data contract.
- Evolution percentile is `null` when there is no previous year.
- Slide 8 always renders 12 buckets, filling missing months with 0 and stating totals.
- Design preview (`Settings → Pratinjau desain Yearly Recap`) is the only path that
  renders `YearlyRecap.placeholderPreview`, and it is watermarked "PREVIEW".

## 7. Tests

`YearlySlideOrderTest` locks count, order, durations, footer labels, and the
never-auto-advance rule. `YearlyRecapViewModelTest` covers ready/empty/failure/retry and
the out-of-window path. `YearlyRecapDataTest` guards formatting and empty-state honesty.

### Render verification (Phase 2.1)

The nine slides are rendered by `./gradlew renderSlides` and then **verified**, not merely
photographed. `tools/verify_renders.py` runs as a hard CI gate and fails when a render is
missing, blank, the wrong size, prints copy the references do not, or contains a glyph the
bundled font cannot draw. All user-visible slide copy is centralised in `ReportCopy` so the same
strings are asserted on the JVM and against the composed tree.

Chrome (progress rail, footer hint) is part of every render: the harness renders through the
production `SlideHost`, with deterministic insets supplied to `YearlySlideFrame`.
