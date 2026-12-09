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
from capgeo import BOX_R, ROUTE_CHROME, ROUTE_PANEL_TOP, ROUTE_PILLS_BOTTOM, ROUTE_RING  # noqa: E402

OUT = os.path.join(REPO, "docs", "previews", "p41-couches", "index.html")
F = json.load(open(sys.argv[1]))
R = json.load(open(sys.argv[2]))
ZONES = R["zones"]
ZID = {z["id"]: z for z in ZONES}
CEN = F["centre"]  # the point central of the view of Le Tour (« Rando Hiver » on OpenStreetMap, 03-…-montagne)
CW = F["calc_weight"]  # « Calculer ici » for a screen: tiles and Mo of altitudes (compose_captures.calc_weight)
# Since 2026-12-09 (rule 11 of the plan, answer 1 a on the licences of the maps), no image shows the IGN SCAN 25: the
# maps are OpenStreetMap at Chamonix (1:21,036 and 1:42,071) and at L'Alpe d'Huez, and IGN Pentes; at Le Tour,
# « Rando Hiver » on OpenStreetMap (osm-z14-ign-pentes-30.jpg, a capture of the main session of 2026-12-09).
CPE, CPE_D = CAPS + "carte-position-eteinte.jpg", CAPS + "carte-position-eteinte-sombre.jpg"
CHAM, CHAM_D = AS + f"chamonix-{OP}-A.jpg", AS + f"chamonix-{OP}-A-sombre.jpg"  # with the network layer
COUV, COUV_D = AS + "couverture-A.jpg", AS + "couverture-A-sombre.jpg"  # the favourite under its quiet zones
SUN_1300, SUN_1355 = AS + "ombre-1300.png", AS + "ombre-1355.png"  # its layer of the sun, over the zones
RISK = AS + "risque-avalanche.png"  # its avalanche risk alone: question 20 B lays it over the zones
CARTE = CAPS + "carte.jpg"  # OpenStreetMap at Chamonix, 1:42,071: the quiet zones
# The UI of two captures, without their map: cut out once by hand (no script makes them; this file only reads them).
UI_SHEET, UI_COND = AS + "ui-fiche-calque.png", AS + "ui-conditions.png"
# The invented quiet zones at Chamonix (route.json « ch2_zones »), in the pixels of the two scales.
Z42 = [dict(z, px=z["px42"]) for z in R["ch2_zones"]]
Z21 = [dict(z, px=z["px21"]) for z in R["ch2_zones"]]
CH_ANT = F["chamonix_antennas"]

# Credits of what each figure shows (rapport § 2.8, licences read on 2026-12-09): the maps of the captures (taken on
# 2026-12-08, the date of their tiles: the update dates of the records of the Géoplateforme could not be read) and the
# data drawn on them.
SHOWN = "tuiles affichées le 08/12/2026"
OSM = "© contributeurs OpenStreetMap, données sous ODbL (openstreetmap.org/copyright)"
PENTES = "IGN Pentes © IGN (Licence Ouverte 2.0)"
NET = "antennes de l'ANFR (fichier du 03/12/2026), relief Mapzen, AWS Open Data Terrain Tiles"
AVAL = ("risque d'avalanche : bulletin d'exemple des aperçus de p41-pente-zone (Mont-Blanc : 3 au-dessus de 2200 m, 2 en "
        "dessous, surtout NW à E), pentes et orientations du relief Mapzen, AWS Open Data Terrain Tiles")
SUN = ("ombre du soleil du 9 décembre 2026 à 13:00, calculée sur le relief Mapzen, AWS Open Data Terrain Tiles, "
       "couleurs de p41-relief")
CR = dict(
    osm=f"Fond : OpenStreetMap {OSM}.",
    couverture=(f"Fond : OpenStreetMap {OSM}. Calques : réseau calculé ({NET}) ; {AVAL} ; {SUN} ; zones de quiétude "
                "inventées."),
    couverture_1355=(f"Fond : OpenStreetMap {OSM}. Calques : réseau calculé ({NET}) ; {AVAL} ; "
                     f"{SUN.replace('13:00', '13:55')} ; zones de quiétude inventées."),
    couverture_nuit=(f"Fond : OpenStreetMap {OSM}. Calques : réseau calculé ({NET}) ; {AVAL} ; ombre du soleil : rien "
                     "après le coucher ; zones de quiétude inventées."),
    osm_ign=f"Fond : OpenStreetMap {OSM} ; {PENTES}, {SHOWN}.",
    rando_osm=(f"Fond : « Rando Hiver » sur OpenStreetMap {OSM} ; {PENTES} à 30 % ; SnowBase Map et Pistes Layer "
               "(données © contributeurs OpenStreetMap, ODbL, et www.opensnowmap.org, CC BY-SA) ; Traces_ski_yeti_api "
               "(traces © Fondation Petzl, Licence Ouverte, outil Yéti de l'ENSG), tuiles affichées le 09/12/2026."),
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


# ================================================================ the pill « Légende » (answer 9 of 2026-12-09)
# One pill for every data layer of the stack (network, avalanche, shadow of the sun, quiet zones), in the column of the
# boxes, 6 dp (16 px) under the last one, in their style: « une pastille nommée légende qui ouvre la légende de toutes
# les couvertures ». A tap opens the panel « Légende » (band 15). Shown when the stack holds a data layer.
PILL_W = 300
PILL_ICON = {False: "#163a4a", True: "#c3d3da"}  # the icons of the boxes (pin, map), sampled in both themes


def legend_pill(y, dark=False, x=32):
    """The pill « Légende »: a box of 32 dp (the white MapPill of the boxes, 12 dp corners, their shadow), the icon
    legend_toggle and « Légende » in the text of the boxes."""
    bg = D["box"] if dark else C["box"]
    on = D["on"] if dark else C["on"]
    sz, ls, wt = ST["box"]
    return (f'<div class="flow" style="left:{x}px;top:{y}px;width:{PILL_W}px;height:84px;background:{bg};'
            f'border-radius:{BOX_R}px;padding:0 0 0 29px;justify-content:center;box-shadow:0 1px 3px rgba(0,0,0,.2)">'
            f'<div class="row" style="gap:23px"><span class="ms" style="font-size:54px;width:54px;'
            f'color:{PILL_ICON[dark]};font-variation-settings:\'FILL\' 1">legend_toggle</span><span style="font-size:{sz}px;'
            f'letter-spacing:{ls}px;font-weight:{wt};color:{on}">Légende</span></div></div>')


def pill_rect(y, x=32):
    return ("rect", x, y, x + PILL_W, y + 84, BOX_R)


# Under the boxes: two boxes (GPS off) at Chamonix 1:21,036, three (GPS on) at 1:42,071, three lowered by a modal sheet.
PILL_CH, PILL_42, PILL_SHEET = 232, 480, 395
CH_BOXES = CHROME["carte-position-eteinte"][:2]
CLIP_CH = svg_clip_path(CHROME["carte-position-eteinte"] + [RING, pill_rect(PILL_CH)])
CLIP_42 = svg_clip_path(CHROME["carte"] + [RING, pill_rect(PILL_42)])


def clip_with(shapes, *more):
    return svg_clip_path(list(shapes) + list(more))


def antennas(limit=2168, shapes=CH_BOXES, base=None):
    """The antennas of the view of Chamonix (from zoom 13, « Antennes sur la carte » on), above `limit`; the boxes
    cut out of `base` again over them."""
    s = "".join(antenna_marker(a) for a in CH_ANT if a["y"] < limit - 30)
    return s + (boxes_over(base, shapes) if base else "")


def sun_over(src, clip):
    """A layer of the favourite drawn as a picture of the whole screen (compose_captures.py): the shadow of the sun
    (ombre-<hour>.png), over every map, quiet zones included (answer 9 b of p41-relief: « tout au-dessus »), or the
    avalanche risk (risque-avalanche.png, question 20 B); under the chrome: cut out as the zones are."""
    cid, d = clip_def(clip)
    return svg(f'{d}<g clip-path="url(#{cid})"><image href="{src}" x="0" y="0" width="1080" height="2400"/></g>')


def couverture_map(base, dark=False, sheet_top=None, with_pill=True, sun=SUN_1300, risk_on_top=False):
    """The favourite « Couverture » on the map of Chamonix, in the order proposed (question 20 A): the composed layers
    (network, avalanche), the quiet zones over them, the layer of the sun over everything (none at night), the
    antennas, the pill « Légende »; sheet_top: the top of a sheet over the map (clip). risk_on_top (question 20 B):
    the risk over the zones, base being the map with the network only (chamonix-<op>-A.jpg)."""
    shapes = CHROME["carte-position-eteinte"] + [RING, pill_rect(PILL_CH)]
    if sheet_top is not None:
        shapes.append(("rect", 32, sheet_top, 1047, 2400, 42))
    clip = svg_clip_path(shapes)
    s = img(base) + zones_svg(Z21, clip=clip) + (sun_over(RISK, clip) if risk_on_top else "")
    s += sun_over(sun, clip) if sun else ""
    s += antennas(2168 if sheet_top is None else sheet_top, base=base)
    return s + (legend_pill(PILL_CH, dark) if with_pill else "")


# ================================================================ 03: the network on the map (Q 2, Q 9)
def figs_network_map():
    band("2, 9", "Les couleurs du réseau sur la carte",
         "Choix 2 a (des bleus, des hachures rouges là où rien ne passe) et 9 a (une pastille sous les boîtes, une "
         "seule pour toutes les couches : « Légende »). Le réseau de <b>Free</b> (appels et SMS), <b>calculé pour de "
         "vrai</b> d'après les antennes de l'ANFR et le relief, sur la carte OpenStreetMap de Chamonix, dans le mode de "
         "fusion « Produit » : la carte est multipliée par la couleur de chaque classe, les noms et les traits restent "
         "foncés. En ville, Free passe partout : tout est « bon ». En montagne, au Tour, sur « Rando Hiver » (capture "
         "d'OpenStreetMap prise par la session principale le 9 décembre, au cadrage des anciennes images au SCAN 25), "
         "les quatre classes se voient ; aussi dans la légende (image 15).")
    capfig("carte-position-eteinte.jpg", [NOW], "OpenStreetMap à Chamonix, GPS éteint (deux boîtes) : le fond des "
           "images de cette bande.", cr=credit("osm"))
    capfig("carte-position-eteinte-sombre.jpg", [NOW_D], "La même carte en thème sombre : seuls les boîtes et les "
           "boutons changent, la carte reste claire.", cr=credit("osm"))
    sh = F["chamonix_shares"]
    fig("03-reseau-carte-A-osm", [reco("Choix 2 a et 9 a")],
        f"Le réseau en bleu pâle (« bon » sur {fr(sh['bon'])} % de l'écran, « moyen » sur {fr(sh['moyen'])} %) : le "
        f"bleu le plus pâle possible qui reste visible, pour que les noms gardent leur contraste (rapport § 12, D9). "
        f"Sous les boîtes, la pastille <b>« Légende »</b>, une boîte de plus, dans leur style ; un appui ouvre la "
        f"légende de toutes les couches affichées (image 15). Elle remplace les deux pastilles de légende des versions "
        f"d'avant (réseau, quiétude).",
        img(CHAM) + legend_pill(PILL_CH), cr=credit("osm", "net"))
    capfig("osm-z14-ign-pentes-30.jpg", [NOW], "« Rando Hiver » sur OpenStreetMap au Tour (IGN Pentes à 30 %, "
           "SnowBase Map au-dessus de 1550 m, pistes, traces de ski), position simulée : le fond de l'image suivante.",
           cr=credit("rando_osm"))
    st = F["letour_shares"]
    fig("03-reseau-carte-A-montagne", [reco("Choix 2 a et 9 a")],
        f"Le réseau de Free sur « Rando Hiver » : « bon » sur {fr(st['bon'])} % de l'écran, « moyen » sur "
        f"{fr(st['moyen'])} %, « faible » sur {fr(st['faible'])} % et <b>« aucun »</b> sur {fr(st['aucun'])} % "
        f"(hachures rouges). Au point central, à {F['centre']['elev']} m, Free est « faible » ; « moyen » à "
        f"{F['centre']['nearest']['metres']} m au cap {F['centre']['nearest']['bearing']}°. Les couleurs de la carte, "
        f"d'IGN Pentes et des traces restent sous le bleu, multipliées ; la pastille « Légende » sous les trois boîtes.",
        img(AS + f"letour-osm-{OP}-A.jpg") + legend_pill(PILL_AM), cr=credit("rando_osm", "net"))
    fig("03-reseau-carte-A-osm-sombre", [reco("Thème sombre")],
        "La même carte en thème sombre : boîtes et pastille sombres, + − sombres à signe turquoise ; la carte et donc "
        "les couleurs du réseau restent celles du thème clair.",
        img(CHAM_D) + legend_pill(PILL_CH, dark=True), dark=True, cr=credit("osm", "net"))


# ================================================================ 07: the quiet zones on the map (Q 4)
def map_credits(text, bar_top=2168, dark=False):
    """The credits of the maps on screen (AttributionText, Credits.short): labelSmall on the panel colour at 75 %
    (white, #11222A in the dark theme), onSurface text, 6 dp corners and side padding, 1 dp above and below, 6 dp above
    the bar, at the left edge of the chrome (12 dp). The app shows them 4 s each time the maps change (« © OSM · IGN »
    in enregistrer-zone-cartes-depliees-clair.jpg)."""
    sz, ls, wt = ST["label_s"]
    top = bar_top - 6 * DP - 16 * DP - 2 * DP
    bg, on = ("rgba(17,34,42,.75)", "#dde7ea") if dark else ("rgba(255,255,255,.75)", C["on"])
    return (f'<div class="flow" style="left:{12 * DP}px;top:{top}px;height:{18 * DP}px;padding:{DP}px {6 * DP}px;'
            f'background:{bg};border-radius:{6 * DP}px;font-weight:{wt};font-size:{sz}px;'
            f'line-height:{16 * DP}px;letter-spacing:{ls}px;color:{on}">{e(text)}</div>')


def figs_quiet_map():
    band("4", "Les zones de quiétude hors de leur période",
         "Choix 4 a. Zones <b>inventées</b> pour l'aperçu (Biodiv'Sports n'était pas joignable), sur la carte "
         "OpenStreetMap de Chamonix au 1:42 071 : en décembre, deux zones actives (tétras-lyre aux Plans, chamois à la "
         "Pierre à Ruskin : vert à points, le motif « À préserver » des croquis, contour vert foncé), une zone d'aigle "
         "royal de février à juillet, hors période, aux Bossons, une réserve naturelle (règle : hachures violettes).")
    capfig("carte.jpg", [NOW], "La carte aujourd'hui (Chamonix au 1:42 071, GPS allumé : trois boîtes), sans zones.",
           cr=credit("osm"))
    fig("07-quietude-carte-A", [reco("Choix 4 a")],
        "La zone hors période garde un <b>contour gris pointillé</b>, sans remplissage : on voit qu'elle existe pour "
        "une autre saison. Sous les boîtes, la pastille « Légende ». En bas à gauche, les crédits de la carte, que "
        "l'application montre 4 s à chaque changement de cartes : « Biodiv'Sports » s'y ajoute après « OSM » (choix "
        "15 b : le crédit complet est dans la fiche d'une zone et dans « Plus ▸ Détails », spec § 5.5).",
        img(CARTE) + zones_svg(Z42, clip=CLIP_42) + legend_pill(PILL_42) + map_credits("© OSM · Biodiv'Sports"),
        cr=credit("osm", "zones"))


# ================================================================ 04: the sheet of the network layer (Q 1, Q 3, Q 7, Q 14)
# The sheet of a layer and the panel « Conditions d'affichage » come from two captures that showed the SCAN 25 under
# them (fiche-ign-pentes.jpg, conditions-zoom-altitude-et-ou.jpg, out of the repository since 2026-12-09): only their
# interface is kept, cut out without the map, at the same pixels (assets/ui-fiche-calque.png, assets/ui-conditions.png).
FICHE_D, PLUS_D = CAPS + "fiche-calque-sombre.jpg", CAPS + "fiche-calque-plus-sombre.jpg"
ROW = 150  # a row of a sheet with its divider (57 dp); 42 px more per line of subtitle
LIGHT = dict(bg="#ffffff", hdr="#163a4a", hsub="#cde3ee", on="#141b1e", onv="#4a5357", pill="#13857d", act="#163949",
             inact="#d3eeed", div="#e5eaec", seg="#d3eeed", on_seg="#0c534b", outline="#8f9a9e", menu="#ffffff",
             link="#163a4a", dark=False)
DARK = dict(bg="#11222a", hdr="#123642", hsub="#b9d1de", on="#e5f2f8", onv="#b3c4cc", pill="#73cdc8", act="#7fd5cf",
            inact="#0e4e4a", div="#23353d", seg="#1f4d4a", on_seg="#c9eeea", outline="#8b9497", menu="#1a2e38",
            link="#7fd6d1", dark=True)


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
                card=None, colors_sub=None):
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
    if colors_sub:
        s += box(195, 1747, 760, 52, th["bg"]) + T(202, 1782, colors_sub, "body_s", th["onv"])
    if src == UI_SHEET:  # a sheet is open: the bar with « Cartes » lit, as in the capture of the sheet
        s += crop(0, 2167, 1080, 233, src)
    return s, top


