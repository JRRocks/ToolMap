"""DEM helpers for the P41.12 prototype: Terrarium tiles (AWS open data), Web Mercator grids.

Terrarium: elevation = R*256 + G + B/256 - 32768 (metres). Tiles are 256 px, EPSG:3857.
"""
import math, os, io, time, urllib.request
import numpy as np
from PIL import Image

R_EARTH = 6378137.0
TERRARIUM = "https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png"
CACHE = os.environ.get("DEM_CACHE", os.path.join(os.path.expanduser("~"), ".cache", "toolmap", "terrarium"))


def lonlat_to_px(lon, lat, z):
    """Global pixel coordinates (256-px tiles) of a point at zoom z."""
    n = 256 * 2 ** z
    x = (lon + 180.0) / 360.0 * n
    s = math.sin(math.radians(lat))
    y = (0.5 - math.log((1 + s) / (1 - s)) / (4 * math.pi)) * n
    return x, y


def px_to_lonlat(x, y, z):
    n = 256 * 2 ** z
    lon = x / n * 360.0 - 180.0
    lat = math.degrees(math.atan(math.sinh(math.pi * (1 - 2 * y / n))))
    return lon, lat


def ground_m_per_px(lat, z):
    return 2 * math.pi * R_EARTH * math.cos(math.radians(lat)) / (256 * 2 ** z)


def fetch_tile(z, x, y, stats):
    path = os.path.join(CACHE, f"{z}_{x}_{y}.png")
    if not os.path.exists(path):
        req = urllib.request.Request(TERRARIUM.format(z=z, x=x, y=y), headers={"User-Agent": "ToolMap-recherche/1.0"})
        t = time.time()
        with urllib.request.urlopen(req, timeout=30) as r:
            data = r.read()
        stats["fetch_s"] = stats.get("fetch_s", 0) + time.time() - t
        with open(path, "wb") as f:
            f.write(data)
    size = os.path.getsize(path)
    stats["bytes"] = stats.get("bytes", 0) + size
    stats["tiles"] = stats.get("tiles", 0) + 1
    rgb = np.asarray(Image.open(path).convert("RGB"), dtype=np.float64)
    return rgb[:, :, 0] * 256 + rgb[:, :, 1] + rgb[:, :, 2] / 256 - 32768


def mosaic(west, south, east, north, z, stats=None):
    """DEM array covering the bbox at zoom z, with the global pixel origin (x0, y0) of its top-left pixel."""
    stats = stats if stats is not None else {}
    x0f, y0f = lonlat_to_px(west, north, z)
    x1f, y1f = lonlat_to_px(east, south, z)
    tx0, ty0, tx1, ty1 = int(x0f // 256), int(y0f // 256), int(x1f // 256), int(y1f // 256)
    w, h = (tx1 - tx0 + 1) * 256, (ty1 - ty0 + 1) * 256
    dem = np.zeros((h, w))
    for ty in range(ty0, ty1 + 1):
        for tx in range(tx0, tx1 + 1):
            dem[(ty - ty0) * 256:(ty - ty0 + 1) * 256, (tx - tx0) * 256:(tx - tx0 + 1) * 256] = fetch_tile(z, tx, ty, stats)
    return dem, tx0 * 256, ty0 * 256, stats
