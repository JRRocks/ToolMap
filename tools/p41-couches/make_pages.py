"""Builds docs/previews/p41-couches/index.html. Every screen is a real capture of the app (docs/previews/p41-captures,
emulator 1080 × 2400 px at 420 dpi, 1 dp = 2.625 px), retouched: what changes is drawn in HTML in the pixels of the
capture (texts in Roboto at the sizes of Material 3, icons of Material Symbols), what stays is the capture itself,
whole or in crops. A screen is shown at a third of its size (360 × 800 CSS px); render.js makes one PNG per figure.
Backgrounds with the computed network come from compose_captures.py, the figures (values at the point central,
antennas, weights) from its figures.json, the invented quiet zones and the example route from route_zones.py.

Usage: make_pages.py <figures.json> <route.json>
"""
import json, math, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from pages_core import *  # noqa: F401,F403,E402
from pages_core import CHROME, svg_clip_path  # noqa: E402
from capgeo import ROUTE_CHROME, ROUTE_PANEL_TOP, ROUTE_PILLS_BOTTOM, ROUTE_RING  # noqa: E402

OUT = os.path.join(REPO, "docs", "previews", "p41-couches", "index.html")
F = json.load(open(sys.argv[1]))
R = json.load(open(sys.argv[2]))
ZONES = R["zones"]
ZID = {z["id"]: z for z in ZONES}
CEN = F["centre"]
ANT = F["antennas"]
LT = CAPS + "rando-hiver-z14-sans-snowbase.jpg"

# Credits of what each figure shows (rapport § 2.8, licences read on 2026-12-09): the maps of the captures (taken on
# 2026-12-08, the date of their tiles: the update dates of the records of the Géoplateforme could not be read) and the
# data drawn on them.
SHOWN = "tuiles affichées le 08/12/2026"
OSM = "© contributeurs OpenStreetMap, données sous ODbL (openstreetmap.org/copyright)"
PENTES = "IGN Pentes © IGN (Licence Ouverte 2.0)"
PISTES = ("Pistes Layer : données © contributeurs OpenStreetMap (ODbL, openstreetmap.org/copyright) et "
          "www.opensnowmap.org (CC BY-SA)")
TRACES = "traces de ski de randonnée © Fondation Petzl (Licence Ouverte), outil Yéti de l'ENSG"
SNOWBASE = "SnowBase Map © www.opensnowmap.org (CC BY-SA)"
_RANDO = f"SCAN 25 Touristique © IGN – 2026 ; {PENTES} ; {PISTES} ; {TRACES}"
NET = "antennes de l'ANFR (fichier du 03/12/2026), relief Mapzen, AWS Open Data Terrain Tiles"
CR = dict(
    rando=f"Fond : « Rando Hiver » sans SnowBase Map ({_RANDO} ; {SHOWN}).",
    rando_full=f"Fond : « Rando Hiver » ({_RANDO} ; {SNOWBASE} ; {SHOWN}).",
    osm=f"Fond : OpenStreetMap {OSM}.",
    osm_ign=f"Fond : OpenStreetMap {OSM} ; {PENTES}, {SHOWN}.",
    net=f"Réseau calculé : {NET}.",
    net_thumb=f"Réseau calculé (vignette) : {NET}.",
    zones="Zones de quiétude inventées pour l'aperçu.",
    zones_track="Zones de quiétude et trace enregistrée inventées pour l'aperçu.",
    zone_sheet="Zone de quiétude et sa fiche (texte, structure, dates) inventées pour l'aperçu.",
    route="Zone de quiétude inventée ; itinéraire dessiné à la main sur les chemins de la carte (longueurs, dénivelés "
          "et temps calculés sur le relief).",
    arcep="Couverture : ARCEP, Mon Réseau Mobile (situation au 30/06/2026), polygones extraits par le projet "
          "tracesblanches ; relief Mapzen, AWS Open Data Terrain Tiles.",
    arcep_net="Couverture : ARCEP, Mon Réseau Mobile (situation au 30/06/2026), polygones extraits par le projet "
              "tracesblanches. Réseau calculé : antennes de l'ANFR (fichier du 03/12/2026). Relief : Mapzen, AWS Open "
              "Data Terrain Tiles.",
)


def credit(*keys):
    return " ".join(CR[k] for k in keys)

BANDS = []


def band(qs, title, text, note=None):
    """A band of the page, numbered in order; qs: the questions of questions.md it shows (« 2, 9 »)."""
    BANDS.append(dict(num=len(BANDS) + 1, qs=qs, title=title, text=text, note=note, figs=[]))


def fig(png, tags, caption, inner, dark=False, cr=None):
    """A proposed screen; cr: its credit line (CR)."""
    BANDS[-1]["figs"].append(dict(png=png, tags=tags, caption=caption, inner=inner, dark=dark, cr=cr))


def capfig(name, tags, caption, src=False, cr=None):
    """A capture shown as it is (the current state); src: name is a path from the page, not a capture's name."""
    BANDS[-1]["figs"].append(dict(png=None, cap=name, src=src, tags=tags, caption=caption, cr=cr))


def mfig(png, tags, src, legend, caption, cr=None):
    """A figure that is not a screen (a measured map): an image and its legend lines."""
    BANDS[-1]["figs"].append(dict(png=png, mimg=src, legend=legend, tags=tags, caption=caption, cr=cr))


NOW = ("cur", "Aujourd'hui")
NOW_D = ("cur", "Aujourd'hui · sombre")


def reco(label="Proposé · A"):
    return ("reco", label)


def alt(label):
    return ("alt", label)


# Clip of the map of « Rando Hiver » (boxes, ⇄ + −, bottom bar, centre ring), for the zones and lines in SVG.
CLIP_LT = svg_clip_path(CHROME["rando-hiver-z14"] + [RING])
CLIP_CH = svg_clip_path(CHROME["carte-position-eteinte"] + [RING])


# ================================================================ 03: the network on the map (Q 2, Q 9)
def figs_network_map():
    band("2, 9", "Les couleurs du réseau sur la carte",
         "Le réseau de <b>Free</b> (appels et SMS), <b>calculé pour de vrai</b> d'après les antennes de l'ANFR et le "
         "relief, dessiné sur la vraie carte « Rando Hiver » au zoom 14, au-dessus d'Argentière (SCAN 25 de l'IGN, IGN "
         "Pentes à 30 %, traces bleues, glaciers), dans le mode de fusion « Produit » : la carte est multipliée par la "
         "couleur de chaque classe, les noms et les traits restent foncés. La pastille de légende est sous les boîtes, "
         "là où l'application empile ses pastilles (Q 9) ; ses pastilles de couleur sont les couleurs que la carte "
         "prend là où elle est blanche.")
    capfig("rando-hiver-z14-sans-snowbase.jpg", [NOW],
           "La carte aujourd'hui : « Rando Hiver » au zoom 14 au-dessus d'Argentière (SnowBase masquée), fond des "
           "images A, B et C.", cr=credit("rando"))
    capfig("carte-position-eteinte.jpg", [NOW], "OpenStreetMap à Chamonix, GPS éteint (deux boîtes) : fond de l'image "
           "A sur OpenStreetMap.", cr=credit("osm"))
    capfig("carte-position-eteinte-sombre.jpg", [NOW_D], "La même carte en thème sombre : seuls les boîtes et les "
           "boutons changent, la carte reste claire.", cr=credit("osm"))
    sh = F["letour_shares"]
    fig("03-reseau-carte-A", [reco("A · recommandé")],
        f"<b>A</b> : des bleus, du plus foncé (bon) au plus clair (faible), et les hachures rouges du motif « Interdit » "
        f"des croquis là où rien ne passe : des traits, quand les pentes de l'IGN sont des plages unies (rapport "
        f"§ 12, D23). Les glaciers et les traces restent lisibles. Ici : bon {fr(sh['bon'])} %, moyen "
        f"{fr(sh['moyen'])} %, faible {fr(sh['faible'])} %, aucun {fr(sh['aucun'])} % de l'écran.",
        img(AS + f"letour-{OP}-A.jpg") + legend_network(330), cr=credit("rando", "net"))
    fig("03-reseau-carte-B", [alt("B")],
        "<b>B</b> : feu tricolore, en aplats. L'aplat vert se perd dans les forêts du SCAN 25, l'orange et le rouge "
        "dans les pentes de l'IGN : un aplat n'a ni bord ni motif pour se distinguer (les zones de quiétude, vertes "
        "elles aussi, ont un contour foncé et des points).",
        img(AS + f"letour-{OP}-B.jpg") + legend_network(330, LEG_B), cr=credit("rando", "net"))
    fig("03-reseau-carte-C", [alt("C")],
        "<b>C</b> : rien là où l'on capte ; hachures orange (faible) et rouges (aucun). Carte nette, mais rien ne dit "
        "où le signal est bon.",
        img(AS + f"letour-{OP}-C.jpg") + legend_network(330, LEG_C), cr=credit("rando", "net"))
    fig("03-reseau-carte-A-osm", [reco("A · OpenStreetMap")],
        "A sur la carte OpenStreetMap de Chamonix (carte-position-eteinte.jpg, GPS éteint : deux boîtes seulement). "
        "En ville, Free passe partout : tout est « bon », le bleu le plus pâle possible qui reste visible, pour que "
        "les noms gardent leur contraste (rapport § 12, D9).",
        img(AS + f"chamonix-{OP}-A.jpg") + legend_network(230), cr=credit("osm", "net"))
    fig("03-reseau-carte-A-osm-sombre", [reco("A · thème sombre")],
        "La même carte en thème sombre : boîtes et pastille sombres, + − sombres à signe turquoise ; la carte et donc "
        "les couleurs du réseau restent celles du thème clair, comme les pastilles de la légende.",
        img(AS + f"chamonix-{OP}-A-sombre.jpg") + legend_network(230, dark=True), dark=True, cr=credit("osm", "net"))
    fig("03-reseau-sans-legende", [alt("Q 9 · B")],
        "Q 9, <b>B</b> : sans pastille ; l'opérateur et la légende ne se lisent que dans la fiche du calque.",
        img(AS + f"letour-{OP}-A.jpg"), cr=credit("rando", "net"))


# ================================================================ 07: the quiet zones on the map (Q 4)
def map_credits(text, bar_top=2168):
    """The credits of the maps on screen (AttributionText, Credits.short): labelSmall on the panel colour at 75 %,
    6 dp corners and side padding, 1 dp above and below, 6 dp above the bar, at the left edge of the chrome (12 dp).
    The app shows them 4 s each time the maps change (« © OSM · IGN » in enregistrer-zone-cartes-depliees-clair.jpg)."""
    sz, ls, wt = ST["label_s"]
    top = bar_top - 6 * DP - 16 * DP - 2 * DP
    return (f'<div class="flow" style="left:{12 * DP}px;top:{top}px;height:{18 * DP}px;padding:{DP}px {6 * DP}px;'
            f'background:rgba(255,255,255,.75);border-radius:{6 * DP}px;font-weight:{wt};font-size:{sz}px;'
            f'line-height:{16 * DP}px;letter-spacing:{ls}px;color:{C["on"]}">{e(text)}</div>')


def figs_quiet_map():
    band("4", "Les zones de quiétude hors de leur période",
         "Zones <b>inventées</b> pour l'aperçu (Biodiv'Sports n'était pas joignable), sur la même carte « Rando Hiver ». "
         "En décembre : deux zones de tétras-lyre actives (vert à points, le motif « À préserver » des croquis, contour "
         "vert foncé), une zone d'aigle royal de février à juillet (hors période), une réserve naturelle (règle, "
         "hachures violettes).")
    capfig("rando-hiver-z14-sans-snowbase.jpg", [NOW], "La même carte aujourd'hui, sans zones.", cr=credit("rando"))
    fig("07-quietude-carte-A", [reco("A · recommandé")],
        "<b>A</b> : la zone hors période garde un contour gris pointillé, sans remplissage : on voit qu'elle existe pour "
        "une autre saison. Sur la forêt du SCAN 25, la zone active de gauche se lit par son contour et ses points. En "
        "bas à gauche, les crédits de la carte, que l'application montre 4 s à chaque changement de cartes : "
        "« Biodiv'Sports » s'y ajoute, après les cartes de « Rando Hiver ».",
        img(LT) + zones_svg(ZONES, clip=CLIP_LT) + legend_quiet(330) + map_credits("© IGN · OSM · PETZL · Biodiv'Sports"),
        cr=credit("rando", "zones"))
    fig("07-quietude-carte-B", [alt("B")],
        "<b>B</b> : cachée ; seulement ce qui compte ce mois-ci.",
        img(LT) + zones_svg(ZONES, show_off=False, clip=CLIP_LT) + legend_quiet(330, show_off=False),
        cr=credit("rando", "zones"))
    fig("07-quietude-carte-C", [alt("C")],
        "<b>C</b> : dessinée comme les actives ; sa fiche dit ses mois.",
        img(LT) + zones_svg(ZONES, off_as_active=True, clip=CLIP_LT) + legend_quiet(330, show_off=False),
        cr=credit("rando", "zones"))