def boxes_over(base, shapes=None):
    """The boxes of the map cut out of `base` again, over what was drawn on the map (antennas)."""
    shapes = shapes or CH_BOXES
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
    """A panel in the place of « Conditions d'affichage » (assets/ui-conditions.png): full width at the bottom, its
    header in the colour of the bar, the bar of the app above it, + − above the bar (⇄ only comes back to a previous
    base map: none on these maps). In the dark theme, the bar and + − of carte-position-eteinte-sombre.jpg and a
    header drawn in the colour of the dark sheets. blocks: functions f(y) -> (html, height), stacked from the top of
    the content. over: drawn on the map (under the bar); tail: drawn last (a menu)."""
    hs = [b(0)[1] for b in blocks]
    H = 143 + 10.5 + sum(hs) + 21
    top = 2400 - H
    bar = top - 237
    s = img(base) + over
    sh = "box-shadow:0 1px 4px rgba(0,0,0,.3);"
    src, y_bar, y_plus, y_minus = (CPE_D, 2168, 1894, 2031) if th["dark"] else (UI_COND, 1404, 1130, 1268)
    s += crop(0, bar, 1080, 200, src, 0, y_bar)
    s += (crop(932, bar - 274, 116, 116, src, 932, y_plus, "border-radius:50%;" + sh) +
          crop(932, bar - 136, 116, 116, src, 932, y_minus, "border-radius:50%;" + sh))
    s += box(0, top, 1080, H, th["bg"], "42px 42px 0 0", "box-shadow:0 -2px 10px rgba(0,0,0,.25)")
    if th["dark"]:
        s += box(0, top, 1080, 143, th["hdr"], "42px 42px 0 0") + icon(1006, top + 69, "close", 63, "#ffffff")
    else:
        s += crop(0, top, 1080, 143, UI_COND, 0, 1641, "border-radius:42px 42px 0 0")
        s += box(20, top + 12, 900, 122, th["hdr"])
    s += T(44, top + 62.6, title, "hdr_title", "#ffffff") + T(43, top + 111.4, subtitle, "body_s", th["hsub"])
    y = top + 143 + 10.5
    for b, h in zip(blocks, hs):
        s += b(y)[0]
        y += h
    return s + tail, top


MODES = ["Auto", "Calculé", "Carte ARCEP"]


def mode_height(mode):
    return 189 + (52.5 if mode == 0 else 0)


def net_blocks(mode, op_label="Free · votre carte SIM", antennas_on=True, card=None, th=LIGHT,
               here="Ici : calculé, pas de carte de l'ARCEP enregistrée"):
    """The content of « Réseau affiché »: the mode (0 Auto, 1 Calculé, 2 Carte ARCEP; answer 14 a: Auto takes the map
    of the ARCEP where it is stored, the calculation elsewhere, and says which one it shows here), the operator, the
    use, the antennas, the legend, the source."""
    arcep = mode == 2
    words = WORDS_ARCEP if arcep else WORDS
    items = [(swatch_css(f, h, th["dark"]), w) for (f, h), w in zip(LEG_A, words)]
    src = ("Carte de l'ARCEP (Mon Réseau Mobile, 2e trimestre 2026), simulée par les opérateurs." if arcep else
           "Calculé d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une estimation, pas une "
           "mesure.")
    blocks = [
        lambda y: (label(y, "Mode", th) + segmented(y + 63, MODES, mode, th) +
                   (T(43, y + 210, here, "body_s", th["onv"]) if mode == 0 else ""), mode_height(mode)),
        lambda y: (label(y, "Opérateur", th) + chip(42, y + 63, "sim_card", op_label, th), 168),
        lambda y: (label(y, "Usage", th) + segmented(y + 63, ["Appels et SMS", "Internet"], 0, th), 189),
        lambda y: (switch_row(y, "Antennes sur la carte", "À partir du zoom 13", antennas_on, th), 147),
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
         "Choix 1 a (un calque, deux modes), 3 a (l'opérateur de la carte SIM), 7 a (rien ne se télécharge ni ne se "
         "calcule seul ; « Calculer ici » dit le poids) et 14 a (la carte de l'ARCEP là où elle est enregistrée, le "
         "calcul ailleurs : le mode « Auto »). La fiche d'un calque, prise à la fiche réelle sans la carte de sa "
         "capture (qui montrait le SCAN 25), avec <b>une ligne de plus</b>, « Réseau affiché », qui ouvre un panneau "
         "comme « Conditions d'affichage ». État, opacité, conditions, couleurs, ordre et « Plus » sont ceux de toutes "
         "les fiches.")
    capfig("fiche-calque-sombre.jpg", [NOW_D], "La fiche d'un calque aujourd'hui (thème sombre ; la fiche claire "
           "montrait le SCAN 25 : elle est sortie du dépôt, son interface sert ci-dessous).", cr=credit("osm_ign"))
    capfig("fiche-calque-plus-sombre.jpg", [NOW_D], "« Plus » : Détails, Forcer la mise à jour, Ne plus afficher les "
           "autres, Ne plus afficher.", cr=credit("osm_ign"))
    net_row = ("cell_tower", "Réseau affiché", ["Auto · calculé ici · Free · appels et SMS",
                                                "Antennes ANFR du 03/12/2026"])
    sheet, top = layer_sheet(UI_SHEET, LIGHT, [net_row], "Réseau mobile", "Couverture · 4e carte sur 5",
                             AS + "vignette-reseau.png", "Actif au zoom 16", "Visible à tous les zooms", 1.0,
                             "Tous les zooms · toutes altitudes", "4e sur 5", colors_sub="Produit · couleurs d'origine")
    fig("04-fiche-reseau-A", [reco("Choix 1 a, 3 a, 14 a")],
        "Dans le favori « Couverture » (images 14), la fiche du calque « Réseau mobile », 4e carte sur 5 : sa ligne "
        "« Réseau affiché » résume le mode (« Auto · calculé ici »), l'opérateur et l'usage, puis la date des données "
        "(« Antennes ANFR du 03/12/2026 ») ; « Couleurs » dit le mode de fusion <b>« Produit »</b>, qui garde les noms "
        "de la carte foncés (rapport § 12, D9) ; le reste est la fiche de tout calque (opacité à 100 % : la palette est "
        "déjà pâle).", couverture_map(COUV, sheet_top=top) + sheet, cr=credit("couverture"))
    blocks = net_blocks(0)
    bar = panel_top(blocks) - 237
    over = antennas(bar, base=CHAM) + legend_pill(PILL_CH)
    panel, top = bottom_panel(CHAM, "Réseau affiché", "Réseau mobile", blocks, over=over)
    fig("04-reseau-affiche", [reco("Choix 1 a, 14 a")],
        "Le panneau, sur le modèle de « Conditions d'affichage », ici avec le seul calque « Réseau mobile » sur "
        "OpenStreetMap : <b>Mode Auto / Calculé / Carte ARCEP</b>. « Auto », d'office, montre la carte de l'ARCEP là "
        "où elle est enregistrée et le calcul ailleurs, et dit lequel il montre ici (choix 14 a) ; « Calculé » et "
        "« Carte ARCEP » le forcent. Puis l'opérateur (choix 3 a), l'usage, les antennes (allumées ici : disque "
        "turquoise s'il porte Free, gris sinon), la légende, la source. La carte reste visible au-dessus.", panel,
        cr=credit("osm", "net"))
    tiles = CW["chamonix"]["arcep_tiles_z12"]
    arcep_card = lambda y: alert_card(y, "download", "Pas de carte de l'ARCEP ici",  # noqa: E731
                                      ["Elle s'enregistre avec les zones hors ligne ;",
                                       f"pour cet écran : {tiles} tuile, ≈ 40 Ko."], [("filled", "Télécharger")])
    panel, top = bottom_panel(CPE, "Réseau affiché", "Réseau mobile",
                              net_blocks(2, antennas_on=False, card=arcep_card), over=legend_pill(PILL_CH))
    fig("04-reseau-affiche-arcep", [reco("Choix 7 a · mode Carte ARCEP")],
        "« Carte ARCEP » choisi à la main hors zone enregistrée : rien ne se télécharge tout seul (choix 7 a), rien "
        "n'est dessiné. « Télécharger » prend la tuile de l'écran (un carré de 6,8 km au zoom 12, cases de 27 m) avec "
        "<b>ses 10 couches</b> (4 opérateurs et « Tous les réseaux », chacun pour les appels et pour Internet) : 3,0 à "
        "4,6 Ko par couche, ≈ 39 Ko pour les 10, mesuré sur les classes du calcul (rapport § 4.5 ; la carte de "
        "l'ARCEP, plus lisse, pèsera moins). Ensuite, le dessin est celui du calcul (choix 2 a), avec les mots de "
        "l'ARCEP (« très bonne » à « aucune »). Les antennes se cachent dans ce mode.", panel, cr=credit("osm"))
    items = [("check", "Free · votre carte SIM", True), (None, "Orange", False), (None, "SFR", False),
             (None, "Bouygues Telecom", False), (None, "Tous les réseaux", False)]
    blocks = net_blocks(0)
    chip_top = panel_top(blocks) + 143 + 10.5 + mode_height(0) + 63
    menu_y = chip_top - 10.5 - (42 + 126 * len(items))
    over = antennas(panel_top(blocks) - 237, base=CHAM) + legend_pill(PILL_CH)
    panel, top = bottom_panel(CHAM, "Réseau affiché", "Réseau mobile", blocks, over=over,
                              tail=dropdown(42, menu_y, items, LIGHT, 700))
    fig("04-reseau-operateur", [reco("Choix 3 a")],
        "L'opérateur de la carte SIM d'office (lu sans permission), les autres au choix ; « Tous les réseaux » : là "
        "où l'un d'eux passe, ce qui compte pour le 112.", panel, cr=credit("osm", "net"))
    w = CW["chamonix"]
    calc_card = lambda y: alert_card(y, "cell_tower", "Réseau pas encore calculé ici",  # noqa: E731
                                     ["Altitudes de l'écran et de 30 km autour :",
                                      f"≈ {fr(w['mb'])} Mo, effacées après le calcul."], [("filled", "Calculer ici")])
    calc_row = ("cell_tower", "Réseau affiché", ["Auto · pas encore calculé ici · Free · appels et SMS",
                                                 "Antennes ANFR du 03/12/2026"])
    sheet, top = layer_sheet(UI_SHEET, LIGHT, [calc_row], "Réseau mobile", "1re carte sur 2",
                             AS + "vignette-reseau.png", "Actif au zoom 16", "Visible à tous les zooms", 1.0,
                             "Tous les zooms · toutes altitudes", "1re sur 2", card=calc_card,
                             colors_sub="Produit · couleurs d'origine")
    fig("04-fiche-reseau-calculer-ici", [reco("Choix 7 a")],
        f"Hors des zones enregistrées, rien ne se calcule tout seul. Le calque vient d'être ajouté sur OpenStreetMap : "
        f"la fiche le dit sous l'état, avec le poids réel pour cet écran ({w['tiles']} tuiles d'altitudes, "
        f"{fr(w['mb'])} Mo) ; le point central dit la même chose (image 05-point-central-pas-calcule). Dans une zone "
        f"enregistrée, le calcul se fait au téléchargement de la zone.",
        img(CPE) + legend_pill(PILL_CH) + sheet, cr=credit("osm", "net_thumb"))
    sheet, top = layer_sheet(FICHE_D, DARK, [net_row], "Réseau mobile", "1re carte sur 3",
                             AS + "vignette-reseau.png", "Actif au zoom 7", "Visible à tous les zooms", 1.0,
                             "Tous les zooms · toutes altitudes", "1re sur 3", colors_sub="Produit · couleurs d'origine")
    menu = crop(461, 1420, 586, 548, PLUS_D, 461, 1420, "border-radius:10.5px;box-shadow:0 3px 12px rgba(0,0,0,.45)")
    fig("04-plus-donnees", [reco("« Plus »")],
        "« Plus » d'un calque de données : <b>le menu réel, inchangé</b>. « Détails » y dit les sources, leurs dates "
        "et leurs licences (spec § 5.5 pour Biodiv'Sports) ; « Forcer la mise à jour » reprend les données "
        "(antennes, cartes de l'ARCEP, zones) et refait le calcul.", img(PLUS_D) + sheet + menu, dark=True,
        cr=credit("osm_ign", "net_thumb"))


