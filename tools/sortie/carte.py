#!/usr/bin/env python3
"""Made-up topographic map of the previews of P41.6 to P41.8 (docs/previews/p41-sortie/), session p41-sortie.

The map fills a phone screen of 411 x 914 dp (the emulator of the checks: 1080 x 2400 px, 420 dpi), at zoom 12 as the
captures of the master session (« 1:84,138 », 500 m bar). It is made up: hills, contours every 50 m, forests, lakes,
the trail from the car park to the summit. It is placed over the centre of Chamonix only so that the times of the sun
are the ones of p41-relief (45.9237, 6.8694, 1041 m: the car park of the example); nothing on it is the real place.

    python3 tools/sortie/carte.py

writes docs/previews/p41-sortie/carte.svg and tools/sortie/trace.json (the trail in dp, its length in km, where the
times of the example fall on it, and the latitude and longitude of each point, for the texts of the previews).
"""

import json
import math
import os
import random

W, H = 411, 914  # dp
ZOOM = 12.0
PARK = (45.92370, 6.86940)  # the car park, centre of Chamonix as in p41-relief
PARK_DP = (92.0, 790.0)
TRAIL_KM = 8.26  # from the car park to the summit (tools/sortie/demi_tour.py: 5.2 + 3.06 km)
M_PER_DP = 40075016.686 * math.cos(math.radians(PARK[0])) / (512 * 2**ZOOM)  # MapLibre: 512 dp tiles

HERE = os.path.dirname(os.path.abspath(__file__))
OUT_SVG = os.path.join(HERE, "..", "..", "docs", "previews", "p41-sortie", "carte.svg")
OUT_JSON = os.path.join(HERE, "trace.json")
random.seed(11)


def latlon(x, y):
    """Latitude and longitude of a point of the screen (north up), from the car park."""
    north = (PARK_DP[1] - y) * M_PER_DP
    east = (x - PARK_DP[0]) * M_PER_DP
    lat = PARK[0] + north / 111_132.0
    lon = PARK[1] + east / (111_320.0 * math.cos(math.radians(PARK[0])))
    return lat, lon


# ---- the trail: a smooth line through these points, scaled about the car park to 8.26 km -----------------------------

SHAPE = [
    (92, 790), (119, 776), (125, 751), (157, 741), (160, 714), (189, 702), (188, 673), (213, 658), (207, 628),
    (228, 611), (219, 578), (236, 560), (225, 526), (242, 507), (230, 473), (248, 454), (238, 422), (259, 405),
    (253, 374), (278, 359), (318, 352),
]


