"""Question 9 of the p41-relief previews: the overlays of the « Soleil et vue » tool over a slope layer, on captures
of the app: how much each of the three variants changes what the slope layer shows, and the backgrounds of today and b.

Usage: slope_layers.py <capture at 100 %> <dem cache> <output folder> <capture with no slope layer> <capture at 30 %>
The captures (2026-12-09, docs/previews/p41-captures/ at commit 4fde72b): the favourite « Rando Hiver » on
OpenStreetMap, displayed zoom 14.4, same view; IGN Pentes at 100 %, hidden, and at 30 % (its setting in the
favourite): osm-z14-ign-pentes-100.jpg, osm-z14-sans-ign-pentes.jpg, osm-z14-ign-pentes-30.jpg. Those of 2026-12-08
(rando-hiver-z14-*.jpg) showed the IGN SCAN 25 under the layer: no image may come from them.

Georeferencing: the centre point, the ring at the centre of the 1080 x 2400 screen, is at the coordinates of the first
info box; the second gives the scale, 1:84,059 on a 2.625 density screen (ScaleBar.denominator): 5.08 m per pixel, the
displayed zoom 14.385 of 256 px tiles; north up. Checked against the relief (printed): the slope of the DEM correlates
best with the coloured pixels with no shift, and its mean grows from one IGN class to the next.

What the slope layer colours: the two captures with and without it differ wherever it colours the map, partly on the
edges of its patches. Per pixel, its coverage c (0: the map shows through, 1: the layer's colour alone) is fitted as
capture - bare map = a (L_j - bare map) + b (L_k - bare map), a, b >= 0, a + b <= 1, for the pair of IGN colours L that
fits best (c = a + b), and taken as 0 where the captures differ by NOISE_DE or less (JPEG noise). The points coloured
by the layer are those where the captures differ by more than COLOURED_DE. Among them, a point belongs to the class
of the nearest IGN colour (30-35, 35-40, 40-45, over 45 degrees, medians read on the capture) when it is within
READ_DE CIEDE2000 of it; the others are the edges of the patches and the mixes of two classes (EDGE_DE: clearly
coloured edges). A point of the bare map that has the colour of a class (the layer does not colour it) is not a class
point. Inside its patches the layer is opaque (the capture does not follow the bare map there, printed): a class
point with class points all around is fully covered; those on the edge of a patch keep the fitted coverage.

Overlays (spec § 6.2, choices 2 b and 4 a): shadow and sun-facing slopes on 8 December 2026 at 11:00, as in
make_previews.py; the viewshed of the « Vue » tab from OBSERVER, radius 2 km, eye and target 1.7 m.

Variants, for the layer at opacity o (1, or 0.30 in the favourite), D being what the overlay changes on the bare map B
(D = overlay(B) - B):
- a (not retained): the slope layer above the overlays (layer order): capture + (1 - o c) D. At 100 %, nothing changes
  where the layer covers the map, and its edges get the part of the overlay that their coverage lets through;
- b (retained, question 9, 2026-12-09): the overlays above every layer, as validated: overlay(capture);
- c (not retained): as a, plus the hatching of the shadow (Soleil) or of the visible area (Vue) above every layer.

The screens show the whole capture, its bottom bar included (16 and 23 as captured; one more row of the bar makes
them 916 CSS px tall, a whole number, so that the page draws the map pixel for pixel). With the tool open (18, 21, 25),
the app lifts the end column (swap, +, -) 8 dp above the tool panel (MapChromeLayout, lift = panel + 12 dp): the
column is taken out of the map (HOLE, filled from its edges: only a sliver of the - button shows under the panel) and
the page draws it above the panel from boutons.png, cut from the capture.

Measures (pentes.js), over the map above the bar, the end column and the widgets left out: per class, the share of
its points under an overlay, and there the mean CIEDE2000 difference between the capture and the variant, the share
changed visibly (over 2) and the share read as another class or as none; on the edges the same, with the share
darkened or tinted by more than 5; per pair of neighbouring classes, their difference drawn on the same spot, before
and after. At 30 %, the same, and what the sun-facing orange makes of the bare map: read as a veiled class. The
hatching of c is measured at the screen's resolution and on the page's backgrounds (824 px wide, before the JPEG,
under the page's panel included); the specification (§ 10) cites both. c is no longer drawn: images 19 and 22, which
showed it, are withdrawn.
"""
import datetime as dt
import json
import math
import os
import sys

import numpy as np
from PIL import Image
from scipy import ndimage, sparse
from scipy.sparse.linalg import spsolve

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import colour as CL  # noqa: E402
import dem as D  # noqa: E402
import shadow as SH  # noqa: E402
import sun as S  # noqa: E402
import view as V  # noqa: E402

