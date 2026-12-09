"""Precision of the coarse far context (shadow) and of the distance bands (viewshed), and offline data size."""
import math, os, sys, time
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dem as D
import shadow as SH
import horizon as H

cache = sys.argv[1]
lat, lon = 45.9237, 6.8694
dem = D.Dem(cache)
cell = D.metres_per_px(lat, 13)
cx, cy = D.lonlat_to_px(lon, lat, 13)
cx, cy = int(cx), int(cy)
HALF = 2300                       # composite half side (z13 px), ~30 km
gx0, gy0 = cx - HALF, cy - HALF
ys, xs = np.mgrid[gy0:gy0 + 2 * HALF, gx0:gx0 + 2 * HALF].astype(np.float64)
win = (HALF - 128, HALF - 128, 256, 256)   # window in composite cells
# Chebyshev distance (m) from the window
dxw = np.maximum(0, np.maximum(win[0] - (xs - gx0), (xs - gx0) - (win[0] + 255)))
dyw = np.maximum(0, np.maximum(win[1] - (ys - gy0), (ys - gy0) - (win[1] + 255)))
dist = np.maximum(dxw, dyw) * cell

def layer(z):
    f = 2.0 ** (13 - z)
    # global z13 pixel centre (x+0.5) -> zoom z pixel coordinate; sample() wants pixel coords where centres are at +0.5
    return dem.sample(z, (xs + 0.5) / f, (ys + 0.5) / f).astype(np.float32)

t = time.time()
L = {z: layer(z) for z in (13, 12, 11, 10)}
print(f"layers built in {time.time()-t:.1f} s")

def banded():
    """The schedule proposed by the spec: z13 up to 3 km from the tile, z12 up to 6 km, z11 up to 12 km, z10 beyond."""
    out = L[10].copy()
    for z, limit in ((11, 12000), (12, 6000), (13, 3000)):
        out = np.where((dist <= limit) & ~np.isnan(L[z]), L[z], out)
    return out


def composite(fine_m, coarse):
    out = np.where(np.isnan(L[coarse]), np.nan, L[coarse])
    for z in (12, 11, 10):           # fill holes of the coarse layer with the next coarser
        out = np.where(np.isnan(out), L[z], out)
    if fine_m is None:               # reference: the finest data everywhere it exists
        ref = L[13].copy()
        for z in (12, 11, 10):
            ref = np.where(np.isnan(ref), L[z], ref)
        return ref
    return np.where((dist <= fine_m) & ~np.isnan(L[13]), L[13], out)

ref = np.nan_to_num(composite(None, 12), nan=-1e9)
cases = [(139.7, 10.9), (159.5, 18.8), (188.8, 20.9), (216.4, 12.9), (180.0, 5.0), (180.0, 40.0), (100.0, 3.0)]
refs = {}
for az, el in cases:
    d, _ = SH.sweep(ref, cell, win, az, math.tan(math.radians(el)), max_len=30000.0)
    refs[(az, el)] = d
print("reference: z13 where present (about 10 km around), z12/z11/z10 beyond")
shadow_only = len(sys.argv) > 2 and sys.argv[2] == "shadow-only"   # only the proposed bands, then stop
for fine_m, coarse in ((1000, 10), (2000, 10), (3000, 10), (3000, 11), (5000, 10), ("bands", None)):
    if shadow_only and fine_m != "bands":
        continue
    g = np.nan_to_num(banded() if fine_m == "bands" else composite(fine_m, coarse), nan=-1e9)
    rows = []
    for az, el in cases:
        d, _ = SH.sweep(g, cell, win, az, math.tan(math.radians(el)), max_len=30000.0)
        r = refs[(az, el)]
        agree = np.mean((d > 0) == (r > 0)) * 100
        rows.append(f"{az:.0f}/{el:.0f}: {agree:.2f}%")
    label = "bands z13 <= 3 km, z12 <= 6, z11 <= 12, z10 beyond" if fine_m == "bands" else f"fine z13 <= {fine_m/1000:.0f} km, z{coarse} beyond"
    print(f"{label} -> agreement " + ", ".join(rows))
if shadow_only:
    sys.exit(0)