# ================================================================ 05: at the point central (Q 7, Q 10)
MPC = CAPS + "menu-point-central.jpg"
AM = AS + f"alpe-menu-{OP}-A.jpg"  # the same capture with the network computed under the menu
PILL_AM = 332  # under the three boxes of menu-point-central.jpg (the third one mostly under the menu)
TONAL = "#e2eced"


def centre_menu(net_text, menu_items=None):
    """The menu of the point central of menu-point-central.jpg (CenterQuickMenu), with the line of the network at the
    point in its tonal block (answer 10 b: the line alone, a tap opens its options, as « DD ▾ »): the block grows by a
    line of bodyMedium (52.5 px) and the menu upwards; its bottom and its pointer stay above the centre ring. The
    coordinates, the relief, the three rows and Copier / Partager / Ouvrir avec are cut out of the capture.
    menu_items: the options of the line, open under it (the DropdownMenu of pastille-coordonnees-menu.jpg)."""
    up = 52.5
    top, blk = 232 - up, 250 - up
    s = box(120, top, 839, 1093 - top, "#fffeff", 42, "box-shadow:0 3px 14px rgba(0,0,0,.3)")
    s += svg('<polygon points="509,1090 573,1090 541,1113" fill="#fffeff"/>')
    s += box(141, blk, 797, 211 + up, TONAL, 31.5)
    s += crop(160, blk + 40, 770, 75, MPC, 160, 290) + crop(160, blk + 130, 480, 65, MPC, 160, 380)
    s += icon(196, blk + 212.5, "cell_tower", 47, C["on_v"])
    sz, ls, wt = ST["body_m"]
    s += (f'<div class="flow" style="left:240.75px;top:{blk + 190.4}px"><div class="row">'
          f'<span style="font-size:{sz}px;letter-spacing:{ls}px;color:{C["on_v"]}">{e(net_text)}</span>'
          f'<span class="ms" style="font-size:47px;width:47px;color:{C["on_v"]}">arrow_drop_down</span></div></div>')
    s += crop(120, 461, 839, 442, MPC, 120, 461)
    s += crop(120, 903, 839, 190, MPC, 120, 903, "border-radius:0 0 42px 42px")
    if menu_items:
        s += dropdown(200, blk + 211 + up - 8, menu_items, LIGHT, 700)
    return s


def figs_point_central():
    band("7, 10", "Au point central : la ligne du réseau et ses options (écran nouveau, à valider)",
         "Choix 10 b, avec la note de l'utilisateur : « b, la ligne du réseau seule — cliquable pour plus d'option "
         "comme réseau le plus proche ». Le menu réel du point central (appui sur l'anneau du centre), à L'Alpe d'Huez, "
         "sur OpenStreetMap avec le réseau calculé : la station est couverte, Free et tous les réseaux y sont « bon ». "
         "<b>Choix faits ici, à valider</b> : la ligne dans le bloc du haut, sous le relief, avec ▾ comme « DD ▾ » "
         "(pas de rangée de plus) ; ses trois options : « Réseau le plus proche », <b>« Tous les opérateurs ici »</b> "
         "(une ligne par opérateur, au lieu de l'opérateur choisi et de tous les réseaux) et « Réseau affiché… » (le "
         "panneau du calque) ; avant tout calcul, « Réseau pas encore calculé ici » et « Calculer ici » avec le poids.")
    capfig("menu-point-central.jpg", [NOW], "Le menu aujourd'hui : coordonnées « DD ▾ », relief, trois lignes, Copier / "
           "Partager / Ouvrir avec.", cr=credit("osm"))
    base = img(AM) + legend_pill(PILL_AM)
    net = "Free : bon · tous les réseaux : bon"
    fig("05-point-central-ligne", [reco("Note 10 · à valider")],
        "Une ligne de plus dans le bloc du haut, sous le relief : le réseau <b>au point central</b> (l'opérateur "
        "choisi, puis tous les réseaux), avec ▾ : elle s'ouvre comme « DD ▾ ». Pas de rangée de plus dans le menu.",
        base + centre_menu(net), cr=credit("osm", "net"))
    items = [("near_me", "Réseau le plus proche", False), ("signal_cellular_alt", "Tous les opérateurs ici", False),
             ("tune", "Réseau affiché…", False)]
    n = CEN["nearest"]
    fig("05-point-central-options", [reco("Note 10 · options · à valider")],
        f"Un appui sur la ligne ouvre ses options. <b>Réseau le plus proche</b> cherche, à partir du point central "
        f"(pas de la position GPS), la case la plus proche où l'opérateur passe au moins « moyen », et lance « Aller "
        f"vers » sur elle (le guidage existant) ; ici, à L'Alpe d'Huez, c'est le point même : « Bon ici ». Au-dessus "
        f"d'Argentière, où le calcul donne Free faible au centre, la case trouvée est à {n['metres']} m, cap "
        f"{n['bearing']}° NE, +{n['elev'] - CEN['elev']} m. <b>Tous les opérateurs ici</b> remplace la ligne par une "
        f"ligne par opérateur (« Orange : bon », « SFR : bon », « Bouygues Telecom : bon », « Free : bon »). "
        f"<b>Réseau affiché…</b> ouvre le panneau du calque (image 04-reseau-affiche).",
        base + centre_menu(net, items), cr=credit("osm", "net"))
    w = CW["alpemenu"]
    calc = [("calculate", f"Calculer ici · ≈ {fr(w['mb'])} Mo", False), ("tune", "Réseau affiché…", False)]
    fig("05-point-central-pas-calcule", [reco("Note 10 · à valider"), reco("Choix 7 a · pas encore calculé")],
        f"Le même endroit avant tout calcul (le calque est dans la pile, rien n'est dessiné). La ligne dit « Réseau pas "
        f"encore calculé ici » ; ses options proposent <b>Calculer ici</b>, avec le poids : les altitudes de l'écran et "
        f"de 30 km autour ({w['tiles']} tuiles, {fr(w['mb'])} Mo), effacées après le calcul. Ensuite, le menu devient "
        f"celui de l'image 05-point-central-ligne.",
        img(MPC) + legend_pill(PILL_AM) + centre_menu("Réseau pas encore calculé ici", calc), cr=credit("osm"))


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
    over = img(AS + f"midi-fiche-{OP}-A.jpg") + veiled(antenna_marker(a) + legend_pill(PILL_SHEET))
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
    fig("06-fiche-antenne", [reco("Proposé")],
        "La fiche d'un waypoint, avec un disque turquoise et l'icône de l'antenne. La description dit ce que publie "
        "l'ANFR : opérateurs et générations, <b>hauteur 21 m</b> (celle du support), secteurs, puis en petit les dates "
        "de mise en service, le numéro du support et la date du fichier, coupés à la largeur de la fiche. Distance et "
        "cap depuis la position, « Aller vers ce point » et « Alerte de proximité » restent ; « Modifier » devient "
        "<b>« Créer un waypoint »</b> (une antenne de l'ANFR ne se modifie pas).", over + s, cr=credit("osm", "net"))