cap_path, cache, out, base_path, ref30_path = sys.argv[1:6]
os.makedirs(out, exist_ok=True)
LAT, LON = 45.97860, 6.95670                  # the centre point (first info box of the capture)
DENOMINATOR, DENSITY = 84059.0, 2.625         # second info box; a 420 dpi screen
CENTRE = (540.0, 1200.0)                      # the ring, at the centre of the screen
TZ = dt.timezone(dt.timedelta(hours=1))
DAY = dt.date(2026, 12, 8)
TIME = dt.datetime(2026, 12, 8, 11, 0, tzinfo=TZ)    # sun and shade share the map (shadow on 66 % of it)
W_CSS, DPR = 412, 2
OUT_W, OUT_H = W_CSS * DPR, int(round(2400 * W_CSS * DPR / 1080.0))   # 824 x 1831: the whole capture, bar included
# The page's screen is a whole number of CSS px tall: Chromium paints a 915.5 px box over 916 px and would stretch the
# map by one row (blurring the hatching and the edges of the patches). The images get one more row of the bar.
PAGE_H = 2 * math.ceil(OUT_H / 2)             # 1832
SCALE = W_CSS / 1080.0                        # CSS px per capture px; 1 dp = 1.0014 CSS px
BAR_ROW = 2168                                # first row of the app's bottom bar (88.4 dp to the bottom)
PANEL_GAP_DP, CHROME_GAP_DP = 12.0, 8.0       # tool panel 12 dp above the bar; end column 8 dp above the panel
BOXES = [(32, 34, 427, 113), (32, 134, 503, 213), (32, 234, 377, 313)]   # info boxes (inclusive px), corner radius
BOX_R, RING_R = 32.0, 27.0
# The end column, aligned on its right edge (1047): the swap button (40 dp, corners of 12 dp, centred in its 48 dp
# touch target), then the + and - discs (44 dp), 8 dp apart, the - disc 8 dp above the bar. Edges in capture px.
SQUARE = (931.5, 1758.0, 1036.5, 1863.0, 31.5)
DISCS, DISC_R = [(989.25, 1952.25), (989.25, 2088.75)], 57.75
SPRITE = (921, 1748, 1058, 2160)              # the sprite of the column: x0, y0, x1, y1 (exclusive)
OBSERVER = (500.0, 640.0)                     # capture px: above the village, 1570 m (sees 53 % of its disc)
RADIUS, EYE, TARGET, K = 2000.0, 1.7, 1.7, 0.13
READ_DE, VISIBLE_DE, NOISE_DE, COLOURED_DE, EDGE_DE = 12.0, 2.0, 3.0, 5.0, 15.0
SHADOW, ORANGE, TEAL = (35, 57, 91), (245, 176, 65), (20, 145, 140)
HATCH_DP, HATCH_W_DP, HATCH_ALPHA = 6.0, 1.2, 0.8
ALPHA30 = 0.30
NAMES = ["30–35°", "35–40°", "40–45°", "> 45°"]


def load(path):
    im = Image.open(path).convert("RGB")
    assert im.size == (1080, 2400), im.size
    return np.asarray(im, dtype=np.float64)


cap0, base0, ref0 = load(cap_path), load(base_path), load(ref30_path)
H, W = cap0.shape[:2]
yy, xx = np.mgrid[0:H, 0:W].astype(np.float64)
mpp = DENOMINATOR * 0.0254 / 160.0 / DENSITY
zoom = math.log2(2 * math.pi * D.R_WEB * math.cos(math.radians(LAT)) / (256.0 * mpp))
f13 = 2.0 ** (zoom - 13)
cxz, cyz = D.lonlat_to_px(LON, LAT, zoom)


def to13(x, y):
    """Global zoom-13 pixel coordinates of positions on the capture (pixel centres at + 0.5)."""
    return (cxz + (x - CENTRE[0])) / f13, (cyz + (y - CENTRE[1])) / f13


X13, Y13 = to13(xx + 0.5, yy + 0.5)
print(f"capture: {mpp:.3f} m per px, displayed zoom {zoom:.3f}, 500 m = {500.0 / mpp:.1f} px, "
      f"map {W * mpp / 1000:.1f} x {BAR_ROW * mpp / 1000:.1f} km above the bar")

# --- Widgets drawn above the map: the info boxes (rounded rectangles, 2 px of shadow), the centre ring and the bar
# stay as captured on every screen; the end column is lifted with the tool open.
ui = np.zeros((H, W), bool)
for x0, y0, x1, y1 in BOXES:
    qx = np.clip(xx + 0.5, x0 + BOX_R, x1 + 1 - BOX_R)
    qy = np.clip(yy + 0.5, y0 + BOX_R, y1 + 1 - BOX_R)
    ui |= np.hypot(xx + 0.5 - qx, yy + 0.5 - qy) <= BOX_R + 2.0
ui |= np.hypot(xx + 0.5 - CENTRE[0], yy + 0.5 - CENTRE[1]) <= RING_R
ui |= yy >= BAR_ROW


