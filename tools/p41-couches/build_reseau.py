"""Builds the « Réseau mobile » images of the previews: relief background, computed levels from the real ANFR sites
(file of 2026-12-03) for the four operators, overlays for the three palettes, antennas and texts in screen pixels."""
import json, math, sys, time, os
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dem import mosaic, lonlat_to_px, px_to_lonlat, ground_m_per_px
from fond2 import render, window, to_screen
from reseau2 import site_scores, classify, RANGE_M
OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
CX, CY, ZOOM, SCALE = float(sys.argv[3]), float(sys.argv[4]), 13, 2
PAL = {"A": [(21, 101, 192, 120), (66, 165, 245, 105), (144, 202, 249, 105), (211, 47, 47, 170)],
       "B": [(46, 125, 50, 105), (192, 202, 51, 110), (251, 140, 0, 115), (229, 57, 53, 105)],
       "C": [(0, 0, 0, 0), (0, 0, 0, 0), (251, 140, 0, 150), (211, 47, 47, 185)]}
t0 = time.time()
geo = render(CX, CY, ZOOM, out=os.path.join(OUT, "fond-reseau.png"))
Image.open(os.path.join(OUT, "fond-reseau.png")).convert("RGB").save(os.path.join(OUT, "fond-reseau.jpg"), quality=84, optimize=True)
os.remove(os.path.join(OUT, "fond-reseau.png"))
zg = geo["z"]
print("fond", round(time.time() - t0, 1), "s")
x0, y0, x1, y1 = window(CX, CY, ZOOM, 360, 760)
west, north = px_to_lonlat(x0, y0, ZOOM); east, south = px_to_lonlat(x1, y1, ZOOM)
Z = 12
m = 0.272
dem, dx0, dy0, st = mosaic(west - m / math.cos(math.radians(CY)), south - m, east + m / math.cos(math.radians(CY)), north + m, Z)
f = 2 ** (Z - ZOOM)
bx0, by0 = int(math.floor(x0 * f - dx0)) - 2, int(math.floor(y0 * f - dy0)) - 2
bx1, by1 = int(math.ceil(x1 * f - dx0)) + 2, int(math.ceil(y1 * f - dy0)) + 2
box = (bx0, by0, bx1, by1)
sites = json.load(open(sys.argv[2]))
GEN = {"2G": "2G", "3G": "3G", "4G": "4G", "5G": "5G"}
grids, stats, used = {}, {}, 0
t = time.time()
mpp = ground_m_per_px(CY, Z)
for s in sites:
    systems = []
    for op, name, gen, az in s["systems"]:
        try:
            mhz = int(name.split()[-1])
        except ValueError:
            continue
        systems.append((op, GEN.get(gen, "4G"), mhz, [int(a) for a in az.split("|") if a]))
    if not systems:
        continue
    ax, ay = lonlat_to_px(s["lon"], s["lat"], Z)
    ax -= dx0; ay -= dy0
    nx, ny = min(max(ax, bx0), bx1), min(max(ay, by0), by1)
    if math.hypot(nx - ax, ny - ay) * mpp > max(RANGE_M.get(x[2], 15000) for x in systems):
        continue
    site = dict(lon=s["lon"], lat=s["lat"], height=s["height"] or 25.0, azimuths=s["azimuths"], systems=systems)
    if site_scores(dem, dx0, dy0, Z, site, box, grids, stats):
        used += 1
calc_s = time.time() - t
print(f"calcul : {used} sites, {calc_s:.1f} s, {stats}, mosaïque {st['tiles']} tuiles {st['bytes']/1e6:.1f} Mo")
bw, bh = bx1 - bx0 + 1, by1 - by0 + 1
def grid(key):
    return grids.get(key, np.full(bw * bh, -99.0, dtype=np.float32)).reshape(bh, bw)
ops = ["orange", "sfr", "bouygues", "free"]
G = {f"{op}-{u}": grid((op, u)) for op in ops for u in ("voix", "data")}
G["tous-voix"] = np.max([G[f"{op}-voix"] for op in ops], axis=0)
# Screen sampling: the screen pixel (sx, sy) (css px * SCALE) sits at global z13 px x0 + sx/SCALE, i.e. z12 px *f.
W, H = 360 * SCALE, 760 * SCALE
sx = (np.arange(W) + 0.5) / SCALE; sy = (np.arange(H) + 0.5) / SCALE
gx = (x0 + sx) * f - dx0 - bx0 - 0.5; gy = (y0 + sy) * f - dy0 - by0 - 0.5
def sample(g):
    X, Y = np.meshgrid(gx, gy)
    xi = np.clip(np.floor(X).astype(int), 0, bw - 2); yi = np.clip(np.floor(Y).astype(int), 0, bh - 2)
    fx, fy = X - xi, Y - yi
    return (g[yi, xi] * (1 - fx) * (1 - fy) + g[yi, xi + 1] * fx * (1 - fy) + g[yi + 1, xi] * (1 - fx) * fy + g[yi + 1, xi + 1] * fx * fy)
def hatch_mask(spacing=11, width=3):
    yy, xx = np.mgrid[0:H, 0:W]
    return ((xx + yy) % spacing) < width
HM = hatch_mask()
def overlay(cls, pal, name):
    rgba = np.zeros((H, W, 4), dtype=np.uint8)
    cols = PAL[pal]
    for k, c in zip((3, 2, 1), cols[:3]):
        rgba[cls == k] = c
    none = cls == 0
    if pal == "B":
        rgba[none] = cols[3]
    else:
        rgba[none] = (cols[3][0], cols[3][1], cols[3][2], 26 if pal == "A" else 34)
        rgba[none & HM] = cols[3]
    if pal == "C":
        weak = cls == 1
        rgba[weak] = (0, 0, 0, 0)
        rgba[weak & HM] = cols[2]
    Image.fromarray(rgba, "RGBA").save(os.path.join(OUT, name), optimize=True)
scores = {k: sample(v) for k, v in G.items()}
cls = {k: classify(v) for k, v in scores.items()}
overlay(cls["sfr-voix"], "A", "reseau-A.png")
overlay(cls["sfr-voix"], "B", "reseau-B.png")
overlay(cls["sfr-voix"], "C", "reseau-C.png")
overlay(cls["tous-voix"], "A", "reseau-tous.png")
np.save(os.path.join(OUT, "cls-sfr-voix.npy"), cls["sfr-voix"])
np.save(os.path.join(OUT, "cls-tous-voix.npy"), cls["tous-voix"])
shares = {k: [round(float((c == q).mean()), 3) for q in (3, 2, 1, 0)] for k, c in cls.items()}
# Antennas in the window.
ants = []
for s in sites:
    px, py = to_screen(geo, s["lon"], s["lat"])
    if -10 <= px / SCALE <= 370 and -10 <= py / SCALE <= 770:
        ants.append(dict(x=px / SCALE, y=py / SCALE, ops=sorted({x[0] for x in s["systems"]}), sup_id=s["sup_id"]))
info = dict(geo={k: v for k, v in geo.items() if k != "z"}, used=used, calc_s=round(calc_s, 1), stats=stats,
            mosaic=dict(tiles=st["tiles"], mb=round(st["bytes"] / 1e6, 1)), shares=shares, antennas=ants,
            box=[bw, bh], m_per_px_z12=round(mpp, 1))
json.dump(info, open(os.path.join(OUT, "reseau-info.json"), "w"), ensure_ascii=False, indent=1)
np.save(os.path.join(OUT, "elev.npy"), zg.astype(np.float32))
print(json.dumps(shares)); print(len(ants), "antennes à l'écran")