def catmull(points, per=24):
    out = []
    n = len(points)
    for i in range(n - 1):
        p0, p1, p2, p3 = points[max(i - 1, 0)], points[i], points[i + 1], points[min(i + 2, n - 1)]
        for k in range(per):
            t = k / per
            t2, t3 = t * t, t * t * t
            out.append(tuple(
                0.5 * (2 * p1[j] + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2
                       + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in (0, 1)))
    out.append(points[-1])
    return out


def length(pts):
    return sum(math.dist(pts[i], pts[i + 1]) for i in range(len(pts) - 1))


raw = catmull(SHAPE)
k = TRAIL_KM * 1000 / M_PER_DP / length(raw)
TRAIL = [(PARK_DP[0] + (x - PARK_DP[0]) * k, PARK_DP[1] + (y - PARK_DP[1]) * k) for x, y in raw]
SUMMIT = TRAIL[-1]


def at_km(km):
    """The point of the trail `km` from the car park."""
    target = km * 1000 / M_PER_DP
    run = 0.0
    for i in range(len(TRAIL) - 1):
        d = math.dist(TRAIL[i], TRAIL[i + 1])
        if run + d >= target:
            t = (target - run) / d
            return TRAIL[i][0] + t * (TRAIL[i + 1][0] - TRAIL[i][0]), TRAIL[i][1] + t * (TRAIL[i + 1][1] - TRAIL[i][1])
        run += d
    return TRAIL[-1]


# ---- terrain ----------------------------------------------------------------------------------------------------------

PEAKS = [  # x, y, height above the slope, spread
    (SUMMIT[0], SUMMIT[1], 360, 95),
    (40, 300, 520, 150),  # Le Grand Mont
    (395, 560, 260, 120),  # Tête des Fayes
]


def elev(x, y):
    e = 1000 + (H - y) * 0.95
    for px, py, top, spread in PEAKS:
        e += top * math.exp(-((x - px) ** 2 + ((y - py) * 0.9) ** 2) / spread**2)
    e += 35 * math.sin(x / 29.0) * math.cos(y / 41.0)
    # the valley of the car park
    e -= 130 * math.exp(-((x - 60) ** 2) / 90**2 - ((y - 860) ** 2) / 160**2)
    return e


def contours(level, step=3):
    xs = [x for x in range(-6, W + 7, step)]
    ys = [y for y in range(-6, H + 7, step)]
    grid = [[elev(x, y) for x in xs] for y in ys]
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


def path(pts, closed=False):
    d = f"M{pts[0][0]:.1f},{pts[0][1]:.1f}" + "".join(f"L{x:.1f},{y:.1f}" for x, y in pts[1:])
    return d + ("Z" if closed else "")


def blob(cx, cy, rx, ry, n=14, wobble=0.18):
    pts = []
    for i in range(n):
        a = 2 * math.pi * i / n
        r = 1 + random.uniform(-wobble, wobble)
        pts.append((cx + rx * r * math.cos(a), cy + ry * r * math.sin(a)))
    return catmull(pts + pts[:3], per=6)[: n * 6]


# ---- drawing ----------------------------------------------------------------------------------------------------------


def svg():
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">',
             f'<rect width="{W}" height="{H}" fill="#F1EEE4"/>']
    # meadows of the valley, forests of the slopes, scree and rock near the tops
    for cx, cy, rx, ry in [(70, 840, 120, 70), (330, 850, 110, 60)]:
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#E6EDCF"/>')
    for cx, cy, rx, ry in [(30, 690, 70, 110), (215, 700, 70, 80), (360, 690, 70, 100), (120, 560, 60, 50),
                           (300, 600, 50, 60), (20, 470, 40, 60), (380, 430, 45, 70), (170, 870, 60, 30)]:
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#C9DFAE" stroke="#B5D296" stroke-width="0.7"/>')
    for cx, cy, rx, ry in [(SUMMIT[0], SUMMIT[1] - 6, 46, 34), (40, 300, 60, 46), (130, 250, 40, 30)]:
        parts.append(f'<path d="{path(blob(cx, cy, rx, ry), True)}" fill="#E5E1D8" stroke="#D3CCBE" stroke-width="0.6"/>')
    for level in range(1050, 2450, 50):
        index = level % 250 == 0
        color, width = ("#C49A66", 0.9) if index else ("#D7BF98", 0.55)
        for line in contours(level):
            parts.append(f'<path d="{path(line)}" fill="none" stroke="{color}" stroke-width="{width}"/>')
    # water: Lac Vert near the trail, a tarn under Le Grand Mont, the streams
    lake = blob(178, 606, 14, 9, wobble=0.12)
    parts.append(f'<path d="{path(lake, True)}" fill="#AAD3DF" stroke="#8DBCCB" stroke-width="0.8"/>')
    tarn = blob(96, 360, 11, 7, wobble=0.12)
    parts.append(f'<path d="{path(tarn, True)}" fill="#AAD3DF" stroke="#8DBCCB" stroke-width="0.8"/>')
    for stream in ([(170, 614), (150, 650), (120, 690), (84, 730), (50, 790), (30, 914)],
                   [(96, 367), (80, 430), (60, 520), (40, 600), (22, 700)]):
        parts.append(f'<path d="{path(catmull(stream, 10))}" fill="none" stroke="#8DBCCB" stroke-width="1.3"/>')
    # the valley road to the car park, a track to a farm
    road = catmull([(-10, 905), (30, 872), (60, 826), (92, 798)], 10)
    parts.append(f'<path d="{path(road)}" fill="none" stroke="#BDB6A8" stroke-width="5.5" stroke-linecap="round"/>')
    parts.append(f'<path d="{path(road)}" fill="none" stroke="#FFFFFF" stroke-width="3.8" stroke-linecap="round"/>')
    valley = catmull([(-10, 880), (120, 850), (250, 860), (420, 830)], 10)
    parts.append(f'<path d="{path(valley)}" fill="none" stroke="#E7C878" stroke-width="5" stroke-linecap="round"/>')
    parts.append(f'<path d="{path(valley)}" fill="none" stroke="#F7E7A8" stroke-width="3.4" stroke-linecap="round"/>')
    # the hiking trail as the map draws it (red dashes), and a path to the lake
    parts.append(f'<path d="{path(TRAIL)}" fill="none" stroke="#E0766A" stroke-width="1.2" stroke-dasharray="3 2"/>')
    to_lake = catmull([at_km(3.35), (200, 612), (190, 608)], 8)
    parts.append(f'<path d="{path(to_lake)}" fill="none" stroke="#E0766A" stroke-width="1.0" stroke-dasharray="3 2"/>')

    def text(x, y, s, size=8.5, color="#5B4A36", italic=False, weight=400, anchor="start"):
        style = ' font-style="italic"' if italic else ""
        parts.append(f'<text x="{x:.1f}" y="{y:.1f}" font-family="Roboto, Arial, sans-serif" font-size="{size}" '
                     f'fill="{color}" font-weight="{weight}" text-anchor="{anchor}"{style} paint-order="stroke" '
                     f'stroke="#F6F4EC" stroke-width="2.2">{s}</text>')

    sx, sy = SUMMIT
    parts.append(f'<path d="M{sx:.1f},{sy - 7:.1f} l5,8 h-10z" fill="#5B4A36"/>')
    # above the summit: to its right the name ran off the screen, and the target ring of « Aller vers » (30 dp) hid it
    text(sx, sy - 27, "Pointe de la Combe", 9, weight=500, anchor="middle")
    text(sx, sy - 17.5, "1932 m", 8, anchor="middle")
    # Le Grand Mont: its mark at the top of its relief (the top is 2148 m at 42.5, 268 dp; the mark covers 2141 to
    # 2146 m, inside the ring of 2100 m) and its name beside it, all between 274 and 293 dp: a band that every scene
    # shows whole or hides whole. Images 3 and 4 show it under their bands (which end at 270 and 272 dp), 10 above its
    # panel (whose shadow starts at 312 dp); the banner of 5 (down to 296 dp), the panel of 14 (294 dp) and the panels
    # of 11 and 17 (from 254 dp) hide it whole.
    parts.append('<path d="M40,276 l5,8 h-10z" fill="#5B4A36"/>')
    text(48, 282, "Le Grand Mont", 8.5)
    text(48, 291.5, "2186 m", 8)
    text(162, 600, "Lac Vert", 8.5, color="#2F6F99", italic=True, anchor="end")
    text(104, 352, "Lac du Mont", 8, color="#2F6F99", italic=True)
    text(214, 690, "Bois des Fayes", 9, color="#4E7A35", italic=True)
    text(16, 600, "Combe Noire", 8.5, color="#6B5B45", italic=True)
    text(300, 545, "Tête des Fayes", 8.5)
    # the car park
    px, py = PARK_DP
    parts.append(f'<rect x="{px - 7:.1f}" y="{py - 7:.1f}" width="14" height="14" rx="2.5" fill="#2F6FB5"/>')
    parts.append(f'<text x="{px:.1f}" y="{py + 4.5:.1f}" font-family="Roboto, Arial, sans-serif" font-size="11" '
                 f'font-weight="700" fill="#fff" text-anchor="middle">P</text>')
    text(px + 11, py + 3, "Parking des Granges", 8.5, color="#2F4F70")
    text(px + 11, py + 13, "1041 m", 8)
    parts.append("</svg>")
    return "\n".join(parts) + "\n"


