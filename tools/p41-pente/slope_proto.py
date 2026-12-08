#!/usr/bin/env python3
"""P41.1 / P41.2 design prototype: slope, aspect, avalanche-risk colours and zones (not app code).

This is the computation docs/specs/slope-zone-maps.md proposes for the tile interceptor, written with numpy to try
it on real elevations and to draw the images of docs/previews/p41-pente-zone/:

* Horn's 3 x 3 gradient on the elevation grid (Terrarium, zoom <= 13 like the elevation bands of P20), with the
  edge pixels of the neighbouring tiles, the pixel size of each row taken at its latitude;
* the two gradient components interpolated to each pixel of the map tile exactly as MaskRaster.elevations
  interpolates the elevations (double positions, float weights);
* thresholds compared in tangents and the eight orientation sectors found by comparisons: no trigonometry per pixel,
  which is what lets the Rust engine give the same bytes as the Kotlin code (ADR-119);
* the risk of the bulletin of each massif: level above / below the altitude of the bulletin, aspects the bulletin
  marks as the most exposed, slopes from 30 degrees; several colour sets;
* zone masks drawn from polygons (massifs of the EAWS, countries from OpenStreetMap).

Elevations come from ~/.cache/toolmap/terrarium (fetch-dem.sh). The bulletin is an example, not a real bulletin.

    python3 tools/p41-pente/slope_proto.py images  <out folder>   # images of the previews
    python3 tools/p41-pente/slope_proto.py bench-data <out folder> # the tiles the Java / Rust benches read
    python3 tools/p41-pente/slope_proto.py stats                   # slopes and aspects of the example area
"""

import json
import math
import os
import struct
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

CACHE = os.environ.get("TOOLMAP_DEM_CACHE", os.path.expanduser("~/.cache/toolmap/terrarium"))
TILE = 256
DEM_MAX_ZOOM = 13
# Metres per pixel at zoom 0 on the equator, for 256 px tiles of Web Mercator.
M_PER_PX_Z0 = 2 * math.pi * 6378137.0 / TILE

# Eight orientation sectors, the order of the bulletin's rose (bit i = sector i).
SECTORS = ["N", "NE", "E", "SE", "S", "SO", "O", "NO"]
TAN_22_5 = np.float32(math.tan(math.radians(22.5)))
# Under this slope a pixel has no orientation (a flat valley floor points nowhere).
ASPECT_MIN_SLOPE_DEG = 5.0


# ---------------------------------------------------------------------------------------------------------------
# Elevations
# ---------------------------------------------------------------------------------------------------------------

def decode_terrarium(path):
    rgb = np.asarray(Image.open(path).convert("RGB"), dtype=np.float32)
    return (rgb[..., 0] * 256.0 + rgb[..., 1] + rgb[..., 2] / 256.0 - 32768.0).astype(np.float32)


def dem_mosaic(z, tx0, ty0, nx, ny):
    """Elevations of tiles tx0..tx0+nx-1 x ty0..ty0+ny-1 at zoom z, one array (rows = south)."""
    out = np.zeros((ny * TILE, nx * TILE), dtype=np.float32)
    for j in range(ny):
        for i in range(nx):
            path = os.path.join(CACHE, f"{z}-{tx0 + i}-{ty0 + j}.png")
            if not os.path.exists(path):
                raise SystemExit(f"missing {path}: run tools/p41-pente/fetch-dem.sh")
            out[j * TILE:(j + 1) * TILE, i * TILE:(i + 1) * TILE] = decode_terrarium(path)
    return out


def row_latitudes(z, global_rows):
    """Latitude (degrees) of the centre of each global pixel row at zoom z."""
    n = TILE * 2 ** z
    y = (np.asarray(global_rows, dtype=np.float64) + 0.5) / n
    return np.degrees(np.arctan(np.sinh(np.pi * (1 - 2 * y))))


def pixel_metres(z, global_rows):
    """Ground size of a pixel (metres) on each global row: Web Mercator pixels are square on the ground."""
    return M_PER_PX_Z0 * np.cos(np.radians(row_latitudes(z, global_rows))) / 2 ** z


