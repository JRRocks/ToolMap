#!/usr/bin/env python3
"""Map backgrounds of the P41.1 / P41.2 previews, made from the real captures of the app (docs/previews/p41-captures).

No image shows the SCAN 25 of the IGN (rule 11 of docs/plan-propositions-2026-12.md, 2026-12-09): the previews show
« Rando Hiver » with OpenStreetMap as its bottom map, as in the capture cartes-et-calques-rando-hiver-modifie, and
SnowBase Map at all altitudes, as in the capture rando-hiver-z14-snowbase-toutes-altitudes (1080 x 2400 px, 420 dpi,
411 x 914 dp, at Le Tour), which covers the whole map: nothing of the map below it shows. Where the subject is the
altitude limit of SnowBase Map, the map below it shows: OpenStreetMap, whose tiles this session cannot fetch (every tile
server is closed to it), so the app's white, as where a map has no tile.

The captures that show the SCAN 25 left the repository; they stay in the git history (HISTORY), and these scripts read
there only what other layers draw over it: the chrome (pills, ring, + − ⇄, bottom bar), the panels, IGN Pentes, the
traces and the pistes. So the previews compute nothing the app would not:
- the chrome is cut out exactly: the night shot darkens the map, not the chrome, which gives its opacity on every edge
  and shadow (chrome_alpha);
- IGN Pentes is opaque: it covers a pixel with one of its four colours or not at all; its coverage comes from the
  shots without it and at 100 % (free_layers), and any opacity is its own rule (checked at 30 %);
- the traces and pistes are what the shot with the SCAN 25 everywhere and the one with SnowBase Map everywhere have in
  common (they are drawn over both);
- what is new (slope, aspect, zones, the risk layer) is computed from the Terrarium elevations, georeferenced on the
  shots (13.3 m per dp at zoom 14: zoom 13 + log2(2.625) in 256 px tiles; centre 45.97860, 6.95670, 1854 m).
The zoom 11 and 10 shots (Chamonix, Chamonix – Zermatt) give their own pills, ring and buttons; at zoom 11, below the
limit of SnowBase Map, the app's white (the SCAN 25 of France taken out); at zoom 10, the maps are drawn.

    python3 real_maps.py <out dir> [all|assets|maps|synthetic]   # backgrounds and pieces for preview_screens.py
"""
import math
import os
import subprocess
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

# Chrome of the z14 shots, in px (measured on the captures).
PILLS = [(32, 31, 429, 116), (32, 132, 505, 216), (32, 232, 379, 316)]
PILL_HEIGHT = 84  # px (32 dp): each pill's rows are y1 − 84 to y1 − 1 (the 1st one starts at row 32)
# A pixel of a pill farther than this from its background (any channel, 0 to 255) is text or icon: the map that shows
# through the pill at 6 % moves it by 15 at most.
PILL_INK = 24
RING = (540, 1200, 33)
SWAP = (932, 1756, 1048, 1850)
PLUS = (990, 1952, 60)
MINUS = (990, 2089, 60)
NAV_TOP = 2168

# Example bulletin (not a real one): Mont-Blanc massif, level 3 above 2200 m, 2 below, NW to E faces at risk.
BULLETIN = {"altitude": 2200, "above": 3, "below": 2, "exposed": sp.bits("NO", "N", "NE", "E"),
            "snow_north": 1400, "snow_south": 1800}

IGN_OPACITY = 0.30

# The scrim of the app's dialogs (Android's dim amount: the page × 0.40), and a capture of a dialog over a page
# with system bars (its gesture handle, light under the scrim).
SCRIM = 0.60
DIALOG_SHOT = "stockage-tout-effacer-confirmation.jpg"


# ---------------------------------------------------------------------------------------------------------------
# Capture, terrain, chrome
# ---------------------------------------------------------------------------------------------------------------

# The captures that show the SCAN 25 left docs/previews/p41-captures (rule 11): read in the git history, at the last
# commit that has them, and kept in the cache.
HISTORY = "b60d2b3a80dca1236f68e539ab270758638f9786"
REMOVED = ["rando-hiver-z10-chamonix-zermatt.jpg", "rando-hiver-z11-chamonix.jpg", "rando-hiver-z14-ign-pentes-100.jpg",
           "rando-hiver-z14-mode-nuit.jpg", "rando-hiver-z14-reference.jpg", "rando-hiver-z14-sans-ign-pentes.jpg",
           "rando-hiver-z14-sans-snowbase.jpg", "rando-hiver-z14.jpg", "conditions-zoom-altitude-et-ou.jpg",
           "conditions-zoom-altitude-sombre.jpg", "conditions-snowbase.jpg", "cartes-et-calques-rando-hiver.jpg",
           "fiche-ign-pentes.jpg", "dialogue-zoom-du-calque.jpg", "croquis-forme-zone.jpg"]


def capture_path(name):
    path = os.path.join(CAPS, name)
    if os.path.exists(path):
        return path
    cached = os.path.join(CACHE, "captures", name)
    if not os.path.exists(cached):
        os.makedirs(os.path.dirname(cached), exist_ok=True)
        data = subprocess.run(["git", "-C", ROOT, "show", f"{HISTORY}:docs/previews/p41-captures/{name}"],
                              check=True, capture_output=True).stdout
        with open(cached + ".part", "wb") as f:
            f.write(data)
        os.replace(cached + ".part", cached)
    return cached


def capture(name):
    return np.asarray(Image.open(capture_path(name)).convert("RGB")).astype(np.float32)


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


REF = "rando-hiver-z14-reference.jpg"  # all tiles loaded; same framing, boxes and buttons as the other z14 shots
NIGHT_SHOT = "rando-hiver-z14-mode-nuit.jpg"
NIGHT_FACTOR = 0.40  # Menu ▸ Mode nuit: the map at 40 % of its light (measured: 0.396 to 0.401), the chrome as it is
PILL2_BAND = (124, 228)  # rows of the scale pill and its shadow (px)
_MEMO = {}


def chrome_region(pill2_right=505, grow=14):
    """Where the chrome (pills, ring, + − ⇄, bottom bar) may cover the map, shadows included (bool, px)."""
    from scipy import ndimage
    m = np.zeros((H, W), dtype=bool)
    for k, (x0, y0, x1, y1) in enumerate(PILLS):
        m |= _round_rect(x0, y0, pill2_right if k == 1 else x1, y1, (y1 - y0) / 2, grow=0) > 0
    m |= _disc(*RING) > 0
    m |= _round_rect(*SWAP, 30, grow=0) > 0
    m |= (_disc(*PLUS) > 0) | (_disc(*MINUS) > 0)
    m = ndimage.binary_dilation(m, iterations=grow)
    m[NAV_TOP - 4:] = True
    return m


def inpaint(img, hole):
    """[img] with the pixels of [hole] filled from their neighbours (normalised Gaussian convolution, finest first),
    one box around each hole."""
    from scipy import ndimage
    out = img.copy()
    lab, _ = ndimage.label(ndimage.binary_dilation(hole, iterations=30))
    for sl in ndimage.find_objects(lab):
        ys = slice(max(sl[0].start - 60, 0), min(sl[0].stop + 60, H))
        xs = slice(max(sl[1].start - 60, 0), min(sl[1].stop + 60, W))
        sub, h = img[ys, xs], hole[ys, xs]
        res, done, w = sub.copy(), ~h, (~h).astype(np.float32)
        for sigma in (2.0, 6.0, 16.0, 40.0, 90.0):
            den = ndimage.gaussian_filter(w, sigma, truncate=3.0)
            take = (~done) & (den > 0.03)
            if take.any():
                for c in range(3):
                    num = ndimage.gaussian_filter(sub[..., c] * w, sigma, truncate=3.0)
                    res[..., c][take] = (num / np.maximum(den, 1e-6))[take]
                done = done | take
        out[ys, xs] = res
    return out


