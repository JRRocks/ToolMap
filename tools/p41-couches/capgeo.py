"""Shared helpers of the previews made on the real captures: georeference of a capture, sampling of the computed
network grids (build_captures.py) at screen pixels, chrome of the map screens (boxes, buttons, bars) as masks."""
import json, math, os
import numpy as np
from PIL import Image, ImageDraw
from dem import lonlat_to_px, px_to_lonlat
from build_captures import VIEWS, georef, screen_to_lonlat, lonlat_to_screen
from reseau2 import classify

DP = 2.625  # screen pixels per dp on the emulator (420 dpi)


def load_grid(work, view):
    info = json.load(open(os.path.join(work, f"grid-{view}.json")))
    data = np.load(os.path.join(work, f"grid-{view}.npz"))
    return info, {k: data[k] for k in data.files}


def sample(info, grid, view, xs, ys, dy=0):
    """Bilinear sample of a grid (z12 DEM cells of the box) at screen pixels (xs, ys) of a capture whose map is
    shifted by dy pixels from the reference view (itineraire-vide: dy = -431)."""
    v = VIEWS[view]
    mpp, zd, gx, gy = georef(v)
    f = info["f"]
    dx0, dy0 = info["dem_origin"]
    bx0, by0 = info["box"][0], info["box"][1]
    X, Y = np.meshgrid(xs, ys)
    GX = (gx + (X - v["cx"])) * f - dx0 - bx0 - 0.5
    GY = (gy + (Y - dy - v["cy"])) * f - dy0 - by0 - 0.5
    h, w = grid.shape
    xi = np.clip(np.floor(GX).astype(int), 0, w - 2)
    yi = np.clip(np.floor(GY).astype(int), 0, h - 2)
    fx = np.clip(GX - xi, 0, 1)
    fy = np.clip(GY - yi, 0, 1)
    return (grid[yi, xi] * (1 - fx) * (1 - fy) + grid[yi, xi + 1] * fx * (1 - fy)
            + grid[yi + 1, xi] * (1 - fx) * fy + grid[yi + 1, xi + 1] * fx * fy)


def rounded_rect_mask(size, rect, r):
    """Mask (L) of a rounded rectangle, antialiased by 4× supersampling."""
    w, h = size
    s = 4
    im = Image.new("L", (w * s, h * s), 0)
    d = ImageDraw.Draw(im)
    x0, y0, x1, y1 = rect
    d.rounded_rectangle((x0 * s, y0 * s, x1 * s - 1, y1 * s - 1), radius=r * s, fill=255)
    return im.resize((w, h), Image.LANCZOS)


def chrome_mask(size, shapes):
    """Union of chrome shapes: ('rect', x0, y0, x1, y1, r) and ('circle', cx, cy, r). 255 where the app draws."""
    w, h = size
    s = 4
    im = Image.new("L", (w * s, h * s), 0)
    d = ImageDraw.Draw(im)
    for sh in shapes:
        if sh[0] == "rect":
            _, x0, y0, x1, y1, r = sh
            d.rounded_rectangle((x0 * s, y0 * s, x1 * s - 1, y1 * s - 1), radius=r * s, fill=255)
        elif sh[0] == "circle":
            _, cx, cy, r = sh
            d.ellipse(((cx - r) * s, (cy - r) * s, (cx + r) * s, (cy + r) * s), fill=255)
    return im.resize((w, h), Image.LANCZOS)


# Chrome of the map captures (measured on the JPEGs: flood fill of the boxes, centre and size of the buttons).
BOX_R = 34
CHROME = {
    "carte-position-eteinte": [("rect", 30, 30, 431, 118, BOX_R), ("rect", 30, 130, 566, 218, BOX_R),
                               ("circle", 990, 1952, 54), ("circle", 990, 2089, 54), ("rect", 0, 2166, 1080, 2400, 0)],
    "rando-hiver-z14": [("rect", 30, 30, 431, 118, BOX_R), ("rect", 30, 130, 507, 218, BOX_R),
                        ("rect", 30, 230, 381, 318, BOX_R), ("rect", 927, 1754, 1045, 1865, 40),
                        ("circle", 990, 1952, 54), ("circle", 990, 2089, 54), ("rect", 0, 2166, 1080, 2400, 0)],
}


def svg_clip_path(shapes, height=2166):
    """SVG path (evenodd) of the map area minus the chrome shapes, for the zones and routes drawn in HTML."""
    parts = [f"M0,0 H1080 V{height} H0 Z"]
    for sh in shapes:
        if sh[0] == "rect":
            _, x0, y0, x1, y1, r = sh
            if y0 >= height:
                continue
            r = min(r, (x1 - x0) / 2, (y1 - y0) / 2)
            parts.append(f"M{x0 + r},{y0} H{x1 - r} A{r},{r} 0 0 1 {x1},{y0 + r} V{y1 - r} A{r},{r} 0 0 1 {x1 - r},{y1} "
                         f"H{x0 + r} A{r},{r} 0 0 1 {x0},{y1 - r} V{y0 + r} A{r},{r} 0 0 1 {x0 + r},{y0} Z")
        elif sh[0] == "circle":
            _, cx, cy, r = sh
            parts.append(f"M{cx - r},{cy} A{r},{r} 0 1 0 {cx + r},{cy} A{r},{r} 0 1 0 {cx - r},{cy} Z")
    return " ".join(parts)
