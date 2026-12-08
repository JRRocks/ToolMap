"""Question 9 of the p41-relief previews: the overlays of the « Soleil et vue » tool over a slope layer, drawn on a
capture of the app in three variants, with how much each one changes the colours of the slope classes.

Usage: slope_layers.py <capture.jpg> <dem cache> <output folder> [<capture with no slope layer> <capture at 30 %>]
The captures (favourite « Rando Hiver », displayed zoom 14.4, same view; IGN Pentes at 100 %, hidden, and at 30 %, its
setting in the favourite), from origin/conception/groupes-hierarchiques:docs/previews/p41-captures/:
  rando-hiver-z14-ign-pentes-100.jpg, rando-hiver-z14-sans-ign-pentes.jpg, rando-hiver-z14-reference.jpg

Georeferencing: the centre point, the ring at the centre of the 1080 x 2400 screen, is at the coordinates of the first
info box; the second gives the scale, 1:84,059 on a 2.625 density screen (ScaleBar.denominator): 5.08 m per pixel, the
displayed zoom 14.385 of 256 px tiles; north up. Checked against the relief (printed): the slope of the DEM correlates
best with the coloured pixels with no shift, and its mean grows from one IGN class to the next.

Slope classes: a pixel belongs to the class of the nearest IGN colour (30-35, 35-40, 40-45, over 45 degrees, medians
read on the capture) when it is within READ_DE CIEDE2000 units of it; farther, it is read as no class.

Overlays (spec § 6.2, choices 2 b and 4 a): shadow and sun-facing slopes on 8 December 2026 at 11:00, as in
make_previews.py; the viewshed of the « Vue » tab from OBSERVER, radius 2 km, eye and target 1.7 m.

Variants:
- a: the slope layer above the overlays: they show only where the slope layer leaves the map uncoloured;
- b: the overlays above every layer, as validated;
- c: as a, plus hatching of the shadow (Soleil) or of the visible area (Vue) above the slope layer.

Measures, per class, over the map above the bottom bar of the previews: the share of the class's pixels under an
overlay (shadow or sun-facing orange; visible area), and on those pixels the mean CIEDE2000 difference between the
capture and the variant, the share changed visibly (difference over 2) and the share read as another class or as none.
Then, per pair of neighbouring classes, their difference drawn on the same spot, before and after. With the two other
captures, the same at 30 %, where a (layer order) and a mask (no overlay under the slope colours) part ways.
"""
import datetime as dt
import json
import math
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import colour as CL  # noqa: E402
import dem as D  # noqa: E402
import shadow as SH  # noqa: E402
import sun as S  # noqa: E402
import view as V  # noqa: E402

cap_path, cache, out = sys.argv[1], sys.argv[2], sys.argv[3]
os.makedirs(out, exist_ok=True)
LAT, LON = 45.97860, 6.95670                  # the centre point (first info box of the capture)
DENOMINATOR, DENSITY = 84059.0, 2.625         # second info box; a 420 dpi screen
CENTRE = (540.0, 1200.0)                      # the ring, at the centre of the screen
TZ = dt.timezone(dt.timedelta(hours=1))
TIME = dt.datetime(2026, 12, 8, 11, 0, tzinfo=TZ)    # sun and shade share the part above the panel (52 % shade)
W_CSS, H_CSS, DPR, BAR_CSS = 412, 892, 2, 87
SCALE = W_CSS / 1080.0                        # CSS px per capture px
CROP = int(round(H_CSS / SCALE))              # 2338 capture rows behind the 892 CSS screen
MAP_ROWS = int(round((H_CSS - BAR_CSS) / SCALE))   # 2110 rows above the bottom bar of the previews
BOXES = [(32, 34, 427, 113), (32, 134, 503, 213), (32, 234, 377, 313)]   # info boxes (inclusive px), corner radius
BOX_R, RING_R = 32.0, 27.0
OBSERVER = (500.0, 640.0)                     # capture px: above the village, 1570 m (sees 53 % of its disc)
RADIUS, EYE, TARGET, K = 2000.0, 1.7, 1.7, 0.13
READ_DE, VISIBLE_DE = 12.0, 2.0
SHADOW, ORANGE, TEAL = (35, 57, 91), (245, 176, 65), (20, 145, 140)
HATCH_DP, HATCH_W_DP, HATCH_ALPHA = 6.0, 1.2, 0.8
NAMES = ["30–35°", "35–40°", "40–45°", "> 45°"]

# --- Capture and georeferencing.
img = Image.open(cap_path).convert("RGB")
assert img.size == (1080, 2400), img.size
cap = np.asarray(img, dtype=np.float64)[:CROP]
H, W = cap.shape[:2]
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
      f"map {W * mpp / 1000:.1f} x {MAP_ROWS * mpp / 1000:.1f} km above the bar")

