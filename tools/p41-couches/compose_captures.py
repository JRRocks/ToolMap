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
from dem import lonlat_to_px, fetch_tile
from terrain_layers import Terrain, avalanche_layer, sun_layer, sun_position, over, SHADOW, SUN_FACE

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

# ---------- « Rando Hiver » near Argentière (letour), on OpenStreetMap ----------
# Since 2026-12-09 (rule 11 of the plan, answer of the user), no image shows the IGN SCAN 25: the « Rando Hiver »
# captures on it left the repository. The main session took the same view on OpenStreetMap the same day
# (osm-z14-ign-pentes-30.jpg: IGN Pentes at 30 %, SnowBase Map above 1550 m, ski tracks and pistes; the boxes,
# buttons and marks of the old capture, to the pixel): the network A on it. The view also gives the figures of the
# rapport (shares of the classes, the point central, the antennas, the place without any network, the weights).
cls_t, score_t = classes("letour", KEY, letour)
hat_t = hatch_cover(*global_origin("letour"))
figures["letour_shares"] = shares(cls_t, 2168)
mult_tA = multiplier(cls_t, "A", hat_t)
chrome_t = np.maximum(mask_of(CHROME["rando-hiver-z14"]), ring_mask(540, 1200))
save(lay(load("osm-z14-ign-pentes-30.jpg"), mult_tA, chrome_t), f"letour-osm-{OP}-A.jpg")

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

# Thumbnail of the network layer (MapThumbnail: rows of « Cartes disponibles » and of the stack, state block of the
# sheets): the tile of the layer, the colours its classes give a white map; they cover the whole square, so the grey
# the app lays under a thumbnail never shows, and it is the same in both themes.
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

# ---------- The favourite « Couverture » on Chamonix (answer 8 of 2026-12-09) ----------
# Its starting stack (answer 20: the user then orders it as any stack), from the top: « Ombre du soleil » (a proposed
# name; over every map, answer 9 b of p41-relief: « tout au-dessus »), the quiet zones (drawn by make_pages.py),
# « Risque d'avalanche », « Réseau mobile », OpenStreetMap. So the layer of the sun is a picture of its own
# (ombre-<hour>.png, RGBA, the whole screen), that make_pages.py lays over the zones and cuts out of the chrome as it
# cuts the zones; the risk alone (risque-avalanche.png) serves an order the user changed, the risk moved up over the
# zones (19-ordre-change). The two layers of the other sessions are computed by terrain_layers.py with the rules of
# their specs: the bulletin of the p41-pente-zone previews (Mont-Blanc, 8 December at 16:00, for the 9th: 3 above
# 2200 m, 2 below, mostly NW to E) and the sun of 9 December 2026 at 13:00 (12:00 UTC), when the shadow of the
# Aiguilles covers the south of the town and the sun strikes the slopes of the Brévent; the same at 13:55 (choice
# 17 a: the shadow of « now », its hour in the legend).
SUN_DAY, SUN_UTC, SUN_UTC_LATE = (2026, 12, 9), 12.0, 12.0 + 55 / 60
terr = Terrain("chamonix")
av_col, av_a, av_info = avalanche_layer(terr, lambda e: np.where(e >= 2200, 3, 2))
sun_az, sun_alt, _ = sun_position(VIEWS["chamonix"]["lat"], VIEWS["chamonix"]["lon"], *SUN_DAY, SUN_UTC)
sh_a, or_a, sun_info = sun_layer(terr, sun_az, sun_alt)
late_az, late_alt, _ = sun_position(VIEWS["chamonix"]["lat"], VIEWS["chamonix"]["lon"], *SUN_DAY, SUN_UTC_LATE)
sh_late, or_late, late_info = sun_layer(terr, late_az, late_alt)


def couverture(cap, chrome):
    """The layers of the favourite under the quiet zones, on the map of a capture, under its chrome: the network
    (« Produit ») and the avalanche risk. The same after sunset (choice 17 a), when the layer of the sun draws
    nothing."""
    m = over(cap * mult_cA, av_col, av_a)
    a = chrome[..., None]
    return cap * a + m * (1 - a)