def border_profile(est, solid, where, reach=28):
    """Opacity of the shadows around [solid] (the three pills: one component, one shadow), on the pixels of [where]:
    per side (below, above or beside) and distance to the border (px), the median of [est] along all the borders.
    Also the table: {side: [opacity at 0, 1, … reach px]}."""
    from scipy import ndimage
    dist, idx = ndimage.distance_transform_edt(~solid, return_indices=True)
    ys, xs = np.nonzero(where)
    dy, dx = ys - idx[0][ys, xs], np.abs(xs - idx[1][ys, xs])
    side = np.where(dy >= dx, 0, np.where(-dy >= dx, 1, 2))
    key = side * (reach + 1) + np.clip(np.rint(dist[ys, xs]).astype(np.int64), 0, reach)
    vals = est[ys, xs]
    order = np.argsort(key, kind="stable")
    keys, start, count = np.unique(key[order], return_index=True, return_counts=True)
    med = np.clip([np.median(vals[order[s:s + c]]) for s, c in zip(start, count)], 0.0, 1.0).astype(np.float32)
    out = np.zeros(est.shape, np.float32)
    out[ys, xs] = med[np.searchsorted(keys, key)]
    table = {name: [float(med[keys == s * (reach + 1) + r][0]) if (keys == s * (reach + 1) + r).any() else None
                    for r in range(reach + 1)] for s, name in enumerate(("below", "above", "beside"))}
    return out, table


def chrome_alpha():
    """Opacity of the chrome of the z14 shots, from the reference and the same view under « Mode nuit » (the map at
    40 %, the chrome as it is): day = k × map + chrome and night = 0.4 × k × map + chrome, k = 1 − a. So the chrome,
    premultiplied by its opacity, is (night − 0.4 × day) / 0.6 exactly, and k × map = (day − night) / 0.6. The
    opacity itself divides that by the map filled from around; in the shadows, an opening keeps the lines of the
    map out of it. 1 on the pills, the buttons and the bar, 0 on the map, in between on their edges and shadows."""
    if "alpha" not in _MEMO:
        from scipy import ndimage
        d, n = capture(REF), capture(NIGHT_SHOT)
        region = chrome_region()
        seen = np.clip((d - n) / (1 - NIGHT_FACTOR), 0, None)
        raw = 1.0 - np.clip(seen.mean(-1) / np.maximum(inpaint(d, region).mean(-1), 12.0), 0, 1)
        # Shadows are wide and smooth: an opening takes out what is thinner (lines and letters of the map). Only
        # the solid parts (and the ring's thin circle) keep their own estimate near their border: a dark label of
        # the map in a shadow (between the 2nd and 3rd pills) is no edge, else its letters stayed as a grey streak
        # on every map (round 11, point 5).
        dark = raw > 0.9
        ring_zone = _disc(RING[0], RING[1], RING[2] + 14) > 0
        edge = ndimage.binary_dilation(ndimage.binary_opening(dark, iterations=6) | (dark & ring_zone), iterations=3)
        opened = ndimage.grey_opening(raw, size=(17, 17))
        keep = 1.0 - np.where(edge, raw, opened)
        keep = np.where(keep > 0.97, 1.0, np.where(keep < 0.04, 0.0, keep))
        keep[~region] = 1.0
        keep[NAV_TOP:] = 0.0
        chrome = np.clip(d - seen, 0, 255)
        chrome[~region] = 0.0
        chrome[NAV_TOP:] = d[NAV_TOP:]
        # Edges of the solid parts (pills, + − ⇄): their opacity from their shape, not from the map under them. A
        # dark line of the map under an edge reads as more opacity (the map is only filled from around), and would
        # leave dark dots on another map. So: the solid shape anti-aliased, over the shadow read 4 to 7 px outside;
        # its colour, that of the nearest solid pixel. The ring keeps its own estimate (white halo over the map).
        solid = (keep < 0.5) & region
        solid[NAV_TOP - 2:] = False
        solid &= ~(_disc(RING[0], RING[1], RING[2] + 14) > 0)
        solid = ndimage.binary_opening(solid, iterations=6)  # no line of the map (up to 12 px) stuck to an edge
        # Nor a label of the map stuck to the straight edge of a pill (« Les Montets » of the SCAN 25 on the top of
        # the 3rd, round 12): a pill keeps to its rows.
        top = PILLS[-1][3] + 40
        rows = np.zeros((top, W), dtype=bool)
        for k, (x0, y0, x1, y1) in enumerate(PILLS):
            rows[y1 - PILL_HEIGHT:y1, max(x0 - 14, 0):(505 if k == 1 else x1) + 15] = True
        solid[:top] &= rows
        near = ndimage.binary_dilation(solid, iterations=28) & ~solid & region
        near[NAV_TOP - 2:] = False
        # Shadows of the buttons (+ − ⇄): smooth, so the estimate smoothed.
        smooth = ndimage.gaussian_filter(np.where(near, 1.0 - keep, 0.0), 3.0)
        weight = ndimage.gaussian_filter(near.astype(np.float32), 3.0)
        shade = smooth / np.maximum(weight, 1e-3)
        # Shadows of the pills: the three are one component, so one shadow, which depends only on the side and the
        # distance to the border: per side and distance, the median of the estimate along all their borders. A label
        # of the map under a bit of a border (« Les Montets », between the 2nd and 3rd pills) is no shadow, else it
        # stayed as a grey streak on every map (round 12, point 3). Measured so: a few % at 1 to 3 px, then nothing.
        pills, around = solid.copy(), near.copy()
        pills[top:], around[top:] = False, False
        profile, _MEMO["pill_shadow"] = border_profile(raw, pills, around)
        shade = np.where(around, profile, shade)
        keep = np.where(near, 1.0 - shade, keep)
        cov = ndimage.gaussian_filter(solid.astype(np.float32), 0.7)
        band = ndimage.binary_dilation(solid, iterations=3) & ~ndimage.binary_erosion(solid, iterations=2)
        outer = ndimage.binary_dilation(solid, iterations=7) & ~ndimage.binary_dilation(solid, iterations=4)
        a_out = np.where(outer, np.clip(np.where(near, shade, opened), 0, 1), 0.0)
        num = ndimage.uniform_filter(a_out, size=13)
        den = ndimage.uniform_filter(outer.astype(np.float32), size=13)
        shadow = np.where(den > 1e-3, num / np.maximum(den, 1e-3), 0.0)
        inner = ndimage.binary_erosion(solid, iterations=6)
        idx = ndimage.distance_transform_edt(~inner, return_indices=True)[1]
        colour = d[idx[0], idx[1]]
        a_edge = cov + (1.0 - cov) * shadow
        keep = np.where(band, 1.0 - a_edge, np.where(solid, 0.0, keep))  # inside a solid part: opaque
        chrome = np.where(band[..., None], cov[..., None] * colour, chrome)
        # Around them, only their shadow, black: nothing of the map's colours (a line of a trace) is chrome.
        chrome = np.where((near & ~band)[..., None], 0.0, chrome)
        _MEMO["alpha"] = (1.0 - keep).astype(np.float32), region
        _MEMO["chrome"] = chrome.astype(np.float32)
    return _MEMO["alpha"]


def chrome_premultiplied():
    """a × colour of the chrome of the z14 shots (px, float): the same on every one of them."""
    chrome_alpha()
    return _MEMO["chrome"]


class Shot:
    """A capture, its chrome opacity and its map with the chrome taken out: seen through the shadows and edges
    (the chrome is the same on all the shots), filled from around under the solid parts."""

    def __init__(self, name, alpha=None, region=None, chrome=None):
        self.img = capture(name)
        if alpha is None:
            (alpha, region), chrome = chrome_alpha(), chrome_premultiplied()
        self.a, self.region, self.chrome = alpha, region, chrome
        keep = 1.0 - alpha
        w = np.clip((keep - 0.35) / 0.3, 0, 1)[..., None]
        seen = (self.img - chrome) / np.maximum(keep, 0.35)[..., None]
        self.map = w * seen + (1 - w) * inpaint(self.img, region)
        self._pills = None

    def pill_fill(self):
        """The background of the three pills as a flat fill: (mask, fill). The app draws them in the panel colour at
        94 % (InfoChip, InfoBoxBackground.TRANSLUCENT), so the map of the capture shows faintly through them: a place
        name of the SCAN 25 stayed in pill 1 (round 13, point 4). Each pill's background becomes the median colour of
        its own background; the text and the icons (farther than PILL_INK from it), and the pixel around them, keep
        the capture. The + − ⇄ buttons and the bar are opaque: nothing of the map in them."""
        if self._pills is None:
            from scipy import ndimage
            top = PILLS[-1][3] + 4
            solid = self.a[:top] >= 0.999
            lab, _ = ndimage.label(solid)
            mask = np.zeros(self.a.shape, bool)
            fill = np.zeros(self.img.shape, np.float32)
            img = self.img[:top]
            for i, box in enumerate(ndimage.find_objects(lab), 1):
                part = lab[box] == i
                if part.sum() < 5000:
                    continue  # not a pill
                seen = img[box]
                back = np.median(seen[part], axis=0)
                for _ in range(2):  # the median of the whole pill, then of its background only
                    ink = part & (np.abs(seen - back).max(-1) > PILL_INK)
                    back = np.median(seen[part & ~ink], axis=0)
                ink = part & (np.abs(seen - back).max(-1) > PILL_INK)
                flat = part & ~ndimage.binary_dilation(ink, iterations=1)
                mask[box] |= flat
                fill[box][flat] = back
            self._pills = (mask, fill)
        return self._pills

    def with_map(self, x):
        """The capture with its map replaced by [x]: x under the chrome, edges and shadows with their own opacity
        (chrome + (1 − a) × x, exact: nothing of the old map stays on an edge); where the chrome is solid (pills
        and their texts, buttons, bar), the capture itself, but the background of the pills flat (pill_fill)."""
        out = self.chrome + (1.0 - self.a)[..., None] * x
        solid = self.a >= 0.999
        out[solid] = self.img[solid]
        mask, fill = self.pill_fill()
        out[mask] = fill[mask]
        return out


