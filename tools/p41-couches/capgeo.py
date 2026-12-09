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
            d.rounded_rectangle((round(x0 * s), round(y0 * s), round(x1 * s) - 1, round(y1 * s) - 1),
                                radius=round(r * s), fill=255)
        elif sh[0] == "circle":
            _, cx, cy, r = sh
            d.ellipse((round((cx - r) * s), round((cy - r) * s), round((cx + r) * s) - 1, round((cy + r) * s) - 1),
                      fill=255)
    return im.resize((w, h), Image.LANCZOS)


# Chrome of the map captures, measured on the JPEGs (edges of the white boxes and buttons, 2026-12-08; right edges of
# the boxes measured again on 2026-12-09: the first column of map, 564 for the scale of Chamonix, not 566): the boxes are
# MapPills of 32 px corners, 12 dp (32 px) from the edges and 8 dp (21 px) apart less their height; + and − are discs
# of 57.75 px radius (44 dp), ⇄ a rounded square; the bottom bar starts at 2168. A modal sheet brings the status bar
# back: the boxes come down by 63 px, the map does not move.
BOX_R = 32
PLUS, MINUS = ("circle", 990, 1952, 57.75), ("circle", 990, 2089, 57.75)
BAR = ("rect", 0, 2168, 1080, 2400, 0)
CHROME = {
    "carte-position-eteinte": [("rect", 32, 32, 429, 116, BOX_R), ("rect", 32, 132, 564, 216, BOX_R), PLUS, MINUS,
                               BAR],
    "rando-hiver-z14": [("rect", 32, 32, 429, 116, BOX_R), ("rect", 32, 132, 505, 216, BOX_R),
                        ("rect", 32, 232, 379, 316, BOX_R), ("rect", 928, 1757, 1038, 1862, 31.5), PLUS, MINUS, BAR],
    # the same boxes under the sheet of a layer (fiche-ign-pentes.jpg: the sheet from 836 to 2135, 42 px corners)
    "fiche-ign-pentes": [("rect", 32, 32, 429, 116, BOX_R), ("rect", 32, 132, 505, 216, BOX_R),
                         ("rect", 32, 232, 379, 316, BOX_R), ("rect", 32, 836, 1047, 2135, 42), BAR],
    # the sheet of the waypoint « Aiguille du Midi » (waypoint-fiche-menu.jpg): boxes 63 px lower, the waypoint and
    # the centre ring at the centre, the sheet from 1389
    "waypoint-fiche-menu": [("rect", 32, 95, 429, 179, BOX_R), ("rect", 32, 195, 564, 279, BOX_R),
                            ("rect", 32, 295, 360, 379, BOX_R), ("circle", 540, 1200, 31),
                            ("rect", 0, 1389, 1080, 2400, 73.5)],
    # the menu of the point central at L'Alpe d'Huez (menu-point-central.jpg): the boxes (the third one, GPS, mostly
    # under the menu), the menu from 230 to 1095 with its 16 dp corners and its tip down to 1110 at the centre, the
    # two red waypoints of the capture, + −, the bar
    "menu-point-central": [("rect", 32, 32, 430, 116, BOX_R), ("rect", 32, 132, 563, 216, BOX_R),
                           ("rect", 32, 232, 160, 316, BOX_R), ("rect", 120, 229, 960, 1096, 42),
                           ("rect", 512, 1088, 568, 1100, 0), ("rect", 524, 1098, 556, 1106, 0),
                           ("rect", 534, 1104, 546, 1111, 0), ("circle", 340, 1365, 30), ("circle", 339, 1742, 30),
                           PLUS, MINUS, BAR],
    # OpenStreetMap at Chamonix, 1:42,071 (carte.jpg): the three boxes, the third one the GPS with its barometer line
    "carte": [("rect", 32, 32, 430, 116, BOX_R), ("rect", 32, 132, 486, 216, BOX_R), ("rect", 32, 232, 473, 464, BOX_R),
              PLUS, MINUS, BAR],
    # the route editor (itineraire-vide.jpg): + and − above its panel (from 1321), the crosshair at (540, 768)
    "itineraire-vide": [("rect", 32, 32, 429, 116, BOX_R), ("rect", 32, 132, 564, 216, BOX_R),
                        ("circle", 990, 1105, 57.75), ("circle", 990, 1242, 57.75),
                        ("rect", 32, 1321, 1047, 2135, 42), BAR],
}
# The proposed route editor (09), on the map of itineraire-vide.jpg: the figures of the route in place of the boxes
# (RouteStatsCard, 32 to 168), two legend pills under them (bottom at 512), the panel from 1025 (it has a card of one
# line), + and − 296 px higher than in the capture. The crosshair goes half way between the top chrome and the panel,
# with the integer division of MapScreen (1200.5 + (512 - (2400 - 1025)) / 2 = 769.5): where it is in the capture, so
# the map does not move. The capture's panel spans x 32 to 1048, rows 1321 to 2136; its + and − are discs of 58 px.
ROUTE_PANEL_TOP = 1025
ROUTE_PILLS_BOTTOM = 512
ROUTE_RING = (540.5, 769.5)
ROUTE_CHROME = [("rect", 32, ROUTE_PANEL_TOP, 1048, 2136, 42), ("circle", 990, 809, 58), ("circle", 990, 945.5, 58),
                BAR]


def svg_clip_path(shapes, height=2168):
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
