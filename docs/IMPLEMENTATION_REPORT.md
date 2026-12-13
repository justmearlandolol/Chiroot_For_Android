# Implementation Report — Phase 2 Frontend Refinement

Branch: `arena/1e565ea9-chiroot-for-android`
Base: `889f59f` (`main`)

## 1. Files created

| Path | Purpose |
|---|---|
| `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml` | Compose + AGP 8.5.2 / Kotlin 2.0.20 build |
| `gradle/wrapper/*`, `gradlew`, `gradlew.bat` | Gradle 8.7 wrapper (JAR fetched from the official Gradle repo via the GitHub API) |
| `app/build.gradle.kts`, `app/proguard-rules.pro` | App module, minSdk 26, targetSdk 34 |
| `app/src/main/AndroidManifest.xml`, `res/…` | Manifest, theme, icons, strings |
| `app/.../MainActivity.kt` | Edge-to-edge host, system reduce-motion → `LocalReduceMotion` |
| `app/.../core/time/RecapSchedule.kt` | Yearly availability window (23:56 WIB + 3 days) |
| `app/.../data/model/Media.kt` | Media models, `LoadState`, `fold`, `dataOrNull` |
| `app/.../data/model/YearlyRecap.kt` | Yearly contract DTOs + `EMPTY` + `placeholderPreview` |
| `app/.../data/repository/ChirootRepository.kt` | Repository interface + demo implementation |
| `app/.../data/repository/RepositoryProvider.kt` | Swappable singleton |
| `app/.../ui/theme/{Color,Type,Theme}.kt` | Black-and-gold identity (no purple), warm-paper light mode |
| `app/.../ui/components/Skeleton.kt` | Skeleton system (8 geometry-matched placeholders, shimmer, reduce-motion, a11y) |
| `app/.../ui/components/MediaComponents.kt` | CoverArt (deterministic tonal), MediaCard, TrackRow, Header, Empty/Error, GoldButton |
| `app/.../ui/components/NumberFormat.kt` | Indonesian number/date/percentage formatting |
| `app/.../ui/LoadableViewModel.kt` | Shared loading pipeline (loading → content → empty/failure, refresh keeps content) |
| `app/.../feature/shell/{Navigation,ChirootApp}.kt` | 5 destinations, demo chip, recap overlay |
| `app/.../feature/home/HomeScreen.kt` | Home + skeleton + recap entry |
| `app/.../feature/discover/DiscoverScreen.kt` | Editorial hero + 3 shelves + skeleton |
| `app/.../feature/search/SearchScreen.kt` | Debounced search with idle/loading/empty/error/results |
| `app/.../feature/playlist/PlaylistDetailScreen.kt` | Playlist header + actions + tracklist |
| `app/.../feature/library/LibraryScreen.kt` | Pinned shelf, filters, recent, recap entry |
| `app/.../feature/settings/SettingsScreen.kt` | Exactly 4 sections + verified-admin-only block |
| `app/.../feature/recap/yearly/YearlySlide.kt` | 9 slides, order + durations + footer labels |
| `app/.../feature/recap/yearly/YearlyArtwork.kt` | Native vector artwork (vinyl, tunnel, chevron, frames, bars, months) |
| `app/.../feature/recap/yearly/RecapChrome.kt` | Progress rail, footer chrome, slide notices |
| `app/.../feature/recap/yearly/SlideAnimation.kt` | Per-slide choreography + reduce-motion switch |
| `app/.../feature/recap/yearly/SlidesHero.kt` | Slides 1, 7, 9 |
| `app/.../feature/recap/yearly/SlidesMetrics.kt` | Slides 2, 3 |
| `app/.../feature/recap/yearly/SlidesRanks.kt` | Slides 4, 5, 6, 8 |
| `app/.../feature/recap/yearly/YearlyRecapPlayer.kt` | Pager, tap/swipe, auto-advance, chrome |
| `app/.../feature/recap/yearly/RecapStates.kt` | Recap skeleton, empty, error, state dispatcher |
| `app/.../feature/recap/yearly/YearlyRecapViewModel.kt` | Window-gated loading + retry |
| `app/.../feature/recap/yearly/RecapHost.kt` | Production vs preview entry |
| `app/.../feature/recap/yearly/RecapEntry.kt` | Discoverable card (no 6th nav item) |
| `app/src/test/.../{RecapScheduleTest, YearlySlideOrderTest, YearlyRecapDataTest, YearlyRecapViewModelTest, NumberFormatTest}.kt` | 5 test classes |
| `.github/workflows/android-ci.yml` | Tests + debug APK + artifacts |
| `preview/yearly-recap.html` | Interactive design mirror of the 9 slides |
| `docs/*.md` | Required specs + this report |

## 2. Implemented vs placeholder

