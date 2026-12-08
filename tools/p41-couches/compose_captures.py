"""Backgrounds of the previews, composed on the real captures (docs/previews/p41-captures): the computed network of
build_captures.py drawn under the chrome of the app (boxes, buttons, bars, centre ring, sheets, frame of the zone),
the map moved down under a sheet that shows the status bar. Writes JPEGs and a JSON of figures
(values at the point central, nearest « moyen », antennas on screen, weights of the zone) for make_pages.py.

Usage: compose_captures.py <grids dir> <sites.json>
"""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from capgeo import DP, CHROME, load_grid, sample, chrome_mask, svg_clip_path
from build_captures import VIEWS, georef, screen_to_lonlat, lonlat_to_screen
from reseau2 import classify
from dem import lonlat_to_px

REPO = os.path.dirname(os.path.dirname(HERE))
CAP = os.path.join(REPO, "docs", "previews", "p41-captures")
DST = os.path.join(REPO, "docs", "previews", "p41-couches", "assets")
GRIDS, SITES = sys.argv[1], sys.argv[2]
os.makedirs(DST, exist_ok=True)
W, H = 1080, 2400
OP = "free"  # operator of the previews (its SIM card): the four classes all occur on the « Rando Hiver » view
KEY = f"{OP}_voix"

# Palettes: colour and opacity of each class in the drawn tile (the layer itself stays at 100 %).
# A: blues, from dark (bon) to light (faible); « aucun »: red hatching of the sketches (« Interdit », E53935) on a
# faint red ground. B: traffic light, plain. C: nothing where there is a network; orange hatching (faible), red (aucun).
RED, ORANGE = (229, 57, 53), (251, 140, 0)
PAL = {
    "A": dict(fill={3: ((21, 101, 192), .47), 2: ((66, 165, 245), .41), 1: ((144, 202, 249), .41),
                    0: (RED, .10)}, hatch={0: (RED, .80)}),
    "B": dict(fill={3: ((46, 125, 50), .41), 2: ((192, 202, 51), .43), 1: (ORANGE, .45), 0: (RED, .41)}, hatch={}),
    "C": dict(fill={0: (RED, .10)}, hatch={1: (ORANGE, .85), 0: (RED, .80)}),
}
HATCH_GAP, HATCH_WIDTH = 9.0 * DP, 2.4 * DP  # SketchFills: 9 dp between lines, 2.4 dp wide, rising to the right


def load(name):
    return np.asarray(Image.open(os.path.join(CAP, name)).convert("RGB")).astype(np.float32)


def save(arr, name, q=88):
    Image.fromarray(np.clip(arr + 0.5, 0, 255).astype(np.uint8)).save(os.path.join(DST, name), quality=q,
                                                                     optimize=True, progressive=True)


def ring_mask(cx, cy, r0=14.3, r1=27.8):
    yy, xx = np.mgrid[0:H, 0:W]
    d = np.hypot(xx - cx, yy - cy)
    return np.clip(np.minimum(d - r0 + 0.5, r1 - d + 0.5), 0, 1).astype(np.float32)


def hatch_cover(gx0, gy0, x0=0, y0=0, w=W, h=H):
    """Antialiased coverage of the hatching, anchored on the world (global pixels of the display zoom)."""
    yy, xx = np.mgrid[y0:y0 + h, x0:x0 + w]
    u = ((xx + gx0) + (yy + gy0)) / math.sqrt(2.0)
    d = np.abs(((u + HATCH_GAP / 2) % HATCH_GAP) - HATCH_GAP / 2)
    return np.clip(HATCH_WIDTH / 2 + 0.5 - d, 0, 1).astype(np.float32)


def paint(base, cls, pal, hatch, veil=0.0):
    """Draws the classes over base (float RGB). veil: the base is already darkened by a black veil of this
    opacity (frame of « Enregistrer une zone », sheet), so the colours are darkened the same way."""
    out = base.copy()
    p = PAL[pal]
    k = 1.0 - veil
    for c, (col, a) in p["fill"].items():
        m = (cls == c)[..., None] * a
        out = out * (1 - m) + np.array(col, np.float32) * k * m
    for c, (col, a) in p["hatch"].items():
        m = ((cls == c) * hatch)[..., None] * a
        out = out * (1 - m) + np.array(col, np.float32) * k * m
    return out


