"""Map backgrounds and figures of the p41-relief previews, computed from real elevations (Terrarium tiles) around a
public test place (Chamonix town centre). Writes JPEG map backgrounds and data.js, read by
docs/previews/p41-relief/index.html.

Usage: make_previews.py <dem cache> <output folder>
"""
import datetime as dt
import json
import math
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dem as D  # noqa: E402
import horizon as H  # noqa: E402
import shadow as SH  # noqa: E402
import sun as S  # noqa: E402

cache, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
LAT, LON = 45.9237, 6.8694                    # town centre, a public place
TZ = dt.timezone(dt.timedelta(hours=1))       # CET in December
DAY = dt.date(2026, 12, 8)
SHADOW_TIME = dt.datetime(2026, 12, 8, 10, 30, tzinfo=TZ)
W_CSS, H_CSS, DPR = 412, 892, 2
S13 = 1.505                                   # z13 pixels per CSS pixel (about 20 m per CSS pixel)
ANCHOR = (206.0, 250.0)                       # where the town centre sits on the screen (CSS px)
dem = D.Dem(cache)
cell13 = D.metres_per_px(LAT, 13)
cx13, cy13 = D.lonlat_to_px(LON, LAT, 13)


def ms(t):
    return t.timestamp() * 1000.0


def hm(epoch_ms):
    """Local time rounded to the nearest minute, as the app shows it."""
    return dt.datetime.fromtimestamp((epoch_ms + 30000.0) / 1000.0, TZ).strftime("%H:%M")


# Device pixel centres -> global z13 pixel coordinates.
wd, hd = W_CSS * DPR, H_CSS * DPR
ix = (np.arange(wd) + 0.5) / DPR
iy = (np.arange(hd) + 0.5) / DPR
X = cx13 + (ix[None, :] - ANCHOR[0]) * S13 + np.zeros((hd, 1))
Y = cy13 + (iy[:, None] - ANCHOR[1]) * S13 + np.zeros((1, wd))
E = dem.sample(13, X.ravel(), Y.ravel()).reshape(hd, wd)
print(f"map: {wd}x{hd} device px, {W_CSS * S13 * cell13 / 1000:.1f} x {H_CSS * S13 * cell13 / 1000:.1f} km, "
      f"elevation {np.nanmin(E):.0f}..{np.nanmax(E):.0f} m, missing {int(np.isnan(E).sum())}")
E = np.where(np.isnan(E), np.nanmin(E), E)
cell_d = cell13 * S13 / DPR                    # metres per device pixel
dzy, dzx = np.gradient(E, cell_d)             # image rows go south
dzn = -dzy                                    # slope toward the north
norm = np.sqrt(1.0 + dzx * dzx + dzn * dzn)


def to_css(gx, gy):
    return ANCHOR[0] + (gx - cx13) / S13, ANCHOR[1] + (gy - cy13) / S13


# --- Base map: hypsometric tint, hillshade from the north-west, contours every 100 m.
stops = [(500, (224, 232, 205)), (1200, (231, 236, 212)), (1800, (237, 234, 216)), (2400, (241, 238, 228)),
         (3000, (246, 245, 241)), (4900, (252, 252, 252))]
alts = np.array([s[0] for s in stops], dtype=float)
tint = np.stack([np.interp(E, alts, [s[1][c] for s in stops]) for c in range(3)], axis=-1)
la, laz = math.radians(45.0), math.radians(315.0)
light = (math.sin(laz) * math.cos(la), math.cos(laz) * math.cos(la), math.sin(la))
hs = (-dzx * light[0] - dzn * light[1] + light[2]) / norm
base = tint * (0.68 + 0.32 * np.clip(hs / math.sin(la), 0.0, 1.25))[..., None]
c100 = np.floor(E / 100.0)
c500 = np.floor(E / 500.0)
edge100 = np.zeros(E.shape, bool)
edge500 = np.zeros(E.shape, bool)
edge100[:, :-1] |= c100[:, :-1] != c100[:, 1:]
edge100[:-1, :] |= c100[:-1, :] != c100[1:, :]
edge500[:, :-1] |= c500[:, :-1] != c500[:, 1:]
edge500[:-1, :] |= c500[:-1, :] != c500[1:, :]
edge500[1:, :] |= edge500[:-1, :].copy()
brown = np.array([150.0, 110.0, 72.0])
base = np.where(edge100[..., None], base * 0.70 + brown * 0.30, base)
base = np.where(edge500[..., None], base * 0.35 + brown * 0.65, base)
base = np.clip(base, 0, 255)