# ================================================================ 04: the sheet of the network layer (Q 1, Q 3, Q 7, Q 14)
FICHE, FICHE_D, PLUS_D = (CAPS + n for n in ("fiche-ign-pentes.jpg", "fiche-calque-sombre.jpg",
                                               "fiche-calque-plus-sombre.jpg"))
COND = CAPS + "conditions-zoom-altitude-et-ou.jpg"
ROW = 150  # a row of a sheet with its divider (57 dp); 42 px more per line of subtitle
LIGHT = dict(bg="#ffffff", hdr="#163a4a", hsub="#cde3ee", on="#141b1e", onv="#4a5357", pill="#13857d", act="#163949",
             inact="#d3eeed", div="#e5eaec", seg="#d3eeed", on_seg="#0c534b", outline="#8f9a9e", menu="#ffffff",
             dark=False)
DARK = dict(bg="#11222a", hdr="#123642", hsub="#b9d1de", on="#e5f2f8", onv="#b3c4cc", pill="#73cdc8", act="#7fd5cf",
            inact="#0e4e4a", div="#23353d", seg="#1f4d4a", on_seg="#c9eeea", outline="#8b9497", menu="#1a2e38",
            dark=True)


def value_pill(right, top, text, th, h=66):
    """The outlined pill of a value with its pencil (« 30 % ✎ » of the opacity, « dès 12 ✎ » of the conditions)."""
    sz, ls, wt = ST["label_l"]
    return (f'<div class="flow" style="right:{1080 - right}px;top:{top}px;height:{h}px;border-radius:{h / 2}px;'
            f'box-shadow:inset 0 0 0 2.6px {th["pill"]};padding:0 21px 0 26.25px;justify-content:center">'
            f'<div class="row" style="gap:10.5px"><span style="font-size:{sz}px;letter-spacing:{ls}px;'
            f'font-weight:{wt};color:{th["pill"]}">{e(text)}</span><span class="ms" style="font-size:42px;'
            f'width:42px;color:{th["pill"]};font-variation-settings:\'FILL\' 1">edit</span></div></div>')


def slider(y, v, th):
    """The opacity slider of the sheet (track 16 dp, handle 4 × 44 dp, gaps of 6 dp); y: top of the opacity block."""
    hx = 80 + v * 919
    ty = y + 197
    s = ""
    if hx - 21 > 80:
        s += box(80, ty, hx - 21 - 80, 42, th["act"], "21px 5px 5px 21px")
    if hx + 21 < 999:
        s += box(hx + 21, ty, 999 - hx - 21, 42, th["inact"], "5px 21px 21px 5px")
        s += box(973.5, ty + 16, 10.5, 10.5, th["act"], "50%")
    return s + box(hx - 5.25, y + 161, 10.5, 113, th["act"], 5.25)


def row_height(sub):
    return ROW + 42 * (len(sub) - 1) if isinstance(sub, (list, tuple)) else ROW


def sheet_row(top, icon_name, title, sub, th, trailing="chevron_right", divider=True):
    """A row of the sheet of a layer (MenuRow): icon, bodyLarge title, bodySmall subtitle (a list: one line each, the
    last one the date of the data), chevron, inset divider."""
    h = row_height(sub)
    subs = list(sub) if isinstance(sub, (list, tuple)) else ([sub] if sub else [])
    s = box(32, top, 1015, h, th["bg"])
    s += icon(105, top + (h - 3) / 2, icon_name, 63, th["on"])
    s += T(202, top + 65, title, "row_title", th["on"])
    for k, line in enumerate(subs):
        s += T(202, top + 114 + 42 * k, line, "body_s", th["onv"])
    if trailing:
        s += icon(985, top + (h - 3) / 2, trailing, 63, th["onv"])
    if divider:
        s += box(74, top + h - 2, 965, 2.6, th["div"])
    return s


def layer_sheet(src, th, rows, title, subtitle, thumb, state_title, state_sub, opacity, cond_sub, order_sub,
                card=None):
    """The sheet of a layer, cut out of a capture of the sheet of « IGN Pentes » (src; the same layout in both themes):
    header, state, opacity and slider go up to make room for `rows` (inserted after the slider) and for an optional
    card under the state row; the four rows of the capture (Conditions, Couleurs, Ordre, Plus) stay in place, their
    subtitles rewritten. Returns the html and the top of the sheet."""
    ch = 0 if card is None else card(0)[1] + 21
    top = 836 - sum(row_height(r[2]) for r in rows) - ch
    s = box(32, top, 1015, 2135 - top, th["bg"], 42, "box-shadow:0 2px 10px rgba(0,0,0,.3)")
    s += crop(32, top, 1015, 149, src, 32, 836, "border-radius:42px 42px 0 0")
    s += box(170, top + 18, 760, 118, th["hdr"])
    s += T(193, top + 67, title, "hdr_title", "#ffffff") + T(193, top + 117, subtitle, "body_s", th["hsub"])
    st = top + 149
    s += crop(32, st, 1015, 233, src, 32, 985)
    s += box(66, st + 45, 163, 163, th["bg"])
    s += zones_thumb(73, st + 52, dark=th["dark"]) if thumb is None else img(thumb, 73, st + 52, 149, 149,
                                                                            "border-radius:21px")
    s += box(250, st + 70, 600, 130, th["bg"])
    s += T(258, st + 120, state_title, "title_m", th["on"]) + T(259, st + 167.5, state_sub, "body_s", th["onv"])
    y = st + 233
    if card is not None:
        s += box(32, y, 1015, ch, th["bg"]) + card(y + 10.5)[0]
        y += ch
    s += crop(32, y, 1015, 300, src, 32, 1218)
    s += box(800, y + 48, 240, 92, th["bg"]) + value_pill(1006, y + 59, f"{round(opacity * 100)} %", th)
    s += box(60, y + 150, 985, 140, th["bg"]) + slider(y, opacity, th)
    y += 300
    for r in rows:
        s += sheet_row(y, *r, th=th)
        y += row_height(r[2])
    # the rows of the capture, in place, and their subtitles
    s += crop(32, 1518, 1015, 617, src, 32, 1518, "border-radius:0 0 42px 42px")
    s += box(195, 1597, 760, 52, th["bg"]) + T(202, 1632, cond_sub, "body_s", th["onv"])
    s += box(195, 1897, 420, 52, th["bg"]) + T(202, 1932, order_sub, "body_s", th["onv"])
    return s, top


def boxes_over(base, shapes=None):
    """The boxes of the map cut out of `base` again, over what was drawn on the map (antennas)."""
    shapes = shapes or CHROME["rando-hiver-z14"][:3]
    return "".join(crop(x0, y0, x1 - x0, y1 - y0, base, x0, y0, f"border-radius:{r}px")
                   for _, x0, y0, x1, y1, r in shapes)


def antenna_marker(a, dy=0, op=OP):
    """An antenna on the map (from zoom 13): a disc of 20 dp ringed with white, teal when the chosen operator is on
    the support, grey otherwise, with the tower icon."""
    col = C["teal"] if op in a["ops"] else "#7d878b"
    x, y = a["x"], a["y"] + dy
    return (box(x - 29, y - 29, 58, 58, "#ffffff", "50%", "box-shadow:0 1px 3px rgba(0,0,0,.35)") +
            box(x - 24, y - 24, 48, 48, col, "50%") + icon(x, y, "cell_tower", 34, "#ffffff"))


def segmented(y, labels, sel, th, x=42, w=996):
    """A SegmentedButton row (40 dp): outline, the chosen segment in secondaryContainer, no check icon (as ET / OU)."""
    n = len(labels)
    sw = w / n
    s = ""
    for i, lab in enumerate(labels):
        rad = "52.5px 0 0 52.5px" if i == 0 else ("0 52.5px 52.5px 0" if i == n - 1 else "0")
        if i == sel:
            s += box(x + i * sw, y, sw, 105, th["seg"], rad)
        s += T(x + i * sw + sw / 2, y + 65, lab, "label_l", th["on_seg"] if i == sel else th["on"], w=sw,
               align="center")
        if i:
            s += box(x + i * sw - 1.3, y, 2.6, 105, th["outline"])
    return s + box(x, y, w, 105, "transparent", 52.5, f"box-shadow:inset 0 0 0 2.6px {th['outline']}")


def chip(x, y, icon_name, label, th, arrow=True):
    """An outlined chip of a choice (the « Randonnée ▾ » of the route panel): 32 dp, 8 dp corners."""
    sz, ls, wt = ST["label_l"]
    ic = (f'<span class="ms" style="font-size:47px;width:47px;color:{th["on"]};font-variation-settings:\'FILL\' 1">'
          f'{icon_name}</span>') if icon_name else ""
    ar = (f'<span class="ms" style="font-size:47px;width:47px;color:{th["on"]}">arrow_drop_down</span>'
          if arrow else "")
    return (f'<div class="flow" style="left:{x}px;top:{y}px;height:84px;border-radius:21px;justify-content:center;'
            f'box-shadow:inset 0 0 0 2.6px {th["outline"]};padding:0 10.5px 0 21px"><div class="row" style="gap:13px">'
            f'{ic}<span style="font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt};color:{th["on"]}">{e(label)}'
            f'</span>{ar}</div></div>')


def legend_row(x, y, items, th):
    bm = ST["body_m"]
    l2 = "".join(f'<span class="sw" style="{st}"></span><span style="font-size:{bm[0]}px;letter-spacing:{bm[1]}px;'
                 f'color:{th["onv"]};margin:0 30px 0 14px">{e(w)}</span>' for st, w in items)
    return f'<div class="flow" style="left:{x}px;top:{y}px"><div class="row" style="height:46px">{l2}</div></div>'


def switch_row(y, title, sub, on, th, h=147):
    s = T(43, y + 65, title, "row_title", th["on"])
    if sub:
        s += T(43, y + 114, sub, "body_s", th["onv"])
    return s + switch(880, y + (h - 84) / 2, on, th["dark"])


def label(y, text, th):
    """The label of a section of a panel (labelMedium, as « Zoom » and « Altitude »): its baseline at y + 42.5."""
    return T(43, y + 42.5, text, "label_m", th["onv"])


def panel_top(blocks):
    """Top of a bottom panel of these blocks (the bar of the app sits 237 px higher)."""
    return 2400 - (143 + 10.5 + sum(b(0)[1] for b in blocks) + 21)


def bottom_panel(base, title, subtitle, blocks, th=LIGHT, over="", tail=""):
    """A panel in the place of « Conditions d'affichage » (conditions-zoom-altitude-et-ou.jpg): full width at the
    bottom, its header in the colour of the bar, the bar of the app above it, ⇄ + − above the bar. blocks: functions
    f(y) -> (html, height), stacked from the top of the content. over: drawn on the map (under the bar); tail: drawn
    last (a menu)."""
    hs = [b(0)[1] for b in blocks]
    H = 143 + 10.5 + sum(hs) + 21
    top = 2400 - H
    bar = top - 237
    s = img(base) + over
    s += crop(0, bar, 1080, 200, COND, 0, 1404)
    sh = "box-shadow:0 1px 4px rgba(0,0,0,.3);"
    s += (crop(937, bar - 409, 105, 105, COND, 937, 995, "border-radius:31.5px;" + sh) +
          crop(932, bar - 274, 116, 116, COND, 932, 1130, "border-radius:50%;" + sh) +
          crop(932, bar - 136, 116, 116, COND, 932, 1268, "border-radius:50%;" + sh))
    s += box(0, top, 1080, H, th["bg"], "42px 42px 0 0", "box-shadow:0 -2px 10px rgba(0,0,0,.25)")
    s += crop(0, top, 1080, 143, COND, 0, 1641, "border-radius:42px 42px 0 0")
    s += box(20, top + 12, 900, 122, th["hdr"])
    s += T(44, top + 62.6, title, "hdr_title", "#ffffff") + T(43, top + 111.4, subtitle, "body_s", th["hsub"])
    y = top + 143 + 10.5
    for b, h in zip(blocks, hs):
        s += b(y)[0]
        y += h
    return s + tail, top


def net_blocks(mode, op_label="Free · votre carte SIM", antennas=True, card=None, th=LIGHT):
    """The content of « Réseau affiché »: mode, operator, use, antennas, legend, source."""
    words = WORDS if mode == 0 else WORDS_ARCEP
    items = [(swatch_css(f, h, th["dark"]), w) for (f, h), w in zip(LEG_A, words)]
    src = ("Calculé d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une estimation, pas une "
           "mesure." if mode == 0 else
           "Carte de l'ARCEP (Mon Réseau Mobile, 2e trimestre 2026), simulée par les opérateurs.")
    blocks = [
        lambda y: (label(y, "Mode", th) + segmented(y + 63, ["Calculé", "Carte ARCEP"], mode, th), 189),
        lambda y: (label(y, "Opérateur", th) + chip(42, y + 63, "sim_card", op_label, th), 168),
        lambda y: (label(y, "Usage", th) + segmented(y + 63, ["Appels et SMS", "Internet"], 0, th), 189),
        lambda y: (switch_row(y, "Antennes sur la carte", "À partir du zoom 13", antennas, th), 147),
        lambda y: (legend_row(42, y + 21, items, th), 88),
    ]
    if card is not None:
        blocks.append(lambda y: (card(y + 10.5)[0], card(0)[1] + 21))
    blocks.append(lambda y: (T(43, y + 52.5, src, "body_s", th["onv"], w=994, lh=42), 115.5))
    return blocks