def restore(out, cap, mask):
    m = mask[..., None]
    return out * (1 - m) + cap * m


def classes(view, key, dy=0, info_grid=None):
    info, G = info_grid
    xs = np.arange(W) + 0.5
    ys = np.arange(H) + 0.5
    return classify(sample(info, G[key], view, xs, ys, dy=dy)), sample(info, G[key], view, xs, ys, dy=dy)


def global_origin(view, dy=0):
    v = VIEWS[view]
    mpp, z, gx, gy = georef(v)
    return gx - v["cx"], gy - (v["cy"] + dy)


figures = {}
letour = load_grid(GRIDS, "letour")
chamonix = load_grid(GRIDS, "chamonix")

# ---------- « Rando Hiver » near Argentière (rando-hiver-z14-sans-snowbase: SCAN 25, IGN Pentes 30 %, traces) ----------
cap = load("rando-hiver-z14-sans-snowbase.jpg")
cls_t, score_t = classes("letour", KEY, info_grid=letour)
gx0, gy0 = global_origin("letour")
hat = hatch_cover(gx0, gy0)
chrome_t = np.asarray(chrome_mask((W, H), CHROME["rando-hiver-z14"]), np.float32) / 255
chrome_t = np.maximum(chrome_t, ring_mask(540, 1200))
for pal in "ABC":
    out = restore(paint(cap, cls_t, pal, hat), cap, chrome_t)
    save(out, f"letour-{OP}-{pal}.jpg")
    if pal == "A":
        letour_A = out
shares = {k: round(float((cls_t[:2166] == c).mean()) * 100, 1) for k, c in (("bon", 3), ("moyen", 2), ("faible", 1),
                                                                            ("aucun", 0))}
figures["letour_shares"] = shares

# The same view under a sheet of a layer (fiche-ign-pentes) and alone (rando-hiver-z14-reference, under the panels
# drawn in HTML): the network drawn on the map, the chrome of the capture kept.
for name, out, shapes in (
        ("fiche-ign-pentes.jpg", f"fiche-{OP}-A.jpg",
         [("rect", 30, 30, 431, 118, 34), ("rect", 30, 130, 507, 218, 34), ("rect", 30, 230, 381, 318, 34),
          ("circle", 990, 2089, 58), ("rect", 32, 836, 1047, 2135, 42), ("rect", 0, 2166, 1080, 2400, 0)]),
        # the same map as conditions-zoom-altitude-et-ou.jpg, all tiles loaded, without the panel: under a panel
        # taller than the one of the capture
        ("rando-hiver-z14-reference.jpg", f"reference-{OP}-A.jpg", CHROME["rando-hiver-z14"])):
    capf = load(name)
    m = np.maximum(np.asarray(chrome_mask((W, H), shapes), np.float32) / 255, ring_mask(540, 1200))
    save(restore(paint(capf, cls_t, "A", hat), capf, m), out)

# Values at the point central (the centre ring) and the nearest cell at least « moyen » (origin: the point central).
info_t, G_t = letour
v = VIEWS["letour"]
mpp = georef(v)[0]
def at(key, x, y, grid=letour, view="letour", dy=0):
    i, g = grid
    return float(sample(i, g[key], view, np.array([x + 0.5]), np.array([y + 0.5]), dy=dy)[0, 0])
elev_key = "elev"
def elev_at(x, y, grid=letour, view="letour", dy=0):
    i, g = grid
    # The elevation grid is the DEM of the box: same sampling as the scores.
    return at(elev_key, x, y, grid, view, dy)
centre = dict(lonlat=screen_to_lonlat(v, 540, 1200))
for key in ("orange_voix", "sfr_voix", "bouygues_voix", "free_voix", "tous_voix", "free_data", "tous_data"):
    centre[key] = round(at(key, 540, 1200), 1)