def zones_thumb(x, y, size=149, dark=False):
    """The thumbnail of the quiet layer (MapThumbnail): the invented zones on the grey the app lays under every
    thumbnail, which shows where a layer draws nothing (MaterialTheme.toolMap.tile: #E2ECEF light, #213842 dark,
    Theme.kt; #E2ECEE and #213742 under Traces_ski_yeti_api in the JPEG of cartes-disponibles-calques*.jpg), its
    corners of 8 dp."""
    vb = "180 760 640 640"
    ground = "#213842" if dark else "#e2ecef"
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
         "Choix 5 a (le mois en cours, réglable), 12 a (l'alerte, en option, éteinte d'office) et 15 b (publier en "
         "citant la source). Même fiche que tout calque, avec « Zones affichées », sur la carte OpenStreetMap de "
         "Chamonix au 1:42 071 ; la fiche d'une zone est celle d'un waypoint (fiche-waypoint.jpg : waypoint de L'Alpe "
         "d'Huez à 112,0 km, cap 211°, de la position de la capture, retrouvée à 45.95787, 6.80499, à 6,3 km au "
         "nord-ouest du centre de Chamonix : rapport § 13, point 6). Zones <b>inventées</b>.")
    zrow = ("pets", "Zones affichées", ["Toutes les pratiques · décembre · alerte éteinte",
                                        "Données Biodiv'Sports du 08/12/2026"])
    sheet, top = layer_sheet(UI_SHEET, LIGHT, [zrow], "Zones de quiétude de la faune", "1re carte sur 2",
                             None, "Actif au zoom 15", "Visible à tous les zooms", 1.0,
                             "Tous les zooms · toutes altitudes", "1re sur 2")
    clip = clip_with(CHROME["carte"], RING, pill_rect(PILL_42), ("rect", 32, top, 1047, 2400, 42))
    fig("08-fiche-calque-quietude", [reco("Choix 5 a")],
        "La fiche du calque : les mêmes lignes que toutes les fiches (état, opacité, conditions, couleurs, ordre, "
        "« Plus »), et « Zones affichées », avec la date des données (« Données Biodiv'Sports du 08/12/2026 »).",
        img(CARTE) + zones_svg(Z42, clip=clip) + legend_pill(PILL_42) + sheet, cr=credit("osm", "zones"))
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

    items = [(SQ_ACTIVE, "en vigueur"), (SQ_OFF, "autre saison"), (SQ_RULE, "règle")]
    blocks = [
        lambda y: (label(y, "Mois", LIGHT) + chip(42, y + 63, "calendar_month", "Décembre (ce mois-ci)", LIGHT), 168),
        lambda y: (label(y, "Pratiques", LIGHT) + chips(y + 63), 63 + 105 + 84 + 21),
        lambda y: (switch_row(y, "Alerte à l'entrée d'une zone", from_settings, False, LIGHT), 147),
        lambda y: (legend_row(42, y + 21, items, LIGHT), 88),
        lambda y: (T(43, y + 52.5, "Données Biodiv'Sports du 08/12/2026 (LPO Auvergne-Rhône-Alpes) et réserves de "
                     "l'INPN ; enregistrées avec les zones hors ligne.", "body_s", LIGHT["onv"], w=994, lh=42), 157.5),
    ]
    bar = panel_top(blocks) - 237
    over2 = zones_svg(Z42, clip=clip_with(CHROME["carte"][:3], RING, pill_rect(PILL_42),
                                          ("rect", 0, bar, 1080, 2400, 0))) + legend_pill(PILL_42)
    panel, top = bottom_panel(CARTE, "Zones affichées", "Zones de quiétude de la faune", blocks, over=over2)
    fig("08-zones-affichees", [reco("Choix 5 a, 12 a")],
        "Le panneau « Zones affichées » : le <b>mois</b> (ce mois-ci d'office, un autre pour préparer une sortie), les "
        "<b>pratiques</b> (« Toutes » d'office), l'<b>alerte</b> à l'entrée d'une zone (éteinte d'office ; vibration "
        "et son suivent Réglages ▸ Alertes), la légende, la source et sa date.", panel, cr=credit("osm", "zones"))
    z = R["alpe_zone"]
    capfig("fiche-waypoint.jpg", [NOW], "La fiche d'un waypoint aujourd'hui (L'Alpe d'Huez, position à 112,0 km) : "
           "le modèle de la fiche d'une zone.", cr=credit("osm"))
    sheet, up = zone_sheet()
    over = img(WPT) + veiled(zones_svg([z]) + legend_pill(PILL_SHEET))
    fig("08-fiche-zone", [reco("Choix 15 b")],
        "Un appui sur une zone : la fiche d'un waypoint, distance et cap <b>jusqu'au bord le plus proche</b> (111,5 km, "
        "211° : la position de la capture est loin) ; quand la position est <b>dans</b> la zone, la fiche dit « Vous "
        "êtes dans cette zone » à leur place. Puis la période, <b>en vert comme la zone sur la carte</b> (décembre "
        "marqué), les pratiques concernées, le texte de Biodiv'Sports, et la source : la structure qui a saisi la "
        "zone, puis « Données Biodiv'Sports du 08/12/2026 » (choix 15 b, crédit complet : spec § 5.5). Ni « Aller vers "
        "ce point » ni tuiles : une zone à préserver ne se rejoint pas ; la fiche "
        f"monte de {up} px pour tout montrer.", over + sheet, cr=credit("osm", "zone_sheet"))
    sheet, _ = zone_sheet(menu=True)
    fig("08-fiche-zone-menu", [reco("⋮ de la zone")],
        "Son ⋮, ouvert vers le haut comme celui d'un waypoint : « <b>Page de la zone</b> » ouvre la page de la zone sur "
        "le site de Biodiv'Sports (en ligne). C'est le lien du message proposé à Biodiv'Sports (rapport § 2.4).",
        over + sheet, cr=credit("osm", "zone_sheet"))


