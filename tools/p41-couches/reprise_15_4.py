"""Previews 09-itineraire-A, 09-itineraire-A-evite and 12-alerte-entree remade on the two captures of rapport § 15.4
(docs/previews/p41-captures/couches-15.4-*.jpg, emulator, release 0.4.292, OpenStreetMap at Chamonix), sent by the main
session on 2026-12-13. Writes docs/previews/p41-couches/reprise-15-4.html and its backgrounds in assets/; render.js
then writes one PNG per screen into img/. The drawing helpers are those of make_pages.py (read from its source, so that
the card, the pill and the figures stay the same) and pages_core.py.

What the captures do not show is said under each image: the quiet zone is invented, the detour drawn by hand on the
roads of the map, its figures scaled on the length of the route of the capture (1,81 km)."""
import ast, json, os, sys

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from pages_core import *  # noqa: F401,F403,E402
from pages_core import REPO, ST, C, box, T, icon, crop, img, svg, zones_svg, line_svg, e  # noqa: E402

# The helpers of make_pages.py this page needs, taken from its source (it reads data files when imported).
_src = open(os.path.join(HERE, "make_pages.py"), encoding="utf-8").read()
_want = {"alert_card", "legend_pill", "stats_card", "PILL_W", "PILL_ICON", "AMBER", "CSS", "ftag", "cap_html"}
_ns = dict(globals())
exec("from capgeo import BOX_R", _ns)
for node in ast.parse(_src).body:
    names = {node.name} if isinstance(node, ast.FunctionDef) else \
        {t.id for t in getattr(node, "targets", []) if isinstance(t, ast.Name)}
    if names & _want:
        exec(compile(ast.Module([node], []), "make_pages.py", "exec"), _ns)
alert_card, legend_pill, stats_card = _ns["alert_card"], _ns["legend_pill"], _ns["stats_card"]
CSS, ftag, cap_html = _ns["CSS"], _ns["ftag"], _ns["cap_html"]

PAGE = os.path.join(REPO, "docs", "previews", "p41-couches")
CAP1 = os.path.join(REPO, "docs", "previews", "p41-captures", "couches-15.4-1-itineraire-brouter-osm.jpg")
CAP2 = os.path.join(REPO, "docs", "previews", "p41-captures", "couches-15.4-2-bandeau-hors-trace-osm.jpg")
AS = "assets/"
OSM = ("Fond : OpenStreetMap © contributeurs OpenStreetMap, données sous ODbL (openstreetmap.org/copyright), capture "
       "de l'émulateur (0.4.292) du 13/12/2026.")

# ------------------------------------------------------------------ 09: the route editor of the capture
ROUTE_M = 1810  # « 1,81 km » of the capture
ZONE = [(262, 338), (330, 330), (345, 380), (320, 445), (270, 460), (232, 430), (225, 370)]  # invented: chamois
# BRouter's way round it, drawn by hand on the roads of the map: Route Henriette d'Angeville down to the Rue de la
# Mollard, then east to the red stop. It replaces the route of the capture from the green start to the red stop.
DETOUR = [(250, 328), (226, 368), (205, 405), (196, 440), (191, 472), (187, 508), (240, 512), (300, 517),
          (338, 514), (360, 507)]
REPLACED = [(250, 328), (258, 380), (262, 440), (290, 465), (320, 485), (345, 497), (360, 507)]
PANEL_TOP, SPLIT, SHIFT = 1313, 1607, 309.75  # the panel of the capture; the card goes in under « Suivre les chemins »
BUTTONS = [("rect", 933, 903, 105, 105, 26), ("circle", 990, 1097, 58), ("circle", 990, 1235, 58)]


def plen(pts):
    return sum(((x1 - x0) ** 2 + (y1 - y0) ** 2) ** .5 for (x0, y0), (x1, y1) in zip(pts, pts[1:]))


