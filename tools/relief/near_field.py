"""Near-field rules and the known altitude of the observer, against a sharper relief (P41.5).

In France the Terrarium tiles come from SRTM (30 m): summits come out lower and rounder than they are (the Brévent:
2 474 m for 2 525 m), and from such a summit the viewshed hides slopes that one sees on site. Around Innsbruck the
tiles come from Austria's 10 m model (summits within a few metres of their official altitude). This script makes from
that 10 m relief a relief like the French one (Gaussian smoothing, posts every arc-second as SRTM, read back at the
pixel centres of zoom 13), then compares, from the same points, the viewshed on the smoothed relief, with each rule,
with the viewshed on the 10 m relief (zoom 15 within 600 m of the observer, zoom 13 beyond, the rule of view.py).

Observers: the summits of the area (highest point within 250 m, at least 50 m above the mean of that disc, 1 km apart,
within 9 km of the centre), placed at their true top (the point one taps on the map, or a waypoint) and at the top of
the smoothed relief; 20 random points. Targets: random points of the 5 km disc, a person (1.7 m). Zoom 13 everywhere
(no distance bands), 2 880 rays.

Then a point of the Nordkette ridge above Innsbruck, from which the 10 m relief sees nothing of the old town: what the
rules that ignore the ground below the eye make of it.

Usage: near_field.py <cache> [sigma (m) ...]   (default 20; downloads the missing tiles into <cache>)
"""
import math
import os
import sys
import time

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dem as D  # noqa: E402
import fetch_dem as F  # noqa: E402
import view as V  # noqa: E402

CACHE = sys.argv[1]
SIGMAS = [float(a) for a in sys.argv[2:]] or [20.0]
LAT0, LON0 = 47.29, 11.40                  # Innsbruck and the Nordkette
Z13 = ((60000.0, 13),)
os.makedirs(CACHE, exist_ok=True)


def tiles(z, lat, lon, radius):
    fx, fy = F.tile_xy(lat, lon, z)
    for y in range(int(fy) - radius, int(fy) + radius + 1):
        for x in range(int(fx) - radius, int(fx) + radius + 1):
            for attempt in range(4):
                try:
                    F.fetch(z, x, y, CACHE)
                    break
                except OSError:
                    if attempt == 3:
                        raise
                    time.sleep(2 ** attempt)


