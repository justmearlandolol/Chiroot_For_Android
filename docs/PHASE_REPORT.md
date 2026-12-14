# Phase Report — Visual Refinement & Asset Integration

**Branch:** `arena/1e565ea9-chiroot-for-android`
**Commit under review:** `8514c99c80153d5ecf0fa90fcf4a810eb0551cde`
**CI run:** [#49203668669](https://github.com/justmearlandolol/Chiroot_For_Android/actions/runs/49203668669) — `conclusion: success`, 2026-12-14 03:12:13Z → 03:15:13Z
**Review type:** read-only audit. No code, schema, RLS, or website change was made while producing this report. Working tree is clean at the reviewed SHA.

| Artifact | Size |
|---|---|
| `chiroot-debug-apk` | 10,080,773 B (~9.61 MB) |
| `recap-slide-renders` | 4,692,126 B (9 PNG, 1080×2160 each) |
| `unit-test-reports` | 17,946 B |
| `build-logs` | 6,228 B |

The APK in this run was **not installed on any device or emulator**. See §3.4 and §3.5.

---

## 1. Implementation Status

The distinction used below is deliberate: **"implemented"** means the behaviour is real and
observable in the shipped APK; **"UI-only"** means the pixels are final but the interaction or
data path ends at a stub.

### 1.1 Fully implemented

| Area | Evidence |
|---|---|
| Five bottom-nav destinations (Home, Discover, Search, Library, Settings) with state-preserving navigation | `feature/shell/Navigation.kt`, `ChirootApp.kt`; no sixth destination, recap is reached from cards |
| Design-system shell: near-black / warm-white / muted-grey / gold, no purple chrome | `ui/theme/Color.kt`, `Type.kt`; Chrome ink switches on light stages (TopSong, Words) |
| Skeleton loading system, geometry-matched, reduced-motion aware, no spinners | `ui/components/Skeleton.kt` (~430 LOC), used by all six screens (8–13 references each) |
| Yearly-only gate: opens 23:56 WIB 31 Dec, exactly 3 days, closes 23:56 WIB 3 Jan | `core/time/RecapSchedule.kt`; 9 assertions in `RecapScheduleTest` |
| Native Compose recap: 9 slides, correct order, per-slide durations, no WebView | `feature/recap/yearly/*`; `YearlySlideOrderTest` (6 tests) |
| Reduced-motion support app-wide | `MainActivity` reads `ANIMATOR_DURATION_SCALE`; `LocalReduceMotion` consumed by skeleton + `SlideAnimation` |
| Playback chrome for the recap: progress rail, tap-to-jump, pause/resume, auto-advance, close | `YearlyRecapPlayer.kt`; reduced motion disables auto-advance |
| Designed empty / failure / loading states for the recap, with retry | `RecapStates.kt`, `YearlyRecapViewModel`; 6 tests |
| Font integration: Plus Jakarta Sans, 5 static weights, OFL text in APK + visible in Settings | `res/font/*.ttf`, `res/raw/font_license.txt`, `Fonts.kt`, Settings → Tentang → Lisensi font |
| Cover artwork integration for the five report tracks | `res/drawable-nodpi/cover_*.png`, `ReportCovers.kt` |
| Reproducible visual harness in CI | `renderSlides` Gradle task; 9/9 renders, digest published to `ci-reports` |

### 1.2 Partially implemented

| Area | What works | What is missing |
|---|---|---|
| Data layer | `ChirootRepository` interface with 8 suspend methods, in-memory implementation, 320–650 ms simulated latency | **No backend.** There is no Supabase client, no HTTP client, no serialization. `RepositoryProvider.current` is hard-wired to `DemoChirootRepository` |
| Settings | All rows render, toggles flip, licence viewer works, Demo chip shown | Toggles are `rememberSaveable` only — they reset on process death and are not applied globally (e.g. the dark-theme switch does not drive `ChirootTheme`, which reads `isSystemInDarkTheme()` from `MainActivity`) |
| Search | Real in-memory filtering + skeleton + empty state | Searches 10 hard-coded tracks, not a catalogue |
| Yearly recap data | Model, aggregation-shaped contract, all 9 slides render from it | `DemoChirootRepository.yearlyRecap()` returns `null` by design, so the **production path always shows the empty state today**. Only the explicit PREVIEW surface shows populated slides |
| Audio playback | None | No Media3/ExoPlayer/MediaPlayer dependency anywhere; no service, no notification |

### 1.3 UI-only placeholders

| Placeholder | Location |
|---|---|
| "Putar" button on playlist detail does nothing | `PlaylistDetailScreen.kt:157` → `onClick = {}` |
| "Buka Player" on the outro slide does nothing | `YearlyRecapPlayer` is constructed with `onOpenPlayer = null` in both preview and production (`RecapHost.kt`) |
| All covers/artists/playlists/profiles | `DemoChirootRepository` literals (10 tracks, 5 playlists, 6 artists, hard-coded profile `Erland`) |
| "Mode demo" chip | Honest label for the above |

### 1.4 Not implemented

Sign-in / session, Supabase queries, playback engine, queue, favourites, downloads, offline
cache, pagination, notifications, share/export, tablet-specific layout validation, and any
`androidTest` (instrumented) suite.

---

## 2. Yearly Recap Review

### 2.1 Slide-by-slide verification

Verified against `.review/refs/yearly-0N.png` (864×1728) using the renders from **this** run
(`ci-reports:renders/`, byte sizes matching `render-digest.log`).

| # | Slide | Native render vs reference | Verdict |
|---|---|---|---|
| 1 | Hero | Vinyl discs are clipped radial gradients; headline/sub/pill match. Layout is ~3–4 % larger than reference | Good, minor scale drift |
| 2 | Minutes | Caption, MENIT baseline and 2×2 stat grid match; **copy reads "Setara 151 jam 3 menit"** while the reference reads **"163 jam 3 menit"** | **Data defect** (see §2.6) |
| 3 | Top Songs | Five rows, real covers, correct totals. Rows are narrower than reference (rows span 90 % vs 92 % of width) | Good |
| 4 | Top Artists | Header is drawn above the title/subtitle, not the reference's optical centring; row for rank 1 sits at 32.3 % of height vs 32.3 % reference. **Artist thumbnails reuse song covers positionally** (`topTracks[index].title`), so HONNE shows "Day 1" art rather than artist art | Good visually, **semantically wrong art** |
| 5 | Top Song | Poster, DAY 1 / HONNE, hairline rule + metrics match. **The reference's 10 nested band rings are collapsed into a dense 1px stripe field**: 604 rows with long dark runs vs 59 in the reference; hairline rule reaches 17 % of width per row instead of ~2.4 % | **Layout regression** |
| 6 | Words | Three persona cards, busiest-day footnote, chevron art. Correct copy | Good |
| 7 | Evolution | Four rows, deltas +66 / +66 / +59, "163 jam". Heading sits at 25 % of height vs the reference 30–32 %, and the artwork is **not blurred** where the reference has soft bokeh discs | Acceptable, drift + blur missing |
| 8 | Months | 12 bars, JAN…DES all fully visible, values above, footnote reconciled (monthly buckets sum to 9.063) | Good |
| 9 | Outro | Two ranked columns, 9.063, **"151 jam di Chiroot"** where the reference says **"163 jam"**; poster/headline spacing differs | **Data defect** |

Two defects were caught in this audit that the previous summary had marked resolved, and I am
reporting the corrected finding: **slide 2 and slide 9 disagree with the reference on app-hours**,
and **slide 5's band construction does not match the reference**.

### 2.2 Is the supplied font actually integrated?

**Yes, with one provenance caveat.**

* `Fonts/font.woff2` (27,348 B) is a WOFF2 variable font; Android cannot load WOFF2 at runtime,
  so it is instanced offline into five static TTFs (28,292–29,476 B each) — legitimate under
  SIL OFL 1.1, no Reserved Font Name.
* All five weights are declared in `PlusJakartaSans` and wired into `ChirootTypography`;
  the recap uses a dedicated `ReportType` ramp derived from cap-height measurements.
* `res/raw/font_license.txt` (4,534 B) ships in the APK and is reachable in-app
  (Settings → Tentang → Lisensi font).
* Two independent guards exist in tests: font files present/non-trivial, licence string
  contains the copyright line and OFL header, and no rendered string literal uses a codepoint
  the 229-glyph subset lacks.
* **Caveat:** the integrated font is the *subset* from the upload. Missing glyphs (`→ ★ ☆ ✓
  ▲ ▼ ◀ ▶`) are replaced by Canvas-drawn vectors, not by a second font. There is **no fallback
  font family** in the app: if a future locale or user text needs a glyph outside the subset,
  Android's system fallback silently draws it, which will look off-brand.

### 2.3 Are the supplied covers actually integrated?

**Partly — and not from the original source files.**

* Six PNGs ship in `res/drawable-nodpi/` (5 tiles 192×192 + 1 poster 430×392).
* They were **cropped out of `yearly-03.png` and `yearly-05.png`**, because
  `Reports/assets/covers/` does not exist in this checkout and no `Chiroot-Reports.zip` is
  present anywhere in the workspace (`/home/user` contains only the repo; `find` for `*.zip`
  returns nothing). `docs/ASSET_INTEGRATION.md` records this honestly.
* Consequence: the poster is an upscaled 430×392 crop displayed at 214 dp (~642 px at 3×), so
  **slide 5's hero image is visibly soft/blocky on a real phone** — this is the single most
  visible asset-quality gap.
* Mapping is by exact song title (`"day 1"`, `"harvey"`, `"smile"`, `"sweet boy"`,
  `"hymn for the weekend"`), case/whitespace insensitive; anything else falls back to a
  `MonogramTile`. No wrong-art reuse for songs — but see the artist issue in §2.1.

### 2.4 Missing assets / fallbacks

| Item | Status |
|---|---|
| `assets/covers/*` originals | **Absent from the workspace** (derived crops used instead) |
| Artist portraits | **Absent**; positional song-cover reuse is a stand-in, not a real mapping |
| Poster at ≥1× printing resolution | **Absent**; 430×392 crop upscaled to ~642 px |
| Full-glyph font build | **Absent**; 229-codepoint subset only |
| Fallback font family | **Not defined**; system fallback is implicit |
| Per-slide artwork SVG/vector sources | **Absent**; artwork is Canvas code, which is intentional and self-contained |

### 2.5 Real Supabase data vs placeholders

**No recap value in this build comes from Supabase.** The chain is:

```
YearlyRecapPlayer ← YearlyRecap model
   production path  → ChirootRepository.yearlyRecap() → DemoChirootRepository returns null
                                                       → designed empty state (by design)
   preview path     → YearlyRecap.placeholderPreview   → "PREVIEW" badge shown
   CI renders       → YearlyRecap.placeholderPreview   → test harness only
```

So the nine slides you see in `ci-reports:renders/` are rendered from **illustrative preview
data** that mirrors `yearly.html` (9.063 minutes, 3.021 plays, 477 loops, 5 tracks/artists,
163 app-hours, monthly buckets summing to 9.063). Every one of those numbers is a placeholder;
none is fetched, and none is presented to a user without the PREVIEW badge or the empty state.

### 2.6 Confirmed defect: 151 vs 163 app-hours

`OutroSlide` composes:

```kotlin
"TAHUN ${recap.year} · ${recap.totalListeningHours} jam di Chiroot · ..."
```

`totalListeningHours` is `totalListeningMinutes / 60` = 9063 / 60 = **151**. The reference
outro prints **163 jam**, which is `totalAppMinutes / 60` (9780 / 60 = 163). Slide 7 correctly
uses `totalAppMinutes`; slide 2's lead copy correctly uses listening time (151 jam 3 menit).
So slide 9 is the only place that mislabels listening time as "di Chiroot" (in-app time).

`ReportAssetsTest` asserts `preview.totalAppHours == 163` but never asserts what the outro
*renders*, so the regression passes CI. The render harness captures it visually — which is why
it was found here — but nothing fails the build.

---

## 3. Testing Results

### 3.1 Unit tests

* CI step `Unit tests` → **success** (`./gradlew testDebugUnitTest --stacktrace`).
* Failure reporter printed **`reported 0 failing test(s)`**; no `::error` annotations were
  emitted for tests. The only two annotations on the check run are a Node.js-20 deprecation
  warning and `notice: visual harness :: 9 slide renders produced`.
* Test method count in the tree at `8514c99`: **57** `@Test` methods across 8 classes:

| Class | Tests | Covers |
|---|---|---|
| `RecapScheduleTest` | 9 | 23:56 WIB open/close, 3-day length, single open window, labels |
| `YearlyRecapDataTest` | 11 | formatting, monthly buckets, listening vs app time, empty honesty |
| `YearlySlideOrderTest` | 6 | 9 slides, order, durations, non-advancing final slide, a11y titles |
| `YearlyRecapViewModelTest` | 6 | ready/empty/failure/retry/outside-window/year selection |
| `NumberFormatTest` | 4 | Indonesian dot separators, clamped percentages |
| `ReportAssetsTest` | 8 | cover mapping, preview totals, deltas, busiest-day format |
| `FontCoverageTest` | 4 | no unsupported glyph in rendered literals, fonts + licence present |
| `SlideRenderTest` | 9 | the visual harness (renders only when the flag is set) |

**Caveat worth stating plainly:** 56 of those run in the `testDebugUnitTest` task and the 9
harness methods run in the separate `renderSlides` task. The harness methods *return early*
unless `chiroot.renderSlides=true`, so in the unit-test task they are counted as passing while
asserting nothing. Functional logic is genuinely covered; the visual layer is not asserted,
only photographed.

### 3.2 Build

* CI step `Assemble debug APK` → **success**; `chiroot-debug-apk` = 10,080,773 B.
* `Render recap slides` task → `BUILD SUCCESSFUL in 16s`, Robolectric 14 offline jar
  (150,646,262 B) resolved from cache.
* No Kotlin compile warnings were promoted to errors; no lint/`detekt` gate exists in this
  workflow.

### 3.3 Render verification

* `HARNESS_AFTER rendered=1` for all nine; `HARNESS_RENDERED=...<name>.png` with sizes:

| Render | Bytes | Render | Bytes | Render | Bytes |
|---|---|---|---|---|---|
| 01-hero | 524,351 | 04-top-artists | 1,098,982 | 07-evolution | 573,496 |
| 02-minutes | 441,580 | 05-top-song | 952,885 | 08-months | 147,226 |
| 03-top-songs | 276,984 | 06-words | 162,268 | 09-outro | 622,401 |

* JUnit XML: `suite tests=9 failures=0 errors=0 skipped=0 time=7.578`.
* I re-fetched all nine from `ci-reports` and matched byte sizes to the digest before judging
  them; two files in my earlier working folder were stale, so the audit above uses only
  digest-matching files.

### 3.4 Known limitations of Robolectric rendering

1. **Not a device.** The harness hosts a `ComposeView` in a Robolectric `ComponentActivity`,
   measures at 1080×2160, pumps 8 looper frames and blits via `view.draw(Canvas)`. It bypasses
   the real WindowManager, insets, and hardware composition.
2. **Animations are frozen.** Slides are rendered with `SlideAnimation(reduceMotion = true)`, so
   the PNGs show the *settled* state. Entrance choreography, stagger, counter roll-up and the
   artwork reveal are **never visually verified**.
3. **No chrome in the PNGs.** The harness renders slide bodies only; the progress rail, footer
   (`TAP / → UNTUK LANJUT`), close/pause glyphs and the PREVIEW badge come from
   `YearlySlideFrame` and are absent from all nine images. The reference PNGs *do* include
   chrome, so "compare side by side" is not like-for-like at the top and bottom of each frame.
4. **No raster shadow/blur fidelity.** Compose blur/shadow effects under Robolectric differ from
   Skia on device — relevant to slides 5, 7, 9, where the reference shows soft bokeh.
5. **Single density, single size.** Only `w360dp-h720dp-xxhdpi` is exercised. No `sw600dp`
   tablet qualifier, no font-scale 1.3/2.0 run, no landscape.
6. **Synthetic input absent.** No touch, no gesture, no back-press, no lifecycle churn.
7. **Non-blocking by design.** The render step is `continue-on-error: true`, so a broken visual
   layer still yields a green pipeline. That is why slide 5 and slide 9 regressions reached this
   report instead of failing CI.

### 3.5 Remaining physical-device requirements

None of the following has been done, and none should be claimed as done:

* Install the APK on a real phone (API 34+) and walk all five destinations.
* Verify the 23:56 WIB gate with the device clock moved to 23:55 / 23:57 on 31 Dec and 3 Jan.
* Verify auto-advance timing against the 5600–9000 ms durations, plus pause, resume, rail jump.
* Verify reduced motion by enabling Developer options → Animator duration scale = 0.
* Verify font rendering at 1.3× and 2.0× system font scale; check for clipping in the hero,
  the 2×2 stat grid and the month labels.
* Verify tablet (`sw600dp`) layout — the code has `BoxWithConstraints` branches but they have
  never been seen on a real screen.
* Verify insets on a notch/cutout device and with gesture navigation.
* Verify the APK's visual quality of the upscaled poster, which will look worse on device than
  in the 1080-px render.

---

## 4. Data & Backend Gaps

No schema, migration, or RLS change was made or is proposed here.

### 4.1 Missing Supabase integration

| Gap | Detail |
|---|---|
| No client | No `supabase-kt`, Ktor, Retrofit, OkHttp or serialization dependency. `coil-compose` is declared in the version catalogue but **not used by any source file** |
| No auth | No sign-in, no session, no token refresh; profile is a hard-coded literal |
| No queries | `ChirootRepository` has 8 methods and one implementation, `DemoChirootRepository` |
| No config | No URL/key plumbing, no `BuildConfig` fields, no secret handling path (correctly, nothing secret is in the repo) |
| No cache | No Room/DataStore; nothing persists across process death |

### 4.2 Missing data mappings / API dependencies

| Contract field | Consumer | Gap |
|---|---|---|
| `totalListeningMinutes`, `totalPlays`, `totalLoops`, `totalAppMinutes` | slides 1,2,7,9 | No aggregation source; event model for listening sessions and app sessions is unverified in the backend |
| `monthlyMinutes[]` | slide 8 | Needs a per-month rollup, with a documented month boundary in WIB |
| `topTracks[]` / `topArtists[]` (`rank`, `plays`, `listeningMinutes`, `loops`, `shareOfListeningPercent`) | slides 3,4,5,9 | No ranking query; tie-breakers undefined |
| `coverUrl` | covers | Present in the model, **ignored by the UI** (local drawables win). No image loader wired |
| `busiestDay` | slide 6 | Needs daily aggregation |
| `personaLabels[]` | slide 6 | Rules for NIGHT OWL / MARATHONER / RESIDENT are explicitly **unverified** — `docs/YEARLY_REPORT_DATA_CONTRACT.md` §5 says not to ship them until derived from `report.js` |
| `previousYear` | slide 7 deltas | Needs a second year of aggregates; deltas must render `—`, not a fabricated number |
| `isCompleteYear` | — | Field exists, **zero consumers**; the UI cannot tell a partial year from a complete one |
| `generatedAt` | — | Zero consumers |
| `hasEnoughData` | empty state | Implemented correctly, but the threshold is not defined by any backend |
| `accountId` | cache keying | Required by the contract (§6.5) for per-account cache isolation; no cache exists yet |

### 4.3 Open contract gaps carried from earlier docs

`original/report.js` and `original/Main.html` are still absent, so loop definition, persona
rules, percentile and tie-breakers remain unverified proposals (G1, G2). `png/yearly-01..09.png`
**are** now available and were used, which closes G5. G3 (covers) and G4 (font) were closed by
deriving assets from the renders and the `Fonts/` upload respectively.

---

## 5. Final Recommendations

### 5.1 Prioritised remaining work

**P0 — correctness and honesty (do before any demo to a stakeholder)**

1. Fix slide 9 to print `totalAppHours` ("163 jam di Chiroot") and slide 2's lead to stop
   implying app time; add a render-level assertion so the two slides can never disagree again.
2. Fix slide 4's artist artwork: stop reusing `topTracks[index]`; render the monogram tile (or
   real artist art once supplied) so HONNE is not shown with "Day 1" cover art.