def save(rgb, name):
    Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8)).save(os.path.join(out, name), quality=86, optimize=True)


def over(rgb, color, alpha):
    return rgb * (1.0 - alpha[..., None]) + np.array(color, float) * alpha[..., None]


save(base, "carte.jpg")

# --- Shadow of the relief at SHADOW_TIME: sweep on a composite grid (z13 near, coarser zooms far away).
el, az = S.position(ms(SHADOW_TIME), LAT, LON)
tan_e = math.tan(math.radians(el))
gx0, gy0 = int(math.floor(X.min())) - 2, int(math.floor(Y.min())) - 2
gw, gh = int(math.ceil(X.max())) + 3 - gx0, int(math.ceil(Y.max())) + 3 - gy0
reach = min(30000.0, (4810.0 - float(E.min())) / tan_e)
m = int(math.ceil(reach / cell13)) + 4
cgx0, cgy0, cgw, cgh = gx0 - m, gy0 - m, gw + 2 * m, gh + 2 * m
grid = np.full((cgh, cgw), np.nan, np.float32)
for r0 in range(0, cgh, 400):
    rows = slice(r0, min(cgh, r0 + 400))
    yy, xx = np.mgrid[cgy0 + r0:cgy0 + rows.stop, cgx0:cgx0 + cgw].astype(np.float64)
    dxw = np.maximum(0, np.maximum(gx0 - xx, xx - (gx0 + gw - 1)))
    dyw = np.maximum(0, np.maximum(gy0 - yy, yy - (gy0 + gh - 1)))
    dist = np.maximum(dxw, dyw) * cell13
    block = np.full(xx.shape, np.nan, np.float32)
    for z, limit in ((13, 3000.0), (12, 6000.0), (11, 12000.0), (10, 1e9)):
        sel = np.isnan(block) & (dist <= limit)
        if sel.any():
            f = 2.0 ** (13 - z)
            block[sel] = dem.sample(z, (xx[sel] + 0.5) / f, (yy[sel] + 0.5) / f)
    grid[rows] = block
grid = np.nan_to_num(grid, nan=-1e9)
depth, cells = SH.sweep(grid, cell13, (m, m, gw, gh), az, tan_e, max_len=30000.0)
# depth[i, j] is the window cell whose centre is global (gx0 + j + 0.5, gy0 + i + 0.5)
dd = SH.bilinear(depth.astype(np.float64), X - gx0 - 0.5, Y - gy0 - 0.5)
dd = np.where(np.isfinite(dd), dd, -1.0)
shade = np.clip(dd / 6.0, 0.0, 1.0)
sun_vec = (math.sin(math.radians(az)) * math.cos(math.radians(el)),
           math.cos(math.radians(az)) * math.cos(math.radians(el)), math.sin(math.radians(el)))
cos_inc = (-dzx * sun_vec[0] - dzn * sun_vec[1] + sun_vec[2]) / norm
warm = 0.34 * np.clip((cos_inc - 0.30) / 0.60, 0.0, 1.0) * (1.0 - shade)
save(over(base, (35, 57, 91), 0.46 * shade), "carte-ombre-a.jpg")
save(over(over(base, (245, 176, 65), warm), (35, 57, 91), 0.46 * shade), "carte-ombre-b.jpg")
x_town, y_town = ANCHOR
town_i, town_j = int(y_town * DPR), int(x_town * DPR)
visible_rows = slice(0, 470 * DPR)
print(f"shadow {SHADOW_TIME:%H:%M}: sun az {az:.1f} el {el:.1f}, reach {reach / 1000:.1f} km, sweep {cells} cells, "
      f"shadowed {np.mean(dd[visible_rows] > 0) * 100:.0f}% of the visible map, town centre depth {dd[town_i, town_j]:.0f} m")

