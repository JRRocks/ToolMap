#!/usr/bin/env python3
"""Backgrounds of the P41 « Sans réseau » previews, made from the emulator captures.

Reads docs/previews/p41-captures/*.jpg (1080 × 2400 px, 411 × 914 dp at 420 dpi) and writes
docs/previews/p41-sans-reseau/fonds/:

- carte-alpe.jpg: the map of carte-pastille-partage.jpg (L'Alpe d'Huez, centre 45.09524, 6.07193) without the amber
  chip « Partage actif · 0 connecté(s) », filled column by column between the rows just above and just below it. The
  filling is never seen bare: under the scrim of a dialog (60 % black, a4-3b, a4-4b), under Android's share sheet
  (n12-1b), or under the chip redrawn in its place (n12-7d).
- barre-etat-voilee.png: the status bar of reglages-partage-ce-que-voient.jpg (24 dp) under the same scrim, its white
  icons kept bright as Android draws them above a dialog's scrim.

Run from the repository root: python3 tools/sans-reseau/fonds.py (Pillow and numpy).
"""

from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
CAPTURES = ROOT / "docs/previews/p41-captures"
OUT = ROOT / "docs/previews/p41-sans-reseau/fonds"
DENSITY = 2.625  # px per dp
SCRIM = 0.6  # the dim of an Android dialog, measured on nouveau-waypoint-clavier.jpg (petrol 22,58,74 -> 9,24,31)


def px(dp: float) -> int:
    return round(dp * DENSITY)


def smooth(row: np.ndarray, width: int = 31) -> np.ndarray:
    """A moving average of [row] (pixels × 3 channels) over [width] pixels, the ends padded with their own value."""
    padded = np.pad(row, ((width // 2, width // 2), (0, 0)), mode="edge")
    kernel = np.ones(width) / width
    return np.stack([np.convolve(padded[:, c], kernel, mode="valid") for c in range(3)], axis=1)


def map_without_chip() -> None:
    image = np.asarray(Image.open(CAPTURES / "carte-pastille-partage.jpg").convert("RGB")).astype(np.float64)
    # The chip spans 12..234 dp across and 193..226 dp down; a margin of 2 dp hides its shadow.
    left, right = px(10), px(236)
    top, bottom = px(190), px(229)
    # Medians of a band of rows on each side, smoothed across: the dotted lines of the map leave no streak.
    above = smooth(np.median(image[top - 12 : top, left:right], axis=0))
    below = smooth(np.median(image[bottom : bottom + 12, left:right], axis=0))
    for row in range(top, bottom):
        weight = (row - top + 1) / (bottom - top + 1)
        image[row, left:right] = above * (1 - weight) + below * weight
    Image.fromarray(image.round().astype(np.uint8)).save(OUT / "carte-alpe.jpg", quality=88)


def dimmed_status_bar() -> None:
    strip = np.asarray(Image.open(CAPTURES / "reglages-partage-ce-que-voient.jpg").convert("RGB"))[: px(24)]
    strip = strip.astype(np.float64)
    luminance = strip @ np.array([0.299, 0.587, 0.114])
    bright = luminance > 150  # the time and the icons, white on the petrol bar
    dimmed = strip * (1 - SCRIM)
    dimmed[bright] = strip[bright]
    Image.fromarray(dimmed.round().astype(np.uint8)).save(OUT / "barre-etat-voilee.png", optimize=True)


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    map_without_chip()
    dimmed_status_bar()
    for path in sorted(OUT.iterdir()):
        print(path.relative_to(ROOT), path.stat().st_size, "octets")


if __name__ == "__main__":
    main()
