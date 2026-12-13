# Frontend Refinement (Phase 2)

Native Kotlin + Jetpack Compose refinement of the Chiroot Android app: five
destinations, the reusable skeleton system, and the yearly-only recap.

> **Repository note.** The task named an existing Kotlin/Compose foundation to
> continue. The repository contained only `README.md` at the initial commit, so the
> Compose foundation below is scaffolded **to the brief's architecture** (single
> `app` module, Compose-only, Material 3, black-and-gold theme, no WebView). The
> refinement rules — identity, IA, skeleton behavior, yearly-only recap — are
> applied exactly as specified. Nothing existing was rewritten or discarded.

## 1. Scope as built

| Area | State |
|---|---|
| Home | Implemented: recap entry (window-gated), continue-listening hero, made-for-you shelf, recent list |
| Discover | Implemented: editorial hero + three shelves |
| Search | Implemented: debounced query, idle/loading/empty/error/result states |
| Playlist list & detail | Implemented: detail with header, actions, tracklist. No separate list screen needed — Library covers it |
| Library | Implemented: pinned shelf, three filters (Playlist / Artis / Terakhir), second recap entry |
| Settings | Implemented: exactly 4 sections — Akun, Personalization, Data & Backup, Tentang |
| Skeleton system | Implemented: reusable, geometry-matched, reduced-motion aware |
| Yearly recap | Implemented: 9 native slides, no WebView |
| Monthly recap | **Not implemented, by design** |
| Mini-player | **Not rendered**: no real playback engine in this phase, so no decorative player |
| Bottom nav | Exactly 5 destinations; recap is never a 6th item |

## 2. Identity rules

- Surfaces: near-black `#08080A`, elevated `#101012`, card `#17171A`.
- Type: warm white `#F6F1E7`, muted `#9C978C`, tertiary `#6E6A62`.
- Accent: gold `#E9B949` / `#F6CE72`; destructive `#E0644F`.
- **No purple/violet anywhere in app chrome.** The yearly recap artwork keeps the
  published report palettes (slide 4 is violet on purpose, it is licensed report
  artwork, not app branding).
- Light mode exists as a warm-paper variant so the Settings toggle is real.

## 3. Responsive behavior

- Phone: single column, 20 dp gutters, bottom bar with system inset padding.
- Tablet / landscape: recap content is capped at a 460–560 dp stage and centered;
  shelf cards stay a fixed 150 dp so they never stretch into billboards.
- All screens use `WindowInsets.safeDrawing` for top/bottom chrome.

## 4. Weekly recap schedule (explicit product rule)

The yearly recap unlocks **23:56 Asia/Jakarta on 31 December**, stays available for
**exactly 3 days**, then disappears from the UI. Implemented in
`core/time/RecapSchedule.kt`, with the year derived from the clock (no hardcoded
year), and entry cards in Home, Library, and Settings.

## 5. Honesty rules

- Demo content is labelled "MODE DEMO" in the app shell.
- The recap repository returns `null` in demo mode, so real users see the designed
  empty state instead of invented statistics.
- "Putar"/"Acak" are visibly explained as not yet wired to an audio engine.
- Settings destructive rows (logout, reset crate, ZIP import/export, QR sign-in) are
  disabled with the reason shown.

## 6. What is intentionally *not* done

- No Supabase client, no schema/RLS/policy change, no migrations.
- No audio playback, hence no mini-player and no real "Buka Player" target.
- No bundled font (license file missing from the provided archive).
- No monthly recap entry, tab, selector, or route.
