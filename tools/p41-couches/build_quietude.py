"""Quiet zones, example route, positions and texts of the previews on the Vercors window (CSS px, 360 x 760).

Zones: shapes drawn for the previews (Biodiv'Sports is out of reach from the design session); names of the
Biodiv'Sports catalogue (species zones, the regulatory zone of the national nature reserve). Route: least walking
time on the relief (DIN 33466 per step, cliffs refused), then the same with the active zone weighted like a BRouter
polygon. Network texts: classes of the computed layer at the centre, the nearest « moyen » cell, the antenna sheet.
"""
import json, math, heapq, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dem import ground_m_per_px, px_to_lonlat, lonlat_to_px

WORK = os.environ.get("P41_WORK", os.path.join(os.path.expanduser("~"), ".cache", "toolmap", "p41-couches"))
B = WORK + "/"
OUT = B + "out-vercors/"
info = json.load(open(OUT + "reseau-info.json"))
geo = info["geo"]
z2 = np.load(OUT + "elev.npy").astype(np.float64)  # 1520 x 720 (scale 2)
Z = z2.reshape(760, 2, 360, 2).mean(axis=(1, 3))   # CSS grid
lat_c = (geo["north"] + geo["south"]) / 2
M = ground_m_per_px(lat_c, 13)                       # metres per CSS px
print("m/px", round(M, 2))


def lonlat(x, y):
    return px_to_lonlat(geo["x0"] + x, geo["y0"] + y, 13)


