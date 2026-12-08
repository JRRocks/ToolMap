#!/usr/bin/env python3
"""Map backgrounds of the P41.1 / P41.2 previews, made from the real captures of the app (docs/previews/p41-captures).

The base is rando-hiver-z14.jpg: the favourite « Rando Hiver » near Argentière (1080 x 2400 px, 420 dpi, 411 x 914 dp).
Every new thing is computed on the real relief and laid on that capture, under the real chrome (the three pills, the
centre ring, + − ⇄ and the bottom bar), which is put back from the capture itself.

Scale of the capture, measured: 13.3 m per dp (the hillshade of the elevations correlates at 0.61 with the map at
that scale, 0.14 at half of it; the scale pill says 1:84,059 and its 500 m bar is 39 dp long). In 256 px tile units
for a 1080 px image: zoom 13 + log2(2.625). The centre (45.97860, 6.95670) is at 1854 m, as the panel of the app says.

What the app would do, it does here with the same rule: a condition of a layer hides or shows its pixels from the
Terrarium elevations (slope, aspect, altitude), not from the drawing of the layer. IGN Pentes (montagne), the top
layer of « Rando Hiver » at 30 %, is taken out of or strengthened in the capture by un-blending: for each pixel, the
IGN class colour that leaves the most neutral colour underneath (the snow map below is grey and white) is taken as
the one that is there. That is an approximation: the exact way needs the same view with IGN Pentes hidden and at
100 % (rapport, captures to take). SnowBase Map cannot be moved this way: its previews say so.

    python3 real_maps.py <out dir> [all|assets|maps|synthetic]   # backgrounds and pieces for preview_screens.py
"""
import math
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import slope_proto as sp  # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
CAPS = os.path.join(ROOT, "docs", "previews", "p41-captures")
CACHE = os.environ.get("TOOLMAP_P41_CACHE", os.path.expanduser("~/.cache/toolmap/p41"))

W, H = 1080, 2400
PX_PER_DP = 2.625
CENTRE = (45.97860, 6.95670)
ZOOM = 13 + math.log2(PX_PER_DP)  # the capture: app zoom 14, 13.3 m per dp

# Chrome of rando-hiver-z14.jpg, in px (measured on the capture).
PILLS = [(32, 31, 429, 116), (32, 132, 505, 216), (32, 232, 379, 316)]
RING = (540, 1200, 33)
SWAP = (932, 1756, 1048, 1850)
PLUS = (990, 1952, 60)
MINUS = (990, 2089, 60)
NAV_TOP = 2168

# Example bulletin (not a real one): Mont-Blanc massif, level 3 above 2200 m, 2 below, NW to E faces at risk.
BULLETIN = {"altitude": 2200, "above": 3, "below": 2, "exposed": sp.bits("NO", "N", "NE", "E"),
            "snow_north": 1400, "snow_south": 1800}

# IGN Pentes (montagne): class colours seen on its thumbnail in the app (30-35, 35-40, 40-45, 45 and more degrees),
# with in-between shades because the thumbnail and the capture are JPEG.
IGN_CANDIDATES = np.array([
    (250, 225, 40), (243, 200, 55), (240, 165, 35), (234, 123, 37), (226, 95, 30), (219, 68, 27), (205, 35, 35),
    (160, 40, 120),
], dtype=np.float32)
IGN_OPACITY = 0.30


# ---------------------------------------------------------------------------------------------------------------
# Capture, terrain, chrome
# ---------------------------------------------------------------------------------------------------------------

def capture(name):
    return np.asarray(Image.open(os.path.join(CAPS, name)).convert("RGB")).astype(np.float32)


def terrain():
    os.makedirs(CACHE, exist_ok=True)
    path = os.path.join(CACHE, "terrain-rando-hiver-z14.npz")
    if os.path.exists(path):
        d = np.load(path)
        return {k: d[k] for k in d.files}
    x0, y0, w, h = sp.scene_block(CENTRE[0], CENTRE[1], W, H, ZOOM)
    t = sp.terrain_for(ZOOM, x0, y0, W, H)
    elev, east, south = t.sample(ZOOM, x0, y0, W, H)
    out = {"elev": elev, "east": east, "south": south, "t": sp.slope_tangent(east, south),
           "sector": sp.sector_of(east, south), "x0": np.array(x0), "y0": np.array(y0)}
    np.savez_compressed(path, **out)
    return out


