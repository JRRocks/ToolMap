"""Drawing helpers of the previews made on the real captures (make_pages.py): texts placed by their baseline in the
pixels of a capture (Roboto, Material 3 sizes), icons, crops of captures, switches, legend pills, the invented quiet
zones and the lines of the map."""
import html, json, math, os, re, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from capgeo import CHROME, svg_clip_path  # noqa: E402,F401

REPO = os.path.dirname(os.path.dirname(HERE))
CAPDIR = os.path.join(REPO, "docs", "previews", "p41-captures")
CAPS = "../p41-captures/"
AS = "assets/"
DP = 2.625
OP, OPN = "free", "Free"

_caps = {}


def px(name, x, y):
    """Colour of a capture at (x, y), as #rrggbb."""
    if name not in _caps:
        _caps[name] = Image.open(os.path.join(CAPDIR, name)).convert("RGB")
    return "#%02x%02x%02x" % _caps[name].getpixel((x, y))


# Colours of the light and dark themes, sampled on the captures.
C = dict(shell="#163a4a", on_shell="#ffffff", on_shell_v="#c5dae3", on="#191c1d", on_v="#50595d", page="#f1f5f6",
         card="#ffffff", teal="#14918d", sec_c="#d3eeec", on_sec_c="#0c534b", tonal="#e2ecee", divider="#dadedf",
         box="#fafaf8", err="#b3261e", red_text="#8f2b24", disabled="#a6abad")
D = dict(page="#0e1a1f", card="#16262d", on="#dde7ea", on_v="#a9bac1", box="#1a2b32", teal="#5cc9c2")

# Material 3 type scale in screen pixels: size, letter spacing, weight.
ST = {
    "hdr_title": (47.25, 0.39, 500),  # title of a panel header (titleMedium at 18 sp)
    "row_title": (42.0, 1.31, 400),  # bodyLarge
    "body_m": (36.75, 0.66, 400),  # bodyMedium
    "body_s": (31.5, 1.05, 400),  # bodySmall
    "title_l": (57.75, 0.0, 400),  # titleLarge
    "title_m": (42.0, 0.39, 500),  # titleMedium
    "title_s": (36.75, 0.26, 500),  # titleSmall
    "label_l": (36.75, 0.26, 500),  # labelLarge
    "label_m": (31.5, 1.31, 500),  # labelMedium
    "label_s": (28.875, 1.31, 500),  # labelSmall (the credits of the map)
    "box": (42.0, 0.39, 500),  # the boxes of the map
    "headline": (84.0, 0.0, 500),  # big figures (« 15,1 Mo », « 112,0 km »)
}


NB = "\u00a0"


UNIT = re.compile(r"(\d) (?=(?:m|km|%|°|Mo|Ko|Go|px|dp|h|min|s|tuiles|cases|PNG)(?!\w))")


def nb(s, units=False):
    """French spacing: no break inside « » nor before : ; ? !, nor after © (« © OSM », « © contributeurs »); with
    units (the text under the images), nor between a number and its unit (« 2200 m », « 37 tuiles », « 2,5 Mo »)"""
    s = str(s).replace("« ", "«" + NB).replace(" »", NB + "»").replace("© ", "©" + NB)
    for p in (" :", " ;", " ?", " !"):
        s = s.replace(p, NB + p[1])
    return UNIT.sub(lambda m: m.group(1) + NB, s) if units else s


def e(s):
    return html.escape(nb(s), quote=True)


def box(x, y, w, h, bg="transparent", r=0, extra="", inner=""):
    rad = r if isinstance(r, str) else f"{r}px"
    return (f'<div style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;background:{bg};border-radius:{rad};'
            f'{extra}">{inner}</div>')