centre["elev"] = round(elev_at(540, 1200))
# Nearest « moyen » or better for the operator, searched on the screen grid (every 2 px ≈ 10 m).
ys, xs = np.mgrid[0:H:2, 0:W:2]
ok = (score_t[0:H:2, 0:W:2] >= -10) & (ys < 2166)
d = np.hypot(xs - 540, ys - 1200)
d[~ok] = 1e9
i = np.unravel_index(np.argmin(d), d.shape)
nx, ny = int(xs[i]), int(ys[i])
dist = float(d[i]) * mpp
bearing = (math.degrees(math.atan2(nx - 540, -(ny - 1200))) + 360) % 360
centre["nearest"] = dict(x=nx, y=ny, metres=round(dist), bearing=round(bearing), score=round(at(KEY, nx, ny), 1),
                         elev=round(elev_at(nx, ny)), lonlat=screen_to_lonlat(v, nx, ny))
figures["centre"] = centre

# Antennas on the screen (from zoom 13 on): one pictogram per support, grey without the chosen operator.
sites = json.load(open(SITES))
ants = []
for s in sites:
    x, y = lonlat_to_screen(v, s["lon"], s["lat"])
    if 20 <= x <= W - 20 and 20 <= y <= 2140:
        ops = sorted({t[0] for t in s["systems"]})
        gens = {}
        for op, sysname, gen, az in s["systems"]:
            gens.setdefault(op, set()).add(gen)
        ants.append(dict(x=round(x), y=round(y), ops=ops, has_op=OP in ops, height=s["height"], sup_id=s["sup_id"],
                         lon=s["lon"], lat=s["lat"], commune=s.get("commune"), dates=s.get("dates", {}),
                         gens={k: sorted(g) for k, g in gens.items()}, azimuths=s["azimuths"]))
figures["antennas"] = ants

