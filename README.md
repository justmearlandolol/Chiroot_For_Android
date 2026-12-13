# Chiroot for Android

Native Android rebuild of Chiroot — Kotlin + Jetpack Compose foundation and
navigable UI scaffold (Phase 1). Black-and-gold design system, adaptive
phone/tablet navigation, and a Settings screen mirroring the Chiroot website
(Akun, Personalization, Data & Backup, Tentang).

> Phase 1 scope: UI scaffold only. No real playback, no backend/Supabase
> changes, no Rust engine, no home-screen widgets yet. See
> [`docs/IMPLEMENTATION_NOTES.md`](docs/IMPLEMENTATION_NOTES.md) for what is
> implemented vs placeholder, and [`docs/WIDGET_SPEC.md`](docs/WIDGET_SPEC.md)
> for the widget concepts.

## Build

Requires JDK 17 and the Android SDK (platform 34).

```bash
./gradlew testDebugUnitTest assembleDebug
# Debug APK: app/build/outputs/apk/debug/app-debug.apk
```

CI (`.github/workflows/android.yml`) builds the debug APK and runs unit tests
on every push and pull request, uploading the APK as a workflow artifact.

## Project layout

- `app/` — single-module Android app (`id.chiroot.android`)
- `core/designsystem` — black-and-gold theme tokens
- `core/navigation` — routes + adaptive navigation (bottom bar / rail)
- `feature/*` — Home, Discover, Playlist, Library, Search, Settings
- `docs/` — implementation notes + widget specification
