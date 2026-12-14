"""Horizon of a point by radial ray marching, and the hours of direct sun it lets through (prototype)."""
import math
import numpy as np
import dem as D
import sun as S

# Distance bands: up to this distance (m), read this zoom (one sample per pixel of the zoom).
BANDS = ((2500.0, 13), (6000.0, 12), (12000.0, 11), (25000.0, 10), (60000.0, 9))


def schedule(lat, max_dist, bands=BANDS):
    """Sample distances (m) and the zoom read at each, from half a z13 pixel to max_dist."""
    ds, zs = [], []
    d = D.metres_per_px(lat, bands[0][1]) * 0.5
    for limit, z in bands:
        step = D.metres_per_px(lat, z)
        while d <= min(limit, max_dist):
            ds.append(d); zs.append(z)
            d += step
        if d > max_dist:
            break
    return np.array(ds), np.array(zs)


def horizon(dem, lat, lon, eye=1.7, step_deg=0.5, max_dist=60000.0, k=0.13):
    """Horizon elevation angle (degrees, geometric, curvature and refraction applied) for each azimuth, and the
    distance and elevation of the point that makes it. Ground elevation under the observer is read at z13."""
    az = np.arange(0.0, 360.0, step_deg)
    x13, y13 = D.lonlat_to_px(lon, lat, 13)
    ground = float(dem.sample(13, [x13], [y13])[0])
    h0 = ground + eye
    ds, zs = schedule(lat, max_dist)
    sa, ca = np.sin(np.radians(az)), np.cos(np.radians(az))
    best = np.full(len(az), -np.inf)
    best_d = np.zeros(len(az)); best_z = np.zeros(len(az))
    for z in sorted(set(zs.tolist()), reverse=True):
        sel = zs == z
        dz = ds[sel]
        m = D.metres_per_px(lat, z)
        xz, yz = D.lonlat_to_px(lon, lat, z)
        px = xz + np.outer(sa, dz) / m
        py = yz - np.outer(ca, dz) / m
        elev = dem.sample(z, px.ravel(), py.ravel()).reshape(px.shape)
        slope = (elev - D.curvature_drop(dz, k)[None, :] - h0) / dz[None, :]
        i = np.nanargmax(np.where(np.isnan(slope), -np.inf, slope), axis=1)
        s = slope[np.arange(len(az)), i]
        better = s > best
        best[better] = s[better]
        best_d[better] = dz[i][better]
        best_z[better] = elev[np.arange(len(az)), i][better]
    return az, np.degrees(np.arctan(best)), best_d, best_z, ground


def direct_sun(az, hor, lat, lon, day_start_utc_ms, minutes=1440, upper_limb=True):
    """Intervals (epoch ms) of direct sun over the day, sampled each minute then refined to 5 s."""
    def lit(t):
        e, a = S.position(t, lat, lon, refract=True)
        h = np.interp(a, np.append(az, 360.0), np.append(hor, hor[0]))
        return (e + (0.266 if upper_limb else 0.0)) > h, e, a, h
    ts = day_start_utc_ms + np.arange(minutes + 1) * 60000.0
    states = [lit(t)[0] for t in ts]
    out = []
    start = None
    for i in range(1, len(ts)):
        if states[i] != states[i - 1]:
            lo, hi = ts[i - 1], ts[i]
            while hi - lo > 5000:
                mid = (lo + hi) / 2
                if lit(mid)[0] == states[i - 1]:
                    lo = mid
                else:
                    hi = mid
            edge = (lo + hi) / 2
            if states[i]:
                start = edge
            else:
                out.append((start if start is not None else ts[0], edge))
                start = None
    if start is not None:
        out.append((start, ts[-1]))
    if states[0] and not out:
        out.append((ts[0], ts[-1]))
    return out