def _disc(cx, cy, r):
    yy, xx = np.mgrid[0:H, 0:W]
    return np.clip(r + 0.5 - np.hypot(xx - cx, yy - cy), 0, 1)


def _round_rect(x0, y0, x1, y1, r, grow=3):
    x0 -= grow; y0 -= grow; x1 += grow; y1 += grow; r += grow
    yy, xx = np.mgrid[0:H, 0:W]
    dx = np.maximum(np.maximum(x0 + r - xx, xx - (x1 - r)), 0)
    dy = np.maximum(np.maximum(y0 + r - yy, yy - (y1 - r)), 0)
    inside = (xx >= x0) & (xx <= x1) & (yy >= y0) & (yy <= y1)
    return np.where(inside, np.clip(r + 0.5 - np.hypot(dx, dy), 0, 1), 0)


def chrome_mask(parts=("pills", "ring", "fab", "nav")):
    m = np.zeros((H, W), dtype=np.float32)
    if "pills" in parts:
        for x0, y0, x1, y1 in PILLS:
            m = np.maximum(m, _round_rect(x0, y0, x1, y1, (y1 - y0) / 2))
    if "ring" in parts:
        m = np.maximum(m, _disc(*RING))
    if "fab" in parts:
        m = np.maximum(m, _round_rect(*SWAP, 30, grow=4))
        m = np.maximum(m, _disc(*PLUS)); m = np.maximum(m, _disc(*MINUS))
    if "nav" in parts:
        m[NAV_TOP:, :] = 1
    return m


def restore(img, base, parts=("pills", "ring", "fab", "nav")):
    m = chrome_mask(parts)[..., None]
    return img * (1 - m) + base * m


def over(img, rgba):
    a = rgba[..., 3:4]
    return img * (1 - a) + rgba[..., :3] * 255.0 * a


# ---------------------------------------------------------------------------------------------------------------
# IGN Pentes: un-blend, take out, strengthen
# ---------------------------------------------------------------------------------------------------------------

def ign_unblend(img, region):
    """
    For the pixels of [region]: the colour under IGN Pentes, the IGN colour there and how much of it the pixel holds
    (0 to 30 %: less where the capture shows a blurred tile or an edge). C = B + a (P - B): among the class colours P
    and the amounts a that keep B in range, the pair that leaves B the most neutral (the snow map below is grey and
    white), if it is clearly more neutral than C itself.
    """
    ys, xs = np.nonzero(region)
    c = img[ys, xs]
    best = c.copy()
    best_p = np.zeros_like(c)
    best_a = np.zeros(len(c), dtype=np.float32)
    best_chroma = c.max(1) - c.min(1) - 10.0  # « no IGN colour » wins ties
    for p in IGN_CANDIDATES:
        for a in (0.06, 0.12, 0.18, 0.24, 0.30):
            b = (c - a * p) / (1 - a)
            ok = (b.min(1) > -8) & (b.max(1) < 263)
            bc = np.clip(b, 0, 255)
            chroma = bc.max(1) - bc.min(1) + 6.0 * a  # a little cost per amount: the smallest that does it
            take = ok & (chroma < best_chroma)
            best[take] = bc[take]; best_p[take] = p; best_a[take] = a; best_chroma[take] = chroma[take]
    under = img.copy(); under[ys, xs] = best
    colour = np.zeros_like(img); colour[ys, xs] = best_p
    amount = np.zeros((H, W), dtype=np.float32); amount[ys, xs] = best_a
    return under, colour, amount


def ign_set_opacity(img, opacity, region):
    """IGN Pentes at [opacity] (H x W, 0..1) on [region] instead of 30 %."""
    region = region & (np.abs(opacity - IGN_OPACITY) > 0.01)
    under, colour, amount = ign_unblend(img, region)
    # The pixel keeps its share of IGN colour: a full pixel (30 %) goes to [opacity], a blurred one in proportion.
    o = np.clip(amount * opacity / IGN_OPACITY, 0, 1)[..., None]
    out = under + o * (colour - under)
    return np.where(region[..., None], out, img)


