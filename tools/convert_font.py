#!/usr/bin/env python3
"""Convert the supplied WOFF2 report font into Android-loadable static TTFs.

Android cannot load WOFF2 from `res/font` and Compose's `Font()` has no variable-axis
control below API 26, so the variable source is instanced into one file per weight.

Usage:
    pip install fonttools brotli
    python tools/convert_font.py Fonts/font.woff2 app/src/main/res/font

Licence: the source is Plus Jakarta Sans, SIL Open Font License 1.1. Conversion is a
permitted modification; the copyright notice and licence travel with the app
(res/raw/font_license.txt). The OFL declares no Reserved Font Name for this font, so the
derived static instances keep the family name.
"""
from __future__ import annotations

import sys
from pathlib import Path

from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

WEIGHTS = {400: "regular", 500: "medium", 600: "semibold", 700: "bold", 800: "extrabold"}


def main(src: str, out_dir: str) -> int:
    src_path = Path(src)
    out = Path(out_dir)
    out.mkdir(parents=True, exist_ok=True)

    for weight, slug in WEIGHTS.items():
        font = TTFont(src_path)          # fontTools decompresses WOFF2 transparently
        font.flavor = None               # write plain SFNT (TTF), not WOFF2
        static = instantiateVariableFont(font, {"wght": weight}, updateFontNames=True)
        if "fvar" in static:
            raise SystemExit(f"wght {weight} is still variable after instancing")
        target = out / f"plus_jakarta_sans_{slug}.ttf"
        static.save(target)
        cmap = static.getBestCmap()
        print(
            f"wght {weight:>3} -> {target.name}  "
            f"({target.stat().st_size / 1024:.1f} KB, {static['maxp'].numGlyphs} glyphs, "
            f"{len(cmap)} codepoints)"
        )
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    raise SystemExit(main(sys.argv[1], sys.argv[2]))
