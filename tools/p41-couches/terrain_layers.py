"""The two layers of the other design sessions that the favourite « Couverture » gathers with the network and the quiet
zones (answers 8 and 9 of 2026-12-09), computed on the view of a capture for its preview, with the rules of their
specs (branches of the sessions p41-pente-zone and p41-relief, read on 2026-12-09):

- « Risque d'avalanche » (docs/specs/slope-zone-maps.md § 5.6, answers 3 b and 4 c): slopes of 30° and more take the
  colour of the level of the bulletin at their altitude (1 #FFECA0, 2 #FFCE40, 3 #FF8800, 4 #D62418, 5 #601050), at
  78 % on the orientations the bulletin names and 30 % on the others; gentler slopes: nothing.
- « Ombre du soleil » (docs/specs/relief-soleil-vue.md § 6, answers 2 b and 9 b): where the relief hides the sun,
  #23395B at 46 % from 6 m of depth under the ray to the sun (less above: 46 % × depth / 6 m); the slopes the sun
  strikes, #F5B041 at 0.34 × (cos i − 0.30) / 0.60, between 0 and 0.34, times 1 − the shadow.

Elevations: Terrarium tiles at zoom 13 (≈ 13 m at 46° N, from a source of ≈ 30 m), as the relief session; slopes and
normals by centred differences in metres; the ray to the sun walks 15 km with the curvature of the Earth and the
terrestrial refraction (k = 0.13). The bulletin of the preview is the one of the p41-pente-zone previews (Mont-Blanc,
8 December: 3 above 2200 m, 2 below, mostly NW to E). These are pictures for the previews, not the code of the app.
"""
import math
import numpy as np
from dem import mosaic, lonlat_to_px, ground_m_per_px
from build_captures import VIEWS, georef, screen_to_lonlat

Z = 13
LEVEL_COLOURS = {1: "#FFECA0", 2: "#FFCE40", 3: "#FF8800", 4: "#D62418", 5: "#601050"}
SHADOW, SUN_FACE = "#23395B", "#F5B041"
R_EARTH, K_REFRACTION = 6_371_008.8, 0.13


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], np.float32) / 255.0


def sun_position(lat, lon, year, month, day, hour_utc):
    """Azimuth (degrees from north, clockwise) and elevation (degrees) of the sun, NOAA formulas (no refraction)."""
    a = (14 - month) // 12
    y, m = year + 4800 - a, month + 12 * a - 3
    jdn = day + (153 * m + 2) // 5 + 365 * y + y // 4 - y // 100 + y // 400 - 32045
    jd = jdn - 0.5 + hour_utc / 24.0
    t = (jd - 2451545.0) / 36525.0
    l0 = (280.46646 + t * (36000.76983 + 0.0003032 * t)) % 360
    m_ = 357.52911 + t * (35999.05029 - 0.0001537 * t)
    e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
    c = (math.sin(math.radians(m_)) * (1.914602 - t * (0.004817 + 0.000014 * t))
         + math.sin(math.radians(2 * m_)) * (0.019993 - 0.000101 * t) + math.sin(math.radians(3 * m_)) * 0.000289)
    lam = l0 + c - 0.00569 - 0.00478 * math.sin(math.radians(125.04 - 1934.136 * t))
    eps0 = 23 + (26 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60) / 60
    eps = eps0 + 0.00256 * math.cos(math.radians(125.04 - 1934.136 * t))
    decl = math.degrees(math.asin(math.sin(math.radians(eps)) * math.sin(math.radians(lam))))
    yy = math.tan(math.radians(eps / 2)) ** 2
    eqt = 4 * math.degrees(yy * math.sin(2 * math.radians(l0)) - 2 * e * math.sin(math.radians(m_))
                           + 4 * e * yy * math.sin(math.radians(m_)) * math.cos(2 * math.radians(l0))
                           - 0.5 * yy * yy * math.sin(4 * math.radians(l0)) - 1.25 * e * e * math.sin(2 * math.radians(m_)))
    tst = (hour_utc * 60 + eqt + 4 * lon) % 1440
    ha = tst / 4 - 180
    phi, dec, h = math.radians(lat), math.radians(decl), math.radians(ha)
    cz = math.sin(phi) * math.sin(dec) + math.cos(phi) * math.cos(dec) * math.cos(h)
    zen = math.degrees(math.acos(max(-1.0, min(1.0, cz))))
    az = math.degrees(math.atan2(math.sin(h), math.cos(h) * math.sin(phi) - math.tan(dec) * math.cos(phi))) + 180
    return az % 360, 90 - zen, eqt


