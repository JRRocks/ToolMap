"""Elevation tiles of a zone for « Enregistrer une zone » (spec docs/specs/relief-soleil-vue.md, § 9; questions 10, 11).

The row of the maps drawn in an elevation band (« Altitudes (pour IGN Pentes (montagne)) », P20) asks for the
Terrarium tiles of the zone at zooms 1 to 13; the row of the relief tools (« Altitudes (soleil, vue) ») asks for the
zone grown by the band of each zoom: 13 by 3 km, 12 by 6 km, 11 by 12 km, 10 by 30 km, 9 by 60 km. Both read the same
source, so a tile both ask for is fetched and counted once. Tiles are counted as TilePlanner.count does for a
rectangle (TileMath.tileAt of its corners), the margins as the render of the session « sortie » grows its zone.

The totals of the panel add the two maps of the renders (IGN Pentes (montagne) from zoom 1, OpenTopoMap from zoom 0,
both up to the « Zoom maximal » of 15) at 20 kB a tile, what the app guesses for a source with fewer than 20 stored
tiles to average (ZoneEstimator, MIN_SAMPLE); an elevation tile weighs 124 Kio as P41.4.6 proposes (spec § 9), 20 kB
in the app today. Mo are 10^6 bytes, as the app writes them (formatBytes).

    python3 -I tools/relief/zone_tiles.py [west south east north]
    python3 -I tools/relief/zone_tiles.py --draw

Without arguments: the zone of images 07c to 07e of the session « sortie » and 26 to 32 of this one (10 x 10 km).
With --draw: the tiles of the relief tools for 400 zones of 10 x 10 km and for 400 points drawn at random in the Alps
(latitude 45.5 to 46.5, longitude 6 to 8; seeds 1 and 2), the counts of spec § 9.
"""

import math
import random
import statistics
import sys

MAX_LAT = 85.0511287798
BANDS = [(13, 3.0), (12, 6.0), (11, 12.0), (10, 30.0), (9, 60.0)]
MAPS_ZOOMS = range(1, 14)
TILE_BYTES = 124 * 1024  # an elevation tile as P41.4.6 proposes: the smallest mountain tile measured (spec § 9)
TILE_BYTES_MAX = 149 * 1024  # the largest measured (spec § 9)
MAP_GUESS = 20_000  # what the app guesses today without stored tiles (TilePlanner.DEFAULT_TILE_BYTES)
MAPS = [("IGN Pentes (montagne)", 1), ("OpenTopoMap", 0)]  # the maps of the renders and their first zoom
MAX_ZOOM = 15  # « Zoom maximal » of the renders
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


def map_tiles(zone, first):
    """The tiles of a map row: the zone at each zoom from the first of the map to the « Zoom maximal »."""
    return len(set().union(*(rectangle(*zone, z) for z in range(first, MAX_ZOOM + 1))))


def mb(size, digits=1):
    return "%.*f Mo" % (digits, size / 1e6)