def ign_recolour(img, colours, opacity, region):
    """IGN Pentes drawn in [colours] (H x W x 3) at [opacity] where it is drawn today."""
    under, _, amount = ign_unblend(img, region)
    o = np.clip(amount * opacity / IGN_OPACITY, 0, 1)[..., None]
    out = under + o * (colours - under)
    return np.where(region[..., None], out, img)


# ---------------------------------------------------------------------------------------------------------------
# Layers computed by the app
# ---------------------------------------------------------------------------------------------------------------

def level_map(tr, bulletin=BULLETIN):
    return np.where(tr["elev"] >= bulletin["altitude"], bulletin["above"], bulletin["below"])


def risk(tr, palette, bulletin=BULLETIN, **kw):
    return sp.risk_rgba(tr["elev"], tr["t"], tr["sector"], bulletin, palette, **kw)


def grey_slopes(tr):
    """No valid bulletin: the slopes of 30° and more in grey, nothing else (no hatches: they mean « forbidden » in Croquis)."""
    rgba = np.zeros((H, W, 4), dtype=np.float32)
    rgba[..., 0:3] = (0.42, 0.45, 0.48)
    rgba[..., 3] = 0.42 * sp.slope_alpha(tr["t"], 30.0)
    return rgba


def to_lonlat_px(tr, lon, lat):
    gx, gy = sp.lonlat_to_global(lon, lat, ZOOM)
    return gx - float(tr["x0"]), gy - float(tr["y0"])


def px_to_lonlat(tr, x, y):
    gx = x + float(tr["x0"]); gy = y + float(tr["y0"])
    world = 256.0 * 2 ** ZOOM
    lon = gx / world * 360.0 - 180.0
    lat = math.degrees(math.atan(math.sinh(math.pi * (1 - 2 * gy / world))))
    return lon, lat


def save_jpeg(arr, out, name, quality=90):
    img = Image.fromarray(np.clip(arr + 0.5, 0, 255).astype(np.uint8))
    img.save(os.path.join(out, name), quality=quality, optimize=True, progressive=True)
    print(f"  {name}")


# Zone of the « Croquis » example: a shape drawn around the Argentière glacier basin (pixels of the capture).
ZONE_PX = [(560, 760), (905, 700), (1010, 1060), (900, 1500), (640, 1580), (470, 1250)]


def polygon_px_mask(points, supersample=4):
    from PIL import ImageDraw
    img = Image.new("L", (W * supersample, H * supersample), 0)
    ImageDraw.Draw(img).polygon([(x * supersample, y * supersample) for x, y in points], fill=255)
    return np.asarray(img.resize((W, H), Image.BOX)).astype(np.float32) / 255.0