def T(x, base, s, st="body_m", color=None, w=None, align="left", weight=None, lh=None, extra="", raw=False, size=None,
      ls=None):
    """Text whose first baseline is at `base` (Roboto: baseline at 0.925 em of a line box of 1.171 em). With
    align="right", x is the right edge; with "center", the middle (then w is needed)."""
    sz, ls0, wt = ST[st]
    sz = size or sz
    ls = ls0 if ls is None else ls
    lh = lh or 1.171 * sz
    top = base - (lh - 1.171 * sz) / 2 - 0.925 * sz
    color = color or C["on"]
    if align == "right":
        pos = f"right:{1080 - x}px;"
    elif align == "center":
        pos = f"left:{x - (w or 0) / 2}px;"
    else:
        pos = f"left:{x}px;"
    wcss = f"width:{w}px;" if w else "white-space:nowrap;"
    body = s if raw else e(s)
    return (f'<div style="{pos}top:{top:.1f}px;{wcss}font-size:{sz}px;line-height:{lh:.2f}px;letter-spacing:{ls}px;'
            f'color:{color};font-weight:{weight or wt};text-align:{align};{extra}">{body}</div>')


def icon(cx, cy, name, size=63, color=None, fill=1, extra=""):
    """A Material Symbols icon centred on (cx, cy)."""
    color = color or C["on"]
    return (f'<span class="ms" style="left:{cx - size / 2:.1f}px;top:{cy - size / 2:.1f}px;font-size:{size}px;'
            f'width:{size}px;height:{size}px;color:{color};font-variation-settings:\'FILL\' {fill},\'wght\' 400,'
            f'\'GRAD\' 0,\'opsz\' 24;{extra}">{name}</span>')


def crop(x, y, w, h, src, sx=None, sy=None, extra=""):
    """Shows the region (sx, sy, w, h) of an image of 1080 × 2400 at (x, y); by default the same place."""
    sx = x if sx is None else sx
    sy = y if sy is None else sy
    return (f'<div style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;background:url({src}) {-sx}px {-sy}px/'
            f'1080px 2400px no-repeat;{extra}"></div>')


def img(src, x=0, y=0, w=1080, h=2400, extra=""):
    return f'<img src="{src}" style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;{extra}">'


def switch(x, y, on=True, dark=False):
    """Material 3 switch, 52 × 32 dp, top left at (x, y)."""
    w, h = 52 * DP, 32 * DP
    if on:
        track = D["teal"] if dark else C["teal"]
        thumb = "#0c3330" if dark else "#ffffff"
        return box(x, y, w, h, track, h / 2) + box(x + w - 28 * DP, y + 4 * DP, 24 * DP, 24 * DP, thumb, 12 * DP)
    edge = "#8b9497" if dark else "#727a7d"
    return (box(x, y, w, h, "#2a3a41" if dark else "#e3e7e8", h / 2, f"box-shadow:inset 0 0 0 {2 * DP}px {edge}") +
            box(x + 8 * DP, y + 8 * DP, 16 * DP, 16 * DP, edge, 8 * DP))


def hatch_css(color, gap=9 * DP, width=2.4 * DP, bg="transparent"):
    return f"background:repeating-linear-gradient(-45deg,{color} 0 {width}px,{bg} {width}px {gap}px)"


SCRIM = "rgba(0,0,0,.32)"

# ---------------------------------------------------------------- legend pills of the map (Q 9)
# The swatches are the colours each class gives a white map in the blend « Produit » (compose_captures.PAL): what the
# map shows where it is white, in both themes (the map stays light in the dark theme, only the chrome turns dark).
# « aucun »: the red hatching on its faint red ground; C draws nothing where there is a network (white swatch).
LEG_A = [("#BDD9FA", None), ("#D6EAFC", None), ("#EBF5FE", None), ("#FCEBEB", "#EA6161")]
LEG_B = [("#B3E0B5", None), ("#EDEFA0", None), ("#FFD39A", None), ("#F7A6A4", None)]
LEG_C = [("#FFFFFF", None), ("#FFFFFF", None), ("#FFFFFF", "#FC9D26"), ("#FCEBEB", "#EA6161")]
WORDS = ["bon", "moyen", "faible", "aucun"]
WORDS_ARCEP = ["très bonne", "bonne", "limitée", "aucune"]


