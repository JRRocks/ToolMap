"""Invented quiet zones and the example route of the previews, as screen pixels of real captures; the script gives
their coordinates, lengths, climb (Terrarium relief, grids of build_captures.py), walking time (DIN 33466: 4 km/h,
300 m/h up, 500 m/h down; the longer of the two plus half the shorter) and the distances an app sheet would show
(great circle from the GPS position of the emulator, as Geodesy.distance and Geodesy.bearing).
The zones are NOT the zones of Biodiv'Sports (not reachable from the session): they only show the drawing.

- « Rando Hiver » near Argentière (rando-hiver-z14-*, 1:84,059, centre 45.97860, 6.95670): the zones of the map,
  of the sheets of the layer and of the alert, and the recording of the alert.
- Chamonix (itineraire-vide.jpg, the map 431 px higher than carte-position-eteinte.jpg, 1:21,036): the route of the
  editor and its zone, in the pixels of itineraire-vide.
- Chamonix at 1:42,071 (carte.jpg): the zones of the map and of the sheets of the layer, also on the favourite
  « Couverture » (carte-position-eteinte.jpg); the « Rando Hiver » zones and track above give only numbers since
  2026-12-09 (no image on the SCAN 25).
- L'Alpe d'Huez (fiche-waypoint.jpg, 1:10,674): the zone whose sheet is open.

Usage: route_zones.py <grids dir>  (writes <grids dir>/route.json)
"""
import json, math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from capgeo import load_grid, sample
from build_captures import VIEWS, georef, screen_to_lonlat, lonlat_to_screen

GRIDS = sys.argv[1]
# The emulator's GPS: at the centre of Chamonix when waypoint-fiche-menu.jpg was taken (its sheet gives « 5,21 km,
# cap 164° S » to the Aiguille du Midi, found again to the metre below); 112 km from L'Alpe d'Huez when
# fiche-waypoint.jpg was taken: the centre of the places whose figures round to its « 112,0 km, cap 211° SW »
# (± 0.004° of latitude, ± 0.01° of longitude, north-west of Chamonix).
GPS = (45.92370, 6.86940)
GPS_ALPE = (45.95787, 6.80499)
R_EARTH = 6_371_008.8
IV_DY = -431  # itineraire-vide: its map is carte-position-eteinte moved 431 px up

LETOUR_ZONES = [
    dict(id="q1", kind="active", name="Tétras-lyre · Pierre à Bosson", species="Tétras-lyre", months=[12, 1, 2, 3, 4, 5, 6],
         px=[(300, 1250), (380, 1222), (455, 1188), (520, 1168), (585, 1172), (612, 1205), (590, 1240), (520, 1262),
             (455, 1282), (440, 1300), (420, 1325), (360, 1330), (305, 1318), (285, 1285)]),
    dict(id="q3", kind="active", name="Tétras-lyre · Le Planet", species="Tétras-lyre", months=[12, 1, 2, 3, 4, 5, 6],
         px=[(180, 760), (260, 720), (350, 740), (380, 800), (320, 850), (220, 840)]),
    dict(id="q2", kind="off", name="Aigle royal · Péclerey", species="Aigle royal", months=[2, 3, 4, 5, 6, 7],
         px=[(600, 930), (690, 900), (770, 940), (760, 1020), (680, 1050), (610, 1010)]),
    dict(id="r1", kind="rule", name="Réserve naturelle", species=None, months=list(range(1, 13)),
         px=[(480, 1340), (560, 1310), (650, 1330), (700, 1400), (680, 1480), (590, 1500), (520, 1460), (490, 1400)]),
]
# The recording of the alert preview: the walker comes from Argentière and enters the first zone just before the
# centre of the screen, where the map follows its position.
TRACK = [(78, 1198), (110, 1180), (170, 1160), (240, 1150), (310, 1148), (380, 1150), (440, 1158), (495, 1170),
         (540, 1200)]
ALERT_AT = (540, 1200)

# Chamonix, foot of the Brévent (itineraire-vide.jpg, screen pixels of the capture): a chamois zone in the forest
# below « Chemin de la Pierre à Ruskin », which goes on beyond the left edge of the screen. The route follows the ways drawn on the map: from A on « Rue de la Mollard »,
# west to the big road, up « Chemin de la Pierre à Ruskin » through the zone to its end, then the track that climbs
# north (B). The detour leaves the road at the track that crosses it, climbs it to the footpath and follows the
# footpath west to the end of the road: longer by the meadow it goes round.
CH_ZONES = [
    dict(id="c1", kind="active", name="Chamois · Pierre à Ruskin", species="Chamois", months=[12, 1, 2, 3],
         px=[(-60, 650), (20, 642), (36, 646), (48, 652), (60, 664), (72, 676), (82, 690), (84, 704), (76, 724),
             (56, 748), (30, 770), (0, 790), (-60, 800)]),
]
_MOLLARD = [(330, 779), (300, 772), (270, 766), (240, 759), (210, 752), (186, 748)]
_CHEMIN = [(165, 751), (148, 748), (130, 735), (112, 720), (96, 707), (88, 701), (80, 695), (68, 685), (60, 675),
           (50, 660), (41, 646), (34, 636), (27, 623)]