def dropdown(x, y, items, th, w=640):
    """A DropdownMenu (pastille-coordonnees-menu.jpg): 8 dp of padding, items of 48 dp, icon then bodyLarge."""
    h = 21 + 126 * len(items) + 21
    s = box(x, y, w, h, th["menu"], 21, "box-shadow:0 3px 12px rgba(0,0,0,.3)")
    for k, (ic, text, sel) in enumerate(items):
        cy = y + 21 + 63 + 126 * k
        if ic:
            s += icon(x + 62, cy, ic, 63, th["on"])
        s += T(x + 129, cy + 14.3, text, "row_title", th["on"], weight=500 if sel else None)
    return s


def figs_layer_sheet():
    band("1, 3, 7, 14", "La fiche du calque « Réseau mobile »",
         "La fiche réelle d'un calque (ici « IGN Pentes », dans « Rando Hiver ») avec <b>une ligne de plus</b>, "
         "« Réseau affiché », qui ouvre un panneau comme « Conditions d'affichage ». État, opacité (pastille et crayon), "
         "conditions, couleurs, ordre et « Plus » sont ceux de toutes les fiches.")
    capfig("fiche-ign-pentes.jpg", [NOW], "La fiche d'un calque aujourd'hui, thème clair.", cr=credit("rando_full"))
    capfig("fiche-calque-sombre.jpg", [NOW_D], "La même en thème sombre (un autre calque, sans favori).",
           cr=credit("osm_ign"))
    capfig("fiche-calque-plus-sombre.jpg", [NOW_D], "« Plus » : Détails, Forcer la mise à jour, Ne plus afficher les "
           "autres, Ne plus afficher.", cr=credit("osm_ign"))
    capfig("conditions-zoom-altitude-et-ou.jpg", [NOW], "« Conditions d'affichage » : le panneau prend la place de la "
           "fiche, sous la barre du bas, qui remonte.", cr=credit("rando_full"))
    # the row of the network: what is shown, then the date of the data (spec § 3.3)
    net_row = ("cell_tower", "Réseau affiché", ["Calculé · Free · appels et SMS", "Antennes ANFR du 03/12/2026"])
    sheet, _ = layer_sheet(FICHE, LIGHT, [net_row], "Réseau mobile", "Rando Hiver · 1re carte sur 6",
                           AS + "vignette-reseau.png", "Actif au zoom 14", "Visible à tous les zooms", 1.0,
                           "Tous les zooms · toutes altitudes", "1re sur 6")
    fig("04-fiche-reseau-A", [reco("A · recommandé")],
        "<b>A</b> : un seul calque « Réseau mobile », ajouté en haut de « Rando Hiver ». Sa ligne « Réseau affiché » "
        "résume le mode, l'opérateur et l'usage, puis la date des données (« Antennes ANFR du 03/12/2026 ») ; le "
        "reste est la fiche de tout calque (opacité à 100 % : la palette est déjà pâle).",
        img(AS + f"fiche-{OP}-A.jpg") + legend_network(330) + sheet, cr=credit("rando_full", "net"))
    ref = AS + f"reference-{OP}-A.jpg"
    bar = panel_top(net_blocks(0)) - 237
    over = "".join(antenna_marker(a) for a in ANT if a["y"] < bar - 30) + boxes_over(ref) + legend_network(330)
    panel, top = bottom_panel(ref, "Réseau affiché", "Réseau mobile", net_blocks(0), over=over)
    fig("04-reseau-affiche", [reco("A · « Réseau affiché »")],
        "Le panneau, sur le modèle de « Conditions d'affichage » : mode <b>Calculé / Carte ARCEP</b> (Q 1, Q 14), "
        "opérateur (Q 3), usage, antennes (allumées ici : disque turquoise s'il porte Free, gris sinon), légende, "
        "source. La carte reste visible au-dessus.", panel, cr=credit("rando_full", "net"))
    tiles = F["arcep"]["screen_tiles_z12"]
    arcep_card = lambda y: alert_card(y, "download", "Pas de carte de l'ARCEP ici",
                                      ["Elle s'enregistre avec les zones hors ligne ;",
                                       f"pour cet écran : {tiles} tuiles, ≈ 0,2 Mo."], [("filled", "Télécharger")])
    panel, top = bottom_panel(CAPS + "rando-hiver-z14-reference.jpg", "Réseau affiché", "Réseau mobile",
                              net_blocks(1, antennas=False, card=arcep_card))
    fig("04-reseau-affiche-arcep", [reco("A · mode Carte ARCEP")],
        "Mode <b>Carte ARCEP</b> hors zone enregistrée : rien ne se télécharge tout seul (Q 7). « Télécharger » prend "
        "les tuiles de l'écran (carrés de 6,8 km au zoom 12, cases de 27 m) avec <b>les 10 couches</b> (4 opérateurs "
        "et « Tous les réseaux », chacun pour les appels et pour Internet) : 3,0 à 4,6 Ko par couche et par tuile, "
        "mesuré sur les classes du calcul (la carte de l'ARCEP, plus lisse, pèsera moins), soit ≈ 0,2 Mo pour 6 tuiles "
        "(rapport § 4.5). Avec ces tuiles, le dessin est celui du calcul (palette "
        "A), avec les mots de l'ARCEP (« très bonne » à « aucune »).", panel, cr=credit("rando_full"))
    items = [("check", "Free · votre carte SIM", True), (None, "Orange", False), (None, "SFR", False),
             (None, "Bouygues Telecom", False), (None, "Tous les réseaux", False)]
    blocks = net_blocks(0)
    hs = [b(0)[1] for b in blocks]
    H = 143 + 10.5 + sum(hs) + 21
    menu_y = 2400 - H + 143 + 10.5 + 189 + 63 - 10.5 - (42 + 126 * len(items))
    panel, top = bottom_panel(ref, "Réseau affiché", "Réseau mobile", blocks, over=over,
                              tail=dropdown(42, menu_y, items, LIGHT, 700))
    fig("04-reseau-operateur", [reco("A · opérateur")],
        "Q 3, <b>A</b> : l'opérateur de la carte SIM d'office (lu sans permission) ; les autres au choix ; « Tous les "
        "réseaux » : là où l'un d'eux passe, ce qui compte pour le 112. <b>B</b> : « Tous les réseaux » d'office. "
        "<b>C</b> : la question à l'ajout du calque.", panel, cr=credit("rando_full", "net"))
    calc_card = lambda y: alert_card(y, "cell_tower", "Réseau pas encore calculé ici",
                                     ["Altitudes de l'écran et de 30 km autour :",
                                      "≈ 5,0 Mo, effacées après le calcul."], [("filled", "Calculer ici")])
    sheet, _ = layer_sheet(FICHE, LIGHT, [net_row], "Réseau mobile", "Rando Hiver · 1re carte sur 6",
                           AS + "vignette-reseau.png", "Actif au zoom 14", "Visible à tous les zooms", 1.0,
                           "Tous les zooms · toutes altitudes", "1re sur 6", card=calc_card)
    fig("04-fiche-reseau-calculer-ici", [reco("A · Q 7")],
        "Q 7, <b>A</b> : hors des zones enregistrées, rien ne se calcule tout seul. La fiche le dit sous l'état, avec "
        "le poids réel pour cet écran (35 tuiles d'altitudes, 5,0 Mo) ; le point central dit la même chose (image "
        "05-point-central-pas-calcule). Dans une zone enregistrée, le calcul se fait au téléchargement de la zone.",
        img(FICHE) + sheet, cr=credit("rando_full", "net_thumb"))
    sheet, top = layer_sheet(FICHE_D, DARK, [net_row], "Réseau mobile", "1re carte sur 3",
                             AS + "vignette-reseau.png", "Actif au zoom 7", "Visible à tous les zooms", 1.0,
                             "Tous les zooms · toutes altitudes", "1re sur 3")
    menu = crop(461, 1420, 586, 548, PLUS_D, 461, 1420, "border-radius:10.5px;box-shadow:0 3px 12px rgba(0,0,0,.45)")
    fig("04-plus-donnees", [reco("A · « Plus »")],
        "« Plus » d'un calque de données : <b>le menu réel, inchangé</b>. « Détails » y dit les sources, leurs dates "
        "et leurs licences ; « Forcer la mise à jour » reprend les données (antennes, cartes de l'ARCEP, zones) et "
        "refait le calcul.", img(PLUS_D) + sheet + menu, dark=True, cr=credit("osm_ign", "net_thumb"))


# ================================================================ 05: at the point central (Q 10)
MPC = CAPS + "menu-point-central.jpg"


def centre_menu(net_text, extra):
    """The menu of the point central (menu-point-central.jpg, CenterQuickMenu), its bottom and its pointer above the
    centre ring as in the capture: the tonal block (coordinates « DD ▾ », relief) with [the line of the network at the
    point], the three rows, [a row of the network: « Réseau le plus proche » or « Calculer ici »], the divider and
    Copier / Partager / Ouvrir avec. What exists is cut out of the capture; it grows upwards. net_text: the line of
    the network (None: none); extra: (icon, title, subtitle) of the row of the network, or None."""
    up = (52.5 if net_text else 0) + (148 if extra else 0)
    top, blk = 232 - up, 250 - up
    s = box(120, top, 839, 1093 - top, "#fffeff", 42, "box-shadow:0 3px 14px rgba(0,0,0,.3)")
    s += svg('<polygon points="509,1090 573,1090 541,1113" fill="#fffeff"/>')
    s += box(141, blk, 797, 211 + (52.5 if net_text else 0), "#e2eced", 31.5)
    s += crop(172, blk + 50, 48, 48, MPC, 172, 300) + crop(790, blk + 45, 130, 66, MPC, 790, 295)
    s += T(240.75, blk + 90, "45.97860, 6.95670", "body_m", C["on"])
    s += crop(172, blk + 139, 48, 42, MPC, 172, 389)
    s += T(240.75, blk + 174, f"{CEN['elev']} m · relief", "body_m", C["on_v"])
    if net_text:
        s += icon(196, blk + 212.5, "cell_tower", 47, C["on_v"])
        s += T(240.75, blk + 226.5, net_text, "body_m", C["on_v"])
    rows = 461 - (148 if extra else 0)
    s += crop(120, rows, 839, 442, MPC, 120, 461)
    if extra:
        ic, title, sub = extra
        s += box(120, 755, 839, 148, "#fffeff")
        s += icon(193, 829, ic, 63, C["on"])
        s += T(291, 818, title, "row_title", C["on"])
        s += T(291, 866, sub, "body_s", C["on_v"])
    return s + crop(120, 903, 839, 190, MPC, 120, 903, "border-radius:0 0 42px 42px")


def figs_point_central():
    band("7, 10", "Au point central : le réseau ici, et le plus proche",
         "Le menu réel du point central (appui sur l'anneau du centre), ses formats et ses icônes ; ce qui est nouveau "
         "est dessiné à sa taille. Au centre de la vue « Rando Hiver », le calcul donne Free faible et « tous les "
         "réseaux » bon ; la case la plus proche où Free passe au moins « moyen » est à 137 m.")
    capfig("menu-point-central.jpg", [NOW], "Le menu aujourd'hui (L'Alpe d'Huez) : coordonnées « DD ▾ », relief, "
           "trois lignes, Copier / Partager / Ouvrir avec.", cr=credit("osm"))
    base = img(AS + f"letour-{OP}-A.jpg") + legend_network(330)
    n = CEN["nearest"]
    near = ("near_me", "Réseau le plus proche",
            f"Free moyen à {n['metres']} m, cap {n['bearing']}° NE, +{n['elev'] - CEN['elev']} m")
    net = "Free : faible · tous les réseaux : bon"
    fig("05-point-central-A", [reco("A · recommandé")],
        f"Q 10, <b>A</b> : une ligne dit le réseau <b>au point central</b> (l'opérateur choisi, puis tous les "
        f"réseaux) ; « Réseau le plus proche » cherche <b>à partir du point central</b> (le centre de l'écran, pas la "
        f"position GPS) la case la plus proche où l'opérateur passe au moins « moyen » : distance, cap, dénivelé. Un "
        f"appui en fait la cible du guidage existant.", base + centre_menu(net, near), cr=credit("rando", "net"))
    fig("05-point-central-B", [alt("Q 10 · B")], "Q 10, <b>B</b> : la ligne du réseau seule.",
        base + centre_menu(net, None), cr=credit("rando", "net"))
    calc = ("calculate", "Calculer ici", "≈ 5,0 Mo d'altitudes, effacées ensuite")
    fig("05-point-central-pas-calcule", [reco("A · Q 7, pas encore calculé")],
        "Q 7, <b>A</b> : le même endroit avant tout calcul (le calque est dans la pile, rien n'est dessiné). La "
        "pastille et la ligne du menu disent « pas encore calculé ici », avec les mots de la fiche du calque (image "
        "04-fiche-reseau-calculer-ici) ; « Calculer ici » télécharge les altitudes de l'écran et de 30 km autour "
        "(5,0 Mo), calcule, puis les efface. Ensuite le menu devient celui de l'image A.",
        img(LT) + legend_network(330, text="Pas encore calculé ici") +
        centre_menu("Réseau pas encore calculé ici", calc), cr=credit("rando"))


