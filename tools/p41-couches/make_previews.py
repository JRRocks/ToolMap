"""Assembles docs/previews/p41-couches: index.html (template + data + pages.js inlined) and assets/ (inputs).
The PNGs of the figures are made afterwards by render.js (img/)."""
import json, math, os, shutil, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dem import px_to_lonlat, lonlat_to_px, ground_m_per_px

WORK = os.environ.get("P41_WORK", os.path.join(os.path.expanduser("~"), ".cache", "toolmap", "p41-couches"))
B = WORK + "/"
TOOLS = os.path.dirname(os.path.abspath(__file__)) + "/"
CAL = B + "calib/"
OUT = B + "out-vercors/"
DST = os.path.normpath(os.path.join(TOOLS, "..", "..", "docs", "previews", "p41-couches")) + "/"
AS, IMG = DST + "assets/", DST + "img/"
os.makedirs(AS, exist_ok=True)
os.makedirs(IMG, exist_ok=True)
for f in os.listdir(IMG):
    if f.startswith("00-actuel"):
        shutil.move(IMG + f, AS + f)
shutil.copy(OUT + "fond-reseau.jpg", AS + "fond-vercors.jpg")
for n in ("A", "B", "C", "tous"):
    shutil.copy(OUT + f"reseau-{n}.png", AS + f"reseau-{n}.png")
for n in ("arcep", "calcul", "accord"):
    Image.open(CAL + f"calage-{n}.png").convert("RGB").save(AS + f"calage-{n}.jpg", quality=86, optimize=True)

info = json.load(open(OUT + "reseau-info.json"))
q = json.load(open(OUT + "quietude.json"))
cal = json.load(open(CAL + "calib.json"))
geo = info["geo"]
M = q["m_per_px"]


def fr(v, d=1):
    return f"{v:.{d}f}".replace(".", ",")


def fr_int(v):
    return f"{int(round(v)):,}".replace(",", " ")


def size(b):
    return f"{fr(b / 1e6)} Mo" if b >= 1e6 else f"{fr_int(b / 1e3)} Ko"


# ---------- weights (estimates: Terrarium tile 128 Ko, map tile 20 Ko, levels 16 Ko per tile and layer) ----------
TERRA = 128_000


