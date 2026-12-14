"""Backgrounds of the P41.3 previews (docs/previews/p41-barometre/img/fonds/), made from the captures of the real app
(docs/previews/p41-captures/, 1080 x 2400 px = 411 x 914 dp at 420 dpi).

The previews draw the GPS chip themselves (closed, open, or none when the position is off), so the map under it is
needed: the chip's rectangle is filled with the map just to its right, mirrored.

When the position is off, the position marker is hidden. Its ring lies over the "Cham" of the OSM label
"Chamonix-Mont-Blanc", so it is removed in two steps: the map under the ring is rebuilt from small pieces of the map
around it (exemplar-based inpainting, text excluded), then the label is typeset again over it in Noto Sans, the font
of the OSM tiles, with the size, position, blur, halo and colour fitted on the capture (the "Mont-Blanc" line, whole,
then the visible letters of "Chamonix-"). Only the ring is repainted; the rest of the label is the capture's.

Dark theme: the map is the same (the night theme does not change the tiles), so the dark backgrounds are the light
ones with the dark parts of carte-sombre.jpg pasted over them: coordinates and scale chips, + and - buttons, bottom
bar and, when the position is on, the dark marker. Its recording pill and track are left out (no recording in the
story of the previews).

Run: python3 -I tools/previews/p41-barometre-fonds.py <path of NotoSans-Regular.ttf>
(Noto Sans Regular from Google Fonts, SIL Open Font License; it is not in the repository.)
"""

import os
import sys

import numpy as np
from numpy.lib.stride_tricks import sliding_window_view
from PIL import Image, ImageDraw, ImageFont, features

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
CAPS = os.path.join(ROOT, "docs", "previews", "p41-captures")
OUT = os.path.join(ROOT, "docs", "previews", "p41-barometre", "img", "fonds")
D = 2.625  # px per dp

# Position marker of carte.jpg: centre (px) and the ring to repaint (radii, px). Its teal band spans 17.5 to 23.8 px,
# the white borders 14 to 17 and 24 to 27.5 px; inside 14 px the map shows through and is kept.
CX, CY = 539.93, 1200.05
R_IN, R_OUT = 12.3, 29.8
# The OSM label, fitted on carte.jpg (px): font size, Gaussian blur, halo width and opacity, text colour.
LABEL_SIZE, LABEL_BLUR, HALO, HALO_ALPHA, INK = 19.625, 0.6, 2.0, 0.5, (42.7, 42.0, 41.6)
LINE1 = ("Chamonix-", 509.375, 1222.25)  # text, x and baseline (px)
LINE2 = ("Mont-Blanc", 506.5, 1247.75)
BOX = (440, 1130, 660, 1290)  # x0, y0, x1, y1 of the worked area (px)

# Dark capture: parts pasted over the light map (x0, y0, x1, y1, px).
DARK_CHIPS = (0, 0, 525, 224)
DARK_ZOOM = (920, 1880, 1064, 2160)
DARK_BAR_Y = 2166


def px(dp):
    return int(round(dp * D))


def load(name):
    return np.asarray(Image.open(os.path.join(CAPS, name)).convert("RGB")).astype(np.float64)


def save(a, name):
    os.makedirs(OUT, exist_ok=True)
    Image.fromarray(np.clip(np.round(a), 0, 255).astype(np.uint8)).save(os.path.join(OUT, name), quality=90,
                                                                         optimize=True)
    print(name)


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


def gblur(m, s):
    r = int(np.ceil(3 * s))
    k = np.exp(-0.5 * (np.arange(-r, r + 1) / s) ** 2)
    k /= k.sum()
    m = np.apply_along_axis(lambda v: np.convolve(v, k, mode="same"), 0, m)
    return np.apply_along_axis(lambda v: np.convolve(v, k, mode="same"), 1, m)


def coverage(font_path, line, stroke=0.0, k=8):
    """Coverage (0 to 1) of one label line over BOX, drawn 8 times larger then reduced, blurred like the capture.
    With a stroke, the coverage of the glyphs and their halo."""
    text, x, y = line
    x0, y0, x1, y1 = BOX
    layout = ImageFont.Layout.RAQM if features.check("raqm") else ImageFont.Layout.BASIC
    font = ImageFont.truetype(font_path, size=LABEL_SIZE * k, layout_engine=layout)
    img = Image.new("L", ((x1 - x0) * k, (y1 - y0) * k), 0)
    ImageDraw.Draw(img).text(((x - x0) * k, (y - y0) * k), text, font=font, fill=255, anchor="ls",
                             stroke_width=int(round(stroke * k)), stroke_fill=255)
    return np.clip(gblur(np.asarray(img.reduce(k)).astype(np.float64) / 255, LABEL_BLUR), 0, 1)


def box_all(mask, patch):
    """True where the patch centred on the pixel lies entirely in mask."""
    hp = patch // 2
    c = np.pad(mask.astype(np.int32), ((1, 0), (1, 0))).cumsum(0).cumsum(1)
    s = c[patch:, patch:] - c[:-patch, patch:] - c[patch:, :-patch] + c[:-patch, :-patch]
    out = np.zeros_like(mask)
    out[hp:mask.shape[0] - hp, hp:mask.shape[1] - hp] = s == patch * patch
    return out