def pill2_right(img):
    """Last column of the text of the scale pill (px): the pill ends a fixed padding after it."""
    cols = np.nonzero((img[150:200, 100:1000].mean(-1) < 175).any(0))[0]
    last = cols[0]
    for x in cols[1:]:
        if x - last > 26:
            break
        last = x
    return 100 + int(last)


def shot_at_other_zoom(name):
    """A shot at another zoom: same chrome, but its scale pill is longer or shorter; the pill's right end is moved."""
    a, _ = chrome_alpha()
    ref_end, end = pill2_right(capture(REF)), pill2_right(capture(name))
    shift = end - ref_end
    y0, y1 = PILL2_BAND
    cut = 300

    def stretch(img):
        band = img[y0:y1]
        new = np.zeros_like(band)
        new[:, :cut] = band[:, :cut]
        if shift >= 0:
            new[:, cut:cut + shift] = band[:, cut:cut + 1]
            new[:, cut + shift:] = band[:, cut:W - shift]
        else:
            new[:, cut:W + shift] = band[:, cut - shift:]
        out = img.copy()
        out[y0:y1] = new
        return out

    print(f"  {name}: scale pill {shift:+d} px")
    return Shot(name, stretch(a), chrome_region(pill2_right=PILLS[1][2] + shift), stretch(chrome_premultiplied()))


FREE_SHOT = "rando-hiver-z14-snowbase-toutes-altitudes.jpg"  # SnowBase Map at all altitudes: no SCAN 25 shows
IGN_SEEDS = [(248, 232, 8), (248, 112, 24), (232, 8, 8), (200, 136, 184)]  # 30–35°, 35–40°, 40–45°, 45° and more


def free_layers():
    """The layers of « Rando Hiver » that are free maps, at the z14 framing, without the SCAN 25 (rule 11):
    S: what lies under IGN Pentes with SnowBase Map at all altitudes (SnowBase Map, the pistes and traces over it):
       the free shot, IGN Pentes taken out;
    V: what lies under IGN Pentes where SnowBase Map is hidden: the traces and pistes over the app's white (the
       bottom map, OpenStreetMap, has no tile here);
    a, P: IGN Pentes, opaque: its coverage (0 to 1) and colour. Over the same map, the shot at 100 % is that map or
       one of the four colours (P), mixed only on the edges: a is the share of the colour that explains the shot.
    Of the removed shots (IGN Pentes at 0 and 100 %, the SCAN 25 everywhere), nothing is kept where IGN Pentes, the
    traces and the pistes draw nothing. Cached: the shots take a while to clean. The cache's name holds a fingerprint
    of the chrome model the shots were cleaned with: a changed model makes it again (round 12, point 2: made with the
    old model, its maps were too light where the new one sees less shadow, a white patch between the pills)."""
    if "free" in _MEMO:
        return _MEMO["free"]
    import glob
    import hashlib
    (alpha, _), chrome = chrome_alpha(), chrome_premultiplied()
    model = hashlib.sha1(alpha.tobytes() + chrome.tobytes()).hexdigest()[:12]
    path = os.path.join(CACHE, f"free-layers-z14-{model}.npz")
    for old in glob.glob(os.path.join(CACHE, "free-layers-z14*.npz")):
        if old != path:
            os.remove(old)
    if os.path.exists(path):
        d = np.load(path)
        _MEMO["free"] = {k: d[k] for k in d.files}
        return _MEMO["free"]
    from scipy import ndimage
    sans, full = Shot("rando-hiver-z14-sans-ign-pentes.jpg"), Shot("rando-hiver-z14-ign-pentes-100.jpg")
    s0, sall = Shot("rando-hiver-z14-sans-snowbase.jpg"), Shot(FREE_SHOT)
    d = full.map - sans.map
    mag = np.abs(d).max(-1)
    # The four colours, as the shot draws them (JPEG): medians of the pixels plainly of each.
    pal = np.array(IGN_SEEDS, np.float32)
    sel = mag > 80
    sel[:330] = False
    sel[NAV_TOP:] = False
    px = full.map[sel]
    for _ in range(3):
        dist = np.linalg.norm(px[:, None, :] - pal[None], axis=2)
        k = dist.argmin(1)
        near = dist[np.arange(len(px)), k] < 60
        pal = np.array([np.median(px[near & (k == j)], axis=0) for j in range(len(pal))], np.float32)
    best_a = np.zeros((H, W), np.float32)
    best_r = np.full((H, W), 1e9, np.float32)
    best_p = np.zeros((H, W), np.int8)
    for j, colour in enumerate(pal):
        v = colour[None, None, :] - sans.map
        share = np.clip((d * v).sum(-1) / np.maximum((v * v).sum(-1), 1.0), 0, 1)
        r = np.linalg.norm(d - share[..., None] * v, axis=-1)
        better = r < best_r
        best_a, best_r = np.where(better, share, best_a), np.where(better, r, best_r)
        best_p = np.where(better, j, best_p)
    a = np.where(mag < 14, 0.0, best_a).astype(np.float32)  # under 14: JPEG noise
    # Inside a patch, the shot's own pixel (a mix of two neighbouring colours on their border); on its edge, where the
    # shot is partly the map below, the colour alone.
    P = np.where((a >= 0.97)[..., None], full.map, pal[best_p]).astype(np.float32)
    # SnowBase Map everywhere, under IGN Pentes: the free shot is (1 − 0.3 a) S + 0.3 a P.
    keep = 1.0 - IGN_OPACITY * a
    S = (sall.map - IGN_OPACITY * a[..., None] * P) / np.maximum(keep, 0.3)[..., None]
    # Traces and pistes: drawn over both maps, so the same on the shot with the SCAN 25 everywhere and on the free
    # one (IGN Pentes is over them on both); coloured (traces, pistes) or dark (lifts, icons); specks taken out.
    x = (s0.map + sall.map) / 2.0
    xl = (x - IGN_OPACITY * a[..., None] * P) / np.maximum(keep, 0.3)[..., None]
    same = np.abs(s0.map - sall.map).max(-1) < 16
    line = same & ((xl.max(-1) - xl.min(-1) > 70) | (xl.mean(-1) < 110))
    lab, n = ndimage.label(line)
    sizes = ndimage.sum(line, lab, range(1, n + 1))
    line = np.isin(lab, np.nonzero(sizes >= 8)[0] + 1)
    edge = np.clip(ndimage.gaussian_filter(line.astype(np.float32), 0.6) * 1.6, 0, 1) * 0.6
    cov = np.where(line, 1.0, edge)
    idx = ndimage.distance_transform_edt(~line, return_indices=True)[1]
    V = 255.0 + cov[..., None] * (xl[idx[0], idx[1]] - 255.0)
    out = {"S": S.astype(np.float32), "V": V.astype(np.float32), "a": a, "P": P, "pal": pal,
           "scan": s0.map.astype(np.float32), "free": sall.map.astype(np.float32)}
    np.savez_compressed(path, **out)
    _MEMO["free"] = out
    return out


def compose(opacity, snow=None):
    """IGN Pentes at [opacity] (number or per pixel) over SnowBase Map at all altitudes, or only where [snow] (0 to 1
    per pixel): elsewhere, the traces and pistes over the app's white."""
    fl = free_layers()
    base = fl["S"] if snow is None else snow[..., None] * fl["S"] + (1.0 - snow[..., None]) * fl["V"]
    o = np.broadcast_to(np.asarray(opacity, np.float32), (H, W))[..., None] * fl["a"][..., None]
    return base + o * (fl["P"] - base)


