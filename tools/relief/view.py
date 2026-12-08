"""What can be seen from a point: viewshed and line of sight of the prototype (P41.5), shared by make_previews.py and
test_view.py, so the test checks the very code that drew the previews.

Conventions (the same as dem.py and the app's tile code):
- positions are global Web Mercator pixels of zoom 13: x grows to the east, y grows to the south (Terrarium tiles and
  their rows go from north to south);
- an azimuth is counted from the north, clockwise: east = d sin(az), north = d cos(az), so x = x0 + east / m and
  y = y0 - north / m, m being the metres per pixel.

Near the observer both sample the ground every metre up to NEAR_M: there a few centimetres of ground decide what is
seen kilometres away (0.4 m of ground 16 m from a summit hides 92 m at 3.6 km), and a sample every pixel (13 m) or
every 5 m misses the crest of a rounded summit (measured by test_view.py: up to 140 m wrong at 5 km before this rule).

Viewshed: rays from the observer, then one sample per pixel of the distance band (horizon.BANDS); on each ray the
running maximum of the obstacle slopes (z - drop - h0) / d; a target at distance L is visible when its own slope
(z + target - drop - h0) / L reaches the maximum of the samples before it. A screen pixel takes the nearest ray.

Line of sight: the straight line from A to B, then a sample every 5 m at zoom 13, ground raised by the Earth's bulge
d (L - d) / (2R) (1 - k). Both tests are the same inequality (gap = d (slope - target slope)); they differ only by
their samples (the line of sight is exact along its own line, the viewshed reads the nearest ray and coarser zooms far
away), which test_view.py measures.
"""
import math

import numpy as np

import dem as D
import horizon as H


NEAR_M, NEAR_STEP_M = 100.0, 1.0


def schedule(lat, radius, bands=H.BANDS, per_px=1):
    """Sample distances (m) along a ray and the zoom read at each: every NEAR_STEP_M up to NEAR_M, then per_px samples
    per pixel of each distance band (bands start with zoom 13), up to the radius."""
    ds = list(np.arange(1, int(round(NEAR_M / NEAR_STEP_M)) + 1) * NEAR_STEP_M)
    zs = [13] * len(ds)
    d = ds[-1]
    for limit, z in bands:
        step = D.metres_per_px(lat, z) / per_px
        while d + step <= min(limit, radius):
            d += step
            ds.append(d)
            zs.append(z)
        if limit >= radius:
            break
    return np.array(ds), np.array(zs)


def viewshed(dem, ox, oy, eye=1.7, radius=5000.0, k=0.13, rays=2880, bands=H.BANDS, per_px=1):
    """Polar viewshed from the z13 pixel (ox, oy): running maximum of the obstacle slopes on each ray."""
    olon, olat = D.px_to_lonlat(ox, oy, 13)
    h0 = float(dem.sample(13, [ox], [oy])[0]) + eye
    az = np.arange(rays) * 360.0 / rays
    sa, ca = np.sin(np.radians(az)), np.cos(np.radians(az))
    ds, zs = schedule(olat, radius, bands, per_px)
    slope = np.full((rays, len(ds)), -np.inf)
    for z in sorted(set(zs.tolist())):
        sel = zs == z
        mz = D.metres_per_px(olat, z)
        xz, yz = D.lonlat_to_px(olon, olat, z)
        px = xz + np.outer(sa, ds[sel]) / mz        # east: x grows
        py = yz - np.outer(ca, ds[sel]) / mz        # north: y shrinks
        e = dem.sample(z, px.ravel(), py.ravel()).reshape(px.shape)
        slope[:, sel] = np.where(np.isnan(e), -np.inf,
                                 (e - D.curvature_drop(ds[sel], k)[None, :] - h0) / ds[sel][None, :])
    return {"ox": ox, "oy": oy, "lat": olat, "h0": h0, "eye": eye, "radius": radius, "k": k, "rays": rays,
            "ds": ds, "runmax": np.maximum.accumulate(slope, axis=1)}


def clearance(polar, x, y, ground, target=1.7):
    """Clearance in metres at targets standing at z13 pixels (x, y) on the given ground: >= 0 visible (with that
    margin), < 0 hidden (that many metres missing at the target). NaN outside the radius."""
    cell = D.metres_per_px(polar["lat"], 13)
    east = (np.asarray(x, dtype=np.float64) - polar["ox"]) * cell
    north = -(np.asarray(y, dtype=np.float64) - polar["oy"]) * cell
    dist = np.hypot(east, north)
    rays = polar["rays"]
    ray = np.rint((np.degrees(np.arctan2(east, north)) % 360.0) / (360.0 / rays)).astype(np.int64) % rays
    idx = np.searchsorted(polar["ds"], dist, side="left") - 1    # last sample strictly before the target
    obst = np.where(idx >= 0, polar["runmax"][ray, np.clip(idx, 0, None)], -np.inf)
    dsafe = np.maximum(dist, 1.0)
    tslope = (np.asarray(ground, dtype=np.float64) + target - D.curvature_drop(dsafe, polar["k"]) - polar["h0"]) / dsafe
    out = np.where(np.isfinite(obst), (tslope - obst) * dsafe, np.inf)
    return np.where(dist <= polar["radius"], out, np.nan)


def line_of_sight(dem, ax, ay, bx, by, eye=1.7, target=1.7, k=0.13, step=5.0):
    """Line of sight from A (eye above the ground) to B (target above the ground), z13 pixels.

    Returns the profile and, for the sample that most exceeds the line (the obstacle), its distance, ground and gap
    (metres above the line); 'clearance' is the margin at B in the viewshed's unit (metres missing or to spare at the
    target): max over the samples of gap * L / d, negated."""
    _, lat = D.px_to_lonlat(ax, ay, 13)
    length = math.hypot(bx - ax, by - ay) * D.metres_per_px(lat, 13)
    if length > NEAR_M:
        far = max(1, int((length - NEAR_M) / step))
        d = np.concatenate([np.arange(0.0, NEAR_M, NEAR_STEP_M), np.linspace(NEAR_M, length, far + 1)])
    else:
        d = np.linspace(0.0, length, max(2, int(length / NEAR_STEP_M)) + 1)
    n = len(d) - 1
    t = d / length
    z = dem.sample(13, ax + (bx - ax) * t, ay + (by - ay) * t)
    bulge = d * (length - d) / (2.0 * D.R_EARTH) * (1.0 - k)
    line = z[0] + eye + (z[-1] + target - z[0] - eye) * t
    gap = z + bulge - line
    inner = slice(1, n)
    kmax = int(np.argmax(gap[inner])) + 1
    at_target = gap[inner] * length / d[inner]
    return {"length": length, "d": d, "z": z, "line": line, "gap": gap,
            "block_d": float(d[kmax]), "block_z": float(z[kmax]), "block_gap": float(gap[kmax]),
            "clearance": -float(np.max(at_target))}