3. Make the visual harness fail the build on a pixel-regression threshold instead of
   `continue-on-error`, or at minimum assert copy strings per slide.

**P1 — fidelity**

4. Rebuild slide 5's band stack to the reference's ~10 nested rings; the current field of
   vertical stripes is the largest remaining divergence.
5. Add the frame chrome (rail, footer, close/pause) to the harness renders so comparison is
   like-for-like, then normalise the 2–5 % scale drift on slides 1, 4, 7.
6. Restore the soft bokeh blur on slides 7 and 9.
7. Obtain the original cover files (or a ≥3× poster crop) to remove the upscaled poster.

**P2 — platform confidence**

8. Add an `androidTest` suite and run it on a Firebase Test Lab or a self-hosted emulator matrix
   (phones `sw360dp`, tablet `sw600dp`, font scale 1.3 / 2.0).
9. Persist settings (DataStore) and actually apply the theme toggle.
10. Wire `onOpenPlayer` so "Buka Player" and "Putar" navigate somewhere real.

**P3 — backend**

11. Implement `SupabaseChirootRepository` behind the existing interface; no composable changes.
12. Define and validate the yearly aggregation RPC/view (read-only from the client), key the
    cache on `accountId + year`, clear on sign-out.
13. Close contract gaps G1/G2 before shipping persona labels or percentiles.

