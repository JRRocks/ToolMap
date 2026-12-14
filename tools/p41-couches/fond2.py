"""Topographic-looking background for the P41 previews, drawn from Terrarium elevations only (no IGN or OSM tile is
reachable from the cloud session): hypsometric tint (meadow, forest-ish green belt, rock, snow), multi-directional
hillshade, contours every 20 m (100 m bold), optional water/valley tint. Same geometry helpers as fond.py."""
import math
import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from PIL import Image
from dem import mosaic, lonlat_to_px, px_to_lonlat


def window(center_lon, center_lat, zoom, w_css, h_css):
    cx, cy = lonlat_to_px(center_lon, center_lat, zoom)
    return cx - w_css / 2, cy - h_css / 2, cx + w_css / 2, cy + h_css / 2


def elevation_grid(center_lon, center_lat, zoom, w_css=360, h_css=760, scale=2, dem_zoom=13):
    x0, y0, x1, y1 = window(center_lon, center_lat, zoom, w_css, h_css)
    west, north = px_to_lonlat(x0, y0, zoom)
    east, south = px_to_lonlat(x1, y1, zoom)
    dem, dx0, dy0, st = mosaic(west, south, east, north, dem_zoom)
    f = 2 ** (dem_zoom - zoom)
    cx0, cy0 = x0 * f - dx0, y0 * f - dy0
    crop = dem[int(cy0):int(cy0 + h_css * f) + 2, int(cx0):int(cx0 + w_css * f) + 2]
    W, H = w_css * scale, h_css * scale
    # Exact sub-pixel placement: resize the crop then shift by the fractional offset.
    img = Image.fromarray(crop.astype(np.float32), mode="F")
    sx = (cx0 - int(cx0)); sy = (cy0 - int(cy0))
    img = img.transform((W, H), Image.AFFINE, (f * w_css / W, 0, sx, 0, f * h_css / H, sy), resample=Image.BICUBIC)
    z = np.asarray(img, dtype=np.float64)
    geo = dict(west=west, south=south, east=east, north=north, x0=x0, y0=y0, zoom=zoom, scale=scale,
               tiles=st["tiles"], bytes=st["bytes"], zmin=float(z.min()), zmax=float(z.max()))
    return z, geo


def hypso(z):
    stops = [(0, (0.86, 0.91, 0.84)), (500, (0.84, 0.90, 0.80)), (1000, (0.80, 0.88, 0.76)),
             (1600, (0.84, 0.89, 0.78)), (2000, (0.90, 0.90, 0.84)), (2400, (0.93, 0.92, 0.90)),
             (2900, (0.97, 0.97, 0.98))]
    out = np.zeros(z.shape + (3,))
    xs = [s[0] for s in stops]
    for c in range(3):
        out[..., c] = np.interp(z, xs, [s[1][c] for s in stops])
    return out


def render(center_lon, center_lat, zoom, w_css=360, h_css=760, scale=2, dem_zoom=13, out="fond.png",
           contours=True, extra=None):
    z, geo = elevation_grid(center_lon, center_lat, zoom, w_css, h_css, scale, dem_zoom)
    W, H = z.shape[1], z.shape[0]
    mpp = 40075016.686 * math.cos(math.radians(center_lat)) / (256 * 2 ** zoom) / scale
    gy, gx = np.gradient(z, mpp)
    slope = np.arctan(np.hypot(gx, gy) * 1.6)
    aspect = np.arctan2(-gx, gy)
    shade = np.zeros_like(z)
    for az, wgt in ((315, 0.6), (270, 0.2), (360, 0.2)):
        a, alt = math.radians(az), math.radians(42)
        shade += wgt * np.clip(np.sin(alt) * np.cos(slope) + np.cos(alt) * np.sin(slope) * np.cos(a - aspect), 0, 1)
    rgb = hypso(z) * (0.50 + 0.55 * shade[..., None])
    rgb = np.clip(rgb, 0, 1)
    fig = plt.figure(figsize=(W / 100, H / 100), dpi=100)
    ax = fig.add_axes([0, 0, 1, 1]); ax.axis("off")
    ax.imshow(rgb, interpolation="bilinear")
    if contours:
        lv = np.arange(math.floor(z.min() / 20) * 20, z.max() + 20, 20)
        ax.contour(z, levels=[l for l in lv if l % 100], colors="#b98d5f", linewidths=0.5, alpha=0.75)
        ax.contour(z, levels=[l for l in lv if l % 100 == 0], colors="#9c6c3e", linewidths=1.0, alpha=0.9)
    if extra:
        extra(ax, geo)
    ax.set_xlim(0, W); ax.set_ylim(H, 0)
    fig.savefig(out, dpi=100)
    plt.close(fig)
    geo["z"] = z
    return geo


def to_screen(geo, lon, lat):
    """CSS-pixel position (scaled by geo['scale']) of a point in a rendered window."""
    x, y = lonlat_to_px(lon, lat, geo["zoom"])
    return (x - geo["x0"]) * geo["scale"], (y - geo["y0"]) * geo["scale"]
