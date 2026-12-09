"""Computed « Réseau mobile » on the views of the real captures (docs/previews/p41-captures, emulator, 1080 × 2400 px
at 420 dpi): the same model as build_reseau.py (reseau2.py), sampled at every screen pixel of a capture.

Georeference of a capture: the scale box gives the denominator (ScaleBar: denominator = metres per dp / (0.0254 / 160),
so metres per screen pixel = denominator × 0.0254 / 420) and the coordinates box the point under the centre ring.
Usage: build_captures.py <sites.json> <out dir> <view> (views below).
"""
import json, math, os, sys, time
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dem import mosaic, lonlat_to_px, px_to_lonlat, ground_m_per_px
from reseau2 import site_scores, classify, RANGE_M

C = 40075016.686
VIEWS = {
    # carte-position-eteinte(-sombre), enregistrer-zone-*, itineraire-vide (map 431 px higher, down to its bar at
    # 2168, so 2599 here): centre of Chamonix.
    "chamonix": dict(lat=45.92370, lon=6.86940, denom=21036, cx=540, cy=1200, y0=-500, y1=2700),
    # waypoint-fiche-menu, waypoint-fiche-sombre (the sheet of the waypoint « Aiguille du Midi », map veiled above it).
    "midi": dict(lat=45.87861, lon=6.88750, denom=10526, cx=540, cy=1200, y0=0, y1=1500),
    # alpe-carte, fiche-waypoint (the sheet of a waypoint at L'Alpe d'Huez, map veiled above it): georeference only.
    "alpe": dict(lat=45.09210, lon=6.07030, denom=10674, cx=540, cy=1200, y0=0, y1=1500),
    # carte (OpenStreetMap at 1:42,071, the three boxes): centre of Chamonix, the valley and its two slopes; the view
    # of the free-map previews that need a mountain (the « Rando Hiver » captures show the IGN SCAN 25, rule 11).
    "carte42": dict(lat=45.92370, lon=6.86940, denom=42071, cx=540, cy=1200, y0=0, y1=2400),
    # menu-point-central and alpe-menu-point-central (OpenStreetMap at 1:10,674, the menu of the point central open):
    # L'Alpe d'Huez.
    "alpemenu": dict(lat=45.09524, lon=6.07193, denom=10674, cx=540, cy=1200, y0=0, y1=2400),
    # waypoint-sur-la-carte (OpenStreetMap at 1:10,527, two boxes): below the top station of the Aiguille du Midi,
    # glacier and rock; the view of the sheets of the network layer and of the menu of the point central.
    "sommet": dict(lat=45.87754, lon=6.88596, denom=10527, cx=540, cy=1200, y0=0, y1=2400),
    # osm-z14-ign-pentes-30 (« Rando Hiver » on OpenStreetMap, captured by the main session on 2026-12-09 at the
    # view of the SCAN 25 captures rando-hiver-z14-*, removed by answer 1 a on the licences): Le Tour.
    "letour": dict(lat=45.97860, lon=6.95670, denom=84059, cx=540, cy=1200, y0=0, y1=2400),
}


def georef(v):
    mpp = v["denom"] * 0.0254 / 420.0
    z = math.log2(C * math.cos(math.radians(v["lat"])) / (256.0 * mpp))
    gx, gy = lonlat_to_px(v["lon"], v["lat"], z)
    return mpp, z, gx, gy


def screen_to_lonlat(v, sx, sy):
    mpp, z, gx, gy = georef(v)
    return px_to_lonlat(gx + (sx - v["cx"]), gy + (sy - v["cy"]), z)


def lonlat_to_screen(v, lon, lat):
    mpp, z, gx, gy = georef(v)
    x, y = lonlat_to_px(lon, lat, z)
    return x - gx + v["cx"], y - gy + v["cy"]


def main():
    sites_path, out, name = sys.argv[1], sys.argv[2], sys.argv[3]
    os.makedirs(out, exist_ok=True)
    v = VIEWS[name]
    mpp, zd, gx, gy = georef(v)
    west, north = screen_to_lonlat(v, 0, v["y0"])
    east, south = screen_to_lonlat(v, 1080, v["y1"])
    Z = 12
    m = 0.272
    k = math.cos(math.radians(v["lat"]))
    dem, dx0, dy0, st = mosaic(west - m / k, south - m, east + m / k, north + m, Z)
    f = 2 ** (Z - zd)
    # Screen box in DEM pixels.
    sx0, sy0 = lonlat_to_px(west, north, Z)
    sx1, sy1 = lonlat_to_px(east, south, Z)
    bx0, by0 = int(math.floor(sx0 - dx0)) - 2, int(math.floor(sy0 - dy0)) - 2
    bx1, by1 = int(math.ceil(sx1 - dx0)) + 2, int(math.ceil(sy1 - dy0)) + 2
    box = (bx0, by0, bx1, by1)
    sites = json.load(open(sites_path))
    grids, stats, used = {}, {}, []
    t = time.time()
    mz = ground_m_per_px(v["lat"], Z)
    for s in sites:
        systems = []
        for op, sysname, gen, az in s["systems"]:
            try:
                mhz = int(sysname.split()[-1])
            except ValueError:
                continue
            systems.append((op, gen if gen in ("2G", "3G", "4G", "5G") else "4G", mhz,
                            [int(a) for a in az.split("|") if a]))
        if not systems:
            continue
        ax, ay = lonlat_to_px(s["lon"], s["lat"], Z)
        ax -= dx0
        ay -= dy0
        nx, ny = min(max(ax, bx0), bx1), min(max(ay, by0), by1)
        if math.hypot(nx - ax, ny - ay) * mz > max(RANGE_M.get(x[2], 15000) for x in systems):
            continue
        site = dict(lon=s["lon"], lat=s["lat"], height=s["height"] or 25.0, systems=systems)
        if site_scores(dem, dx0, dy0, Z, site, box, grids, stats):
            used.append(s["sup_id"])
    calc_s = time.time() - t
    bw, bh = bx1 - bx0 + 1, by1 - by0 + 1
    ops = ["orange", "sfr", "bouygues", "free"]
    G = {}
    for op in ops:
        for u in ("voix", "data"):
            G[f"{op}-{u}"] = grids.get((op, u), np.full(bw * bh, -99.0, dtype=np.float32)).reshape(bh, bw)
    G["tous-voix"] = np.max([G[f"{op}-voix"] for op in ops], axis=0)
    G["tous-data"] = np.max([G[f"{op}-data"] for op in ops], axis=0)
    # Elevation of the box (for « plus haut » and the altitude line of the point central).
    elev = dem[by0:by1 + 1, bx0:bx1 + 1].astype(np.float32)
    np.savez_compressed(os.path.join(out, f"grid-{name}.npz"), **{k.replace("-", "_"): g for k, g in G.items()},
                        elev=elev)
    info = dict(view=name, mpp=mpp, zoom_display=zd, centre_global=[gx, gy], dem_zoom=Z,
                dem_origin=[dx0, dy0], box=[bx0, by0, bx1, by1], f=f, sites_used=len(used), calc_s=round(calc_s, 1),
                mosaic=dict(tiles=st["tiles"], mb=round(st["bytes"] / 1e6, 1)), stats=stats,
                bbox=dict(west=west, south=south, east=east, north=north))
    json.dump(info, open(os.path.join(out, f"grid-{name}.json"), "w"), indent=1)
    print(json.dumps(info))


if __name__ == "__main__":
    main()