def horn(dem, z, first_global_row):
    """
    Horn's gradient of each interior pixel of [dem] (one pixel of margin all round): (dz/d east, dz/d south) in metres
    per metre, as float32. The app computes it once per elevation tile, from the tile and the edge pixels of its eight
    neighbours (a 258 x 258 window), and keeps it with the decoded elevations.
    """
    a = dem[:-2, :-2]; b = dem[:-2, 1:-1]; c = dem[:-2, 2:]
    d = dem[1:-1, :-2];                    f = dem[1:-1, 2:]
    g = dem[2:, :-2];  h = dem[2:, 1:-1];  i = dem[2:, 2:]
    rows = np.arange(dem.shape[0] - 2) + first_global_row + 1
    eight_res = (8.0 * pixel_metres(z, rows)).astype(np.float32)[:, None]
    east = ((c + 2 * f + i) - (a + 2 * d + g)) / eight_res
    south = ((g + 2 * h + i) - (a + 2 * b + c)) / eight_res
    return east.astype(np.float32), south.astype(np.float32)


class Terrain:
    """Elevation and gradient of a block of DEM tiles, sampled for any map zoom at or above the DEM zoom."""

    def __init__(self, z, tx0, ty0, nx, ny):
        self.z = z
        self.ox = tx0 * TILE
        self.oy = ty0 * TILE
        self.dem = dem_mosaic(z, tx0, ty0, nx, ny)
        east, south = horn(self.dem, z, self.oy)
        self.east = np.pad(east, 1, mode="edge")
        self.south = np.pad(south, 1, mode="edge")

    def sample(self, zoom, x0, y0, w, h):
        """
        Elevation, dz/d east and dz/d south of each pixel of the map block (x0, y0, w, h) in global pixels of [zoom]:
        bilinear between the four nearest DEM pixel centres, like MaskRaster.elevations.
        """
        scale = 2.0 ** (zoom - self.z)
        xs = (np.arange(x0, x0 + w, dtype=np.float64) + 0.5) / scale - 0.5 - self.ox
        ys = (np.arange(y0, y0 + h, dtype=np.float64) + 0.5) / scale - 0.5 - self.oy
        fx = np.floor(xs); fy = np.floor(ys)
        tx = (xs - fx).astype(np.float32)[None, :]
        ty = (ys - fy).astype(np.float32)[:, None]
        last_x = self.dem.shape[1] - 1; last_y = self.dem.shape[0] - 1
        c0 = np.clip(fx.astype(int), 0, last_x); c1 = np.clip(fx.astype(int) + 1, 0, last_x)
        r0 = np.clip(fy.astype(int), 0, last_y); r1 = np.clip(fy.astype(int) + 1, 0, last_y)

        def interp(grid):
            top = grid[np.ix_(r0, c0)] + (grid[np.ix_(r0, c1)] - grid[np.ix_(r0, c0)]) * tx
            bottom = grid[np.ix_(r1, c0)] + (grid[np.ix_(r1, c1)] - grid[np.ix_(r1, c0)]) * tx
            return (top + (bottom - top) * ty).astype(np.float32)

        return interp(self.dem), interp(self.east), interp(self.south)


# ---------------------------------------------------------------------------------------------------------------
# Slope, aspect, conditions
# ---------------------------------------------------------------------------------------------------------------

def slope_tangent(east, south):
    return np.sqrt(east * east + south * south)


def slope_degrees(east, south):
    """For statistics and legends only: the app never takes an arctangent per pixel."""
    return np.degrees(np.arctan(slope_tangent(east, south)))


def sector_of(east, south):
    """
    Index 0..7 (N, NE, E, SE, S, SO, O, NO) of the direction each slope faces (downhill), -1 under the minimum slope.
    Comparisons with tan(22.5 deg) only: e and n are the downhill direction (east, north components).
    """
    e = -east
    n = south  # z rising southwards: the slope goes down northwards
    ae = np.abs(e); an = np.abs(n)
    out = np.where(n > 0, 7, 5)  # placeholders, replaced below
    north_south = ae <= TAN_22_5 * an
    east_west = (~north_south) & (an <= TAN_22_5 * ae)
    diagonal = ~(north_south | east_west)
    out = np.where(north_south, np.where(n > 0, 0, 4), out)
    out = np.where(east_west, np.where(e > 0, 2, 6), out)
    out = np.where(diagonal & (e > 0) & (n > 0), 1, out)
    out = np.where(diagonal & (e > 0) & (n <= 0), 3, out)
    out = np.where(diagonal & (e <= 0) & (n <= 0), 5, out)
    out = np.where(diagonal & (e <= 0) & (n > 0), 7, out)
    flat = slope_tangent(east, south) < np.float32(math.tan(math.radians(ASPECT_MIN_SLOPE_DEG)))
    return np.where(flat, -1, out)


