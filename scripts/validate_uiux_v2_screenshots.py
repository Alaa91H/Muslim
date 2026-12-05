#!/usr/bin/env python3
"""Validate exported PNGs and require the complete V2 capture matrix."""
from __future__ import annotations

import argparse
import itertools
import struct
from pathlib import Path

SCREENS = ("prayer-home", "prayer-monthly", "quran-home", "quran-reader", "qibla", "more", "hadith", "settings")


def expected_names() -> set[str]:
    # CI captures the default Dark reference. Light/AMOLED are covered by the
    # palette contrast tests and the Appearance screen, not by duplicating the
    # full 96-image matrix per brightness mode.
    return {
        f"{screen}-{locale}{font}{width}.png"
        for screen, locale, font, width in itertools.product(
            SCREENS, ("ar", "en"), ("", "-150", "-200"), ("", "-expanded")
        )
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    missing = expected_names() - {path.name for path in args.directory.glob("*.png")}
    if missing:
        raise SystemExit(f"Missing {len(missing)} of 96 required captures: {', '.join(sorted(missing))}")
    for name in sorted(expected_names()):
        data = (args.directory / name).read_bytes()
        if len(data) <= 100 or data[:8] != bytes.fromhex("89504e470d0a1a0a"):
            raise SystemExit(f"Invalid PNG: {name}")
        width, height = struct.unpack(">II", data[16:24])
        # Expanded dp width is asserted against the live Activity configuration
        # by the instrumentation test. Low-resolution API 26 AVDs render that
        # expanded logical layout into a 640px physical framebuffer.
        if width <= 0 or height <= 0:
            raise SystemExit(f"Invalid capture dimensions {width}x{height}: {name}")
    print("Validated all 96 UI/UX V2 screen/locale/font/window captures in the default Dark reference mode.")


if __name__ == "__main__":
    main()
