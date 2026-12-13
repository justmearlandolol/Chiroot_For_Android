# Chiroot for Android

Native Kotlin + Jetpack Compose client for Chiroot: a black-and-gold record player
for people who still listen to albums.

This repository implements **Phase 2 — Frontend Refinement**:
mature UI across five destinations, a reusable skeleton loading system, and a
**yearly-only** recap rendered natively (no WebView).

---

## What's inside

```
app/src/main/java/com/chiroot/android/
├── MainActivity.kt                 # edge-to-edge entry, reduce-motion from system scale
├── core/time/RecapSchedule.kt      # 23:56 WIB 31 Dec → 3-day availability window
├── data/
│   ├── model/                      # Media + YearlyRecap contract models, LoadState
│   └── repository/                 # ChirootRepository seam + in-memory demo implementation
├── feature/
│   ├── shell/                      # 5-destination app shell + bottom bar
│   ├── home/ discover/ search/     # Phase A surfaces
│   ├── playlist/ library/ settings/
│   └── recap/yearly/               # 9 native recap slides + player + chrome + artwork
└── ui/
    ├── theme/                      # black-and-gold palette, type scale
    └── components/                 # Skeleton system, media components, number formatting
```

Docs:

| Document | Contents |
|---|---|
| [docs/FRONTEND_REFINEMENT.md](docs/FRONTEND_REFINEMENT.md) | Phase A scope, identity, responsive rules, honesty rules |
| [docs/SKELETON_LOADING_SPEC.md](docs/SKELETON_LOADING_SPEC.md) | Skeleton geometry, state model, a11y, motion |
| [docs/YEARLY_RECAP_SPEC.md](docs/YEARLY_RECAP_SPEC.md) | 9 slides, interaction, motion, a11y, typography license path |
| [docs/YEARLY_REPORT_DATA_CONTRACT.md](docs/YEARLY_REPORT_DATA_CONTRACT.md) | Shared yearly data contract (Android + website) |

## Yearly recap availability

The recap unlocks at **23:56 WIB on 31 December** and stays available for **exactly
3 days** (until 23:56 WIB on 3 January). Outside that window the entry disappears
from Home, Library, and Settings. There is no monthly recap anywhere in the app and
no sixth bottom-navigation item.

`RecapSchedule` owns the rule and is covered by unit tests; the year is derived from
the clock, never hardcoded.

## Build

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

CI: `.github/workflows/android-ci.yml` runs tests, builds the debug APK, and uploads
both the APK and the JUnit report as artifacts.

## Design preview

`preview/yearly-recap.html` is an offline mirror of the nine recap slides for quick
visual review (tap right to advance, left to go back, Space to pause, ← → to
navigate). It is a design aid only; the shipped report is the Compose implementation.

## Honesty guardrails

- Demo content is labeled **MODE DEMO**; recap data returns an empty state instead of
  invented statistics.
- Playback actions state that no audio engine is wired yet — there is no fake
  mini-player.
- Destructive settings rows are disabled with a visible reason.
- No Supabase schema, RLS, or policy changes are made by this app.