def draw_all(out):
    os.makedirs(out, exist_ok=True)
    tr = terrain()
    rh = capture("rando-hiver-z14.jpg")
    cc = capture("cartes-et-calques-rando-hiver.jpg")
    menu = capture("menu.jpg")
    deg = np.degrees(np.arctan(tr["t"]))
    print(f"  centre: {tr['elev'][1200, 540]:.0f} m, {deg[1200, 540]:.1f}°, sector {sp.SECTORS[tr['sector'][1200, 540]]}")

    # Map alone (the capture), and with the « Cartes » tab lit (Cartes et calques, a sheet open).
    save_jpeg(rh, out, "rh.jpg")
    with_cartes = rh.copy(); with_cartes[NAV_TOP:] = cc[NAV_TOP:]
    save_jpeg(with_cartes, out, "rh-cartes.jpg")
    with_menu = rh.copy(); with_menu[NAV_TOP:] = menu[NAV_TOP:]
    save_jpeg(with_menu, out, "rh-menu.jpg")

    everywhere = np.ones((H, W), dtype=bool)

    # Q1: IGN Pentes (montagne) with the conditions of the example: slopes of 35° and more, NW to E faces.
    keep = sp.slope_alpha(tr["t"], 35.0) * sp.aspect_alpha(tr["sector"], BULLETIN["exposed"])
    cond = ign_set_opacity(rh, IGN_OPACITY * keep, everywhere)
    save_jpeg(restore(cond, rh, ("pills", "ring")), out, "rh-ign-conditions.jpg")

    # Q2: the risk layer on top of « Rando Hiver », five colour sets.
    for name in ("A", "B", "C"):
        rgba = risk(tr, name, checker=8 if name == "A" else None)
        save_jpeg(restore(over(rh, rgba), rh), out, f"rh-risque-{name}.jpg")
    # D: no layer, IGN Pentes follows the bulletin (= Q3 A).
    lv = level_map(tr)
    exposed = sp.aspect_alpha(tr["sector"], BULLETIN["exposed"])
    top = (lv == BULLETIN["above"]).astype(np.float32)
    opacity = IGN_OPACITY + exposed * (0.45 * top + 0.25 * (1 - top))  # 75 % / 55 % on the faces at risk
    ign_b = ign_set_opacity(rh, opacity, everywhere)
    save_jpeg(restore(ign_b, rh), out, "rh-ign-bulletin.jpg")
    save_jpeg(restore(ign_b, rh), out, "rh-risque-D.jpg")
    rgba = sp.risk_rgba(tr["elev"], tr["t"], tr["sector"], BULLETIN, "E")
    save_jpeg(restore(over(rh, rgba), rh), out, "rh-risque-E.jpg")

    # Q3 B: IGN Pentes in the colour of the level, same opacities.
    colours = np.zeros_like(rh)
    for level in (2, 3):
        colours[lv == level] = sp.PALETTES["B"][level]
    save_jpeg(restore(ign_recolour(rh, colours, opacity, everywhere), rh), out, "rh-ign-niveaux.jpg")

    # Q5 B: only the faces of the bulletin.
    rgba = risk(tr, "B", other_alpha=0.0)
    save_jpeg(restore(over(rh, rgba), rh), out, "rh-risque-versants.jpg")

    # No valid bulletin: grey slopes.
    save_jpeg(restore(over(rh, grey_slopes(tr)), rh), out, "rh-sans-bulletin.jpg")

    # Night mode (Menu): the map darkened by 60 %, the risk layer with it; the chrome stays.
    night = over(rh, risk(tr, "B")) * 0.40
    save_jpeg(restore(night, rh), out, "rh-nuit.jpg")

    # Risk layer B with the « Cartes » tab lit (its sheet, the bulletin).
    risk_b = restore(over(rh, risk(tr, "B")), rh)
    risk_b[NAV_TOP:] = cc[NAV_TOP:]
    save_jpeg(risk_b, out, "rh-risque-B-cartes.jpg")

    # Q9: IGN Pentes only inside a shape of « Croquis », the shape shown while its sheet is open.
    inside = polygon_px_mask(ZONE_PX)
    zone = ign_set_opacity(rh, IGN_OPACITY * inside, everywhere)
    save_jpeg(restore(zone, rh, ("pills", "ring")), out, "rh-zone-forme.jpg")
    lon_lat = [px_to_lonlat(tr, x, y) for x, y in ZONE_PX]
    print("  zone:", ", ".join(f"{lat:.5f} {lon:.5f}" for lon, lat in lon_lat))


# ---------------------------------------------------------------------------------------------------------------
# Pieces of the real screens, cut from the captures and laid by the HTML where the app moves them
# ---------------------------------------------------------------------------------------------------------------

def save_png(arr, out, name, alpha=None):
    rgb = np.clip(arr + 0.5, 0, 255).astype(np.uint8)
    if alpha is not None:
        rgb = np.dstack([rgb, np.clip(alpha * 255 + 0.5, 0, 255).astype(np.uint8)])
    Image.fromarray(rgb).save(os.path.join(out, name), optimize=True)
    print(f"  {name}")