# --- Sun card for the town centre: horizon, sun path, times.
day_utc = ms(dt.datetime(DAY.year, DAY.month, DAY.day, tzinfo=dt.timezone.utc))
local_midnight = ms(dt.datetime(DAY.year, DAY.month, DAY.day, tzinfo=TZ))
haz, hor, hdist, helev, ground = H.horizon(dem, LAT, LON, step_deg=0.5, max_dist=60000.0)
ev = S.day_events(day_utc, LAT, LON)
direct = H.direct_sun(haz, hor, LAT, LON, local_midnight)
path = []
for k in range(0, 13 * 60 + 1, 4):
    t = local_midnight + (6 * 60 + k) * 60000.0
    e, a = S.position(t, LAT, LON)
    h = float(np.interp(a, np.append(haz, 360.0), np.append(hor, hor[0])))
    path.append([round(a, 2), round(e, 2), bool(e + 0.266 > h), hm(t)])
noon_el, noon_az = S.position(ev["noon"], LAT, LON)
card = {
    "ground": round(ground), "horizon": [[float(a), round(float(h), 2)] for a, h in zip(haz, hor)],
    "path": path, "direct": [[hm(a), hm(b)] for a, b in direct],
    "direct_minutes": round(sum(b - a for a, b in direct) / 60000.0),
    "noon": hm(ev["noon"]), "noon_el": round(noon_el, 1),
    "events": {k: hm(v) for k, v in ev.items() if v is not None and k != "noon"},
    "south_horizon": round(float(hor[int(180 / 0.5)]), 1), "south_dist_km": round(float(hdist[int(180 / 0.5)]) / 1000, 1),
}
print(f"card: ground {ground:.0f} m, direct sun {card['direct']}, noon {card['noon']} ({card['noon_el']} deg), "
      f"events {card['events']}")

# --- Viewshed from a summit north-west of the town (highest z13 pixel near the given point).
bx, by = D.lonlat_to_px(6.835, 45.934, 13)
g = dem.levels[13].grid(int(bx) - 110, int(by) - 110, 220, 220)
j, i = np.unravel_index(np.nanargmax(g), g.shape)
ox, oy = int(bx) - 110 + i + 0.5, int(by) - 110 + j + 0.5
olon, olat = D.px_to_lonlat(ox, oy, 13)
EYE, TARGET, RADIUS, K = 1.7, 1.7, 5000.0, 0.13
oground = float(dem.sample(13, [ox], [oy])[0])
h0 = oground + EYE
NR = 2880
raz = np.arange(NR) * 360.0 / NR
sa, ca = np.sin(np.radians(raz)), np.cos(np.radians(raz))
ds, zs = H.schedule(olat, RADIUS)
slope = np.full((NR, len(ds)), -np.inf)
for z in sorted(set(zs.tolist())):
    sel = zs == z
    mz = D.metres_per_px(olat, z)
    xz, yz = D.lonlat_to_px(olon, olat, z)
    px = xz + np.outer(sa, ds[sel]) / mz
    py = yz - np.outer(ca, ds[sel]) / mz
    e = dem.sample(z, px.ravel(), py.ravel()).reshape(px.shape)
    slope[:, sel] = np.where(np.isnan(e), -np.inf, (e - D.curvature_drop(ds[sel], K)[None, :] - h0) / ds[sel][None, :])
