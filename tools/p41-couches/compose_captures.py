"""Backgrounds of the previews, composed on the real captures (docs/previews/p41-captures): the computed network of
build_captures.py laid on the map of a capture in the blend « Produit » (multiply, ADR-111: dark names stay dark), cut
out at the exact shape of what the app draws over the map (boxes, buttons, bar, crosshair, status bar icons; their
shadows lie on the map and are multiplied with it), never mirrored nor moved: a sheet over the map is a capture of the
app in that state. Writes JPEGs and a JSON of figures (values at the point central, nearest « moyen », antennas on
screen, weights) for make_pages.py.

Usage: compose_captures.py <grids dir> <sites.json>
"""
import json, math, os, sys, zlib
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from capgeo import DP, CHROME, ROUTE_CHROME, ROUTE_PANEL_TOP, ROUTE_PILLS_BOTTOM, ROUTE_RING, load_grid, sample, \
    chrome_mask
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
IV_DY = -431  # itineraire-vide.jpg: the map of carte-position-eteinte.jpg moved 431 px up

# Palettes in the blend « Produit »: each class multiplies the map by a colour, the colour it gives a white map, which
# is also the swatch of the legend. A: blues, from the darkest (bon) to the lightest (faible), chosen so that the
# names of the map keep 87 to 96 % of their contrast under « bon » at the size of the screen (rapport § 12, D9; the
# PNG of the previews, reduced to 256 colours, keep a little less); « aucun »: the red hatching
# of the sketches (« Interdit », SketchFills: 9 dp apart, 2.4 dp wide) on a faint red ground. B: traffic light,
# plain. C: nothing where there is a network; orange hatching (faible), red hatching (aucun).
PAL = {
    "A": dict(fill={3: "#BDD9FA", 2: "#D6EAFC", 1: "#EBF5FE", 0: "#FCEBEB"}, hatch={0: "#EA6161"}),
    "B": dict(fill={3: "#B3E0B5", 2: "#EDEFA0", 1: "#FFD39A", 0: "#F7A6A4"}, hatch={}),
    "C": dict(fill={0: "#FCEBEB"}, hatch={1: "#FC9D26", 0: "#EA6161"}),
}
HATCH_GAP, HATCH_WIDTH = 9.0 * DP, 2.4 * DP  # SketchFills: 9 dp between lines, 2.4 dp wide, rising to the right


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], np.float32) / 255.0


def load(name):
    return np.asarray(Image.open(os.path.join(CAP, name)).convert("RGB")).astype(np.float32)


def save(arr, name, q=92):
    """JPEG without chroma subsampling: thin coloured edges (names, hatching, borders) keep their colour."""
    Image.fromarray(np.clip(arr + 0.5, 0, 255).astype(np.uint8)).save(os.path.join(DST, name), quality=q, subsampling=0,
                                                                     optimize=True, progressive=True)


def ring_mask(cx, cy, r0=13.0, r1=29.0):
    """The centre ring (crosshair) of the map: a ring from r0 to r1 around (cx, cy), antialiased."""
    yy, xx = np.mgrid[0:H, 0:W]
    d = np.hypot(xx + 0.5 - cx, yy + 0.5 - cy)
    return np.clip(np.minimum(d - r0 + 0.5, r1 - d + 0.5), 0, 1).astype(np.float32)


def hatch_cover(gx0, gy0):
    """Antialiased coverage of the hatching, anchored on the world (global pixels of the display zoom)."""
    yy, xx = np.mgrid[0:H, 0:W]
    u = ((xx + 0.5 + gx0) + (yy + 0.5 + gy0)) / math.sqrt(2.0)
    d = np.abs(((u + HATCH_GAP / 2) % HATCH_GAP) - HATCH_GAP / 2)
    return np.clip(HATCH_WIDTH / 2 + 0.5 - d, 0, 1).astype(np.float32)


def multiplier(cls, pal, hatch):
    """The colour (0..1) the map is multiplied by at each pixel."""
    p = PAL[pal]
    m = np.ones((H, W, 3), np.float32)
    for c, col in p["fill"].items():
        m = np.where((cls == c)[..., None], m * rgb(col), m)
    for c, col in p["hatch"].items():
        cov = ((cls == c) * hatch)[..., None]
        m = m * (1 - cov * (1 - rgb(col)))
    return m


