#!/usr/bin/env python3
"""The made-up map of « Enregistrer une zone » (images 7c to 7e of docs/previews/p41-sortie/, question 17), session
p41-sortie: the country of tools/sortie/carte.py seen from further away, at zoom 10.4, with what lies around it, so that
a zone of 10 x 10 km around the outing fits between the boxes of the top and the panel of the zone.

    python3 tools/sortie/carte_zone.py

writes docs/previews/p41-sortie/carte-zone.svg and tools/sortie/zone.json (its zoom, where the car park is on it, the
zone of 10 x 10 km), read by tools/sortie/scenes.py and OutingSceneRenderTest. Made up like carte.py: the relief of
carte.py where its map is (the same function), made-up hills, forests and a lake around it; nothing is the real place.
"""

import importlib.util
import json
import math
import os
import random
import sys

sys.dont_write_bytecode = True  # no __pycache__ in tools/sortie
HERE = os.path.dirname(os.path.abspath(__file__))
_spec = importlib.util.spec_from_file_location("carte", os.path.join(HERE, "carte.py"))
carte = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(carte)

OUT_SVG = os.path.join(HERE, "..", "..", "docs", "previews", "p41-sortie", "carte-zone.svg")
OUT_JSON = os.path.join(HERE, "zone.json")

W, H = 411, 914  # dp
ZOOM = 10.4
S = 2 ** (12 - ZOOM)  # dp of the map of carte.py (zoom 12) in one dp of this one
M_PER_DP = carte.M_PER_DP * S
ZONE_KM = 10.0
# The middle of the outing on the map of carte.py (car park to summit, Le Grand Mont, Tête des Fayes), and where it is
# here: in the middle of the width, halfway between the boxes of the top and the panel of the zone (images 7c to 7e).
ZONE_C12 = (217.0, 533.0)
ZONE_C = (205.5, 226.0)
VISIBLE = 470  # dp from the top: under it, the panel hides the map (it starts higher)
rng = random.Random(41)


def to12(x, y):
    return ZONE_C12[0] + (x - ZONE_C[0]) * S, ZONE_C12[1] + (y - ZONE_C[1]) * S


def here(x12, y12):
    return ZONE_C[0] + (x12 - ZONE_C12[0]) / S, ZONE_C[1] + (y12 - ZONE_C12[1]) / S


# ---- relief: carte.py's, and around its map made-up hills that fade in beyond its edges --------------------------------

AROUND = [  # x, y (dp of carte.py), height above its slope, spread
    (-300, 170, 700, 150),  # Mont Brûlé
    (-110, 470, 330, 110),
    (-330, 640, 420, 140),
    (-250, -60, 380, 160),
    (700, 300, 760, 160),  # Pointe Noire
    (540, 90, 320, 110),
    (720, 620, 470, 140),
    (600, -80, 420, 150),
    (505, 455, -160, 110),  # the hollow of Lac Long
]


def outside(x, y):
    """How far (dp of carte.py) a point is out of the map of carte.py; 0 on it."""
    dx = max(0.0, -x, x - carte.W)
    dy = max(0.0, -y, y - carte.H)
    return math.hypot(dx, dy)


def elev(x, y):
    e = carte.elev(x, y)
    t = min(1.0, outside(x, y) / 160.0)
    if t > 0:
        w = t * t * (3 - 2 * t)
        for px, py, top, spread in AROUND:
            e += w * top * math.exp(-((x - px) ** 2 + ((y - py) * 0.9) ** 2) / spread**2)
    return e


def contours(level, step=3):
    xs = list(range(-6, W + 7, step))
    ys = list(range(-6, VISIBLE + 7, step))
    grid = [[elev(*to12(x, y)) for x in xs] for y in ys]
    segs = []
    for j in range(len(ys) - 1):
        for i in range(len(xs) - 1):
            v = [grid[j][i], grid[j][i + 1], grid[j + 1][i + 1], grid[j + 1][i]]
            c = [(xs[i], ys[j]), (xs[i + 1], ys[j]), (xs[i + 1], ys[j + 1]), (xs[i], ys[j + 1])]
            pts = []
            for a in range(4):
                b = (a + 1) % 4
                if (v[a] > level) != (v[b] > level):
                    t = (level - v[a]) / (v[b] - v[a])
                    pts.append((c[a][0] + t * (c[b][0] - c[a][0]), c[a][1] + t * (c[b][1] - c[a][1])))
            if len(pts) == 2:
                segs.append(pts)
            elif len(pts) == 4:
                segs += [pts[:2], pts[2:]]
    key = lambda p: (round(p[0], 3), round(p[1], 3))  # noqa: E731
    ends = {}
    for s in segs:
        for p in s:
            ends.setdefault(key(p), []).append(s)
    used, lines = set(), []
    for s in segs:
        if id(s) in used:
            continue
        used.add(id(s))
        line = [s[0], s[1]]
        for forward in (True, False):
            while True:
                tip = line[-1] if forward else line[0]
                nxt = next((t for t in ends[key(tip)] if id(t) not in used), None)
                if nxt is None:
                    break
                used.add(id(nxt))
                other = nxt[1] if key(nxt[0]) == key(tip) else nxt[0]
                if forward:
                    line.append(other)
                else:
                    line.insert(0, other)
        if len(line) >= 4:
            lines.append(line[::2] + [line[-1]])
    return lines