tiles(13, LAT0, LON0, 4)
cx, cy = D.lonlat_to_px(LON0, LAT0, 13)
gx0, gy0 = (int(cx) // 256 - 4) * 256, (int(cy) // 256 - 4) * 256     # the 9 x 9 tiles around the centre
W = 9 * 256
G = D.Zoom(CACHE, 13).grid(gx0, gy0, W, W).astype(np.float64)
CELL = D.metres_per_px(LAT0, 13)
assert not np.isnan(G).any()


def bilinear(a, x, y):
    """Bilinear in array a at array coordinates (x column, y row), pixel centres at integers."""
    x0 = np.clip(np.floor(x).astype(np.int64), 0, a.shape[1] - 2)
    y0 = np.clip(np.floor(y).astype(np.int64), 0, a.shape[0] - 2)
    tx, ty = x - x0, y - y0
    top = a[y0, x0] * (1 - tx) + a[y0, x0 + 1] * tx
    bot = a[y0 + 1, x0] * (1 - tx) + a[y0 + 1, x0 + 1] * tx
    return top * (1 - ty) + bot * ty


def smooth(a, sigma_px):
    r = int(math.ceil(3 * sigma_px))
    k = np.exp(-0.5 * (np.arange(-r, r + 1) / sigma_px) ** 2)
    k /= k.sum()
    p = np.pad(a, r, mode="edge")
    rows = sum(w * p[:, i:i + a.shape[1]] for i, w in enumerate(k))
    return sum(w * rows[i:i + a.shape[0], r:r + a.shape[1]] for i, w in enumerate(k))


def like_srtm(sigma_m):
    """The 10 m relief smoothed, sampled at one arc-second posts, read back at the zoom-13 pixel centres."""
    b = smooth(G, sigma_m / CELL)
    lon_w, lat_n = D.px_to_lonlat(gx0, gy0, 13)
    lon_e, lat_s = D.px_to_lonlat(gx0 + W, gy0 + W, 13)
    plat = np.arange(math.floor(lat_s * 3600), math.ceil(lat_n * 3600) + 1) / 3600.0
    plon = np.arange(math.floor(lon_w * 3600), math.ceil(lon_e * 3600) + 1) / 3600.0
    n = 256.0 * 2 ** 13
    px = (plon + 180.0) / 360.0 * n - gx0 - 0.5
    s = np.sin(np.radians(plat))
    py = (0.5 - np.log((1 + s) / (1 - s)) / (4 * math.pi)) * n - gy0 - 0.5
    posts = bilinear(b, *np.meshgrid(px, py))
    jj, ii = np.mgrid[0:W, 0:W]
    lon = (gx0 + ii + 0.5) / n * 360.0 - 180.0
    lat = np.degrees(np.arctan(np.sinh(np.pi * (1 - 2 * (gy0 + jj + 0.5) / n))))
    return bilinear(posts, (lon - plon[0]) * 3600.0, (lat - plat[0]) * 3600.0)


class Relief:
    """dem.Dem-like relief from a zoom-13 array; with zoom 15 tiles within 600 m of 'near', where there are some."""

    def __init__(self, arr, near=None):
        self.arr, self.near = arr, near
        self.z15 = D.Dem(CACHE, zooms=(15,)) if near is not None else None

    def sample(self, z, px, py):
        px, py = np.asarray(px, dtype=np.float64), np.asarray(py, dtype=np.float64)
        v = bilinear(self.arr, px - gx0 - 0.5, py - gy0 - 0.5)
        if self.z15 is not None:
            close = np.hypot(px - self.near[0], py - self.near[1]) * CELL < 600.0
            if close.any():
                f = self.z15.sample(15, px[close] * 4.0, py[close] * 4.0)
                v[close] = np.where(np.isnan(f), v[close], f)
        return v


def summits():
    from numpy.lib.stride_tricks import sliding_window_view
    r = int(250 / CELL)
    inner = int(9000 / CELL)
    c = W // 2
    sub = G[c - inner - r:c + inner + r, c - inner - r:c + inner + r]
    win = sliding_window_view(sub, (2 * r + 1, 2 * r + 1))[::3, ::3]
    yy, xx = np.mgrid[-r:r + 1, -r:r + 1]
    disc = np.hypot(xx, yy) <= r
    top = sub[r::3, r::3][:win.shape[0], :win.shape[1]]
    ok = (top >= win.max(axis=(2, 3))) & (top - (win * disc).sum(axis=(2, 3)) / disc.sum() >= 50.0)
    found = sorted(((float(top[a, b]), c - inner + 3 * a, c - inner + 3 * b) for a, b in zip(*np.nonzero(ok))),
                   reverse=True)
    kept = []
    for h, j, i in found:
        if all(math.hypot(j - j2, i - i2) * CELL > 1000.0 for _, j2, i2 in kept):
            kept.append((h, j, i))
    out = []
    for h, j, i in kept:
        lon, lat = D.px_to_lonlat(gx0 + i + 0.5, gy0 + j + 0.5, 13)
        tiles(15, lat, lon, 1)
        x15, y15 = int((gx0 + i + 0.5) * 4), int((gy0 + j + 0.5) * 4)
        g = D.Zoom(CACHE, 15).grid(x15 - 6, y15 - 6, 13, 13)            # exact top, zoom 15, within 20 m
        b, a = np.unravel_index(np.nanargmax(g), g.shape)
        out.append(((x15 - 6 + a + 0.5) / 4.0, (y15 - 6 + b + 0.5) / 4.0))
    return out


RULES = (("every metre near the eye (view.py)", {}),
         ("grid nodes near the eye", {"nodes": True}),
         ("one cell ignored (13 m)", {"skip_m": 13.3}),
         ("ground below the eye ignored within 30 m", {"edge_m": 30.0}),
         ("... within 60 m", {"edge_m": 60.0}),
         ("... within 100 m", {"edge_m": 100.0}),
         ("eye raised by 5 m", {"eye": 6.7}))
KNOWN = (("known altitude (the true top)", 0.0), ("known altitude, 10 m too low", -10.0))


def compare(truth_polar, xs, ys, gt, smooth_relief, ox, oy, kw, gd):
    vt = V.clearance(truth_polar, xs, ys, gt) >= 0.0
    p = V.viewshed(smooth_relief, ox, oy, radius=5000.0, bands=Z13, **kw)
    vd = V.clearance(p, xs, ys, gd) >= 0.0
    return [vt.mean() * 100, vd.mean() * 100, (vd == vt).mean() * 100, (vd & ~vt).mean() * 100, (~vd & vt).mean() * 100]


def report(title, rows):
    print(title)
    for name, a in rows:
        a = np.array(a)
        print(f"   {name:42s} visible {a[:, 1].mean():5.1f} % (10 m relief {a[:, 0].mean():5.1f} %), same verdict "
              f"{a[:, 2].mean():5.1f} % (worst observer {a[:, 2].min():5.1f} %), wrongly visible {a[:, 3].mean():4.1f} %, "
              f"wrongly hidden {a[:, 4].mean():4.1f} %")


tops = summits()
rng = np.random.default_rng(5)
randoms = [(gx0 + W / 2 + rng.uniform(-1, 1) * 9000 / CELL, gy0 + W / 2 + rng.uniform(-1, 1) * 9000 / CELL)
           for _ in range(20)]
print(f"{len(tops)} summits, {len(randoms)} random observers, area of {W * CELL / 1000:.0f} km around Innsbruck")
for sigma in SIGMAS:
    t0 = time.time()
    smoothed = Relief(like_srtm(sigma))
    lows = []
    res = {}
    for kind, observers in (("summit", tops), ("random", randoms)):
        for ox, oy in observers:
            truth = Relief(G, near=(ox, oy))
            n = 3000
            r = 5000.0 * np.sqrt(rng.uniform(0.0004, 1.0, n)) / CELL
            a = rng.uniform(0.0, 2.0 * math.pi, n)
            xs, ys = ox + r * np.sin(a), oy - r * np.cos(a)
            gt, gd = truth.sample(13, xs, ys), smoothed.sample(13, xs, ys)
            tp = V.viewshed(truth, ox, oy, radius=5000.0, bands=Z13)
            z_true = float(truth.sample(13, [ox], [oy])[0])
            places = [("tap", ox, oy)]
            if kind == "summit":
                lows.append(float(smoothed.sample(13, [ox], [oy])[0]) - z_true)
                j0, i0 = int(oy) - gy0, int(ox) - gx0
                g = smoothed.arr[j0 - 8:j0 + 9, i0 - 8:i0 + 9]
                b, a2 = np.unravel_index(np.argmax(g), g.shape)
                places.append(("top", gx0 + i0 - 8 + a2 + 0.5, gy0 + j0 - 8 + b + 0.5))
            for place, px0, py0 in places:
                for name, kw in RULES:
                    res.setdefault((kind, place, name), []).append(compare(tp, xs, ys, gt, smoothed, px0, py0, kw, gd))
                if kind == "summit" and place == "tap":
                    for name, off in KNOWN:
                        res.setdefault((kind, place, name), []).append(
                            compare(tp, xs, ys, gt, smoothed, px0, py0, {"known": z_true + off}, gd))
    print(f"\n== smoothing {sigma:.0f} m: the summits come out {-np.median(lows):.0f} m lower (median; "
          f"{-max(lows):.0f} to {-min(lows):.0f} m); {time.time() - t0:.0f} s")
    report("summits, observer on the true top (the point tapped on the map, or a waypoint):",
           [(n, res[("summit", "tap", n)]) for n, _ in RULES + KNOWN])
    report("summits, observer on the top of the smoothed relief (within 100 m):",
           [(n, res[("summit", "top", n)]) for n, _ in RULES])
    report("random observers:", [(n, res[("random", "tap", n)]) for n, _ in RULES])

# A point of the ridge above Innsbruck: the 10 m relief sees nothing of the old town from it.
sigma = SIGMAS[0]
smoothed = Relief(like_srtm(sigma))
rx, ry = D.lonlat_to_px(11.38508, 47.31309, 13)
tiles(15, 47.31309, 11.38508, 1)
truth = Relief(G, near=(rx, ry))
ox_, oy_ = D.lonlat_to_px(11.3933, 47.2687, 13)
gy, gx = np.mgrid[-500:501:20, -500:501:20]
m = np.hypot(gx, gy) <= 500
tx, ty = ox_ + gx[m] / CELL, oy_ + gy[m] / CELL
seen = lambda relief, kw: np.mean(V.clearance(V.viewshed(relief, rx, ry, radius=6000.0, bands=Z13, **kw), tx, ty,  # noqa: E731
                                              relief.sample(13, tx, ty)) >= 0.0) * 100
print(f"\nRidge point 47.31309 N 11.38508 E ({float(truth.sample(13, [rx], [ry])[0]):.0f} m), Innsbruck old town "
      f"{math.hypot(ox_ - rx, oy_ - ry) * CELL / 1000:.1f} km away: 10 m relief {seen(truth, {}):.0f} % of it visible; "
      f"smoothed ({sigma:.0f} m): " + ", ".join(f"{n} {seen(smoothed, kw):.0f} %" for n, kw in RULES[:6]))