def lay(cap, mult, chrome):
    """The layer under the chrome: where the app draws over the map (coverage `chrome`), the capture stays."""
    a = chrome[..., None]
    return cap * (a + (1 - a) * mult)


def mask_of(shapes):
    return np.asarray(chrome_mask((W, H), shapes), np.float32) / 255


def classes(view, key, grid, dy=0):
    info, G = grid
    s = sample(info, G[key], view, np.arange(W) + 0.5, np.arange(H) + 0.5, dy=dy)
    return classify(s), s


def global_origin(view, dy=0):
    v = VIEWS[view]
    mpp, z, gx, gy = georef(v)
    return gx - v["cx"], gy - (v["cy"] + dy)


def shares(cls, bottom):
    return {k: round(float((cls[:bottom] == c).mean()) * 100, 1)
            for k, c in (("bon", 3), ("moyen", 2), ("faible", 1), ("aucun", 0))}


figures = {"palettes": PAL}
letour = load_grid(GRIDS, "letour")
chamonix = load_grid(GRIDS, "chamonix")
midi = load_grid(GRIDS, "midi")
sites = json.load(open(SITES))

# ---------- « Rando Hiver » near Argentière (rando-hiver-z14-sans-snowbase: SCAN 25, IGN Pentes 30 %, traces) ----------
cap = load("rando-hiver-z14-sans-snowbase.jpg")
cls_t, score_t = classes("letour", KEY, letour)
hat_t = hatch_cover(*global_origin("letour"))
chrome_t = np.maximum(mask_of(CHROME["rando-hiver-z14"]), ring_mask(540, 1200))
for pal in "ABC":
    save(lay(cap, multiplier(cls_t, pal, hat_t), chrome_t), f"letour-{OP}-{pal}.jpg")
figures["letour_shares"] = shares(cls_t, 2168)
mult_tA = multiplier(cls_t, "A", hat_t)

# The same view under the sheet of a layer (fiche-ign-pentes) and alone (rando-hiver-z14-reference, under the panels
# drawn in HTML).
for name, out, key in (("fiche-ign-pentes.jpg", f"fiche-{OP}-A.jpg", "fiche-ign-pentes"),
                       ("rando-hiver-z14-reference.jpg", f"reference-{OP}-A.jpg", "rando-hiver-z14")):
    capf = load(name)
    save(lay(capf, mult_tA, np.maximum(mask_of(CHROME[key]), ring_mask(540, 1200))), out)

# Values at the point central (the centre ring) and the nearest cell at least « moyen » (origin: the point central).
v = VIEWS["letour"]
mpp = georef(v)[0]


def at(key, x, y, grid=letour, view="letour", dy=0):
    i, g = grid
    return float(sample(i, g[key], view, np.array([x + 0.5]), np.array([y + 0.5]), dy=dy)[0, 0])


centre = dict(lonlat=screen_to_lonlat(v, 540, 1200))
for key in ("orange_voix", "sfr_voix", "bouygues_voix", "free_voix", "tous_voix", "free_data", "tous_data"):
    centre[key] = round(at(key, 540, 1200), 1)
centre["elev"] = round(at("elev", 540, 1200))
ys, xs = np.mgrid[0:H:2, 0:W:2]
ok = (score_t[0:H:2, 0:W:2] >= -10) & (ys < 2168)
d = np.hypot(xs - 540, ys - 1200)
d[~ok] = 1e9
i = np.unravel_index(np.argmin(d), d.shape)
nx, ny = int(xs[i]), int(ys[i])
bearing = (math.degrees(math.atan2(nx - 540, -(ny - 1200))) + 360) % 360
centre["nearest"] = dict(x=nx, y=ny, metres=round(float(d[i]) * mpp), bearing=round(bearing),
                         score=round(at(KEY, nx, ny), 1), elev=round(at("elev", nx, ny)),
                         lonlat=screen_to_lonlat(v, nx, ny))