_TRACK_B = [(29, 612), (31, 604), (33, 598)]
CH_ROUTE = _MOLLARD + _CHEMIN + _TRACK_B
CH_DETOUR = _MOLLARD + _CHEMIN[:6] + [(89, 680), (90, 660), (92, 645), (93, 635), (80, 638), (70, 638), (60, 629),
                                      (45, 621), (27, 622)] + _TRACK_B

# Chamonix at 1:42,071 (carte.jpg, the same centre as carte-position-eteinte.jpg at 1:21,036): the zones of the
# quiet-zone layer on the map and under its sheets, also drawn on the map of the favourite « Couverture » (projected
# on carte-position-eteinte.jpg). In the forests of the two slopes, away from the town; the reserve high on the
# Brévent side, out of the view of 1:21,036. With the chamois zone of the route (c1), the four kinds of zones.
CH2_ZONES = [
    dict(id="d1", kind="active", name="Tétras-lyre · Les Plans", species="Tétras-lyre", months=[12, 1, 2, 3, 4, 5, 6],
         px=[(330, 600), (430, 560), (540, 580), (600, 640), (590, 740), (520, 800), (430, 830), (350, 800),
             (300, 720), (300, 650)]),
    dict(id="d3", kind="off", name="Aigle royal · Les Bossons", species="Aigle royal", months=[2, 3, 4, 5, 6, 7],
         px=[(680, 1500), (740, 1470), (800, 1490), (820, 1560), (790, 1630), (720, 1650), (680, 1600)]),
    dict(id="d4", kind="rule", name="Réserve naturelle", species=None, months=list(range(1, 13)),
         px=[(500, 150), (600, 120), (700, 150), (760, 230), (740, 330), (660, 400), (560, 410), (490, 340),
             (480, 240)]),
]

# L'Alpe d'Huez: a black grouse zone in the meadows east of the resort (Rif Nel), whose sheet is open; all its
# edge on the screen.
ALPE_ZONE = dict(id="a1", kind="active", name="Tétras-lyre · Rif Nel", species="Tétras-lyre",
                 months=[12, 1, 2, 3, 4, 5, 6],
                 px=[(770, 560), (900, 520), (1035, 548), (1048, 1160), (960, 1230), (840, 1150), (800, 980),
                     (785, 800)])


def gc_distance(lat1, lon1, lat2, lon2):
    p1, p2 = math.radians(lat1), math.radians(lat2)
    dp, dl = p2 - p1, math.radians(lon2 - lon1)
    a = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return 2 * R_EARTH * math.asin(min(1.0, math.sqrt(a)))


def gc_bearing(lat1, lon1, lat2, lon2):
    p1, p2 = math.radians(lat1), math.radians(lat2)
    dl = math.radians(lon2 - lon1)
    y = math.sin(dl) * math.cos(p2)
    x = math.cos(p1) * math.sin(p2) - math.sin(p1) * math.cos(p2) * math.cos(dl)
    return (math.degrees(math.atan2(y, x)) + 360) % 360


def inside(pt, poly):
    x, y = pt
    c = False
    n = len(poly)
    for i in range(n):
        x1, y1 = poly[i]
        x2, y2 = poly[(i + 1) % n]
        if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1:
            c = not c
    return c


def densify(points, step=2.0):
    out = [points[0]]
    for (x0, y0), (x1, y1) in zip(points, points[1:]):
        n = max(1, int(math.hypot(x1 - x0, y1 - y0) / step))
        for k in range(1, n + 1):
            out.append((x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n))
    return out


def stats(points, view, zones, dy=0):
    info, G = load_grid(GRIDS, view)
    mpp = georef(VIEWS[view])[0]
    pts = densify(points)
    ele = np.array([float(sample(info, G["elev"], view, np.array([x + .5]), np.array([y + .5]), dy=dy)[0, 0])
                    for x, y in pts])
    # Smoothing over ≈ 50 m, as a GPS track would be, before counting the climb.
    k = max(1, round(25 / (2 * mpp)))
    sm = np.convolve(np.pad(ele, k, mode="edge"), np.ones(2 * k + 1) / (2 * k + 1), mode="valid")
    d = np.diff(sm)
    up, down = float(d[d > 0].sum()), float(-d[d < 0].sum())
    length = sum(math.hypot(x1 - x0, y1 - y0) for (x0, y0), (x1, y1) in zip(points, points[1:])) * mpp
    th = length / 4000.0
    tv = up / 300.0 + down / 500.0
    hours = max(th, tv) + min(th, tv) / 2
    crossed = {}
    for z in zones:
        n_in = sum(inside(p, z["px"]) for p in pts)
        if n_in:
            crossed[z["id"]] = round(n_in * 2 * mpp)
    minutes = round(hours * 60)
    return dict(length_m=round(length), up_m=round(up), down_m=round(down), minutes=minutes,
                duration=f"{minutes // 60} h {minutes % 60:02d}" if minutes >= 60 else f"{minutes} min",
                start_ele=round(ele[0]), end_ele=round(ele[-1]), crossed_m=crossed)