class Terrain:
    """Elevations of zoom 13 around the view of a capture (screen rows y0 to y1), with relief around it: `margins`
    (north, south, east, west) in metres, wide on the side of the sun (the crests that cast a shadow on the
    screen)."""

    def __init__(self, view, y0=0, y1=2400, margins=(1500, 16000, 9000, 1500)):
        self.view = view
        v = VIEWS[view]
        self.v = v
        self.mpp, self.zd, self.gx, self.gy = georef(v)
        west, north = screen_to_lonlat(v, 0, y0)
        east, south = screen_to_lonlat(v, 1080, y1)
        k = 111_320.0
        c = k * math.cos(math.radians(v["lat"]))
        mn, ms, me, mw = margins
        self.dem, self.x0, self.y0, self.st = mosaic(west - mw / c, south - ms / k, east + me / c, north + mn / k, Z)
        self.m = ground_m_per_px(v["lat"], Z)  # metres per cell
        self.f = 2 ** (Z - self.zd)  # cells per screen pixel

    def screen_cells(self, xs, ys):
        """Fractional cell coordinates of screen pixels (centres)."""
        X, Y = np.meshgrid(xs, ys)
        gx = (self.gx + (X - self.v["cx"])) * self.f - self.x0 - 0.5
        gy = (self.gy + (Y - self.v["cy"])) * self.f - self.y0 - 0.5
        return gx, gy

    def window(self, pad=2):
        """The cells under the screen (rows 0 to 2400), padded."""
        gx, gy = self.screen_cells(np.array([0.0, 1080.0]), np.array([0.0, 2400.0]))
        c0, c1 = int(math.floor(gx.min())) - pad, int(math.ceil(gx.max())) + pad
        r0, r1 = int(math.floor(gy.min())) - pad, int(math.ceil(gy.max())) + pad
        return r0, r1, c0, c1

    def slope_aspect(self):
        """Slope (degrees), aspect (degrees from north, the way the slope faces) and the unit normal, per cell."""
        d = self.dem
        dzdx = (np.roll(d, -1, 1) - np.roll(d, 1, 1)) / (2 * self.m)
        dzdy = (np.roll(d, -1, 0) - np.roll(d, 1, 0)) / (2 * self.m)  # rows go south
        slope = np.degrees(np.arctan(np.hypot(dzdx, dzdy)))
        # downhill direction: -grad; east = -dzdx, north = +dzdy (rows go south)
        aspect = (np.degrees(np.arctan2(-dzdx, dzdy)) + 360) % 360
        n = np.stack([-dzdx, dzdy, np.ones_like(d)], axis=-1)  # east, north, up
        n /= np.linalg.norm(n, axis=-1, keepdims=True)
        return slope, aspect, n

    def shadow_depth(self, az, alt, reach_m=15000, step=0.5):
        """Depth (m) of each cell of the window under the highest crest between it and the sun (0: in the sun)."""
        r0, r1, c0, c1 = self.window()
        rr, cc = np.mgrid[r0:r1, c0:c1].astype(np.float64)
        h0 = self.dem[r0:r1, c0:c1]
        de, dn = math.sin(math.radians(az)), math.cos(math.radians(az))
        tan_a = math.tan(math.radians(alt))
        depth = np.zeros_like(h0)
        hgt, wid = self.dem.shape
        for k in range(1, int(reach_m / (step * self.m)) + 1):
            dist = k * step * self.m
            x = cc + de * k * step
            y = rr - dn * k * step
            xi = np.clip(np.floor(x).astype(int), 0, wid - 2)
            yi = np.clip(np.floor(y).astype(int), 0, hgt - 2)
            fx, fy = x - xi, y - yi
            d = self.dem
            h = (d[yi, xi] * (1 - fx) * (1 - fy) + d[yi, xi + 1] * fx * (1 - fy)
                 + d[yi + 1, xi] * (1 - fx) * fy + d[yi + 1, xi + 1] * fx * fy)
            drop = dist * dist / (2 * R_EARTH) * (1 - K_REFRACTION)
            ray = h0 + dist * tan_a + drop
            np.maximum(depth, h - ray, out=depth)
        return depth, (r0, c0)

    def to_screen(self, cells, origin, y0=0, y1=2400, dy=0):
        """Bilinear sample of a cell array (origin: its first cell) at the screen pixels, rows y0 to y1."""
        gx, gy = self.screen_cells(np.arange(1080) + 0.5, np.arange(y0, y1) + 0.5 - dy)
        gx -= origin[1]
        gy -= origin[0]
        h, w = cells.shape[:2]
        xi = np.clip(np.floor(gx).astype(int), 0, w - 2)
        yi = np.clip(np.floor(gy).astype(int), 0, h - 2)
        fx = np.clip(gx - xi, 0, 1)
        fy = np.clip(gy - yi, 0, 1)
        if cells.ndim == 3:
            fx, fy = fx[..., None], fy[..., None]
        return (cells[yi, xi] * (1 - fx) * (1 - fy) + cells[yi, xi + 1] * fx * (1 - fy)
                + cells[yi + 1, xi] * (1 - fx) * fy + cells[yi + 1, xi + 1] * fx * fy)


