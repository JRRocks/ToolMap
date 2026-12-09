#!/usr/bin/env python3
"""Backgrounds of the P41 « Sans réseau » previews, made from the emulator captures.

Reads docs/previews/p41-captures/*.jpg (1080 × 2400 px, 411 × 914 dp at 420 dpi) and writes
docs/previews/p41-sans-reseau/fonds/:

- barre-etat-voilee.png: the status bar of reglages-partage-ce-que-voient.jpg (24 dp) under a dialog's scrim (60 %
  black). Android draws the status bar above a dialog's scrim: only the petrol under the icons dims, the white icons
  and the green battery stay as they are (stockage-tout-effacer-confirmation.jpg: petrol 9,24,31, battery 24,204,71).
  Its time and its two notification icons are taken out; icones-notification.png keeps the icons, white on a
  transparent background, for the previews to put after their own time.
- barre-etat-sombre.png: the same status bar on the top bar of the dark theme (shell 0xFF133442, Theme.kt): the
  icons stay white, as in reglages-affichage-sombre.jpg; time and notification icons taken out as above.
- barre-etat-sombre-voilee.png, barre-etat-sombre-feuille.png: the status bar of the dark theme under a dialog's
  scrim (60 %) and under the scrim of a bottom sheet (32 %): the shell dims, the icons stay white, as drawn for a phone
  in dark theme (not checked under a sheet: the light capture of P22 has them black); time and notification icons
  taken out as above.
- barre-etat-feuille.png: the same status bar under the scrim of a bottom sheet (32 % black, ModalBottomSheet):
  the petrol dims to 15,39,50, and Android draws the icons black, as on the capture of the alert sheet of P22
  (docs/previews/p22-alerte-emulateur.html, 2026-10-29: bar 13,40,51, icons 0,0,0); time and notification icons
  taken out as above (the previews put them back black: heure-<hhmm>-noir.png, icones-notification.png darkened).
- barre-fiche-claire.png: the status bar of fiche-waypoint.jpg (24 dp) without its time and its shield, the map under
  them filled from the pixels around each stroke; the previews write their own time over it, then the shield.
- barre-fiche-sombre.png: the same, its system icons turned white, as Android draws them over a dark theme
  (waypoint-fiche-sombre.jpg); the green battery does not change.
- bouclier-noir.png, bouclier-blanc.png: the shield of that status bar, alone on a transparent background.
- heure-<hhmm>-blanc.png, heure-<hhmm>-noir.png: the time of a preview's status bar, made of the digits of the clocks
  of the captures (white on the petrol bar), cut out and set side by side the way Android sets them: each digit 21 px
  (8 dp) wide, the colon 9 px, the first digit at the place of the captures' own. 48 x 24 dp, transparent around the
  digits, white or black (the clock of the sheets over a light map, fiche-waypoint.jpg, is pure black).

- p22-alerte-envoi.jpg, p22-alerte-en-cours.jpg, p22-alerte-annuler.jpg: the captures of the alert to the group
  that docs/previews/p22-alerte-emulateur.html carries (2026-10-29, Medium_Phone, 486 × 1080 px for the same 411 ×
  914 dp), copied as they are: the sheet that sends it, the alert in progress, the confirmation of its cancel. The
  previews show them as « today » next to the alert by SMS (screen 10).

The maps centred on the point (alpe-carte.jpg and the others of 41cde6e) need no reworking: the previews use them
as they are, and copy the few pixels they change from other captures of the same phone (« 1067 », the « 3 »).

Run from the repository root: python3 tools/sans-reseau/fonds.py (Pillow and numpy).
"""

import base64
import re
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
CAPTURES = ROOT / "docs/previews/p41-captures"
OUT = ROOT / "docs/previews/p41-sans-reseau/fonds"
DENSITY = 2.625  # px per dp
SCRIM = 0.6  # the dim of an Android dialog, measured on nouveau-waypoint-clavier.jpg (petrol 22,58,74 -> 9,24,31)
SHEET_SCRIM = 0.32  # the dim of a bottom sheet (BottomSheetDefaults.ScrimColor), measured on the P22 capture (white -> 173)
LUMA = np.array([0.299, 0.587, 0.114])
PETROL = np.array([22.0, 58.0, 74.0])  # the top bar of the app
BATTERY = np.array([24.0, 204.0, 71.0])  # the battery of the emulator's status bar, the same under a dialog
WHITE = np.array([255.0, 255.0, 255.0])


