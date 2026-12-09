#!/usr/bin/env python3
"""Map images of docs/previews/p41-pente-zone/ (P41.1, P41.2 design; not app code).

Called by « python3 tools/p41-pente/slope_proto.py images <out folder> ». Every map is drawn from real elevations
(Terrarium, fetch-dem.sh) with the computation of slope_proto.py; the base maps are drawn from the same elevations,
because the real map servers (IGN, OpenSnowMap, swisstopo…) were out of reach of the design session: they only stand
for « a winter map », « a summer map », « the French / Swiss / Italian map ». The bulletins are examples, not real
bulletins. Outlines: EAWS micro-regions (CC0) and countries derived from OpenStreetMap (ODbL), fetch-zones.sh.

Images are 720 px wide: a 360 px wide phone screen at a device scale of 2.
"""

import json
import math
import os

import numpy as np
from PIL import Image, ImageDraw

import slope_proto as sp

ZONES = os.environ.get("TOOLMAP_ZONE_CACHE", os.path.expanduser("~/.cache/toolmap/zones"))
W, H = 720, 1520  # the whole phone screen at device scale 2

# Example bulletins (not real ones). Massif ids are those of the EAWS (FR-03 is the Météo-France massif 3).
BULLETINS = {
    "FR-03": {"altitude": 2200, "above": 3, "below": 2, "exposed": sp.bits("NO", "N", "NE", "E"),
              "snow_north": 1400, "snow_south": 1800},
    "FR-01": {"altitude": None, "above": 2, "below": 2, "exposed": sp.bits("NO", "N", "NE")},
    "CH": {"altitude": 2400, "above": 3, "below": 2, "exposed": sp.bits("O", "NO", "N", "NE")},
}
# Regions left without a bulletin in the massif image (the « no bulletin » state).
NO_BULLETIN = {"CH-1312", "CH-1114"}

# Colours of the IGN slope map legend, as reconstructed (30-35, 35-40, 40-45, 45 degrees and more).
IGN_CLASSES = [(30.0, (250, 230, 40)), (35.0, (245, 150, 20)), (40.0, (225, 30, 30)), (45.0, (150, 60, 150))]


# ---------------------------------------------------------------------------------------------------------------
# Outlines
# ---------------------------------------------------------------------------------------------------------------

def load_regions(*files):
    out = {}
    for name in files:
        data = json.load(open(os.path.join(ZONES, name)))
        for f in data["features"]:
            p = f["properties"]
            if p.get("end_date"):
                continue  # historical outline
            out[p["id"]] = sp.geojson_rings(f["geometry"])
    return out


def load_countries(*codes):
    data = json.load(open(os.path.join(ZONES, "countries-maritime-100m.geo.json")))
    return {f["properties"]["A3"]: sp.geojson_rings(f["geometry"]) for f in data["features"]
            if f["properties"]["A3"] in codes}


def project(rings, zoom, x0, y0, scale=1.0):
    out = []
    for ring in rings:
        pts = []
        for lon, lat in ring:
            gx, gy = sp.lonlat_to_global(lon, lat, zoom)
            pts.append(((gx - x0) * scale, (gy - y0) * scale))
        out.append(pts)
    return out


def draw_outline(img, rings, zoom, x0, y0, colour, width=2, dash=None):
    """Outline of a polygon on an RGB PIL image (dash: (on, off) in pixels)."""
    draw = ImageDraw.Draw(img, "RGBA")
    for pts in project(rings, zoom, x0, y0):
        pts = pts + pts[:1]
        if dash is None:
            draw.line(pts, fill=colour, width=width, joint="curve")
            continue
        on, off = dash
        carry = 0.0
        drawing = True
        for (ax, ay), (bx, by) in zip(pts, pts[1:]):
            length = math.hypot(bx - ax, by - ay)
            pos = 0.0
            while pos < length:
                step = min((on if drawing else off) - carry, length - pos)
                if drawing:
                    t0, t1 = pos / length, (pos + step) / length
                    draw.line([(ax + (bx - ax) * t0, ay + (by - ay) * t0), (ax + (bx - ax) * t1, ay + (by - ay) * t1)],
                              fill=colour, width=width)
                pos += step
                carry += step
                if carry >= (on if drawing else off) - 1e-9:
                    carry = 0.0
                    drawing = not drawing