runmax = np.maximum.accumulate(slope, axis=1)
east = (X - ox) * cell13
north = -(Y - oy) * cell13
dist = np.hypot(east, north)
ray = np.rint((np.degrees(np.arctan2(east, north)) % 360.0) / (360.0 / NR)).astype(int) % NR
idx = np.searchsorted(ds, dist, side="left") - 1
obst = np.where(idx >= 0, runmax[ray, np.clip(idx, 0, None)], -np.inf)
dsafe = np.maximum(dist, 1.0)
tslope = (E + TARGET - D.curvature_drop(dsafe, K) - h0) / dsafe
inside = dist <= RADIUS
visible = inside & (tslope >= obst)
missing = np.where(inside, (obst - tslope) * dsafe, 0.0)
vis_pct = visible.sum() / inside.sum() * 100
save(over(base, (20, 145, 140), 0.40 * visible), "carte-vue-a.jpg")
save(over(base, (27, 42, 51), 0.38 * (inside & ~visible)), "carte-vue-b.jpg")
ocss = to_css(ox, oy)
view = {"observer_css": [round(ocss[0], 1), round(ocss[1], 1)], "ground": round(oground), "eye": EYE, "target": TARGET,
        "radius_km": RADIUS / 1000, "radius_css": round(RADIUS / cell13 / S13, 1), "visible_pct": round(vis_pct),
        "rays": NR, "samples_per_ray": len(ds)}
print(f"viewshed: observer {oground:.0f} m at css {ocss[0]:.0f},{ocss[1]:.0f}, visible {vis_pct:.0f}% of the {RADIUS / 1000:.0f} km disc "
      f"(pixels of the screen), {NR} rays x {len(ds)} samples")

# --- Line of sight from the observer to a hidden point 2.5 to 5 km away, visible on screen above the panel.
cand = inside & ~visible & (dist > 2500) & (dist < 5000) & (missing > 25) & (missing < 120)
cand[:, :30 * DPR] = False
cand[:, -30 * DPR:] = False
cand[:70 * DPR, :] = False
cand[440 * DPR:, :] = False
cj, ci = np.nonzero(cand)
pick = np.argmin(np.abs(dist[cj, ci] - 3600.0) + 0.002 * np.abs(missing[cj, ci] - 60.0))
tj, ti = cj[pick], ci[pick]
bxg, byg = X[tj, ti], Y[tj, ti]
L = float(dist[tj, ti])
n = int(L / 5.0)
tt = np.linspace(0.0, 1.0, n + 1)
lx, ly = ox + (bxg - ox) * tt, oy + (byg - oy) * tt
prof = dem.sample(13, lx, ly)
dline = tt * L
bulge = dline * (L - dline) / (2.0 * D.R_EARTH) * (1.0 - K)
hA, hB = prof[0] + EYE, prof[-1] + TARGET
los = hA + (hB - hA) * tt
gap = prof + bulge - los
kmax = int(np.argmax(gap[1:-1])) + 1
bcss = to_css(bxg, byg)
step = max(1, n // 220)
los_data = {
    "a_css": [round(ocss[0], 1), round(ocss[1], 1)], "b_css": [round(bcss[0], 1), round(bcss[1], 1)],
    "length_m": round(L), "profile": [[round(float(d)), round(float(z), 1)] for d, z in zip(dline[::step], prof[::step])],
    "a_ground": round(float(prof[0])), "b_ground": round(float(prof[-1])), "eye": EYE, "target": TARGET,
    "block_d": round(float(dline[kmax])), "block_z": round(float(prof[kmax])), "block_gap": round(float(gap[kmax]), 1),
}
print(f"line of sight: {L:.0f} m, A {prof[0]:.0f} m -> B {prof[-1]:.0f} m, blocked at {dline[kmax]:.0f} m "
      f"({prof[kmax]:.0f} m), {gap[kmax]:.0f} m above the line")

data = {"day": DAY.isoformat(), "shadow_time": SHADOW_TIME.strftime("%H:%M"), "sun": {"az": round(az, 1), "el": round(el, 1)},
        "town_css": list(ANCHOR), "card": card, "view": view, "los": los_data,
        "map_km": [round(W_CSS * S13 * cell13 / 1000, 1), round(H_CSS * S13 * cell13 / 1000, 1)],
        "metres_per_css_px": round(S13 * cell13, 2)}
with open(os.path.join(out, "data.js"), "w") as f:
    f.write("// Computed by tools/relief/make_previews.py from Terrarium elevations; do not edit by hand.\n")
    f.write("window.RELIEF = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
print("written", os.listdir(out))