def write_assets(out):
    rh = capture("rando-hiver-z14.jpg")
    cc = capture("cartes-et-calques-rando-hiver.jpg")
    fiche = capture("fiche-ign-pentes.jpg")
    alerts = capture("reglages-alertes.jpg")
    dialog = capture("dialogue-zoom-du-calque.jpg")
    # The bottom bar above a panel: its first 200 px (the app lifts it by the panel's height, as on the capture of
    # the conditions panel), no tab lit.
    save_png(rh[NAV_TOP:NAV_TOP + 200], out, "nav.png")
    save_png(rh[NAV_TOP:], out, "nav-bas.png")
    save_png(cc[NAV_TOP:], out, "nav-bas-cartes.png")
    # + − ⇄ with their own shape, to be lifted with the bar.
    m = chrome_mask(("fab",))
    y0, y1, x0, x1 = 1748, 2156, 920, 1062
    save_png(rh[y0:y1, x0:x1], out, "fab.png", alpha=m[y0:y1, x0:x1])
    # Status bar and top bar of the settings (the tabs are drawn by the HTML).
    save_png(alerts[:231], out, "reglages-haut.png")
    save_png(alerts[:63], out, "barre-etat.png")
    # The number keyboard under a dialog.
    save_png(dialog[1515:], out, "clavier.png")
    # Thumbnails of the five maps of « Rando Hiver » (with their turquoise ring) and of the favourite chips.
    for i, name in enumerate(["ign-pentes", "traces-ski", "pistes", "snowbase", "scan25"]):
        y = 1281 + 147 * i
        save_png(cc[y:y + 94, 158:252], out, f"vignette-{name}.png")
    save_png(fiche[1040:1186, 74:220], out, "vignette-ign-pentes-grande.png")
    save_png(cc[1076:1156, 66:330], out, "puce-rando-ete.png")
    save_png(cc[1076:1156, 374:708], out, "puce-rando-hiver.png")


# ---------------------------------------------------------------------------------------------------------------
# Maps no capture covers (zoom 11 and 10): drawn from the elevations, same scale rule as the capture
# ---------------------------------------------------------------------------------------------------------------

def app_zoom_to_tiles(app_zoom):
    """The capture: app zoom 14 = 13.3 m per dp = 256 px tiles of zoom 13 at 2.625 px per dp."""
    return app_zoom - 1 + math.log2(PX_PER_DP)


# Example bulletins of the massif image (not real ones).
MASSIF_BULLETINS = {
    "FR-03": BULLETIN,
    "FR": {"altitude": 2000, "above": 2, "below": 2, "exposed": sp.bits("NO", "N", "NE")},
    "CH": {"altitude": 2400, "above": 3, "below": 2, "exposed": sp.bits("O", "NO", "N", "NE")},
    "IT": {"altitude": 2500, "above": 2, "below": 1, "exposed": sp.bits("N", "NE", "E")},
}


def label_point(inside):
    """Where a zone's name goes: its point farthest from its border, in the part of the map that no pill, button
    or bar covers (pole of inaccessibility); with the number of pixels of the zone."""
    from scipy import ndimage
    free = np.zeros(inside.shape, dtype=bool)
    free[int(140 * PX_PER_DP):int(828 * PX_PER_DP), int(8 * PX_PER_DP):int(403 * PX_PER_DP)] = True
    free[int(640 * PX_PER_DP):, int(340 * PX_PER_DP):] = False
    zone = inside & free
    if not zone.any():
        zone = inside
    far = ndimage.distance_transform_edt(zone)
    y, x = np.unravel_index(int(far.argmax()), far.shape)
    return float(x), float(y), int(inside.sum())