# ================================================================ 06, 08: the sheets of an antenna and of a zone
MIDI = CAPS + "waypoint-fiche-menu.jpg"  # the sheet of the waypoint « Aiguille du Midi » (5,21 km, cap 164° S)
WPT = CAPS + "fiche-waypoint.jpg"  # the sheet of a waypoint at L'Alpe d'Huez (112,0 km, cap 211° SW)
SHEET_BG = "#f8f9fb"  # the sheet of a waypoint, sampled on both captures
VEIL = "filter:brightness(.676)"  # the scrim of a modal sheet (measured: the map under it × 0.676)


def veiled(inner):
    """What is drawn on the map under a modal sheet: darkened as the map of the capture."""
    return f'<div style="left:0;top:0;width:1080px;height:2400px;{VEIL}">{inner}</div>'


def sheet_header(Ts, color, icon_name, title, sub):
    """The header of the sheet of a waypoint at the top Ts (offsets measured on both captures: handle +58, badge of
    103 px at +143, title baseline +188.5, subtitle +244.5, ⋮ at +166), its 28 dp corners and its handle."""
    s = box(0, Ts, 1080, 1770 - Ts, SHEET_BG, "73.5px 73.5px 0 0")
    s += crop(490, Ts + 52, 100, 22, MIDI, 490, 1441)
    s += box(42, Ts + 143, 103.5, 103.5, color, "50%") + icon(93.75, Ts + 194.75, icon_name, 63, "#ffffff")
    s += T(181, Ts + 188.5, title, "title_l", C["on"]) + T(180, Ts + 244.5, sub, "row_title", C["on_v"])
    return s + crop(985, Ts + 166, 45, 60, MIDI, 985, 1555)


def figs_antenna():
    band(None, "La fiche d'une antenne",
         "Un appui sur une antenne (à partir du zoom 13, « Antennes sur la carte » allumé) ouvre <b>la fiche d'un "
         "waypoint</b> (waypoint-fiche-menu.jpg) : distance et cap depuis la position, « Aller vers ce point », "
         "« Alerte de proximité » ; ce que dit l'ANFR prend la place de la description. Antenne réelle : le support "
         "1722557 de l'Aiguille du Midi (fichier de l'ANFR du 03/12/2026), à 5,11 km au cap 164° de la position de "
         "la capture (centre de Chamonix, 45.92370, 6.86940).")
    capfig("waypoint-fiche-menu.jpg", [NOW], "La fiche du waypoint « Aiguille du Midi » aujourd'hui, son ⋮ ouvert : "
           "le modèle de la fiche d'une antenne (5,21 km, cap 164° S).", cr=credit("osm"))
    a = next(x for x in F["midi_antennas"] if x["sup_id"] == "1722557")
    lines_l = ["Free : 4G, 5G", "Bouygues Telecom et SFR : 2G, 3G, 4G, 5G",
               "Hauteur 21 m · 3 secteurs : 200°, 240°, 340°"]
    lines_s = ("Free en service depuis le 31/05/2024, SFR depuis le 18/07/2017, Bouygues Telecom depuis le "
               "22/02/2000<br>Support ANFR n° 1722557 · fichier du 03/12/2026")
    # Bottom-anchored as in the captures: the distance block, the button and the tiles stay where they are; the
    # description of three lines of bodyLarge (63 px) and three of bodySmall (42 px) pushes the header up.
    Ts = 1834 - (319.5 + 63 * 2 + 52.5 + 42 * 2 + 118.5)
    over = img(AS + f"midi-fiche-{OP}-A.jpg") + veiled(antenna_marker(a) + legend_network(400))
    s = sheet_header(Ts, C["teal"], "cell_tower", "Antenne · Aiguille du Midi", f"{a['lat']:.5f}, {a['lon']:.5f}")
    y = Ts + 319.5
    for k, line in enumerate(lines_l):
        s += T(43, y + 63 * k, line, "row_title", C["on"] if k < 2 else C["on_v"])
    s += T(43, y + 63 * 2 + 52.5, lines_s, "body_s", C["on_v"], w=994, lh=42, raw=True)
    # « 5,21 km » becomes « 5,11 km »: the « 1 » of the capture (its digits are tabular, 41 px apart) in place of the 2
    s += box(99, 1772, 42, 76, SHEET_BG) + crop(102, 1772, 30, 76, MIDI, 143, 1772)
    # « Modifier » becomes « Créer un waypoint », in the style of « Alerte de proximité » (labelMedium, its colours)
    s += box(560, 2122, 476, 160, "#e2ecee")
    s += icon(798.5, 2174, "add_location_alt", 63, C["shell"])
    s += T(798.5, 2249.5, "Créer un waypoint", "label_m", "#16353c", w=476, align="center")
    fig("06-fiche-antenne", [reco("A · recommandé")],
        "La fiche d'un waypoint, avec un disque turquoise et l'icône de l'antenne. La description dit ce que publie "
        "l'ANFR : opérateurs et générations, <b>hauteur 21 m</b> (celle du support), secteurs, puis en petit les dates "
        "de mise en service, le numéro du support et la date du fichier, coupés à la largeur de la fiche. Distance et "
        "cap depuis la position, « Aller vers ce point » et « Alerte de proximité » restent ; « Modifier » devient "
        "<b>« Créer un waypoint »</b> (une antenne de l'ANFR ne se modifie pas).", over + s, cr=credit("osm", "net"))


def zones_thumb(x, y, size=149, dark=False):
    """The thumbnail of the quiet layer: the invented zones on the square the app lays under the thumbnail of a
    transparent layer (Traces_ski_yeti_api in cartes-disponibles-calques*.jpg: #E2ECEE light, #213742 dark)."""
    vb = "180 760 640 640"
    ground = "#213742" if dark else "#e2ecee"
    inner = zones_svg(ZONES).replace('<svg class="layer" viewBox="0 0 1080 2400" width="1080" height="2400">',
                                     f'<svg viewBox="{vb}" width="{size}" height="{size}">')
    return box(x, y, size, size, ground, 21, "overflow:hidden", inner=inner)


def month_bar(y, months, now=12, x=43, w=994):
    """Twelve months, those of the zone in the green of the active zones; the current one marked."""
    cw = w / 12
    s = ""
    for k, m in enumerate("JFMAMJJASOND"):
        on = (k + 1) in months
        rad = "21px 0 0 21px" if k == 0 else ("0 21px 21px 0" if k == 11 else "0")
        s += box(x + k * cw, y, cw - 2.6, 63, "#43a047" if on else "#e3e8e9", rad)
        s += T(x + k * cw + cw / 2 - 1.3, y + 43, m, "label_l", "#ffffff" if on else C["on_v"], w=cw, align="center")
        if k + 1 == now:
            s += box(x + k * cw, y + 71, cw - 2.6, 8, C["on"], 4)
    return s


def zone_sheet(menu=False):
    """The sheet of a zone, made of the sheet of a waypoint (fiche-waypoint.jpg: « Sans nom », 112,0 km, cap 211°
    SW): green badge, name, « Zone de quiétude · tétras-lyre », the distance and the cap of the capture to the nearest
    edge (111,5 km and 211°, recomputed: digits of the captures), then the period, the months, the practices, the text
    and the source in place of the button and the tiles. Bottom-anchored: the sheet grows upwards by what its content
    has more than the capture's. menu: its ⋮ open (« Page de la zone »)."""
    z = R["alpe_zone"]
    g = z["from_gps"]
    assert (fr(g["metres"] / 1000), round(g["bearing"])) == ("111,5", 211), g
    d = 1885.5  # baseline of « depuis votre position » in the capture
    base = dict(period=d + 84, months=d + 108, practices=d + 239, text=d + 296, source=d + 401)
    up = max(0, round(base["source"] + 42 + 10 - 2294))  # its last line ends where the tiles of the capture end
    Ts = 1453 - up
    s = sheet_header(Ts, "#2e7d32", "pets", z["name"], "Zone de quiétude · tétras-lyre")
    s += box(0, 1770 - up, 1080, 590 + up, SHEET_BG)
    s += crop(0, 1770 - up, 1080, 130, WPT, 0, 1770)
    s += box(123, 1772 - up, 42, 76, SHEET_BG) + crop(123, 1772 - up, 41, 76, WPT, 82, 1772)  # « 2 » -> « 1 »
    s += box(181, 1772 - up, 43, 76, SHEET_BG) + crop(183, 1772 - up, 40, 76, MIDI, 44, 1772)  # « 0 » -> « 5 »
    y = {k: v - up for k, v in base.items()}
    s += T(43, y["period"], "À préserver du 1er décembre au 30 juin", "title_m", C["on"])
    s += month_bar(y["months"], z["months"])
    s += T(43, y["practices"], "Ski de rando · Raquettes · Randonnée", "body_m", C["on"])
    s += T(43, y["text"], "Hivernage du tétras-lyre : restez sur les itinéraires balisés et à distance des lisières.",
           "body_m", C["on_v"], w=994, lh=52.5)
    s += T(43, y["source"], "Saisie par la LPO Auvergne-Rhône-Alpes, mise à jour le 02/10/2025<br>Données "
           "Biodiv'Sports du 08/12/2026", "body_s", C["on_v"], w=994, lh=42, raw=True)
    if menu:
        # the ⋮ menu of the capture (waypoint-fiche-menu.jpg): white, 12 dp corners, items of 48 dp, its bottom 65 px
        # above the centre of ⋮, its right edge at 1069
        bottom = Ts + 196 - 65
        w = 430
        s += box(1069 - w, bottom - 168, w, 168, "#ffffff", 31.5, "box-shadow:0 3px 12px rgba(0,0,0,.3)")
        s += T(1069 - w + 33, bottom - 168 + 21 + 63 + 14.3, "Page de la zone", "row_title", C["on"])
    return s, up


def figs_quiet_sheets():
    band("5, 12, 15", "La fiche du calque des zones de quiétude, et celle d'une zone",
         "Même fiche que tout calque, avec « Zones affichées » ; la fiche d'une zone est celle d'un waypoint "
         "(fiche-waypoint.jpg : waypoint de L'Alpe d'Huez à 112,0 km, cap 211°, de la position de la capture, "
         "retrouvée à 45.95787, 6.80499, à 6,3 km au nord-ouest du centre de Chamonix : rapport § 13, point 6). "
         "Zones <b>inventées</b>.")
    over = img(FICHE) + zones_svg(ZONES, clip=CLIP_LT) + legend_quiet(330)
    zrow = ("pets", "Zones affichées", ["Toutes les pratiques · décembre · alerte éteinte",
                                        "Données Biodiv'Sports du 08/12/2026"])
    sheet, _ = layer_sheet(FICHE, LIGHT, [zrow], "Zones de quiétude de la faune", "Rando Hiver · 1re carte sur 6",
                           None, "Actif au zoom 14", "Visible à tous les zooms", 1.0,
                           "Tous les zooms · toutes altitudes", "1re sur 6")
    fig("08-fiche-calque-quietude", [reco("A · recommandé")],
        "La fiche du calque : les mêmes lignes que toutes les fiches (état, opacité, conditions, couleurs, ordre, "
        "« Plus »), et « Zones affichées », avec la date des données (« Données Biodiv'Sports du 08/12/2026 »).",
        over + sheet, cr=credit("rando_full", "zones"))
    from_settings = "Vibration et son : Réglages ▸ Alertes"
    cks = ["Toutes", "Randonnée", "Ski de rando", "Raquettes", "Escalade", "Parapente"]

    def chips(y):
        """FilterChips laid out by the browser (32 dp, 8 dp corners, 8 dp apart); « Toutes » chosen, with its check."""
        sz, ls, wt = ST["label_l"]
        out = ""
        for k, c in enumerate(cks):
            on = k == 0
            st = (f"background:{LIGHT['seg']};color:{LIGHT['on_seg']};padding:0 31.5px 0 21px" if on else
                  f"box-shadow:inset 0 0 0 2.6px {LIGHT['outline']};color:{LIGHT['on']};padding:0 31.5px")
            ic = (f'<span class="ms" style="font-size:47px;width:47px;margin-right:10.5px;color:{LIGHT["on_seg"]}">'
                  f'check</span>') if on else ""
            out += (f'<span style="display:inline-flex;align-items:center;height:84px;border-radius:21px;{st};'
                    f'font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt};margin:0 21px 21px 0">{ic}{e(c)}</span>')
        return (f'<div class="flow" style="left:42px;top:{y}px;width:1000px;white-space:normal">'
                f'<div class="row" style="flex-wrap:wrap">{out}</div></div>')

    items = [(st, w) for st, w in [
        ("background:radial-gradient(circle,#43a047 4.2px,transparent 5px) 2px 2px/16px 16px,rgba(67,160,71,.16);"
         "box-shadow:inset 0 0 0 4px #2e7d32", "en vigueur"), ("border:4px dashed #6b7478", "autre saison"),
        (hatch_css("rgba(142,36,170,.75)", gap=5.5 * DP, width=1.6 * DP, bg="rgba(142,36,170,.07)") +
         ";box-shadow:inset 0 0 0 4px #8e24aa", "règle")]]
    blocks = [
        lambda y: (label(y, "Mois", LIGHT) + chip(42, y + 63, "calendar_month", "Décembre (ce mois-ci)", LIGHT), 168),
        lambda y: (label(y, "Pratiques", LIGHT) + chips(y + 63), 63 + 105 + 84 + 21),
        lambda y: (switch_row(y, "Alerte à l'entrée d'une zone", from_settings, False, LIGHT), 147),
        lambda y: (legend_row(42, y + 21, items, LIGHT), 88),
        lambda y: (T(43, y + 52.5, "Données Biodiv'Sports du 08/12/2026 (LPO Auvergne-Rhône-Alpes) et réserves de "
                     "l'INPN ; enregistrées avec les zones hors ligne.", "body_s", LIGHT["onv"], w=994, lh=42), 157.5),
    ]
    ref = CAPS + "rando-hiver-z14-reference.jpg"
    bar = panel_top(blocks) - 237
    over2 = zones_svg(ZONES, clip=svg_clip_path(CHROME["rando-hiver-z14"][:3] + [("rect", 0, bar, 1080, 2400, 0)])) + \
        legend_quiet(330)
    panel, top = bottom_panel(ref, "Zones affichées", "Zones de quiétude de la faune", blocks, over=over2)
    fig("08-zones-affichees", [reco("A · « Zones affichées »")],
        "Le panneau « Zones affichées » : le <b>mois</b> (Q 5 : ce mois-ci d'office, un autre pour préparer une "
        "sortie), les <b>pratiques</b> (« Toutes » d'office), l'<b>alerte</b> à l'entrée d'une zone (Q 12, éteinte "
        "d'office ; vibration et son suivent Réglages ▸ Alertes), la légende, la source et sa date.", panel,
        cr=credit("rando_full", "zones"))
    z = R["alpe_zone"]
    capfig("fiche-waypoint.jpg", [NOW], "La fiche d'un waypoint aujourd'hui (L'Alpe d'Huez, position à 112,0 km) : "
           "le modèle de la fiche d'une zone.", cr=credit("osm"))
    sheet, up = zone_sheet()
    over = img(WPT) + veiled(zones_svg([z]) + legend_quiet(400))
    fig("08-fiche-zone", [reco("A · recommandé")],
        "Un appui sur une zone : la fiche d'un waypoint, distance et cap <b>jusqu'au bord le plus proche</b> (111,5 km, "
        "211° : la position de la capture est loin) ; quand la position est <b>dans</b> la zone, la fiche dit « Vous "
        "êtes dans cette zone » à leur place. Puis la période, <b>en vert comme la zone sur la carte</b> (décembre "
        "marqué), les pratiques concernées, le texte de Biodiv'Sports, la structure qui a saisi la zone et la date des "
        "données (Q 15). Ni « Aller vers ce point » ni tuiles : une zone à préserver ne se rejoint pas ; la fiche "
        f"monte de {up} px pour tout montrer.", over + sheet, cr=credit("osm", "zone_sheet"))
    sheet, _ = zone_sheet(menu=True)
    fig("08-fiche-zone-menu", [reco("A · ⋮ de la zone")],
        "Son ⋮, ouvert vers le haut comme celui d'un waypoint : « <b>Page de la zone</b> » ouvre la page de la zone sur "
        "le site de Biodiv'Sports (en ligne). C'est le lien du message proposé à Biodiv'Sports (rapport § 2.4).",
        over + sheet, cr=credit("osm", "zone_sheet"))