def pill(y, line1_icon, icon_color, line1, items, dark=False, x=30, h=None):
    """A MapPill of two lines laid out by the browser (class flow): an icon and a title, then swatches and words (a
    word alone when its swatch is None). h: a fixed height (the pills of the route editor, capgeo.ROUTE_*)."""
    bg = D["box"] if dark else C["box"]
    on, onv = (D["on"], D["on_v"]) if dark else (C["on"], C["on_v"])
    sz, ls, wt = ST["box"]
    bm = ST["body_m"]
    l1 = (f'<div class="row" style="gap:14px;height:52px"><span class="ms" style="font-size:54px;width:54px;'
          f'color:{icon_color};font-variation-settings:\'FILL\' 1">{line1_icon}</span>'
          f'<span style="font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt};color:{on}">{e(line1)}</span></div>')
    l2 = "".join((f'<span class="sw" style="{st}"></span>' if st else '') +
                 f'<span style="font-size:{bm[0]}px;letter-spacing:{bm[1]}px;color:{onv};'
                 f'margin:0 22px 0 {12 if st else 4}px">{e(w)}</span>' for st, w in items)
    l2 = f'<div class="row" style="height:46px;margin-top:10px;margin-left:-4px">{l2}</div>'
    hh = f"height:{h}px;" if h else ""
    return (f'<div class="flow" style="left:{x}px;top:{y}px;{hh}background:{bg};border-radius:34px;'
            f'padding:20px 8px 22px 26px;box-shadow:0 1px 3px rgba(0,0,0,.2)">{l1}{l2}</div>')


def swatch_css(fill, hatch, dark=False):
    """A swatch of the legend: the colour of the class on a white map, the hatching at its size on the map (9 dp
    apart, 2.4 dp wide), a thin edge so that the palest ones show on the pill."""
    edge = "rgba(255,255,255,.30)" if dark else "rgba(0,0,0,.16)"
    st = hatch_css(hatch, bg=fill) if hatch else f"background:{fill}"
    return f"{st};box-shadow:inset 0 0 0 2px {edge}"


NET_TITLE = f"Réseau {OPN} · appels et SMS"


def legend_network(y, pal=LEG_A, title=NET_TITLE, dark=False, words=WORDS, h=None, text=None):
    """The legend pill under the boxes of the map: the white MapPill of the boxes; a tap opens the sheet of the
    layer. First line: what is drawn; second line: the four classes, or a text (« Pas encore calculé ici »)."""
    items = [(None, text)] if text else [(swatch_css(f, hh, dark), w) for (f, hh), w in zip(pal, words)]
    return pill(y, "cell_tower", D["teal"] if dark else C["teal"], title, items, dark, h=h)


def legend_quiet(y, month="décembre", dark=False, show_off=True, h=None):
    dots = ("background:radial-gradient(circle,#43a047 4.2px,transparent 5px) 2px 2px/16px 16px,"
            "rgba(67,160,71,.16);box-shadow:inset 0 0 0 4px #2e7d32")
    dash = "border:4px dashed #6b7478"
    rule = (hatch_css("rgba(142,36,170,.75)", gap=5.5 * DP, width=1.6 * DP, bg="rgba(142,36,170,.07)") +
            ";box-shadow:inset 0 0 0 4px #8e24aa")
    items = [(dots, "en vigueur")] + ([(dash, "autre saison")] if show_off else []) + [(rule, "règle")]
    return pill(y, "pets", "#2e7d32", f"Quiétude · {month}", items, dark, h=h)


# ---------------------------------------------------------------- the invented quiet zones and the lines
RING = ("circle", 540, 1200, 31)
_clip_ids = [0]


def svg(body):
    return f'<svg class="layer" viewBox="0 0 1080 2400" width="1080" height="2400">{body}</svg>'


def clip_def(path):
    _clip_ids[0] += 1
    cid = f"c{_clip_ids[0]}"
    return cid, f'<defs><clipPath id="{cid}"><path d="{path}" clip-rule="evenodd"/></clipPath></defs>'


