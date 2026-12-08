"""Invented quiet zones and the example route of the previews, on the « Rando Hiver » capture near Argentière
(rando-hiver-z14-sans-snowbase.jpg, 1:84,059, centre 45.97860, 6.95670). Points are screen pixels of the capture;
the script gives their coordinates, the lengths, the climb (Terrarium relief, grids of build_captures.py) and the
walking time (DIN 33466: 4 km/h, 300 m/h up, 500 m/h down; the longer of the two plus half the shorter).
The zones are NOT the zones of Biodiv'Sports (not reachable from the session): they only show the drawing.

Usage: route_zones.py <grids dir>  (writes <grids dir>/route.json)
"""
import json, math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from capgeo import load_grid, sample
from build_captures import VIEWS, georef, screen_to_lonlat

GRIDS = sys.argv[1]
V = VIEWS["letour"]
MPP = georef(V)[0]
info, G = load_grid(GRIDS, "letour")

ZONES = [
    dict(id="q1", kind="active", name="Tétras-lyre · Pierre à Bosson", species="Tétras-lyre", months=[12, 1, 2, 3, 4, 5, 6],
         px=[(300, 1250), (380, 1222), (455, 1188), (520, 1168), (585, 1172), (612, 1205), (590, 1240), (520, 1262),
             (455, 1282), (440, 1300), (420, 1325), (360, 1330), (305, 1318), (285, 1285)]),
    dict(id="q3", kind="active", name="Tétras-lyre · Le Planet", species="Tétras-lyre", months=[12, 1, 2, 3, 4, 5, 6],
         px=[(180, 760), (260, 720), (350, 740), (380, 800), (320, 850), (220, 840)]),
    dict(id="q2", kind="off", name="Aigle royal · Péclerey", species="Aigle royal", months=[2, 3, 4, 5, 6, 7],
         px=[(600, 930), (690, 900), (770, 940), (760, 1020), (680, 1050), (610, 1010)]),
    dict(id="r1", kind="rule", name="Réserve naturelle", species=None, months=list(range(1, 13)),
         px=[(480, 1340), (560, 1310), (650, 1330), (700, 1400), (680, 1480), (590, 1500), (520, 1460), (490, 1400)]),
]
ROUTE = [(78, 1198), (110, 1200), (160, 1215), (205, 1240), (235, 1262), (300, 1285), (370, 1290), (425, 1293),
         (470, 1300), (505, 1322), (535, 1368)]
DETOUR = [(78, 1198), (110, 1200), (160, 1215), (205, 1240), (235, 1262), (262, 1300), (300, 1338), (360, 1352),
          (425, 1345), (465, 1330), (505, 1340), (535, 1368)]
# The recording of the alert preview: the walker comes from Argentière and enters the first zone just before the
# centre of the screen, where the map follows its position.
TRACK = [(78, 1198), (110, 1180), (170, 1160), (240, 1150), (310, 1148), (380, 1150), (440, 1158), (495, 1170),
         (540, 1200)]
ALERT_AT = (540, 1200)


def inside(pt, poly):
    x, y = pt
    c = False
    n = len(poly)
    for i in range(n):
        x1, y1 = poly[i]
        x2, y2 = poly[(i + 1) % n]
        if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1:
            c = not c
    return c


def densify(points, step=2.0):
    out = [points[0]]
    for (x0, y0), (x1, y1) in zip(points, points[1:]):
        n = max(1, int(math.hypot(x1 - x0, y1 - y0) / step))
        for k in range(1, n + 1):
            out.append((x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n))
    return out


def stats(points):
    pts = densify(points)
    xs = np.array([p[0] for p in pts]) + 0.5
    ys = np.array([p[1] for p in pts]) + 0.5
    ele = np.array([float(sample(info, G["elev"], "letour", np.array([x]), np.array([y]))[0, 0]) for x, y in zip(xs, ys)])
    # Smoothing over ≈ 50 m, as a GPS track would be, before counting the climb.
    k = 5
    sm = np.convolve(np.pad(ele, k, mode="edge"), np.ones(2 * k + 1) / (2 * k + 1), mode="valid")
    d = np.diff(sm)
    up, down = float(d[d > 0].sum()), float(-d[d < 0].sum())
    length = sum(math.hypot(x1 - x0, y1 - y0) for (x0, y0), (x1, y1) in zip(points, points[1:])) * MPP
    th = length / 4000.0
    tv = up / 300.0 + down / 500.0
    hours = max(th, tv) + min(th, tv) / 2
    crossed = {}
    for z in ZONES:
        n_in = sum(inside(p, z["px"]) for p in pts)
        if n_in:
            crossed[z["id"]] = round(n_in * 2 * MPP)
    minutes = round(hours * 60)
    return dict(length_m=round(length), up_m=round(up), down_m=round(down), minutes=minutes,
                duration=f"{minutes // 60} h {minutes % 60:02d}" if minutes >= 60 else f"{minutes} min",
                start_ele=round(ele[0]), end_ele=round(ele[-1]), crossed_m=crossed)


out = dict(zones=[], route=dict(px=ROUTE, **stats(ROUTE)), detour=dict(px=DETOUR, **stats(DETOUR)),
           alert_at=ALERT_AT, track=dict(px=TRACK, **stats(TRACK)), alert_in=[z["id"] for z in ZONES if inside(ALERT_AT, z["px"])], mpp=MPP)
for z in ZONES:
    zz = dict(z)
    zz["lonlat"] = [list(map(lambda v: round(v, 6), screen_to_lonlat(V, x, y))) for x, y in z["px"]]
    # Area of the polygon (shoelace), in hectares.
    a = 0.0
    for (x0, y0), (x1, y1) in zip(z["px"], z["px"][1:] + z["px"][:1]):
        a += x0 * y1 - x1 * y0
    zz["area_ha"] = round(abs(a) / 2 * MPP * MPP / 1e4, 1)
    out["zones"].append(zz)
out["route"]["lonlat"] = [list(map(lambda v: round(v, 6), screen_to_lonlat(V, x, y))) for x, y in ROUTE]
json.dump(out, open(os.path.join(GRIDS, "route.json"), "w"), ensure_ascii=False, indent=1)
print(json.dumps({k: out[k] for k in ("route", "detour", "alert_in")}, ensure_ascii=False))
print([(z["id"], z["area_ha"]) for z in out["zones"]])
