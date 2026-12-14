"""Second prototype of the « Réseau mobile · Calculé » layer (P41.12), used for the previews and the measurements.

Changes from reseau.py: rays only over the bearings that cross the requested box (a far antenna lights a small sector),
the scan of the relief done once per site and shared by every system of the site (operator, technology, band), and a
score per system relative to the « bon » threshold of its technology, so that 2G, 3G and 4G compare.
Geometry per sample: distance d, slant distance, elevation angle, dominant obstacle (highest slope so far) and the
height by which it hides the phone; per system: wavelength (knife-edge v, ITU-R P.526 J(v)), sector pattern
(3GPP TR 36.814), EIRP, free-space loss, body loss.
"""
import math
import numpy as np
from dem import ground_m_per_px, lonlat_to_px

K_FACTOR = 4.0 / 3.0
R_EARTH = 6371000.0
PHONE_HEIGHT = 1.5
BODY_DB = 4.0
HATA = True  # median loss of Okumura-Hata over open ground instead of free space (see calques-donnees.md § 4.2)
# EIRP of the reference signal and threshold of « bon » per technology (see docs/specs/calques-donnees.md § 4.2).
TECH = {"4G": (32.0, -100.0), "5G": (32.0, -100.0), "3G": (45.0, -90.0), "2G": (55.0, -85.0)}
RANGE_M = {700: 30000, 800: 30000, 900: 30000, 1800: 20000, 2100: 15000, 2600: 10000, 3500: 5000}


def knife_edge_db(v):
    out = np.zeros_like(v)
    m = v > -0.78
    vm = v[m]
    out[m] = 6.9 + 20 * np.log10(np.sqrt((vm - 0.1) ** 2 + 1) + vm - 0.1)
    return out


def hata_open_db(d_m, mhz, hb, hm=PHONE_HEIGHT):
    """Median loss over open ground: Okumura-Hata (COST-231 Hata above 1500 MHz) with the open-area correction,
    distances under 1 km taken at 1 km. hb: antenna height above the phone's ground, clipped to 30..300 m."""
    lf = math.log10(mhz)
    d_km = np.maximum(d_m / 1000.0, 1.0)
    hb = np.clip(hb, 30.0, 300.0)
    a_hm = (1.1 * lf - 0.7) * hm - (1.56 * lf - 0.8)
    base = (69.55 + 26.16 * lf) if mhz <= 1500 else (46.3 + 33.9 * lf)
    urban = base - 13.82 * np.log10(hb) - a_hm + (44.9 - 6.55 * np.log10(hb)) * np.log10(d_km)
    return urban - 4.78 * lf * lf + 18.33 * lf - 40.94


def pattern_db(bearing_deg, azimuths, elev_deg, tilt_deg=3.0, hbw=65.0, vbw=10.0, floor=25.0):
    if azimuths:
        diffs = [np.abs((bearing_deg - az + 180.0) % 360.0 - 180.0) for az in azimuths]
        ah = np.max([-np.minimum(12 * (dd / hbw) ** 2, floor) for dd in diffs], axis=0)
    else:
        ah = np.zeros_like(bearing_deg)
    av = -np.minimum(12 * ((elev_deg + tilt_deg) / vbw) ** 2, floor)
    return -np.minimum(-(ah + av), floor)


def bearing_sector(ax, ay, box):
    """Bearings (degrees from north, clockwise) of the box corners seen from (ax, ay), as (start, width)."""
    x0, y0, x1, y1 = box
    if x0 <= ax <= x1 and y0 <= ay <= y1:
        return 0.0, 360.0
    angs = sorted((math.degrees(math.atan2(cx - ax, -(cy - ay))) % 360.0) for cx in (x0, x1) for cy in (y0, y1))
    # Smallest arc containing the four corners.
    best = None
    for k in range(4):
        start = angs[k]
        end = angs[k - 1] if k > 0 else angs[3]
        width = (end - start) % 360.0
        if best is None or width < best[1]:
            best = (start, width)
    return best[0] - 1.0, best[1] + 2.0