def sun_picture(shadow, face, name):
    """The layer of the sun alone, RGBA: the orange of « Soleil de face », then the shadow over it (the two
    source-over steps of the map, in one colour and one opacity per pixel). Its colour is set to 0 where it is clear
    (smaller file)."""
    alpha = 1 - (1 - face) * (1 - shadow)
    colour = (rgb(SUN_FACE) * (face * (1 - shadow))[..., None] + rgb(SHADOW) * shadow[..., None]) / \
        np.maximum(alpha, 1e-6)[..., None]
    a8 = np.clip(alpha * 255 + 0.5, 0, 255).astype(np.uint8)
    c8 = np.where(a8[..., None] > 0, np.clip(colour * 255 + 0.5, 0, 255), 0).astype(np.uint8)
    Image.fromarray(np.dstack([c8, a8]), "RGBA").save(os.path.join(DST, name), optimize=True)


def risk_picture(name):
    """The layer « Risque d'avalanche » alone, RGBA (its colour and opacity per pixel), for an order the user changed
    (19-ordre-change): the risk over the quiet zones, laid by the page on chamonix-<op>-A.jpg (the same map with the
    network only)."""
    a8 = np.clip(av_a * 255 + 0.5, 0, 255).astype(np.uint8)
    c8 = np.where(a8[..., None] > 0, np.clip(av_col * 255 + 0.5, 0, 255), 0).astype(np.uint8)
    Image.fromarray(np.dstack([c8, a8]), "RGBA").save(os.path.join(DST, name), optimize=True)


for suffix in ("", "-sombre"):
    capc = load(f"carte-position-eteinte{suffix}.jpg")
    save(couverture(capc, chrome_c), f"couverture-A{suffix}.jpg")
sun_picture(sh_a, or_a, "ombre-1300.png")
sun_picture(sh_late, or_late, "ombre-1355.png")
risk_picture("risque-avalanche.png")
# under the sheet « Cartes et calques » (cartes-et-calques-calque-masque.jpg: the same map, the sheet from 1174)
capl = load("cartes-et-calques-calque-masque.jpg")
save(couverture(capl, np.maximum(chrome_c, mask_of([("rect", 32, 1174, 1048, 2400, 42)]))), "couverture-liste-A.jpg")
figures["couverture"] = dict(sun=dict(day=list(SUN_DAY), utc=SUN_UTC, azimuth=round(sun_az, 1),
                                      elevation=round(sun_alt, 1), shadow_share=round(sun_info["shadow_share"] * 100, 1),
                                      face_share=round(float((or_a > 0.05).mean()) * 100, 1)),
                             sun_late=dict(utc=round(SUN_UTC_LATE, 3), azimuth=round(late_az, 1),
                                           elevation=round(late_alt, 1),
                                           shadow_share=round(late_info["shadow_share"] * 100, 1),
                                           face_share=round(float((or_late > 0.05).mean()) * 100, 1)),
                             avalanche=dict(steep_share=round(av_info["steep_share"] * 100, 1),
                                            elevation=[round(float(av_info["elevation"].min())),
                                                       round(float(av_info["elevation"].max()))]),
                             dem=dict(tiles=terr.st["tiles"], mb=round(terr.st["bytes"] / 1e6, 1)))
# Thumbnails of the two layers (MapThumbnail: rows of « Cartes disponibles » and of the stack): the layer alone, on the
# grey the app lays under every thumbnail (MaterialTheme.toolMap.tile, #E2ECEF in the light theme: Theme.kt,
# MapsCommon.kt), which shows where the layer draws nothing; both are shown only in images of the light theme.
tile = np.broadcast_to(rgb("#E2ECEF") * 255.0, (H, W, 3)).astype(np.float32)
th_av = over(tile, av_col, av_a)[60:960, 0:900]
th_sun = over(over(tile, np.broadcast_to(rgb(SUN_FACE), tile.shape), or_a),
              np.broadcast_to(rgb(SHADOW), tile.shape), sh_a)[1300:2100, 140:940]