def blob(cx, cy, rx, ry, n=14, wobble=0.18):
    pts = []
    for i in range(n):
        a = 2 * math.pi * i / n
        r = 1 + rng.uniform(-wobble, wobble)
        pts.append((cx + rx * r * math.cos(a), cy + ry * r * math.sin(a)))
    return carte.catmull(pts + pts[:3], per=6)[: n * 6]


def scaled(shapes):
    """Ellipses given in dp of carte.py, here."""
    out = []
    for cx, cy, rx, ry in shapes:
        x, y = here(cx, cy)
        out.append((x, y, rx / S, ry / S))
    return out


def line12(points, per=10):
    return carte.catmull([here(x, y) for x, y in points], per)


# ---- drawing ----------------------------------------------------------------------------------------------------------


def svg():
    path = carte.path
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">',
             f'<rect width="{W}" height="{H}" fill="#F1EEE4"/>']
    meadows = [(70, 840, 120, 70), (330, 850, 110, 60), (-200, 900, 160, 70), (620, 880, 170, 70), (505, 455, 55, 38)]
    forests = [(30, 690, 70, 110), (215, 700, 70, 80), (360, 690, 70, 100), (120, 560, 60, 50), (300, 600, 50, 60),
               (20, 470, 40, 60), (380, 430, 45, 70), (170, 870, 60, 30),
               (-120, 760, 110, 120), (-330, 820, 90, 70), (-60, 600, 50, 80), (-280, 420, 60, 50),
               (500, 700, 80, 130), (700, 820, 100, 60), (480, 330, 45, 80), (760, 430, 50, 60), (-160, 300, 40, 50)]
    rocks = [(carte.SUMMIT[0], carte.SUMMIT[1] - 6, 46, 34), (40, 300, 60, 46), (130, 250, 40, 30),
             (-300, 170, 90, 60), (700, 300, 100, 70), (600, -80, 70, 50), (-250, -60, 80, 50)]
    for cx, cy, rx, ry in scaled(meadows):
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#E6EDCF"/>')
    for cx, cy, rx, ry in scaled(forests):
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#C9DFAE" stroke="#B5D296" stroke-width="0.6"/>')
    for cx, cy, rx, ry in scaled(rocks):
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#E5E1D8" stroke="#D3CCBE" stroke-width="0.5"/>')
    for level in range(600, 3300, 100):
        index = level % 500 == 0
        color, width = ("#C49A66", 0.8) if index else ("#D7BF98", 0.5)
        for line in contours(level):
            parts.append(f'<path d="{path(line)}" fill="none" stroke="{color}" stroke-width="{width}"/>')
    # water: Lac Vert and the tarn of carte.py, Lac Long in its hollow, the streams down to the valley
    for cx, cy, rx, ry in scaled([(178, 606, 14, 9), (96, 360, 11, 7), (505, 455, 30, 11)]):
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry, wobble=0.1), True)}" fill="#AAD3DF" stroke="#8DBCCB" '
                     f'stroke-width="0.6"/>')
    for stream in ([(170, 614), (150, 650), (120, 690), (84, 730), (50, 790), (30, 914)],
                   [(96, 367), (80, 430), (60, 520), (40, 600), (22, 700), (0, 830)],
                   [(505, 466), (500, 600), (490, 720), (470, 860)],
                   [(-200, 260), (-180, 420), (-150, 600), (-120, 860)]):
        parts.append(f'<path d="{path(line12(stream))}" fill="none" stroke="#8DBCCB" stroke-width="1.0"/>')
    # the valley road along the bottom of the map, the road up to the car park
    valley = line12([(-420, 905), (-200, 890), (-10, 880), (120, 850), (250, 860), (420, 830), (620, 850), (840, 830)])
    parts.append(f'<path d="{path(valley)}" fill="none" stroke="#E7C878" stroke-width="4.2" stroke-linecap="round"/>')
    parts.append(f'<path d="{path(valley)}" fill="none" stroke="#F7E7A8" stroke-width="2.8" stroke-linecap="round"/>')
    road = line12([(-10, 905), (30, 872), (60, 826), (92, 798)], 6)
    parts.append(f'<path d="{path(road)}" fill="none" stroke="#BDB6A8" stroke-width="3.2" stroke-linecap="round"/>')
    parts.append(f'<path d="{path(road)}" fill="none" stroke="#FFFFFF" stroke-width="2.0" stroke-linecap="round"/>')
    # the hiking trail of carte.py, as the map draws it at this zoom
    trail = [here(x, y) for x, y in carte.TRAIL]
    parts.append(f'<path d="{path(trail)}" fill="none" stroke="#E0766A" stroke-width="1.0" stroke-dasharray="2.5 1.5"/>')

    def text(x12, y12, s, size=8.5, color="#5B4A36", italic=False, weight=400, anchor="start", dx=0.0, dy=0.0):
        x, y = here(x12, y12)
        style = ' font-style="italic"' if italic else ""
        parts.append(f'<text x="{x + dx:.1f}" y="{y + dy:.1f}" font-family="Roboto, Arial, sans-serif" '
                     f'font-size="{size}" fill="{color}" font-weight="{weight}" text-anchor="{anchor}"{style} '
                     f'paint-order="stroke" stroke="#F6F4EC" stroke-width="2.2">{s}</text>')

    def peak(x12, y12):
        x, y = here(x12, y12)
        parts.append(f'<path d="M{x:.1f},{y - 4:.1f} l3.5,5.5 h-7z" fill="#5B4A36"/>')

    sx, sy = carte.SUMMIT
    peak(sx, sy)
    text(sx, sy, "Pointe de la Combe", 8.5, weight=500, anchor="middle", dy=-7)
    peak(42.5, 268)
    text(42.5, 268, "Le Grand Mont", 8.5, anchor="end", dx=-5, dy=3)
    peak(395, 560)
    text(395, 560, "Tête des Fayes", 8.5, dx=5, dy=3)
    peak(-300, 170)
    text(-300, 170, "Mont Brûlé", 8.5, anchor="middle", dy=-7)
    peak(700, 300)
    text(700, 300, "Pointe Noire", 8.5, anchor="middle", dy=-7)
    text(505, 455, "Lac Long", 8, color="#2F6F99", italic=True, anchor="middle", dy=11)
    text(215, 705, "Bois des Fayes", 8.5, color="#4E7A35", italic=True, anchor="middle", dy=0)
    # the car park: a small P at this zoom
    px, py = here(*carte.PARK_DP)
    parts.append(f'<rect x="{px - 4.5:.1f}" y="{py - 4.5:.1f}" width="9" height="9" rx="1.8" fill="#2F6FB5"/>')
    parts.append(f'<text x="{px:.1f}" y="{py + 3:.1f}" font-family="Roboto, Arial, sans-serif" font-size="7.5" '
                 f'font-weight="700" fill="#fff" text-anchor="middle">P</text>')
    parts.append("</svg>")
    return "\n".join(parts) + "\n"