# ---------- zones (closed Catmull-Rom curves through control points) ----------
def smooth_closed(pts, n=10):
    out = []
    k = len(pts)
    for i in range(k):
        p0, p1, p2, p3 = pts[i - 1], pts[i], pts[(i + 1) % k], pts[(i + 2) % k]
        for t in np.linspace(0, 1, n, endpoint=False):
            t2, t3 = t * t, t * t * t
            out.append(tuple(0.5 * ((2 * p1[j]) + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2 + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in range(2)))
    return out


def path_d(pts, closed=True):
    s = "M" + " L".join(f"{x:.1f} {y:.1f}" for x, y in pts)
    return s + (" Z" if closed else "")


def inside(poly, x, y):
    c = False
    n = len(poly)
    for i in range(n):
        x1, y1 = poly[i]
        x2, y2 = poly[(i + 1) % n]
        if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1:
            c = not c
    return c


# Crest line (western edge of the reserve): highest point of each row between x 70 and 215, smoothed.
xs = []
for y in range(760):
    row = Z[y, 70:216]
    xs.append(70 + int(np.argmax(row)))
xs = np.convolve(np.pad(np.array(xs, float), 40, mode="edge"), np.ones(81) / 81, mode="valid")
crest = [(float(xs[y]), float(y)) for y in range(0, 760, 8)] + [(float(xs[759]), 759.0)]
reserve = [(-30.0, -30.0), (crest[0][0], -30.0)] + crest + [(crest[-1][0], 790.0), (-30.0, 790.0)]
tetras_ctrl = [(166, 240), (194, 226), (228, 230), (252, 248), (248, 276), (222, 292), (190, 290), (166, 268)]
aigle_ctrl = [(128, 92), (152, 80), (170, 126), (176, 196), (166, 258), (146, 262), (138, 196), (126, 136)]
tetras2_ctrl = [(18, 610), (58, 596), (92, 618), (96, 668), (64, 700), (26, 690), (10, 650)]
tetras = smooth_closed(tetras_ctrl)
aigle = smooth_closed(aigle_ctrl)
tetras2 = smooth_closed(tetras2_ctrl)
zones = [dict(d=path_d(reserve), reg=True, active=True, name="Réserve naturelle nationale des Hauts-Plateaux du Vercors"),
         dict(d=path_d(tetras), active=True, name="Tétras-lyre"),
         dict(d=path_d(tetras2), active=True, name="Tétras-lyre"),
         dict(d=path_d(aigle), active=False, name="Aigle royal")]

# ---------- route ----------
S = 2  # Dijkstra on a 2-CSS-px grid
Zc = Z.reshape(380, 2, 180, 2).mean(axis=(1, 3))
h, w = Zc.shape
step = M * S
mask_tetras = np.zeros((h, w), bool)
for yy in range(h):
    for xx in range(w):
        mask_tetras[yy, xx] = inside(tetras, xx * S + 1, yy * S + 1)


def din_hours(d, dz):
    th = d / 4000.0
    tv = dz / 300.0 if dz > 0 else -dz / 500.0
    return max(th, tv) + min(th, tv) / 2


def route(a, b, avoid=False, weight=20.0):
    ax, ay = a[0] // S, a[1] // S
    bx, by = b[0] // S, b[1] // S
    dist = np.full((h, w), np.inf)
    prev = -np.ones((h, w), dtype=np.int64)
    dist[ay, ax] = 0
    pq = [(0.0, ay, ax)]
    nb = [(-1, -1), (-1, 0), (-1, 1), (0, -1), (0, 1), (1, -1), (1, 0), (1, 1)]
    while pq:
        dcur, y, x = heapq.heappop(pq)
        if dcur > dist[y, x]:
            continue
        if (y, x) == (by, bx):
            break
        for dy, dx in nb:
            ny, nx = y + dy, x + dx
            if not (0 <= ny < h and 0 <= nx < w):
                continue
            d = step * (1.4142 if dy and dx else 1.0)
            dz = Zc[ny, nx] - Zc[y, x]
            sl = abs(dz) / d
            if sl > 0.85:
                continue
            c = din_hours(d, dz) * (1 + 3 * max(0.0, sl - 0.45))
            if avoid and mask_tetras[ny, nx]:
                c *= weight
            nd = dcur + c
            if nd < dist[ny, nx]:
                dist[ny, nx] = nd
                prev[ny, nx] = y * w + x
                heapq.heappush(pq, (nd, ny, nx))
    p = []
    cur = by * w + bx
    while cur >= 0:
        y, x = divmod(cur, w)
        p.append((x * S + 1.0, y * S + 1.0))
        cur = prev[y, x]
    return p[::-1]


def simplify(pts, tol):
    if len(pts) < 3:
        return pts
    a, b = np.array(pts[0]), np.array(pts[-1])
    ab = b - a
    L = np.hypot(*ab) or 1.0
    dmax, imax = 0, 0
    for i in range(1, len(pts) - 1):
        d = abs(ab[0] * (pts[i][1] - a[1]) - ab[1] * (pts[i][0] - a[0])) / L
        if d > dmax:
            dmax, imax = d, i
    if dmax > tol:
        return simplify(pts[:imax + 1], tol)[:-1] + simplify(pts[imax:], tol)
    return [pts[0], pts[-1]]


def chaikin(pts, it=2):
    for _ in range(it):
        out = [pts[0]]
        for p, q in zip(pts[:-1], pts[1:]):
            out += [(0.75 * p[0] + 0.25 * q[0], 0.75 * p[1] + 0.25 * q[1]), (0.25 * p[0] + 0.75 * q[0], 0.25 * p[1] + 0.75 * q[1])]
        out.append(pts[-1])
        pts = out
    return pts


def stats(pts):
    # Along the drawn line, elevations every 5 m, smoothed like a track (moving average over 60 m), DIN 33466.
    L = 0.0
    el = []
    for p, q in zip(pts[:-1], pts[1:]):
        seg = math.hypot(q[0] - p[0], q[1] - p[1]) * M
        n = max(1, int(seg / 5))
        for t in np.linspace(0, 1, n, endpoint=False):
            x, y = p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t
            el.append(z2[min(int(y * 2), 1519), min(int(x * 2), 719)])
        L += seg
    el = np.convolve(np.pad(np.array(el), 6, mode="edge"), np.ones(13) / 13, mode="valid")
    dz = np.diff(el)
    up, down = float(dz[dz > 0].sum()), float(-dz[dz < 0].sum())
    th = L / 4000.0
    tv = up / 300.0 + down / 500.0
    t = max(th, tv) + min(th, tv) / 2
    return L, up, down, t


def fr_km(m):
    return f"{m / 1000:.1f}".replace(".", ",") + " km"


def fr_int(v):
    return f"{int(round(v)):,}".replace(",", " ")


def fr_time(hours):
    mins = int(round(hours * 60 / 5.0) * 5)
    return f"{mins // 60} h {mins % 60:02d}"


summit = np.unravel_index(np.argmax(Z[380:480, 100:200]), (100, 100))
END = (100 + int(summit[1]), 380 + int(summit[0]))
START = (250, 150)
print("start elev", round(Z[START[1], START[0]]), "summit", END, round(Z[END[1], END[0]]))
r1 = route(START, END)
r2 = route(START, END, avoid=True)
crosses = sum(mask_tetras[int(y) // S, int(x) // S] for x, y in r1)
crosses2 = sum(mask_tetras[int(y) // S, int(x) // S] for x, y in r2)
print("route points", len(r1), "in zone", crosses, "| avoid", len(r2), "in zone", crosses2)
in_res = sum(inside(reserve, x, y) for x, y in r1)
print("route points in the reserve", in_res)
cross_text = "1 zone de quiétude active : tétras-lyre, jusqu'au 30 juin" + (" ; entre dans 1 réserve naturelle" if in_res else "")
json.dump(dict(r1=r1, r2=r2), open(OUT + "routes-raw.json", "w"))
d1 = chaikin(simplify(r1, 1.6))
d2 = chaikin(simplify(r2, 1.6))
s1, s2 = stats(d1), stats(d2)


def figs(s, full=True):
    L, up, down, t = s
    return f"{fr_km(L)} · ↑ {fr_int(up)} m · ↓ {fr_int(down)} m · {fr_time(t)}" if full else f"{fr_km(L)} · ↑ {fr_int(up)} m · {fr_time(t)}"


print("route", figs(s1), "| évitée", figs(s2))

# ---------- network texts ----------
cls_sfr = np.load(OUT + "cls-sfr-voix.npy")
cls_tous = np.load(OUT + "cls-tous-voix.npy")
NAMES = ["aucun", "faible", "moyen", "bon"]
cx, cy = 180, 380
clat_lon = lonlat(cx, cy)
center = dict(text=f"{clat_lon[1]:.5f}° N, {clat_lon[0]:.5f}° E".replace(".", ","), alt=f"{fr_int(Z[cy, cx])} m",
              sfr=NAMES[int(cls_sfr[cy * 2, cx * 2])], tous=NAMES[int(cls_tous[cy * 2, cx * 2])])
print("centre", center)
# « me »: on the plateau, a cell where SFR is « aucun » or « faible »; nearest cell where SFR is at least « moyen ».
good = np.argwhere(cls_sfr[::2, ::2] >= 2)
best = None
for y in range(110, 640, 3):
    for x in range(50, 310, 3):
        if cls_sfr[y * 2, x * 2] != 0:
            continue
        dd = np.hypot(good[:, 1] - x, good[:, 0] - y)
        k = int(np.argmin(dd))
        dm = float(dd[k] * M)
        if 300 <= dm <= 900 and (best is None or dm > best[2]):
            best = ((x, y), (int(good[k, 1]), int(good[k, 0])), dm)
if best is None:
    raise SystemExit("no « aucun » cell 450-900 m from a « moyen » one")
me, near, dist_m = best
ang = (math.degrees(math.atan2(near[0] - me[0], -(near[1] - me[1]))) + 360) % 360
DIRS = ["au nord", "au nord-est", "à l'est", "au sud-est", "au sud", "au sud-ouest", "à l'ouest", "au nord-ouest"]
dirtxt = DIRS[int((ang + 22.5) // 45) % 8]
dz = Z[near[1], near[0]] - Z[me[1], me[0]]
near_text = f"{fr_int(round(dist_m, -1))}\u00a0m"
near_detail = f"{dirtxt} · {fr_int(abs(round(dz, -1)))} m plus {'haut' if dz > 0 else 'bas'}"
print("me", me, NAMES[int(cls_sfr[me[1] * 2, me[0] * 2])], "near", near, near_text, near_detail)

# ---------- antenna sheet (site 581804) ----------
sites = json.load(open(B + "data/anfr-vercors.json"))
s = [x for x in sites if x["sup_id"] == "581804"][0]
OPN = {"orange": "Orange", "sfr": "SFR", "bouygues": "Bouygues Telecom", "free": "Free"}
rows = []
for op in ("bouygues", "free", "orange", "sfr"):
    sy = [x for x in s["systems"] if x[0] == op]
    if not sy:
        continue
    gens = sorted({x[2] for x in sy})
    bands = sorted({int(x[1].split()[-1]) for x in sy})
    az = sy[0][3].replace("|", "°, ") + "°"
    since = s["dates"].get(op, "")
    since = f"{since[8:10]}/{since[5:7]}/{since[0:4]}" if since else ""
    rows.append([f"{OPN[op]} · {', '.join(gens)}", f"{', '.join(str(b) for b in bands)} MHz · secteurs {az} · depuis le {since}"])
ant = dict(title="Pylône · Gresse-en-Vercors", fig=f"{fr_int(s['height'])} m · {len(rows)} opérateurs · support ANFR {s['sup_id']}",
           rows=rows, foot="Lieu-dit Tourtelier. Fichier de l'ANFR du 03/12/2026, licence ouverte. La position, les secteurs et la hauteur sont déclarés par les opérateurs.")

# Member B of the group preview: a cell with no network at all (« tous ») above the members panel.
mb = None
for y in range(100, 290, 4):
    for x in range(40, 330, 4):
        if cls_tous[y * 2, x * 2] == 0 and cls_tous[y * 2 - 8:y * 2 + 8, x * 2 - 8:x * 2 + 8].max() == 0:
            mb = (x, y)
            break
    if mb:
        break
print("member B", mb)
res = dict(memberB=dict(x=mb[0], y=mb[1]) if mb else None, zones=zones, route=path_d(d1, False), routeAvoid=path_d(d2, False), start=dict(x=START[0], y=START[1]), end=dict(x=END[0], y=END[1]),
           routeFigs=figs(s1), routeAvoidFigs=figs(s2), routeFigsShort=figs(s1, False), routeAvoidFigsShort=figs(s2, False),
           center=center, me=dict(x=me[0], y=me[1]), near=dict(x=near[0], y=near[1]), nearText=near_text, nearDetail=near_detail,
           antSheet=ant, crossPts=int(crosses), inReserve=int(in_res), crossText=cross_text, m_per_px=M,
           meIn=dict(x=round(sum(p[0] for p in tetras) / len(tetras), 1), y=round(sum(p[1] for p in tetras) / len(tetras), 1)))
json.dump(res, open(OUT + "quietude.json", "w"), ensure_ascii=False, indent=1)
print(json.dumps(ant, ensure_ascii=False, indent=1))
