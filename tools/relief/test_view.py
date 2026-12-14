"""Checks of view.py, the viewshed and the line of sight of the previews (P41.5).

1. Orientation, on a synthetic relief defined in latitude and longitude (so independent of the pixel conventions of
   view.py): a wall 1 km from the observer in a given direction hides what is behind it and nothing else, for both
   calculations. Catches an azimuth counted the wrong way, x and y swapped, a y axis going north, or a wrong passage
   from the polar result to the map.
2. Elevation tiles: the highest elevation within 300 m of known summits is close to their official altitude (a tile
   read with its rows upside down, or shifted, would put the summits elsewhere).
3. Same verdict: for random points P around the summit A, the top of the relief at the Brévent (and two more, in the
   town and on a slope), the viewshed at P and the line of sight from A to P say the same thing (visible or not). Their samples differ (nearest
   ray, coarser zoom beyond 2.5 km, one sample per pixel instead of every 5 m), so a point that one sees and the other
   does not is accepted only when its margin is under TOLERANCE_M, which also stays under the precision of the
   elevations (SRTM, a few metres).
4. The rounded summit: from the top of the Brévent, what each near-field rule and the known altitude change (visible
   share of the 5 km disc, Chamonix seen or not, same verdict as the line of sight with the same rule, time); then the
   observer of the previews (the Brévent waypoint, 2 525 m): same verdict, and the town centre seen.

Usage: test_view.py <dem cache>   (exit code 1 when a check fails)
"""
import math
import os
import sys
import time

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dem as D  # noqa: E402
import view as V  # noqa: E402

TOLERANCE_M = 8.0          # previews' settings: zoom 12 beyond 2.5 km, 2 880 rays
FINE_TOLERANCE_M = 2.0     # same zoom as the line of sight, finer rays
failures = []


def check(ok, message):
    print(("ok    " if ok else "FAIL  ") + message)
    if not ok:
        failures.append(message)


# --- 1. Orientation on a synthetic relief.
LAT0, LON0 = 45.9, 6.9


def offset(east, north):
    """Longitude and latitude of the point east and north (m) of (LON0, LAT0), on the sphere."""
    lat = LAT0 + math.degrees(north / D.R_EARTH)
    lon = LON0 + math.degrees(east / (D.R_EARTH * math.cos(math.radians(LAT0))))
    return lon, lat


class WallRelief:
    """Flat ground at 1 000 m with a wall 60 m high, 120 m thick and 800 m wide, centred 1 km from (LON0, LAT0) in the
    direction az_deg (from the north, clockwise). Same interface as dem.Dem."""

    def __init__(self, az_deg):
        self.az = math.radians(az_deg)

    def sample(self, z, px, py):
        px, py = np.asarray(px, dtype=np.float64), np.asarray(py, dtype=np.float64)
        n = 256.0 * 2 ** z
        lon = px / n * 360.0 - 180.0
        lat = np.degrees(np.arctan(np.sinh(np.pi * (1.0 - 2.0 * py / n))))
        north = np.radians(lat - LAT0) * D.R_EARTH
        east = np.radians(lon - LON0) * D.R_EARTH * math.cos(math.radians(LAT0))
        along = east * math.sin(self.az) + north * math.cos(self.az)
        across = east * math.cos(self.az) - north * math.sin(self.az)
        wall = (np.abs(along - 1000.0) <= 60.0) & (np.abs(across) <= 400.0)
        return np.where(wall, 1060.0, 1000.0)


def pixel(east, north):
    return D.lonlat_to_px(*offset(east, north), 13)


for wall_az in (0.0, 30.0, 90.0, 135.0, 200.0, 290.0):
    relief = WallRelief(wall_az)
    ox, oy = pixel(0.0, 0.0)
    polar = V.viewshed(relief, ox, oy, eye=1.7, radius=5000.0)
    for rel, dist, expected in ((0.0, 2000.0, False), (0.0, 600.0, True), (90.0, 2000.0, True),
                                (180.0, 2000.0, True), (270.0, 2000.0, True), (8.0, 3000.0, False)):
        a = math.radians(wall_az + rel)
        x, y = pixel(dist * math.sin(a), dist * math.cos(a))
        seen_vs = bool(V.clearance(polar, [x], [y], [1000.0], 1.7)[0] >= 0.0)
        seen_los = V.line_of_sight(relief, ox, oy, x, y)["clearance"] >= 0.0
        what = "visible" if expected else "hidden"
        check(seen_vs == expected and seen_los == expected,
              f"wall at {wall_az:5.1f} deg: point at {(wall_az + rel) % 360:5.1f} deg, {dist / 1000:.1f} km is {what} "
              f"(viewshed {seen_vs}, line of sight {seen_los})")

