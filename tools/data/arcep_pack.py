#!/usr/bin/env python3
"""Packs the coverage maps of the ARCEP into tiles of classes at zoom 12 (P41.12.7, spec docs/specs/calques-donnees.md
§ 4.5, ADR-173). Input: one GeoTIFF per operator and use, made by gdal_rasterize on the grid of the tiles (EPSG:3857,
256 cases per tile, values 0 none, 1 limitée, 2 bonne, 3 très bonne). Output: `arcep-index.bin.gz` (where each tile
is) and `arcep-tuiles.bin` (the tiles), read by range by the application.

Index, big-endian: "TMAR", version 1, zoom, number of layers, 0; x0, y0, nx, ny (u16); the date of the maps (10 ASCII
bytes, AAAA-MM-JJ); the names of the layers (u16 length, UTF-8, separated by commas); then for each tile, row by row
from (x0, y0), its offset (u64) and length (u32) in the tiles file, length 0 when the tile has no coverage.
Tile: zlib of the layers one after the other, each 256 × 256 cases of 2 bits, four cases a byte, first case in the
high bits, rows from the north.
Usage: arcep_pack.py <date> <out dir> <name>=<tif> ... (orange-voix, orange-internet, sfr-voix … free-internet;
« Tous les réseaux » are made here, the best class of the four operators); arcep_pack.py area <tif> prints the ground
area of each class, for the check against the GeoPackage."""
import gzip
import struct
import sys
import zlib

import numpy as np

TILE = 256
ZOOM = 12
MAGIC = b"TMAR"
VERSION = 1
# Pixel side of the grid at zoom 12, in metres of EPSG:3857.
EARTH = 20037508.342789244
RES = 2 * EARTH / (TILE << ZOOM)
# The four operators, in the order of the layers, then « Tous les réseaux ».
OPERATORS = ["orange", "sfr", "bouygues", "free"]
USES = ["voix", "internet"]


def layer_names():
    return [f"{op}-{use}" for op in OPERATORS + ["tous"] for use in USES]


def pack_plane(plane):
    """256 × 256 classes (0 to 3) into 16 384 bytes, four cases a byte, first case in the high bits."""
    flat = np.asarray(plane, dtype=np.uint8).reshape(-1, 4) & 3
    return (flat[:, 0] << 6 | flat[:, 1] << 4 | flat[:, 2] << 2 | flat[:, 3]).astype(np.uint8).tobytes()


def unpack_plane(data):
    raw = np.frombuffer(data, dtype=np.uint8)
    return np.stack([raw >> 6 & 3, raw >> 4 & 3, raw >> 2 & 3, raw & 3], axis=1).reshape(TILE, TILE)


def pack_tile(planes):
    """The blob of one tile, or b"" when no layer has coverage there."""
    if not any(np.any(p) for p in planes):
        return b""
    return zlib.compress(b"".join(pack_plane(p) for p in planes), 9)


def unpack_tile(blob, layers):
    raw = zlib.decompress(blob)
    size = TILE * TILE // 4
    return [unpack_plane(raw[i * size:(i + 1) * size]) for i in range(layers)]


def with_all(planes):
    """The 8 layers (operator × use) followed by « Tous les réseaux » for each use: the best class of the four."""
    return list(planes) + [np.maximum.reduce([planes[2 * i + u] for i in range(len(OPERATORS))]) for u in range(2)]


def index_bytes(date, names, x0, y0, nx, ny, entries):
    head = MAGIC + struct.pack(">BBBBHHHH", VERSION, ZOOM, len(names), 0, x0, y0, nx, ny)
    label = ",".join(names).encode()
    body = b"".join(struct.pack(">QI", offset, length) for offset, length in entries)
    return head + date.encode("ascii") + struct.pack(">H", len(label)) + label + body


def tile_of(mx, my):
    """The tile (x, y) at zoom 12 holding the point (mx, my) of EPSG:3857."""
    return int((mx + EARTH) // (RES * TILE)), int((EARTH - my) // (RES * TILE))


def pack(date, out_dir, rasters, read_band):
    """Writes the two files; `read_band(raster, row)` gives the 256 rows of tiles row `row` of a raster as an array
    (rows, columns). Returns (tiles with coverage, bytes of the tiles)."""
    x0, y0, nx, ny = rasters["grid"]
    names = layer_names()
    entries = []
    offset = 0
    with open(f"{out_dir}/arcep-tuiles.bin", "wb") as tiles:
        for row in range(ny):
            bands = [read_band(r, row) for r in rasters["layers"]]
            for col in range(nx):
                planes = with_all([b[:, col * TILE:(col + 1) * TILE] for b in bands])
                blob = pack_tile(planes)
                tiles.write(blob)
                entries.append((offset if blob else 0, len(blob)))
                offset += len(blob)
    with gzip.open(f"{out_dir}/arcep-index.bin.gz", "wb", 9) as index:
        index.write(index_bytes(date, names, x0, y0, nx, ny, entries))
    return sum(1 for _, n in entries if n), offset


def area_by_class(classes, top_my):
    """Ground area in m² of each class (0 to 3) of a grid of rows from the north whose top edge is at `top_my`
    (EPSG:3857): a case covers (RES × cos φ)² at the latitude φ of its row."""
    rows = np.arange(classes.shape[0])
    my = top_my - (rows + 0.5) * RES
    lat = np.arctan(np.sinh(my / EARTH * np.pi))
    side = RES * np.cos(lat)
    area = np.zeros(4)
    for value in range(4):
        area[value] = float(np.sum((classes == value).sum(axis=1) * side * side))
    return area


def main(argv):
    from osgeo import gdal  # only on the runner of the workflow

    gdal.UseExceptions()
    if argv[1] == "area":
        d = gdal.Open(argv[2])
        area = area_by_class(d.GetRasterBand(1).ReadAsArray(), d.GetGeoTransform()[3])
        print(" ".join(f"{a:.0f}" for a in area))
        return
    date, out_dir, pairs = argv[1], argv[2], argv[3:]
    if len(pairs) != 2 * len(OPERATORS):
        raise SystemExit(f"{len(pairs)} rasters, {2 * len(OPERATORS)} expected")
    datasets = [gdal.Open(p.split("=", 1)[1]) for p in pairs]
    first = datasets[0]
    ox, px, _, oy, _, py = first.GetGeoTransform()
    if abs(px - RES) > 1e-6 or abs(py + RES) > 1e-6:
        raise SystemExit(f"pixel {px} × {py}, {RES} expected")
    x0, y0 = tile_of(ox + RES / 2, oy - RES / 2)
    nx, ny = first.RasterXSize // TILE, first.RasterYSize // TILE
    for d in datasets:
        if d.GetGeoTransform() != first.GetGeoTransform() or (d.RasterXSize, d.RasterYSize) != (
                first.RasterXSize, first.RasterYSize):
            raise SystemExit("the rasters are not on the same grid")

    def read_band(d, row):
        return d.GetRasterBand(1).ReadAsArray(0, row * TILE, nx * TILE, TILE)

    count, size = pack(date, out_dir, {"grid": (x0, y0, nx, ny), "layers": datasets}, read_band)
    print(f"{nx} × {ny} tiles from ({x0}, {y0}), {count} with coverage, {size} bytes")


if __name__ == "__main__":
    main(sys.argv)
