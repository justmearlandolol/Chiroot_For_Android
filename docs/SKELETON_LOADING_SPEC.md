# Skeleton Loading Spec

Implementation: `app/src/main/java/com/chiroot/android/ui/components/Skeleton.kt`

## 1. Principles

1. **Geometry first.** A placeholder must occupy the same space as the real content
   so nothing jumps when data arrives. Each skeleton composable names the component
   it replaces (`SkeletonHeroCard` ↔ Home hero, `SkeletonShelf` ↔ `MediaCard` row,
   `SkeletonTrackRow` ↔ `TrackRow`, `SkeletonSearch` ↔ Search results, …).
2. **No spinners.** One full-screen spinner is explicitly disallowed.
3. **Restrained motion.** Shimmer is a single low-opacity gold band sweeping across a
   near-black block (alpha ≈ 0.14, 1500 ms, linear). No bright flashing.
4. **Reduced motion.** When the system "Remove animations" setting is on
   (`Settings.Global.ANIMATOR_DURATION_SCALE == 0`) or the in-app toggle is off,
   blocks render as a static tonal surface with **zero** animation.
5. **A11y.** Skeleton blocks are hidden from the accessibility tree; the screen
   wrapper exposes one polite label ("Memuat beranda"). Live-region announcements are
   limited to state *changes*, not every frame.

## 2. State model

Every screen uses `LoadableViewModel<T>` and the same `LoadState<T>`:

| State | UI |
|---|---|
| `Loading` (first load, nothing cached) | geometry-matched skeleton |
| `Success` | content |
| `Success(isRefreshing = true)` | content **stays**, plus a 2 dp gold sweep under the header |
| `Empty` | designed empty state with a forward action |
| `Failure` | error message + "Coba lagi" |

Rules enforced by tests (`LoadableViewModel` behavior):
- refresh never replaces cached content with a skeleton (no flicker);
- retry returns to `Loading` then resolves;
- a failure never leaves a skeleton on screen forever;
- empty is explicit, never a zeroed-out content screen.

## 3. Geometry contract (phone)

| Skeleton | Replaces | Key dimensions |
|---|---|---|
| `SkeletonHeroCard` | Home continue-listening hero | 3:2 cover, 20 dp title, 13 dp subtitle |
| `SkeletonShelf` | `MediaCard` row | 150 dp square + 2 lines, 12 dp gap |
| `SkeletonTrackRow` | `TrackRow` | 48 dp art, 14/12 dp lines, 34 dp trailing |
| `SkeletonGrid` | Library/Search grids | square tiles, 16 dp gaps |
| `SkeletonPlaylistHeader` | Playlist header | 190 dp art, 26 dp title, 44 dp pills |
| `SkeletonSearch` | Search results | 52 dp field, 32 dp chips, 5 rows |
| `SkeletonSettings` | Settings/Profile | 138 dp banner, 62 dp avatar, 56 dp rows |
| `RecapSkeleton` | Recap slide 1 | 3 dp rail, 54 dp headline, 34 dp pill, 5 ranked rows |

## 4. Scroll & keys

- All lists use stable `key`s (track/playlist/artist/shelf id) so LazyColumn keeps
  scroll position across loading → success transitions.
- Tabs are switched with `rememberSaveable` state; returning to a tab restores its
  filter and scroll position.

## 5. Do / Don't

- ✅ Reuse the shared skeletons; never re-implement a local grey box.
- ✅ Keep skeleton color depth *below* the real surface so it reads as "coming", not "broken".
- ❌ Don't animate opacity of the whole screen.
- ❌ Don't show skeleton blocks for data that is already cached.
- ❌ Don't use purple or blue tints for shimmer; only gold on black.
