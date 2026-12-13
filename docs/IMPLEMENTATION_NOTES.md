# Chiroot Android — Implementation Notes

Phase 1: Kotlin + Jetpack Compose foundation and navigable UI scaffold.
No real playback, no backend calls, no Rust, no home-screen widgets.

## Repository findings (before implementation)

- The repository contained only a `README.md` ("# Chiroot_For_Android") on `main`.
  No existing package name, Gradle/AGP/Kotlin versions, modules, CI, or signing
  setup existed, so the project was created from scratch following standard
  Android conventions.
- Reference material: `AI_AGENT_PROMPT.txt` (v1.0) plus five website Settings
  screenshots (`chiroot.my.id/Main.html`). The screenshots define the Settings
  information architecture; the prompt defines the black-and-gold adaptation
  (the website's purple accent is intentionally NOT used in the app).

## Toolchain (pinned, compatible)

| Component | Version |
|---|---|
| Gradle (wrapper) | 8.7 |
| Android Gradle Plugin | 8.5.2 |
| Kotlin | 2.0.20 |
| Compose BOM | 2024.09.03 (Compose 1.7.2, Material3 1.3.1) |
| compileSdk / targetSdk | 34 |
| minSdk | 26 |
| Java | 17 |
| Navigation Compose | 2.8.0 |
| DataStore Preferences | 1.1.1 |
| Robolectric | 4.13 |

Single `:app` module (the repo had no multi-module structure to preserve).
Package: `id.chiroot.android`. Application ID: `id.chiroot.android`.

## Architecture

```
app/src/main/java/id/chiroot/android/
├── MainActivity.kt            # edge-to-edge, collects preferences, applies theme
├── ChirootApp.kt              # root composable (testable without an Activity)
├── di/AppGraph.kt             # manual DI graph (production wiring)
├── core/
│   ├── model/Models.kt        # Track, Playlist, UserProfile, preferences, session/admin states
│   ├── designsystem/          # Color, Theme, Type, Dimens (black-and-gold tokens)
│   ├── navigation/            # routes, NavHost, adaptive window size class
│   ├── session/               # SessionRepository, AdminAccessRepository (+ production impls)
│   ├── settings/              # SettingsRepository (DataStore, local only)
│   └── data/sample/           # SampleData — PREVIEW data only, clearly marked
├── ui/components/             # ChirootScaffold, MiniPlayer, cards, rows, dialogs, logo
└── feature/
    ├── home/  discover/  playlist/  library/  search/  settings/
app/src/debug/...              # DEBUG-ONLY preview repositories + AppGraph
```

Manual DI (no Hilt in this phase). `AppGraph` lives in per-variant source
sets (`src/debug` wires preview repositories; `src/release` wires production
repositories), so exactly one graph is compiled per variant and release builds
never contain demo identity or demo admin privileges.

## Screens

- **Home** — greeting, "Jump back in" playlist cards, "Recently played" rows.
- **Discover** — category filter chips + adaptive playlist grid.
- **Playlist list** (`playlists`) — all playlists, reached from Library "See all".
- **Playlist detail** (`playlist/{id}`) — header, Play-all placeholder, track list.
- **Library** — your playlists, Liked songs (empty state), Downloads (empty state).
- **Search** — local filter over sample data; empty/no-results states.
- **Settings** — exactly four top-level sections (tabs), mirroring the website:

### A. Akun
Banner placeholder + "Edit Banner", avatar + name + email, "Edit Profile",
"Switch Account", "Log Out" (confirmation dialog), bio, and **Device Sign-In**
card ("Open Camera" / "Choose QR Image"). All actions are placeholders:
no camera/media permissions are requested and no login is performed.
Signed-out state shows a "You're signed out" card instead of a profile.

### B. Personalization
- **Background & Appearance**: Dark / Light / System selector (functional,
  persisted locally via DataStore; Dark is the design target).
- **Playback**: Player Mode segmented control (Gramophone / Cover Art),
  "Cover Art in Player" switch, "Auto Play" switch (all functional local prefs).
- **Disable Preloader** switch ("Skip the optional intro animation…").

### C. Data & Backup
- **Collection Backup**: Export ZIP / Import ZIP with confirmation dialogs.
- **Danger Zone** (red): "Reset Entire Crate" with destructive confirmation.
- Placeholder only: nothing is exported, imported, or deleted.

### D. Tentang
About Chiroot card (logo mark, `v1.0.0 (Android)`, credits: Developer
Arlando D.A; Website Designer Mancaw | Figma; Illustrator Nuclear | Open Source
Audio Player; Special Thanks ChirootDevTeam) and an **Admin Studio** card that
is rendered ONLY for `AdminAccessState.VerifiedAdmin`. Production reports
`Unknown`, so the entry is hidden. Admin Studio / Admin Panel remain
website-only; buttons open placeholder dialogs.

## Adaptive navigation

- Phone (< 840dp): bottom `NavigationBar` with Home, Discover, Search,
  Library, Settings + persistent mini-player above it.
- Tablet (≥ 840dp): `NavigationRail` + mini-player above content.
- Nested routes (playlist list/detail) highlight Library in the nav.

## Mini-player

Persistent visual placeholder (sample track "Harvey — Her's • 1924" from the
website screenshot). Play/pause only toggles its own icon; progress is fixed.
Semantics announce that playback is not available yet.

## Design system

Near-black backgrounds/surfaces, gold (`#F5C542`) primary accent, warm-white
text, muted gray secondary text, red only for destructive/logout states.
No purple, no glassmorphism, no excessive gradients. Central tokens in
`core/designsystem/` (colors, typography, spacing/radii). Light theme tokens
exist so Light/System modes are fully functional, with Dark as the target.

## Logo & launcher icon

The Chiroot mascot artwork (black starburst with eyes on lime `#D7EF86`)
is the app logo: adaptive launcher icon uses the lime as background color
with a safe-zone-scaled PNG foreground; pre-26 devices get density-scaled
PNG mipmaps (mdpi–xxxhdpi) with the artwork baked in. The same artwork is
shown in-app (`ChirootLogoMark`, `drawable-nodpi/chiroot_logo.png`) on the
Settings Akun avatar and the About Chiroot card. The in-app UI palette stays
black-and-gold; the lime appears only in the logo artwork itself.

## Accessibility

Content descriptions on icons/nav, 48dp minimum touch targets for icon
buttons, scalable text (sp), radio-button semantics on the theme selector,
and empty/loading/error-style placeholder states.

## Tests

- Unit: `SettingsViewModelTest` (preference updates, default state),
  `WindowSizeClassTest` (adaptive breakpoints), `SampleDataTest` (lookups/search).
- Robolectric Compose smoke tests: `AppLaunchTest` (launch, bottom nav,
  Settings tabs, Library sections).
- Instrumented: `AppLaunchInstrumentedTest` (device/emulator).

## CI

`.github/workflows/android.yml` runs on push and pull requests: JDK 17,
Android SDK (platform 34), `./gradlew testDebugUnitTest assembleDebug
assembleDebugAndroidTest`, and uploads the debug APK as a workflow artifact.
No release build, no Play Store publishing, no signing secrets.

## Build instructions

```bash
./gradlew testDebugUnitTest assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Implemented vs placeholder

| Area | Status |
|---|---|
| App shell, theme (Dark/Light/System), adaptive nav | Implemented |
| Home/Discover/Playlist/Library/Search screens | Implemented (sample data) |
| Settings IA (4 sections) + local preferences | Implemented |
| Mini-player | Visual placeholder only |
| Playback (audio) | Not implemented |
| Auth / Device Sign-In QR | Placeholder UI only; no permissions requested |
| Export/Import ZIP, Reset Crate | Confirmation/placeholder UI only |
| Admin Studio | Hidden in release; website-only placeholder in debug preview |
| Supabase / backend | Untouched (no schema, RLS, or data changes) |
| Rust engine | Not implemented (planned later) |
| Home-screen widgets | Not implemented (see `docs/WIDGET_SPEC.md`) |

## Known limitations

- UI copy is inline in composables; extract to `strings.xml` in a later pass.
- Sample data is hardcoded in `SampleData` (marked preview-only).
- No real artwork: covers are deterministic color placeholders.
- Instrumented tests compile in CI but need a device/emulator to execute.
- Release signing is not configured (debug builds only in this phase).