# ================================================================ 12: alert when entering a zone (Q 12)
def figs_alert():
    band("12", "Alerte à l'entrée d'une zone de quiétude active",
         "Choix 12 a : une option de la fiche du calque, éteinte d'office (image 08-zones-affichees). Pendant "
         "l'enregistrement ou le suivi d'une trace, l'entrée dans une zone active donne <b>le bandeau des alertes "
         "existant</b> (celui de l'arrivée en fin de trace), sous les boîtes, avec « Compris » ; vibration et son "
         "suivent Réglages ▸ Alertes. L'aperçu de ce bandeau était dessiné sur le SCAN 25 : il est retiré, et une "
         "capture d'un enregistrement dans une zone, sur OpenStreetMap, est demandée à la session principale "
         "(rapport § 15.4) ; le texte du bandeau est dans la spec (§ 5.4).")
    capfig("alerte-bandeau.jpg", [NOW], "Le bandeau d'alerte réel (« Arrivée », « Compris ») sous les boîtes, au-dessus "
           "du suivi de trace : le modèle du bandeau « Zone de quiétude ».", cr=credit("osm"))
    capfig("reglages-alertes.jpg", [NOW], "Réglages ▸ Alertes : proximité, écart de trace, <b>Vibration</b> et <b>Son</b>, "
           "communs à toutes les alertes.")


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
         "Choix 6 a (une alerte avec « Éviter »). Le panneau « Itinéraire » réel quand BRouter suit les chemins (profil "
         "« Randonnée », deux étapes A et B), sur la carte OpenStreetMap de Chamonix de itineraire-vide.jpg, avec le "
         "réseau et une zone de quiétude <b>inventée</b> de chamois au bord du Chemin de la Pierre à Ruskin. Les "
         "chiffres de l'itinéraire remplacent les boîtes en haut, comme aujourd'hui. Longueurs, dénivelés et temps "
         "calculés sur le relief, au mètre comme l'application (BRouter n'est pas sur l'émulateur). <b>Ces deux images "
         "sont d'avant le choix 9 a</b> : sous les chiffres, la seule pastille « Légende » prend la place des deux "
         "pastilles de légende ; plus courte, elle remonte le viseur, qui se met à mi-chemin entre elle et le panneau, "
         "et la carte avec lui. Les refaire demande la carte au-dessous du panneau de la capture : une capture de "
         "l'éditeur avec BRouter est demandée à la session principale (rapport § 15.4).")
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
        ("09-itineraire-A", [reco("Choix 6 a")], r, line_r, "2 étapes",
         ("pets", "Traverse 1 zone de quiétude active", traverse, [("filled", "Éviter"), ("text", "Voir")]), (),
         f"L'itinéraire traverse la zone de chamois sur {crossed} m. Sous « Suivre les chemins », l'encart sable des "
         f"alertes de la page Partage le dit, avec <b>Éviter</b> et <b>Voir</b> (cadre la carte sur la zone). Le "
         f"calque n'a pas besoin d'être visible. Sous les chiffres, les deux pastilles d'avant le choix 9 a."),
        ("09-itineraire-A-evite", [reco("Choix 6 a · après « Éviter »")], d, line_d, "2 étapes · 1 zone évitée",
         ("pets", "Évite 1 zone de quiétude", detour, [("filled", "Voir")]), ("c1",),
         f"Après « Éviter » : la zone devient une <b>zone à éviter de l'itinéraire</b>, la même que celle "
         f"d'Outils ▸ Éviter une zone (rouge pâle, bord pointillé, sens interdit), à son contour, sans poignée de "
         f"taille. BRouter passe par la piste à l'est : {d['length_m']} m, {d['duration']}. Le viseur est hors de la "
         f"zone : la rangée BRouter reste ; viseur dedans, la zone prend un bord plein et la tuile « Retirer la "
         f"zone » remplace « Ajouter ici », sans la consigne de la poignée (spec § 5.4)."),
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
         "Choix 11 a (le dire, « sans réseau »). La page réelle Position ▸ <b>Partage de position</b>, avec trois "
         "membres <b>inventés</b> et le serveur "
         "joignable (sur la capture il était injoignable : chacun y serait alors « Synchronisation perdue »). Les "
         "mots d'état sont ceux de l'application : « En ligne », « Synchronisation perdue » (silence de moins de 10 min), "
         "« Hors ligne » (plus long).")
    capfig("partage-groupe-serveur-injoignable.jpg", [NOW],
           "La page aujourd'hui, seul dans le groupe, serveur injoignable : « Serveur injoignable (réseau coupé ?) » "
           "parle du réseau <b>de ce téléphone</b>.")
    for name, tags, flag, caption in [
        ("11-membre-sans-reseau", [reco("Choix 11 a")], "Dernière position sans réseau (calcul)",
         "Sous Bruno, « Hors ligne » depuis 47 minutes, une ligne dit <b>pourquoi, probablement</b> : sa dernière "
         "position tombe là où aucun réseau ne passe (calcul « Tous les réseaux »). « Hors ligne » ne dit que le "
         "silence ; « Serveur injoignable » parle de ce téléphone. Chloé, silencieuse depuis 4 minutes mais là où le "
         "réseau passe, n'a rien."),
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
# Colours sampled on the two captures; places measured on them (the edges of the cards, 2026-12-09): the IGN header
# starts at the bottom of the OpenStreetMap card (« ign »: its chevron is cut out for the new group), « Autres cartes »
# from the bottom of the IGN card to the bottom of its own card (« other »: « Données ouvertes » takes its place, it
# comes down), the ⋮ of the first row centred at y 701 (« dots »).
CDC = {False: dict(page="#f1f5f6", card="#ffffff", title="#17333e", attr="#515c60", on="#121b20", onv="#555f62",
                   div="#d6dde0", ign=1002, other=(1349, 1654), dots=701),
       True: dict(page="#0c191f", card="#11222a", title="#8dd6d2", attr="#afbdc4", on="#deeaef", onv="#aabbc3",
                  div="#2e4249", ign=800, other=(1147, 1452), dots=701)}
# A group header (GroupHeader: 14 dp above, the title in titleSmall, its credit, 6 dp under) with one line of credit
# (« © IGN · data.geopf.fr »): 148 px from the bottom of the card above to the top of its own, 42 px more a line.
CD_HDR = 148
# The list (LazyColumn) runs from under the segmented buttons (12 dp, their 48 dp, 4 dp: y 400) to the gesture bar
# (y 2337); what it scrolls goes under both.
LIST_TOP, LIST_END = 400, 2337


def net_thumb(dark):
    """The thumbnail of the network layer: its tile, the colours of its classes, which cover the whole square (the grey
    under a thumbnail never shows): the same in both themes."""
    return lambda x, y: img(AS + "vignette-reseau.png", x, y, 126, 126, "border-radius:21px")


def catalog_row(top, thumb, title, lines, dark, sub="Zooms 0 à 19", note=None):
    """A row of the catalogue (AvailableMapsScreen.MapRow) of a layer not added yet: thumbnail of 48 dp, name in
    bodyLarge on one or two lines, its zooms, the switch off and ⋮. No « … sur l'appareil » line, nothing being
    stored; `note` takes its place for a layer computed on the phone, which never has a weight (« Calculée sur le
    téléphone », spec of p41-pente-zone § 5.6). Sizes of Compose in pixels: 10 dp above and under (26 px), the
    thumbnail of 126 px and the column (63 px a line of title, 42 px a line under it) centred on each other: 178 px
    for a title and its zooms, 199 px with a third line, as SnowBase Map on the capture (title baseline 71 px under
    the top of its row, the next lines 48 and 42 px lower)."""
    c = CDC[dark]
    col = 63 * lines + 42 * (2 if note else 1)
    inner = max(126, col)
    col_top = top + 26 + (inner - col) / 2
    mid = top + 26 + inner / 2
    s = thumb(74, mid - 63)
    base = col_top + 45
    s += T(232, base, title, "row_title", c["on"], w=469, lh=63)
    base += 63 * (lines - 1) + 48
    s += T(233, base, sub, "body_s", c["onv"])
    if note:
        s += T(233, base + 42, note, "body_s", c["onv"])
    s += crop(732, mid - 42, 137, 84, CD[True], 732, 659) if dark else switch(732, mid - 42, False)
    s += crop(935, mid - 30, 60, 60, CD[dark], 935, c["dots"] - 30)
    return s, inner + 52


# The light capture was taken with « Rando Hiver » on the SCAN 25: its bar says « Fond : IGN SCAN 25 Touristique ·
# 4 calques ». On the previews, which are all on OpenStreetMap, it says « Fond : OpenStreetMap · 4 calques »: the
# word « OpenStreetMap » of the dark capture (« Fond : OpenStreetMap · 1 calque », same place and font), its bar and
# its text mapped linearly, channel by channel, to those of the light one (colours sampled on both captures: bar,
# and the mean of the brightest 1 % of the subtitle), then « · 4 calques » of the light capture moved left after it
# (both « · » at x 485).
HDR_DARK, HDR_LIGHT = ((19, 52, 67), (183, 208, 219)), ((22, 58, 74), (202, 223, 235))


def osm_subtitle():
    fn = ""
    for ch, bd, fd, bl, fl in zip("RGB", *HDR_DARK, *HDR_LIGHT):
        k = (fl - bl) / (fd - bd)
        fn += f'<feFunc{ch} type="linear" slope="{k:.4f}" intercept="{(bl - k * bd) / 255:.4f}"/>'
    s = svg(f'<defs><filter id="d2l" color-interpolation-filters="sRGB"><feComponentTransfer>{fn}'
            f'</feComponentTransfer></filter></defs>')
    s += box(240, 160, 560, 45, "rgb(22,58,74)")
    s += crop(240, 160, 240, 45, CD[True], 240, 160, "filter:url(#d2l)")
    return s + crop(477, 160, 178, 45, CD[False], 620, 160)


DATA_CREDIT = "ANFR · ARCEP · Biodiv'Sports · dessinées par ToolMap"


def catalog(dark, rows, credit=(DATA_CREDIT,), scroll=0):
    """« Cartes disponibles ▸ Calques » as captured, with the group « Données ouvertes » after the IGN group: header
    (title, its sources on one line or more, chevron; no size, nothing being stored), a card of rows (catalog_row:
    thumbnail, title, lines of the title, zooms[, the line of a computed layer]); « Autres cartes » comes down under
    it. The list is scrolled up by `scroll` px: what leaves it goes under the segmented buttons, and its bottom
    stops at the gesture bar; the floating button stays over it (the list scrolls under the button, as any long
    list)."""
    c, src = CDC[dark], CD[dark]
    o_top, o_end = c["other"]
    lst = crop(0, LIST_TOP, 1080, o_top - LIST_TOP, src)  # the groups OpenStreetMap and IGN, as captured
    # x 47: the stem of its « D » starts at x 50 of the capture, as the stem of the « F » of « France » (D21)
    lst += T(47, o_top + 74, "Données ouvertes", "title_s", c["title"])
    for i, line in enumerate(credit):  # 42 px apart, as the two lines of the credit of the OpenStreetMap group
        lst += T(47, o_top + 119 + 42 * i, line, "body_s", c["attr"])
    # the size and the chevron are centred on the header: 21 px lower per line of credit (as for OpenStreetMap)
    lst += crop(990, o_top + 65 + 21 * (len(credit) - 1), 45, 35, src, 990, c["ign"] + 65)
    top = y = o_top + CD_HDR + 42 * (len(credit) - 1)
    parts = []
    for k, (thumb, title, lines, *more) in enumerate(rows):
        if k:  # the divider of a row (1 dp: 3 px), above it
            parts.append(box(42, y, 996, 3, c["div"]))
            y += 3
        r, h = catalog_row(y, thumb, title, lines, dark, *more)
        parts.append(r)
        y += h
    lst += box(42, top, 996, y - top, c["card"], 31.5) + "".join(parts)
    lst += crop(0, y, 1080, o_end - o_top, src, 0, o_top)
    # the list, cut out between the segmented buttons and the gesture bar, its content in the screen's coordinates
    inner = box(0, -LIST_TOP - scroll, 1080, 2400 + scroll, inner=lst)
    s = img(src) + ("" if dark else osm_subtitle())
    s += box(0, LIST_TOP, 1080, LIST_END - LIST_TOP, c["page"], extra="overflow:hidden", inner=inner)
    return s + crop(563, 2148, 475, 147, src, 563, 2148, "border-radius:42px;box-shadow:0 4px 10px rgba(0,0,0,.28)")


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
# question 21 A: the list scrolled by a row, the top of the thumbnail of Traces_ski_yeti_api still shows under
# « Autres cartes »; the two layers of the other sessions are drawn on white, as in the rows of the favourite
# (compose_captures.py). Their sources without the name of the layer again (« « Risque d'avalanche » : bulletin… »).
AVAL_SRC = AVAL.split(" : ", 1)[1]
SUN_SRC = "le " + SUN.removeprefix("ombre du soleil du ")
VIGN_ONE = (f"Vignettes : {_TH_SNOW}, {_TH_REST} ; {_NEW} ; « Risque d'avalanche » : {AVAL_SRC} ; « Ombre du "
            f"soleil » : {SUN_SRC}.")


def figs_available():
    band("8, 1, 21", "Où l'on ajoute ces calques : « Cartes disponibles »",
         "Choix 8 a (un groupe « Données ouvertes ») et 1 a (un calque « Réseau mobile », deux modes). La vraie page "
         "« Cartes disponibles ▸ Calques ». Le groupe nouveau <b>« Données ouvertes »</b> vient après les cartes IGN, "
         "ses lignes faites comme les autres : vignette, nom, zooms, interrupteur, ⋮. Les interrupteurs sont éteints "
         "(rien n'est encore dans la pile) : l'en-tête garde son compte de calques allumés. « Autres cartes » descend "
         "d'autant ; la liste défile, le bouton flottant reste. <b>Question 21 : un groupe ou deux.</b> La session "
         "p41-pente-zone range sa couche « Risque d'avalanche » dans un groupe nouveau « Calculées par ToolMap » (sa "
         "spec § 5.6, son aperçu 17-catalogue) ; la session p41-relief ne met l'ombre dans aucun groupe (son calque "
         "vient avec l'outil « Soleil et vue » et, hors de l'outil, avec le favori « Couverture »). Proposé ici : "
         "l'ombre a aussi sa ligne au catalogue, sous le nom proposé « Ombre du soleil » (votre note 9 ; à accorder "
         "avec p41-relief), pour la remettre dans une pile d'où on l'a ôtée. <b>A</b> (recommandé) : un seul groupe, "
         "« Données ouvertes », pour les quatre calques (image 02-cartes-disponibles-un-groupe) ; <b>B</b> : deux "
         "groupes, « Données ouvertes » pour le réseau et les zones (image 02-cartes-disponibles-A) et « Calculées par "
         "ToolMap » pour le risque et l'ombre (image 17-catalogue de p41-pente-zone, où l'ombre viendrait sous le "
         "risque). Pourquoi A : un groupe de moins à ouvrir, quatre calques dessinés de la même façon par ToolMap à "
         "partir de données ouvertes (l'en-tête le dit déjà), et votre mot sur le relief : « il faudra travail sur "
         "les menus pour ne pas encombré les options ».")
    capfig("cartes-disponibles-calques.jpg", [NOW],
           "Aujourd'hui : groupes OpenStreetMap, IGN et « Autres cartes », quatre calques allumés (« 4 calques ») ; "
           "la capture a été prise avec « Rando Hiver » sur le SCAN 25, d'où « Fond : IGN SCAN 25 Touristique ».",
           cr=VIGN_NOW)
    capfig("cartes-disponibles-calques-sombre.jpg", [NOW_D],
           "En thème sombre, sur une installation neuve : IGN Pentes seul allumé (« 1 calque ») ; titres de "
           "groupe sarcelle.", cr=VIGN_NOW_D)
    zones = lambda dark: (lambda x, y: zones_thumb(x, y, 126, dark))  # noqa: E731
    fig("02-cartes-disponibles-A", [reco("Choix 8 a, 1 a"), alt("Q 21 · B")],
        "Deux lignes, « Réseau mobile » (ses modes, Auto, calculé et carte de l'ARCEP, sont dans sa fiche, images 04) "
        "et « Zones de quiétude de la faune ». Les sources sont sous le titre du groupe, comme « © IGN · "
        "data.geopf.fr ». Pas de poids à droite du groupe ni de ligne « … sur l'appareil » tant que rien n'est "
        "stocké, comme l'application le fait déjà. Toujours « 4 calques » : SnowBase, Pistes, IGN Pentes, Traces, "
        "sur OpenStreetMap (« Fond : OpenStreetMap »), comme dans toutes les images. Avec B (question 21), le risque "
        "et l'ombre seraient dans un autre groupe, « Calculées par ToolMap ».",
        catalog(False, [(net_thumb(False), "Réseau mobile", 1), (zones(False), "Zones de quiétude de la faune", 2)]),
        cr=VIGN)
    fig("02-cartes-disponibles-A-sombre", [reco("Thème sombre")],
        "Le même groupe en thème sombre, titre sarcelle comme les autres groupes ; « 1 calque », IGN Pentes.",
        catalog(True, [(net_thumb(True), "Réseau mobile", 1), (zones(True), "Zones de quiétude de la faune", 2)]),
        dark=True, cr=VIGN_D)
    pic = lambda name: (lambda x, y: img(AS + name, x, y, 126, 126, "border-radius:21px"))  # noqa: E731
    on_phone = "Calculée sur le téléphone"
    # scrolled by a row of three lines and its divider (199 + 3 px): the card ends 6 px above the floating button
    fig("02-cartes-disponibles-un-groupe", [reco("Q 21 · A · recommandé")],
        "<b>A</b> : un seul groupe, « Données ouvertes », pour les quatre calques que ToolMap dessine : « Réseau "
        "mobile », « Zones de quiétude de la faune », « Risque d'avalanche » et « Ombre du soleil » (nom proposé). "
        "Sous le titre, toutes leurs sources (ANFR, ARCEP, Biodiv'Sports, Météo-France et le relief de Mapzen), puis "
        "« dessinées par ToolMap ». Le risque garde sa troisième ligne, « Calculée sur le téléphone », comme dans "
        "17-catalogue (p41-pente-zone) et avec B : elle tient la place du poids sur l'appareil, qu'une couche "
        "calculée n'a jamais ; l'ombre, calculée elle aussi, a la même. Zooms 0 à 20 pour le risque, comme dans sa "
        "spec, et ici pour l'ombre, en attendant la sienne. La liste est défilée d'une ligne : « Cartes "
        "OpenStreetMap » est passé sous les onglets, « Ombre du soleil » est entière au-dessus du bouton flottant, "
        "« Autres cartes » passe dessous.",
        catalog(False, [(net_thumb(False), "Réseau mobile", 1), (zones(False), "Zones de quiétude de la faune", 2),
                        (pic("vignette-avalanche.png"), "Risque d'avalanche", 1, "Zooms 0 à 20", on_phone),
                        (pic("vignette-ombre.png"), "Ombre du soleil", 1, "Zooms 0 à 20", on_phone)],
                credit=("ANFR · ARCEP · Biodiv'Sports · Météo-France · relief Mapzen", "dessinées par ToolMap"),
                scroll=202),
        cr=VIGN_ONE)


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
    band("7", "« Enregistrer une zone » : les données partent avec la zone",
         "Choix 7 a : dans une zone enregistrée, tout se fait au téléchargement de la zone. Le vrai panneau sur Chamonix (cadre de 0,96 × 1,05 km), avec ses poignées et l'extérieur voilé. La carte "
         "est celle de la capture, <b>sans le calque de réseau</b> : à cet endroit le réseau n'est pas encore calculé, "
         "c'est le téléchargement de la zone qui le calcule. Le panneau garde sa hauteur : « Cartes » replié, la ligne "
         "nouvelle « Données » dépliée.")
    capfig("enregistrer-zone-cartes-depliees-clair.jpg", [NOW],
           "Aujourd'hui : « 15,1 Mo », « 562 tuiles à télécharger · 44 déjà stockées », zoom maximal à points, "
           "« Cartes » déplié, une ligne par carte (« Zooms … à … (sur …) · … ») et sa barre de zooms.",
           cr=credit("osm_ign"))
    capfig("enregistrer-zone-cartes-depliees-sombre.jpg", [NOW_D], "Le même panneau en thème sombre.",
           cr=credit("osm_ign"))
    fig("10-enregistrer-zone-A", [reco("Choix 7 a")],
        "Sous « Cartes », une ligne <b>« Données »</b> : une ligne par calque de données de la pile, "
        "cochée d'office, écrite comme celle d'une carte (ce qui sera téléchargé, puis le poids), sans barre de "
        "zooms : les données ne dépendent pas du zoom. Le réseau calculé télécharge 37 tuiles d'altitudes (le cadre "
        "au zoom 12, 30 km autour au zoom 11 : 5,3 Mo), les efface après le calcul et garde ≈ 3 Ko de niveaux (10 "
        "couches, pas de 2 dB). Le total compte ce qui sera téléchargé, comme aujourd'hui : 15,1 Mo de cartes et "
        "5,3 Mo d'altitudes. Le fichier des "
        "antennes de France (2,5 Mo) n'y entre pas : il est sur le téléphone depuis l'ajout du calque, hors de toute "
        "zone. La carte reste celle de la capture : rien n'est dessiné tant que le calcul n'est pas fait.",
        zone_screen(False), cr=credit("osm_ign"))
    fig("10-enregistrer-zone-A-sombre", [reco("Thème sombre")], "Le même panneau en thème sombre.",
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


# ================================================================ 14: the favourite « Couverture » (note 8)
MASQUE = CAPS + "cartes-et-calques-calque-masque.jpg"  # « Cartes et calques » on the map of Chamonix, no favourite
COUV_LIST = AS + "couverture-liste-A.jpg"  # the same capture with the layers of the favourite on its map
COUV_LAYERS = [  # the stack of the favourite, from the top: thumbnail (x, y, size) -> html, name
    (lambda x, y, n: img(AS + "vignette-ombre.png", x, y, n, n, "border-radius:21px"), "Ombre du soleil"),
    (lambda x, y, n: zones_thumb(x, y, n), "Zones de quiétude de la faune"),
    (lambda x, y, n: img(AS + "vignette-avalanche.png", x, y, n, n, "border-radius:21px"), "Risque d'avalanche"),
    (lambda x, y, n: img(AS + "vignette-reseau.png", x, y, n, n, "border-radius:21px"), "Réseau mobile"),
    (None, "OpenStreetMap"),
]
# Measured on the capture: the sheet from 1174 (header 168 px, chips, « Du dessus vers le dessous »), rows of 147 px
# (OpenStreetMap: 1716.5 to 1863.5, its name from x 286 on the baseline 1802, the eye from x 848: StackRows.kt,
# bodyMedium, Medium when drawn, one line cut by « … »; the thumbnail of a drawn layer ringed in turquoise: the ring,
# 2 dp of accent #14918C on the shape extraSmall (12 dp), drawn over the picture, from 158 to 252 and 1743 to 1837,
# 36 dp with the padding of 2 dp rounded to 5 px; inside, MapThumbnail of 32 dp, 84 px from 163 and 1748, its corners
# of 8 dp hidden by the ring), « Enregistrer comme favori… » (126 px, not shown when a favourite is applied and
# unchanged), « Cartes disponibles · Hors ligne… » from 1989.5, the bottom at 2135.
ROW_H, OSM_ROW, LIST_FOOT = 147, 1716.5, 1989.5
STACK_RING_X, STACK_RING_DY, STACK_RING = 158, 26.5, 94  # the ring in a row (x, from the top of the row, size)


def favourites_sheet():
    """« Cartes et calques » with the favourite « Couverture » applied: its chip, chosen (secondaryContainer, the
    thumbnail of its cover map, OpenStreetMap: coverOf), the header « Couverture · 5 cartes », five rows (each made of
    the row of OpenStreetMap, its picture and name replaced), no « Enregistrer comme favori… » (the stack is the
    favourite), « Cartes disponibles · Hors ligne… ». The sheet keeps its bottom and grows upwards."""
    n = len(COUV_LAYERS)
    rows_top = LIST_FOOT - n * ROW_H
    up = 1569.5 - rows_top  # the head of the capture (header, chips, label) ends at 1569.5
    top = 1174 - up
    s = box(32, top, 1015, 2135 - top, "#ffffff", 42, "box-shadow:0 2px 10px rgba(0,0,0,.3)")
    s += crop(32, top, 1015, 1569.5 - 1174, MASQUE, 32, 1174, "border-radius:42px 42px 0 0")
    s += box(70, 1248 - up, 560, 84, C["shell"])
    s += T(76, 1278 - up, "Couverture · 5 cartes", "body_s", C["on_shell_v"])
    s += T(76, 1320 - up, "5 dessinées au zoom 16", "body_s", C["on_shell_v"])
    # the chip « Couverture », chosen, after the two chips of the capture (8 dp apart)
    sz, ls, wt = ST["label_l"]
    cy = 1430 - up
    k = 63 / 82  # the picture of the cover map, as the 24 dp circle of the chip
    s += (f'<div class="flow" style="left:725px;top:{cy - 42}px;height:84px;border-radius:21px;background:{C["sec_c"]};'
          f'padding:0 31.5px 0 10.5px;justify-content:center"><div class="row" style="gap:21px">'
          f'<span style="display:inline-block;width:63px;height:63px;border-radius:50%;background:url({MASQUE}) '
          f'{-164 * k:.1f}px {-1749 * k:.1f}px/{1080 * k:.1f}px {2400 * k:.1f}px no-repeat"></span>'
          f'<span style="font-size:{sz}px;letter-spacing:{ls}px;font-weight:{wt};color:{C["on_sec_c"]}">Couverture'
          f'</span></div></div>')
    for i, (thumb, name) in enumerate(COUV_LAYERS):
        y = rows_top + i * ROW_H
        s += crop(32, y, 1015, ROW_H, MASQUE, 32, OSM_ROW)
        if thumb:
            # the ring and the picture of OpenStreetMap wiped, the thumbnail of the layer, then the ring over it
            rx, ry, rs = STACK_RING_X, y + STACK_RING_DY, STACK_RING
            s += box(rx - 2, ry - 2, rs + 4, rs + 4, "#ffffff")
            s += thumb(rx + 5, ry + 5, 84)
            s += box(rx, ry, rs, rs, "transparent", 31.5, "border:5.25px solid #14918c")
            s += box(280, y + 40, 600, 70, "#ffffff")
            s += T(286, y + 85.5, name, "body_m", C["on"], weight=500, w=546,
                   extra="white-space:nowrap;overflow:hidden;text-overflow:ellipsis")
    s += crop(32, LIST_FOOT, 1015, 2135 - LIST_FOOT, MASQUE, 32, LIST_FOOT, "border-radius:0 0 42px 42px")
    return s, top


# the short credits name the copyrights of the visible layers from the bottom of the stack up, each name once
# (Credits.short, MapScreen): so they follow the order of question 20
COUV_CREDITS = "© OSM · ANFR · Météo-France · Mapzen · Biodiv'Sports"
COUV_CREDITS_B = "© OSM · ANFR · Biodiv'Sports · Météo-France · Mapzen"
COUV_TABLE = """<table class="fav"><caption>Le favori « Couverture », du dessus vers le dessous de la pile, dans l'ordre
proposé (question 20, A)</caption>
<tr><th>Calque</th><th>Données et réglages</th><th>Opacité, couleurs</th><th>Conditions d'affichage</th></tr>
<tr><td>Ombre du soleil (nom proposé ; le « calque du soleil » de la session p41-relief)</td><td>relief Mapzen ;
l'ombre de maintenant, à l'heure du téléphone, recalculée tous les 5 minutes, et le soleil de face avec elle
(question 17) ; au-dessus de tout (votre réponse 9 b à la session relief)</td>
<td>100 %, Normal ; ombre #23395B à 46 %, soleil de face #F5B041 jusqu'à 34 %</td><td>celles de sa spec</td></tr>
<tr><td>Zones de quiétude de la faune</td><td>Biodiv'Sports ; le mois en cours, toutes les pratiques, alerte à
l'entrée éteinte (choix 4 a, 5 a, 12 a)</td><td>100 %, Normal</td><td>tous les zooms, toutes altitudes</td></tr>
<tr><td>Risque d'avalanche (session p41-pente-zone)</td><td>bulletin de Météo-France du massif, relief Mapzen ; pentes
de 30° et plus (réglable de 25° à 35°)</td><td>100 %, Normal ; 78 % sur les versants du bulletin, 30 % ailleurs</td><td>tous les zooms
(pentes dès le zoom 12, massifs teintés en dessous)</td></tr>
<tr><td>Réseau mobile</td><td>Auto (carte de l'ARCEP si enregistrée, calcul sinon), opérateur de la carte SIM, appels
et SMS, antennes sur la carte (choix 1 a, 3 a, 14 a)</td><td>100 %, Produit</td><td>tous les zooms, toutes
altitudes</td></tr>
<tr><td>OpenStreetMap</td><td>la carte de fond</td><td>100 %, Normal</td><td>tous les zooms</td></tr>
</table>"""


def figs_couverture():
    band("8, 20", "Le favori « Couverture » (écran nouveau, à valider)",
         "Note de l'utilisateur à la question 8 : « Crée moi un nouveau groupe de carte en favorie en plus de été et "
         "hiver, et nomme le couverture, il prendra en compte tout les nouveautés mis en place ». Un troisième favori "
         "fourni, à côté de « Rando été » et « Rando Hiver » : OpenStreetMap et les quatre calques de données, avec "
         "leurs réglages (tableau). Sur Chamonix, le 9 décembre 2026 à 13:00 ; le bulletin d'avalanche est celui des "
         "aperçus de p41-pente-zone (niveau 2 sous 2200 m, toutes les pentes de l'écran sont plus bas). <b>Choix faits "
         "ici, à valider</b> : le fond <b>OpenStreetMap</b> ; la règle « toutes les nouveautés » (une conception "
         "future qui ajoute un calque de données l'ajoute au favori, et sa spec le dit ; un favori que vous avez "
         "modifié garde vos changements) ; les réglages du tableau. <b>L'ordre est proposé, pas décidé (question "
         "20)</b> : l'ombre sur tout dans les deux cas (votre réponse 9 b à la session relief : « b, tout "
         "au-dessus ») ; <b>A</b> (recommandé), les zones de quiétude au-dessus du risque d'avalanche, qui, à 78 %, "
         "cacherait leurs points et leurs bords (image 14-favori-couverture-carte) ; <b>B</b>, le risque au-dessus des "
         "zones, l'ordre de la spec de p41-pente-zone (§ 5.13 : sous les couches du relief, au-dessus de toutes les "
         "autres ; image 19-ordre-B). L'ADR-069 limite les favoris fournis à deux : un troisième demande un nouvel "
         "ADR (rapport § 15.3).", note=COUV_TABLE)
    capfig("cartes-et-calques-calque-masque.jpg", [NOW], "« Cartes et calques » aujourd'hui : les puces des deux "
           "favoris fournis, la pile, « Enregistrer comme favori… », « Cartes disponibles », « Hors ligne… ».",
           cr=credit("osm_ign"))
    sheet, top = favourites_sheet()
    fig("14-favori-couverture-liste", [reco("Note 8 · à valider")],
        "La puce <b>« Couverture »</b>, choisie, après « Rando été » et « Rando Hiver » ; sa vignette est celle de la "
        "plus haute carte de la pile qui n'est pas un calque (comme pour toute puce : <code>coverOf</code>), ici son "
        "fond, OpenStreetMap. Le bandeau dit « Couverture · 5 cartes », « 5 dessinées au zoom 16 » ; la pile, du "
        "dessus vers le dessous, dans l'ordre proposé (question 20, A) : ombre du soleil, zones de quiétude, risque "
        "d'avalanche, réseau mobile, OpenStreetMap, chacun avec sa vignette cerclée de turquoise (dessiné à ce zoom). "
        "Pas d'« Enregistrer comme favori… » : la pile est le favori, inchangé.",
        img(COUV_LIST) + couverture_map(COUV_LIST, sheet_top=top) + sheet, cr=credit("couverture"))
    fig("14-favori-couverture-carte", [reco("Note 8 · à valider"), reco("Q 20 · A · recommandé")],
        "La carte, dans l'ordre proposé (question 20, A) : le réseau (bleu pâle, « Produit »), le risque d'avalanche "
        "sur les pentes de 30° et plus (niveau 2, jaune), les zones de quiétude au-dessus de lui, puis, sur tout, "
        "l'ombre du relief à 13:00 (bleu-gris) et le soleil de face (orange) ; les antennes ; une seule pastille, "
        "« Légende » (image 15). En haut à gauche, la zone active garde ses points et son bord sur le jaune du risque. "
        "En bas à gauche, les crédits de la carte, montrés 4 s au changement de cartes : les sources des calques après "
        "OSM (celles du risque et de l'ombre viennent de leurs specs).",
        couverture_map(COUV) + map_credits(COUV_CREDITS), cr=credit("couverture"))
    fig("19-ordre-B", [alt("Q 20 · B")],
        "<b>B</b> : le risque d'avalanche au-dessus des zones de quiétude, l'ordre de la spec de p41-pente-zone "
        "(§ 5.13 ; l'ombre reste sur tout). En haut à gauche, le jaune du risque, à 78 % sur les versants du bulletin, "
        "couvre les points de la zone active et son bord là où les pentes dépassent 30° ; en bas à droite, le "
        "pointillé de la zone d'une autre saison se perd dans la pente. Les crédits de la carte suivent la pile, du "
        "bas vers le haut : « © OSM · ANFR · Biodiv'Sports · Météo-France · Mapzen ». Le reste ne change pas.",
        couverture_map(CHAM, risk_on_top=True) + map_credits(COUV_CREDITS_B), cr=credit("couverture"))
    fig("14-favori-couverture-carte-sombre", [reco("Thème sombre")],
        "La même carte en thème sombre : boîtes, pastille, boutons et crédits sombres ; la carte et ses calques ne "
        "changent pas.", couverture_map(COUV_D, dark=True) + map_credits(COUV_CREDITS, dark=True), dark=True,
        cr=credit("couverture"))


# ================================================================ 15: the legend of every data layer (note 9)
SQ = 42  # a square of the legend: 16 dp, corners of 4 dp (relief-soleil-vue.md § 13)
# What each layer gives a white map: the same squares in both themes (the map stays light).
SQ_ACTIVE = ("background:radial-gradient(circle,#43a047 4.2px,transparent 5px) 2px 2px/16px 16px,#e1f0e2;"
             "box-shadow:inset 0 0 0 4px #2e7d32")
SQ_OFF = "background:#ffffff;border:4px dashed #5f686c"
SQ_RULE = hatch_css("#a857be", gap=5.5 * DP, width=1.6 * DP, bg="#f7f0f9") + ";box-shadow:inset 0 0 0 4px #8e24aa"
SQ_SHADOW, SQ_FACE = "background:#9aa4b4", "background:#f9d08d"  # #23395B at 46 %, #F5B041 at 60 %, on white
# The level chips of the band of p41-pente-zone: present levels full, ringed; absent ones mixed with white (62 %).
LEVEL_ON = {1: "#ffeca0", 2: "#ffce40", 3: "#ff8800", 4: "#d62418", 5: "#601050"}
LEVEL_DIM = {1: "#fff8db", 2: "#ffecb6", 3: "#ffd29e", 4: "#efaca7", 5: "#c3a4bc"}


def legend_entries(x, y, items, th):
    """A row of squares and words, laid out by the browser: 16 dp squares, 8 dp to the word, 16 dp between entries."""
    bm = ST["body_m"]
    parts = "".join(
        f'<span style="display:inline-block;width:{SQ}px;height:{SQ}px;border-radius:10.5px;flex:none;{st}"></span>'
        f'<span style="font-size:{bm[0]}px;letter-spacing:{bm[1]}px;color:{th["on"]};margin:0 42px 0 21px">{e(w)}'
        f'</span>' for st, w in items)
    return f'<div class="flow" style="left:{x}px;top:{y}px"><div class="row" style="height:63px">{parts}</div></div>'


def level_squares(x, y, present, th):
    """The five level chips of the avalanche band (34 × 19 dp, 4 dp apart, digits in bold)."""
    ring = "#dde7ea" if th["dark"] else "#122027"
    cells = ""
    for n in range(1, 6):
        on = n in present
        edge = f"inset 0 0 0 5.25px {ring}" if on else "inset 0 0 0 2.6px rgba(0,0,0,.12)"
        cells += (f'<span style="display:inline-flex;align-items:center;justify-content:center;width:89px;'
                  f'height:50px;border-radius:10.5px;margin-right:10.5px;'
                  f'background:{(LEVEL_ON if on else LEVEL_DIM)[n]};box-shadow:{edge};font-size:32.8px;'
                  f'font-weight:700;color:#122027">{n}</span>')
    return f'<div class="flow" style="left:{x}px;top:{y}px"><div class="row" style="height:63px">{cells}</div></div>'


def section(title, body_h, body, th, first=False, action=None):
    """A section of the legend: a divider (but for the first one), the name of the layer in titleMedium and, at its
    right, an action in the colour of « Bulletin »; then its body (y -> html), body_h px high."""
    def block(y):
        s = "" if first else box(42, y, 996, 2.6, th["div"])
        s += T(43, y + 56, title, "title_m", th["on"])
        if action:
            s += T(1037, y + 56, action, "title_m", th["link"], align="right")
        return s + body(y + 76), 76 + body_h + 21
    return block


def legend_blocks(th, sun="13:00", night=False, sun_action=None, sun_sub=None, bulletin="8 déc. à 16:00"):
    """The legend of the favourite « Couverture », from the top of the stack: shadow of the sun (relief spec § 13:
    « Ombre du relief à <heure> » and « Soleil de face » on one line; « Soleil couché » at night), quiet zones,
    avalanche risk (slope-zone-maps.md § 5.12: the lines of its band, action « Bulletin »), network."""
    def quiet(y):
        return (legend_entries(42, y, [(SQ_ACTIVE, "en vigueur"), (SQ_OFF, "autre saison"), (SQ_RULE, "règle")], th) +
                T(43, y + 103, "Données Biodiv'Sports du 08/12/2026", "body_s", th["onv"]))

    def shade(y):
        if night:
            return T(43, y + 44, "Soleil couché", "body_m", th["on"])
        s = legend_entries(42, y, [(SQ_SHADOW, f"Ombre du relief à {sun}"), (SQ_FACE, "Soleil de face")], th)
        return s + (T(43, y + 103, sun_sub, "body_s", th["onv"]) if sun_sub else "")

    def avalanche(y):
        return (level_squares(42, y, (2, 3), th) +
                T(43, y + 103, "3 au-dessus de 2200 m, 2 en dessous · surtout NW à E", "body_m", th["on"]) +
                T(43, y + 151.5, f"Météo-France, {bulletin} · Pentes de 30° et plus. Une pente sans couleur n'est "
                  "pas sûre.", "body_s", th["onv"], w=994, lh=42))

    def network(y):
        items = [(swatch_css(f, h, th["dark"]), w) for (f, h), w in zip(LEG_A, WORDS)]
        return (legend_entries(42, y, items, th) +
                T(43, y + 103, "Calculé ici d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une "
                  "estimation, pas une mesure.", "body_s", th["onv"], w=994, lh=42))

    sun_h = 52.5 if night else (63 + 52 if sun_sub else 63)
    return [section("Ombre du soleil", sun_h, shade, th, first=True, action=sun_action),
            section("Zones de quiétude · décembre", 63 + 52, quiet, th),
            section("Risque d'avalanche · Mont-Blanc", 63 + 52.5 + 84 + 4, avalanche, th, action="Bulletin"),
            section(f"Réseau {OPN} · appels et SMS", 63 + 84 + 8, network, th)]


def legend_panel(base, th=LIGHT, sun_layer=SUN_1300, **kw):
    """The panel « Légende » over the favourite « Couverture » (bottom_panel): the map above it with its zones, the
    layer of the sun over them (sun_layer, None at night), its antennas, the boxes and the pill."""
    blocks = legend_blocks(th, **kw)
    bar = panel_top(blocks) - 237
    shapes = CH_BOXES + [RING, pill_rect(PILL_CH), ("rect", 0, bar, 1080, 2400, 0)]
    clip = svg_clip_path(shapes)
    over = zones_svg(Z21, clip=clip) + (sun_over(sun_layer, clip) if sun_layer else "")
    over += antennas(bar, base=base) + legend_pill(PILL_CH, th["dark"])
    return bottom_panel(base, "Légende", "Couverture · 4 calques de données", blocks, th=th, over=over)[0]


def figs_legend():
    band("9", "La légende de toutes les couches (écran nouveau, à valider)",
         "Note de l'utilisateur à la question 9 : « nous avons plusieurs carte, couverture réseau, risque avalanche, "
         "ombre soleil, wone quiétude, donc 1 pastile nommé \"légende\" qui ouvre la légende de toute les couverture ». "
         "Un appui sur la pastille « Légende » ouvre un panneau sur le modèle de « Conditions d'affichage » : une "
         "section par calque de données de la pile, du dessus vers le dessous, chacune avec les mots et les couleurs "
         "de son calque. L'ombre est reprise telle quelle de la spec de p41-relief (§ 13 : « Ombre du relief » et "
         "« Soleil de face » sur une ligne, carrés de 16 dp à coins de 4 dp ; le titre de la section, « Ombre du "
         "soleil », est le nom proposé du calque) ; le risque d'avalanche, du bandeau de p41-pente-zone (spec § 5.12 : "
         "cases de niveau, niveaux du massif cerclés, « Bulletin » qui l'ouvre). Les carrés sont les couleurs que chaque "
         "calque donne à une carte blanche, les mêmes dans les deux thèmes. <b>Choix faits ici, à valider</b> : la "
         "pastille sous les boîtes, en dernier, sans nombre ni couleur ; <b>un calque caché n'a pas de section</b> (ni "
         "un calque pas dessiné à ce zoom), et sans calque de données à l'écran, pas de pastille ; les sections dans "
         "l'ordre de la pile (proposé : question 20) ; le panneau ne règle rien (les réglages restent dans la fiche de "
         "chaque calque). Le bandeau du risque à côté de la pastille : question 19.")
    capfig("carte-position-eteinte.jpg", [NOW], "La carte aujourd'hui, sans pastille : sous les deux boîtes "
           "(coordonnées, échelle), rien ; aucun calque n'a de légende sur la carte.", cr=credit("osm"))
    fig("15-legende", [reco("Note 9 · à valider")],
        "La légende du favori « Couverture » le 9 décembre à 13:00, dans l'ordre proposé de la pile (question 20, A) : "
        "ombre du relief à 13:00 et soleil de face, zones de quiétude de décembre, risque d'avalanche du Mont-Blanc "
        "(2 et 3 cerclés, « Bulletin » l'ouvre), réseau de Free calculé ici. Un calque caché (œil fermé) n'a pas de "
        "section ; sans calque de données, pas de pastille.", legend_panel(COUV), cr=credit("couverture"))
    fig("15-legende-sombre", [reco("Thème sombre")],
        "La même légende en thème sombre : panneau, en-tête et textes sombres, carrés inchangés (la carte reste "
        "claire), cases de niveau cerclées de clair comme dans le bandeau sombre de p41-pente-zone.",
        legend_panel(COUV_D, DARK), dark=True, cr=credit("couverture"))


# ================================================================ 16: the hour of the shadow in the favourite (Q 17)


def figs_shadow_time():
    sl = F["couverture"]["sun_late"]
    band("17", "L'heure de l'ombre dans le favori « Couverture »",
         "Question nouvelle, de la session principale : quelle heure montre le calque du soleil de la session "
         "p41-relief (« Ombre du soleil », nom proposé ici) hors de l'outil « Soleil et vue » ? <b>A</b> est la "
         "proposition de la session p41-relief (spec relief-soleil-vue § 13) : l'ombre de <b>maintenant</b>, à la date "
         "et à l'heure du téléphone, recalculée à chaque pas de 5 minutes tant que la carte est à l'écran ; l'entrée de "
         "la légende dit l'heure. Outil ouvert, c'est le même calque à l'heure de son curseur ; il revient à maintenant "
         "quand l'outil se ferme. Le visible depuis un point n'entre pas dans le favori : il dépend d'un point, d'une "
         "hauteur d'œil et d'un rayon. Mêmes calques, même carte et même ordre proposé (question 20) que les images "
         "14 et 15. Pas d'image « Aujourd'hui » : l'application n'a ni ombre du relief, ni outil « Soleil et vue », "
         "ni favori « Couverture » ; sa carte d'aujourd'hui est celle de la bande 3 (capture carte-position-eteinte).")
    fig("16-ombre-A", [reco("Q 17 · A · recommandé")],
        f"A, à 13:55 : l'ombre a tourné depuis 13:00 (soleil à {fr(sl['azimuth'])}° et {fr(sl['elevation'])}° de "
        f"hauteur ; {fr(sl['shadow_share'])} % de l'écran à l'ombre, soleil de face sur {fr(sl['face_share'])} %) et "
        f"la légende dit « Ombre du relief à 13:55 ». Là où les altitudes manquent, rien n'est dessiné et l'entrée dit "
        f"« Altitudes manquantes ici ».", legend_panel(COUV, sun_layer=SUN_1355, sun="13:55"),
        cr=credit("couverture_1355"))
    fig("16-ombre-A-nuit", [reco("Q 17 · A · la nuit")],
        "A, le 9 décembre à 18:00, après le coucher du soleil (16:48 à Chamonix) : le calque ne dessine rien, l'entrée "
        "dit « Soleil couché » ; les autres calques restent. La carte grisée de la nuit reste à l'outil. Le risque "
        "d'avalanche suit le bulletin paru le 9 à 16:00 (pour le 10), ici aux niveaux du bulletin d'exemple.",
        legend_panel(COUV, sun_layer=None, night=True, bulletin="9 déc. à 16:00"), cr=credit("couverture_nuit"))
    fig("16-ombre-B", [alt("Q 17 · B")],
        "<b>B</b> : l'heure choisie dans l'outil reste après sa fermeture, pour préparer une sortie (la veille au "
        "soir, l'ombre de demain 10:00) ; la légende dit l'heure et le jour, et <b>« Maintenant »</b> revient à "
        "l'ombre de maintenant. Ici, à 13:55, la carte garde l'ombre de 13:00 choisie plus tôt. Risque : oublier que "
        "l'ombre n'est pas celle de l'heure qu'il est ; la nuit, elle se voit toujours.",
        legend_panel(COUV, sun="13:00", sun_action="Maintenant", sun_sub="Heure choisie : mercredi 9 décembre"),
        cr=credit("couverture"))


# ================================================================ 17: « Couverture » twice (Q 18)
def figs_offline_switch():
    band("18", "Deux « Couverture » : l'interrupteur de « Hors ligne… »",
         "Question nouvelle : le panneau « Hors ligne… » a déjà un interrupteur <b>« Couverture »</b> (« Ce qui est "
         "stocké, sur la carte » : il montre les zones enregistrées). Avec le favori « Couverture », le même mot "
         "dirait deux choses à deux gestes d'écart.")
    capfig("hors-ligne-clair.jpg", [NOW], "« Hors ligne… » aujourd'hui : Mode hors ligne, Couverture, Enregistrer une "
           "zone, Téléchargements, Stockage.", cr=credit("osm"))
    src = CAPS + "hors-ligne-clair.jpg"
    fig("17-hors-ligne-zones-enregistrees", [reco("Q 18 · A · recommandé")],
        "<b>A</b> : l'interrupteur devient « Zones enregistrées », son sous-titre ne change pas. L'aide de "
        "« Cartes et calques », qui dit aujourd'hui « Couverture, montre sur la carte les zones enregistrées », change "
        "avec lui : « Zones enregistrées, les montre sur la carte ». <b>B</b> : garder les deux « Couverture » (non "
        "dessiné).",
        img(src) + box(195, 1545, 520, 50, "#ffffff") + T(202, 1584, "Zones enregistrées", "row_title", LIGHT["on"]),
        cr=credit("osm"))


# ================================================================ 18: the band of the avalanche risk and the pill (Q 19)
def avalanche_band(top_dp=128.4, dark=False):
    """The band of the layer « Risque d'avalanche » of p41-pente-zone (slope-zone-maps.md § 5.6 and § 5.12, ninth
    version), as its previews draw it (ecrans/ecran.css, in dp: left 12.2, width 386.6, top 128.4, 12 dp corners,
    padding 9 14 10 16; title 16.5/22, level line 14.5/20, source 13.5/18; chips 34 × 19, 4 apart; « Bulletin » at
    14 from the right), with the levels of scale B (answer 3 b) of the bulletin of its previews."""
    k = DP
    bg, on, mut, act, ring = (("#0e4f4b", "#dde7ea", "#a9bac1", "#7fd6d1", "#dde7ea") if dark else
                              ("#d3eeec", "#122027", "#506169", "#163a4a", "#122027"))
    chips = ""
    for n in range(1, 6):
        lit = n in (2, 3)
        edge = f"inset 0 0 0 {2 * k}px {ring}" if lit else f"inset 0 0 0 {k}px rgba(0,0,0,.12)"
        chips += (f'<span style="width:{34 * k}px;height:{19 * k}px;border-radius:{4 * k}px;font-size:{12.5 * k}px;'
                  f'font-weight:700;display:flex;align-items:center;justify-content:center;color:#122027;'
                  f'background:{(LEVEL_ON if lit else LEVEL_DIM)[n]};box-shadow:{edge}">{n}</span>')
    return (f'<div class="flow" style="white-space:normal;align-items:stretch;left:{12.2 * k}px;top:{top_dp * k}px;'
            f'width:{386.6 * k}px;background:{bg};border-radius:{12 * k}px;padding:{9 * k}px {14 * k}px {10 * k}px '
            f'{16 * k}px;color:{on};box-shadow:0 {k}px {3 * k}px rgba(0,0,0,.16)">'
            f'<span style="position:absolute;right:{14 * k}px;top:{9 * k}px;height:{22 * k}px;display:flex;'
            f'align-items:center;font-size:{16 * k}px;font-weight:500;color:{act}">Bulletin</span>'
            f'<div style="font-size:{16.5 * k}px;line-height:{22 * k}px;font-weight:500;padding-right:{80 * k}px">'
            f'Risque d\'avalanche · Mont-Blanc</div>'
            f'<div style="display:flex;gap:{4 * k}px;margin:{5 * k}px 0 {4 * k}px">{chips}</div>'
            f'<div style="font-size:{14.5 * k}px;line-height:{20 * k}px">3 au-dessus de 2200 m, 2 en dessous · '
            f'surtout NW à E</div>'
            f'<div style="font-size:{13.5 * k}px;line-height:{18 * k}px;color:{mut};margin-top:{2 * k}px">'
            f'Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n\'est pas sûre.</div></div>')


def figs_band():
    band("19", "Le bandeau du risque d'avalanche à côté de la pastille « Légende »",
         "Question nouvelle, à accorder avec la session p41-pente-zone : sa couche « Risque d'avalanche » a sa légende "
         "dans un <b>bandeau</b> sous les boîtes (niveaux du jour, source, « Bulletin » : sa spec § 5.6), et sa spec "
         "laisse à cette session ce que devient la pastille à côté de lui (§ 5.12). Votre note 9 demande une seule "
         "pastille pour la légende de toutes les couches. Ici, le favori « Couverture » à 13:00, dans l'ordre proposé "
         "(question 20). Pas d'image « Aujourd'hui » : ni la couche du risque, ni son bandeau, ni la pastille "
         "n'existent dans l'application ; sa carte sans pastille est la capture carte-position-eteinte (bande 3).")
    fig("18-bandeau-A", [reco("Q 19 · A · recommandé")],
        "<b>A</b> : quand la pastille « Légende » est là, le bandeau ne se montre pas ; ses lignes et son action "
        "« Bulletin » sont dans la section « Risque d'avalanche » de la légende (image 15), qu'un appui sur la "
        "pastille ouvre. La carte reste libre sous les boîtes. Seul calque de données affiché, le risque garde son "
        "bandeau, sans pastille.", couverture_map(COUV), cr=credit("couverture"))
    fig("18-bandeau-B", [alt("Q 19 · B")],
        "<b>B</b> : le bandeau reste sous la pastille, comme dans les aperçus de p41-pente-zone (à 128,4 dp du haut, "
        "8 dp sous la pastille, 127 dp de haut) : les niveaux du jour se lisent sans un appui, mais le bandeau cache "
        "le haut de la carte, et le risque se lit à deux endroits (bandeau et légende).",
        couverture_map(COUV) + avalanche_band(), cr=credit("couverture"))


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
table.fav { border-collapse: collapse; font-size: 13.5px; line-height: 1.4; color: var(--muted); max-width: 1100px; }
table.fav caption { text-align: left; font-weight: 600; color: var(--fg); padding-bottom: 6px; }
table.fav th, table.fav td { border: 1px solid var(--line); padding: 5px 8px; vertical-align: top; text-align: left; }
table.fav th { background: var(--accent-soft); color: var(--fg); font-weight: 600; }
table.fav td:first-child { color: var(--fg); font-weight: 600; }
.phones { display: flex; flex-wrap: wrap; gap: 8px; align-items: flex-start; }
figure.shot { margin: 0; width: 400px; padding: 14px 20px 16px; box-sizing: border-box; background: var(--bg);
  display: flex; flex-direction: column; gap: 8px; }
.ftag { display: flex; flex-wrap: wrap; gap: 4px 6px; align-items: center; min-height: 26px;
  font-family: Roboto, sans-serif; }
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
        note = b["note"] or ""
        if note and not note.startswith("<table"):
            note = f'<p>{note}</p>'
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
<p class="lead">Conception du 2026-12-08, reprise le 2026-12-09 sur les réponses de l'utilisateur aux questions 1 à
16 (rapport § 15 à § 17) : chaque bande dit le choix qu'elle montre. <b>Cinq questions nouvelles</b>
(<code>questions.md</code>) : 17, 18 et 19 dans les trois dernières bandes, 20 (l'ordre des calques) dans la bande 2,
21 (un groupe ou deux) dans la bande 1. <b>Trois écrans nouveaux, à valider</b>, nés des notes 8, 9 et 10 : le favori
« Couverture » (bande 2), la pastille et le panneau « Légende » (bande 3), la ligne du réseau au point central
(bande 6), chacun avec son état d'aujourd'hui. <b>Chaque écran part d'une capture réelle</b> de
l'application (dossier <code>p41-captures</code>, émulateur 1080 × 2400) : « Aujourd'hui » montre la capture telle
quelle, en clair et en sombre ; « Proposé » la retouche : ce qui change est dessiné en HTML à la taille réelle, le
reste est la capture, au pixel près. <b>Plus aucune image ne montre le SCAN 25</b> ni une autre carte de la clé
<code>ign_scan_ws</code> (règle 11 du plan, réponse 1 a sur les licences) : les fonds sont OpenStreetMap, à Chamonix et
à L'Alpe d'Huez, et « Rando Hiver » sur OpenStreetMap au Tour (IGN Pentes, SnowBase Map, pistes, traces) ; les
interfaces prises sur des captures qui le montraient sont découpées sans leur carte. Le réseau est <b>calculé pour de vrai</b> (antennes de l'ANFR, relief Mapzen) pour la carte SIM Free ;
l'ombre du soleil et le risque d'avalanche sont calculés sur le même relief, avec les couleurs et le bulletin
d'exemple des sessions p41-relief et p41-pente-zone ; les zones de quiétude, l'itinéraire et les membres du groupe
sont <b>inventés</b>. Sous chaque légende, en italique, la source du fond de carte et des données de l'image (rapport
§ 2.8). Spec : <code>docs/specs/calques-donnees.md</code> ; sources et mesures :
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
    for builder in [figs_available, figs_couverture, figs_legend, figs_network_map, figs_layer_sheet,
                    figs_point_central, figs_antenna, figs_quiet_map, figs_quiet_sheets, figs_route, figs_zone,
                    figs_member, figs_alert, figs_calage, figs_shadow_time, figs_offline_switch,
                    figs_band]:
        builder()
    render_page()
