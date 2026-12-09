"""Elevation tiles of a zone for « Enregistrer une zone » (spec docs/specs/relief-soleil-vue.md, § 9; questions 10, 11).

The row of the maps drawn in an elevation band (« Altitudes (pour IGN Pentes (montagne)) », P20) asks for the
Terrarium tiles of the zone at zooms 1 to 13; the row of the relief tools (« Altitudes (soleil, vue) ») asks for the
zone grown by the band of each zoom: 13 by 3 km, 12 by 6 km, 11 by 12 km, 10 by 30 km, 9 by 60 km. Both read the same
source, so a tile both ask for is fetched and counted once. Tiles are counted as TilePlanner.count does for a
rectangle (TileMath.tileAt of its corners), the margins as the render of the session « sortie » grows its zone.

    python3 -I tools/relief/zone_tiles.py [west south east north]

Without arguments: the zone of images 07c to 07e of the session « sortie » and 26 to 31 of this one (10 x 10 km).
"""

import math
import sys

MAX_LAT = 85.0511287798
BANDS = [(13, 3.0), (12, 6.0), (11, 12.0), (10, 30.0), (9, 60.0)]
MAPS_ZOOMS = range(1, 14)
TILE_BYTES = 124 * 1024  # a Terrarium tile of mountains (124 to 149 Kio, spec § 10)
MAP_GUESS = 20_000  # what the app guesses today without stored tiles (TilePlanner.DEFAULT_TILE_BYTES)
SORTIE_ZONE = (6.826288, 45.909449, 6.955427, 45.999432)  # tools/sortie/zone.json of the session « sortie »


def tile_at(lon, lat, z):
    """TileMath.tileAt: the tile of a point at a zoom."""
    n = 2 ** z
    lat = max(-MAX_LAT, min(MAX_LAT, lat))
    x = math.floor((lon + 180.0) / 360.0 * n)
    r = math.radians(lat)
    y = math.floor((1 - math.asinh(math.tan(r)) / math.pi) / 2 * n)
    return min(max(x, 0), n - 1), min(max(y, 0), n - 1)


def rectangle(west, south, east, north, z):
    x0, y0 = tile_at(west, north, z)
    x1, y1 = tile_at(east, south, z)
    return {(z, x, y) for x in range(x0, x1 + 1) for y in range(y0, y1 + 1)}


def grown(west, south, east, north, km):
    middle = math.radians((north + south) / 2)
    d_lat = km * 1000 / 111_132.0
    d_lon = km * 1000 / (111_320.0 * math.cos(middle))
    return west - d_lon, south - d_lat, east + d_lon, north + d_lat


def for_maps(zone):
    return set().union(*(rectangle(*zone, z) for z in MAPS_ZOOMS))


def for_tools(zone):
    return set().union(*(rectangle(*grown(*zone, km), z) for z, km in BANDS))


def mb(tiles, size=TILE_BYTES):
    return "%.1f Mo" % (tiles * size / 1e6)


def main(args):
    zone = tuple(float(a) for a in args) if args else SORTIE_ZONE
    west, south, east, north = zone
    middle = math.radians((north + south) / 2)
    print("zone %.2f x %.2f km" % ((east - west) * 111.32 * math.cos(middle), (north - south) * 111.132))
    maps, tools = for_maps(zone), for_tools(zone)
    print("zoom  maps  tools  both")
    for z in MAPS_ZOOMS:
        count = lambda tiles: sum(1 for t in tiles if t[0] == z)
        print("%4d %5d %6d %5d" % (z, count(maps), count(tools), count(maps & tools)))
    print("maps row: %d tiles, %s (today's guess: %s)" % (len(maps), mb(len(maps)), mb(len(maps), MAP_GUESS)))
    print("tools alone: %d tiles, %s" % (len(tools), mb(len(tools))))
    print("both rows ask for %d of the same tiles; %d different tiles, %s" % (
        len(maps & tools), len(maps | tools), mb(len(maps | tools))))
    print("question 10 a, the row of the tools adds: %d tiles, %s" % (len(tools - maps), mb(len(tools - maps))))


if __name__ == "__main__":
    main(sys.argv[1:])