def draw_synthetic(out):
    import json
    import preview_images as pi
    labels = {}

    # Massifs and their bulletins, app zoom 11 around Chamonix: France, Switzerland, Italy.
    s = pi.Scene(46.0, 6.95, app_zoom_to_tiles(11), w=W, h=H)
    regions = pi.load_regions("eaws-FR_micro-regions.geojson.json", "eaws-CH_micro-regions.geojson.json",
                              "eaws-IT-23_micro-regions.geojson.json")
    base = s.base("snow")
    prem = np.zeros(base.shape, dtype=np.float32)
    alpha = np.zeros(base.shape[:2], dtype=np.float32)
    shown = {}
    for rid, rings in regions.items():
        if not s.touches(rings):
            continue
        inside = s.mask(rings, supersample=2)
        if inside.sum() < 4000:
            continue
        shown[rid] = label_point(inside > 0.5)
        country = rid[:2]
        bulletin = MASSIF_BULLETINS.get(rid, MASSIF_BULLETINS[country])
        rgba = pi.risk_by_bulletin(s.elev, s.t, s.sector, bulletin, "B", inside=inside)
        prem += rgba[..., :3] * rgba[..., 3:4]
        alpha += rgba[..., 3]
    alpha = np.clip(alpha, 0, 1)
    total = np.concatenate([prem / np.maximum(alpha, 1e-6)[..., None], alpha[..., None]], axis=-1)
    img = sp.to_image(sp.over(base, total))
    for rid in shown:
        pi.draw_outline(img, regions[rid], s.zoom, s.x0, s.y0, (40, 40, 48, 190), width=3)
    countries = pi.load_countries("FRA", "CHE", "ITA")
    for code in ("FRA", "CHE", "ITA"):
        pi.draw_outline(img, countries[code], s.zoom, s.x0, s.y0, (120, 40, 140, 230), width=5, dash=(22, 12))
    img.save(os.path.join(out, "syn-massifs.jpg"), quality=90, optimize=True, progressive=True)
    labels["massifs"] = {rid: [round(x / PX_PER_DP, 1), round(y / PX_PER_DP, 1), n] for rid, (x, y, n) in shown.items()}
    print("  syn-massifs.jpg:", ", ".join(sorted(shown)))

    # IGN Pentes (as drawn from the elevations) only inside the Mont-Blanc massif: the « Massif » tab of the zone.
    inside = s.mask(regions["FR-03"], supersample=2)
    ign = pi.ign_slope_rgba(s.t)
    img = sp.to_image(pi.over_rgb(base, ign[..., :3], ign[..., 3] * 0.55 * inside))
    pi.draw_outline(img, regions["FR-03"], s.zoom, s.x0, s.y0, (22, 58, 74, 235), width=5)
    for code in ("FRA", "CHE", "ITA"):
        pi.draw_outline(img, countries[code], s.zoom, s.x0, s.y0, (120, 40, 140, 200), width=4, dash=(22, 12))
    img.save(os.path.join(out, "syn-massif-ign.jpg"), quality=90, optimize=True, progressive=True)
    print("  syn-massif-ign.jpg")

    # Chamonix to Zermatt, app zoom 10: today the Swiss map, on top, covers the other two; proposed, each map
    # stops at its border.
    s3 = pi.Scene(46.02, 7.30, app_zoom_to_tiles(10), w=W, h=H)
    fr, ch, it = (style(s3.elev, s3.east, s3.south) for style in (pi.style_fr, pi.style_ch, pi.style_it))
    masks = {code: s3.mask(countries[code], supersample=3) for code in ("FRA", "CHE", "ITA")}
    rest = np.clip(1 - masks["FRA"] - masks["CHE"] - masks["ITA"], 0, 1)
    # Today: a national map is blank-white outside its country, with a faint relief.
    blank = 0.93 + 0.05 * sp.hillshade(s3.east, s3.south)[..., None] * np.ones(3)
    today = ch * masks["CHE"][..., None] + blank * (1 - masks["CHE"])[..., None]
    img = sp.to_image(today)
    img.save(os.path.join(out, "syn-pays-actuel.jpg"), quality=90, optimize=True, progressive=True)
    rgb = fr * masks["FRA"][..., None] + ch * masks["CHE"][..., None] + it * masks["ITA"][..., None]
    rgb = rgb + ch * rest[..., None]
    img = sp.to_image(rgb)
    for code in ("FRA", "CHE", "ITA"):
        pi.draw_outline(img, countries[code], s3.zoom, s3.x0, s3.y0, (120, 40, 140, 150), width=4, dash=(18, 14))
    img.save(os.path.join(out, "syn-pays-propose.jpg"), quality=90, optimize=True, progressive=True)
    towns = {}
    for name, (lat, lon) in {"Chamonix": (45.923, 6.869), "Zermatt": (46.020, 7.749), "Martigny": (46.102, 7.072),
                             "Aoste": (45.737, 7.320), "Sion": (46.233, 7.360)}.items():
        gx, gy = sp.lonlat_to_global(lon, lat, s3.zoom)
        towns[name] = [round((gx - s3.x0) / PX_PER_DP, 1), round((gy - s3.y0) / PX_PER_DP, 1)]
    labels["towns"] = towns
    print("  syn-pays-*.jpg", towns)
    json.dump(labels, open(os.path.join(out, "syn-labels.json"), "w"), indent=1)


if __name__ == "__main__":
    what = sys.argv[2] if len(sys.argv) > 2 else "all"
    if what in ("all", "assets"):
        write_assets(sys.argv[1])
    if what in ("all", "maps"):
        draw_all(sys.argv[1])
    if what in ("all", "synthetic"):
        draw_synthetic(sys.argv[1])