def hatch(h, w, spacing=14, width=3):
    ys, xs = np.mgrid[0:h, 0:w]
    return (((xs + ys) % spacing) < width).astype(np.float32)


# ---------------------------------------------------------------------------------------------------------------
# Layers
# ---------------------------------------------------------------------------------------------------------------

def ign_slope_rgba(t):
    """The IGN slope layer as reconstructed: opaque class colours from 30 degrees, transparent below."""
    h, w = t.shape
    rgba = np.zeros((h, w, 4), dtype=np.float32)
    deg = np.degrees(np.arctan(t))
    for lo, (r, g, b) in IGN_CLASSES:
        sel = deg >= lo
        rgba[sel, 0] = r / 255; rgba[sel, 1] = g / 255; rgba[sel, 2] = b / 255
    rgba[..., 3] = np.clip((deg - 29.5) / 1.0, 0, 1)
    return rgba


def risk_by_bulletin(elev, t, sector, bulletin, palette, **kw):
    b = dict(bulletin)
    if b.get("altitude") is None:
        b["altitude"] = -1e9
    return sp.risk_rgba(elev, t, sector, b, palette, **kw)


def ign_by_bulletin(elev, t, sector, bulletin):
    """Variant D: the IGN slope layer in its own colours, strong where the bulletin points, faint elsewhere."""
    rgba = ign_slope_rgba(t)
    exposed = sp.aspect_alpha(sector, bulletin["exposed"]) > 0
    top = max(bulletin["above"], bulletin["below"])
    level = np.where(elev >= bulletin["altitude"], bulletin["above"], bulletin["below"])
    band = level == top
    strength = np.where(exposed & band, 0.85, np.where(exposed, 0.45, 0.14))
    rgba[..., 3] *= strength
    return rgba


def reduction_rgba(elev, t, sector, bulletin):
    """Variant E: red where a slope is steeper than the limit of the elementary reduction method for its level."""
    limits = {1: 45.0, 2: 40.0, 3: 35.0, 4: 30.0, 5: 25.0}
    level = np.where(elev >= bulletin["altitude"], bulletin["above"], bulletin["below"])
    exposed = sp.aspect_alpha(sector, bulletin["exposed"]) > 0
    limit = np.vectorize(limits.get)(level).astype(np.float32)
    limit = np.where(exposed, limit, np.minimum(limit + 5.0, 45.0))
    over = np.clip((t - np.tan(np.radians(limit))) / 0.03 + 0.5, 0, 1)
    rgba = np.zeros(elev.shape + (4,), dtype=np.float32)
    rgba[..., 0] = 0.80; rgba[..., 1] = 0.08; rgba[..., 2] = 0.12
    rgba[..., 3] = over * 0.75
    return rgba


def snow_alpha(elev, sector, north, south):
    """Where the winter map shows: above the snow line of the bulletin, north faces (NO, N, NE) at [north], south
    faces (SE, S, SO) at [south], east and west halfway; flat ground at the higher of the two."""
    middle = (north + south) / 2.0
    limit = np.full(elev.shape, max(north, south), dtype=np.float32)
    for idx, value in ((0, north), (1, north), (7, north), (3, south), (4, south), (5, south), (2, middle), (6, middle)):
        limit = np.where(sector == idx, value, limit)
    return np.clip((elev - limit) / 40.0 + 0.5, 0, 1)


def over_rgb(rgb, top, alpha):
    a = alpha[..., None]
    return rgb * (1 - a) + top * a


# Base maps standing for national maps (N2 example): the French, Swiss and Italian maps differ in colours.
def _shade(east, south, low, high):
    return low + (high - low) * sp.hillshade(east, south)


def _lines(rgb, elev, interval, colour, strength):
    edge = sp.contours(elev, interval)
    rgb[edge] = rgb[edge] * (1 - strength) + np.asarray(colour) * strength
    return rgb