def scan_share(x, where=None):
    """Share of the pixels of [x] (a map, chrome taken out) that are the SCAN 25: as on the shot with the SCAN 25
    everywhere, where that one differs from the free one (so neither a trace, nor a piste, nor IGN Pentes) and is
    not white (the white of its paper is the white the app shows without a map)."""
    fl = free_layers()
    own = (np.abs(fl["scan"] - fl["free"]).max(-1) > 40) & (fl["scan"].min(-1) < 230)
    if where is not None:
        own &= where
    hit = own & (np.abs(x - fl["scan"]).max(-1) < 12)
    return hit.sum() / max(own.sum(), 1)


def soft_step(value, limit, width=8.0):
    return np.clip((value - limit) / width + 0.5, 0, 1).astype(np.float32)


def over(img, rgba):
    a = rgba[..., 3:4]
    return img * (1 - a) + rgba[..., :3] * 255.0 * a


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


SNOW_LIMIT = {"N": 1400, "NE": 1400, "NO": 1400, "S": 1800, "SE": 1800, "SO": 1800, "E": 1600, "O": 1600}


def snow_limit(tr):
    """Lower limit of the snow of the example bulletin, face by face; flat ground: the higher one."""
    table = np.array([SNOW_LIMIT[name] for name in sp.SECTORS], dtype=np.float32)
    lim = table[np.clip(tr["sector"], 0, 7)]
    return np.where(tr["sector"] < 0, 1800.0, lim)


DARK_SHOT = "conditions-zoom-altitude-sombre.jpg"
DARK_BAR_SHOT = "carte-sombre.jpg"  # the map screen in dark theme: its bottom bar (#133443, the light one is #163A4A)
DARK_LIFT = 554  # px: the + − ⇄ of the dark shot are this much higher (the panel is open); measured by overlap


def dark_screen(ref, x):
    """The map screen in dark theme with the map [x]: pills and ring of the dark shot (its map is the reference's,
    down to its lifted bar at 1610 px), its + − ⇄ moved down to their place without the panel; below, the map, then
    the bottom bar of the dark map screen (darker than the light one: #133443, not #163A4A)."""
    d = capture(DARK_SHOT)
    assert np.abs(d[400:1100] - ref.img[400:1100]).mean() < 1.0, "the dark shot no longer has the reference's map"
    top = 1598
    out = ref.with_map(x)
    # The dark shot is the light one with other chrome colours over the same map: what the new map changes on the
    # light shot (exact, chrome + (1 − a) × x) changes the dark one the same way.
    out[:top] = (d + (out - ref.img))[:top]
    y0, y1, x0 = 1700, 2156, 880
    lifted = slice(y0 - DARK_LIFT, y1 - DARK_LIFT)
    out[lifted.start:top, x0:] = x[lifted.start:top, x0:]  # where the dark shot has them, the map

    # Their opacity, from the map they cover in the dark shot (the reference has no chrome there): dark buttons and
    # their shadow darken it; solid where the light buttons are solid.
    dm, mm = d[lifted, x0:], ref.img[lifted, x0:]
    a = 1.0 - np.clip(dm.mean(-1) / np.maximum(mm.mean(-1), 1.0), 0, 1)
    a = np.where(ref.a[y0:y1, x0:] > 0.95, 1.0, a)
    a = np.where(np.abs(dm - mm).max(-1) < 4, 0.0, a)[..., None]
    out[y0:y1, x0:] = dm + (1.0 - a) * (x[y0:y1, x0:] - mm)
    bar = capture(DARK_BAR_SHOT)
    assert np.abs(bar[NAV_TOP + 20:, 30] - [19, 52, 67]).max() < 12, "no dark bar in " + DARK_BAR_SHOT
    out[NAV_TOP:] = bar[NAV_TOP:]  # same layout as the light bar (no tab lit), opaque
    return out


THUMB_GROUND = (226.0, 236.0, 239.0)  # #E2ECEF, MaterialTheme.toolMap.tile: the square under a thumbnail (MapThumbnail)


