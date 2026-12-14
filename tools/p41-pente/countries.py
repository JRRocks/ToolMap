#!/usr/bin/env python3
"""Builds core/src/main/resources/countries-100m.bin, the country contours of the zones (P41.2.2, spec § 6.2).

Source: the npm package @geo-maps/countries-maritime-100m 0.6.0 (map.geo.json), countries of the world at 100 m
derived from OpenStreetMap, data under ODbL 1.0: « © contributeurs OpenStreetMap (ODbL) ». Each feature has its ISO
3166 alpha-3 code (property A3).

Format (integers are varints; each country's block is gzip-compressed on its own, so one country is read alone):
  "TMCO" magic, version byte 2, the byte length of the index (varint), then the index:
    country count (varint), then per country in code order: the code (3 ASCII bytes), the byte length of its block
    (varint), its bounding box as zigzag varints in millionths of a degree (west, south, east, north: the countries
    nearest the centre of the map are found without reading every contour)
  then the blocks, in the same order; inside a block:
    polygon count (varint)
      per polygon: ring count (varint), the outer ring first
        per ring: point count (varint), then the points as zigzag varints of their difference to the previous point of
        the ring (the first to 0, 0), longitude then latitude, in millionths of a degree.
Usage: python3 -I tools/p41-pente/countries.py <map.geo.json> <out.bin>
"""
import gzip
import json
import sys


def varint(n, out):
    while True:
        b = n & 0x7F
        n >>= 7
        if n:
            out.append(b | 0x80)
        else:
            out.append(b)
            return


def zigzag(n):
    return (n << 1) ^ (n >> 63)


def block(geometry):
    polygons = geometry["coordinates"] if geometry["type"] == "MultiPolygon" else [geometry["coordinates"]]
    out = bytearray()
    varint(len(polygons), out)
    points = 0
    for polygon in polygons:
        varint(len(polygon), out)
        for ring in polygon:
            # GeoJSON closes each ring with its first point: kept out, the reader closes the ring itself.
            if ring[0] == ring[-1]:
                ring = ring[:-1]
            varint(len(ring), out)
            px = py = 0
            for lon, lat in ring:
                x, y = round(lon * 1e6), round(lat * 1e6)
                varint(zigzag(x - px), out)
                varint(zigzag(y - py), out)
                px, py = x, y
            points += len(ring)
    xs = [lon for polygon in polygons for lon, _ in polygon[0]]
    ys = [lat for polygon in polygons for _, lat in polygon[0]]
    box = [round(min(xs) * 1e6), round(min(ys) * 1e6), round(max(xs) * 1e6), round(max(ys) * 1e6)]
    return gzip.compress(bytes(out), compresslevel=9, mtime=0), points, box


def main(src, dst):
    features = json.load(open(src, encoding="utf-8"))["features"]
    countries = {}
    for f in features:
        code = f["properties"]["A3"]
        if len(code) != 3 or not code.isascii() or not code.isupper():
            raise SystemExit(f"Unexpected code {code!r}")
        if code in countries:
            raise SystemExit(f"Two features for {code}")
        countries[code] = f["geometry"]
    blocks = []
    points = 0
    for code in sorted(countries):
        data, n, box = block(countries[code])
        blocks.append((code, data, box))
        points += n
    index = bytearray()
    varint(len(blocks), index)
    for code, data, box in blocks:
        index += code.encode("ascii")
        varint(len(data), index)
        for v in box:
            varint(zigzag(v), index)
    out = bytearray(b"TMCO")
    out.append(2)
    varint(len(index), out)
    out += index
    for _, data, _ in blocks:
        out += data
    open(dst, "wb").write(out)
    print(f"{len(blocks)} countries, {points} points, {len(out)} bytes")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
