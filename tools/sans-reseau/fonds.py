#!/usr/bin/env python3
"""Backgrounds of the P41 « Sans réseau » previews, made from the emulator captures.

Reads docs/previews/p41-captures/*.jpg (1080 × 2400 px, 411 × 914 dp at 420 dpi) and writes
docs/previews/p41-sans-reseau/fonds/:

- carte-alpe.jpg: the map of carte-pastille-partage.jpg (L'Alpe d'Huez, centre 45.09524, 6.07193) without the amber
  chip « Partage actif · 0 connecté(s) », filled column by column between the rows just above and just below it. The
  filling is never seen bare: under the scrim of a dialog (60 % black, a4-3b, a4-4b), under Android's share sheet
  (n12-1b), or under the chip redrawn in its place (n12-7d).
- barre-etat-voilee.png: the status bar of reglages-partage-ce-que-voient.jpg (24 dp) under the same scrim. Android
  draws the status bar above a dialog's scrim: only the petrol under the icons dims, the white icons and the green
  battery stay as they are (stockage-tout-effacer-confirmation.jpg: petrol 9,24,31, battery 24,204,71). Its time and
  its two notification icons are taken out; icones-notification.png keeps the icons, white on a transparent
  background, for the previews to put after their own time.
- barre-fiche-claire.png: the status bar of fiche-waypoint.jpg (24 dp) without its time and its shield, the map under
  them filled from the pixels around each stroke; the previews write their own time over it, then the shield.
- barre-fiche-sombre.png: the same, its system icons turned white, as Android draws them over a dark theme
  (waypoint-fiche-sombre.jpg); the green battery does not change.
- bouclier-noir.png, bouclier-blanc.png: the shield of that status bar, alone on a transparent background.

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
LUMA = np.array([0.299, 0.587, 0.114])
PETROL = np.array([22.0, 58.0, 74.0])  # the top bar of the app
BATTERY = np.array([24.0, 204.0, 71.0])  # the battery of the emulator's status bar, the same under a dialog
WHITE = np.array([255.0, 255.0, 255.0])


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


# The mountain and the shield after the time of reglages-partage-ce-que-voient.jpg, in pixels (x0, x1, y0, y1), ends
# excluded: 35.8 to 72 dp across, 1.9 to 22.1 dp down.
NOTIFICATION_ICONS = (94, 189, 5, 58)


def dimmed_status_bar() -> None:
    strip = np.asarray(Image.open(CAPTURES / "reglages-partage-ce-que-voient.jpg").convert("RGB"))[: px(24)]
    strip = strip.astype(np.float64)
    # How much of each pixel the icons cover: its distance from the petrol of the bar, against that of the icon's own
    # colour (white, or the green of the battery).
    distance = np.linalg.norm(strip - PETROL, axis=2)
    greenish = strip[..., 1] - np.maximum(strip[..., 0], strip[..., 2]) > 40
    full = np.where(greenish, np.linalg.norm(BATTERY - PETROL), np.linalg.norm(WHITE - PETROL))
    cover = np.clip(distance / full, 0, 1)
    # Only the petrol under the icons dims, by the scrim.
    dimmed = strip - PETROL * SCRIM * (1 - cover)[..., None]
    # The previews write their own time: the time and the two notification icons go (the bar is flat there), the icons
    # are kept apart, white on a transparent background, to follow the time wherever it ends.
    dimmed[:, : px(92)] = PETROL * (1 - SCRIM)
    Image.fromarray(dimmed.round().clip(0, 255).astype(np.uint8)).save(OUT / "barre-etat-voilee.png", optimize=True)
    x0, x1, y0, y1 = NOTIFICATION_ICONS
    icons = np.zeros((y1 - y0, x1 - x0, 4), dtype=np.uint8)
    icons[..., :3] = 255
    icons[..., 3] = (cover[y0:y1, x0:x1] * 255).round().astype(np.uint8)
    Image.fromarray(icons, "RGBA").save(OUT / "icones-notification.png", optimize=True)


def dilate(mask: np.ndarray, radius: int) -> np.ndarray:
    """[mask] grown by a disc of [radius] pixels."""
    grown = mask.copy()
    height, width = mask.shape
    for dy in range(-radius, radius + 1):
        for dx in range(-radius, radius + 1):
            if dx * dx + dy * dy > radius * radius:
                continue
            shifted = np.zeros_like(mask)
            shifted[max(-dy, 0) : height + min(-dy, 0), max(-dx, 0) : width + min(-dx, 0)] = mask[
                max(dy, 0) : height + min(dy, 0), max(dx, 0) : width + min(dx, 0)
            ]
            grown |= shifted
    return grown


def inpaint(image: np.ndarray, mask: np.ndarray, iterations: int = 1500) -> np.ndarray:
    """[image] with the pixels of [mask] filled from those around them (each the mean of its four neighbours, repeated
    until it settles): thin strokes vanish into the map without a patch."""
    filled = image.copy()
    filled[mask] = image[~mask].mean(axis=0)
    for _ in range(iterations):
        padded = np.pad(filled, ((1, 1), (1, 1), (0, 0)), mode="edge")
        mean = (padded[:-2, 1:-1] + padded[2:, 1:-1] + padded[1:-1, :-2] + padded[1:-1, 2:]) / 4
        filled[mask] = mean[mask]
    return filled


# The status bar of fiche-waypoint.jpg, in pixels (x0, x1, y0, y1): the time « 5:17 », the shield, then the location
# icon (two boxes: a dot of the dotted line of the map touches its top right, at x 773..779, y 12..16), the signal and
# Wi-Fi icons and the bolt of the battery. The dots of the map around them are left alone.
SHEET_TIME = (10, 84, 12, 47)
SHEET_SHIELD = (99, 135, 10, 52)
SHEET_SYSTEM = ((754, 771, 13, 50), (772, 781, 17, 50), (802, 852, 11, 50), (862, 912, 11, 50), (980, 1008, 15, 45))


def sheet_status_bars() -> None:
    strip = np.asarray(Image.open(CAPTURES / "fiche-waypoint.jpg").convert("RGB"))[: px(24)].astype(np.float64)
    luminance = strip @ LUMA
    greenish = strip[..., 1] - np.maximum(strip[..., 0], strip[..., 2]) > 40

    def area(*boxes: tuple[int, int, int, int]) -> np.ndarray:
        inside = np.zeros(luminance.shape, dtype=bool)
        for x0, x1, y0, y1 in boxes:
            inside[y0 : y1 + 1, x0 : x1 + 1] = True
        # The black strokes, grown by 3 px for their soft edges, never the battery.
        return dilate((luminance < 100) & inside, 3) & inside & ~greenish

    left = area(SHEET_TIME, SHEET_SHIELD)
    system = area(*SHEET_SYSTEM)
    under = inpaint(strip, left | system)
    # Share of black in each stroke pixel (the icons are pure black, 0,5,0 at their core).
    ink = np.clip(1 - luminance / np.maximum(under @ LUMA, 1), 0, 1) * (left | system)

    light = strip.copy()
    light[left] = under[left]
    dark = light.copy()
    dark[system] = (strip + WHITE * ink[..., None])[system].clip(0, 255)
    for name, image in (("barre-fiche-claire.png", light), ("barre-fiche-sombre.png", dark)):
        Image.fromarray(image.round().clip(0, 255).astype(np.uint8)).save(OUT / name, optimize=True)

    x0, x1, y0, y1 = SHEET_SHIELD
    alpha = (ink[y0 : y1 + 1, x0 : x1 + 1] * 255).round().astype(np.uint8)
    for name, value in (("bouclier-noir.png", 0), ("bouclier-blanc.png", 255)):
        shield = np.zeros((*alpha.shape, 4), dtype=np.uint8)
        shield[..., :3] = value
        shield[..., 3] = alpha
        Image.fromarray(shield, "RGBA").save(OUT / name, optimize=True)


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    map_without_chip()
    dimmed_status_bar()
    sheet_status_bars()
    for path in sorted(OUT.iterdir()):
        print(path.relative_to(ROOT), path.stat().st_size, "octets")


if __name__ == "__main__":
    main()
