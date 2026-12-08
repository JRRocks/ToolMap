"""DEM access for the prototype: Terrarium tiles (cache folder) decoded to float32, sampled in Web Mercator pixels.

Mirrors what ReliefGrid would do in :core: several zooms, bilinear between pixel centres, a coarser zoom far away.
"""
import math, os
import numpy as np
from PIL import Image

R_EARTH = 6371008.8          # mean radius (m), used for distances and curvature
R_WEB = 6378137.0            # Web Mercator sphere radius (m)


def lonlat_to_px(lon, lat, z):
    n = 256.0 * (2 ** z)
    x = (lon + 180.0) / 360.0 * n
    s = math.sin(math.radians(max(-85.05112878, min(85.05112878, lat))))
    y = (0.5 - math.log((1 + s) / (1 - s)) / (4 * math.pi)) * n
    return x, y


def px_to_lonlat(x, y, z):
    n = 256.0 * (2 ** z)
    lon = x / n * 360.0 - 180.0
    lat = math.degrees(math.atan(math.sinh(math.pi * (1 - 2 * y / n))))
    return lon, lat


def metres_per_px(lat, z):
    return 2 * math.pi * R_WEB * math.cos(math.radians(lat)) / (256.0 * 2 ** z)


class Zoom:
    """All cached tiles of one zoom, decoded lazily."""

    def __init__(self, cache, z):
        self.cache, self.z = cache, z
        self.tiles = {}

    def tile(self, tx, ty):
        key = (tx, ty)
        if key not in self.tiles:
            path = os.path.join(self.cache, f"{self.z}_{tx}_{ty}.png")
            if not os.path.exists(path):
                self.tiles[key] = None
            else:
                a = np.asarray(Image.open(path).convert("RGB"), dtype=np.float32)
                self.tiles[key] = a[:, :, 0] * 256.0 + a[:, :, 1] + a[:, :, 2] / 256.0 - 32768.0
        return self.tiles[key]

    def grid(self, x0, y0, w, h):
        """Elevations of the global pixels [x0, x0+w) x [y0, y0+h) of this zoom (NaN where no tile)."""
        out = np.full((h, w), np.nan, dtype=np.float32)
        for ty in range(y0 // 256, (y0 + h - 1) // 256 + 1):
            for tx in range(x0 // 256, (x0 + w - 1) // 256 + 1):
                t = self.tile(tx, ty)
                if t is None:
                    continue
                gx0, gy0 = tx * 256, ty * 256
                ax0, ay0 = max(x0, gx0), max(y0, gy0)
                ax1, ay1 = min(x0 + w, gx0 + 256), min(y0 + h, gy0 + 256)
                out[ay0 - y0:ay1 - y0, ax0 - x0:ax1 - x0] = t[ay0 - gy0:ay1 - gy0, ax0 - gx0:ax1 - gx0]
        return out


class Dem:
    """Several zooms of the same Terrarium elevations."""

    def __init__(self, cache, zooms=(13, 12, 11, 10, 9)):
        self.levels = {z: Zoom(cache, z) for z in zooms}

    def sample(self, z, px, py):
        """Bilinear elevation at global pixel coordinates (arrays) of zoom z, between pixel centres."""
        lvl = self.levels[z]
        px = np.asarray(px, dtype=np.float64) - 0.5
        py = np.asarray(py, dtype=np.float64) - 0.5
        x0 = np.floor(px).astype(np.int64)
        y0 = np.floor(py).astype(np.int64)
        tx, ty = px - x0, py - y0
        # Gather the 2x2 neighbours from a dense window covering all points.
        gx0, gy0 = int(x0.min()), int(y0.min())
        gw, gh = int(x0.max()) - gx0 + 2, int(y0.max()) - gy0 + 2
        g = lvl.grid(gx0, gy0, gw, gh)
        ix, iy = x0 - gx0, y0 - gy0
        a = g[iy, ix]; b = g[iy, ix + 1]; c = g[iy + 1, ix]; d = g[iy + 1, ix + 1]
        top = a + (b - a) * tx
        bot = c + (d - c) * tx
        return top + (bot - top) * ty


def curvature_drop(d, k=0.13):
    """Apparent drop (m) of a point at distance d (m), Earth curvature less terrestrial refraction k."""
    return d * d / (2.0 * R_EARTH) * (1.0 - k)