def risk_thumbnails(out, tr):
    """The thumbnails of « Risque d'avalanche », as the app draws a layer's: the layer alone (scale B, the example
    bulletin), its transparent parts showing the square the app lays under it (#E2ECEE, as under
    Traces_ski_yeti_api), one tile of the view (256 dp, the square at its centre) brought to the thumbnail's size.
    One picture, wherever the row shows (round 12): plain for the sheet and the catalogue (the page rounds its
    corners), and in the list of « Cartes et calques » inside the frame of the app's thumbnails there (turquoise ring:
    vignette-traces-ski, whose inside is the same square)."""
    from scipy import ndimage
    ground = np.array(THUMB_GROUND, np.float32)
    side = int(round(256 * PX_PER_DP))
    x0, y0 = W // 2 - side // 2, H // 2 - side // 2
    layer = over(np.broadcast_to(ground, (side, side, 3)).copy(), risk(tr, "B")[y0:y0 + side, x0:x0 + side])
    tile = Image.fromarray(np.clip(layer + 0.5, 0, 255).astype(np.uint8))
    tile.resize((146, 146), Image.LANCZOS).save(os.path.join(out, "vignette-risque-grande.png"), optimize=True)
    frame = np.asarray(Image.open(os.path.join(out, "vignette-traces-ski.png")).convert("RGB")).astype(np.float32)
    ring = np.median(frame[frame.shape[0] // 2, :5], axis=0)  # the ring, on the left of the middle row
    inside = np.linalg.norm(frame - ring, axis=-1) > 60
    lab, _ = ndimage.label(inside)
    inside = lab == lab[frame.shape[0] // 2, frame.shape[1] // 2]  # the square (the trace in it included)
    ys, xs = np.nonzero(inside)
    box = (int(xs.min()), int(ys.min()), int(xs.max()) + 1, int(ys.max()) + 1)
    content = np.zeros_like(frame)
    content[box[1]:box[3], box[0]:box[2]] = np.asarray(
        tile.resize((box[2] - box[0], box[3] - box[1]), Image.LANCZOS)).astype(np.float32)
    # Its rim, between the ring and the square: each pixel's share of the square, from its colour.
    rim = ndimage.binary_dilation(inside, iterations=2) & ~inside
    d = ground - ring
    share = np.clip(((frame - ring) * d).sum(-1) / (d * d).sum(), 0, 1)
    idx = ndimage.distance_transform_edt(~inside, return_indices=True)[1]
    near = content[idx[0], idx[1]]  # the colour of the nearest pixel of the square
    out_img = np.where(inside[..., None], content, frame)
    out_img = np.where(rim[..., None], frame + share[..., None] * (near - ground), out_img)
    save_png(np.clip(out_img, 0, 255), out, "vignette-risque.png")


def draw_all(out):
    os.makedirs(out, exist_ok=True)
    tr = terrain()
    a, region = chrome_alpha()
    ref = Shot(REF)
    free = Shot(FREE_SHOT)
    night = Shot(NIGHT_SHOT)
    cc = capture("cartes-et-calques-rando-hiver.jpg")  # only its bottom bar, « Cartes » lit
    fl = free_layers()
    deg = np.degrees(np.arctan(tr["t"]))
    print(f"  centre: {tr['elev'][1200, 540]:.0f} m, {deg[1200, 540]:.1f}°, sector {sp.SECTORS[tr['sector'][1200, 540]]}")
    clear = ~region
    m1550 = soft_step(tr["elev"], 1550.0)
    above = clear & (m1550 > 0.99)
    below = clear & (m1550 < 0.01)
    today = free.map  # the free shot: IGN Pentes at 30 % over SnowBase Map at all altitudes
    print(f"  check, IGN Pentes at 30 % over SnowBase Map: {np.abs(compose(IGN_OPACITY) - today)[clear].mean():.1f}"
          f" / 255 from the free shot")
    print(f"  check, SnowBase Map from 1550 m: {np.abs(compose(IGN_OPACITY, m1550) - ref.map)[above].mean():.1f} / 255"
          f" from the reference above 1550 m; below, white, traces and pistes: SCAN 25 on "
          f"{scan_share(compose(IGN_OPACITY, m1550), below) * 100:.2f} % of its own pixels (reference: "
          f"{scan_share(ref.map, below) * 100:.0f} %)")
    shares = {}

    def save(img_map, name, shot=ref, x=None, base=None):
        """[shot] with the map [img_map]: the free layers and what the preview computes, nothing else."""
        save_jpeg(shot.with_map(img_map) if x is None else x, out, name)

    def lit(img, other):
        r = img.copy()
        r[NAV_TOP:] = other[NAV_TOP:]
        return r

    # Today (the free shot itself), and with the « Cartes » tab lit.
    save_jpeg(free.img, out, "rh.jpg")
    save_jpeg(lit(free.img, cc), out, "rh-cartes.jpg")

    # Q1: IGN Pentes (montagne) with the conditions of the example: slopes of 35° and more, NW to E faces.
    keep = sp.slope_alpha(tr["t"], 35.0) * sp.aspect_alpha(tr["sector"], BULLETIN["exposed"])
    save(compose(IGN_OPACITY * keep), "rh-ign-conditions.jpg")

    # Q3: the risk layer on top of « Rando Hiver ».
    for name in ("A", "B", "C"):
        rgba = risk(tr, name, checker=8 if name == "A" else None)
        save(over(today, rgba), f"rh-risque-{name}.jpg", base=today)
    rgba = sp.risk_rgba(tr["elev"], tr["t"], tr["sector"], BULLETIN, "E")
    save(over(today, rgba), "rh-risque-E.jpg", base=today)
    risk_thumbnails(out, tr)

    # Q6 A (= Q3 D): IGN Pentes at 75 % / 55 % on the faces of the bulletin, 30 % elsewhere.
    lv = level_map(tr)
    exposed = sp.aspect_alpha(tr["sector"], BULLETIN["exposed"])
    top = (lv == BULLETIN["above"]).astype(np.float32)
    opacity = IGN_OPACITY + exposed * (0.45 * top + 0.25 * (1 - top))
    save(compose(opacity), "rh-ign-bulletin.jpg")
    # Q6 B: the same opacities, IGN Pentes in the colour of the level where it is drawn.
    colours = np.zeros((H, W, 3), np.float32)
    for level in (2, 3):
        colours[lv == level] = sp.PALETTES["B"][level]
    save(fl["S"] + (opacity * fl["a"])[..., None] * (colours - fl["S"]), "rh-ign-niveaux.jpg", base=fl["S"])

    # Q4 B: only the faces of the bulletin. No valid bulletin: grey slopes.
    save(over(today, risk(tr, "B", other_alpha=0.0)), "rh-risque-versants.jpg", base=today)
    # Q5 B and C: the morning of the example (2 everywhere, 3 above 2200 m from noon).
    morning = dict(BULLETIN, above=2)
    save(over(today, risk(tr, "B", bulletin=morning)), "rh-risque-matin.jpg", base=today)
    save(over(today, grey_slopes(tr)), "rh-sans-bulletin.jpg", base=today)

    # Night mode: the night shot, its map with the risk layer, darkened like the rest of the map.
    risk_b = over(today, risk(tr, "B"))
    save(risk_b, "rh-nuit.jpg", x=night.with_map(NIGHT_FACTOR * risk_b), base=today)
    # Dark theme: the shot of the panel in dark theme has the same map, pixel for pixel, and the same pills and ring
    # (same opacity as the light ones); its + − ⇄ are lifted by the panel: they are put back at their place.
    save(risk_b, "rh-sombre.jpg", x=dark_screen(ref, risk_b), base=today)
    save(risk_b, "rh-risque-B-cartes.jpg", x=lit(ref.with_map(risk_b), cc), base=today)

    # Q7 A: SnowBase Map above the snow of the bulletin, face by face; below, the bottom map (white here).
    snow = soft_step(tr["elev"], snow_limit(tr))
    save(compose(IGN_OPACITY, snow), "rh-neige.jpg")
    # Q8 A: « Rando Hiver » once the bulletins are set, both at once: IGN Pentes at the opacity of Q6 A over SnowBase
    # Map above the snow of Q7 A (« Cartes » tab lit), and with the risk layer added on top.
    rando = compose(opacity, snow)
    save(rando, "rh-bulletin-cartes.jpg", x=lit(ref.with_map(rando), cc))
    save(over(rando, risk(tr, "B")), "rh-risque-B-bulletin-cartes.jpg",
         x=lit(ref.with_map(over(rando, risk(tr, "B"))), cc), base=rando)

    # Q10: IGN Pentes only inside a zone of « Croquis », or only inside the Mont-Blanc massif (with its outline).
    inside = polygon_px_mask(ZONE_PX)
    save(compose(IGN_OPACITY * inside), "rh-zone-forme.jpg")
    lon_lat = [px_to_lonlat(tr, x, y) for x, y in ZONE_PX]
    print("  zone:", ", ".join(f"{lat:.5f} {lon:.5f}" for lon, lat in lon_lat))
    import preview_images as pi
    regions = pi.load_regions("eaws-FR_micro-regions.geojson.json")
    x0, y0 = int(tr["x0"]), int(tr["y0"])
    fr03 = sp.polygon_mask(regions["FR-03"], ZOOM, x0, y0, W, H, 3)
    img = Image.fromarray(np.clip(compose(IGN_OPACITY * fr03) + 0.5, 0, 255).astype(np.uint8))
    pi.draw_outline(img, regions["FR-03"], ZOOM, x0, y0, (22, 58, 74, 235), width=6)
    save(np.asarray(img).astype(np.float32), "rh-massif.jpg", base=compose(IGN_OPACITY * fr03))
    gone = (fl["a"] > 0.5) & (fr03 < 0.5)
    print(f"  massif: IGN Pentes taken out on {gone[340:900].mean() * 100:.1f} % of the rows 130 to 343 dp")
    # Every map above is made of the free layers (S, V, IGN Pentes), of the free shot and of what the preview computes
    # (risk, grey slopes, outlines): so they are checked, not each image (the colours of a computed layer can match
    # one of the SCAN 25 by chance).
    for name, layer in (("SnowBase Map, traces, pistes (S)", fl["S"]), ("traces and pistes on white (V)", fl["V"]),
                        ("free shot", today)):
        shares[name] = scan_share(layer, clear)
        print(f"  SCAN 25 in {name}: {shares[name] * 100:.3f} % of its own pixels")
    assert max(shares.values()) < 0.001, "a free layer still shows the SCAN 25"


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
    os.makedirs(out, exist_ok=True)
    a, _ = chrome_alpha()
    ref = Shot(REF)
    cc = capture("cartes-et-calques-rando-hiver.jpg")
    fiche = capture("fiche-ign-pentes.jpg")
    alerts = capture("reglages-alertes.jpg")
    dialog = capture("dialogue-zoom-du-calque.jpg")
    # The bottom bar above a panel: its first 200 px (the app lifts it by the panel's height), no tab lit.
    save_png(ref.img[NAV_TOP:NAV_TOP + 200], out, "nav.png")
    # + − ⇄ alone, edges and shadows with their own opacity, to be lifted with the bar onto any map.
    y0, y1, x0, x1 = 1730, 2168, 900, 1080
    aa = np.where(a[y0:y1, x0:x1] > 0.01, a[y0:y1, x0:x1], 0.0)
    aa[2164 - y0:] = 0.0  # the bar's own shadow: it goes with the bar
    chrome = chrome_premultiplied()[y0:y1, x0:x1] / np.maximum(aa, 1e-3)[..., None]
    save_png(np.clip(np.where(aa[..., None] > 0, chrome, 0.0), 0, 255), out, "fab.png", alpha=aa)
    # Status bar and top bar of the settings (the tabs are drawn by the HTML); the gesture bar of a page.
    save_png(alerts[:231], out, "reglages-haut.png")
    save_png(alerts[2340:], out, "barre-gestes.png")
    # The number keyboard under a dialog.
    save_png(dialog[1515:], out, "clavier.png")
    # Thumbnails of the five maps of « Rando Hiver » (with their turquoise ring), from the capture where OpenStreetMap
    # is its bottom map (the SCAN 25's thumbnail is not shown, rule 11), and of the favourite chips.
    modified = capture("cartes-et-calques-rando-hiver-modifie.jpg")
    for i, name in enumerate(["ign-pentes", "traces-ski", "pistes", "snowbase", "osm"]):
        y = 1127 + 147 * i
        save_png(modified[y:y + 94, 158:252], out, f"vignette-{name}.png")
    save_png(fiche[1040:1186, 74:220], out, "vignette-ign-pentes-grande.png")
    save_png(cc[1073:1161, 62:358], out, "puce-rando-ete.png")
    save_png(cc[1073:1161, 371:711], out, "puce-rando-hiver.png")
    # The favourite once changed: dotted chip with a dot, and « Mettre à jour » / « + Nouveau… ».
    save_png(modified[919:1009, 371:752], out, "puce-rando-hiver-modifie.png")
    save_png(modified[1864:1980, 50:1030], out, "boutons-favori-modifie.png")
    catalogue_base(out)
    today_shots(out)


def recompose(name, x, ref):
    """The capture [name], a panel or a sheet over the reference's map (same framing, same layers), with that map
    replaced by [x]. Per pixel, the share k of the map that the capture lets through: 1 where it shows the map, less
    under a shadow (the same share on the three channels), 0 on what is opaque (a panel, a button, a pill); the
    capture + k × (x − map). So the panels, buttons and their shadows stay as the app drew them. Where the capture is
    the reference itself (the map above a sheet, with the three pills), the reference's own model of its chrome
    instead (Shot.with_map: chrome + (1 − a) × x): on the edges of the pills and in their shadows, k found from the
    map alone kept dots of the old map (round 11, point 5: a grey streak between the 2nd and 3rd pills, a dark edge
    on their left)."""
    from scipy import ndimage
    cap = capture(name)
    m = ref.map
    k = np.clip((cap * m).sum(-1) / np.maximum((m * m).sum(-1), 1.0), 0, 1)
    resid = np.abs(cap - k[..., None] * m).max(-1)
    k = np.where(resid < 14, k, 0.0)
    k = ndimage.median_filter(k, size=3)  # single pixels where the map and the panel happen to agree
    k[NAV_TOP - 4:] = np.where(np.abs(cap - m)[NAV_TOP - 4:].max(-1) < 10, 1.0, 0.0)
    out = cap + k[..., None] * (x - m)
    # The part of the screen that is the reference, pixel for pixel: whole areas joined to the top of the screen
    # (no spot of a panel that happens to match the map), a little inside their border.
    same = ndimage.binary_opening(np.abs(cap - ref.img).max(-1) <= 6, iterations=8)
    lab, _ = ndimage.label(same)
    same = np.isin(lab, np.setdiff1d(np.unique(lab[0]), [0]))
    same = ndimage.binary_erosion(same, iterations=3)
    w = ndimage.gaussian_filter(same.astype(np.float32), 1.5)[..., None]
    out = w * ref.with_map(x) + (1.0 - w) * out
    return out, np.where(same, 1.0 - ref.a, k)


def today_shots(out):
    """The captures of today shown whole (01, 09, 18): free ones copied; the others, a panel or a sheet over the
    reference's map, with their map replaced by the free one: SnowBase Map from 1550 m as in the favourite (white
    below, as the app shows a map without tiles), IGN Pentes at 30 % (round 10, point 5: the sheet too)."""
    import shutil
    for name in ("rando-hiver-z14-snowbase-toutes-altitudes", "cartes-et-calques-rando-hiver-modifie",
                 "menu-point-central"):
        shutil.copyfile(capture_path(name + ".jpg"), os.path.join(out, f"cap-{name}.jpg"))
        print(f"  cap-{name}.jpg")
    tr = terrain()
    ref = Shot(REF)
    m1550 = soft_step(tr["elev"], 1550.0)
    maps = {"conditions-zoom-altitude-et-ou": compose(IGN_OPACITY, m1550),
            "conditions-snowbase": compose(IGN_OPACITY, m1550),
            "fiche-ign-pentes": compose(IGN_OPACITY, m1550)}
    for name, x in maps.items():
        img, k = recompose(name + ".jpg", x, ref)
        shown = k > 0.5
        share = scan_share(img, shown & ~chrome_region())
        save_jpeg(img, out, f"rc-{name}.jpg")
        print(f"    map shown on {shown[:NAV_TOP].mean() * 100:.0f} % of the screen; SCAN 25 on {share * 100:.3f} % "
              f"of its own pixels")
        assert share < 0.001, name + " still shows the SCAN 25"


# The layers session (branch claude/zealous-johnson-lidpin, 5fefe49: its last commit on 2026-12-12, when the user
# answered its question 21): its picture of the layer « Ombre du soleil » (the relief session's), alone, RGBA, on its
# view of Chamonix (compose_captures.py, sun_picture); the thumbnail of its « Réseau mobile »; its page A of question
# 21 (02-cartes-disponibles-un-groupe), where the thumbnail of « Zones de quiétude de la faune » is cut from.
COUCHES = "5fefe49"


def couches_asset(name, folder="assets"):
    """A picture of the layers session (docs/previews/p41-couches/assets, or img), read in the git history, cached."""
    cached = os.path.join(CACHE, "couches", COUCHES, folder, name)
    if not os.path.exists(cached):
        os.makedirs(os.path.dirname(cached), exist_ok=True)
        data = subprocess.run(["git", "-C", ROOT, "show", f"{COUCHES}:docs/previews/p41-couches/{folder}/{name}"],
                              check=True, capture_output=True).stdout
        with open(cached + ".part", "wb") as f:
            f.write(data)
        os.replace(cached + ".part", cached)
    return cached


# The page A of question 21 of the layers session (catalogue_base): its rows (px) and its scroll, as it draws them.
LIST_TOP, LIST_END, ONE_GROUP_SCROLL, ONE_GROUP_ROWS = 400, 2337, 202, (178, 220, 199, 199)


def catalogue_base(out):
    """« Cartes disponibles ▸ ✓ Calques », two pages. catalogue-base.png: the group « Calculées par ToolMap » (question
    21 B of the layers session, not retained) just before « Autres cartes », the app's catch-all group, always the last
    (GroupKind, MapCatalog.kt), which comes down under it; the floating button stays, over the list (as when it
    scrolls). catalogue-base-A.png: one group, « Données ouvertes » (21 A, retained), as the layers session draws it,
    the list scrolled by a row (below). Rows as MapRow lays them
    (AvailableMapsScreen.kt): 10 dp above and below, so 76 dp with three lines, 68 with two (the thumbnail and the
    switch: 48), a divider of 1 dp between two rows. The group's header is the IGN group's, cleared, with a second line
    of credit (16 dp more, the chevron 8 dp lower, as in the OpenStreetMap group's); its card, the IGN group's, cleared,
    two rows of three lines long. preview_screens.py writes the texts, thumbnails and switches. The bar says « Fond :
    OpenStreetMap · 4 calques » (the previews are on OpenStreetMap, answer 1 a), made as the layers session makes it
    (make_pages.osm_subtitle): the word of the dark capture, mapped channel by channel to the colours of the light bar,
    then « · 4 calques » moved left after it."""
    from scipy import ndimage
    cap, dark = capture("cartes-disponibles-calques.jpg"), capture("cartes-disponibles-calques-sombre.jpg")
    img = cap.copy()
    page = cap[1706, 21].copy()
    bd, fd = np.array((19.0, 52.0, 67.0)), np.array((183.0, 208.0, 219.0))  # dark bar, its subtitle
    bl, fl = np.array((22.0, 58.0, 74.0)), np.array((202.0, 223.0, 235.0))  # light bar, its subtitle
    img[160:205, 240:800] = bl
    img[160:205, 240:480] = bl + (fl - bl) / (fd - bd) * (dark[160:205, 240:480] - bd)
    img[160:205, 477:655] = cap[160:205, 620:798]
    img_top = img.copy()  # the bar with its subtitle, the tabs and the groups OpenStreetMap and IGN, as captured
    # px of the capture: the IGN group's header (title and one line of credit) from 32 px under the card above, then
    # its card (rows 1150 to 1348), « Autres cartes » (header and card) from 1349 to 1659; a card's divider (1 dp:
    # three rows of the OpenStreetMap group's card); the floating button.
    head, card, other, divider = cap[1034:1144].copy(), cap[1150:1349].copy(), cap[1349:1660], cap[800:803]
    head[:, 42:976] = page  # title, size and credit (the chevron stays)
    chevron = head[36:76, 976:1040].copy()  # rows 410.9 to 416.6 dp
    head[36:76, 976:1040] = page
    card[:, 74:1005] = 255.0  # thumbnail, texts, switch and ⋮ (the rounded corners stay)
    card[30:170, 60:74] = 255.0  # the thumbnail's left edge, clear of the corners
    dots = cap[1219:1281, 950:980]  # the ⋮ of the IGN row, centred on its row
    line = card[99:100]

    def group(lst, heights):
        """From the bottom of the IGN card (y 1349) down: the new group's header (two lines of credit) and its card
        of rows of [heights] px (a divider of 1 dp between two rows, the ⋮ centred on each), then « Autres cartes »
        (header and card). Returns the tops of the rows and the top of « Autres cartes »."""
        y = 1349
        lst[y:] = page
        lst[y + 32:y + 142] = head
        lst[y + 32 + 36 + 21:y + 32 + 76 + 21, 976:1040] = chevron  # 21 px (8 dp) lower
        top = y + 190  # the card: 148 px under the card above with one line of credit, 42 more with two
        body, tops, t = [card[:100]], [], top
        for k, h in enumerate(heights):
            if k:
                body.append(divider)
                t += 3
            tops.append(t)
            body.append(np.repeat(line, h - (100 if k == 0 else 0) - (100 if k == len(heights) - 1 else 0), 0))
            t += h
        body.append(card[99:])
        new_card = np.concatenate(body)
        assert new_card.shape[0] == t - top, (new_card.shape, t, top)
        lst[top:t] = new_card
        for r, h in zip(tops, heights):
            c = int(round(r + h / 2))
            lst[c - 31:c + 31, 950:980] = dots
        lst[t:t + other.shape[0]] = other
        return tops, t

    def finish(img, name):
        """The floating button over the list: its box (radius 16 dp), and its shadow (0 4 px 10 px, 28 %, as the
        layers session lays it); the gesture bar of the capture."""
        fab = _round_rect(563, 2148, 1037, 2294, 42, grow=0)
        shade = ndimage.gaussian_filter(np.roll(fab, 4, axis=0), 5.0) * 0.28
        img = img * (1.0 - shade[..., None])
        img = fab[..., None] * cap + (1.0 - fab[..., None]) * img
        img[2337:] = cap[2337:]
        save_png(img, out, name)

    dp = lambda v: v / PX_PER_DP  # noqa: E731
    # B: two rows of three lines (76 dp, as the risk's; « Calculée sur le téléphone » too: 98bb618 of the layers
    # session), the list not scrolled.
    tops, bottom = group(img, (199, 199))
    finish(img, "catalogue-base.png")
    print(f"  B, new group: header {dp(1381):.1f} dp, rows {dp(tops[0]):.1f} and {dp(tops[1]):.1f} dp, « Autres "
          f"cartes » {dp(bottom):.1f} dp")
    # A (question 21 of the layers session, the user's answer of 2026-12-12: « a, un seul groupe »): one group,
    # « Données ouvertes », as the layers session draws it (make_pages.catalog, its image
    # 02-cartes-disponibles-un-groupe): four rows (MapRow: 68 dp for a name and its zooms, 84 with the name on two
    # lines, 76 with a third line), the list scrolled by a row of three lines and its divider (202 px): what leaves
    # it goes under the segmented buttons (the list runs from y 400), its bottom stops at the gesture bar (y 2337);
    # the floating button stays over it, 6 px under the card.
    lst = np.empty((3000, 1080, 3), np.float32)  # the whole list, « Autres cartes » included
    lst[:1349] = img_top[:1349]
    tops, bottom = group(lst, ONE_GROUP_ROWS)
    one = img_top.copy()
    one[LIST_TOP:LIST_END] = lst[LIST_TOP + ONE_GROUP_SCROLL:LIST_END + ONE_GROUP_SCROLL]
    finish(one, "catalogue-base-A.png")
    shown = [t - ONE_GROUP_SCROLL for t in tops]
    print(f"  A, « Données ouvertes »: header {dp(1381 - ONE_GROUP_SCROLL):.1f} dp, rows "
          + ", ".join(f"{dp(t):.1f}" for t in shown) + f" dp, « Autres cartes » {dp(bottom - ONE_GROUP_SCROLL):.1f}"
          f" dp, the card {2148 - (shown[-1] + ONE_GROUP_ROWS[-1])} px above the floating button")
    assert shown[-1] + ONE_GROUP_ROWS[-1] <= 2148
    # Its thumbnails: « Réseau mobile », the layers session's own (vignette-reseau); « Zones de quiétude de la
    # faune », cut from its image (drawn there as an SVG, zones_thumb: 83 px of 48 dp at its scale, 1.75 px a dp).
    Image.open(couches_asset("vignette-reseau.png")).convert("RGB").resize((146, 146), Image.LANCZOS).save(
        os.path.join(out, "vignette-reseau.png"), optimize=True)
    theirs = Image.open(couches_asset("02-cartes-disponibles-un-groupe.png", "img")).convert("RGB")
    theirs.crop((90, 1202, 173, 1285)).resize((146, 146), Image.LANCZOS).save(
        os.path.join(out, "vignette-quietude.png"), optimize=True)
    # « Ombre du soleil »: its thumbnail as the app draws it, the layer alone on the square under a transparent layer
    # (the part the layers session takes for its own, vignette-ombre).
    sun = np.asarray(Image.open(couches_asset("ombre-1300.png")).convert("RGBA")).astype(np.float32)[1300:2100, 140:940]
    a = sun[..., 3:4] / 255.0
    thumb = np.array(THUMB_GROUND, np.float32) * (1 - a) + sun[..., :3] * a
    Image.fromarray(np.clip(thumb + 0.5, 0, 255).astype(np.uint8)).resize((146, 146), Image.LANCZOS).save(
        os.path.join(out, "vignette-ombre.png"), optimize=True)
    system_bars_under_dialog(cap, out)


def system_bars_under_dialog(cap, out):
    """The system bars of a page under a dialog, laid above the scrim (round 5, defect 3). The app dims the page
    (× 0.40) but not the time and icons of the status bar, which stay white; the gesture handle, dark on the light
    page, turns light (capture stockage-tout-effacer-confirmation). Each pixel's share of glyph or handle comes from
    the page's capture: c = a·glyph + (1 − a)·background."""
    weights = np.array([0.299, 0.587, 0.114], np.float32)
    status = cap[:63]  # 24 dp; the time and icons from row 14 to row 48
    bg = np.median(status[52:].reshape(-1, 3), axis=0)
    # Each pixel: background + a·(icon − background), the icon white (time, signal, wifi, battery's bolt) or the
    # battery's green, the one that explains the pixel best; the icons keep their colour, only the background dims.
    green = np.median(status[(status[..., 1] > 150) & (status[..., 0] < 80)], axis=0)
    best_a, best_r = None, None
    for icon in (np.array([255.0, 255.0, 255.0]), green):
        v = icon - bg
        a = np.clip(((status - bg) @ v) / (v @ v), 0, 1)
        r = np.linalg.norm(status - bg - a[..., None] * v, axis=2)
        if best_a is None:
            best_a, best_r = a, r
        else:
            best_a, best_r = np.where(r < best_r, a, best_a), np.minimum(r, best_r)
    save_png(status - SCRIM * (1 - best_a[..., None]) * bg, out, "barre-etat-voile.png")
    gestures = cap[-63:]  # 24 dp; the handle from row 2364 to row 2373
    page = np.median(gestures[:, :300].reshape(-1, 3), axis=0)
    dark = gestures.reshape(-1, 3)[gestures.reshape(-1, 3) @ weights < 160]
    handle = np.median(dark, axis=0)
    shot = capture(DIALOG_SHOT)
    light = np.median(shot[2364:2374, 420:660].reshape(-1, 3), axis=0)
    a = np.clip((page @ weights - gestures @ weights) / (page @ weights - handle @ weights), 0, 1)[..., None]
    save_png(a * light + (1 - a) * (1 - SCRIM) * page, out, "barre-gestes-voile.png")
    print(f"  under a dialog: status bar {bg.round()} → × {1 - SCRIM:.2f}, glyphs kept; handle {handle.round()} → "
          f"{light.round()} on {(page * (1 - SCRIM)).round()}")


# ---------------------------------------------------------------------------------------------------------------
# Zoom 11 and 10: their own shots; the example's Swiss and Italian maps drawn from the elevations
# ---------------------------------------------------------------------------------------------------------------

def simplify_ring(ring, keep):
    """Douglas-Peucker on a closed ring of (lon, lat), with the tolerance that leaves at most [keep] points (the last
    one repeats the first); in metres, on the plane tangent at the ring's mean latitude."""
    pts = np.array(ring, dtype=float)
    lat0 = math.radians(pts[:, 1].mean())
    xy = np.c_[pts[:, 0] * math.cos(lat0), pts[:, 1]] * 111_320.0
    far = int(np.argmax(np.hypot(*(xy - xy[0]).T)))

    def kept(tol):
        mask = np.zeros(len(xy), bool)
        mask[[0, far, len(xy) - 1]] = True
        stack = [(0, far), (far, len(xy) - 1)]
        while stack:
            a, b = stack.pop()
            if b - a < 2:
                continue
            seg, rel = xy[b] - xy[a], xy[a + 1:b] - xy[a]
            d = np.abs(seg[0] * rel[:, 1] - seg[1] * rel[:, 0]) / max(np.hypot(*seg), 1e-9)
            i = int(np.argmax(d))
            if d[i] > tol:
                mask[a + 1 + i] = True
                stack += [(a, a + 1 + i), (a + 1 + i, b)]
        return mask

    lo, hi = 1.0, 100_000.0
    for _ in range(50):
        mid = math.sqrt(lo * hi)
        lo, hi = (mid, hi) if kept(mid).sum() - 1 > keep else (lo, mid)
    return [tuple(p) for p in pts[kept(hi)]]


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


def label_point(inside, top_dp=264.0):
    """Where a zone's number goes: its point farthest from its border, in the part of the map that neither the
    legend banner (down to [top_dp]), nor + − ⇄, nor the bar covers (pole of inaccessibility); None where less than
    a 30 dp disc of the zone is free. With the number of pixels of the zone."""
    from scipy import ndimage
    free = np.zeros(inside.shape, dtype=bool)
    free[int(top_dp * PX_PER_DP):int(820 * PX_PER_DP), int(6 * PX_PER_DP):int(405 * PX_PER_DP)] = True
    free[int(640 * PX_PER_DP):, int(330 * PX_PER_DP):] = False
    far = ndimage.distance_transform_edt(inside & free)
    if far.max() < 15 * PX_PER_DP:
        return None, None, int(inside.sum())
    y, x = np.unravel_index(int(far.argmax()), far.shape)
    return float(x), float(y), int(inside.sum())


def draw_synthetic(out):
    """Zoom 11 (massifs) and zoom 10 (Chamonix – Zermatt) on their own shots: their map, pills, ring and buttons."""
    import json
    import preview_images as pi
    labels = {}

    # Massifs and their bulletins at zoom 11 around Chamonix: under zoom 12, each massif tinted at 25 % with the
    # colour of its highest level, its number at its centre.
    z11 = shot_at_other_zoom("rando-hiver-z11-chamonix.jpg")
    s = pi.Scene(45.92370, 6.86940, app_zoom_to_tiles(11), w=W, h=H)
    white = z11.map.min(-1) > 238
    low = s.elev < 1550
    countries = pi.load_countries("FRA")
    france = s.mask(countries["FRA"], supersample=2) > 0.5
    outside = ~z11.region & ~france
    print(f"  zoom 11 check: {np.mean(white[outside] == low[outside]) * 100:.0f} % of the pixels outside France agree "
          f"(white valley = under 1550 m)")
    # Below the limit of SnowBase Map, the shot shows the SCAN 25 in France (and a little past its border): the app's
    # white instead, as outside France, where no map of the favourite has tiles. The limit is the app's, from the
    # elevations at its own resolution: 60 m of margin and 4 px around, so that no pixel of the SCAN 25 is left.
    from scipy import ndimage
    under = ndimage.binary_dilation(s.elev < 1610, iterations=4)
    x = np.where(under[..., None], 255.0, z11.map)
    left = (z11.map[..., 1] - z11.map[..., 0] > 18) & ~under & ~z11.region  # green: the SCAN 25's forests
    print(f"  zoom 11, SCAN 25 taken out: {under[~z11.region].mean() * 100:.0f} % of the map white; green left on "
          f"{left.mean() * 100:.2f} % of it")
    regions = pi.load_regions("eaws-FR_micro-regions.geojson.json", "eaws-CH_micro-regions.geojson.json",
                              "eaws-IT-23_micro-regions.geojson.json")
    shown = {}
    for rid, rings in regions.items():
        if not s.touches(rings):
            continue
        inside = s.mask(rings, supersample=2)
        if inside.sum() < 4000:
            continue
        b = MASSIF_BULLETINS.get(rid, MASSIF_BULLETINS[rid[:2]])
        level = max(b["above"], b["below"])
        x += (0.25 * inside)[..., None] * (np.array(sp.PALETTES["B"][level], np.float32) - x)
        lx, ly, n = label_point(inside > 0.5)
        place = [None, None] if lx is None else [round(lx / PX_PER_DP, 1), round(ly / PX_PER_DP, 1)]
        shown[rid] = place + [n, level]
    img = Image.fromarray(np.clip(x + 0.5, 0, 255).astype(np.uint8))
    for rid in shown:
        pi.draw_outline(img, regions[rid], s.zoom, s.x0, s.y0, (40, 40, 48, 190), width=3)
    save_jpeg(z11.with_map(np.asarray(img).astype(np.float32)), out, "z11-massifs.jpg")
    labels["massifs"] = shown
    print("  z11-massifs.jpg:", ", ".join(sorted(shown)))

    # Chamonix to Zermatt, zoom 10: the example's maps (a Swiss and an Italian one, which the user would add) drawn
    # from the elevations at the shot's centre and scale, under the shot's own chrome. In France, the favourite's base
    # map: OpenStreetMap in the previews, in its colours (rule of 2026-12-09: no image shows the SCAN 25).
    z10 = shot_at_other_zoom("rando-hiver-z10-chamonix-zermatt.jpg")
    s3 = pi.Scene(45.97000, 7.31000, app_zoom_to_tiles(10), w=W, h=H)
    countries = pi.load_countries("FRA", "CHE", "ITA")
    fr, ch, it = (style(s3.elev, s3.east, s3.south) for style in (pi.style_osm, pi.style_ch, pi.style_it))
    masks = {code: s3.mask(countries[code], supersample=3) for code in ("FRA", "CHE", "ITA")}
    rest = np.clip(1 - masks["FRA"] - masks["CHE"] - masks["ITA"], 0, 1)
    blank = 0.93 + 0.05 * sp.hillshade(s3.east, s3.south)[..., None] * np.ones(3)
    today = ch * masks["CHE"][..., None] + blank * (1 - masks["CHE"])[..., None]
    save_jpeg(z10.with_map(np.asarray(sp.to_image(today)).astype(np.float32)), out, "syn-pays-actuel.jpg")
    rgb = fr * masks["FRA"][..., None] + ch * masks["CHE"][..., None] + it * masks["ITA"][..., None]
    img = sp.to_image(rgb + ch * rest[..., None])
    for code in ("FRA", "CHE", "ITA"):
        pi.draw_outline(img, countries[code], s3.zoom, s3.x0, s3.y0, (120, 40, 140, 150), width=4, dash=(18, 14))
    save_jpeg(z10.with_map(np.asarray(img).astype(np.float32)), out, "syn-pays-propose.jpg")
    # Q11 D, no country outlines: the Swiss map stops where its user traced the border by hand in Croquis (Forme ▸
    # Zone, « Contour », violet), here the Swiss outline simplified as a hand would trace it, point by point; inside
    # Switzerland but outside the tracing, no map (as outside a map's coverage today); the tracing is drawn by the
    # HTML, solid, as the zone of 13.
    hand = simplify_ring(max(countries["CHE"], key=len), 212)
    in_hand = s3.mask([hand], supersample=3)
    others = masks["FRA"] + masks["ITA"]
    rgb = (ch * in_hand[..., None] + (fr * masks["FRA"][..., None] + it * masks["ITA"][..., None])
           * (1 - in_hand)[..., None] + blank * np.clip(1 - in_hand - others * (1 - in_hand), 0, 1)[..., None])
    save_jpeg(z10.with_map(np.asarray(sp.to_image(rgb)).astype(np.float32)), out, "syn-pays-croquis.jpg")
    pts = pi.project([hand], s3.zoom, s3.x0, s3.y0)[0]
    labels["hand"] = {"points": len(hand) - 1,
                      "dp": [[round(x / PX_PER_DP, 1), round(y / PX_PER_DP, 1)] for x, y in pts[:-1]]}
    print(f"  syn-pays-croquis.jpg: Swiss border traced in {len(hand) - 1} points")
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