# Viewshed along rays: z13 every step (reference) against the distance bands.
def ray_compare(olat, olon, radius, eye=1.7, target=1.7, k=0.13, nrays=720):
    x13, y13 = D.lonlat_to_px(olon, olat, 13)
    ground = float(dem.sample(13, [x13], [y13])[0])
    h0 = ground + eye
    az = np.arange(nrays) * 360.0 / nrays
    sa, ca = np.sin(np.radians(az)), np.cos(np.radians(az))
    # reference samples: z13, every z13 pixel
    dr = np.arange(1, int(radius / cell) + 1) * cell
    px = x13 + np.outer(sa, dr) / cell
    py = y13 - np.outer(ca, dr) / cell
    zr = dem.sample(13, px.ravel(), py.ravel()).reshape(px.shape)
    drop = D.curvature_drop(dr, k)[None, :]
    slope_obst = (zr - drop - h0) / dr
    slope_tgt = (zr + target - drop - h0) / dr
    run = np.maximum.accumulate(np.concatenate([np.full((nrays, 1), -np.inf), slope_obst[:, :-1]], axis=1), axis=1)
    vis_ref = slope_tgt >= run
    # banded obstacles
    ds, zs = H.schedule(olat, radius)
    sb = np.full((nrays, len(ds)), np.nan)
    for z in sorted(set(zs.tolist())):
        sel = zs == z
        m = D.metres_per_px(olat, z)
        xz, yz = D.lonlat_to_px(olon, olat, z)
        bx = xz + np.outer(sa, ds[sel]) / m
        by = yz - np.outer(ca, ds[sel]) / m
        e = dem.sample(z, bx.ravel(), by.ravel()).reshape(bx.shape)
        sb[:, sel] = (e - D.curvature_drop(ds[sel], k)[None, :] - h0) / ds[sel][None, :]
    # running max of banded obstacles strictly nearer than each reference sample
    runb = np.maximum.accumulate(np.where(np.isnan(sb), -np.inf, sb), axis=1)
    idx = np.searchsorted(ds, dr, side="left") - 1          # last banded sample with distance < dr
    obst_b = np.where(idx[None, :] >= 0, runb[:, np.clip(idx, 0, None)], -np.inf)
    vis_b = slope_tgt >= obst_b
    ok = ~np.isnan(slope_tgt)
    agree = np.mean(vis_ref[ok] == vis_b[ok]) * 100
    return ground, vis_ref[ok].mean() * 100, agree, zr.size, sb.size

for name, olat, olon in (("valley (town centre)", lat, lon), ("summit north-west (Brevent area)", None, None)):
    if olat is None:
        # highest z13 pixel within 1.5 km of a point on the north-west slope
        bx, by = D.lonlat_to_px(6.835, 45.934, 13)
        g = dem.levels[13].grid(int(bx) - 110, int(by) - 110, 220, 220)
        j, i = np.unravel_index(np.nanargmax(g), g.shape)
        olon, olat = D.px_to_lonlat(int(bx) - 110 + i + 0.5, int(by) - 110 + j + 0.5, 13)
    for radius in (5000.0, 10000.0):
        ground, vis, agree, nref, nb = ray_compare(olat, olon, radius)
        print(f"viewshed {name} ground {ground:.0f} m, radius {radius/1000:.0f} km: visible {vis:.1f}%, bands agree {agree:.2f}% "
              f"(samples per ray: z13 {nref//720}, bands {nb//720})")

# Offline data: tiles per zoom for a square zone, with the margins the tools need.
sizes = {}
for f in os.listdir(cache):
    z = int(f.split("_")[0]); sizes.setdefault(z, []).append(os.path.getsize(os.path.join(cache, f)))
mean = {z: np.mean(v) for z, v in sizes.items()}
print("mean Terrarium tile size (KiB) in this area: " + ", ".join(f"z{z} {mean[z]/1024:.0f}" for z in sorted(mean)))
def tiles(zone_km, margins):
    tot, parts = 0, []
    for z, margin_km in margins:
        tile_km = 256 * D.metres_per_px(lat, z) / 1000
        n_side = math.ceil((zone_km + 2 * margin_km) / tile_km) + 1
        cnt = n_side * n_side
        tot += cnt * mean[z if z in mean else 9]
        parts.append(f"z{z}:{cnt}")
    return tot, parts
for zone in (5, 10, 20, 40):
    full, p1 = tiles(zone, ((13, 3.0), (12, 6.0), (11, 12.0), (10, 30.0), (9, 60.0)))
    # Mo of 10^6 bytes, as the app and spec § 9 write them; MiB as this script printed them until 2026-12-09.
    print(f"zone {zone} km x {zone} km: {full/1e6:.1f} Mo, {full/1048576:.1f} MiB ({' '.join(p1)})")