def px(dp: float) -> int:
    return round(dp * DENSITY)


# The mountain and the shield after the time of reglages-partage-ce-que-voient.jpg, in pixels (x0, x1, y0, y1), ends
# excluded: 35.8 to 73.1 dp across, 1.9 to 22.1 dp down (the shield ends at x 190).
NOTIFICATION_ICONS = (94, 192, 5, 58)


DARK_SHELL = np.array([19.0, 52.0, 66.0])  # 0xFF133442, the top bar of the dark theme (Theme.kt)


def dimmed_status_bar() -> None:
    strip = np.asarray(Image.open(CAPTURES / "reglages-partage-ce-que-voient.jpg").convert("RGB"))[: px(24)]
    strip = strip.astype(np.float64)
    # How much of each pixel the icons cover: its distance from the petrol of the bar, against that of the icon's own
    # colour (white, or the green of the battery).
    distance = np.linalg.norm(strip - PETROL, axis=2)
    greenish = strip[..., 1] - np.maximum(strip[..., 0], strip[..., 2]) > 40
    full = np.where(greenish, np.linalg.norm(BATTERY - PETROL), np.linalg.norm(WHITE - PETROL))
    cover = np.clip(distance / full, 0, 1)
    # Only the petrol under the icons changes: dimmed by the scrim, or the top bar of the dark theme.
    for name, bar in (
        ("barre-etat-voilee.png", PETROL * (1 - SCRIM)),
        ("barre-etat-sombre.png", DARK_SHELL),
        ("barre-etat-sombre-voilee.png", DARK_SHELL * (1 - SCRIM)),
        ("barre-etat-sombre-feuille.png", DARK_SHELL * (1 - SHEET_SCRIM)),
    ):
        recoloured = strip + (bar - PETROL) * (1 - cover)[..., None]
        # The previews write their own time: the time and the two notification icons go (the bar is flat there), the
        # icons are kept apart, white on a transparent background, to follow the time wherever it ends.
        recoloured[:, : px(92)] = bar
        Image.fromarray(recoloured.round().clip(0, 255).astype(np.uint8)).save(OUT / name, optimize=True)
    # Under a bottom sheet the icons turn black, the battery too: each pixel is the dimmed petrol and black, in the
    # share of the icon that covers it.
    bar = PETROL * (1 - SHEET_SCRIM)
    recoloured = bar * (1 - cover)[..., None]
    recoloured[:, : px(92)] = bar
    Image.fromarray(recoloured.round().clip(0, 255).astype(np.uint8)).save(OUT / "barre-etat-feuille.png", optimize=True)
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


# Where each character of a clock is taken: capture, its time, the place of the character in it. Every capture keeps
# its clock at the same place (reglages-*, partage-*, recherche-*...), except stockage-tout-effacer-confirmation.jpg,
# taken on a phone whose clock starts 32 px further right: its « 3 » is the only one of the white clocks.
DIGIT_ADVANCE = 21  # px: 8 dp, the same for every digit (the clock uses tabular figures)
COLON_ADVANCE = 9  # px
GLYPHS = {
    "0": ("bibliotheque-dossier-menu", "6:06", 2, 0),
    "1": ("recherche-coordonnees", "5:16", 2, 0),
    "2": ("partage-groupe-serveur-injoignable", "5:24", 2, 0),
    "3": ("stockage-tout-effacer-confirmation", "6:35", 2, 32),
    "4": ("partage-groupe-serveur-injoignable", "5:24", 3, 0),
    "5": ("partage-groupe-serveur-injoignable", "5:24", 0, 0),
    "6": ("recherche-coordonnees", "5:16", 3, 0),
    "7": ("recherche-menu-actions", "5:17", 3, 0),
    "8": ("cartes-disponibles-calques", "4:58", 3, 0),
    "9": ("reglages-onglets-fin", "6:59", 3, 0),
    ":": ("partage-groupe-serveur-injoignable", "5:24", 1, 0),
}
# The times of the previews, with the colour of their clock.
CLOCKS = (
    ("08:05", "blanc"),
    ("08:06", "blanc"),
    ("08:07", "blanc"),
    ("08:09", "blanc"),
    ("14:32", "blanc"),
    ("14:32", "noir"),
    ("14:33", "blanc"),
    ("14:34", "blanc"),
    ("14:39", "blanc"),
    ("14:40", "noir"),
    ("14:41", "blanc"),
    ("14:41", "noir"),
    ("15:40", "blanc"),
    ("15:41", "noir"),
    ("21:20", "blanc"),
    ("21:20", "noir"),
)