def panel(zone):
    """The totals of the panel: today, image 07d of the session « sortie », then with P41.4.6, without and with
    « Altitudes (soleil, vue) » (question 10, a or b: the same total)."""
    maps = {name: map_tiles(zone, first) for name, first in MAPS}
    for name, tiles in maps.items():
        print("%s: %d tiles, %s (20 kB a tile)" % (name, tiles, mb(tiles * MAP_GUESS)))
    ign, tools = for_maps(zone), for_tools(zone)
    n = sum(maps.values())
    base = n * MAP_GUESS
    totals = [
        ("today, the app (07c of « sortie », 27)", n + len(ign), base + len(ign) * MAP_GUESS),
        ("07d of « sortie »: today, plus « Altitudes (soleil, vue) » on a source of its own", n + len(ign) + len(tools),
         base + len(ign) * MAP_GUESS + len(tools) * TILE_BYTES),
        ("P41.4.6, « Altitudes (soleil, vue) » unchecked (07e of « sortie »)", n + len(ign),
         base + len(ign) * TILE_BYTES),
        ("P41.4.6, « Altitudes (soleil, vue) » checked (question 10 a or b: 28, 29)", n + len(ign | tools),
         base + len(ign | tools) * TILE_BYTES),
    ]
    for label, tiles, size in totals:
        print("total, %s: %d tiles, %s" % (label, tiles, mb(size)))
    heavier = len(ign) * (TILE_BYTES - MAP_GUESS)
    twice = len(ign & tools) * TILE_BYTES
    change = totals[3][2] - totals[1][2]
    print("from 07d to question 10: %+d tiles, %s%s: the %d tiles of « Altitudes (pour IGN Pentes) » at 124 Kio "
          "instead of 20 kB, +%s; the %d tiles 07d counts twice, -%s" % (
              totals[3][1] - totals[1][1], "+" if change > 0 else "", mb(change, 2),
              len(ign), mb(heavier, 2), len(ign & tools), mb(twice, 2)))
    print("« Altitudes (soleil, vue) » adds to the total of P41.4.6: %d tiles, %s" % (
        totals[3][1] - totals[2][1], mb(totals[3][2] - totals[2][2])))


def square(lat, lon, km):
    """A zone of km x km around a point."""
    d_lat = km / 2 * 1000 / 111_132.0
    d_lon = km / 2 * 1000 / (111_320.0 * math.cos(math.radians(lat)))
    return lon - d_lon, lat - d_lat, lon + d_lon, lat + d_lat


def draw(count=400):
    """Where a zone falls in the grid of tiles changes their number: 400 zones and 400 points at random in the Alps."""
    for label, seed, km in [("zones of 10 x 10 km", 1, 10.0), ("points", 2, 0.0)]:
        rng = random.Random(seed)
        counts = []
        for _ in range(count):
            lat = 45.5 + rng.random()
            lon = 6 + 2 * rng.random()
            zone = square(lat, lon, km) if km else (lon, lat, lon, lat)
            counts.append(len(for_tools(zone)))
        low, middle, high = min(counts), statistics.median(counts), max(counts)
        print("%d %s: %d to %d tiles, median %g; at 124 Kio a tile %s to %s (median %s), at 149 Kio up to %s" % (
            count, label, low, high, middle, mb(low * TILE_BYTES), mb(high * TILE_BYTES), mb(middle * TILE_BYTES),
            mb(high * TILE_BYTES_MAX)))


def main(args):
    if args == ["--draw"]:
        draw()
        return
    zone = tuple(float(a) for a in args) if args else SORTIE_ZONE
    west, south, east, north = zone
    middle = math.radians((north + south) / 2)
    print("zone %.2f x %.2f km" % ((east - west) * 111.32 * math.cos(middle), (north - south) * 111.132))
    maps, tools = for_maps(zone), for_tools(zone)
    print("zoom  maps  tools  both")
    for z in MAPS_ZOOMS:
        count = lambda tiles: sum(1 for t in tiles if t[0] == z)
        print("%4d %5d %6d %5d" % (z, count(maps), count(tools), count(maps & tools)))
    print("« Altitudes (pour IGN Pentes) »: %d tiles, %s (today's guess: %s)" % (
        len(maps), mb(len(maps) * TILE_BYTES), mb(len(maps) * MAP_GUESS)))
    print("« Altitudes (soleil, vue) » alone: %d tiles, %s" % (len(tools), mb(len(tools) * TILE_BYTES)))
    print("both rows ask for %d of the same tiles; %d different tiles, %s" % (
        len(maps & tools), len(maps | tools), mb(len(maps | tools) * TILE_BYTES)))
    print("question 10 a, « Altitudes (soleil, vue) » adds: %d tiles, %s" % (
        len(tools - maps), mb(len(tools - maps) * TILE_BYTES)))
    if not args:
        panel(zone)


if __name__ == "__main__":
    main(sys.argv[1:])