def in_sector(aspect, first, last):
    """Whether the aspect lies in the sector from `first` to `last` degrees (clockwise, both included)."""
    if first <= last:
        return (aspect >= first) & (aspect <= last)
    return (aspect >= first) | (aspect <= last)


def avalanche_layer(t, level_at, sector=(292.5, 112.5), min_slope=30.0):
    """Colour (0..1, H × W × 3) and opacity (H × W) of « Risque d'avalanche » on the screen of the terrain `t`:
    level_at(elevation) gives the level of the bulletin; the sector, the orientations it names (NW to E: 292.5° to
    112.5°, the eight sectors NW, N, NE and E of 45° each)."""
    slope, aspect, _ = t.slope_aspect()
    r0, r1, c0, c1 = t.window()
    sl, asp, el = slope[r0:r1, c0:c1], aspect[r0:r1, c0:c1], t.dem[r0:r1, c0:c1]
    # sampled on the screen: slope and elevation by interpolation; aspect by its sine and cosine
    s_slope = t.to_screen(sl, (r0, c0))
    s_el = t.to_screen(el, (r0, c0))
    s_sin = t.to_screen(np.sin(np.radians(asp)), (r0, c0))
    s_cos = t.to_screen(np.cos(np.radians(asp)), (r0, c0))
    s_asp = (np.degrees(np.arctan2(s_sin, s_cos)) + 360) % 360
    colour = np.zeros(s_slope.shape + (3,), np.float32)
    for lev, hexc in LEVEL_COLOURS.items():
        colour = np.where((level_at(s_el) == lev)[..., None], rgb(hexc), colour)
    steep = s_slope >= min_slope
    alpha = np.where(steep, np.where(in_sector(s_asp, *sector), 0.78, 0.30), 0.0).astype(np.float32)
    return colour, alpha, dict(steep_share=float(steep.mean()), slope=s_slope, elevation=s_el)


def sun_layer(t, az, alt):
    """Opacities of the shadow and of the « soleil de face » orange on the screen of the terrain `t`."""
    depth, origin = t.shadow_depth(az, alt)
    _, _, n = t.slope_aspect()
    r0, c0 = origin
    hh, ww = depth.shape
    nn = n[r0:r0 + hh, c0:c0 + ww]
    s = np.array([math.sin(math.radians(az)) * math.cos(math.radians(alt)),
                  math.cos(math.radians(az)) * math.cos(math.radians(alt)), math.sin(math.radians(alt))])
    cos_i = nn @ s
    sh = np.clip(depth / 6.0, 0, 1)
    s_sh = t.to_screen(sh, origin)
    s_cos = t.to_screen(cos_i, origin)
    shadow = 0.46 * s_sh
    orange = np.clip(0.34 * (s_cos - 0.30) / 0.60, 0, 0.34) * (1 - s_sh)
    return shadow.astype(np.float32), orange.astype(np.float32), dict(shadow_share=float((s_sh > 0.5).mean()))


def over(base, colour, alpha):
    """Source-over of a colour layer (0..1) with its opacity on an image (0..255)."""
    a = alpha[..., None]
    return base * (1 - a) + colour * 255.0 * a