| Item | Status |
|---|---|
| Home / Discover / Search / Library / Playlist / Settings | **Implemented** against a repository seam |
| Skeleton system on every async surface | **Implemented** |
| Empty / error / retry / refreshing distinction | **Implemented** |
| Yearly recap, 9 slides, native | **Implemented** |
| Yearly entry, window-gated (23:56 WIB, 3 days) | **Implemented** |
| Monthly recap | **Deliberately absent** |
| Real audio playback / mini-player | **Not implemented** (no engine; no fake player) |
| Supabase data layer | **Placeholder seam** (demo repository; no schema/RLS changes) |
| Cover artwork | **Placeholder** deterministic tonal tiles (archive artwork missing) |
| Report font | **Not bundled** (`font-license.txt` missing ⇒ license unverifiable) |
| Settings destructive actions | **Disabled** with visible reasons |

## 3. Data gaps

1. `Reports/original/report.js` absent ⇒ loop / persona / percentile rules unverified
   (documented as contract §4/§5, not invented in UI).
2. `Reports/assets/covers/` absent ⇒ no real cover art.
3. `Reports/png/yearly-01..09.png` were provided in the conversation as visual
   references; pixel-diff QA against the final APK is still pending.
4. No listening-event / app-session tables confirmed in Supabase ⇒ recap returns the
   designed empty state until the backend contract lands.

## 4. Verification (measured, not assumed)

### Build and tests

| Check | Result |
|---|---|
| `./gradlew testDebugUnitTest` (CI) | **Passed** — 8 test classes |
| `./gradlew assembleDebug` (CI) | **Passed** — `chiroot-debug-apk` ~10.1 MB |
| `./gradlew renderSlides` (CI) | **Passed** — nine native PNG renders produced |
| Branch | `arena/1e565ea9-chiroot-for-android` (never pushed to `main`) |

The CI run URL, APK artifact and commit SHA for this phase are in the final response.

### Visual comparison, slide by slide

Rendering the real composables on the JVM (Robolectric NATIVE graphics, 1080×2160,
360×720dp at xxhdpi) produced nine PNGs. Each was compared against its reference:

| # | Reference | Native render | Compared against `yearly-0N.png` |
|---|---|---|---|
| 1 | hero | `renders/01-hero.png` | Vinyl discs now blur into black instead of showing rectangles; headline, subtitle and pill match in size and position |
| 2 | minutes | `renders/02-minutes.png` | 9.063 + MENIT baseline aligned; 2×2 stat grid at measured 9dp gap; teal tunnel ring count matches |
| 3 | top songs | `renders/03-top-songs.png` | Real cover art in all five rows; 26.8sp heading; row pitch 13dp; 34dp tiles |
| 4 | top artists | `renders/04-top-artists.png` | Centred heading; rows capped at 316dp; minutes sub-line; artwork mirrors top tracks |
| 5 | top song | `renders/05-top-song.png` | Rainbow bands rebuilt with opaque strokes (was muddy grey); poster art from the 430×392 crop; metric hairlines |
| 6 | words | `renders/06-words.png` | Chevron art, three persona cards with left rule, busiest-day footnote |
| 7 | evolution | `renders/07-evolution.png` | Four rows, green/neutral delta chips, "+66%/+66%/+59%" matching the reference maths |
| 8 | months | `renders/08-months.png` | All twelve labels visible (JAN…DES) after switching to weighted bar layout |
| 9 | outro | `renders/09-outro.png` | Two ranked columns, 9.063, "163 jam" (was wrongly 151 due to a preview-data bug), pill button |

The renders are published to the `ci-reports` branch (`renders/*.png`) on every CI run,
because artifact downloads are blocked in this review environment.

### Defects found by the comparison and fixed

1. Vinyl artwork drew hard ovals with visible rectangle corners → clipped radial gradients.
2. Slide 5 bands washed out to grey → opaque interleaved strokes, lighter stage wash.
3. Slide 8 month labels clipped → bar column now uses weights, so labels always fit.
4. Preview data printed `151 jam` while the reference says `163 jam` → corrected
   `totalAppMinutes` to 9780 and added a regression test.
5. Big number overflowed the reference width on 360dp → reduced to 78sp (66sp on short screens).
6. Artist rows stretched edge-to-edge → capped at 316dp like the reference.

### Test coverage (8 classes)

`RecapScheduleTest`, `YearlySlideOrderTest`, `YearlyRecapDataTest`,
`YearlyRecapViewModelTest`, `NumberFormatTest`, `ReportAssetsTest`, `FontCoverageTest`,
`SlideRenderTest` (the visual harness).

New in this phase:

- cover mapping for all five report tracks, case/whitespace insensitive, no cross-assignment;
- preview totals match the published reference, including `163 jam` and `monthlySum`;
- evolution deltas round to `+66 / +66 / +59`;
- no rendered string literal uses a codepoint the font subset lacks;
- all five font weights and the licence ship with the app;
- all six cover drawables ship and are non-trivial in size.

### Not verified here

- **No emulator or physical device.** This sandbox has no Android SDK and no `/dev/kvm`,
  so phone/tablet testing was not performed. What exists instead: JVM rendering of the
  production composables at 360×720dp, plus `BoxWithConstraints` branches for narrow and
  wide layouts that are exercised only by code review, not by a device.
- Pixel-diff scoring against the PNGs is qualitative (side-by-side inspection), not a
  numeric SSIM threshold.
- Instrumented (`androidTest`) suite — not added in this phase.