def column_distance(x, y):
    """Signed distance (capture px) to the edge of the end column's three buttons, negative inside."""
    sx0, sy0, sx1, sy1, r = SQUARE
    qx = np.abs(x - (sx0 + sx1) / 2.0) - ((sx1 - sx0) / 2.0 - r)
    qy = np.abs(y - (sy0 + sy1) / 2.0) - ((sy1 - sy0) / 2.0 - r)
    d = np.hypot(np.maximum(qx, 0.0), np.maximum(qy, 0.0)) + np.minimum(np.maximum(qx, qy), 0.0) - r
    for cx, cy in DISCS:
        d = np.minimum(d, np.hypot(x - cx, y - cy) - DISC_R)
    return d


col_d = column_distance(xx + 0.5, yy + 0.5)
# The column and its shadow (elevation 3 to 6 dp: a few px, more below), taken out of the map with the tool open.
HOLE = ((col_d <= 6.0) | (column_distance(xx + 0.5, yy - 3.5) <= 6.0)) & (yy < BAR_ROW)


def fill(rgb, hole):
    """The pixels of hole filled from the pixels around: Laplace's equation, solved for each channel."""
    ys, xs = np.nonzero(hole)
    idx = -np.ones(hole.shape, np.int64)
    idx[ys, xs] = np.arange(len(ys))
    n = len(ys)
    rows, cols, vals, diag, rhs = [], [], [], np.zeros(n), np.zeros((n, 3))
    for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        ny, nx = ys + dy, xs + dx
        ok = (ny >= 0) & (ny < hole.shape[0]) & (nx >= 0) & (nx < hole.shape[1])
        diag[ok] += 1.0
        inner = ok.copy()
        inner[ok] = hole[ny[ok], nx[ok]]
        rows.append(np.nonzero(inner)[0])
        cols.append(idx[ny[inner], nx[inner]])
        vals.append(-np.ones(inner.sum()))
        edge = ok & ~inner
        rhs[edge] += rgb[ny[edge], nx[edge]]
    a = sparse.csr_matrix((np.concatenate(vals + [diag]), (np.concatenate(rows + [np.arange(n)]),
                                                           np.concatenate(cols + [np.arange(n)]))), shape=(n, n))
    res = rgb.copy()
    sol = spsolve(a.tocsc(), rhs)
    res[ys, xs] = sol
    return res


cap, base, ref30 = (fill(c, HOLE) for c in (cap0, base0, ref0))
region = (yy < BAR_ROW) & ~ui & ~HOLE
print(f"end column taken out of the map: {HOLE.sum()} px, filled from its edges in the three captures")

# The sprite of the column, cut from the capture with no slope layer: the buttons' pixels inside, their edge in the
# colour just inside it (no map colour), anti-aliased over a pixel; the page adds their shadow.
sx0, sy0, sx1, sy1 = SPRITE
sub = (slice(sy0, sy1), slice(sx0, sx1))
cov = np.clip(0.5 - col_d[sub], 0.0, 1.0)
inside = col_d[sub] <= -2.5
band = (col_d[sub] > -5.0) & (col_d[sub] <= -2.5)
sprite = base0[sub].copy()
disc_part = np.zeros(band.shape, bool)
for cx, cy in DISCS:
    disc_part |= np.hypot(xx[sub] + 0.5 - cx, yy[sub] + 0.5 - cy) <= DISC_R + 1.0
edge_colour = {"disc": np.median(sprite[band & disc_part], axis=0), "square": np.median(sprite[band & ~disc_part], axis=0)}
for key, part in (("disc", disc_part), ("square", ~disc_part)):
    sprite[~inside & part] = edge_colour[key]
rgba = np.dstack([np.clip(np.rint(sprite), 0, 255), np.rint(cov * 255.0)]).astype(np.uint8)
Image.fromarray(rgba, "RGBA").save(os.path.join(out, "boutons.png"), optimize=True)
print("sprite of the end column: edges " + ", ".join(f"{k} {tuple(int(round(v)) for v in c)}" for k, c in edge_colour.items()))

# --- What the slope layer colours, and its classes.
r, g, b = cap[..., 0], cap[..., 1], cap[..., 2]
rough = [(r > 220) & (g > 200) & (b < 70), (r > 220) & (g > 80) & (g < 150) & (b < 70), (r > 200) & (g < 45) & (b < 45),
         (r > 180) & (r < 235) & (g > 110) & (g < 160) & (b > 150) & (b < 205)]
legend = np.array([np.median(cap[m & region], axis=0) for m in rough])
legend_lab = CL.srgb_to_lab(legend)
lab0, lab_base = CL.srgb_to_lab(cap), CL.srgb_to_lab(base)
diff = CL.ciede2000(lab0, lab_base)


def classify(lab):
    d = np.stack([CL.ciede2000(lab, legend_lab[k]) for k in range(4)], axis=-1)
    c = np.argmin(d, axis=-1) + 1
    c[np.min(d, axis=-1) > READ_DE] = 0
    return c