def zones_svg(zones, show_off=True, off_as_active=False, dy=0, clip=None, avoided=(), only=None, hide=()):
    """The invented quiet zones (route.json): active (green dots, « À préserver » of the sketches), out of season
    (grey dashes), rules (violet hatching). Avoided: also a zone to avoid of the route editor (pale red #D32F2F at
    16 %, dashed red edge, no-entry sign at its centre: EditLayers)."""
    s = ['<defs>',
         '<pattern id="dots" width="21" height="21" patternUnits="userSpaceOnUse">'
         '<rect width="21" height="21" fill="rgba(67,160,71,.16)"/><circle cx="10.5" cy="10.5" r="4.2" fill="#43a047"/>'
         '</pattern>',
         '<pattern id="vio" width="23.6" height="23.6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">'
         '<rect width="23.6" height="23.6" fill="rgba(142,36,170,.07)"/>'
         '<rect x="0" y="0" width="6.3" height="23.6" fill="rgba(142,36,170,.75)"/></pattern></defs>']
    g = ""
    if clip:
        cid, d = clip_def(clip)
        s.append(d)
        g = f' clip-path="url(#{cid})"'
    s.append(f'<g{g}><g transform="translate(0,{dy})">')
    for z in zones:
        if (only and z["id"] not in only) or z["id"] in hide:
            continue
        pts = " ".join(f"{x},{y}" for x, y in z["px"])
        kind = "active" if (z["kind"] == "off" and off_as_active) else z["kind"]
        if kind == "active":
            s.append(f'<polygon points="{pts}" fill="url(#dots)" stroke="#2e7d32" stroke-width="5.3" '
                     f'stroke-linejoin="round"/>')
        elif kind == "off" and show_off:
            s.append(f'<polygon points="{pts}" fill="none" stroke="#5f686c" stroke-width="5.3" '
                     f'stroke-dasharray="16 12" stroke-linejoin="round"/>')
        elif kind == "rule":
            s.append(f'<polygon points="{pts}" fill="url(#vio)" stroke="#8e24aa" stroke-width="5.3" '
                     f'stroke-linejoin="round"/>')
        if z["id"] in avoided:
            cx = sum(p[0] for p in z["px"]) / len(z["px"])
            cy = sum(p[1] for p in z["px"]) / len(z["px"])
            s.append(f'<polygon points="{pts}" fill="rgba(211,47,47,.16)" stroke="#d32f2f" stroke-width="5.3" '
                     f'stroke-dasharray="13 10.5" stroke-linejoin="round"/>'
                     f'<circle cx="{cx}" cy="{cy}" r="21" fill="#fff"/><circle cx="{cx}" cy="{cy}" r="17" '
                     f'fill="#d32f2f"/><rect x="{cx - 10.3}" y="{cy - 3.3}" width="20.6" height="6.6" fill="#fff"/>')
    s.append('</g></g>')
    return svg("".join(s))


def line_svg(points, dy=0, color="#ff6f00", width=4 * DP, casing=False, clip=None, stops=False):
    """A line of the map: the route of the editor (#FF6F00, 4 dp: EditLayers) with its start « A » (#43A047) and end
    « B » (#E53935), 10 dp discs ringed with 2 dp of white; or the recording (red, white casing: TrackOverlay)."""
    pts = " ".join(f"{x},{y + dy}" for x, y in points)
    s = []
    g = ""
    if clip:
        cid, d = clip_def(clip)
        s.append(d)
        g = f' clip-path="url(#{cid})"'
    s.append(f"<g{g}>")
    if casing:
        s.append(f'<polyline points="{pts}" fill="none" stroke="#fff" stroke-opacity=".55" '
                 f'stroke-width="{width + 3 * DP}" stroke-linejoin="round" stroke-linecap="round"/>')
    s.append(f'<polyline points="{pts}" fill="none" stroke="{color}" stroke-width="{width}" stroke-linejoin="round" '
             f'stroke-linecap="round"/>')
    if stops:
        (x0, y0), (x1, y1) = points[0], points[-1]
        for (x, y), lab, col in (((x0, y0 + dy), "A", "#43a047"), ((x1, y1 + dy), "B", "#e53935")):
            s.append(f'<circle cx="{x}" cy="{y}" r="{10 * DP}" fill="{col}" stroke="#fff" stroke-width="{2 * DP}"/>'
                     f'<text x="{x}" y="{y + 10.5}" text-anchor="middle" font-family="Roboto" font-weight="700" '
                     f'font-size="30" fill="#fff">{lab}</text>')
    s.append("</g>")
    return svg("".join(s))


def fr(v, d=1):
    return f"{v:.{d}f}".replace(".", ",")


def km(m):
    return f"{m / 1000:.2f} km".replace(".", ",")