def inpaint(a, mask, rounds=400):
    """Fills the masked pixels from their neighbours (repeated mean of the known 8 neighbours), then smooths them."""
    a = a.astype(float).copy()
    known = ~mask
    for _ in range(rounds):
        if known.all():
            break
        s = np.zeros_like(a)
        n = np.zeros(mask.shape)
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if dx == dy == 0:
                    continue
                k = np.roll(np.roll(known, dy, 0), dx, 1)
                s += np.roll(np.roll(a, dy, 0), dx, 1) * k[..., None]
                n += k
        new = (~known) & (n > 0)
        a[new] = s[new] / n[new][:, None]
        known = known | new
    for _ in range(3):
        b = sum(np.roll(np.roll(a, dy, 0), dx, 1) for dy in (-1, 0, 1) for dx in (-1, 0, 1)) / 9
        a[mask] = b[mask]
    return a


def backgrounds():
    """The capture without the swap button (moved up with the panel) and, for « Éviter », without the route in the zone."""
    rgb = np.asarray(Image.open(CAP1).convert("RGB")).astype(int)
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    orange = (r > 220) & (g > 70) & (g < 160) & (b < 80)
    orange[:170] = False
    orange[1300:] = False
    zone = Image.new("L", (1080, 2400), 0)
    ImageDraw.Draw(zone).polygon(ZONE, fill=1)
    zone = np.asarray(zone).astype(bool)
    crossed = round(ROUTE_M * (orange & zone).sum() / orange.sum())
    # the route of the capture: its drawn length in pixels, from the orange pixels and the width of the line (4 dp)
    m_per_px = ROUTE_M / (orange.sum() / (4 * DP) + 3 * 2 * 31)  # three stops cover about 62 px of line each
    swap = np.zeros(orange.shape, bool)
    swap[896:1016, 926:1046] = True
    a = inpaint(rgb, swap)
    Image.fromarray(a.clip(0, 255).astype(np.uint8)).save(os.path.join(PAGE, AS + "reprise-itineraire.jpg"),
                                                          quality=92)
    # « Éviter »: the old route goes, from the start to the red stop (its orange pixels and their soft edges)
    gone = np.zeros(orange.shape, bool)
    gone[322:522, 200:366] = True
    soft = (r > 200) & (g < 200) & (b < 150) & (r - b > 90)
    near = orange.copy()
    for _ in range(3):
        near = near | np.roll(near, 1, 0) | np.roll(near, -1, 0) | np.roll(near, 1, 1) | np.roll(near, -1, 1)
    gone = gone & (orange | (near & soft) | near)
    yy, xx = np.mgrid[0:2400, 0:1080]
    keep = (xx - 368) ** 2 + (yy - 504) ** 2 < 34 ** 2  # the red stop and its ring stay as they are
    b2 = inpaint(a, gone & ~keep)
    Image.fromarray(b2.clip(0, 255).astype(np.uint8)).save(os.path.join(PAGE, AS + "reprise-itineraire-evite.jpg"),
                                                           quality=92)
    extra_px = plen(DETOUR) - plen(REPLACED)
    extra_m = round(extra_px * m_per_px)
    return dict(crossed=crossed, m_per_px=m_per_px, extra_m=extra_m)


def moved_panel(src, card):
    """The panel of the capture, its top part moved up by SHIFT, the amber card in the room made, the bottom part in
    place; the swap and zoom buttons moved up with it."""
    top = PANEL_TOP - SHIFT
    s = crop(32, top, 1016, SPLIT - PANEL_TOP, CAP_URL1, 32, PANEL_TOP, "border-radius:42px 42px 0 0;"
             "box-shadow:0 -1px 6px rgba(0,0,0,.18)")
    s += box(32, top + SPLIT - PANEL_TOP, 1016, SHIFT, "#ffffff")
    c, h = alert_card(top + SPLIT - PANEL_TOP + 10.5, *card)
    assert abs(h + 21 - SHIFT) < .5, h
    s += c
    for kind, *g in BUTTONS:
        if kind == "rect":
            x, y, w, hh, rad = g
            s += crop(x, y - SHIFT, w, hh, CAP_URL1, x, y, f"border-radius:{rad}px;box-shadow:0 1px 4px rgba(0,0,0,.3)")
        else:
            cx, cy, rr = g
            s += crop(cx - rr, cy - rr - SHIFT, 2 * rr, 2 * rr, CAP_URL1, cx - rr, cy - rr,
                      "border-radius:50%;box-shadow:0 1px 4px rgba(0,0,0,.3)")
    return s