def coverage():
    """Coverage of the slope layer per pixel: the best fit over the pairs of IGN colours (module docstring)."""
    dd = cap - base
    best_res, best = np.full((H, W), np.inf), np.zeros((H, W))
    for j in range(4):
        for k in range(j + 1, 4):
            u, v = legend[j] - base, legend[k] - base
            uu, vv, uv = (u * u).sum(-1), (v * v).sum(-1), (u * v).sum(-1)
            du, dv = (dd * u).sum(-1), (dd * v).sum(-1)
            det = uu * vv - uv * uv
            with np.errstate(divide="ignore", invalid="ignore"):
                aa, bb = (du * vv - dv * uv) / det, (dv * uu - du * uv) / det
            ok = (aa >= 0) & (bb >= 0) & (aa + bb <= 1) & np.isfinite(aa) & np.isfinite(bb)
            w = u - v
            a2 = np.clip(((dd - v) * w).sum(-1) / np.maximum((w * w).sum(-1), 1e-9), 0, 1)
            cands = [(np.where(ok, aa, 0.0), np.where(ok, bb, 0.0), ok),
                     (np.clip(du / np.maximum(uu, 1e-9), 0, 1), 0.0, True),
                     (0.0, np.clip(dv / np.maximum(vv, 1e-9), 0, 1), True),
                     (a2, 1.0 - a2, True)]
            for ca, cb, cok in cands:
                res = dd - np.asarray(ca)[..., None] * u - np.asarray(cb)[..., None] * v
                res = np.where(cok, (res * res).sum(-1), np.inf)
                better = res < best_res
                best_res = np.where(better, res, best_res)
                best = np.where(better, np.asarray(ca) + np.asarray(cb), best)
    return np.where(diff > NOISE_DE, np.clip(best, 0.0, 1.0), 0.0)


coloured = region & (diff > COLOURED_DE)
cls_read = classify(lab0)
cls = np.where(coloured, cls_read, 0)
slope = cls > 0
# Inside its patches the layer is opaque: there the capture does not follow the bare map at all (printed below); the
# fit's spread inside them is noise. The class points away from the edge of the patches are fully covered, those on
# their edge (next to a point of no class) and the other coloured points keep the fitted coverage.
fitted = coverage()
interior = ndimage.binary_erosion(slope, structure=np.ones((3, 3), bool))
cover = np.where(interior, 1.0, fitted)
# Under the lifted column the map is a guess, filled from its edges; its coverage is filled likewise (a fit on filled
# colours would draw shapes there), so that the sliver left under the panel follows the layer order of a.
cover = fill(np.repeat(cover[..., None], 3, axis=2), HOLE)[..., 0]
lum = np.array([0.299, 0.587, 0.114])
for k in range(1, 5):
    m = ndimage.binary_erosion(cls == k, iterations=4)
    lc, lb = cap[m] @ lum, base[m] @ lum
    print(f"inside the {NAMES[k - 1]} patches ({m.sum()} px, 4 px from their edge): the capture's luminance follows the "
          f"bare map's with a slope of {np.polyfit(lb, lc, 1)[0]:.3f} (correlation {np.corrcoef(lb, lc)[0, 1]:.3f}); "
          f"fitted coverage p5 {np.percentile(fitted[m], 5):.2f}")
edges = coloured & (cls == 0) & (diff > EDGE_DE)
faint = coloured & (cls == 0) & (diff <= EDGE_DE)
bare_like = region & (cls_read > 0) & ~coloured
print("IGN colours read on the capture: " + ", ".join(f"{n} {tuple(int(round(v)) for v in c)}" for n, c in zip(NAMES, legend)))
print("share of the map: " + ", ".join(f"{n} {np.mean(cls[region] == k + 1) * 100:.1f} %" for k, n in enumerate(NAMES)) +
      f", no class {np.mean(cls[region] == 0) * 100:.1f} %")
print(f"coloured by the layer: {coloured.sum()} px; class points {slope.sum()}, edges (over {EDGE_DE:.0f}) {edges.sum()} "
      f"({edges.sum() / slope.sum() * 100:.1f} % of the class points), faintly ({COLOURED_DE:.0f} to {EDGE_DE:.0f}) {faint.sum()}; "
      f"bare map in a class colour (not coloured by the layer) {bare_like.sum()}")
cov_stats = {
    "class_points": int(slope.sum()), "edges": int(edges.sum()), "faint": int(faint.sum()), "bare_like": int(bare_like.sum()),
    "edges_pct_of_classes": round(float(edges.sum() / slope.sum() * 100), 1),
    "class_edge_points": int((slope & ~interior).sum()),
    "cover_class_edge_pct": [round(float(v), 3) for v in np.percentile(cover[slope & ~interior], [5, 25, 50, 75])],
    "cover_edges_pct": [round(float(v), 3) for v in np.percentile(cover[edges], [5, 25, 50, 75, 95])],
}
print(f"coverage: class points on the edge of the patches {cov_stats['class_edge_points']} px, p5/p25/p50/p75 "
      f"{cov_stats['cover_class_edge_pct']}; edges p5/p25/p50/p75/p95 {cov_stats['cover_edges_pct']}")