# Widgets drawn above the map: the info boxes (rounded rectangles, 2 px of shadow) and the centre ring.
ui = np.zeros((H, W), bool)
for x0, y0, x1, y1 in BOXES:
    qx = np.clip(xx + 0.5, x0 + BOX_R, x1 + 1 - BOX_R)
    qy = np.clip(yy + 0.5, y0 + BOX_R, y1 + 1 - BOX_R)
    ui |= np.hypot(xx + 0.5 - qx, yy + 0.5 - qy) <= BOX_R + 2.0
ui |= np.hypot(xx + 0.5 - CENTRE[0], yy + 0.5 - CENTRE[1]) <= RING_R
region = (yy < MAP_ROWS) & ~ui

# --- Slope classes.
r, g, b = cap[..., 0], cap[..., 1], cap[..., 2]
rough = [(r > 220) & (g > 200) & (b < 70), (r > 220) & (g > 80) & (g < 150) & (b < 70), (r > 200) & (g < 45) & (b < 45),
         (r > 180) & (r < 235) & (g > 110) & (g < 160) & (b > 150) & (b < 205)]
legend = np.array([np.median(cap[m & region], axis=0) for m in rough])
legend_lab = CL.srgb_to_lab(legend)
lab0 = CL.srgb_to_lab(cap)


def classify(lab):
    d = np.stack([CL.ciede2000(lab, legend_lab[k]) for k in range(4)], axis=-1)
    c = np.argmin(d, axis=-1) + 1
    c[np.min(d, axis=-1) > READ_DE] = 0
    return c


cls = classify(lab0)
cls[~region] = 0
slope = cls > 0
print("IGN colours read on the capture: " + ", ".join(f"{n} {tuple(int(round(v)) for v in c)}" for n, c in zip(NAMES, legend)))
print("share of the map: " + ", ".join(f"{n} {np.mean(cls[region] == k + 1) * 100:.1f} %" for k, n in enumerate(NAMES)) +
      f", no class {np.mean(cls[region] == 0) * 100:.1f} %")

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
      f"{np.nanmean(deg[region & ~slope]):.1f}°, " + ", ".join(f"{n} {np.nanmean(deg[cls == k + 1]):.1f}°" for k, n in enumerate(NAMES)))
sub = (slice(0, MAP_ROWS, 4), slice(0, W, 4))
steep = slope[sub].astype(np.float64)
ok = region[sub]
best = []
for dy in range(-40, 41, 4):
    for dx in range(-40, 41, 4):
        s = at(slope13, X13[sub] + dx / f13, Y13[sub] + dy / f13)
        v = ok & np.isfinite(s)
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
inside = ~np.isnan(clear)
visible = inside & (clear >= 0.0)
o_ground = float(dem.sample(13, [ox], [oy])[0])
print(f"{TIME:%d %b %H:%M}: sun az {az:.1f} el {el:.1f}, shadow on {np.mean(dd[region] > 0) * 100:.0f} % of the map; "
      f"viewshed from px {OBSERVER} ({o_ground:.0f} m): {visible[region].sum() / (inside & region).sum() * 100:.0f} % visible")


def hatch():
    """Coverage (0 to 1) of lines from the bottom left to the top right, HATCH_DP apart and HATCH_W_DP wide."""
    p, w = HATCH_DP * DENSITY, HATCH_W_DP * DENSITY
    t = ((xx + yy + 1.0) / math.sqrt(2.0)) % p
    return np.clip(w / 2.0 + 0.5 - np.abs(t - p / 2.0), 0.0, 1.0)


def over(rgb, color, alpha):
    return rgb * (1.0 - alpha[..., None]) + np.array(color, float) * alpha[..., None]


lines = hatch()
sun_b = over(over(cap, ORANGE, warm), SHADOW, 0.46 * shade)
sun_a = np.where(slope[..., None], cap, sun_b)
view_b = over(cap, TEAL, 0.40 * visible)
view_a = np.where(slope[..., None], cap, view_b)
variants = {
    "soleil": ((shade > 0.02) | (warm > 0.02), {"a": sun_a, "b": sun_b, "c": over(sun_a, SHADOW, HATCH_ALPHA * lines * shade)}),
    "vue": (visible, {"a": view_a, "b": view_b, "c": over(view_a, TEAL, HATCH_ALPHA * lines * visible)}),
}
# The two overlays of the Soleil tab apart: the shadow (6 m deep or more) and the sun-facing orange out of the shadow.
parts = {"soleil": {"ombre": shade >= 1.0, "orange": (warm >= 0.05) & (shade <= 0.0)}, "vue": {}}