def site_scores(dem, x0, y0, z, site, box, grids, stats=None):
    """Scans the relief around one site and updates grids[(op, usage)] (score in dB above « bon », max).

    site: lon, lat, height, systems [(op, tech, mhz, azimuths)] (no azimuth: omnidirectional). box: target pixels
    (x0, y0, x1, y1) in dem coords.
    """
    h, w = dem.shape
    ax, ay = lonlat_to_px(site["lon"], site["lat"], z)
    ax -= x0
    ay -= y0
    if not (0 <= ax < w and 0 <= ay < h):
        return 0
    systems = site["systems"]
    rng = max(RANGE_M.get(int(s[2]), 15000) for s in systems)
    mpp = ground_m_per_px(site["lat"], z)
    rpx = int(rng / mpp)
    bx0, by0, bx1, by1 = box
    # Nearest and farthest distance (pixels) to the box: steps outside are only for the horizon.
    nx, ny = min(max(ax, bx0), bx1), min(max(ay, by0), by1)
    near = math.hypot(nx - ax, ny - ay)
    far = max(math.hypot(cx - ax, cy - ay) for cx in (bx0, bx1) for cy in (by0, by1))
    if near > rpx:
        return 0
    last = int(min(far, rpx)) + 1
    start, width = bearing_sector(ax, ay, box)
    n_full = max(8 * last, 64)
    n = max(int(n_full * width / 360.0), 8)
    theta = np.radians(start + np.arange(n) * width / n)
    ux, uy = np.sin(theta), -np.cos(theta)
    bearing = np.degrees(theta) % 360.0
    ground = dem[int(ay), int(ax)]
    h_ant = ground + site.get("height", 25.0)
    max_slope = np.full(n, -np.inf)
    obs_d = np.zeros(n)
    samples = 0
    with np.errstate(invalid="ignore", divide="ignore"):
        for s in range(1, last + 1):
            px = ax + s * ux
            py = ay + s * uy
            ix = np.rint(px).astype(int)
            iy = np.rint(py).astype(int)
            ok = (ix >= 0) & (ix < w) & (iy >= 0) & (iy < h)
            if not ok.any():
                break
            d = s * mpp
            e = np.where(ok, dem[np.clip(iy, 0, h - 1), np.clip(ix, 0, w - 1)], -1e4)
            e_eff = e - d * d / (2 * K_FACTOR * R_EARTH)
            if s >= near - 1:
                inb = ok & (ix >= bx0) & (ix <= bx1) & (iy >= by0) & (iy <= by1)
                if inb.any():
                    dz = e_eff[inb] + PHONE_HEIGHT - h_ant
                    slope_t = dz / d
                    ms = max_slope[inb]
                    od = obs_d[inb]
                    hidden = slope_t < ms
                    depth = np.where(hidden, (ms - slope_t) * od, 0.0)
                    d1 = np.maximum(od, 1.0)
                    d2 = np.maximum(d - od, 1.0)
                    geo = np.sqrt(2 * d / (d1 * d2))
                    slant = np.sqrt(d * d + dz * dz)
                    elev = np.degrees(np.arctan2(dz, d))
                    b = bearing[inb]
                    li = (iy[inb] - by0) * (bx1 - bx0 + 1) + (ix[inb] - bx0)
                    for op, tech, mhz, azs in systems:
                        if d > RANGE_M.get(int(mhz), 15000):
                            continue
                        lam = 299.792458 / mhz
                        v = np.where(hidden, depth * geo / math.sqrt(lam), -1.0)
                        eirp, thr = TECH[tech]
                        fspl = 32.44 + 20 * np.log10(slant / 1000.0) + 20 * math.log10(mhz)
                        loss = np.maximum(fspl, hata_open_db(d, mhz, -dz + PHONE_HEIGHT)) if HATA else fspl
                        level = eirp + pattern_db(b, azs, elev) - loss - knife_edge_db(v) - BODY_DB
                        score = level - thr
                        order = np.argsort(score)
                        lo, so = li[order], score[order].astype(np.float32)
                        for usage in (("voix", "data") if tech in ("4G", "5G") else ("voix", "voix23")):
                            g = grids.setdefault((op, usage), np.full((by1 - by0 + 1) * (bx1 - bx0 + 1), -99.0, dtype=np.float32))
                            # Sorted ascending: for a pixel hit by several rays, the last (highest) score is written.
                            g[lo] = np.maximum(g[lo], so)
                    samples += int(inb.sum())
            slope_e = (e_eff - h_ant) / d
            higher = slope_e > max_slope
            obs_d = np.where(higher, d, obs_d)
            max_slope = np.where(higher, slope_e, max_slope)
    if stats is not None:
        stats["samples"] = stats.get("samples", 0) + samples
        stats["rays"] = stats.get("rays", 0) + n * last
    return samples


def classify(score):
    """0 aucun, 1 faible, 2 moyen, 3 bon: thresholds 0, -10, -20 dB from « bon »."""
    c = np.zeros(score.shape, dtype=np.uint8)
    c[score >= -20] = 1
    c[score >= -10] = 2
    c[score >= 0] = 3
    return c