# --- Relief on the capture's pixels, and the check of the georeferencing.
dem = D.Dem(cache)
E = dem.sample(13, X13.ravel(), Y13.ravel()).reshape(H, W)
cell13 = D.metres_per_px(LAT, 13)
gx0, gy0 = int(X13.min()) - 3, int(Y13.min()) - 3
G = dem.levels[13].grid(gx0, gy0, int(X13.max()) + 4 - gx0, int(Y13.max()) + 4 - gy0).astype(np.float64)
gdy, gdx = np.gradient(G, cell13)             # grid rows go south


def at(a, x, y):
    return SH.bilinear(a, x - gx0 - 0.5, y - gy0 - 0.5)


dzx, dzn = at(gdx, X13, Y13), -at(gdy, X13, Y13)
norm = np.sqrt(1.0 + dzx * dzx + dzn * dzn)
slope13 = np.degrees(np.arctan(np.hypot(gdx, gdy)))
deg = at(slope13, X13, Y13)
print("mean slope of the relief (30 m DEM) per IGN class: no class " +
      f"{np.nanmean(deg[region & ~coloured]):.1f}°, " + ", ".join(f"{n} {np.nanmean(deg[cls == k + 1]):.1f}°" for k, n in enumerate(NAMES)))
sub4 = (slice(0, BAR_ROW, 4), slice(0, W, 4))
steep = slope[sub4].astype(np.float64)
ok4 = region[sub4]
best = []
for dy in range(-40, 41, 4):
    for dx in range(-40, 41, 4):
        s = at(slope13, X13[sub4] + dx / f13, Y13[sub4] + dy / f13)
        v = ok4 & np.isfinite(s)
        best.append((float(np.corrcoef(s[v], steep[v])[0, 1]), dx, dy))
best.sort(reverse=True)
c00 = [c for c, dx, dy in best if dx == 0 and dy == 0][0]
print(f"georeferencing: correlation of the relief's slope with the coloured pixels {c00:.3f} as placed; best shift "
      f"{best[0][1]:+d}, {best[0][2]:+d} px ({best[0][0]:.3f}), next {best[1][1]:+d}, {best[1][2]:+d} px ({best[1][0]:.3f})")

# --- Overlays.
el, az = S.position(TIME.timestamp() * 1000.0, LAT, LON)
dd, cells, reach = SH.depth_at(dem, X13, Y13, float(np.nanmin(E)), az, el, cell13)
shade = np.clip(dd / 6.0, 0.0, 1.0)
sun_vec = (math.sin(math.radians(az)) * math.cos(math.radians(el)),
           math.cos(math.radians(az)) * math.cos(math.radians(el)), math.sin(math.radians(el)))
cos_inc = (-dzx * sun_vec[0] - dzn * sun_vec[1] + sun_vec[2]) / norm
warm = 0.34 * np.clip((cos_inc - 0.30) / 0.60, 0.0, 1.0) * (1.0 - shade)
ox, oy = to13(OBSERVER[0], OBSERVER[1])
polar = V.viewshed(dem, ox, oy, EYE, RADIUS, K, rays=2880)
clear = V.clearance(polar, X13, Y13, E, TARGET)
inview = ~np.isnan(clear)
visible = inview & (clear >= 0.0)
o_ground = float(dem.sample(13, [ox], [oy])[0])
print(f"{TIME:%d %b %H:%M}: sun az {az:.1f} el {el:.1f}, shadow on {np.mean(dd[region] > 0) * 100:.0f} % of the map; "
      f"viewshed from px {OBSERVER} ({o_ground:.0f} m): {visible[region].sum() / (inview & region).sum() * 100:.0f} % visible")


def hatch():
    """Coverage (0 to 1) of lines from the bottom left to the top right, HATCH_DP apart and HATCH_W_DP wide."""
    p, w = HATCH_DP * DENSITY, HATCH_W_DP * DENSITY
    t = ((xx + yy + 1.0) / math.sqrt(2.0)) % p
    return np.clip(w / 2.0 + 0.5 - np.abs(t - p / 2.0), 0.0, 1.0)


def over(rgb, color, alpha):
    return rgb * (1.0 - alpha[..., None]) + np.array(color, float) * alpha[..., None]


def sel(a, m):
    return a if m is None else a[m]


lines = hatch()
# Per tab: the overlay (on all pixels, or on the pixels m), its hatching colour and amount, and where it shows.
OVERLAY = {"soleil": (lambda x, m=None: over(over(x, ORANGE, sel(warm, m)), SHADOW, 0.46 * sel(shade, m)), SHADOW, shade,
                      (shade > 0.02) | (warm > 0.02)),
           "vue": (lambda x, m=None: over(x, TEAL, 0.40 * sel(visible.astype(np.float64), m)), TEAL, visible.astype(np.float64),
                   visible)}