CAP_URL1 = "../p41-captures/couches-15.4-1-itineraire-brouter-osm.jpg"
CAP_URL2 = "../p41-captures/couches-15.4-2-bandeau-hors-trace-osm.jpg"


def zone_layer(avoided):
    return zones_svg([dict(id="c1", kind="active", px=ZONE)], avoided=("c1",) if avoided else ())


def figs_route(f):
    crossed, extra = f["crossed"], f["extra_m"]
    extra_min = max(1, round(extra / (4000 / 60)))  # 4 km/h on the flat (DIN 33466), as the app counts
    total = ROUTE_M + extra
    out = []
    pill = legend_pill(189)
    figures = (f"<b>{km_txt(total)}</b> · ↑ 26 m · ↓ 44 m · {32 + extra_min} min", "2 étapes · 1 zone évitée")
    out.append(dict(
        png="09-itineraire-A", tags=[("cur", "Capture 0.4.292")], cap=CAP_URL1,
        caption="L'éditeur d'itinéraire aujourd'hui, avec BRouter, sur OpenStreetMap à Chamonix : les chiffres en "
                "haut, le panneau en bas (capture de la session principale, rapport § 15.4).", cr=OSM))
    out.append(dict(
        png="09-itineraire-A", tags=[("reco", "Choix 6 a")],
        inner=img(AS + "reprise-itineraire.jpg") + zone_layer(False) + pill +
        moved_panel(CAP_URL1, ("pets", "Traverse 1 zone de quiétude active",
                               [f"Chamois, à préserver jusqu'au 31 mars ({crossed} m)."],
                               [("filled", "Éviter"), ("text", "Voir")])),
        caption=f"L'itinéraire de la capture traverse une zone de chamois (inventée) sur {crossed} m. Sous « Suivre "
                f"les chemins », l'encart sable des alertes de la page Partage le dit, avec <b>Éviter</b> et "
                f"<b>Voir</b> (cadre la carte sur la zone) ; le panneau grandit d'autant et les boutons de la carte "
                f"montent avec lui. Sous les chiffres, la pastille <b>Légende</b> (réponse 9), puisqu'un calque de "
                f"données est dans la pile ; l'encart viendrait aussi calque caché.",
        cr=OSM + " Zone de quiétude inventée ; sa longueur sur l'itinéraire est comptée sur le tracé de la capture."))
    out.append(dict(
        png="09-itineraire-A-evite", tags=[("reco", "Choix 6 a · après « Éviter »")],
        inner=img(AS + "reprise-itineraire-evite.jpg") + zone_layer(True) +
        line_svg(DETOUR, stops=False) + stats_card(*figures) + pill +
        moved_panel(CAP_URL1, ("pets", "Évite 1 zone de quiétude",
                               [f"Chamois : détour de {extra} m, {extra_min} min de plus."], [("filled", "Voir")])),
        caption=f"Après « Éviter » : la zone devient une <b>zone à éviter de l'itinéraire</b> (rouge pâle, bord "
                f"pointillé, sens interdit), à son contour, sans poignée. BRouter passe par la route Henriette "
                f"d'Angeville et la rue de la Mollard : {km_txt(total)}, {extra} m et {extra_min} min de plus ; "
                f"« 1 zone évitée » s'ajoute aux chiffres.",
        cr=OSM + " Zone de quiétude inventée ; détour dessiné à la main sur les routes de la carte, sa longueur "
                 "mesurée à l'échelle de la capture (1,81 km), le dénivelé laissé à celui de la capture."))
    return out


def km_txt(m):
    return f"{m / 1000:.2f}".replace(".", ",") + " km"


# ------------------------------------------------------------------ 12: the alert banner of the capture
BANNER = (32, 338, 1016, 154)  # « Hors de la trace » of the capture, under the boxes
CARD_TOP, CARD_BOTTOM = 506, 856  # the card of the follow-up under it
GROW = 42  # one line more in the banner