# A place with no network at all (« Tous les réseaux » aucun), for the member who stays silent.
none_all = (sample(info_t, G_t["tous_voix"], "letour", np.arange(0, W, 4) + 0.5, np.arange(0, 2166, 4) + 0.5) < -20)
yy, xx = np.nonzero(none_all)
figures["none_all"] = dict(count=int(none_all.sum()),
                           examples=[dict(x=int(xx[k] * 4), y=int(yy[k] * 4)) for k in range(0, len(xx), max(1, len(xx) // 12))])

# Map under a modal sheet: the status bar comes back, so the boxes and the map come down by 24 dp; the top strip is
# filled with the mirrored map (it lies under the status bar and the veil of the sheet, drawn in HTML).
shift = round(24 * DP)
def down(a):
    o = np.empty_like(a)
    o[shift:] = a[:H - shift]
    o[:shift] = a[shift:0:-1][:shift]
    return o
save(down(letour_A), f"letour-{OP}-A-bas.jpg")
save(down(cap), "letour-bas.jpg")
figures["sheet_shift"] = shift

# Thumbnails of the two layers (rows of « Cartes disponibles », state block of the sheets), light and dark.
for suffix, ground in (("", 246.0), ("-sombre", None)):
    g = np.full((H, W, 3), 246, np.float32) if ground else np.tile(np.array([23, 41, 48], np.float32), (H, W, 1))
    t = paint(g, cls_t, "A", hat)[860:1460, 240:840]
    Image.fromarray(np.clip(t, 0, 255).astype(np.uint8)).resize((168, 168), Image.LANCZOS).save(
        os.path.join(DST, f"vignette-reseau{suffix}.png"), optimize=True)

# ---------- Chamonix, OpenStreetMap (carte-position-eteinte, light and dark) ----------
cls_c, score_c = classes("chamonix", KEY, info_grid=chamonix)
gx0c, gy0c = global_origin("chamonix")
hat_c = hatch_cover(gx0c, gy0c)
chrome_c = np.asarray(chrome_mask((W, H), CHROME["carte-position-eteinte"]), np.float32) / 255
chrome_c = np.maximum(chrome_c, ring_mask(540, 1200))
for suffix in ("", "-sombre"):
    capc = load(f"carte-position-eteinte{suffix}.jpg")
    save(restore(paint(capc, cls_c, "A", hat_c), capc, chrome_c), f"chamonix-{OP}-A{suffix}.jpg")
figures["chamonix_shares"] = {k: round(float((cls_c[:2166] == c).mean()) * 100, 1)
                              for k, c in (("bon", 3), ("moyen", 2), ("faible", 1), ("aucun", 0))}

# ---------- « Enregistrer une zone » (same map as carte-position-eteinte, frame and veil of the app) ----------
FRAME = (162, 396, 918, None)  # inner edges of the frame lines; the bottom is hidden by the sheet
for suffix, name in (("", "enregistrer-zone-cartes-depliees-clair.jpg"),
                     ("-sombre", "enregistrer-zone-cartes-depliees-sombre.jpg")):
    capz = load(name)
    inside = np.zeros((H, W), np.float32)
    inside[396:1078, 163:917] = 1
    out_in = paint(capz, cls_c, "A", hat_c)
    out_out = paint(capz, cls_c, "A", hat_c, veil=0.467)
    out = out_in * inside[..., None] + out_out * (1 - inside[..., None])
    shapes = [("rect", 30, 30, 431, 118, 34), ("rect", 30, 130, 566, 218, 34),
              *([("rect", 26, 994, 232, 1048, 16)] if not suffix else []),  # « © OSM · IGN », light capture only
              ("circle", 990, 850, 54), ("circle", 990, 986, 54), ("circle", 164, 395, 31), ("circle", 917, 395, 31),
              ("rect", 0, 1076, 1080, 2400, 60), ("rect", 158, 392, 165, 1080, 0), ("rect", 914, 392, 922, 1080, 0),
              ("rect", 160, 392, 920, 399, 0)]
    m = np.asarray(chrome_mask((W, H), shapes), np.float32) / 255
    save(restore(out, capz, m), f"zone-{OP}-A{suffix}.jpg")

# Weights of the zone of the capture: the frame, from the tile counts of the screen (OpenStreetMap: 576 tiles of
# zooms 0 to 19 stored or to download; IGN Pentes: 30 tiles of zooms 1 to 16).
vc = VIEWS["chamonix"]
def tiles_of(bbox, z0, z1):
    w_, s_, e_, n_ = bbox
    n = 0
    for z in range(z0, z1 + 1):
        x0, y0 = lonlat_to_px(w_, n_, z)
        x1, y1 = lonlat_to_px(e_, s_, z)
        n += (int(x1 // 256) - int(x0 // 256) + 1) * (int(y1 // 256) - int(y0 // 256) + 1)
    return n
west, north = screen_to_lonlat(vc, 162, 396)
best = None
for yb in range(900, 1900, 2):
    east, south = screen_to_lonlat(vc, 918, yb)
    n_osm = tiles_of((west, south, east, north), 0, 19)
    n_ign = tiles_of((west, south, east, north), 1, 16)
    err = abs(n_osm - 576) + abs(n_ign - 30)
    if best is None or err < best[0]:
        best = (err, yb, n_osm, n_ign, (west, south, east, north))
err, yb, n_osm, n_ign, bbox = best
figures["zone"] = dict(frame_px=[162, 396, 918, yb], bbox=bbox, osm_tiles=n_osm, ign_tiles=n_ign, fit_error=err,
                       width_m=round((918 - 162) * georef(vc)[0]), height_m=round((yb - 396) * georef(vc)[0]))
json.dump(figures, open(os.path.join(GRIDS, "figures.json"), "w"), ensure_ascii=False, indent=1)
print(json.dumps({k: figures[k] for k in ("letour_shares", "centre", "chamonix_shares", "zone", "none_all")},
                 ensure_ascii=False))
print(len(ants), "antennes à l'écran", sum(a["has_op"] for a in ants), "avec", OP)