# --- 2. Elevation tiles: known summits (official altitudes, IGN) and the town centre.
dem = D.Dem(sys.argv[1])
# The 30 m relief rounds summits off: a needle such as the Aiguille du Midi comes out 120 m too low.
PLACES = (("Mont Blanc", 45.8326, 6.8652, 4806.0), ("Aiguille du Midi", 45.8786, 6.8874, 3842.0),
          ("Aiguille Verte", 45.9347, 6.9706, 4122.0), ("Le Brévent", 45.9343, 6.8370, 2525.0))
for name, lat, lon, official in PLACES:
    x, y = D.lonlat_to_px(lon, lat, 13)
    r = 300.0 / D.metres_per_px(lat, 13)
    g = dem.levels[13].grid(int(x - r), int(y - r), int(2 * r) + 1, int(2 * r) + 1)
    top = float(np.nanmax(g))
    check(-150.0 <= top - official <= 10.0, f"{name}: highest elevation within 300 m {top:.0f} m, official {official:.0f} m")
town = float(dem.sample(13, *[[c] for c in D.lonlat_to_px(6.8694, 45.9237, 13)])[0])
check(abs(town - 1035.0) <= 25.0, f"Chamonix town centre: {town:.0f} m, official about 1 035 m")


# --- 3. Same verdict from the viewshed and the line of sight, random points.
def summit_observer():
    """The top of the relief at the Brévent: the highest z13 pixel near (6.835, 45.934). The observer of the first
    previews; they now start from the Brévent waypoint (part 4)."""
    bx, by = D.lonlat_to_px(6.835, 45.934, 13)
    g = dem.levels[13].grid(int(bx) - 110, int(by) - 110, 220, 220)
    j, i = np.unravel_index(np.nanargmax(g), g.shape)
    return int(bx) - 110 + i + 0.5, int(by) - 110 + j + 0.5


OBSERVERS = (("top of the relief at the Brévent (A)", summit_observer()),
             ("town centre", D.lonlat_to_px(6.8694, 45.9237, 13)),
             ("slope south-west of the town", D.lonlat_to_px(6.852, 45.915, 13)))
SETTINGS = (("previews' settings", {}, TOLERANCE_M),
            ("zoom 13 everywhere, 2 samples per pixel, 5 760 rays",
             {"bands": ((60000.0, 13),), "per_px": 2, "rays": 5760}, FINE_TOLERANCE_M))
rng = np.random.default_rng(41)
for label, (ox, oy) in OBSERVERS:
    cell = D.metres_per_px(D.px_to_lonlat(ox, oy, 13)[1], 13)
    n = 1500
    r = 5000.0 * np.sqrt(rng.uniform(0.0, 1.0, n)) / cell          # uniform over the disc
    a = rng.uniform(0.0, 2.0 * math.pi, n)
    xs, ys = ox + r * np.sin(a), oy - r * np.cos(a)
    ground = dem.sample(13, xs, ys)
    by_los = np.array([V.line_of_sight(dem, ox, oy, x, y)["clearance"] for x, y in zip(xs, ys)])
    for name, settings, tolerance in SETTINGS:
        polar = V.viewshed(dem, ox, oy, eye=1.7, radius=5000.0, **settings)
        by_vs = V.clearance(polar, xs, ys, ground, 1.7)
        check(not np.isnan(by_vs).any(), f"{label}, {name}: every point of the 5 km disc has a viewshed value")
        differ = (by_vs >= 0.0) != (by_los >= 0.0)
        # A point the two calculations disagree on must be at the limit for both: within the tolerance of it.
        worst = float(np.max(np.maximum(np.abs(by_los[differ]), np.abs(by_vs[differ])))) if differ.any() else 0.0
        gaps = np.abs(np.clip(by_vs, -500, 500) - np.clip(by_los, -500, 500))
        check(worst <= tolerance,
              f"{label}, {name}: same verdict on {n - int(differ.sum())} of {n} points "
              f"(visible {np.mean(by_los >= 0) * 100:.1f} %); the {int(differ.sum())} others are within {worst:.2f} m "
              f"of the limit for both (tolerance {tolerance} m); margins differ by {np.median(gaps):.2f} m (median)")