def banner(color, on, title, lines):
    x, y, w, h = BANNER
    s = box(x, y, w, h + GROW, color, 31.5, "box-shadow:0 1px 3px rgba(0,0,0,.18)")
    s += T(65, 393, title, "title_m", on)
    for k, line in enumerate(lines):
        s += T(65, 437 + 42 * k, line, "body_m", on)
    s += T(982, 428 + GROW / 2, "Compris", "label_l", "#163a4a", align="right", size=42)
    return s


def figs_alert():
    text = ["Vous entrez dans « Tétras-lyre · Les Plans »,", "à préserver jusqu'au 30 juin."]
    # the card of the follow-up, one line lower, with the strip of map that was between it and the banner
    gap = CARD_TOP - (BANNER[1] + BANNER[3])
    moved = crop(32, CARD_TOP + GROW - gap + 4, 1016, CARD_BOTTOM - CARD_TOP + gap - 4, CAP_URL2, 32, CARD_TOP - gap + 4)
    out = [dict(png="12-alerte-entree", tags=[("cur", "Capture 0.4.292")], cap=CAP_URL2,
                caption="Le suivi d'un itinéraire aujourd'hui, avec le bandeau d'alerte « Hors de la trace » sous les "
                        "boîtes (capture de la session principale, rapport § 15.4) : le bandeau que l'alerte d'entrée "
                        "prend.", cr=OSM)]
    for png, tag, color, on, why in [
        ("12-alerte-entree-A", "Proposé · A", "#d3eeec", "#191c1d",
         "aux couleurs du bandeau « Arrivée » (une information)"),
        ("12-alerte-entree-B", "Proposé · B", "#f9dedc", "#191c1d",
         "aux couleurs du bandeau « Hors de la trace » (un avertissement)"),
    ]:
        out.append(dict(
            png=png, tags=[("reco" if png.endswith("A") else "alt", tag)],
            inner=img(CAP_URL2) + moved + banner(color, on, "Zone de quiétude", text),
            caption=f"Pendant le suivi, l'entrée dans une zone active donne le bandeau des alertes, {why}, avec le "
                    f"texte de la spec (§ 5.4) sur deux lignes et « Compris » ; la carte du suivi descend d'une ligne. "
                    f"Ici le calque est caché (l'alerte ne demande que les données sur le téléphone) : ni zone "
                    f"dessinée, ni pastille « Légende ». Calque affiché, la pastille vient sous les boîtes et le "
                    f"bandeau sous elle.",
            cr=OSM + " Zone et texte inventés pour l'aperçu."))
    return out


def page(figs):
    body = []
    for f in figs:
        if f.get("cap"):
            body.append(f'<figure class="shot cap">{ftag(f["tags"], os.path.basename(f["cap"]))}<div class="phone">'
                        f'<img class="cap" src="{f["cap"]}" alt=""></div>{cap_html(f)}</figure>')
        else:
            body.append(f'<figure class="shot" data-png="{f["png"]}">{ftag(f["tags"], f["png"] + ".png")}'
                        f'<div class="phone"><div class="screen">{f["inner"]}</div></div>{cap_html(f)}</figure>')
    html = f"""<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<title>P41.13 — Aperçus 09 et 12 refaits sur les captures du 13/12/2026</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Public+Sans:wght@400;600;700&family=Roboto:wght@400;500;700&display=block">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0..1,0&display=block">
<script>if (location.hash === '#png') document.documentElement.classList.add('png');</script>
<style>{CSS}</style>
</head>
<body>
<div class="wrap">
<header><h1>P41.13.4 et P41.13.5 — aperçus refaits sur les captures du 13/12/2026</h1>
<p class="lead">Les aperçus 09-itineraire-A, -A-evite et 12 (rapport § 15.4), refaits sur les deux captures de la
session principale (émulateur, 0.4.292, OpenStreetMap à Chamonix), à valider avant le code. Rapport § 21.5.</p>
</header>
<div id="bands"><section class="band"><div class="phones">{"".join(body)}</div></section></div>
</div>
</body>
</html>
"""
    open(os.path.join(PAGE, "reprise-15-4.html"), "w", encoding="utf-8").write(html)


if __name__ == "__main__":
    f = backgrounds()
    print(json.dumps(f))
    page(figs_route(f) + figs_alert())