def main():
    with open(OUT_SVG, "w", encoding="utf-8") as f:
        f.write(svg())
    marks = {}
    # Where the walker of tools/sortie/demi_tour.py is: 12:05, 12:30 (half an hour before turning back), 13:00 (the
    # turnaround time for the last sun behind the ridges, 16:06), 13:55 on the way back (1.82 km walked back).
    for name, km in [("depart", 0.0), ("midi", 5.2), ("bientot", 5.80), ("demi-tour", 6.53), ("sommet", TRAIL_KM),
                     ("lac", 3.35), ("samedi-16h42", 0.74), ("retour", 6.53 - 1.82)]:
        x, y = at_km(km)
        lat, lon = latlon(x, y)
        marks[name] = {"km": km, "x": round(x, 2), "y": round(y, 2), "lat": round(lat, 5), "lon": round(lon, 5)}
    clat, clon = latlon(W / 2, H / 2)
    data = {
        "width": W, "height": H, "zoom": ZOOM, "metersPerDp": round(M_PER_DP, 4),
        "centre": {"lat": round(clat, 5), "lon": round(clon, 5)},
        "trailKm": TRAIL_KM,
        "trail": [[round(x, 2), round(y, 2)] for x, y in TRAIL[::2] + [TRAIL[-1]]],
        "marks": marks,
    }
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    print(f"m/dp {M_PER_DP:.3f}, trail {length(TRAIL):.1f} dp, summit at {SUMMIT[0]:.0f},{SUMMIT[1]:.0f}, "
          f"centre {clat:.5f}, {clon:.5f}")
    for name, m in marks.items():
        print(f"  {name}: {m['km']} km at {m['x']:.0f},{m['y']:.0f} = {m['lat']:.5f}, {m['lon']:.5f}")


if __name__ == "__main__":
    main()
