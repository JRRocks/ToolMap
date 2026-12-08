"""Calibration of the « Calculé » mode against the real ARCEP map on Cervières (Hautes-Alpes).

Reference: union of the « no voice network » zones of the four operators, 2G/3G voice, ARCEP 2026_T2 (situation on
2026-06-30), extracted by the tracesblanches project (Licence Ouverte, « ARCEP, Mon Réseau Mobile »), inside its
analysed area (French part, 225.59 km²). Model: reseau2.site_scores on the ANFR sites of 2026-12-03, usage « voix23 »
(2G and 3G systems only, like the ARCEP voice maps), z12 grid (≈ 27 m).
Outputs: calib.json (shares, confusion, threshold that gives the ARCEP area) and overlay PNGs for the report figure.
"""
import json, math, sys, time, os
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dem import mosaic, lonlat_to_px, ground_m_per_px
from reseau2 import site_scores, classify, RANGE_M

WORK = os.environ.get("P41_WORK", os.path.join(os.path.expanduser("~"), ".cache", "toolmap", "p41-couches"))
TB = os.environ.get("P41_TB", os.path.join(WORK, "tracesblanches-cervieres"))
SITES = os.path.join(WORK, "data", "anfr-cervieres.json")
OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
W, E, S, N = 6.66, 6.86, 44.77, 44.92
Z = 12
lat0 = (S + N) / 2
m = 0.272
t0 = time.time()
st = {}
dem, dx0, dy0, st = mosaic(W - m / math.cos(math.radians(lat0)), S - m, E + m / math.cos(math.radians(lat0)), N + m, Z)
gx0, gy0 = lonlat_to_px(W, N, Z)
gx1, gy1 = lonlat_to_px(E, S, Z)
bx0, by0 = int(math.floor(gx0 - dx0)), int(math.floor(gy0 - dy0))
bx1, by1 = int(math.ceil(gx1 - dx0)), int(math.ceil(gy1 - dy0))
box = (bx0, by0, bx1, by1)
bw, bh = bx1 - bx0 + 1, by1 - by0 + 1
mpp = ground_m_per_px(lat0, Z)
sites = json.load(open(SITES))
grids, stats, used = {}, {}, 0
t = time.time()
for s in sites:
    systems = []
    for op, name, gen, az in s["systems"]:
        try:
            mhz = int(name.split()[-1])
        except ValueError:
            continue
        systems.append((op, gen if gen in ("2G", "3G", "4G", "5G") else "4G", mhz, [int(a) for a in az.split("|") if a]))
    if not systems:
        continue
    ax, ay = lonlat_to_px(s["lon"], s["lat"], Z)
    ax -= dx0
    ay -= dy0
    nx, ny = min(max(ax, bx0), bx1), min(max(ay, by0), by1)
    if math.hypot(nx - ax, ny - ay) * mpp > max(RANGE_M.get(x[2], 15000) for x in systems):
        continue
    site = dict(lon=s["lon"], lat=s["lat"], height=s["height"] or 25.0, systems=systems)
    if site_scores(dem, dx0, dy0, Z, site, box, grids, stats):
        used += 1
calc_s = time.time() - t
ops = ["orange", "sfr", "bouygues", "free"]


def grid(key):
    return grids.get(key, np.full(bw * bh, -99.0, dtype=np.float32)).reshape(bh, bw)


G = {op: grid((op, "voix23")) for op in ops}
G4 = {op: grid((op, "voix")) for op in ops}
tous = np.max([G[op] for op in ops], axis=0)
tous4 = np.max([G4[op] for op in ops], axis=0)


def to_box(lon, lat):
    x, y = lonlat_to_px(lon, lat, Z)
    return (x - dx0 - bx0, y - dy0 - by0)


def raster(path):
    img = Image.new("L", (bw, bh), 0)
    dr = ImageDraw.Draw(img)
    gj = json.load(open(path))
    for f in gj["features"]:
        g = f["geometry"]
        polys = g["coordinates"] if g["type"] == "MultiPolygon" else [g["coordinates"]]
        for poly in polys:
            for k, ring in enumerate(poly):
                dr.polygon([to_box(lon, lat) for lon, lat in ring], fill=255 if k == 0 else 0)
    return np.asarray(img) > 127