def save(rgb, name, src=None):
    rgb = np.where(ui[..., None], cap if src is None else src, rgb)
    im = Image.fromarray(np.clip(np.rint(rgb), 0, 255).astype(np.uint8))
    im.resize((W_CSS * DPR, H_CSS * DPR), Image.LANCZOS).save(os.path.join(out, name), quality=86, optimize=True)


def rows_for(under, de, cls1):
    rows = []
    for k in range(1, 5):
        m = cls == k
        u = m & under
        rows.append({
            "class": NAMES[k - 1], "pixels": int(m.sum()), "under_pct": round(float(u.sum() / m.sum() * 100), 1),
            "de_under": round(float(de[u].mean()), 1), "changed_pct": round(float(np.mean(de[u] > VISIBLE_DE) * 100), 1),
            "other_pct": round(float(np.mean((cls1[u] != k) & (cls1[u] != 0)) * 100), 1),
            "none_pct": round(float(np.mean(cls1[u] == 0) * 100), 1),
            "read_as": {NAMES[j - 1] if j else "aucune": round(float(np.mean(cls1[u] == j) * 100), 1) for j in range(5)},
        })
    return rows


def show(label, rows):
    print(f"{label}: " + " | ".join(
        f"{x['class']}: under {x['under_pct']} %, dE {x['de_under']}, changed {x['changed_pct']} %, "
        f"other class {x['other_pct']} %, none {x['none_pct']} %" for x in rows))


save(cap, "pentes.jpg")
measures = {}
for tab, (under, imgs) in variants.items():
    measures[tab] = {}
    for v, rgb in imgs.items():
        save(rgb, f"pentes-{tab}-{v}.jpg")
        lab1 = CL.srgb_to_lab(rgb)
        de = CL.ciede2000(lab0, lab1)
        cls1 = classify(lab1)
        measures[tab][v] = {"all": rows_for(under, de, cls1)}
        show(f"{tab} {v}", measures[tab][v]["all"])
        for name, mask in parts[tab].items():
            measures[tab][v][name] = rows_for(mask, de, cls1)
            show(f"  {tab} {v}, {name} only", measures[tab][v][name])

# --- Neighbouring classes, and the favourite's own opacity (30 %).
# The slope layer at opacity alpha over a base B draws class k as alpha L_k + (1 - alpha) B. Each variant redraws that
# pixel: b puts the overlay over it; a puts the slope layer over the overlaid base (layer order: at 100 % the overlay
# disappears under the slope colours, at 30 % it still darkens the base seen through them); "a, masque" does not draw
# the overlay where a slope layer colours the map (the same as a at 100 %); c is a plus the hatching above the slope
# layer. The difference between two neighbouring classes drawn on the same spot says whether they still read apart.
def sel(a, m):
    return a if m is None else a[m]


OVERLAY = {"soleil": (lambda x, m: over(over(x, ORANGE, sel(warm, m)), SHADOW, 0.46 * sel(shade, m)), SHADOW, shade),
           "vue": (lambda x, m: over(x, TEAL, 0.40 * sel(visible, m)), TEAL, visible.astype(np.float64))}


def redraw(tab, v, x, base, alpha, m):
    ov, colour, amount = OVERLAY[tab]
    if v == "b":
        return ov(x, m)
    if v == "a":
        return x + (1.0 - alpha) * (ov(base, m) - base)
    if v == "a, masque":
        return x
    return over(redraw(tab, "a", x, base, alpha, m), colour, HATCH_ALPHA * lines[m] * amount[m])


def pair_rows(tab, v, base, alpha, under):
    rows = []
    for j, k in ((1, 2), (2, 3), (3, 4)):
        m = under & ((cls == j) | (cls == k))
        b = base[m]
        xj, xk = alpha * legend[j - 1] + (1.0 - alpha) * b, alpha * legend[k - 1] + (1.0 - alpha) * b
        before = CL.ciede2000(CL.srgb_to_lab(xj), CL.srgb_to_lab(xk))
        after = CL.ciede2000(CL.srgb_to_lab(redraw(tab, v, xj, b, alpha, m)), CL.srgb_to_lab(redraw(tab, v, xk, b, alpha, m)))
        rows.append({"pair": f"{NAMES[j - 1]} | {NAMES[k - 1]}", "before": round(float(before.mean()), 1),
                     "after": round(float(after.mean()), 1)})
    return rows


def show_pairs(label, rows):
    print(f"{label}: " + " | ".join(f"{x['pair']}: {x['before']} -> {x['after']}" for x in rows))