# The two overlays of the Soleil tab apart: the shadow (6 m deep or more) and the sun-facing orange out of the shadow.
PARTS = {"soleil": {"ombre": shade >= 1.0, "orange": (warm >= 0.05) & (shade <= 0.0)}, "vue": {}}
WANTED = {tab: dict(PARTS[tab], all=OVERLAY[tab][3]) for tab in OVERLAY}


def variants(tab, x, o):
    """The three variants of a tab over the capture x of the layer at opacity o."""
    ov, colour, amount, _ = OVERLAY[tab]
    a = x + (1.0 - o * cover)[..., None] * (ov(base) - base)
    return {"a": a, "b": ov(x), "c": over(a, colour, HATCH_ALPHA * lines * amount)}


def save(rgb, name, src):
    rgb = np.where(ui[..., None], src, rgb)
    im = Image.fromarray(np.clip(np.rint(rgb), 0, 255).astype(np.uint8))
    # JPEG without chroma subsampling (4:4:4): a 2 x 2 subsampling would spread the colour of the thin hatching and
    # of the patches' edges over the pixels around them.
    im = np.asarray(im.resize((OUT_W, OUT_H), Image.LANCZOS))
    im = np.concatenate([im, np.repeat(im[-1:], PAGE_H - OUT_H, axis=0)])
    Image.fromarray(im).save(os.path.join(out, name), quality=86, optimize=True, subsampling=0)


def class_rows(under, de, cls1):
    rows = []
    for k in range(1, 5):
        m = cls == k
        u = m & under
        rows.append({
            "class": NAMES[k - 1], "pixels": int(m.sum()), "under_pct": round(float(u.sum() / m.sum() * 100), 1),
            "de_under": round(float(de[u].mean()), 1), "changed_pct": round(float(np.mean(de[u] > VISIBLE_DE) * 100), 1),
            "other_pct": round(float(np.mean((cls1[u] != k) & (cls1[u] != 0)) * 100), 1),
            "none_pct": round(float(np.mean(cls1[u] == 0) * 100), 1),
        })
    return rows


def edge_row(under, de):
    u = edges & under
    return {"pixels": int(u.sum()), "under_pct": round(float(u.sum() / edges.sum() * 100), 1),
            "de_mean": round(float(de[u].mean()), 1), "de_median": round(float(np.median(de[u])), 1),
            "changed_pct": round(float(np.mean(de[u] > VISIBLE_DE) * 100), 1), "over5_pct": round(float(np.mean(de[u] > 5.0) * 100), 1)}


def show(label, rows, edge):
    print(f"{label}: " + " | ".join(
        f"{x['class']}: under {x['under_pct']} %, dE {x['de_under']}, changed {x['changed_pct']} %, "
        f"other class {x['other_pct']} %, none {x['none_pct']} %" for x in rows) +
        f" || edges: {edge['pixels']} px under, dE {edge['de_mean']} (median {edge['de_median']}), "
        f"changed {edge['changed_pct']} %, over 5 {edge['over5_pct']} %")


def pair_rows(tab, v, base_, alpha, under):
    """Two neighbouring classes drawn on the same spot (the layer fully covering, opacity alpha), before and after."""
    ov = OVERLAY[tab][0]
    rows = []
    for j, k in ((1, 2), (2, 3), (3, 4)):
        m = under & ((cls == j) | (cls == k))
        bb = base_[m]
        xj, xk = alpha * legend[j - 1] + (1.0 - alpha) * bb, alpha * legend[k - 1] + (1.0 - alpha) * bb

        def redraw(x):
            if v == "b":
                return ov(x, m)
            a = x + (1.0 - alpha) * (ov(bb, m) - bb)
            if v == "a":
                return a
            return over(a, OVERLAY[tab][1], HATCH_ALPHA * lines[m] * OVERLAY[tab][2][m])

        before = CL.ciede2000(CL.srgb_to_lab(xj), CL.srgb_to_lab(xk))
        after = CL.ciede2000(CL.srgb_to_lab(redraw(xj)), CL.srgb_to_lab(redraw(xk)))
        rows.append({"pair": f"{NAMES[j - 1]} | {NAMES[k - 1]}", "before": round(float(before.mean()), 1),
                     "after": round(float(after.mean()), 1)})
    return rows


def show_pairs(label, rows):
    print(f"{label}: " + " | ".join(f"{x['pair']}: {x['before']} -> {x['after']}" for x in rows))


# --- At 100 %: the images 16, 18 and 21 and the measures of a, b and c.
save(cap0, "pentes.jpg", cap0)
measures, images = {}, {}
for tab in OVERLAY:
    measures[tab] = {}
    for v, rgb in variants(tab, cap, 1.0).items():
        if v == "b":                          # a and c, not retained: measured, not drawn
            save(rgb, f"pentes-{tab}-{v}.jpg", cap0)
        if v == "c":
            images[tab] = rgb
        lab1 = CL.srgb_to_lab(rgb)
        de = CL.ciede2000(lab0, lab1)
        cls1 = classify(lab1)
        measures[tab][v] = {}
        for name, mask in WANTED[tab].items():
            measures[tab][v][name] = {"classes": class_rows(mask, de, cls1), "edges": edge_row(mask, de)}
            show(f"{tab} {v}, {name}", measures[tab][v][name]["classes"], measures[tab][v][name]["edges"])