for arr, name in ((th_av, "vignette-avalanche.png"), (th_sun, "vignette-ombre.png")):
    Image.fromarray(np.clip(arr + 0.5, 0, 255).astype(np.uint8)).resize((168, 168), Image.LANCZOS).save(
        os.path.join(DST, name), optimize=True)

# ---------- The menu of the point central at L'Alpe d'Huez (menu-point-central.jpg, answer 10) ----------
# The network layer in the stack tints the map; the menu, the boxes, the waypoints, + −, the bar and the centre ring
# are drawn by the app over it. Every network passes there (the resort): « bon » everywhere.
alpemenu = load_grid(GRIDS, "alpemenu")
cls_am, _ = classes("alpemenu", KEY, alpemenu)
chrome_am = np.maximum(mask_of(CHROME["menu-point-central"]), ring_mask(540, 1200))
save(lay(load("menu-point-central.jpg"), multiplier(cls_am, "A", hatch_cover(*global_origin("alpemenu"))), chrome_am),
     f"alpe-menu-{OP}-A.jpg")
figures["alpemenu_shares"] = shares(cls_am, 2168)
info_am, G_am = alpemenu
figures["alpemenu_centre"] = {k: round(float(sample(info_am, G_am[k], "alpemenu", np.array([540.5]),
                                                    np.array([1200.5]))[0, 0]), 1)
                              for k in ("free_voix", "free_data", "orange_voix", "sfr_voix", "bouygues_voix",
                                        "tous_voix", "elev")}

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


def tile_range(bbox, z):
    w_, s_, e_, n_ = bbox
    x0, y0 = lonlat_to_px(w_, n_, z)
    x1, y1 = lonlat_to_px(e_, s_, z)
    return [(z, tx, ty) for tx in range(int(x0 // 256), int(x1 // 256) + 1)
            for ty in range(int(y0 // 256), int(y1 // 256) + 1)]


def calc_weight(view, bottom=2168, margin_m=30000):
    """« Calculer ici » for the map of a screen (question 7): the Terrarium tiles of zoom 12 under the screen and of
    zoom 11 in a margin of 30 km around it (the reach of the antennas), as for a zone (rapport § 4.5); real sizes of
    the tiles (cache of dem.py, fetched when missing). Also the tiles of zoom 12 of the ARCEP map under the screen."""
    vv = VIEWS[view]
    w_, n_ = screen_to_lonlat(vv, 0, 0)
    e_, s_ = screen_to_lonlat(vv, W, bottom)
    dlat = margin_m / 111_320.0
    dlon = margin_m / (111_320.0 * math.cos(math.radians((n_ + s_) / 2)))
    tiles = tile_range((w_, s_, e_, n_), 12) + tile_range((w_ - dlon, s_ - dlat, e_ + dlon, n_ + dlat), 11)
    st = {}
    for z, tx, ty in tiles:
        fetch_tile(z, tx, ty, st)
    return dict(tiles=len(tiles), z12=len(tile_range((w_, s_, e_, n_), 12)), bytes=st["bytes"],
                mb=round(st["bytes"] / 1e6, 1), arcep_tiles_z12=tiles_of((w_, s_, e_, n_), 12, 12))


figures["calc_weight"] = {v: calc_weight(v) for v in ("letour", "chamonix", "alpemenu")}
# Antennas on the map of Chamonix (« Réseau affiché », antennas on): under the pill « Légende » and above the bar.
figures["chamonix_antennas"] = antennas_on("chamonix", 20, 330, W - 20, 2140)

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
print(json.dumps({k: figures[k] for k in ("letour_shares", "centre", "chamonix_shares", "midi_shares", "zone", "arcep",
                                          "couverture", "alpemenu_shares", "alpemenu_centre", "calc_weight")},
                 ensure_ascii=False))
print(len(figures["chamonix_antennas"]), "antennes à Chamonix,", len(figures["antennas"]), "au Tour",
      sum(a["has_op"] for a in figures["antennas"]), "avec", OP,
      "· Midi :", [(a["sup_id"], a["x"], a["y"], a["ops"]) for a in figures["midi_antennas"]])
