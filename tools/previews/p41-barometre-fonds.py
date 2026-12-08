"""Backgrounds of the P41.3 previews (docs/previews/p41-barometre/img/fonds/), made from the captures of the real app
(docs/previews/p41-captures/, 1080 x 2400 px = 411 x 914 dp at 420 dpi).

The previews draw the GPS chip themselves (closed, open, or none when the position is off), so the map under it is
needed: the chip's rectangle is filled with the map just to its right, mirrored, and the position marker (hidden
when the position is off) is painted over by diffusion. Dark: the coordinates and scale chips come from the dark
capture, the map is the same (the night theme does not change the tiles).

Run: python3 -I tools/previews/p41-barometre-fonds.py
"""

import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
CAPS = os.path.join(ROOT, "docs", "previews", "p41-captures")
OUT = os.path.join(ROOT, "docs", "previews", "p41-barometre", "img", "fonds")
D = 2.625  # px per dp


def px(dp):
    return int(round(dp * D))


def load(name):
    return np.asarray(Image.open(os.path.join(CAPS, name)).convert("RGB")).astype(np.float64)


def fill_gps_chip(a):
    """The open GPS chip (and its shadow) replaced by the map just to its right, mirrored, so that the right edge
    joins without a seam; the top and bottom edges are blended over 3 dp."""
    x0, x1, y0, y1 = px(8), px(192), px(85.5), px(180)
    w = x1 - x0
    patch = a[y0:y1, x1:x1 + w][:, ::-1].copy()
    h = patch.shape[0]
    f = px(3)
    wy = np.ones(h)
    wy[:f] = np.linspace(0, 1, f)
    wy[-f:] = np.linspace(1, 0, f)
    wx = np.ones(w)
    wx[:f] = np.linspace(0, 1, f)
    weight = np.minimum.outer(wy, wx)[..., None]
    a[y0:y1, x0:x1] = weight * patch + (1 - weight) * a[y0:y1, x0:x1]
    return a


def remove_marker(a, cx_dp=205.7, cy_dp=457.1, r_dp=12.5):
    """The position marker painted over: the disc is filled by repeated averaging from its border (diffusion)."""
    cx, cy, r = px(cx_dp), px(cy_dp), px(r_dp)
    ys, xs = np.mgrid[cy - r - 2:cy + r + 3, cx - r - 2:cx + r + 3]
    mask = (xs - cx) ** 2 + (ys - cy) ** 2 <= r * r
    region = a[cy - r - 2:cy + r + 3, cx - r - 2:cx + r + 3].copy()
    region[mask] = region[~mask].mean(axis=0)
    for _ in range(600):
        avg = (np.roll(region, 1, 0) + np.roll(region, -1, 0) + np.roll(region, 1, 1) + np.roll(region, -1, 1)) / 4
        region[mask] = avg[mask]
    a[cy - r - 2:cy + r + 3, cx - r - 2:cx + r + 3] = region
    return a


def save(a, name):
    os.makedirs(OUT, exist_ok=True)
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).save(os.path.join(OUT, name), quality=90, optimize=True)
    print(name)


def main():
    light = fill_gps_chip(load("carte.jpg"))
    save(light, "carte.jpg")
    save(remove_marker(light.copy()), "carte-sans-repere.jpg")
    dark = light.copy()
    sombre = load("position-panneau-sombre.jpg")
    y1, x1 = px(85.5), px(200)
    dark[:y1, :x1] = sombre[:y1, :x1]
    save(dark, "carte-sombre.jpg")
    save(remove_marker(dark.copy()), "carte-sombre-sans-repere.jpg")


if __name__ == "__main__":
    main()