figures["centre"] = centre


def antennas_on(view, x0, y0, x1, y1, dy=0):
    vv = VIEWS[view]
    out = []
    for s in sites:
        x, y = lonlat_to_screen(vv, s["lon"], s["lat"])
        y += dy
        if x0 <= x <= x1 and y0 <= y <= y1:
            ops = sorted({t[0] for t in s["systems"]})
            gens = {}
            for op, sysname, gen, az in s["systems"]:
                gens.setdefault(op, set()).add(gen)
            out.append(dict(x=round(x, 1), y=round(y, 1), ops=ops, has_op=OP in ops, height=s["height"],
                            sup_id=s["sup_id"], lon=s["lon"], lat=s["lat"], commune=s.get("commune"),
                            dates=s.get("dates", {}), gens={k: sorted(g) for k, g in gens.items()},
                            azimuths=s["azimuths"], systems=s["systems"]))
    return out


# Antennas on the screen (from zoom 13 on): one pictogram per support, grey without the chosen operator.
figures["antennas"] = antennas_on("letour", 20, 20, W - 20, 2140)

# A place with no network at all (« Tous les réseaux » aucun), for the member who stays silent.
info_t, G_t = letour
none_all = (sample(info_t, G_t["tous_voix"], "letour", np.arange(0, W, 4) + 0.5, np.arange(0, 2168, 4) + 0.5) < -20)
yy, xx = np.nonzero(none_all)
figures["none_all"] = dict(count=int(none_all.sum()),
                           examples=[dict(x=int(xx[k] * 4), y=int(yy[k] * 4)) for k in range(0, len(xx), max(1, len(xx) // 12))])

# Thumbnail of the network layer (rows of « Cartes disponibles », state block of the sheets): the classes of the
# view as they look on a light map, the same in both themes (the map stays light in the dark theme).
white = np.full((H, W, 3), 255.0, np.float32)
t = (white * mult_tA)[860:1460, 240:840]
Image.fromarray(np.clip(t + 0.5, 0, 255).astype(np.uint8)).resize((168, 168), Image.LANCZOS).save(
    os.path.join(DST, "vignette-reseau.png"), optimize=True)

# ---------- Chamonix, OpenStreetMap (carte-position-eteinte, light and dark) ----------
cls_c, score_c = classes("chamonix", KEY, chamonix)
hat_c = hatch_cover(*global_origin("chamonix"))
chrome_c = np.maximum(mask_of(CHROME["carte-position-eteinte"]), ring_mask(540, 1200))
mult_cA = multiplier(cls_c, "A", hat_c)
for suffix in ("", "-sombre"):
    capc = load(f"carte-position-eteinte{suffix}.jpg")
    save(lay(capc, mult_cA, chrome_c), f"chamonix-{OP}-A{suffix}.jpg")
figures["chamonix_shares"] = shares(cls_c, 2168)

# ---------- The route editor on Chamonix (itineraire-vide.jpg) ----------
# The proposed panel is taller than the capture's (a card of one line): its top comes up from 1321 to 1025, and with
# the figures of the route and two legend pills at the top the crosshair stays where it is (capgeo.ROUTE_*): the map
# is the capture's own. What moves with the panel is cut out of the capture and set again 296 px higher with the
# shading it casts on the map (+ and −, the top edge of the panel, its corners, the beginning of its sides): the ratio
# of the capture to the same map without them (carte-position-eteinte.jpg, 431 px lower), laid on the map of the new
# place. Lower down, the sides of the panel cast the straight shadow measured beside it. The boxes give way to the map
# of carte-position-eteinte (the figures of the route take their place). Nothing is mirrored nor invented.
iv = load("itineraire-vide.jpg")
cpe = load("carte-position-eteinte.jpg")
yy, xx = np.mgrid[0:H, 0:W]
OFF = -IV_DY  # row y of itineraire-vide shows the map of row y + 431 of carte-position-eteinte
P_OLD = 1321
DY = P_OLD - ROUTE_PANEL_TOP  # 296


def lum(a):
    return a.mean(axis=2)


def box_mean(a, k):
    """Mean over a (2k+1) × (2k+1) square, edges included (summed-area table)."""
    p = np.pad(a, k + 1, mode="edge").cumsum(0).cumsum(1)
    n = 2 * k + 1
    return (p[n:, n:] - p[:-n, n:] - p[n:, :-n] + p[:-n, :-n])[:a.shape[0], :a.shape[1]] / (n * n)


def grow(mask, k):
    return box_mean(mask.astype(np.float32), k) > 1e-6


iv_chrome = mask_of([("rect", 32, P_OLD, 1048, 2136, 42), ("circle", 990, 1105, 58), ("circle", 990, 1241.5, 58)])
Y0, Y1 = 990, 1440  # rows of the capture whose shading moves (carte-position-eteinte is clean 431 px lower)
bare = cpe[Y0 + OFF:Y1 + OFF]
ratio = (lum(iv[Y0:Y1]) + 1) / (lum(bare) + 1)
valid = ~grow(iv_chrome[Y0:Y1] > 0.002, 2)  # 2 px away from what the app draws
ratio = np.where(valid, box_mean(ratio * valid, 2) / np.maximum(box_mean(valid.astype(np.float32), 2), 1e-6), 1.0)
for _ in range(6):  # into the antialiased edges of the panel and of the buttons: the nearest shading
    near = box_mean(ratio * valid, 1) / np.maximum(box_mean(valid.astype(np.float32), 1), 1e-6)
    newly = ~valid & grow(valid, 1)
    ratio = np.where(newly, near, ratio)
    valid = valid | newly
ratio = np.where(grow(iv_chrome[Y0:Y1] > 0.002, 40), ratio, 1.0)  # no shadow further than 40 px: no ghost of the map
T0, T1 = Y0 - DY, Y1 - DY  # 694 .. 1144: where it goes
moved = iv[Y0:Y1]
alpha = iv_chrome[Y0:Y1][..., None]
# the map of the new place without chrome: the capture, or carte-position-eteinte under the old + − and their shadow
m_new = iv[T0:T1].copy()
cut = (xx[T0:T1] >= 900) & (yy[T0:T1] >= 1020)
m_new[cut] = cpe[T0 + OFF:T1 + OFF][cut]
placed = moved + (m_new - bare) * ratio[..., None] * (1 - alpha)
region = ((xx[T0:T1] >= 880) | (yy[T0:T1] >= 985))[..., None]
route_base = iv.copy()
route_base[T0:T1] = np.where(region, placed, iv[T0:T1])
# the sides further down: the map without the capture's corner and its old + −, times the straight shadow measured
# beside the capture's panel (rows 1400 to 1440)
side = np.median(((lum(iv[1400:1440]) + 1) / (lum(cpe[1400 + OFF:1440 + OFF]) + 1)), axis=0)
side = box_mean(side[None, :], 1)[0]
margin = (xx < 32) | (xx >= 1048)
rows = slice(T1, 1400)
route_base[rows] = np.where(margin[rows][..., None], cpe[T1 + OFF:1400 + OFF] * side[None, :, None],
                            route_base[rows])
# the boxes give way to the map
under = np.zeros((H, W), bool)
for x0, y0, x1, y1 in ((24, 24, 437, 124), (24, 124, 574, 224)):
    under |= (xx >= x0) & (xx < x1) & (yy >= y0) & (yy < y1)
route_base[under] = np.roll(cpe, -OFF, axis=0)[under]  # row y: row y + 431 of carte-position-eteinte
cls_r, _ = classes("chamonix", KEY, chamonix, dy=IV_DY)
hat_r = hatch_cover(*global_origin("chamonix", dy=IV_DY))
chrome_r = np.maximum(mask_of(ROUTE_CHROME), ring_mask(*ROUTE_RING, 14.2, 27.8))
save(lay(route_base, multiplier(cls_r, "A", hat_r), chrome_r), f"itineraire-{OP}-A.jpg")
figures["route_camera"] = dict(crosshair=list(ROUTE_RING), panel_top=ROUTE_PANEL_TOP, pills_bottom=ROUTE_PILLS_BOTTOM,
                               dy=IV_DY, moved=DY)

# ---------- The sheet of the waypoint « Aiguille du Midi » (waypoint-fiche-menu.jpg) ----------
# Its menu ⋮ is open over the map: above the sheet, the map of waypoint-fiche-sombre.jpg (the same map, the same veil,
# the same pixels outside the boxes, the status bar and the sheet) takes its place.
wm = load("waypoint-fiche-menu.jpg")
ws = load("waypoint-fiche-sombre.jpg")
clean = wm.copy()
pop = (xx >= 740) & (yy >= 940) & (yy < 1389)
clean[pop] = ws[pop]
# Status bar icons: where the light and dark captures differ in the status bar (dark icons on the light one).
glyph = ((np.abs(wm - ws).sum(axis=2) > 45) & (yy < 63)).astype(np.float32)
glyph = np.maximum.reduce([np.roll(np.roll(glyph, dy_, 0), dx_, 1) for dy_ in (-1, 0, 1) for dx_ in (-1, 0, 1)])
cls_m, _ = classes("midi", KEY, midi)
hat_m = hatch_cover(*global_origin("midi"))
chrome_m = np.maximum(mask_of(CHROME["waypoint-fiche-menu"]), glyph)
save(lay(clean, multiplier(cls_m, "A", hat_m), chrome_m), f"midi-fiche-{OP}-A.jpg")
figures["midi_shares"] = shares(cls_m, 1389)
figures["midi_antennas"] = antennas_on("midi", 30, 70, W - 30, 1360)

# ---------- « Enregistrer une zone »: weights of the zone of the capture ----------
# The frame, from the tile counts of the screen (OpenStreetMap: 576 tiles of zooms 0 to 19 stored or to download;
# IGN Pentes: 30 tiles of zooms 1 to 16).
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
                       width_m=round((918 - 162) * georef(vc)[0]), height_m=round((yb - 396) * georef(vc)[0]),
                       arcep_tiles_z12=tiles_of(bbox, 12, 12))

# ---------- Weight of the class tiles (mode Carte ARCEP), measured on the classes of the calculation ----------
# A tile of classes: 256 × 256 cells of zoom 12 (≈ 27 m at 45° N), one value per cell (0 aucune to 3 très bonne),
# one per layer (4 operators and « Tous les réseaux », each for « Appels et SMS » and « Internet »: 10 layers).
# The classes of the calculation, at the cells of zoom 12 of the « Rando Hiver » box, as a 2-bit PNG (filters and
# deflate): the bytes per cell, times 65 536, give a tile. The ARCEP maps, made of large polygons, are smoother:
# their tiles weigh less (upper bound).
info_t, G_t = letour
sizes = {}
for key in ("free_voix", "orange_voix", "tous_voix", "free_data"):
    c = classify(G_t[key]).astype(np.uint8)
    im = Image.fromarray(c, "L").convert("P")
    im.putpalette([0, 0, 0, 85, 85, 85, 170, 170, 170, 255, 255, 255] + [0] * 756)
    path = os.path.join(GRIDS, f"classes-{key}.png")
    im.save(path, optimize=True, bits=2)
    sizes[key] = round(os.path.getsize(path) / c.size * 65536)
bbox_t = (info_t["bbox"]["west"], info_t["bbox"]["south"], info_t["bbox"]["east"], info_t["bbox"]["north"])
figures["arcep"] = dict(bytes_per_tile=sizes, cells=int(G_t["free_voix"].size),
                        screen_tiles_z12=tiles_of(bbox_t, 12, 12))
json.dump(figures, open(os.path.join(GRIDS, "figures.json"), "w"), ensure_ascii=False, indent=1)
print(json.dumps({k: figures[k] for k in ("letour_shares", "centre", "chamonix_shares", "midi_shares", "zone", "arcep")},
                 ensure_ascii=False))
print(len(figures["antennas"]), "antennes à l'écran", sum(a["has_op"] for a in figures["antennas"]), "avec", OP,
      "· Midi :", [(a["sup_id"], a["x"], a["y"], a["ops"]) for a in figures["midi_antennas"]])
