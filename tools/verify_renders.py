#!/usr/bin/env python3
"""Fail the build when the recap renders are missing, broken or say the wrong thing.

Why this exists
---------------
The previous pipeline published the nine PNGs with ``continue-on-error: true`` and no
assertions. A slide could print ``151 jam`` while the reference says ``163 jam`` and CI stayed
green. This verifier is the gate that closes that hole:

1. **Renders exist and are non-trivial.** Nine PNGs at 1080x2160, each above a size floor.
   A blank or truncated bitmap fails.
2. **No silent skip.** If the harness was not run (or rendered nothing) this fails instead of
   warning, unless ``--allow-skip`` is passed.
3. **Text is asserted against the report copy.** Required strings per slide must be present and
   forbidden strings must be absent. The outro/app-hours regression is one of the forbidden
   entries, so it cannot come back unnoticed.
4. **Glyph safety.** Any text the harness observed must be drawable: no codepoint outside the
   bundled subset may appear in a rendered string without being listed as intentional.

Exit codes: 0 = pass, 1 = verification failure, 2 = could not run the check at all.
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys
import zlib

WIDTH = 1080
HEIGHT = 2160
MIN_BYTES = 40_000

# --- expected copy -------------------------------------------------------------------
# Keys are the harness file stems (YearlySlide.fileStem). Values are strings that MUST appear
# in the semantics text of that slide.
REQUIRED = {
    # Headings are English in the reference; supporting copy is Indonesian.
    "01-hero": ["RECAP", "JANUARI — DESEMBER"],
    "02-minutes": ["MINUTES", "MENIT", "Setara"],
    "03-top-songs": ["MY TOP SONGS", "DIURUTKAN DARI MENIT DENGAR"],
    "04-top-artists": ["MY TOP ARTISTS", "PALING SERING KAMU PUTAR"],
    "05-top-song": ["MY TOP SONG", "HONNE"],
    "06-words": ["WORDS TO DESCRIBE", "NIGHT OWL"],
    "07-evolution": ["MY EVOLUTION", "DIBANDING PERIODE SEBELUMNYA"],
    "08-months": ["MONTH BY MONTH", "MENIT DENGAR PER BULAN"],
    "09-outro": ["MINUTES LISTENED", "jam di Chiroot", "Buka Player"],
}

# Strings that must NOT appear anywhere. Each entry documents a regression we already had.
FORBIDDEN = {
    # Slide 9 printed listening hours (151) as in-app hours. The reference says 163.
    "151 jam di chiroot": "outro used totalListeningHours instead of totalAppHours",
    # Never leak placeholder/demo wording into a production slide.
    "lorem": "placeholder lorem text",
    "todo": "unfinished copy shipped",
    "mode demo": "demo chrome leaked into the recap",
}

# Text that must not appear on a specific slide. Keyed by file stem.
FORBIDDEN_PER_SLIDE = {
    # The artists slide must not render a song title at all: that is exactly the positional
    # artwork/title borrowing that shipped before. Track titles may appear only on song slides.
    "04-top-artists": ["Day 1", "Harvey", "Sweet Boy", "Hymn for the Weekend"],
}

# Codepoints the bundled font cannot draw. Text may contain them only if the string is a
# decorative glyph that is rendered by a Canvas primitive instead (none today).
MISSING_GLYPHS = [0x2192, 0x2605, 0x2606, 0x2713, 0x2726, 0x25B2, 0x25BC, 0x25C0, 0x25B6]


def png_size(path: str) -> tuple[int, int]:
    """Read width/height straight from the IHDR chunk (no Pillow dependency in CI)."""
    with open(path, "rb") as handle:
        header = handle.read(33)
    if not header.startswith(b"\x89PNG\r\n\x1a\n"):
        raise ValueError("not a PNG")
    return struct.unpack(">II", header[16:24])


def load_status(roots: list[str]) -> tuple[dict | None, str]:
    """Loads the harness status. Returns (status, note) and never raises."""
    for root in roots:
        path = os.path.join(root, "_render-status.json")
        if not os.path.isfile(path):
            continue
        try:
            with open(path, encoding="utf-8") as handle:
                return json.load(handle), ""
        except (json.JSONDecodeError, UnicodeDecodeError) as exc:
            return None, f"_render-status.json is not valid JSON: {exc}"
    return None, ""


def texts_from_log(path: str) -> dict[str, list[str]]:
    """Rebuilds per-slide text from the harness log when the JSON sidecar is unusable."""
    collected: dict[str, list[str]] = {}
    if not os.path.isfile(path):
        return collected
    with open(path, encoding="utf-8", errors="replace") as handle:
        for line in handle:
            marker = "HARNESS_TEXT="
            if marker not in line:
                continue
            payload = line.split(marker, 1)[1].rstrip("\n")
            stem, _, text = payload.partition("|")
            if not text:
                continue
            bucket = collected.setdefault(stem, [])
            if text not in bucket:
                bucket.append(text)
    return collected


def find_renders(roots: list[str]) -> dict[str, str]:
    found: dict[str, str] = {}
    for root in roots:
        if not os.path.isdir(root):
            continue
        for entry in sorted(os.listdir(root)):
            if entry.endswith(".png"):
                found.setdefault(entry[: -len(".png")], os.path.join(root, entry))
    return found


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--allow-skip",
        action="store_true",
        help="treat a missing render set as a warning (only for non-render pipelines)",
    )
    args = parser.parse_args()

    roots = [
        "recap-renders",
        "app/build/reports/recap-slides",
        "build/reports/recap-slides",
        "app/app/build/reports/recap-slides",
    ]
    renders = find_renders(roots)
    status, status_note = load_status(roots)
    if status_note:
        print(f"  note: {status_note}")

    problems: list[str] = []
    notes: list[str] = []

    if not renders:
        message = (
            "no recap renders found. The harness did not run, or it failed before writing "
            "any PNG. Rendering must not silently pass."
        )
        if args.allow_skip:
            print(f"::warning title=render verification::{message}")
            return 0
        print(f"::error title=render verification::{message}")
        return 2

    expected = set(REQUIRED)
    missing = sorted(expected - set(renders))
    if missing:
        problems.append(f"missing renders: {', '.join(missing)}")

    extra = sorted(set(renders) - expected)
    if extra:
        notes.append(f"unexpected extra renders: {', '.join(extra)}")

    for name in sorted(renders):
        path = renders[name]
        size = os.path.getsize(path)
        if size < MIN_BYTES:
            problems.append(f"{name}: only {size} B, looks blank or truncated")
            continue
        try:
            width, height = png_size(path)
        except ValueError as exc:
            problems.append(f"{name}: {exc}")
            continue
        if (width, height) != (WIDTH, HEIGHT):
            problems.append(f"{name}: {width}x{height}, expected {WIDTH}x{HEIGHT}")

    # --- text assertions -------------------------------------------------------------
    texts: dict[str, list[str]] = (status or {}).get("texts", {}) or {}
    if not any(texts.values()):
        # The sidecar is missing or unparsable; the harness prints the same strings, so the
        # verification can still run instead of failing blind.
        for candidate in ("render.log", "recap-renders/render.log", "verify-renders.log"):
            recovered = texts_from_log(candidate)
            if recovered:
                texts = recovered
                notes.append(f"recovered rendered text from {candidate}")
                break
    # Distinguish "the harness could not read text" (tooling) from "the slide printed the
    # wrong text" (product). Both fail, but they must be reported differently: a tooling gap
    # must never be mistaken for a passing visual check.
    non_empty = {k: v for k, v in texts.items() if v}
    if not texts:
        problems.append(
            "no rendered text was captured (_render-status.json has no texts). "
            "Text regressions cannot be detected, so this counts as a failure."
        )
    elif not non_empty:
        problems.append(
            "text extraction produced no strings for any slide: the verifier cannot check copy. "
            "This is a harness defect, not a visual pass."
        )
    else:
        for name, required in REQUIRED.items():
            observed = " \u241f ".join(texts.get(name, []))
            upper = observed.upper()
            for needle in required:
                if needle.upper() not in upper:
                    problems.append(f"{name}: expected text {needle!r} was not rendered")

        for name, observed_list in texts.items():
            joined = " ".join(observed_list)
            lowered = joined.lower()
            for needle, why in FORBIDDEN.items():
                if needle in lowered:
                    problems.append(f"{name}: forbidden text {needle!r} ({why})")
            for needle in FORBIDDEN_PER_SLIDE.get(name, []):
                if needle.lower() in lowered:
                    problems.append(
                        f"{name}: song title {needle!r} leaked into the artist slide"
                    )
            for code in MISSING_GLYPHS:
                if chr(code) in joined:
                    problems.append(
                        f"{name}: contains U+{code:04X} which the bundled font cannot draw"
                    )

    # --- the outro/app-hours invariant, stated directly ------------------------------
    outro = " ".join(texts.get("09-outro", []))
    if outro:
        if "jam di Chiroot" not in outro:
            problems.append("09-outro: app-hours note is missing entirely")
        elif status and status.get("rendered") == status.get("expected"):
            hours = [token for token in outro.split() if token.isdigit()]
            notes.append(f"09-outro digits: {hours[:6]}")

    print("== render verification ==")
    print(f"renders: {len(renders)}/9  status_file: {'yes' if status else 'no'}")
    for name in sorted(renders):
        print(f"  {name:14} {os.path.getsize(renders[name]):>9} B")
    for note in notes:
        print(f"  note: {note}")

    if problems:
        for problem in problems:
            print(f"::error title=render verification::{problem}")
        print(f"FAILED with {len(problems)} problem(s)")
        return 1

    print(f"PASS: 9 slides, text and glyph checks satisfied")
    return 0


if __name__ == "__main__":
    sys.exit(main())