def zone_out(z, view, dy=0):
    v = VIEWS[view]
    mpp = georef(v)[0]
    zz = dict(z)
    zz["lonlat"] = [[round(c, 6) for c in screen_to_lonlat(v, x, y - dy)] for x, y in z["px"]]
    a = 0.0
    for (x0, y0), (x1, y1) in zip(z["px"], z["px"][1:] + z["px"][:1]):
        a += x0 * y1 - x1 * y0
    zz["area_ha"] = round(abs(a) / 2 * mpp * mpp / 1e4, 1)
    return zz


def nearest_edge(gps, z, view):
    """The point of the zone's edge nearest to the GPS position (searched in the screen pixels of the view, which keep
    the angles), its distance and bearing from the GPS as an app sheet gives them, and whether the GPS is inside."""
    v = VIEWS[view]
    gx, gy = lonlat_to_screen(v, gps[1], gps[0])
    best = None
    poly = z["px"]
    for (x0, y0), (x1, y1) in zip(poly, poly[1:] + poly[:1]):
        dx, dy = x1 - x0, y1 - y0
        t = max(0.0, min(1.0, ((gx - x0) * dx + (gy - y0) * dy) / (dx * dx + dy * dy)))
        px, py = x0 + t * dx, y0 + t * dy
        d = math.hypot(px - gx, py - gy)
        if best is None or d < best[0]:
            best = (d, px, py)
    _, px, py = best
    lon, lat = screen_to_lonlat(v, px, py)
    return dict(edge_px=[round(px, 1), round(py, 1)], edge_lonlat=[round(lon, 6), round(lat, 6)],
                metres=gc_distance(gps[0], gps[1], lat, lon), bearing=gc_bearing(gps[0], gps[1], lat, lon),
                gps_inside=inside((gx, gy), poly))


out = dict(zones=[zone_out(z, "letour") for z in LETOUR_ZONES], alert_at=ALERT_AT,
           track=dict(px=TRACK, **stats(TRACK, "letour", LETOUR_ZONES)),
           alert_in=[z["id"] for z in LETOUR_ZONES if inside(ALERT_AT, z["px"])], mpp=georef(VIEWS["letour"])[0])
out["ch_zones"] = [zone_out(z, "chamonix", IV_DY) for z in CH_ZONES]
out["ch_route"] = dict(px=CH_ROUTE, **stats(CH_ROUTE, "chamonix", CH_ZONES, IV_DY))
out["ch_detour"] = dict(px=CH_DETOUR, **stats(CH_DETOUR, "chamonix", CH_ZONES, IV_DY))
out["ch_route"]["lonlat"] = [[round(c, 6) for c in screen_to_lonlat(VIEWS["chamonix"], x, y - IV_DY)]
                             for x, y in CH_ROUTE]
# The zones of Chamonix in the pixels of carte.jpg (carte42) and of carte-position-eteinte.jpg (chamonix), the chamois
# zone of the route included.
ch2 = [zone_out(z, "carte42") for z in CH2_ZONES] + [dict(out["ch_zones"][0])]
for z in ch2:
    z["px42"] = [[round(c, 1) for c in lonlat_to_screen(VIEWS["carte42"], lon, lat)] for lon, lat in z["lonlat"]]
    z["px21"] = [[round(c, 1) for c in lonlat_to_screen(VIEWS["chamonix"], lon, lat)] for lon, lat in z["lonlat"]]
out["ch2_zones"] = ch2
out["alpe_zone"] = zone_out(ALPE_ZONE, "alpe")
out["alpe_zone"]["from_gps"] = nearest_edge(GPS_ALPE, ALPE_ZONE, "alpe")
# Checks of the formulas on the two sheets of the captures: « 5,21 km, cap 164° S » to the Aiguille du Midi
# (waypoint-fiche-menu.jpg) and « 112,0 km, cap 211° SW » to the waypoint of fiche-waypoint.jpg.
out["checks"] = dict(midi=[gc_distance(*GPS, 45.87861, 6.88750), gc_bearing(*GPS, 45.87861, 6.88750)],
                     alpe=[gc_distance(*GPS_ALPE, 45.09210, 6.07030), gc_bearing(*GPS_ALPE, 45.09210, 6.07030)],
                     gps=GPS, gps_alpe=GPS_ALPE)
json.dump(out, open(os.path.join(GRIDS, "route.json"), "w"), ensure_ascii=False, indent=1)
print(json.dumps({k: out[k] for k in ("ch_route", "ch_detour", "alert_in", "checks")}, ensure_ascii=False))
print(json.dumps(out["alpe_zone"]["from_gps"]), [(z["id"], z["area_ha"]) for z in out["zones"] + out["ch_zones"]])