# ================================================================ 12: alert when entering a zone (Q 12)
def rec_pill(text_):
    """The recording pill at the top right (alerte-bandeau.jpg): teal, red dot ringed with white, white text."""
    sz, ls, wt = ST["title_s"]
    return (f'<div class="flow" style="right:34px;top:33px;height:81px;background:#14918d;border-radius:40px;'
            f'padding:0 34px 0 30px;justify-content:center"><div class="row" style="gap:20px">'
            f'<span style="width:30px;height:30px;border-radius:15px;background:#e53935;box-shadow:0 0 0 4px #fff">'
            f'</span><span style="font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt};color:#fff">{e(text_)}</span>'
            f'</div></div>')


def banner(y, title, body, button="Compris", lines=2, urgent=False):
    """FollowHud: secondaryContainer, 12 dp × 6 dp of padding, titleSmall then bodySmall, « Compris » TextButton."""
    h = 15.75 + 52.5 + 42 * lines + 15.75
    h = max(h, 157.5)
    bg = "#f9dedc" if urgent else C["sec_c"]
    s = box(32, y, 1014, h, bg, 34)
    s += T(64, y + 52, title, "title_s", C["on"])
    s += T(64, y + 97, body, "body_s", C["on"], w=720, lh=42)
    s += T(980, y + h / 2 + 13, button, "label_l", C["shell"], align="right")
    return s, h


def figs_alert():
    band("12", "Alerte à l'entrée d'une zone de quiétude active",
         "Option de la fiche du calque, éteinte d'office. Pendant l'enregistrement ou le suivi d'une trace, l'entrée "
         "dans une zone active donne <b>le bandeau des alertes existant</b> (celui de l'arrivée en fin de trace, "
         "alerte-bandeau.jpg), sous les boîtes, avec « Compris » ; vibration et son suivent Réglages ▸ Alertes.")
    capfig("alerte-bandeau.jpg", [NOW], "Le bandeau d'alerte réel (« Arrivée », « Compris ») sous les boîtes, au-dessus "
           "du suivi de trace.", cr=credit("osm"))
    capfig("reglages-alertes.jpg", [NOW], "Réglages ▸ Alertes : proximité, écart de trace, <b>Vibration</b> et <b>Son</b>, "
           "communs à toutes les alertes.")
    tr = R["track"]
    q1 = ZID["q1"]
    months = "jusqu'au 30 juin"
    b, h = banner(330, "Zone de quiétude", f"Vous entrez dans « {q1['name']} », à préserver {months}.")
    inner = (img(LT) + zones_svg(ZONES, clip=CLIP_LT) +
             line_svg(tr["px"], color="#e53935", casing=True, clip=CLIP_LT) +
             rec_pill(f"58 min · {km(tr['length_m'])}") + b + legend_quiet(330 + h + 12))
    fig("12-alerte-entree", [reco("A · recommandé")],
        "Enregistrement en cours (pastille en haut à droite, trace rouge) : en entrant dans la zone de tétras-lyre, le "
        "bandeau des alertes dit laquelle et jusqu'à quand ; la carte suit la position (centre). <b>B</b> : pas "
        "d'alerte.", inner, cr=credit("rando", "zones_track"))


# ================================================================ 09: preparing a route (Q 6)
PANEL_L, PANEL_R, PANEL_BOTTOM = 32, 1048, 2136  # the panel of the route editor in itineraire-vide.jpg
PRIMARY = "#163a4a"
TILE_BG, ON_TILE, ON_SEC = "#e1ebee", "#16353c", "#0b4f48"
OUTLINE = "#727a7d"
AMBER = dict(bg="#fdf0d5", text="#5c4100", button="#7a5600")  # the alert cards of the share page (ShareAlertCards)
# RouteIcons.Undo and RouteIcons.Redo (app/src/main/kotlin/fr/toolmap/draw/RouteIcons.kt), viewport 24 × 24
UNDO = ("M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 5.12-1.88 3.54 0 6.55 2.31 7.6 "
        "5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z")
REDO = ("M18.4 10.6C16.55 8.99 14.15 8 11.5 8c-4.65 0-8.58 3.03-9.96 7.22L3.9 16c1.05-3.19 4.05-5.5 7.6-5.5 1.95 0 "
        "3.73.72 5.12 1.88L13 16h9V7l-3.6 3.6z")


def route_icon(x, y, path, color):
    """A RouteIcons vector of 24 dp (63 px) with its top left at (x, y)."""
    return (f'<svg style="left:{x}px;top:{y}px" width="63" height="63" viewBox="0 0 24 24">'
            f'<path d="{path}" fill="{color}"/></svg>')


def stats_card(line1, line2):
    """RouteStatsCard: the MapPill of the route in place of the boxes, the length in bold, then climb, descent and
    time; under it, the number of stops and of zones avoided (bodySmall)."""
    s = box(31.5, 31.5, 1017, 136.5, "rgba(254,254,254,.94)", 31.5, "box-shadow:0 1px 4px rgba(0,0,0,.25)")
    s += T(63, 91.2, line1, "body_m", raw=True)
    s += T(63, 136.7, line2, "body_s", C["on_v"])
    return s


def tile(i, top, icon_name, label, kind="normal", enabled=True, lines=1):
    """An ActionTile of the route panel (TILE = 76 dp, 81 dp with a name on two lines): icon over a labelMedium."""
    w = (952 - 63) / 4
    x = 63.5 + i * (w + 21)
    h = 199.5 if lines == 1 else 212.6
    bg, fg = {"normal": (TILE_BG, ON_TILE), "lit": (C["sec_c"], ON_SEC), "danger": ("#f9dedc", "#b3261e")}[kind]
    off = 14.4 if lines == 1 else 0
    op = "" if enabled else "opacity:.38;"
    inner = icon(w / 2, off + 57.75, icon_name, 63, fg)
    for k, part in enumerate(label.split("\n")):
        inner += T(w / 2, off + 134.1 + 42 * k, part, "label_m", fg, w=w - 21, align="center")
    return box(x, top, w, h, bg, 31.5, op, inner=inner)


def alert_card(y, icon_name, title, lines, buttons):
    """The amber card of the share page (ShareAlertCards), in the panel: icon, title, lines, then the buttons."""
    n = len(lines)
    hb = 15.75 + 105 if buttons else 0
    h = 31.5 + 52.5 + 10.5 + 42 * n + hb + 31.5
    s = box(63.5, y, 952, h, AMBER["bg"], 31.5)
    s += icon(126.5, y + 63, icon_name, 63, AMBER["text"])
    s += T(189.5, y + 70.2, title, "title_s", AMBER["text"])
    for k, line in enumerate(lines):
        s += T(189.5, y + 126.2 + 42 * k, line, "body_s", AMBER["text"])
    if buttons:
        yb = y + 94.5 + 42 * n + 15.75
        sz, ls, wt = ST["label_l"]
        row = ""
        for kind, lab in buttons:
            fill = f"background:{AMBER['button']};color:#fff;padding:0 63px" if kind == "filled" else \
                f"color:{AMBER['button']};padding:0 31.5px"
            row += (f'<span style="display:inline-flex;align-items:center;height:105px;border-radius:52.5px;{fill};'
                    f'font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt}">{e(lab)}</span>')
        s += f'<div class="flow" style="left:189.5px;top:{yb}px"><div class="row" style="gap:21px">{row}</div></div>'
    return s, h


def route_panel_height(card_lines=None):
    h = 147 + 21 + 126 + 115.5 + 233.6 + 136.5 + 21
    if card_lines is not None:
        h += 10.5 + 31.5 + 52.5 + 10.5 + 42 * card_lines + 15.75 + 105 + 31.5 + 10.5
    return h


def route_panel(card=None, tiles=None, save=True):
    """The panel « Itinéraire » while the route follows the ways (RoutedPanel), at the place of capgeo.ROUTE_CHROME:
    title without subtitle (the figures are at the top of the map), « Suivre les chemins (BRouter) » and the profile
    chip, [the proposed card], « Étape | Point d'intérêt », the four tiles, then undo and redo (RouteIcons, placed as
    in itineraire-vide.jpg), « Outils ▾ » and « Enregistrer ». Its shadow is the capture's, moved with it
    (compose_captures.py)."""
    H = route_panel_height(None if card is None else len(card[2]))
    y0 = PANEL_BOTTOM - H
    assert abs(y0 - ROUTE_PANEL_TOP) < 1.5, y0
    y0 = ROUTE_PANEL_TOP
    s = box(PANEL_L, y0, PANEL_R - PANEL_L, PANEL_BOTTOM - y0, "#ffffff", 42)
    s += box(PANEL_L, y0, PANEL_R - PANEL_L, 147, C["shell"], "42px 42px 0 0")
    s += T(74, y0 + 89.5, "Itinéraire", "hdr_title", "#fff")
    s += icon(973.5, y0 + 73.5, "close", 63, "#fff")
    y = y0 + 168
    # « Suivre les chemins (BRouter) », two lines beside the chip « Randonnée ▾ »
    s += switch(63.5, y + 21, on=True)
    s += T(215.75, y + 49.2, "Suivre les chemins", "body_m") + T(215.75, y + 101.7, "(BRouter)", "body_m")
    s += box(696.9, y + 21, 334.4, 84, "transparent", 21, f"box-shadow:inset 0 0 0 2.6px {OUTLINE}")
    s += icon(741.5, y + 63, "hiking", 47.25, C["on"]) + T(775.6, y + 75.5, "Randonnée", "label_l")
    s += icon(997, y + 63, "arrow_drop_down", 47.25, C["on"])
    y += 126
    if card is not None:
        c, h = alert_card(y + 10.5, *card)
        s += c
        y += h + 21
    # « Étape | Point d'intérêt »
    yb = y + 5.25
    s += box(63.5, yb, 476, 105, C["sec_c"], "52.5px 0 0 52.5px")
    s += box(63.5, yb, 952, 105, "transparent", 52.5, f"box-shadow:inset 0 0 0 2.6px {OUTLINE}")
    s += box(538.2, yb, 2.6, 105, OUTLINE)
    s += icon(243.9, yb + 52.5, "add_location_alt", 47.25, ON_SEC) + T(288.5, yb + 65, "Étape", "label_l", ON_SEC)
    s += icon(650, yb + 52.5, "push_pin", 47.25, C["on"]) + T(694.6, yb + 65, "Point d'intérêt", "label_l")
    y += 115.5
    tiles = tiles or [("add_location_alt", "Ajouter ici", "lit", True, 1), ("open_with", "Déplacer ici", "normal", False, 1),
                      ("delete", "Supprimer\nl'étape", "normal", False, 2),
                      ("format_list_numbered", "Étapes (2)", "normal", True, 1)]
    for i, t in enumerate(tiles):
        s += tile(i, y + 10.5, *t)
    # undo (something to undo), redo (nothing), « Outils ▾ », « Enregistrer »: the bottom row of the capture
    y = PANEL_BOTTOM - 21 - 136.5
    s += route_icon(74.75, 2021.6, UNDO, "#2b3437") + route_icon(201, 2021.6, REDO, "#a3a8aa")
    s += T(326, y + 85.5, "Outils", "label_l", PRIMARY) + icon(446.6, y + 73.5, "arrow_drop_down", 47.25, PRIMARY)
    if save:
        s += box(706.7, y + 21.5, 308.8, 104, PRIMARY, 52) + T(769.7, y + 85.5, "Enregistrer", "label_l", "#fff")
    return s, y0


