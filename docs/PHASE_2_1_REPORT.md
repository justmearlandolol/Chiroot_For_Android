# Phase 2.1 — Yearly Recap Visual & Functional Corrections

**Branch:** `arena/1e565ea9-chiroot-for-android`
**Baseline:** `8514c99c80153d5ecf0fa90fcf4a810eb0551cde`
**Final CI-verified commit:** `9aaab2e7288a1107f040ea7245b454f068ca8362`
**Final CI run:** [49213922209](https://github.com/justmearlandolol/Chiroot_For_Android/actions/runs/49213922209) — `conclusion: success`
**Scope:** P0/P1 corrections from the Phase 2 report. No Supabase, no auth, no Media3, no Rust,
no schema/RLS/website changes, no merge to `main`.

---

## 1. P0 — correctness

### 1.1 Slide 9 now reports app hours (163, not 151)

The outro composed `recap.totalListeningHours` (9063/60 = 151) while slide 7 used
`totalAppHours` (9780/60 = 163). Both slides now read the same field through one function,
`ReportCopy.outroNote(recap)`.

Verified two ways:

* `ReportCopyTest.outro note reports app hours like the reference` asserts `163 jam di Chiroot`
  and asserts the string does **not** contain `151`.
* The render gate asserts the composed tree of `09-outro` contains `jam di Chiroot` and does not
  contain `151 jam di chiroot`, and the published render now reads
  `TAHUN 2025 · 163 jam di Chiroot · 3.021 putaran`.

### 1.2 Artist artwork no longer borrows song covers

`TopArtistsSlide` used `recap.topTracks[index].title` as its artwork key, so HONNE rendered with
the "Day 1" cover. That path is gone:

* `ReportCovers.kt` gained `ArtistPortraits` (a table of real artist portraits, empty until the
  originals ship) and `ArtistArt(name)`, which renders a portrait or an obvious monogram tile.
* `TrackRow` now takes an explicit `RowArtwork` (`Track(title)` or `Artist(name)`) instead of an
  implicit `artworkFor` string, so a caller has to state intent.
* `ArtistArtworkTest` proves an artist name never resolves to a cover, and that the portrait
  registry holds only real drawables.

Result in the render: HONNE / Her's / Lily Allen / Malcolm Todd / Coldplay show `H` / `H` / `LA`
/ `MT` / `C` monograms. The report's own slide shows the song covers there because its sample
data has one track per artist; matching that would reintroduce the defect for real recaps.

### 1.3 Wrong text and visual regressions now fail CI

Three layers, replacing `continue-on-error: true` with a hard gate:

1. **`ReportCopy`** — every user-visible string on the nine slides is produced by one pure-Kotlin
   object, unit-tested on the JVM (`ReportCopyTest`, 9 tests).
2. **`tools/verify_renders.py`** — new hard-gate step. Fails when:
   * fewer than nine renders exist, or any is under 40 kB, or not 1080x2160;
   * text extraction produced nothing (a harness defect must not read as a pass);
   * a required string per slide is missing (`REQUIRED`);
   * a forbidden string appears (`151 jam di chiroot`, `mode demo`, `lorem`, `todo`);
   * a song title leaks into the artists slide (`FORBIDDEN_PER_SLIDE`);
   * a rendered string contains a codepoint the bundled font cannot draw.
3. **`SlideRenderTest`** — renders through the production `SlideHost` (rail + footer + ink) and
   writes `_render-status.json` with the strings the composed tree actually produced.

The gate was tested against four scenarios before being wired in: a passing set, the 151-hour
regression, a song title on the artists slide, and an empty render directory (exit 2). It also
recovers text from `render.log` if the sidecar JSON is unparsable, so a tooling fault is
reported as a tooling fault and never as a pass.

---

## 2. P1 — fidelity

### 2.1 Slide 5 concentric bands rebuilt from the source SVG

The previous implementation drew **two interleaved tunnel passes** at 0.88–0.92 alpha. The
published SVG is **thirteen stroked rounded rects** whose stroke colours cycle
blue / violet / cyan / azure at the SVG's own opacities (0.95 → 0.35), closed by a single
`rcshade` gradient at **0.16**. `TopSongBands` is now a 1:1 port; the render shows thirteen clean
nested rings instead of a dense stripe field.

### 2.2 Chrome is part of every render

`SlideHost` is `internal` and the harness renders through it, so the nine PNGs now include the
progress rail, the footer hint and the star. `YearlySlideFrame` gained an optional
`insets: PaddingValues?` so the harness can supply deterministic inset values (Robolectric has
no real window insets); production still uses `WindowInsets.safeDrawing`. The per-slide ink
switch (black chrome on the yellow Top Song and Words slides) is now visible in the renders and
is confirmed correct.

### 2.3 Slide 7 and 9 vinyl blur ported from the SVG

The SVG uses `<g filter="feGaussianBlur stdDeviation=22">` for the discs,
`stdDeviation=7` for the highlight, `fill="none" stroke="#ffffff" stroke-width="7"` on the
highlight ellipse, a **linear** gradient fill (`rg`, 45°), and `rcshade` at 0.42. The port had
three deviations: a hard ellipse edge, a radial gradient, and no highlight stroke semantics.
`VinylScene` now feathers the rim with six inset passes for the 22-blur, draws the highlight as a
`fill=none` stroke with three insets for the 7-blur, and applies `rcshade` at the SVG's 0.42.

Honest limitation: Compose has no vector blur, so this is a feathered approximation. The
silhouette and falloff now match; it is not a true gaussian and is not claimed to be.

### 2.4 Higher-resolution cover for the top song

`cover_day_1.png` was a 192×192 Lanczos upscale of a 76px reference tile. It is now a **392×392
native crop of the 430×392 poster** — the same artwork at ~5× the area with no interpolation.
`docs/ASSET_INTEGRATION.md` records which assets are native and which are still upscaled, and
corrects the previous (wrong) claim that artist rows reuse song covers.

The original `assets/covers/*.png|jpg` files are still absent from the upload, so the remaining
four tiles and the 430×392 poster itself cannot be improved without them.

---

## 3. Font

### 3.1 The integrated font is preserved

Plus Jakarta Sans (5 static weights), its OFL text in `res/raw`, and the in-app licence row in
Settings are unchanged. `PlusJakartaSans` is now an alias of the single `ChirootSans` definition.

### 3.2 A real fallback for unsupported glyphs

`Compose`'s `FontFamily` is sealed at the library level, so it cannot be subclassed to fall back
per glyph. Instead:

* `PlusJakartaCoverage` lists the **31 codepoint ranges / 229 codepoints** the TTFs contain,
  generated from the font's cmap.
* `ChirootFallbacks` declares the fallback families (`FontFamily.SansSerif`, then
  `FontFamily.Default`).
* `CoverageResolver` (`ChirootTypeface`) answers, per character or per string, which families to
  try: the report font alone when covered, the fallback list when not.

`FontCoverageTest` re-reads the TTF cmap and fails if the generated table drifts (checked in both
directions), and asserts Latin plus the punctuation the UI prints (`—`, `·`, `×`, `…`, curly
quotes) stay on the report font while arrows/stars/triangles route to the fallback.

Not claimed: the fallback is not yet applied per-span at render time — every string the app
currently prints is inside the subset, and the missing marks are drawn as vectors. The resolver
is the mechanism that prevents tofu when user data or new copy needs a glyph outside the subset.

---

## 4. Verification

**CI:** [run `49213922209`](https://github.com/justmearlandolol/Chiroot_For_Android/actions/runs/49213922209)
at `9aaab2e7288a1107f040ea7245b454f068ca8362` — `conclusion: success`, **17/17 workflow steps
successful** (plus 6/6 post steps).

| Step | Result |
|---|---|
| Unit tests | success |
| Assemble debug APK | success |
| Cache Robolectric runtime jar | success |
| Render recap slides (visual harness) | success |
| Upload recap slide renders | success |
| **Verify recap renders (hard gate)** | **success** |
| Summarise render run | success |
| Publish render digest and renders | success |
| Upload build logs / unit test reports / debug APK | success |

Artifacts (all unexpired, expire 2027-03-14):

| Artifact | Size |
|---|---|
| `chiroot-debug-apk` | 10,200,925 B |
| `recap-slide-renders` | 5,488,137 B (9 PNG) |
| `unit-test-reports` | 20,416 B |
| `build-logs` | 9,496 B |

Harness status (`ci-reports:renders/_render-status.json`): `rendered: 9 / 9`, with text captured
for every slide — including chrome (`TAP / ` + ` UNTUK LANJUT`, footer labels).

Unit tests: 8 classes, 57 `@Test` methods before this phase → **plus** `ReportCopyTest` (9) and
`ArtistArtworkTest` (5), plus 3 new font tests. The suite passes.

### Measured deviation from the references

Per-slide mean absolute luminance difference across 27 horizontal bands (native vs
`yearly-0N.png`):

| Slide | mean Δ | Slide | mean Δ | Slide | mean Δ |
|---|---|---|---|---|---|
| 01-hero | 24.9 | 04-top-artists | 19.4 | 07-evolution | 13.8 |
| 02-minutes | 16.3 | 05-top-song | 19.6 | 08-months | 25.7 |
| 03-top-songs | 10.5 | 06-words | 9.8 | 09-outro | 20.9 |

These are reported as-is: the slides are recognisably the same compositions, not pixel-identical.
The largest deltas are on the artwork-heavy slides (hero, months, outro), which is consistent
with artwork geometry and the feathered blur approximation rather than layout error.

### Not verified

* **No device or emulator.** Still no SDK/`/dev/kvm` in this environment. All renders are
  Robolectric NATIVE graphics at 1080×2160 (360×720dp @3×).
* Animations remain unverified visually (the harness renders with `reduceMotion = true`).
* Only one density and one size are rendered; no `sw600dp`, no font-scale 1.3/2.0.

---

## 5. Remaining limitations

1. Artist portraits do not exist; slide 4 shows honest monograms, not the reference's imagery.
2. The 430×392 poster is displayed at 214dp (~642 px at 3×) and is still visibly soft; four of
   the five 192px tiles are upscaled from 76px source tiles.
3. Compose has no vector blur; slides 7 and 9 approximate the SVG's gaussian with feathered
   insets.
4. Text is extracted through Compose internals by reflection, with an accessibility-tree
   fallback. Both paths work today; a future Compose upgrade could require revisiting them.
5. `REQUIRED`/`FORBIDDEN` in the verifier are maintained by hand. They cover the copy that has
   regressed so far, not every string on every slide.
6. No Supabase, auth, or playback work was started, by design.

---

## 6. CI metadata provenance

The CI identifiers above were re-verified against the GitHub API for the final run:

- `runs/49213922209` → `head_sha` `9aaab2e7288a1107f040ea7245b454f068ca8362`, `conclusion: success`.
- `jobs` → one job, 23 steps, every step `success`; steps 1–17 are the workflow proper.
- `artifacts` → the four sizes listed in §4, `expired: false`, expiry 2027-03-14.

This section is documentation-only. The CI-verified commit is `9aaab2e…`; the commit that adds
this correction sits on top of it on the same branch and does not alter code, so the verification
result above still describes the code under test.