A = raster(os.path.join(TB, "analysed_area.geojson"))
NN = raster(os.path.join(TB, "no_network.geojson")) & A
px_km2 = (mpp / 1000.0) ** 2
res = dict(sites_used=used, calc_s=round(calc_s, 1), stats=stats, mosaic=dict(tiles=st["tiles"], mb=round(st["bytes"] / 1e6, 1)),
           grid=[bw, bh], m_per_px=round(mpp, 1), analysed_km2=round(A.sum() * px_km2, 2),
           arcep_none_km2=round(NN.sum() * px_km2, 2), arcep_none_pct=round(100 * NN.sum() / A.sum(), 2))
ARCEP_COVERED = {"orange": 37.66, "sfr": 69.32, "free": 54.25, "bouygues": 69.42}
res["operators"] = {}
for op in ops:
    c = classify(G[op])
    res["operators"][op] = dict(arcep_covered_pct=ARCEP_COVERED[op],
                                model_covered_pct=round(100 * float((c[A] >= 1).mean()), 2),
                                model_moyen_or_better_pct=round(100 * float((c[A] >= 2).mean()), 2),
                                model_bon_pct=round(100 * float((c[A] >= 3).mean()), 2),
                                model_covered_with_4g_pct=round(100 * float((classify(G4[op])[A] >= 1).mean()), 2))


def confusion(model_none):
    a, n, mn = A, NN, model_none & A
    both = (mn & n).sum(); model_only = (mn & ~n).sum(); arcep_only = (~mn & n & a).sum(); neither = (a & ~mn & ~n).sum()
    tot = a.sum()
    return dict(model_none_pct=round(100 * mn.sum() / tot, 2), both_pct=round(100 * both / tot, 2),
                model_only_pct=round(100 * model_only / tot, 2), arcep_only_pct=round(100 * arcep_only / tot, 2),
                agreement_pct=round(100 * (both + neither) / tot, 2),
                recall_pct=round(100 * both / max(n.sum(), 1), 1), precision_pct=round(100 * both / max(mn.sum(), 1), 1),
                iou_pct=round(100 * both / max((mn | n).sum(), 1), 1))


ct = classify(tous)
res["tous_default"] = confusion(ct == 0)
res["tous_default_shares"] = [round(100 * float((ct[A] == q).mean()), 2) for q in (3, 2, 1, 0)]
res["tous_none_or_weak"] = confusion(ct <= 1)
# Threshold (dB from « bon ») whose « aucun » area equals the ARCEP one.
target = NN.sum() / A.sum()
thr = float(np.quantile(tous[A], target))
res["threshold_for_arcep_area_db"] = round(thr, 1)
res["tous_at_threshold"] = confusion(tous < thr)
# Same thing per operator: threshold that gives the ARCEP covered share.
res["per_operator_threshold_db"] = {op: round(float(np.quantile(G[op][A], 1 - ARCEP_COVERED[op] / 100.0)), 1) for op in ops}
res["tous_with_4g_default"] = confusion(classify(tous4) == 0)
json.dump(res, open(os.path.join(OUT, "calib.json"), "w"), ensure_ascii=False, indent=1)
print(json.dumps(res, ensure_ascii=False, indent=1))
np.save(os.path.join(OUT, "tous.npy"), tous)
np.save(os.path.join(OUT, "A.npy"), A)
np.save(os.path.join(OUT, "NN.npy"), NN)
# Hillshade of the box for the figure.
sub = dem[by0:by1 + 1, bx0:bx1 + 1]
gy, gx = np.gradient(sub, mpp)
az, alt = math.radians(315), math.radians(45)
slope = np.arctan(np.hypot(gx, gy))
aspect = np.arctan2(-gx, gy)
hs = np.sin(alt) * np.cos(slope) + np.cos(alt) * np.sin(slope) * np.cos(az - aspect)
hs = np.clip(hs, 0, 1)
np.save(os.path.join(OUT, "hs.npy"), hs.astype(np.float32))
print("total", round(time.time() - t0, 1), "s")