contrast = {tab: {v: {name: pair_rows(tab, v, cap, 1.0, mask) for name, mask in WANTED[tab].items()}
                  for v in ("a", "b", "c")} for tab in WANTED}
for tab in contrast:
    for v in contrast[tab]:
        for name, rows in contrast[tab][v].items():
            show_pairs(f"neighbouring classes at 100 %, {tab} {v}, {name}", rows)


# The hatching of c, far from the edges of the classes (3 px at the screen's resolution, 2 px on the page's
# backgrounds, before the JPEG):
# the share of each class's points that read as another class or as none, at both resolutions.
def far_rows(cls_ref, cls_new, under, margin):
    rows = []
    for k in range(1, 5):
        far = ndimage.binary_erosion(cls_ref == k, iterations=margin) & under
        rows.append(round(float(np.mean(cls_new[far] != k) * 100), 1) if far.any() else None)
    return rows


def small(rgb):
    return np.asarray(Image.fromarray(np.clip(np.rint(rgb), 0, 255).astype(np.uint8)).resize((OUT_W, OUT_H), Image.LANCZOS),
                      dtype=np.float64)


def small_mask(m):
    return np.asarray(Image.fromarray(m.astype(np.uint8) * 255).resize((OUT_W, OUT_H), Image.BOX)) > 250


hatch_far = {}
ref_small = small(np.where(ui[..., None], cap0, cap))
cls_small = np.where(small_mask(region & coloured), classify(CL.srgb_to_lab(ref_small)), 0)
for tab, part in (("soleil", PARTS["soleil"]["ombre"]), ("vue", visible)):
    device = far_rows(cls, classify(CL.srgb_to_lab(images[tab])), part, 3)
    page = far_rows(cls_small, classify(CL.srgb_to_lab(small(np.where(ui[..., None], cap0, images[tab])))),
                    small_mask(part), 2)
    hatch_far[tab] = {"device": device, "page": page}
    print(f"c, {tab}: class changed far from the edges, at the screen's resolution {device} %, on the page's backgrounds {page} %")

# --- At 30 % (the favourite's setting): images 23 and 25, measures, contrast.
fit = []
for k in range(1, 5):
    m = cls == k
    fit.append(float(((ref30[m] - base[m]) * (cap[m] - base[m])).sum() / ((cap[m] - base[m]) ** 2).sum()))
print("opacity of the slope layer fitted on the 30 % capture: " + ", ".join(f"{n} {a:.3f}" for n, a in zip(NAMES, fit)))
lab30 = CL.srgb_to_lab(ref30)
at30 = {"fit": [round(a, 3) for a in fit], "measures": {}, "contrast": {}}
save(ref0, "pentes30.jpg", ref0)
imgs30 = {}
for tab in OVERLAY:
    vs = variants(tab, ref30, ALPHA30)
    # A mask (no overlay where the layer colours the map) keeps its colours at any opacity: measured, not retained.
    vs["a, masque"] = np.where(coloured[..., None], ref30, OVERLAY[tab][0](ref30))
    at30["measures"][tab], at30["contrast"][tab] = {}, {}
    for v, rgb in vs.items():
        if tab == "soleil" and v in ("a", "b"):
            imgs30[v] = rgb
            if v == "b":
                save(rgb, f"pentes30-{tab}-{v}.jpg", ref0)
        de = CL.ciede2000(lab30, CL.srgb_to_lab(rgb))
        at30["measures"][tab][v] = {}
        for name, mask in WANTED[tab].items():
            rows = []
            for k in range(1, 5):
                u = (cls == k) & mask
                rows.append({"class": NAMES[k - 1], "de_under": round(float(de[u].mean()), 1),
                             "changed_pct": round(float(np.mean(de[u] > VISIBLE_DE) * 100), 1)})
            at30["measures"][tab][v][name] = {"classes": rows, "edges": edge_row(mask, de)}
            e = at30["measures"][tab][v][name]["edges"]
            print(f"30 %, {tab} {v}, {name}: " + " | ".join(
                f"{x['class']}: dE {x['de_under']}, changed {x['changed_pct']} %" for x in rows) +
                f" || edges: dE {e['de_mean']} (median {e['de_median']}), changed {e['changed_pct']} %, over 5 {e['over5_pct']} %")
            if v != "a, masque":
                at30["contrast"][tab].setdefault(v, {})[name] = pair_rows(tab, v, base, ALPHA30, mask)
                show_pairs(f"  neighbouring classes at 30 %, {tab} {v}, {name}", at30["contrast"][tab][v][name])