def main():
    with open(OUT_SVG, "w", encoding="utf-8") as f:
        f.write(svg())
    park_x, park_y = here(*carte.PARK_DP)
    centre = carte.latlon(*to12(W / 2, H / 2))
    zone_lat, zone_lon = carte.latlon(*ZONE_C12)
    half_lat = ZONE_KM * 500 / 111_132.0
    half_lon = ZONE_KM * 500 / (111_320.0 * math.cos(math.radians(carte.PARK[0])))
    data = {
        "width": W, "height": H, "zoom": ZOOM, "metersPerDp": round(M_PER_DP, 4),
        "park": {"x": round(park_x, 3), "y": round(park_y, 3), "lat": carte.PARK[0], "lon": carte.PARK[1]},
        "centre": {"lat": round(centre[0], 6), "lon": round(centre[1], 6)},
        "zone": {"west": round(zone_lon - half_lon, 6), "south": round(zone_lat - half_lat, 6),
                 "east": round(zone_lon + half_lon, 6), "north": round(zone_lat + half_lat, 6)},
    }
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    side = ZONE_KM * 1000 / M_PER_DP
    print(f"m/dp {M_PER_DP:.3f}, zone {side:.0f} dp from {ZONE_C[1] - side / 2:.0f} to {ZONE_C[1] + side / 2:.0f}, "
          f"car park at {park_x:.0f},{park_y:.0f}, centre {centre[0]:.5f}, {centre[1]:.5f}")


if __name__ == "__main__":
    main()
