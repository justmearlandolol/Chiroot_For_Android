# Typography and layout spec — measured from the references

The nine `yearly-0*.png` files are 864×1728. Dividing by 2.4 (the DPR that makes the
report's 16px gutter land on 39px) gives a **360×720dp** frame. Every number below is the
measured pixel value divided by 2.4, so the native slides are pinned to the references
rather than to re-derived CSS.

Cap-height conversions assume Plus Jakarta Sans (cap height 0.745em, digits 0.757em).

## Measured geometry

| Slide | Element | Measured (px in PNG) | In dp | Implemented as |
|---|---|---|---|---|
| 1 | headline "2025" | cap 82px | 34.2dp cap | `HeroTitle` 45sp, line-height 41sp |
| 1 | subtitle | cap 23px | 9.6dp | `HeroSub` 13sp |
| 1 | pill text | cap 15px | 6.2dp | `Pill` 11sp in a 14dp/8dp pill |
| 1 | gutter | 39px | 16.25dp | 16dp |
| 2 | big number digits | 173px | 72.1dp | `BigNumber` 78sp (66sp on short screens) |
| 2 | lead copy | 3 lines, cap 23px | 9.6dp | `Lead` 13.5sp / 20sp |
| 2 | stat card | h 100px, gap 9px | 41.7dp, 3.75dp | 11dp padding, 9dp gap |
| 3 | h2 | cap 49px | 20.4dp | `H2` 26.8sp |
| 3 | row height | 102px, pitch 134px | 42.5dp, 13.3dp gap | 6dp vertical padding, 13dp gap |
| 3 | cover tile | 76px | 31.7dp | 34dp |
| 4 | h2 | cap 49px | 20.4dp | `H2` 26.8sp, centred |
| 5 | poster | 430×392px art | 179dp square | 214dp on ≥360dp, 176dp below |
| 5 | poster title | cap 48px | 20dp | `PosterTitle` 30sp |
| 6 | word card | left rule 4px | 1.7dp | 4dp rule (design weight) |
| 7 | row | h 88px, pitch 108px | 36.7dp, 8.3dp gap | 10dp padding, 9dp gap |
| 8 | chart block | 392px tall | 163dp | 186dp column with weighted bar area |
| 8 | bar value | cap 20px | 8.3dp | `BarValue` 9.4sp |
| 8 | month label | cap 12px | 5dp | `BarLabel` 8.6sp |
| 9 | minutes | cap 86px | 35.8dp | `OutroNumber` 47sp |
| all | progress rail | 3px tall, margin 38px | 1.25dp, 16dp | 3dp bar, 16dp inset, 2dp gaps |

## Why not copy the CSS `clamp()` values

The rendered PNGs do not reproduce `report.css` exactly. Two measurements that prove it:

* the slide-2 kicker renders at 7.3 CSS px, but the CSS says `clamp(11px, 2.4vw, 14px)`,
  which cannot go below 11px;
* `.rc-foot-hint` is `9px`, yet the hint's cap height measures 8.4 CSS px, i.e. ~11px.

So the PNGs were produced with a different stylesheet revision than the one bundled. The
decision is explicit: **match the pixels**, because the user asked for the screens to look
identical to the images. Where the CSS confirmed a measurement (h2 at 26.85px, rail margins
at 16.25px) both agree, which is the cross-check that the scale factor of 2.4 is correct.

## Responsive behaviour

* Text sizes are in `sp`, so system font scaling works for accessibility.
* The shell uses `BoxWithConstraints`; below 350–360dp the big number and poster shrink.
* Content is capped (`widthIn(max = …)`) so tablets get a centred column instead of
  edge-to-edge stretched rows.