# What the sun-facing orange makes of the bare map at 30 %: points the layer does not colour, more than 3 px from any
# point it colours, under the orange out of the shadow. Each is read two ways against the legend veiled at 30 % over
# its own bare map (0.30 L_k + 0.70 B): as the nearest veiled class when within READ_DE of it (as a reader matches
# the legend), and as closer to a veiled class than to the bare map itself.
bare = region & (diff <= COLOURED_DE) & ~ndimage.binary_dilation(region & (diff > COLOURED_DE), iterations=3)


def bare_reading(x, m):
    veiled = ALPHA30 * legend[None, :, :] + (1.0 - ALPHA30) * base[m][:, None, :]
    labx, labv, labb = CL.srgb_to_lab(x[m]), CL.srgb_to_lab(veiled), lab_base[m]
    d = np.stack([CL.ciede2000(labx, labv[:, k, :]) for k in range(4)], axis=-1)
    k = np.argmin(d, axis=-1)
    dmin = np.min(d, axis=-1)
    near = dmin <= READ_DE
    closer = dmin < CL.ciede2000(labx, labb)
    return {"points": int(m.sum()), "read_pct": round(float(np.mean(near) * 100), 1),
            "read_35_40_pct": round(float(np.mean(near & (k == 1)) * 100), 1),
            "closer_pct": round(float(np.mean(closer) * 100), 1),
            "closer_35_40_pct": round(float(np.mean(closer & (k == 1)) * 100), 1)}


orange = PARTS["soleil"]["orange"]
orange_bare = {}
for name, m in (("orange", bare & orange), ("0,05 à 0,15", bare & orange & (warm < 0.15)),
                ("0,15 à 0,25", bare & orange & (warm >= 0.15) & (warm < 0.25)), ("0,25 à 0,34", bare & orange & (warm >= 0.25))):
    orange_bare[name] = {"23": bare_reading(ref30, m), "a": bare_reading(imgs30["a"], m), "b": bare_reading(imgs30["b"], m)}
    for img, x in orange_bare[name].items():
        print(f"30 %, bare map under the {name} ({x['points']} px), image {img}: read as a veiled class {x['read_pct']} % "
              f"(35–40° {x['read_35_40_pct']} %), closer to a veiled class than to the bare map {x['closer_pct']} % "
              f"(35–40° {x['closer_35_40_pct']} %)")
at30["orange_bare"] = orange_bare

# --- The day of the tool's point (the centre point): the marks of the time slider and the twilights of its bar.
day_utc = dt.datetime(DAY.year, DAY.month, DAY.day, tzinfo=dt.timezone.utc).timestamp() * 1000.0
ev = S.day_events(day_utc, LAT, LON)


def hm(epoch_ms):
    """Local time rounded to the nearest minute, as the app shows it."""
    return dt.datetime.fromtimestamp((epoch_ms + 30000.0) / 1000.0, TZ).strftime("%H:%M")


day = {k: hm(v) for k, v in ev.items() if v is not None}
print("day of the centre point: " + ", ".join(f"{k} {v}" for k, v in sorted(day.items(), key=lambda kv: kv[1])))

bar_top_css = BAR_ROW * OUT_H / 2400.0 / DPR
data = {
    "time": TIME.strftime("%H:%M"), "sun": {"az": round(az, 1), "el": round(el, 1)}, "day": day,
    "legend": [[int(round(v)) for v in c] for c in legend],
    "observer_css": [round(OBSERVER[0] * SCALE, 1), round(OBSERVER[1] * SCALE, 1)],
    "radius_css": round(RADIUS / mpp * SCALE, 1), "observer_ground": round(o_ground),
    "visible_pct": round(float(visible[region].sum() / (inview & region).sum() * 100)),
    "georef": {"corr": round(c00, 3), "best": list(best[0][1:])}, "coverage": cov_stats,
    "measures": measures, "contrast": contrast, "hatch_far": hatch_far, "at30": at30,
    "boxes_css": [[round(v * SCALE, 1) for v in (x0, y0, x1 + 1, y1 + 1, BOX_R)] for x0, y0, x1, y1 in BOXES],
    # The page: the screen as tall as the capture, the panel 12 dp above the bar, the lifted column 8 dp above it.
    "screen_css": [W_CSS, PAGE_H / DPR], "bar_top_css": round(bar_top_css, 2),
    "panel_bottom_css": round(PAGE_H / DPR - bar_top_css + PANEL_GAP_DP * DENSITY * SCALE, 2),
    "chrome_gap_css": round(CHROME_GAP_DP * DENSITY * SCALE, 2),
    "column": {"left_css": round(sx0 * SCALE, 2), "width_css": round((sx1 - sx0) * SCALE, 2),
               "height_css": round((sy1 - sy0) * SCALE, 2), "below_css": round((sy1 - (DISCS[1][1] + DISC_R)) * SCALE, 2)},
}
with open(os.path.join(out, "pentes.js"), "w") as f:
    f.write("// Computed by tools/relief/slope_layers.py from captures of the app and Terrarium elevations; do not edit.\n")
    f.write("window.PENTES = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
print("written", sorted(n for n in os.listdir(out) if n.startswith("pentes") or n == "boutons.png"))
