#!/usr/bin/env python3
"""Print render-task outcomes so CI artifacts/logs are enough to verify the harness.

Reads the JUnit XML written by the `renderSlides` Gradle task and echoes the cases that
ran, any failure messages, and the harness's own stdout markers. Nothing here fails the
build: it is a diagnostic used when raw job logs are unavailable.
"""
from __future__ import annotations

import html
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def main(paths: list[str]) -> int:
    files = sorted(Path().glob("app/build/test-results/renderSlides/*.xml")) if not paths else [
        Path(p) for p in paths
    ]
    if not files:
        print("no render result XML found")
        return 0

    for path in files:
        print(f"FILE {path}")
        try:
            tree = ET.parse(path)
        except ET.ParseError as exc:
            print(f"  unparsable: {exc}")
            continue
        suite = tree.getroot()
        print(
            f"  suite tests={suite.get('tests')} failures={suite.get('failures')} "
            f"errors={suite.get('errors')} skipped={suite.get('skipped')} time={suite.get('time')}"
        )
        for case in suite.iter("testcase"):
            print(f"  case: {case.get('name')} ({case.get('time')}s)")
            for tag in ("failure", "error"):
                for node in case.findall(tag):
                    message = html.unescape(node.get("message") or "")
                    print(f"    {tag.upper()}: {message[:400]}")
        for out in suite.iter("system-out"):
            text = out.text or ""
            for line in text.splitlines():
                if any(key in line for key in ("HARNESS_", "recap-slides", "Exception")):
                    print(f"  out: {line[:300]}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