# --- 4. The rounded summit: near-field rules and the known altitude.
BREVENT = D.lonlat_to_px(6.8370, 45.9343, 13)          # summit point, as on the map (a waypoint)
BREVENT_ALT = 2525.0                                    # official altitude (IGN); the relief says less
centre = D.lonlat_to_px(6.8694, 45.9237, 13)
cell = D.metres_per_px(45.93, 13)
gy, gx = np.mgrid[-700:701:20, -700:701:20]
inside_town = np.hypot(gx, gy) <= 700
tx, ty = centre[0] + gx[inside_town] / cell, centre[1] + gy[inside_town] / cell
tg = dem.sample(13, tx, ty)
floor = tg < 1100.0                                     # the town on the valley floor, 700 m around its centre
tx, ty, tg = tx[floor], ty[floor], tg[floor]
cg = float(dem.sample(13, [centre[0]], [centre[1]])[0])
RULES = (("every metre near the eye (the rule)", {}),
         ("grid nodes near the eye", {"nodes": True}),
         ("one cell ignored (13 m)", {"skip_m": 13.3}),
         ("ground below the eye ignored within 30 m", {"edge_m": 30.0}),
         ("... within 60 m", {"edge_m": 60.0}),
         ("... within 100 m", {"edge_m": 100.0}),
         ("known altitude, 2 525 m", {"known": BREVENT_ALT}))


def disc_points(ox, oy, n, seed):
    g = np.random.default_rng(seed)
    r = 5000.0 * np.sqrt(g.uniform(0.0, 1.0, n)) / cell
    a = g.uniform(0.0, 2.0 * math.pi, n)
    return ox + r * np.sin(a), oy - r * np.cos(a)


def measure(ox, oy, kw, xs, ys, ground):
    times = []
    for _ in range(3):
        t0 = time.perf_counter()
        polar = V.viewshed(dem, ox, oy, eye=1.7, radius=5000.0, **kw)
        times.append((time.perf_counter() - t0) * 1000.0)
    vs = V.clearance(polar, xs, ys, ground, 1.7)
    los = np.array([V.line_of_sight(dem, ox, oy, x, y, **kw)["clearance"] for x, y in zip(xs, ys)])
    differ = (vs >= 0.0) != (los >= 0.0)
    worst = float(np.max(np.maximum(np.abs(los[differ]), np.abs(vs[differ])))) if differ.any() else 0.0
    town = V.clearance(polar, tx, ty, tg, 1.7)
    c = float(V.clearance(polar, [centre[0]], [centre[1]], [cg], 1.7)[0])
    return {"visible": float(np.mean(vs >= 0.0) * 100), "town": float(np.mean(town >= 0.0) * 100), "centre": c,
            "same": len(xs) - int(differ.sum()), "worst": worst, "ms": float(np.median(times))}


print("From the highest point of the relief near the Brévent (A, 2 474 m; the official summit is 2 525 m):")
ax_, ay_ = summit_observer()
xs, ys = disc_points(ax_, ay_, 1500, 42)
ground = dem.sample(13, xs, ys)
for name, kw in RULES:
    m = measure(ax_, ay_, kw, xs, ys, ground)
    print(f"      {name:42s} visible {m['visible']:5.1f} %, town {m['town']:5.1f} % "
          f"(centre {'seen' if m['centre'] >= 0 else 'hidden'}, {m['centre']:+7.1f} m), same verdict as the line of "
          f"sight on {m['same']} of {len(xs)} (others within {m['worst']:.2f} m), {m['ms']:.0f} ms")
    check(m["worst"] <= TOLERANCE_M, f"{name}: the viewshed and the line of sight apply it alike")

# The previews' observer: the Brévent waypoint, eye on its known altitude.
xs, ys = disc_points(*BREVENT, 1500, 43)
ground = dem.sample(13, xs, ys)
m = measure(*BREVENT, {"known": BREVENT_ALT}, xs, ys, ground)
relief = float(dem.sample(13, [BREVENT[0]], [BREVENT[1]])[0])
check(m["worst"] <= TOLERANCE_M,
      f"the Brévent waypoint ({BREVENT_ALT:.0f} m, relief {relief:.0f} m): same verdict on {m['same']} of {len(xs)} "
      f"points (visible {m['visible']:.1f} %), the others within {m['worst']:.2f} m of the limit")
check(m["centre"] >= 0.0 and m["town"] >= 90.0,
      f"the Brévent waypoint: Chamonix seen (centre {m['centre']:+.1f} m, {m['town']:.1f} % of the town)")

print("all checks passed" if not failures else f"{len(failures)} check(s) failed")
sys.exit(1 if failures else 0)