def cells(text: str) -> list[int]:
    """Where each character of [text] starts, in px from the first."""
    starts, x = [], 0
    for char in text:
        starts.append(x)
        x += COLON_ADVANCE if char == ":" else DIGIT_ADVANCE
    return starts


def glyph(char: str) -> tuple[np.ndarray, int]:
    """How much the character covers each pixel of the bar (white on the bar of its capture), and the x of its cell
    in the capture, counted from the first character of a clock at the usual place."""
    name, time, index, offset = GLYPHS[char]
    strip = np.asarray(Image.open(CAPTURES / f"{name}.jpg").convert("RGB"))[: px(24), :200].astype(np.float64)
    luminance = strip @ LUMA
    background = np.median(luminance)
    cover = np.clip((luminance - background) / (255 - background), 0, 1)
    cover[cover < 0.05] = 0  # the noise of the JPEG
    cover[: px(4.5)] = 0
    cover[px(17.8) :] = 0
    # The columns of the character: the runs of inked columns, the n-th one for the n-th character.
    inked = np.flatnonzero(cover.max(axis=0) > 0.35)
    runs = np.split(inked, np.flatnonzero(np.diff(inked) > 2) + 1)
    run = runs[index]
    alone = np.zeros_like(cover)
    alone[:, run[0] - 2 : run[-1] + 3] = cover[:, run[0] - 2 : run[-1] + 3]
    return alone, offset + cells(time)[index]


def status_clocks() -> None:
    glyphs = {char: glyph(char) for char in GLYPHS}
    for time, colour in CLOCKS:
        cover = np.zeros((px(24), px(48)))
        for char, start in zip(time, cells(time)):
            source, cell = glyphs[char]
            shift = start - cell
            moved = np.zeros_like(source)
            if shift >= 0:
                moved[:, shift:] = source[:, : source.shape[1] - shift]
            else:
                moved[:, :shift] = source[:, -shift:]
            cover = np.maximum(cover, moved[:, : cover.shape[1]])
        image = np.zeros((*cover.shape, 4), dtype=np.uint8)
        image[..., :3] = 255 if colour == "blanc" else 0
        image[..., 3] = (cover * 255).round().astype(np.uint8)
        Image.fromarray(image, "RGBA").save(OUT / f"heure-{time.replace(':', '')}-{colour}.png", optimize=True)


# The captures of P22 in docs/previews/p22-alerte-emulateur.html (its table IMG), and the names they get here.
P22_PAGE = ROOT / "docs/previews/p22-alerte-emulateur.html"
P22_CAPTURES = {"sheet": "p22-alerte-envoi.jpg", "sent": "p22-alerte-en-cours.jpg", "confirm": "p22-alerte-annuler.jpg"}


def p22_captures() -> None:
    page = P22_PAGE.read_text(encoding="utf-8")
    for key, name in P22_CAPTURES.items():
        found = re.search(rf"\b{key}:'data:image/jpeg;base64,([A-Za-z0-9+/=]+)'", page)
        if found is None:
            raise SystemExit(f"{P22_PAGE.name}: capture « {key} » introuvable")
        (OUT / name).write_bytes(base64.b64decode(found.group(1)))


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    for old in OUT.glob("heure-*.png"):
        old.unlink()
    dimmed_status_bar()
    sheet_status_bars()
    status_clocks()
    p22_captures()
    for path in sorted(OUT.iterdir()):
        print(path.relative_to(ROOT), path.stat().st_size, "octets")


if __name__ == "__main__":
    main()