def ramp(x, edge, width):
    """Soft edge of one condition: 0 well below [edge], 1 well above, linear over [width] (same unit as x)."""
    return np.clip((x - edge) / width + 0.5, 0.0, 1.0)


def slope_alpha(t, min_deg=None, max_deg=None):
    """Opacity (0..1) of the slope condition; the 1-degree fade is set by the caller in tangents (precomputed)."""
    a = np.ones_like(t)
    if min_deg is not None:
        lo = math.tan(math.radians(min_deg))
        w = math.tan(math.radians(min_deg + 0.5)) - math.tan(math.radians(min_deg - 0.5))
        a = np.minimum(a, ramp(t, lo, w))
    if max_deg is not None:
        hi = math.tan(math.radians(max_deg))
        w = math.tan(math.radians(max_deg + 0.5)) - math.tan(math.radians(max_deg - 0.5))
        a = np.minimum(a, ramp(-t, -hi, w))
    return a.astype(np.float32)


def aspect_alpha(sector, mask_bits):
    return np.where(sector >= 0, (mask_bits >> np.maximum(sector, 0)) & 1, 0).astype(np.float32)


def elevation_alpha(elev, low=None, high=None, step=15.0):
    a = np.ones_like(elev)
    if low is not None:
        a = np.minimum(a, ramp(elev, low, step))
    if high is not None:
        a = np.minimum(a, ramp(-elev, -high, step))
    return a.astype(np.float32)


def bits(*names):
    out = 0
    for name in names:
        out |= 1 << SECTORS.index(name)
    return out


# ---------------------------------------------------------------------------------------------------------------
# Example bulletin (not a real one) and colour sets
# ---------------------------------------------------------------------------------------------------------------

EXAMPLE_BULLETIN = {
    "massif": "Mont-Blanc",
    "altitude": 2200,
    "above": 3,  # level above the altitude
    "below": 2,
    "exposed": bits("NO", "N", "NE", "E"),
}

# Colour of each level 1..5. EAWS: the European scale of the bulletins (#ccff66, #ffff00, #ff9900, #ff0000; level 5
# is drawn as a red and black checkerboard).
PALETTES = {
    "A": {1: (204, 255, 102), 2: (255, 255, 0), 3: (255, 153, 0), 4: (255, 0, 0), 5: (255, 0, 0)},
    "B": {1: (255, 236, 160), 2: (255, 206, 64), 3: (255, 136, 0), 4: (214, 36, 24), 5: (96, 16, 80)},
    "C": {1: (226, 32, 32), 2: (226, 32, 32), 3: (226, 32, 32), 4: (226, 32, 32), 5: (226, 32, 32)},
}
# Variant C: one colour whose opacity follows the level.
MONO_ALPHA = {1: 0.18, 2: 0.32, 3: 0.50, 4: 0.68, 5: 0.86}
# The slope from which the reduction method of variant E colours a level (Munter's limits: 40, 35, 30 degrees).
REDUCTION_LIMIT = {1: 40.0, 2: 40.0, 3: 35.0, 4: 30.0, 5: 25.0}