def exemplar_fill(a, target, excluded, patch=9, win=60):
    """Fills `target` patch by patch, from the outside in, each time copying the patch of the surrounding map that
    best matches what is already known (Criminisi). Excluded pixels (the label and its halo) are neither copied nor
    compared; patches holding dark pixels (other labels, icons) are never copied."""
    a = a.copy()
    hp = patch // 2
    h, w = target.shape
    known = ~target & ~excluded
    source = box_all(known & (a.mean(-1) > 110), patch)
    todo = target.copy()
    confidence = known.astype(np.float64)
    while todo.any():
        have = ~todo & ~excluded
        near = np.zeros_like(todo)
        near[1:] |= have[:-1]
        near[:-1] |= have[1:]
        near[:, 1:] |= have[:, :-1]
        near[:, :-1] |= have[:, 1:]
        front = todo & near
        fy, fx = np.nonzero(front if front.any() else todo)
        priority = [confidence[y - hp:y + hp + 1, x - hp:x + hp + 1].mean() for y, x in zip(fy, fx)]
        i = int(np.argmax(priority))
        ty, tx = fy[i], fx[i]
        tp = a[ty - hp:ty + hp + 1, tx - hp:tx + hp + 1]
        m = have[ty - hp:ty + hp + 1, tx - hp:tx + hp + 1]
        y0, y1 = max(hp, ty - win), min(h - hp - 1, ty + win)
        x0, x1 = max(hp, tx - win), min(w - hp - 1, tx + win)
        views = sliding_window_view(a[y0 - hp:y1 + hp + 1, x0 - hp:x1 + hp + 1], (patch, patch), axis=(0, 1))
        ssd = (((views - tp.transpose(2, 0, 1)[None, None]) ** 2) * m[None, None, None]).sum(axis=(2, 3, 4))
        ssd = np.where(source[y0:y1 + 1, x0:x1 + 1], ssd, np.inf)
        sy, sx = np.unravel_index(int(np.argmin(ssd)), ssd.shape)
        sy, sx = sy + y0, sx + x0
        fill = todo[ty - hp:ty + hp + 1, tx - hp:tx + hp + 1]
        tp[fill] = a[sy - hp:sy + hp + 1, sx - hp:sx + hp + 1][fill]
        confidence[ty - hp:ty + hp + 1, tx - hp:tx + hp + 1][fill] = priority[i]
        todo[ty - hp:ty + hp + 1, tx - hp:tx + hp + 1][fill] = False
    return a


def remove_marker(a, font_path):
    """The position marker removed: map rebuilt under the ring, then "Chamonix-" typeset again over it."""
    x0, y0, x1, y1 = BOX
    sub = a[y0:y1, x0:x1]
    yy, xx = np.mgrid[y0:y1, x0:x1]
    r = np.hypot(xx - CX, yy - CY)
    text = coverage(font_path, LINE1)
    halo = coverage(font_path, LINE1, stroke=HALO)
    label = np.maximum(halo, coverage(font_path, LINE2, stroke=HALO)) > 0.01
    label |= np.roll(label, 1, 0) | np.roll(label, -1, 0) | np.roll(label, 1, 1) | np.roll(label, -1, 1)
    ring = (r >= R_IN) & (r <= R_OUT)
    rebuilt = exemplar_fill(sub, ring, label & ~ring)
    rebuilt = rebuilt * (1 - HALO_ALPHA * halo[..., None]) + 255.0 * HALO_ALPHA * halo[..., None]
    rebuilt = rebuilt * (1 - text[..., None]) + np.asarray(INK) * text[..., None]
    weight = (np.clip(r - R_IN, 0, 1) * np.clip(R_OUT - r, 0, 1))[..., None]
    a[y0:y1, x0:x1] = sub * (1 - weight) + rebuilt * weight
    return a


def dark_ui(a, sombre, marker):
    """The dark chips, + and - buttons, bottom bar (and marker) of carte-sombre.jpg pasted over the light map."""
    for x0, y0, x1, y1 in (DARK_CHIPS, DARK_ZOOM):
        a[y0:y1, x0:x1] = sombre[y0:y1, x0:x1]
    a[DARK_BAR_Y:] = sombre[DARK_BAR_Y:]
    if marker:
        x0, y0, x1, y1 = BOX
        yy, xx = np.mgrid[y0:y1, x0:x1]
        weight = np.clip(R_OUT + 1.5 - np.hypot(xx - CX, yy - CY), 0, 1)[..., None]
        a[y0:y1, x0:x1] = sombre[y0:y1, x0:x1] * weight + a[y0:y1, x0:x1] * (1 - weight)
    return a


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    font_path = sys.argv[1]
    light = fill_gps_chip(load("carte.jpg"))
    clean = remove_marker(light.copy(), font_path)
    sombre = load("carte-sombre.jpg")
    save(light, "carte.jpg")
    save(clean, "carte-sans-repere.jpg")
    save(dark_ui(light.copy(), sombre, marker=True), "carte-sombre.jpg")
    save(dark_ui(clean.copy(), sombre, marker=False), "carte-sombre-sans-repere.jpg")


if __name__ == "__main__":
    main()