def p30_capture(index, name):
    """An emulator capture embedded in an earlier preview page (P30, route editor with BRouter installed), written to
    assets/ as its original bytes: the 20th image of p30-itineraires-emulateur.html is « Zone à éviter » (P30.4)."""
    import base64
    import re
    page = open(os.path.join(REPO, "docs", "previews", "p30-itineraires-emulateur.html"), encoding="utf-8").read()
    data = re.findall(r'data:image/(?:png|jpe?g|webp);base64,([A-Za-z0-9+/=]+)', page)[index]
    with open(os.path.join(REPO, "docs", "previews", "p41-couches", "assets", name), "wb") as f:
        f.write(base64.b64decode(data))
    return AS + name


def figs_route():
    band("6", "En préparant un itinéraire",
         "Le panneau « Itinéraire » réel quand BRouter suit les chemins (profil « Randonnée », deux étapes A et B), sur "
         "la carte OpenStreetMap de Chamonix de itineraire-vide.jpg, avec le réseau (calque A) et une zone de quiétude "
         "<b>inventée</b> de chamois au bord du Chemin de la Pierre à Ruskin. Les chiffres de l'itinéraire remplacent "
         "les boîtes en haut, comme aujourd'hui ; les deux pastilles de légende se rangent dessous (Q 9). Le panneau "
         "a un encart : il monte, et le viseur reste à mi-chemin entre les pastilles et le panneau, là où il est dans "
         "la capture (rapport § 12). Longueurs, dénivelés et temps calculés sur le relief, au mètre comme "
         "l'application (BRouter n'est pas sur l'émulateur).")
    capfig("itineraire-vide.jpg", [NOW],
           "Le panneau tel qu'il est sur l'émulateur, sans BRouter : « Suivre les chemins (BRouter) » grisé, "
           "« Installer ». Le viseur est au milieu de la carte laissée libre.", cr=credit("osm"))
    capfig(p30_capture(19, "actuel-zone-a-eviter.jpg"), [("cur", "P30 · 0.4.12x")],
           "<b>Capture de P30 (0.4.12x)</b>, émulateur, 360 × 800 : avec BRouter, Outils ▸ <b>Éviter une zone</b> "
           "pose un cercle « Zone à éviter » ; le viseur dedans donne « Retirer la zone », la poignée de taille et "
           "son bord plein ; « 1 zone évitée » en haut. Les distances s'y écrivaient avec un point (« 1.94 km ») ; une "
           "capture actuelle avec BRouter viendra de la session principale.", src=True, cr=credit("osm"))
    r, d = R["ch_route"], R["ch_detour"]
    c1 = R["ch_zones"][0]
    line_r = f"<b>{r['length_m']} m</b> · ↑ {r['up_m']} m · ↓ {r['down_m']} m · {r['duration']}"
    line_d = f"<b>{d['length_m']} m</b> · ↑ {d['up_m']} m · ↓ {d['down_m']} m · {d['duration']}"
    extra_m = d["length_m"] - r["length_m"]
    extra_min = d["minutes"] - r["minutes"]
    crossed = r["crossed_m"]["c1"]
    traverse = ["Chamois, à préserver jusqu'au 31 mars (" + f"{crossed} m)."]
    detour = [f"Chamois : détour de {extra_m} m, {extra_min} min de plus."]
    clip = svg_clip_path(ROUTE_CHROME + [("circle", *ROUTE_RING, 31)])
    variants = [
        ("09-itineraire-A", [reco("A · recommandé")], r, line_r, "2 étapes",
         ("pets", "Traverse 1 zone de quiétude active", traverse, [("filled", "Éviter"), ("text", "Voir")]), (),
         f"<b>A</b> : l'itinéraire traverse la zone de chamois sur {crossed} m. Sous « Suivre les chemins », "
         f"l'encart sable des alertes de la page Partage le dit, avec <b>Éviter</b> et <b>Voir</b> (cadre la carte "
         f"sur la zone). Le calque n'a pas besoin d'être visible."),
        ("09-itineraire-A-evite", [reco("A · après « Éviter »")], d, line_d, "2 étapes · 1 zone évitée",
         ("pets", "Évite 1 zone de quiétude", detour, [("filled", "Voir")]), ("c1",),
         f"A, après « Éviter » : la zone devient une <b>zone à éviter de l'itinéraire</b>, la même que celle "
         f"d'Outils ▸ Éviter une zone (rouge pâle, bord pointillé, sens interdit), à son contour, sans poignée de "
         f"taille. BRouter passe par la piste à l'est : {d['length_m']} m, {d['duration']}. Le viseur est hors de la "
         f"zone : la rangée BRouter reste ; viseur dedans, la zone prend un bord plein et la tuile « Retirer la "
         f"zone » remplace « Ajouter ici », sans la consigne de la poignée (spec § 5.4)."),
        ("09-itineraire-B", [alt("B")], r, line_r, "2 étapes",
         ("pets", "Traverse 1 zone de quiétude active", traverse, [("filled", "Voir")]), (),
         "<b>B</b> : l'encart informe seulement (« Voir ») ; pour contourner, Outils ▸ Éviter une zone, à la main."),
        ("09-itineraire-C", [alt("C")], d, line_d, "2 étapes",
         ("pets", "Contourne 1 zone de quiétude active", detour, [("filled", "Voir")]), (),
         "<b>C</b> : BRouter contourne d'office les zones actives (la zone reste dessinée en vert, ce n'est pas une "
         "zone à éviter de l'éditeur) ; l'encart dit seulement le détour et le temps en plus."),
    ]
    for name, tags, way, line1, line2, card, avoided, caption in variants:
        inner = (img(AS + f"itineraire-{OP}-A.jpg") + zones_svg([c1], clip=clip, avoided=avoided) +
                 line_svg(way["px"], stops=True, clip=clip) + stats_card(line1, line2) +
                 legend_network(189, h=151) + legend_quiet(361, h=151))
        panel, _ = route_panel(card)
        fig(name, tags, caption, inner + panel, cr=credit("osm", "net", "route"))


# ================================================================ 11: a silent member where no network reaches (Q 11)
SHARE = CAPS + "partage-groupe-serveur-injoignable.jpg"
PAGE_BG, CARD = "#f1f5f6", "#ffffff"  # sampled on the capture
CARD_W = 1016  # the cards span x 32 to 1048


def peer_icon(cx, cy, state, d=57.75):
    """PeerStatusIcon: a disc (green tick: online; amber « ! »: sync lost; grey dash: offline)."""
    col = {"online": "#2e7d32", "lost": "#e08a00", "offline": "#757575"}[state]
    w = d * 0.11
    x0, y0 = cx - d / 2, cy - d / 2
    if state == "online":
        glyph = (f'<polyline points="{x0 + d * .28},{y0 + d * .52} {x0 + d * .44},{y0 + d * .68} {x0 + d * .73},'
                 f'{y0 + d * .34}" fill="none" stroke="#fff" stroke-width="{w}" stroke-linecap="round" '
                 f'stroke-linejoin="round"/>')
    elif state == "lost":
        glyph = (f'<line x1="{cx}" y1="{y0 + d * .24}" x2="{cx}" y2="{y0 + d * .56}" stroke="#fff" stroke-width="{w}" '
                 f'stroke-linecap="round"/><circle cx="{cx}" cy="{y0 + d * .74}" r="{w * .62}" fill="#fff"/>')
    else:
        glyph = (f'<line x1="{x0 + d * .28}" y1="{cy}" x2="{x0 + d * .72}" y2="{cy}" stroke="#fff" stroke-width="{w}" '
                 f'stroke-linecap="round"/>')
    return svg(f'<circle cx="{cx}" cy="{cy}" r="{d / 2}" fill="{col}"/>{glyph}')


def member_badge(cx, cy, name, color, d=105):
    """MemberBadge: the member's colour as a ring (8 % of the size) on a white backdrop, the initials in bold."""
    ring = d * 0.08
    s = box(cx - d / 2, cy - d / 2, d, d, "#fff", "50%", f"box-shadow:inset 0 0 0 {ring}px {color}")
    s += T(cx, cy + 12.5, name[:2].upper(), "label_l", color, w=d, align="center", weight=700)
    return s


def member_line(top, name, color, status, state, flag=None):
    """MemberLine: badge (40 dp), name (bodyLarge), state · age (bodySmall), [the proposed line], state icon, map."""
    lines = 2 + (1 if flag else 0)
    h = max(168, 63 + 42 * (lines - 1) + 31.5)
    t = top + (h - (63 + 42 * (lines - 1))) / 2
    cy = top + h / 2
    s = member_badge(126.5, cy, name, color)
    s += T(215.75, t + 45.75, name, "row_title")
    s += T(215.75, t + 63 + 31.7, status, "body_s", C["on_v"])
    if flag:
        s += icon(232, t + 105 + 21, "signal_cellular_nodata", 36.75, "#8f2b24")
        s += T(258, t + 105 + 31.7, flag, "body_s", "#8f2b24")
    s += peer_icon(860.6, cy, state) + icon(973.5, cy, "map", 63, C["on_v"])
    return s, h


def figs_member():
    band("11", "Un membre du groupe silencieux là où aucun réseau ne passe",
         "La page réelle Position ▸ <b>Partage de position</b>, avec trois membres <b>inventés</b> et le serveur "
         "joignable (sur la capture il était injoignable : chacun y serait alors « Synchronisation perdue »). Les "
         "mots d'état sont ceux de l'application : « En ligne », « Synchronisation perdue » (silence de moins de 10 min), "
         "« Hors ligne » (plus long).")
    capfig("partage-groupe-serveur-injoignable.jpg", [NOW],
           "La page aujourd'hui, seul dans le groupe, serveur injoignable : « Serveur injoignable (réseau coupé ?) » "
           "parle du réseau <b>de ce téléphone</b>.")
    for name, tags, flag, caption in [
        ("11-membre-sans-reseau", [reco("A · recommandé")], "Dernière position sans réseau (calcul)",
         "<b>A</b> : sous Bruno, « Hors ligne » depuis 47 minutes, une ligne dit <b>pourquoi, probablement</b> : sa "
         "dernière position tombe là où aucun réseau ne passe (calcul « Tous les réseaux »). « Hors ligne » ne dit "
         "que le silence ; « Serveur injoignable » parle de ce téléphone. Chloé, silencieuse depuis 4 minutes mais là "
         "où le réseau passe, n'a rien."),
        ("11-membre-sans-reseau-B", [alt("B")], None, "<b>B</b> : rien ; « Hors ligne » seul."),
    ]:
        inner = img(SHARE)
        # « Partage actif · 1 connecté(s) »: Alice is linked.
        inner += box(364, 164, 24, 36, C["shell"]) + T(375.5, 193.5, "1", "body_m", "#c7e1ee", w=24, align="center",
                                                        size=32.5)
        # the self line: online now that the server answers; the two lines are centred again in the 72 dp row
        inner += box(232, 286, 600, 156, CARD)
        inner += T(238, 350.7, "Partager ma position", "row_title")
        inner += T(238, 399.7, "sdk_gphone64_x86_64 (vous) · En ligne", "body_s", C["on_v"])
        # « Membres » and the state of the server
        inner += box(470, 1066, 577, 52, PAGE_BG) + T(1036.5, 1104.7, "Serveur joignable", "body_s", C["on_v"],
                                                       align="right")
        # the members, in their white block, instead of « Personne d'autre pour l'instant »
        inner += box(0, 1126, 1080, 920, PAGE_BG)
        top = 1130.75
        rows = [("Alice", "#1976d2", "En ligne · il y a 8 secondes", "online", None),
                ("Bruno", "#f57c00", "Hors ligne · il y a 47 minutes", "offline", flag),
                ("Chloé", "#388e3c", "Synchronisation perdue · il y a 4 minutes", "lost", None)]
        parts, y = [], top
        for k, (n, col, st, state, fl) in enumerate(rows):
            if k:
                parts.append(box(PANEL_L, y, CARD_W, 2.6, "#dadedf"))
                y += 2.6
            html_, h = member_line(y, n, col, st, state, fl)
            parts.append(html_)
            y += h
        inner += box(PANEL_L, top, CARD_W, y - top, CARD, 31.5) + "".join(parts)
        # « Messages » and « Partager dans le groupe », moved down
        y += 31.5
        inner += crop(PANEL_L, y, CARD_W, 168, SHARE, PANEL_L, 1271)
        y += 168 + 44
        inner += crop(28, y - 2, 592, 110, SHARE, 28, 1480)
        fig(name, tags, caption, inner)