def tiles_for(w, s, e, n, z):
    x0, y0 = lonlat_to_px(w, n, z)
    x1, y1 = lonlat_to_px(e, s, z)
    return (int(x1 // 256) - int(x0 // 256) + 1) * (int(y1 // 256) - int(y0 // 256) + 1)


def bbox_css(x0, y0, x1, y1):
    w, n = px_to_lonlat(geo["x0"] + x0, geo["y0"] + y0, 13)
    e, s = px_to_lonlat(geo["x0"] + x1, geo["y0"] + y1, 13)
    return w, s, e, n


def margin(w, s, e, n, km=30):
    dlat = km / 111.2
    dlon = km / (111.2 * math.cos(math.radians((s + n) / 2)))
    return w - dlon, s - dlat, e + dlon, n + dlat


def dem_bytes(bb):
    return (tiles_for(*bb, 12) + tiles_for(*margin(*bb), 11)) * TERRA


screen = bbox_css(0, 0, 360, 760)
calc_here = dem_bytes(screen)
FRAME = (40, 52, 280, 196)  # x, y, w, h in CSS px
fb = bbox_css(FRAME[0], FRAME[1], FRAME[0] + FRAME[2], FRAME[1] + FRAME[3])
map_tiles = sum(tiles_for(*fb, z) for z in range(8, 17))
map_b = map_tiles * 20_000
sites = json.load(open(B + "data/anfr-vercors.json"))
mw, ms, me_, mn = margin(*fb)
near_sites = [x for x in sites if ms <= x["lat"] <= mn and mw <= x["lon"] <= me_]
ant_b = 60 + sum(40 + 24 * len(x["systems"]) for x in near_sites)
dem_b = dem_bytes(fb)
lev_b = tiles_for(*fb, 12) * 9 * 16_000
zones_in = 4
zones_b = 9_000
total = map_b + ant_b + lev_b + zones_b
print("frame", [round(v, 4) for v in fb], "map tiles", map_tiles, "sites", len(near_sites), "dem", dem_b, "calc_here", calc_here)
zone = dict(total=f"≈ {size(total)}", tiles=f"{fr_int(map_tiles)} tuiles · données ouvertes {size(ant_b + lev_b + zones_b)}",
            rows=[["Réseau mobile · calculé", f"{len(near_sites)} sites ({size(ant_b)}) · {size(dem_b)} d'altitudes pour le calcul, effacées ensuite · résultat {size(lev_b)}"],
                  ["Zones de quiétude de la faune", f"{zones_in} zones · {size(zones_b)} · Biodiv'Sports du 08/12/2026"]],
            frame=list(FRAME), top=FRAME[1] + FRAME[3] + 22)

# ---------- texts ----------
c = q["center"]
DIRS = None
D = dict(
    reseau=dict(win=dict(fond="fond-vercors.jpg", scale="1:" + f"{round(M / (0.0254 / 160)):,}", zoom=13, bar="1 km", barPx=round(1000 / M, 1)),
                ov=dict(A="reseau-A.png", B="reseau-B.png", C="reseau-C.png", tous="reseau-tous.png", arcep="reseau-A.png"),
                antennas=info["antennas"], me=q["me"], near=q["near"], nearText=q["nearText"], nearDetail=q["nearDetail"],
                centerText=c["text"], centerAlt=c["alt"], centerClass=c["sfr"], centerAll=c["tous"], sites=str(info["used"]),
                antSheet=q["antSheet"], calcHere=f"≈ {size(calc_here)}", memberB=q.get("memberB")),
    quietude=dict(zones=[dict(d=z["d"], active=z["active"], reg=z.get("reg", False)) for z in q["zones"]],
                  zonesOnNet=[dict(d=z["d"], active=z["active"], reg=z.get("reg", False)) for z in q["zones"]],
                  month="décembre", count=str(len(q["zones"])),
                  caption="Formes dessinées pour l'aperçu.",
                  sheet=dict(title="Tétras-lyre", fig="Zone de quiétude · hivernage et reproduction",
                             months=[1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1], cur=11,
                             period="Période sensible : de décembre à juin. Active ce mois-ci.",
                             practices=["Terrestre", "Aérien"],
                             text="L'hiver, le tétras-lyre s'abrite dans des igloos creusés dans la neige, en lisière de forêt. Dérangé, il s'envole et brûle des réserves qu'il ne peut pas refaire : restez sur les itinéraires, évitez les lisières et les bosquets.",
                             foot="Texte et structure d'exemple. Saisie par le gestionnaire de l'espace · mise à jour le 14/11/2026 · données Biodiv'Sports."),
                  route=q["route"], routeAvoid=q["routeAvoid"], start=q["start"], end=q["end"],
                  routeFigs=q["routeFigs"], routeAvoidFigs=q["routeAvoidFigs"], crossText=q["crossText"],
                  meIn=q["meIn"], routeShift=max(0, round(q["end"]["y"] - 350)), alertText="Tétras-lyre · jusqu'au 30 juin. Restez sur l'itinéraire."),
    dates=dict(anfr="03/12/2026", arcep="30/06/2026 (2026 T2)", biodiv="08/12/2026"),
    palettes=dict(A=["#1565c0", "#42a5f5", "#90caf9", "#d32f2f"], B=["#2e7d32", "#c0ca33", "#fb8c00", "#e53935"],
                  C=["rgba(0,0,0,0)", "rgba(0,0,0,0)", "#fb8c00", "#d32f2f"]),
    zone=zone,
    calage=dict(arcepNone=fr(cal["arcep_none_pct"]) + " %", modelNone=fr(cal["tous_default"]["model_none_pct"]) + " %",
                both=fr(cal["tous_default"]["both_pct"]) + " %", arcepOnly=fr(cal["tous_default"]["arcep_only_pct"]) + " %",
                modelOnly=fr(cal["tous_default"]["model_only_pct"]) + " %", agree=fr(cal["tous_default"]["agreement_pct"], 0) + " %",
                thr=fr(cal["threshold_for_arcep_area_db"]) .replace("-", "−") + " dB", sites=str(cal["sites_used"]),
                calc=f"{fr_int(cal['calc_s'])} s en Python"),
    lead="Données des aperçus : antennes réelles du fichier de l'ANFR du 03/12/2026 (Licence Ouverte), relief Terrarium (données ouvertes), "
         "niveaux calculés par le prototype de la session (rapport § 4) ; zones de quiétude et itinéraire dessinés pour l'aperçu ; "
         "carte ARCEP réelle seulement pour la mesure de Cervières (bande 11). Les écrans actuels viennent des tests de rendu Robolectric.")
tpl = open(TOOLS + "index.tpl.html").read()
js = open(TOOLS + "pages.js").read()
html = tpl.replace("const D = /*DATA*/{};", "const D = " + json.dumps(D, ensure_ascii=False) + ";")
html = html.replace('<script src="pages.js"></script>', "<script>\n" + js + "\n</script>")
open(DST + "index.html", "w").write(html)
json.dump(dict(calc_here=calc_here, frame_bbox=fb, map_tiles=map_tiles, near_sites=len(near_sites), ant_b=ant_b, dem_b=dem_b, lev_b=lev_b,
               total=total, screen_bbox=screen), open(B + "weights.json", "w"), indent=1)
print("index.html", len(html), "octets ; zone", zone)