def style_fr(elev, east, south):
    """Warm, green-yellow valleys and brown contours (stands for an IGN map)."""
    tone = _shade(east, south, 0.72, 1.0)[..., None]
    valley = np.array([0.88, 0.92, 0.66]); rock = np.array([0.93, 0.86, 0.74]); ice = np.array([0.97, 0.98, 1.0])
    k1 = np.clip((elev - 1800.0) / 500.0, 0, 1)[..., None]
    k2 = np.clip((elev - 2900.0) / 400.0, 0, 1)[..., None]
    rgb = ((valley * (1 - k1) + rock * k1) * (1 - k2) + ice * k2) * tone
    return np.clip(_lines(rgb, elev, 200.0, (0.62, 0.40, 0.22), 0.5), 0, 1)


def style_osm(elev, east, south):
    """The colours of OpenStreetMap's standard style, flat as its tiles are (no relief shading, no contours): woods
    below the tree line, grassland above it, bare rock, then glaciers. Stands for OpenStreetMap, the base map of the
    previews (no image shows the IGN SCAN 25 Touristique since 2026-12-09); east and south are unused."""
    wood, grass = np.array([173, 209, 158]) / 255.0, np.array([205, 235, 176]) / 255.0
    rock, ice = np.array([238, 229, 220]) / 255.0, np.array([221, 236, 236]) / 255.0
    k1 = np.clip((elev - 1900.0) / 150.0, 0, 1)[..., None]
    k2 = np.clip((elev - 2600.0) / 200.0, 0, 1)[..., None]
    k3 = np.clip((elev - 3000.0) / 200.0, 0, 1)[..., None]
    rgb = ((wood * (1 - k1) + grass * k1) * (1 - k2) + rock * k2) * (1 - k3) + ice * k3
    return np.clip(rgb, 0, 1)


def style_ch(elev, east, south):
    """White paper, strong grey-blue relief shading (stands for a swisstopo map)."""
    hs = sp.hillshade(east, south)[..., None]
    paper = np.array([0.98, 0.98, 0.97]); shadow = np.array([0.42, 0.45, 0.55])
    forest = np.array([0.80, 0.90, 0.80])
    k = np.clip((1700.0 - elev) / 400.0, 0, 1)[..., None]
    base = paper * (1 - 0.6 * k) + forest * 0.6 * k
    rgb = shadow + (base - shadow) * np.clip(0.25 + 0.85 * hs, 0, 1)
    return np.clip(_lines(rgb, elev, 200.0, (0.55, 0.45, 0.40), 0.35), 0, 1)


def style_it(elev, east, south):
    """Pale pink-beige with orange contours (stands for an Italian map)."""
    tone = _shade(east, south, 0.80, 1.0)[..., None]
    low = np.array([0.97, 0.88, 0.80]); high = np.array([0.98, 0.95, 0.92])
    k = np.clip((elev - 2000.0) / 800.0, 0, 1)[..., None]
    rgb = (low * (1 - k) + high * k) * tone
    return np.clip(_lines(rgb, elev, 200.0, (0.90, 0.42, 0.20), 0.45), 0, 1)


# ---------------------------------------------------------------------------------------------------------------
# Scenes
# ---------------------------------------------------------------------------------------------------------------

class Scene:
    def __init__(self, lat, lon, zoom, w=W, h=H):
        self.zoom = zoom
        self.x0, self.y0, self.w, self.h = sp.scene_block(lat, lon, w, h, zoom)
        terrain = sp.terrain_for(zoom, self.x0, self.y0, w, h)
        self.elev, self.east, self.south = terrain.sample(zoom, self.x0, self.y0, w, h)
        self.t = sp.slope_tangent(self.east, self.south)
        self.sector = sp.sector_of(self.east, self.south)

    def touches(self, rings):
        pts = [pt for ring in project(rings, self.zoom, self.x0, self.y0) for pt in ring]
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
        return max(xs) >= 0 and min(xs) <= self.w and max(ys) >= 0 and min(ys) <= self.h

    def mask(self, rings, supersample=4):
        return sp.polygon_mask(rings, self.zoom, self.x0, self.y0, self.w, self.h, supersample)

    def base(self, style):
        return sp.base_map(self.elev, self.east, self.south, style)