# ================================================================ 02: « Cartes disponibles ▸ Calques » (Q 8, Q 1)
CD = {False: CAPS + "cartes-disponibles-calques.jpg", True: CAPS + "cartes-disponibles-calques-sombre.jpg"}
# Colours sampled on the two captures; places: the IGN header (its chevron is cut out for the new group), « Autres
# cartes » from its header to the bottom of its card (« Données ouvertes » takes its place, it comes down), a row.
CDC = {False: dict(page="#f1f5f6", card="#ffffff", title="#17333e", attr="#515c60", on="#121b20", onv="#555f62",
                   div="#d6dde0", ign=997, other=(1344, 1648), row=606),
       True: dict(page="#0c191f", card="#11222a", title="#8dd6d2", attr="#afbdc4", on="#deeaef", onv="#aabbc3",
                  div="#2e4249", ign=795, other=(1143, 1447), row=607)}
CD_HDR = 158  # a group header with its credit line (« © IGN · data.geopf.fr »)


def net_thumb(dark):
    """The thumbnail of the network layer: its colours on a white map, the same in both themes (the map stays light)."""
    return lambda x, y: img(AS + "vignette-reseau.png", x, y, 126, 126, "border-radius:21px")


def arcep_thumb(x, y):
    """The real ARCEP polygons of the measure at Cervières (band 13), as the thumbnail of « Couverture ARCEP »."""
    return box(x, y, 126, 126, "#ddd", 21, f"background:url({AS}calage-arcep.jpg) 38% 42%/260px auto")


def catalog_row(top, thumb, title, lines, dark):
    """A row of the catalogue (AvailableMapsScreen.MapRow) of a layer not added yet: thumbnail of 48 dp, name in
    bodyLarge on one or two lines, « Zooms 0 à 19 », the switch off and ⋮; no « … sur l'appareil » line, nothing
    being stored. Heights from the rows of the capture (three lines: 193 px, column centred)."""
    c = CDC[dark]
    h = 178.5 if lines == 1 else 214
    col_top = top + (h - (98.5 + 63 * (lines - 1))) / 2
    mid = top + h / 2
    s = thumb(74, top + (h - 126) / 2)
    s += T(232, col_top + 39.75, title, "row_title", c["on"], w=469, lh=63)
    s += T(233, col_top + 39.75 + 63 * (lines - 1) + 48, "Zooms 0 à 19", "body_s", c["onv"])
    s += crop(732, mid - 42, 137, 84, CD[True], 732, 659) if dark else switch(732, mid - 42, False)
    s += crop(935, mid - 30, 60, 60, CD[dark], 935, c["row"] + 95 - 30)
    return s, h


def catalog(dark, rows):
    """« Cartes disponibles ▸ Calques » as captured, with the group « Données ouvertes » after the IGN group: header
    (title, sources, chevron; no size, nothing being stored), a card of rows; « Autres cartes » comes down under it,
    the floating button and the gesture bar stay."""
    c, src = CDC[dark], CD[dark]
    o_top, o_end = c["other"]
    s = img(src) + box(0, o_top, 1080, 2400 - o_top, c["page"])
    # x 47: the stem of its « D » starts at x 50 of the capture, as the stem of the « F » of « France » (D21)
    s += T(47, o_top + 79, "Données ouvertes", "title_s", c["title"])
    s += T(47, o_top + 124, "ANFR · ARCEP · Biodiv'Sports · dessinées par ToolMap", "body_s", c["attr"])
    s += crop(990, o_top + 70, 45, 35, src, 990, c["ign"] + 70)
    top = y = o_top + CD_HDR
    parts = []
    for k, (thumb, title, lines) in enumerate(rows):
        if k:
            parts.append(box(42, y, 996, 3, c["div"]))
            y += 3
        r, h = catalog_row(y, thumb, title, lines, dark)
        parts.append(r)
        y += h
    s += box(42, top, 996, y - top, c["card"], 31.5) + "".join(parts)
    s += crop(0, y, 1080, o_end - o_top, src, 0, o_top)
    s += crop(563, 2148, 475, 147, src, 563, 2148, "border-radius:42px;box-shadow:0 4px 10px rgba(0,0,0,.28)")
    return s + crop(398, 2364, 284, 10, src, 398, 2364)


# The thumbnails of « Cartes disponibles » (cartes-disponibles-calques*.jpg): four layers in the light capture,
# three in the dark one (no SnowBase Map); then the rows added by the previews.
_TH_SNOW = "SnowBase Map et Pistes Layer (données © contributeurs OpenStreetMap, ODbL, et www.opensnowmap.org, CC BY-SA)"
_TH_PISTES = "Pistes Layer (données © contributeurs OpenStreetMap, ODbL, et www.opensnowmap.org, CC BY-SA)"
_TH_REST = ("IGN Pentes (© IGN, Licence Ouverte 2.0), Traces_ski_yeti_api (traces © Fondation Petzl, Licence Ouverte, "
            f"outil Yéti de l'ENSG), {SHOWN}")
VIGN_NOW = f"Vignettes : {_TH_SNOW}, {_TH_REST}."
VIGN_NOW_D = f"Vignettes : {_TH_PISTES}, {_TH_REST}."
_NEW = f"« Réseau mobile » : réseau calculé, {NET} ; « Zones de quiétude de la faune » : zones inventées"
VIGN = f"Vignettes : {_TH_SNOW}, {_TH_REST} ; {_NEW}."
VIGN_D = f"Vignettes : {_TH_PISTES}, {_TH_REST} ; {_NEW}."
VIGN_B = (f"Vignettes : {_TH_PISTES}, {_TH_REST} ; {_NEW} ; « Couverture ARCEP » : ARCEP, Mon Réseau Mobile "
          "(situation au 30/06/2026), polygones extraits par le projet tracesblanches.")


def figs_available():
    band("8, 1", "Où l'on ajoute ces calques : « Cartes disponibles »",
         "La vraie page « Cartes disponibles ▸ Calques ». Le groupe nouveau <b>« Données ouvertes »</b> vient après les "
         "cartes IGN, ses lignes faites comme les autres : vignette, nom, zooms, interrupteur, ⋮. Les interrupteurs "
         "sont éteints (rien n'est encore dans la pile) : l'en-tête garde son compte de calques allumés. « Autres "
         "cartes » descend d'autant ; la liste défile, le bouton flottant reste.")
    capfig("cartes-disponibles-calques.jpg", [NOW],
           "Aujourd'hui : groupes OpenStreetMap, IGN et « Autres cartes », quatre calques allumés (« 4 calques »).",
           cr=VIGN_NOW)
    capfig("cartes-disponibles-calques-sombre.jpg", [NOW_D],
           "En thème sombre, sur une installation neuve : IGN Pentes seul allumé (« 1 calque ») ; titres de "
           "groupe sarcelle.", cr=VIGN_NOW_D)
    zones = lambda dark: (lambda x, y: zones_thumb(x, y, 126, dark))  # noqa: E731
    fig("02-cartes-disponibles-A", [reco("A · recommandé")],
        "<b>A</b> (Q 8) : deux lignes, « Réseau mobile » (ses deux modes, calculé et carte de l'ARCEP, sont dans sa "
        "fiche, image 04) et « Zones de quiétude de la faune ». Les sources sont sous le titre du groupe, comme "
        "« © IGN · data.geopf.fr ». Pas de poids à droite du groupe ni de ligne « … sur l'appareil » tant que rien "
        "n'est stocké, comme l'application le fait déjà. Toujours « 4 calques » : SnowBase, Pistes, IGN Pentes, "
        "Traces.",
        catalog(False, [(net_thumb(False), "Réseau mobile", 1), (zones(False), "Zones de quiétude de la faune", 2)]),
        cr=VIGN)
    fig("02-cartes-disponibles-A-sombre", [reco("A · thème sombre")],
        "Le même groupe en thème sombre, titre sarcelle comme les autres groupes ; « 1 calque », IGN Pentes.",
        catalog(True, [(net_thumb(True), "Réseau mobile", 1), (zones(True), "Zones de quiétude de la faune", 2)]),
        dark=True, cr=VIGN_D)
    fig("02-cartes-disponibles-B", [alt("Q 1 · B")],
        "Q 1, <b>B</b> : deux calques pour le réseau, « Réseau mobile calculé » et « Couverture ARCEP » (vignette : la "
        "vraie carte de l'ARCEP de la mesure de Cervières), chacun sa ligne, sa fiche et son interrupteur ; on peut "
        "les superposer. En thème sombre, page où seul IGN Pentes est allumé (« 1 calque »).",
        catalog(True, [(net_thumb(True), "Réseau mobile calculé", 1), (arcep_thumb, "Couverture ARCEP", 1),
                       (zones(True), "Zones de quiétude de la faune", 2)]), dark=True, cr=VIGN_B)


# ================================================================ 10: « Enregistrer une zone » with the data
ZCAP = {False: CAPS + "enregistrer-zone-cartes-depliees-clair.jpg",
        True: CAPS + "enregistrer-zone-cartes-depliees-sombre.jpg"}
ZC = {False: dict(bg="#ffffff", on="#141b1e", onv="#4a5357", chev="#435056"),
      True: dict(bg="#11222a", on="#e5f2f8", onv="#b7c8d0", chev="#b4c5cd")}
Z_ROWS = [("Réseau mobile · calculé",
           "37 tuiles d'altitudes à télécharger · 5,3 Mo, effacées après le calcul · 3 Ko gardés", 2),
          ("Zones de quiétude de la faune", "Aucune zone ici · Biodiv'Sports du 08/12/2026", 1)]


def zone_screen(dark):
    """« Enregistrer une zone » as captured (enregistrer-zone-cartes-depliees-*), its height unchanged: the total
    counts what will be downloaded, the altitudes of the calculation included; « Cartes » folded; « Données »
    unfolded with a row per data layer of the stack, laid out like the rows of the maps (checkbox, bodyLarge title,
    bodySmall detail) without the strip of zooms, the data not depending on the zoom."""
    c, src = ZC[dark], ZCAP[dark]
    s = img(src)
    s += box(40, 1268, 300, 80, c["bg"]) + T(46, 1330, "20,4 Mo", "headline", c["on"], size=73.5)
    s += box(40, 1358, 720, 46, c["bg"]) + T(44, 1391, "599 tuiles à télécharger · 44 déjà stockées", "body_m",
                                               c["onv"])
    s += box(0, 1619, 1080, 2232 - 1619, c["bg"])
    s += crop(0, 1619, 1080, 141, src, 0, 1619) + box(985, 1668, 62, 46, c["bg"])
    s += icon(1016, 1691, "keyboard_arrow_down", 63, c["chev"])
    s += crop(0, 1760, 1080, 3, src, 0, 1616)
    s += crop(0, 1763, 1080, 141, src, 0, 1619) + box(36, 1773, 940, 124, c["bg"])
    s += icon(73, 1834, "database", 63, c["on"])
    s += T(158, 1830, "Données", "row_title", c["on"])
    s += T(160, 1875, "Réseau mobile, Zones de quiétude de la faune · 2 sur 2", "body_s", c["onv"])
    y = 1904
    for k, (title, detail, n) in enumerate(Z_ROWS):
        if k:
            s += crop(137, y, 901, 3, src, 137, 1992)
            y += 3
        bottom = 104 + 42 * (n - 1) + 9
        s += crop(40, y + (23 + bottom) / 2 - 34, 68, 68, src, 40, 1840)
        s += T(138, y + 57, title, "row_title", c["on"])
        s += T(139, y + 104, detail, "body_s", c["onv"], w=862, lh=42)
        y += bottom + 22
    return s