wanted = {"soleil": dict(parts["soleil"], all=variants["soleil"][0]), "vue": {"all": variants["vue"][0]}}
contrast = {tab: {v: {name: pair_rows(tab, v, cap, 1.0, mask) for name, mask in wanted[tab].items()}
                  for v in ("a", "b", "c")} for tab in wanted}
for tab in contrast:
    for v in contrast[tab]:
        for name, rows in contrast[tab][v].items():
            show_pairs(f"neighbouring classes at 100 %, {tab} {v}, {name}", rows)

at30 = None
if len(sys.argv) > 5:
    # The same view with no slope layer, and with IGN Pentes at 30 % (its setting in the favourite): the 30 % capture
    # is 0.30 of the 100 % one over the one with no layer (fitted per class, printed).
    def load(path):
        im = Image.open(path).convert("RGB")
        assert im.size == (1080, 2400), im.size
        return np.asarray(im, dtype=np.float64)[:CROP]

    base, ref30, ALPHA30 = load(sys.argv[4]), load(sys.argv[5]), 0.30
    SAVE30 = {("soleil", "a"), ("soleil", "b")}       # the previews at 30 %: the Soleil tab, a and b
    save(ref30, "pentes30.jpg", ref30)
    fit = []
    for k in range(1, 5):
        m = cls == k
        fit.append(float(((ref30[m] - base[m]) * (cap[m] - base[m])).sum() / ((cap[m] - base[m]) ** 2).sum()))
    print("opacity of the slope layer fitted on the 30 % capture: " + ", ".join(f"{n} {a:.3f}" for n, a in zip(NAMES, fit)))
    lab30 = CL.srgb_to_lab(ref30)
    at30 = {"fit": [round(a, 3) for a in fit], "measures": {}, "contrast": {}}
    for tab in wanted:
        ov = OVERLAY[tab][0]
        order = np.where(slope[..., None], ref30 + (1.0 - ALPHA30) * (ov(base, None) - base), ov(ref30, None))
        masked = np.where(slope[..., None], ref30, ov(ref30, None))
        imgs = {"a": order, "a, masque": masked, "b": ov(ref30, None),
                "c": over(order, OVERLAY[tab][1], HATCH_ALPHA * lines * OVERLAY[tab][2] * slope)}
        at30["measures"][tab], at30["contrast"][tab] = {}, {}
        for v, rgb in imgs.items():
            if (tab, v) in SAVE30:
                save(rgb, f"pentes30-{tab}-{v}.jpg", ref30)
            de = CL.ciede2000(lab30, CL.srgb_to_lab(rgb))
            at30["measures"][tab][v], at30["contrast"][tab][v] = {}, {}
            for name, mask in wanted[tab].items():
                rows = []
                for k in range(1, 5):
                    u = (cls == k) & mask
                    rows.append({"class": NAMES[k - 1], "de_under": round(float(de[u].mean()), 1),
                                 "changed_pct": round(float(np.mean(de[u] > VISIBLE_DE) * 100), 1)})
                at30["measures"][tab][v][name] = rows
                print(f"30 %, {tab} {v}, {name}: " + " | ".join(
                    f"{x['class']}: dE {x['de_under']}, changed {x['changed_pct']} %" for x in rows))
                at30["contrast"][tab][v][name] = pair_rows(tab, v, base, ALPHA30, mask)
                show_pairs(f"  neighbouring classes at 30 %, {tab} {v}, {name}", at30["contrast"][tab][v][name])

data = {
    "time": TIME.strftime("%H:%M"), "sun": {"az": round(az, 1), "el": round(el, 1)},
    "legend": [[int(round(v)) for v in c] for c in legend],
    "observer_css": [round(OBSERVER[0] * SCALE, 1), round(OBSERVER[1] * SCALE, 1)],
    "radius_css": round(RADIUS / mpp * SCALE, 1), "observer_ground": round(o_ground),
    "visible_pct": round(float(visible[region].sum() / (inside & region).sum() * 100)),
    "georef": {"corr": round(c00, 3), "best": list(best[0][1:])}, "measures": measures, "contrast": contrast,
    "boxes_css": [[round(v * SCALE, 1) for v in (x0, y0, x1 + 1, y1 + 1, BOX_R)] for x0, y0, x1, y1 in BOXES],
}
if at30:
    data["at30"] = at30
with open(os.path.join(out, "pentes.js"), "w") as f:
    f.write("// Computed by tools/relief/slope_layers.py from a capture of the app and Terrarium elevations; do not edit.\n")
    f.write("window.PENTES = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
print("written", sorted(n for n in os.listdir(out) if n.startswith("pentes")))
