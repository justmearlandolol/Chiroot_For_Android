# Chiroot Android — Home-Screen Widget Specification

> **Status: specification only.** Widgets are NOT implemented in the Phase 1
> Kotlin foundation task. This document defines the intended concepts so a
> future implementation stays consistent with the app's black-and-gold design
> system. No widget code, receivers, or `AppWidgetProvider` exist yet.

## Design principles

- Match the app identity: near-black surfaces, gold (`#F5C542`) accent,
  warm-white text, muted gray secondary text. No purple.
- Widgets must never imply playback works before the playback engine exists.
  Until then, widgets (when built) should show collection/library shortcuts
  and a clearly inert "preview" state, or be deferred until playback lands.
- Respect `minSdk 26` widget APIs (`RemoteViews`, `AppWidgetProvider`,
  `Glance` is an option for Compose-based widgets on newer APIs).
- All widget actions must deep-link into the app (`id.chiroot.android`)
  rather than performing actions in the widget process.

## Concepts

### Compact (1×1 / 2×1)

- Chiroot mascot logo artwork on a lime `#D7EF86` tile (tap → open app Home).
- Optional: "Now playing (preview)" line with track title/artist and a
  disabled-looking play affordance until playback exists.
- Minimum touch target 48dp for the whole tile.

### Medium (2×2 / 4×2)

- Header row: logo mark + "Chiroot" + crate name.
- Current sample/real track title, artist, album, fake/real progress bar.
- Play/pause + next buttons (deep-link to app; inert until playback exists).
- Shortcut row: Home, Discover, Library (deep links).

### Expanded (4×3+)

- Medium layout plus a short playlist list (3–5 rows: cover placeholder,
  title, song count) with tap-to-open playlist deep links.
- Optional "Jump back in" horizontal strip on wide widgets.
- Respects dark/light widget themes via `RemoteViews` color resources or
  Glance `ColorProvider`.

## Data & refresh

- Widgets read from the same local repositories as the app (DataStore
  preferences + future collection repository). No direct Supabase access
  from the widget process.
- Refresh via `WorkManager` periodic work or `AppWidgetManager.notifyAppWidgetViewDataChanged`
  when the collection changes; keep refresh cheap and battery-friendly.

## Future implementation checklist

1. Decide RemoteViews vs Glance (Glance preferred for new work).
2. Add `res/xml/chiroot_widget_info.xml` + provider/receiver.
3. Deep links: `chiroot://home`, `chiroot://playlist/{id}`.
4. Add widget preview images (`android:previewImage` / `previewLayout`).
5. Gate widget availability on playback engine readiness if showing controls.