def figs_zone():
    band(None, "« Enregistrer une zone » : les données partent avec la zone",
         "Le vrai panneau sur Chamonix (cadre de 0,96 × 1,05 km), avec ses poignées et l'extérieur voilé. La carte "
         "est celle de la capture, <b>sans le calque de réseau</b> : à cet endroit le réseau n'est pas encore calculé, "
         "c'est le téléchargement de la zone qui le calcule. Le panneau garde sa hauteur : « Cartes » replié, la ligne "
         "nouvelle « Données » dépliée.")
    capfig("enregistrer-zone-cartes-depliees-clair.jpg", [NOW],
           "Aujourd'hui : « 15,1 Mo », « 562 tuiles à télécharger · 44 déjà stockées », zoom maximal à points, "
           "« Cartes » déplié, une ligne par carte (« Zooms … à … (sur …) · … ») et sa barre de zooms.",
           cr=credit("osm_ign"))
    capfig("enregistrer-zone-cartes-depliees-sombre.jpg", [NOW_D], "Le même panneau en thème sombre.",
           cr=credit("osm_ign"))
    fig("10-enregistrer-zone-A", [reco("A · recommandé")],
        "<b>A</b> : sous « Cartes », une ligne <b>« Données »</b> : une ligne par calque de données de la pile, "
        "cochée d'office, écrite comme celle d'une carte (ce qui sera téléchargé, puis le poids), sans barre de "
        "zooms : les données ne dépendent pas du zoom. Le réseau calculé télécharge 37 tuiles d'altitudes (le cadre "
        "au zoom 12, 30 km autour au zoom 11 : 5,3 Mo), les efface après le calcul et garde ≈ 3 Ko de niveaux (10 "
        "couches, pas de 2 dB). Le total compte ce qui sera téléchargé, comme aujourd'hui : 15,1 Mo de cartes et "
        "5,3 Mo d'altitudes. Le fichier des "
        "antennes de France (2,5 Mo) n'y entre pas : il est sur le téléphone depuis l'ajout du calque, hors de toute "
        "zone. La carte reste celle de la capture : rien n'est dessiné tant que le calcul n'est pas fait.",
        zone_screen(False), cr=credit("osm_ign"))
    fig("10-enregistrer-zone-A-sombre", [reco("A · thème sombre")], "Le même panneau en thème sombre.",
        zone_screen(True), dark=True, cr=credit("osm_ign"))


# ================================================================ 13: computed against the ARCEP map (Q 13, Q 14)
def swatch(color, hatched=False):
    bg = (f"repeating-linear-gradient(-45deg,{color} 0 2.5px,#fff 2.5px 6px)" if hatched else color)
    return f'<i style="background:{bg}"></i>'


def calage_images():
    """assets/calage-*.jpg from the PNGs of calib_fig.py, when $P41_CALIB names their folder (else kept as they are)."""
    cal = os.environ.get("P41_CALIB")
    if not cal:
        return
    from PIL import Image
    for n in ("arcep", "calcul", "accord"):
        Image.open(os.path.join(cal, f"calage-{n}.png")).convert("RGB").save(
            os.path.join(REPO, "docs", "previews", "p41-couches", "assets", f"calage-{n}.jpg"), quality=86, optimize=True)


def figs_calage():
    calage_images()
    band("13, 14", "Calculé contre carte ARCEP : la mesure de Cervières",
         "Pas un écran : une mesure (rapport § 4.4). Seule carte de l'ARCEP réelle ici : les zones sans aucun réseau "
         "d'appel, tous opérateurs, à Cervières (Hautes-Alpes), 226 km². Relief en gris, même découpage pour les "
         "trois images.")
    mfig("13-calage-arcep", [("cur", "ARCEP 2026 T2")], AS + "calage-arcep.jpg",
         [swatch("rgba(211,47,47,.85)", True) + "Aucun réseau d'appel · 23,6 % de la zone"],
         "<b>Carte de l'ARCEP</b> (situation au 30/06/2026) : là où aucun des quatre opérateurs ne déclare de "
         "couverture pour les appels. Polygones réels de Mon Réseau Mobile, extraits par le projet tracesblanches "
         "(rapport, source [15]).", cr=credit("arcep"))
    mfig("13-calage-calcul", [alt("Calculé")], AS + "calage-calcul.jpg",
         [swatch("rgba(211,47,47,.85)", True) + "Aucun réseau d'appel · 17,5 % de la zone"],
         "<b>Mode Calculé</b> sur les mêmes 226 km², antennes de l'ANFR du 03/12/2026 (116 sites, 164 s en Python), "
         "seuils de départ, sans calage.", cr=credit("net"))
    mfig("13-calage-accord", [reco("Accord")], AS + "calage-accord.jpg",
         [swatch("rgba(211,47,47,.8)") + "Aucun réseau pour les deux · 10,7 %",
          swatch("rgba(239,108,0,.8)", True) + "Seulement pour l'ARCEP · 12,9 %",
          swatch("rgba(30,136,229,.8)", True) + "Seulement pour le calcul · 6,8 %"],
         "<b>Accord des deux cartes</b> : 80 % de la zone classée pareil (réseau ou pas). Le calcul est optimiste : "
         "le seuil « Aucun » placé à −14,3 dB au lieu de −20 dB redonne la surface de l'ARCEP (rapport § 4.4, "
         "spec § 9).", cr=credit("arcep_net"))


# ================================================================ page
CSS = """
:root { --bg: #f4f6f4; --card: #ffffff; --fg: #1a2326; --muted: #56646a; --line: #d6ddda; --accent: #0f7c78;
  --accent-soft: #dcefed; --font-page: "Public Sans", "Segoe UI", system-ui, sans-serif; }
body { background: var(--bg); color: var(--fg); font-family: var(--font-page); font-size: 15px; line-height: 1.55;
  margin: 0; padding: 20px 16px 48px; }
.wrap { max-width: 1260px; margin: 0 auto; display: flex; flex-direction: column; gap: 28px; }
h1 { font-size: 26px; line-height: 1.25; margin: 0; font-weight: 700; }
h2 { font-size: 20px; line-height: 1.3; margin: 0; font-weight: 700; }
p { margin: 0; max-width: 92ch; }
.lead { color: var(--muted); } .lead b { color: var(--fg); }
.band { display: flex; flex-direction: column; gap: 14px; padding-top: 22px; border-top: 1px solid var(--line); }
.band > header { display: flex; flex-direction: column; gap: 6px; }
.num { display: inline-grid; place-items: center; min-width: 30px; height: 30px; padding: 0 6px; border-radius: 8px;
  background: var(--accent); color: #fff; font-weight: 700; margin-right: 8px; font-size: 16px; vertical-align: 2px; }
.qs { color: var(--muted); font-weight: 600; }
.band > header p { color: var(--muted); } .band > header p b { color: var(--fg); }
.phones { display: flex; flex-wrap: wrap; gap: 8px; align-items: flex-start; }
figure.shot { margin: 0; width: 400px; padding: 14px 20px 16px; box-sizing: border-box; background: var(--bg);
  display: flex; flex-direction: column; gap: 8px; }
.ftag { display: flex; gap: 6px; align-items: center; min-height: 26px; font-family: Roboto, sans-serif; }
.ftag span { display: inline-flex; align-items: center; height: 26px; padding: 0 12px; border-radius: 13px;
  font-size: 13.5px; font-weight: 500; white-space: nowrap; }
.ftag .cur { background: #e2ecef; color: #163a4a; } .ftag .reco { background: #163a4a; color: #fff; }
.ftag .alt { background: #fff; color: #163a4a; border: 1px solid #9fb1b8; }
.ftag .fn { margin-left: auto; padding: 0; font-size: 12px; font-weight: 400; color: var(--muted); }
figcaption { font-size: 13.5px; color: var(--muted); line-height: 1.45; } figcaption b { color: var(--fg); }
.cr { display: block; margin-top: 6px; font-size: 12px; line-height: 1.4; color: var(--muted); font-style: italic; }
.phone { width: 360px; height: 800px; border-radius: 8px; overflow: hidden; position: relative;
  box-shadow: 0 0 0 1px #9fb1b8; background: #000; flex: none; }
.phone > img.cap { width: 360px; height: 800px; display: block; }
.screen { position: absolute; left: 0; top: 0; width: 1080px; height: 2400px; transform: scale(.33333);
  transform-origin: 0 0; overflow: hidden; font-family: Roboto, sans-serif; -webkit-font-smoothing: antialiased;
  font-kerning: normal; }
.screen > *, .screen div, .screen span, .screen img, .screen svg { position: absolute; box-sizing: border-box; }
.screen svg.layer { left: 0; top: 0; overflow: visible; }
.mbox { width: 360px; border-radius: 16px; overflow: hidden; background: #fff; box-shadow: 0 0 0 1px #9fb1b8; }
.mbox img { width: 360px; height: 380px; display: block; }
.mleg { padding: 10px 12px; display: flex; flex-direction: column; gap: 4px; font: 13.5px/1.35 Roboto, sans-serif;
  color: #1a2326; }
.mleg .lg { display: flex; align-items: center; gap: 8px; }
.mleg i { width: 18px; height: 18px; border-radius: 4px; flex: none; box-shadow: inset 0 0 0 1px rgba(0,0,0,.15); }
.ms { font-family: "Material Symbols Outlined"; font-weight: normal; font-style: normal; line-height: 1;
  display: inline-block; text-align: center; white-space: nowrap; direction: ltr; -webkit-font-smoothing: antialiased; }
.screen .flow { display: flex; flex-direction: column; align-items: flex-start; white-space: nowrap; }
.screen .flow div, .screen .flow span { position: static; }
.screen .flow .row { display: flex; align-items: center; }
.screen .flow .sw { display: inline-block; width: 40px; height: 40px; border-radius: 8px; flex: none; }
.screen .flow .ms { line-height: 1; }
html.png body { padding: 0; } html.png .wrap > :not(#bands), html.png .band > header { display: none; }
html.png .band { border: 0; padding: 0; }
"""


def ftag(tags, fn):
    s = "".join(f'<span class="{k}">{e(v)}</span>' for k, v in tags)
    return f'<div class="ftag">{s}<span class="fn">{e(fn)}</span></div>'


def cap_html(f):
    """The caption of a figure, then its credit line (the sources of the map and the data it shows)."""
    cr = f'<span class="cr">{nb(f["cr"])}</span>' if f.get("cr") else ""
    return f'<figcaption>{nb(f["caption"])}{cr}</figcaption>'


def render_page():
    out = []
    for b in BANDS:
        figs = []
        for f in b["figs"]:
            if f.get("mimg"):
                leg = "".join(f'<div class="lg">{l}</div>' for l in f["legend"])
                figs.append(f'<figure class="shot" data-png="{f["png"]}">{ftag(f["tags"], f["png"] + ".png")}'
                            f'<div class="mbox"><img src="{f["mimg"]}" alt=""><div class="mleg">{leg}</div></div>'
                            f'{cap_html(f)}</figure>')
            elif f.get("cap"):
                name = f["cap"]
                src = name if f.get("src") else CAPS + name
                figs.append(f'<figure class="shot cap">{ftag(f["tags"], os.path.basename(name))}<div class="phone">'
                            f'<img class="cap" src="{src}" alt=""></div>'
                            f'{cap_html(f)}</figure>')
            else:
                figs.append(f'<figure class="shot" data-png="{f["png"]}">{ftag(f["tags"], f["png"] + ".png")}'
                            f'<div class="phone"><div class="screen">{f["inner"]}</div></div>'
                            f'{cap_html(f)}</figure>')
        num = f'<span class="num">{b["num"]}</span>' if b["num"] is not None else ""
        if b["qs"]:
            b = dict(b, title=f'{b["title"]} <span class="qs">· Q {b["qs"]}</span>')
        note = f'<p>{b["note"]}</p>' if b["note"] else ""
        out.append(f'<section class="band"><header><h2>{num}{b["title"]}</h2><p>{b["text"]}</p>{note}</header>'
                   f'<div class="phones">{"".join(figs)}</div></section>')
    page = f"""<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>P41.12 et P41.13 — Réseau mobile et zones de quiétude : aperçus</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Public+Sans:wght@400;600;700&family=Roboto:wght@400;500;700&display=block">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0..1,0&display=block">
<script>if (location.hash === '#png') document.documentElement.classList.add('png');</script>
<style>{CSS}</style>
</head>
<body>
<div class="wrap">
<header>
<h1>P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : aperçus</h1>
<p class="lead">Conception du 2026-12-08, reprise le même jour après deux contrôles de la session principale
(contrôle sur émulateur, puis contre-essai : rapport § 10 et § 12). <b>Chaque écran part d'une capture réelle</b> de
l'application (dossier <code>p41-captures</code>, émulateur 1080 × 2400, version 0.4.293) : « Aujourd'hui » montre la
capture telle quelle, en clair et en sombre ; « Proposé » la retouche : ce qui change est dessiné en HTML à la taille
réelle, le reste est la capture, au pixel près. Le réseau est <b>calculé pour de vrai</b> (antennes de l'ANFR, relief
Mapzen) pour la carte SIM Free ; les zones de quiétude, l'itinéraire et les membres du groupe sont <b>inventés</b>.
Sous chaque légende, en italique, la source du fond de carte et des données de l'image (origine et licence de
chaque fond : rapport § 2.8). <code>questions.md</code> ; spec : <code>docs/specs/calques-donnees.md</code> ; sources et mesures :
<code>rapport.md</code>.</p>
</header>
<div id="bands">
{"".join(out)}
</div>
</div>
</body>
</html>
"""
    open(OUT, "w").write(page)
    n = sum(1 for b in BANDS for f in b["figs"] if f.get("png"))
    print(f"{OUT}: {len(BANDS)} bandes, {n} figures")


if __name__ == "__main__":
    for builder in [figs_available, figs_network_map, figs_layer_sheet, figs_point_central, figs_antenna,
                    figs_quiet_map, figs_quiet_sheets, figs_route, figs_zone, figs_member, figs_alert, figs_calage]:
        builder()
    render_page()
