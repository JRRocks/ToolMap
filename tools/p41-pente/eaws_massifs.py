#!/usr/bin/env python3
"""Builds core/src/main/resources/massifs-fr.bin from the EAWS regions of France (P41.1.7.1, spec § 5.7).

Source: https://gitlab.com/eaws/eaws-regions, public/micro-regions/FR_micro-regions.geojson.json, CC0 1.0. The
massifs of Météo-France are FR-01 to FR-74, the numbers of the BRA API. Only the regions in force are kept (no
end_date).

Format (all integers little-endian unless varint; the whole file gzip-compressed):
  "TMMS" magic, version byte 1, massif count (varint)
  per massif: number (varint), polygon count (varint)
    per polygon: ring count (varint), the outer ring first
      per ring: point count (varint), then the points as zigzag varints of their difference to the previous point of
      the ring (the first to 0, 0), longitude then latitude, in millionths of a degree.
Usage: python3 -I tools/p41-pente/eaws_massifs.py <FR_micro-regions.geojson.json> <out.bin>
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


def main(src, dst):
    features = json.load(open(src, encoding="utf-8"))["features"]
    current = [f for f in features if not f["properties"].get("end_date")]
    current.sort(key=lambda f: f["properties"]["id"])
    out = bytearray(b"TMMS")
    out.append(1)
    varint(len(current), out)
    points = 0
    for f in current:
        number = int(f["properties"]["id"].split("-")[1])
        geometry = f["geometry"]
        polygons = geometry["coordinates"] if geometry["type"] == "MultiPolygon" else [geometry["coordinates"]]
        varint(number, out)
        varint(len(polygons), out)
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
    data = gzip.compress(bytes(out), compresslevel=9, mtime=0)
    open(dst, "wb").write(data)
    print(f"{len(current)} massifs, {points} points, {len(out)} bytes, {len(data)} bytes compressed")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