def save(img, out, name):
    path = os.path.join(out, name)
    img.save(path, optimize=True)
    print(f"  {name} {img.size[0]}x{img.size[1]}")


def draw_all(out):
    os.makedirs(out, exist_ok=True)
    fr03 = BULLETINS["FR-03"]

    # Chamonix valley, Aiguilles Rouges, Le Tour: zoom 14 drawn at device scale 2.
    s1 = Scene(45.985, 6.905, 14)
    winter = s1.base("snow")
    summer = s1.base("summer")
    save(sp.to_image(winter), out, "fond-hiver.png")

    # Today: « Rando Hiver », IGN slopes at 30 % on top of the winter map.
    ign = ign_slope_rgba(s1.t)
    save(sp.to_image(over_rgb(winter, ign[..., :3], ign[..., 3] * 0.30)), out, "carte-actuel.png")

    # Risk colour sets on the same place.
    for name in ("A", "B", "C"):
        rgba = sp.risk_rgba(s1.elev, s1.t, s1.sector, fr03, name, checker=6 if name == "A" else None)
        save(sp.to_image(sp.over(winter, rgba)), out, f"carte-risque-{name}.png")
    rgba = ign_by_bulletin(s1.elev, s1.t, s1.sector, fr03)
    save(sp.to_image(sp.over(winter, rgba)), out, "carte-risque-D.png")
    rgba = reduction_rgba(s1.elev, s1.t, s1.sector, fr03)
    save(sp.to_image(sp.over(winter, rgba)), out, "carte-risque-E.png")

    # Expired bulletin: no colours, grey hatches over the massif.
    a = hatch(s1.h, s1.w, spacing=18, width=4) * 0.30
    save(sp.to_image(over_rgb(winter, np.full_like(winter, 0.42), a)), out, "carte-expire.png")

    # A layer drawn by the user's own conditions: IGN slopes of 35° and more, NO / N / NE / E faces, above 2200 m.
    cond = ign_slope_rgba(s1.t)
    cond[..., 3] *= (sp.aspect_alpha(s1.sector, fr03["exposed"]) * sp.elevation_alpha(s1.elev, low=2200.0)
                     * sp.slope_alpha(s1.t, 35.0))
    save(sp.to_image(sp.over(winter, cond)), out, "carte-conditions.png")

    # The winter map above the snow line of the bulletin (north 1400 m, south 1800 m), the summer map below.
    a = snow_alpha(s1.elev, s1.sector, fr03["snow_north"], fr03["snow_south"])
    save(sp.to_image(over_rgb(summer, winter, a)), out, "carte-neige.png")
    # Today: « Rando Hiver » shows SnowBase Map above a fixed 1550 m on every face.
    a = snow_alpha(s1.elev, s1.sector, 1550.0, 1550.0)
    save(sp.to_image(over_rgb(summer, winter, a)), out, "carte-neige-actuel.png")

    # A zone drawn by the user (a shape of the Draw mode): slopes only inside it.
    zone = [[(6.882, 45.998), (6.915, 46.012), (6.948, 45.996), (6.940, 45.968), (6.900, 45.962)]]
    inside = s1.mask(zone)
    ign2 = ign_slope_rgba(s1.t)
    img = sp.to_image(over_rgb(winter, ign2[..., :3], ign2[..., 3] * 0.85 * inside))
    draw_outline(img, zone, s1.zoom, s1.x0, s1.y0, (22, 58, 74, 230), width=4, dash=(18, 10))
    d = ImageDraw.Draw(img)
    for x, y in project(zone, s1.zoom, s1.x0, s1.y0)[0]:
        d.ellipse([x - 9, y - 9, x + 9, y + 9], fill=(255, 255, 255), outline=(22, 58, 74), width=4)
    save(img, out, "carte-zone-forme.png")

    # Massifs and their bulletins, zoom 12 (France / Switzerland border at Le Tour and Emosson).
    s2 = Scene(46.03, 6.93, 12)
    regions = load_regions("eaws-FR_micro-regions.geojson.json", "eaws-CH_micro-regions.geojson.json",
                           "eaws-IT-23_micro-regions.geojson.json")
    base2 = s2.base("snow")
    # The regions do not overlap: their premultiplied colours add up.
    prem = np.zeros(base2.shape, dtype=np.float32)
    alpha = np.zeros(base2.shape[:2], dtype=np.float32)
    shown = []
    for rid, rings in regions.items():
        if not s2.touches(rings):
            continue
        inside = s2.mask(rings, supersample=2)
        if inside.max() <= 0:
            continue
        shown.append(rid)
        ys, xs = np.nonzero(inside > 0.5)
        if len(xs):
            print(f"  label {rid}: x {xs.mean():.0f} y {ys.mean():.0f} ({len(xs)} px)")
        if rid in NO_BULLETIN:
            a = hatch(s2.h, s2.w) * 0.35 * inside
            prem += 0.45 * a[..., None]
            alpha += a
            continue
        bulletin = BULLETINS.get(rid, BULLETINS["CH"] if rid.startswith("CH") else None)
        if bulletin is None:
            continue
        rgba = risk_by_bulletin(s2.elev, s2.t, s2.sector, bulletin, "B", inside=inside)
        prem += rgba[..., :3] * rgba[..., 3:4]
        alpha += rgba[..., 3]
    alpha = np.clip(alpha, 0, 1)
    total = np.concatenate([prem / np.maximum(alpha, 1e-6)[..., None], alpha[..., None]], axis=-1)
    img = sp.to_image(sp.over(base2, total))
    for rid in shown:
        draw_outline(img, regions[rid], s2.zoom, s2.x0, s2.y0, (40, 40, 48, 200), width=3)
    countries = load_countries("FRA", "CHE", "ITA")
    for code in ("FRA", "CHE", "ITA"):
        draw_outline(img, countries[code], s2.zoom, s2.x0, s2.y0, (120, 40, 140, 220), width=3, dash=(16, 8))
    save(img, out, "carte-massifs.png")
    print("  regions on the massif image:", ", ".join(sorted(shown)))

    # Chamonix to Zermatt: drawn at zoom 10 on 1080 x 2280 px, shown at 720 x 1520 (about zoom 9.4).
    s3 = Scene(46.0, 7.22, 10, w=1080, h=2280)
    fr, ch, it = (style(s3.elev, s3.east, s3.south) for style in (style_fr, style_ch, style_it))
    save(sp.to_image(ch).resize((W, H), Image.LANCZOS), out, "carte-pays-actuel.png")
    masks = {code: s3.mask(countries[code], supersample=4) for code in ("FRA", "CHE", "ITA")}
    rest = np.clip(1 - masks["FRA"] - masks["CHE"] - masks["ITA"], 0, 1)
    rgb = fr * masks["FRA"][..., None] + ch * masks["CHE"][..., None] + it * masks["ITA"][..., None]
    rgb = rgb + ch * rest[..., None]  # nothing but these three countries on the image
    img = sp.to_image(rgb)
    for code in ("FRA", "CHE", "ITA"):
        draw_outline(img, countries[code], s3.zoom, s3.x0, s3.y0, (120, 40, 140, 150), width=3, dash=(15, 12))
    save(img.resize((W, H), Image.LANCZOS), out, "carte-pays-propose.png")
    for name, (lat, lon) in {"chamonix": (45.923, 6.869), "zermatt": (46.020, 7.749)}.items():
        gx, gy = sp.lonlat_to_global(lon, lat, s3.zoom)
        print(f"  {name}: x {(gx - s3.x0) * 2 / 3:.0f} y {(gy - s3.y0) * 2 / 3:.0f} on carte-pays-*.png")

if __name__ == "__main__":
    import sys
    draw_all(sys.argv[1])