def risk_rgba(elev, t, sector, bulletin, palette, inside=None, min_slope=30.0, exposed_alpha=0.78,
              other_alpha=0.30, checker=None):
    """RGBA (float 0..1) of the computed risk layer: slopes from [min_slope] coloured by the level of their zone."""
    h, w = elev.shape
    level = np.where(elev >= bulletin["altitude"], bulletin["above"], bulletin["below"])
    exposed = aspect_alpha(sector, bulletin["exposed"]) > 0
    rgba = np.zeros((h, w, 4), dtype=np.float32)
    if palette == "E":
        limit = np.vectorize(REDUCTION_LIMIT.get)(level).astype(np.float32)
        # The limit of the level on the aspects of the bulletin, 5 degrees more elsewhere (spec, § 5.10).
        limit = np.where(exposed, limit, limit + 5.0)
        over = slope_alpha(t, min_deg=None)  # placeholder ones
        tan_limit = np.tan(np.radians(limit))
        over = np.clip((t - tan_limit) / 0.03 + 0.5, 0, 1)
        rgba[..., 0] = 0.84; rgba[..., 1] = 0.10; rgba[..., 2] = 0.10
        rgba[..., 3] = over * 0.72
    else:
        on = slope_alpha(t, min_deg=min_slope)
        for lv in range(1, 6):
            sel = level == lv
            r, g, b = PALETTES["A" if palette == "D" else palette][lv]
            rgba[sel, 0] = r / 255; rgba[sel, 1] = g / 255; rgba[sel, 2] = b / 255
        if palette == "C":
            base = np.vectorize(MONO_ALPHA.get)(level).astype(np.float32)
            alpha = np.where(exposed, base * 1.25, base * 0.55)
        else:
            alpha = np.where(exposed, exposed_alpha, other_alpha)
        rgba[..., 3] = on * alpha
        if checker is not None:
            five = level == 5
            ys, xs = np.mgrid[0:h, 0:w]
            black = ((xs // checker + ys // checker) % 2 == 0) & five
            rgba[black, 0:3] = 0.0
    if inside is not None:
        rgba[..., 3] *= inside
    return rgba


# ---------------------------------------------------------------------------------------------------------------
# Base map drawn from the same elevations (the real map tiles are out of reach of the design session)
# ---------------------------------------------------------------------------------------------------------------

def hillshade(east, south, azimuth=315.0, altitude=45.0):
    az = math.radians(azimuth); alt = math.radians(altitude)
    # Light from the north-west: direction (east, north) components of the sun.
    lx = math.sin(az) * math.cos(alt); ly = math.cos(az) * math.cos(alt); lz = math.sin(alt)
    # Surface normal from the gradient (dz/de, dz/dn = -south).
    nx = -east; ny = south; nz = np.ones_like(east)
    norm = np.sqrt(nx * nx + ny * ny + nz * nz)
    return np.clip((nx * lx + ny * ly + nz * lz) / norm, 0, 1)


def contours(elev, interval):
    band = np.floor(elev / interval)
    edge = np.zeros(elev.shape, dtype=bool)
    edge[:, 1:] |= band[:, 1:] != band[:, :-1]
    edge[1:, :] |= band[1:, :] != band[:-1, :]
    return edge


def base_map(elev, east, south, style="snow"):
    """RGB (0..1) of a relief map: « snow » looks like a winter base map, « summer » like a topographic one."""
    hs = hillshade(east, south)
    if style == "snow":
        tone = 0.62 + 0.38 * hs
        rgb = np.stack([tone * 0.97, tone * 0.98, tone * 1.0], axis=-1)
        low = np.clip((1700.0 - elev) / 600.0, 0, 1)[..., None]
        forest = np.array([0.80, 0.86, 0.80])
        rgb = rgb * (1 - 0.45 * low) + forest * tone[..., None] * 0.45 * low
        line = (0.55, 0.60, 0.66)
    else:
        tone = 0.70 + 0.30 * hs
        green = np.array([0.86, 0.91, 0.78]); rock = np.array([0.93, 0.91, 0.87]); ice = np.array([0.96, 0.98, 1.0])
        k1 = np.clip((elev - 1900.0) / 500.0, 0, 1)[..., None]
        k2 = np.clip((elev - 2900.0) / 400.0, 0, 1)[..., None]
        rgb = (green * (1 - k1) + rock * k1) * (1 - k2) + ice * k2
        rgb = rgb * tone[..., None]
        line = (0.62, 0.45, 0.30)
    c100 = contours(elev, 100.0)
    c500 = contours(elev, 500.0)
    for mask, strength in ((c100, 0.35), (c500, 0.7)):
        for k in range(3):
            rgb[..., k] = np.where(mask, rgb[..., k] * (1 - strength) + line[k] * strength, rgb[..., k])
    return np.clip(rgb, 0, 1)


def over(rgb, rgba):
    a = rgba[..., 3:4]
    return rgb * (1 - a) + rgba[..., :3] * a


def to_image(rgb):
    return Image.fromarray((np.clip(rgb, 0, 1) * 255 + 0.5).astype(np.uint8), "RGB")


# ---------------------------------------------------------------------------------------------------------------
# Polygons (massifs, countries) rasterised on a map block
# ---------------------------------------------------------------------------------------------------------------

def lonlat_to_global(lon, lat, zoom):
    n = TILE * 2 ** zoom
    x = (lon + 180.0) / 360.0 * n
    lr = math.radians(lat)
    y = (1 - math.log(math.tan(lr) + 1 / math.cos(lr)) / math.pi) / 2 * n
    return x, y


def polygon_mask(rings_lonlat, zoom, x0, y0, w, h, supersample=4):
    """Inside (1) / outside (0) of a (multi)polygon, anti-aliased, for the map block; even-odd rule."""
    img = Image.new("L", (w * supersample, h * supersample), 0)
    draw = ImageDraw.Draw(img)
    for ring in rings_lonlat:
        pts = []
        for lon, lat in ring:
            gx, gy = lonlat_to_global(lon, lat, zoom)
            pts.append(((gx - x0) * supersample, (gy - y0) * supersample))
        if len(pts) >= 3:
            # Even-odd: XOR each ring in.
            layer = Image.new("L", img.size, 0)
            ImageDraw.Draw(layer).polygon(pts, fill=255)
            img = Image.fromarray(np.bitwise_xor(np.asarray(img), np.asarray(layer)))
    img = img.resize((w, h), Image.BOX)
    return np.asarray(img, dtype=np.float32) / 255.0


def geojson_rings(geometry):
    """Rings of a GeoJSON (multi)polygon as (lon, lat) lists; a third coordinate, if any, is dropped."""
    polygons = [geometry["coordinates"]] if geometry["type"] == "Polygon" else geometry["coordinates"]
    return [[(pt[0], pt[1]) for pt in ring] for polygon in polygons for ring in polygon]


# ---------------------------------------------------------------------------------------------------------------
# Commands
# ---------------------------------------------------------------------------------------------------------------

# Example area: the north side of the Chamonix valley (Aiguilles Rouges) and Le Tour, zoom 14, a phone screen.
SCENE_ZOOM = 14


def scene_block(lat, lon, w, h, zoom=SCENE_ZOOM):
    gx, gy = lonlat_to_global(lon, lat, zoom)
    return int(gx - w / 2), int(gy - h / 2), w, h


def terrain_for(zoom, x0, y0, w, h):
    dz = min(int(math.floor(zoom)), DEM_MAX_ZOOM)  # tiles exist at whole zooms; a screen may be at 14.39
    s = 2 ** (zoom - dz)
    tx0 = int((x0 / s) // TILE) - 1; ty0 = int((y0 / s) // TILE) - 1
    tx1 = int(((x0 + w) / s) // TILE) + 1; ty1 = int(((y0 + h) / s) // TILE) + 1
    return Terrain(dz, tx0, ty0, tx1 - tx0 + 1, ty1 - ty0 + 1)


def stats():
    x0, y0, w, h = scene_block(45.985, 6.905, 1440, 2400)
    terrain = terrain_for(SCENE_ZOOM, x0, y0, w, h)
    elev, east, south = terrain.sample(SCENE_ZOOM, x0, y0, w, h)
    deg = slope_degrees(east, south)
    sec = sector_of(east, south)
    print(f"block {w}x{h} px at zoom {SCENE_ZOOM}: elevation {elev.min():.0f}..{elev.max():.0f} m")
    for lo, hi in ((0, 30), (30, 35), (35, 40), (40, 45), (45, 90)):
        share = ((deg >= lo) & (deg < hi)).mean() * 100
        print(f"  slope {lo:>2}-{hi:<2} deg: {share:5.1f} %")
    steep = deg >= 30
    for i, name in enumerate(SECTORS):
        print(f"  {name:>2}: {((sec == i) & steep).sum() / max(steep.sum(), 1) * 100:5.1f} % of slopes >= 30 deg")
    print(f"  max slope {deg.max():.1f} deg; pixel of the elevations: "
          f"{pixel_metres(13, [lonlat_to_global(6.905, 45.985, 13)[1]])[0]:.1f} m")


def write_bench_data(out):
    """The elevation tile 13/4252/2915 with its one-pixel apron (258 x 258 float32, little endian) and the ground
    size of the pixels of each of its rows (256 float64), for tools/p41-pente/bench-java and bench-rust."""
    os.makedirs(out, exist_ok=True)
    tx, ty = 4252, 2915
    block = dem_mosaic(13, tx - 1, ty - 1, 3, 3)
    window = block[TILE - 1:2 * TILE + 1, TILE - 1:2 * TILE + 1]
    with open(os.path.join(out, "dem-13-4252-2915.f32"), "wb") as f:
        f.write(window.astype("<f4").tobytes())
    res = pixel_metres(13, np.arange(ty * TILE, (ty + 1) * TILE))
    with open(os.path.join(out, "res-13-4252-2915.f64"), "wb") as f:
        f.write(res.astype("<f8").tobytes())
    print(f"wrote {out}: 258x258 elevations {window.min():.0f}..{window.max():.0f} m, "
          f"pixel {res[0]:.3f}..{res[-1]:.3f} m")


def clip_ring(ring, x0, y0, x1, y1):
    """Sutherland-Hodgman clip of one ring to a rectangle (a concave ring may leave edges along the border: harmless
    for an even-odd fill)."""
    def clip(points, inside, cross):
        out = []
        for i, cur in enumerate(points):
            prev = points[i - 1]
            if inside(cur):
                if not inside(prev):
                    out.append(cross(prev, cur))
                out.append(cur)
            elif inside(prev):
                out.append(cross(prev, cur))
        return out

    def at_x(x):
        return lambda a, b: (x, a[1] + (b[1] - a[1]) * (x - a[0]) / (b[0] - a[0]))

    def at_y(y):
        return lambda a, b: (a[0] + (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]), y)

    pts = list(ring)
    for inside, cross in ((lambda p: p[0] >= x0, at_x(x0)), (lambda p: p[0] <= x1, at_x(x1)),
                          (lambda p: p[1] >= y0, at_y(y0)), (lambda p: p[1] <= y1, at_y(y1))):
        if not pts:
            break
        pts = clip(pts, inside, cross)
    return pts


def write_zone_bench_data(out, countries_path):
    """The outline of France cut to the zoom 8 cell that holds the border at Le Tour (global pixels of zoom 14), for
    the zone mask of the benches: the app would cut a country once per zoom 8 cell, then each tile from its cell."""
    data = json.load(open(countries_path))
    rings = next(geojson_rings(f["geometry"]) for f in data["features"] if f["properties"]["A3"] == "FRA")
    # The tile of the outline's point nearest to Col de Balme, so that the border crosses it.
    lon, lat = min((pt for ring in rings for pt in ring), key=lambda p: (p[0] - 6.997) ** 2 + (p[1] - 46.028) ** 2)
    gx, gy = lonlat_to_global(lon, lat, 14)
    gx, gy = gx + 40.0, gy + 40.0  # the point is then well inside the tile
    tx, ty = int(gx // TILE), int(gy // TILE)
    cell = TILE * 64
    cx0, cy0 = (gx // cell) * cell, (gy // cell) * cell
    pieces = []
    for ring in rings:
        pts = [lonlat_to_global(lon, lat, 14) for lon, lat in ring]
        piece = clip_ring(pts, cx0, cy0, cx0 + cell, cy0 + cell)
        if len(piece) >= 3:
            pieces.append(piece)
    values = [float(len(pieces))]
    for piece in pieces:
        values.append(float(len(piece)))
        for x, y in piece:
            values += [x - tx * TILE, y - ty * TILE]  # pixels of the tile 14/tx/ty
    with open(os.path.join(out, "zone-14-FRA.f64"), "wb") as f:
        f.write(struct.pack(f"<{len(values)}d", *values))
    print(f"wrote zone-14-FRA.f64: tile 14/{tx}/{ty}, {len(pieces)} rings, "
          f"{sum(len(p) for p in pieces)} points in its zoom 8 cell")


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return
    cmd = sys.argv[1]
    if cmd == "stats":
        stats()
    elif cmd == "bench-data":
        write_bench_data(sys.argv[2])
        zones = os.environ.get("TOOLMAP_ZONE_CACHE", os.path.expanduser("~/.cache/toolmap/zones"))
        write_zone_bench_data(sys.argv[2], os.path.join(zones, "countries-maritime-100m.geo.json"))
    elif cmd == "images":
        import preview_images  # noqa: E402 (same folder)
        preview_images.draw_all(sys.argv[2])
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