### 5.2 Suggested next development phase

**Phase 3 — Backend Integration & Device Certification**, in that order:

* **Phase 3A (1 sprint):** read-only Supabase repository + auth + real recap aggregation, with
  the existing 9 slides untouched. Success = the production path renders real numbers and the
  empty state still appears when `hasEnoughData == false`.
* **Phase 3B (parallel, small):** the P0/P1 visual corrections above, gated by a
  failing-on-regression harness.
* **Phase 3C:** device/emulator certification matrix and screenshot baselines per density.
* **Phase 4:** playback engine (Media3) — deliberately out of scope until the data layer is real.

Do not start the Rust engine work; nothing here blocks on it, and the recap surfaces are still
fed by placeholder data.

---

## Summary judgement

The **UI and design system are genuinely built** — 7,528 lines of Kotlin, five destinations,
a real skeleton system, a native nine-slide recap with working timing, gating, reduced motion
and designed empty states, plus a reproducible visual harness in CI.

The **product is not functionally complete**: there is no backend, no auth, no audio, and the
production recap always shows the empty state because the demo repository intentionally returns
`null`. The recap renders you can inspect are preview data, clearly badged in-app.

Two visual/data defects survived to this commit (outro 151 vs 163, slide 5 band stack), one
semantic asset defect exists (artist art borrowing song art), and the poster is an upscale —
all fixable, none of them CI-failing today.
