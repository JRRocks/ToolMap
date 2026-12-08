#!/usr/bin/env python3
"""Made-up topographic map of the previews of P41.6 to P41.8 (docs/previews/p41-sortie/carte.svg), session p41-sortie.

No real place: three gaussian hills, contours every 50 m by marching squares, forests, a lake, a road, the trail from
the car park (70, 646) to the summit (262, 152). The drawing goes up to y = -TOP above the summit, so that a preview
can move the map down when the walker is near the top of the screen (index.html, data-shift).

    python3 tools/sortie/carte.py
"""

import math
import os
import random
W, H = 360, 780
TOP = 320  # drawing above y = 0
random.seed(7)

def smooth_closed(pts):
    # Catmull-Rom to cubic Bezier, closed
    n = len(pts); d = []
    d.append(f"M{pts[0][0]:.1f},{pts[0][1]:.1f}")
    for i in range(n):
        p0 = pts[(i - 1) % n]; p1 = pts[i]; p2 = pts[(i + 1) % n]; p3 = pts[(i + 2) % n]
        c1 = (p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6)
        c2 = (p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6)
        d.append(f"C{c1[0]:.1f},{c1[1]:.1f} {c2[0]:.1f},{c2[1]:.1f} {p2[0]:.1f},{p2[1]:.1f}")
    return " ".join(d) + "Z"

def smooth_open(pts):
    n = len(pts); d = [f"M{pts[0][0]:.1f},{pts[0][1]:.1f}"]
    for i in range(n - 1):
        p0 = pts[max(i - 1, 0)]; p1 = pts[i]; p2 = pts[i + 1]; p3 = pts[min(i + 2, n - 1)]
        c1 = (p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6)
        c2 = (p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6)
        d.append(f"C{c1[0]:.1f},{c1[1]:.1f} {c2[0]:.1f},{c2[1]:.1f} {p2[0]:.1f},{p2[1]:.1f}")
    return " ".join(d)

# Terrain: elevation = sum of gaussian hills, contours by sampling radial distance from peaks
peaks = [(262, 150, 2071, 210, 1.0), (70, 130, 1930, 150, 0.8), (330, 470, 1700, 170, 0.6)]
def elev(x, y):
    base = 1100 + (780 - y) * 0.18
    e = base
    for (px, py, top, spread, w) in peaks:
        d2 = ((x - px) ** 2 + ((y - py) * 0.85) ** 2) / (spread ** 2)
        e += (top - 1100 - (780 - py) * 0.18) * math.exp(-d2) * 1.0
    # ridge between summit and col
    e += 60 * math.sin(x / 37.0) * math.cos(y / 53.0)
    return e

# marching squares contours
step = 4
xs = list(range(-8, W + 9, step)); ys = list(range(-TOP - 8, H + 9, step))
grid = [[elev(x, y) for x in xs] for y in ys]
def contours(level):
    segs = []
    for j in range(len(ys) - 1):
        for i in range(len(xs) - 1):
            v = [grid[j][i], grid[j][i + 1], grid[j + 1][i + 1], grid[j + 1][i]]
            c = [(xs[i], ys[j]), (xs[i + 1], ys[j]), (xs[i + 1], ys[j + 1]), (xs[i], ys[j + 1])]
            idx = sum((1 << k) for k in range(4) if v[k] > level)
            if idx in (0, 15): continue
            pts = []
            for k in range(4):
                a, b = k, (k + 1) % 4
                if (v[a] > level) != (v[b] > level):
                    t = (level - v[a]) / (v[b] - v[a])
                    pts.append((c[a][0] + t * (c[b][0] - c[a][0]), c[a][1] + t * (c[b][1] - c[a][1])))
            if len(pts) == 2: segs.append(pts)
            elif len(pts) == 4: segs.append(pts[:2]); segs.append(pts[2:])
    # chain segments
    from collections import defaultdict
    key = lambda p: (round(p[0], 2), round(p[1], 2))
    adj = defaultdict(list)
    for s in segs:
        adj[key(s[0])].append(s); adj[key(s[1])].append(s)
    used = set(); lines = []
    for s in segs:
        if id(s) in used: continue
        used.add(id(s)); line = [s[0], s[1]]
        for end in (1, 0):
            while True:
                tip = line[-1] if end == 1 else line[0]
                nxt = None
                for t in adj[key(tip)]:
                    if id(t) not in used: nxt = t; break
                if nxt is None: break
                used.add(id(nxt))
                other = nxt[1] if key(nxt[0]) == key(tip) else nxt[0]
                if end == 1: line.append(other)
                else: line.insert(0, other)
        lines.append(line)
    out = []
    for l in lines:
        if len(l) < 4: continue
        simp = l[::3] + [l[-1]]
        out.append(smooth_open(simp))
    return out

parts = []
parts.append(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H + TOP}" viewBox="0 {-TOP} {W} {H + TOP}">')
parts.append(f'<rect x="0" y="{-TOP}" width="{W}" height="{H + TOP}" fill="#EEF0DC"/>')
# forests (lower slopes)
forests = [
    [(0,520),(40,500),(95,515),(120,560),(110,610),(60,600),(30,640),(0,660)],
    [(150,560),(200,520),(260,540),(300,600),(290,680),(230,700),(180,660),(160,610)],
    [(0,330),(30,300),(60,320),(55,380),(20,420),(0,430)],
    [(300,330),(340,300),(360,310),(360,420),(320,410),(295,380)],
    [(0,-250),(45,-270),(80,-230),(70,-170),(30,-150),(0,-160)],
    [(290,-290),(330,-300),(360,-280),(360,-190),(325,-200),(300,-240)],
]
for f in forests:
    jitter = [(x + random.uniform(-6, 6), y + random.uniform(-6, 6)) for x, y in f]
    parts.append(f'<path d="{smooth_closed(jitter)}" fill="#D4E6BC" stroke="#BFD6A2" stroke-width="0.8"/>')
# scree near the summit
parts.append(f'<path d="{smooth_closed([(222,118),(250,100),(290,104),(305,130),(292,170),(255,182),(228,164)])}" fill="#E4E0D6" stroke="#D2CCBF" stroke-width="0.6"/>')
# contours
for lvl in range(1150, 2100, 50):
    idx = (lvl % 250 == 0)
    for d in contours(lvl):
        parts.append(f'<path d="{d}" fill="none" stroke="{"#BE9A6A" if idx else "#D2B993"}" stroke-width="{1.1 if idx else 0.6}"/>')
# lake and stream
parts.append(f'<path d="{smooth_closed([(78,282),(102,272),(122,284),(118,304),(96,312),(80,302)])}" fill="#B7DCF2" stroke="#7FB8DE" stroke-width="0.8"/>')
parts.append(f'<path d="{smooth_open([(96,312),(90,350),(70,400),(62,450),(40,500),(26,560),(10,620),(-4,700)])}" fill="none" stroke="#7FB8DE" stroke-width="1.6"/>')
# a tarn north of the summit
parts.append(f'<path d="{smooth_closed([(168,-92),(190,-102),(208,-90),(202,-72),(180,-66),(166,-76)])}" fill="#B7DCF2" stroke="#7FB8DE" stroke-width="0.8"/>')
# road to the car park
road = smooth_open([(-10,770),(20,735),(45,700),(62,668),(70,646)])
parts.append(f'<path d="{road}" fill="none" stroke="#A9A9A9" stroke-width="6.5" stroke-linecap="round"/>')
parts.append(f'<path d="{road}" fill="none" stroke="#FFFFFF" stroke-width="4.5" stroke-linecap="round"/>')
# hiking trail (outbound): car park -> walker -> col -> summit
trail = [(70,646),(92,612),(84,580),(110,548),(104,512),(132,480),(142,446),(150,420),(170,388),(186,356),(205,312),(222,272),(232,236),(246,200),(256,172),(262,152)]
parts.append(f'<path d="{smooth_open(trail)}" fill="none" stroke="#B5472F" stroke-width="1.3" stroke-dasharray="4 3"/>')
# second trail to the lake
parts.append(f'<path d="{smooth_open([(150,420),(128,380),(112,340),(104,314)])}" fill="none" stroke="#B5472F" stroke-width="1.1" stroke-dasharray="4 3"/>')
# summit triangle and labels
def text(x, y, s, size=9.5, color="#5B4A36", italic=False, weight=400, anchor="start"):
    st = ' font-style="italic"' if italic else ''
    parts.append(f'<text x="{x}" y="{y}" font-family="Roboto, Arial, sans-serif" font-size="{size}" fill="{color}" font-weight="{weight}" text-anchor="{anchor}"{st} paint-order="stroke" stroke="#F4F5E8" stroke-width="2.2">{s}</text>')
parts.append('<path d="M262,145 l5,8 h-10z" fill="#5B4A36"/>')
text(270, 150, "Pointe de la Combe", 9.5, weight=500)
text(270, 161, "2071", 8.5)
parts.append('<path d="M70,123 l5,8 h-10z" fill="#5B4A36"/>')
text(78, 128, "Le Grand Mont", 8.5)
text(78, 138, "1930", 8)
text(214, 316, "Col du Plan", 8.5)
text(214, 326, "1812", 8)
text(124, 296, "Lac Vert", 8.5, color="#2F6F99", italic=True)
text(205, 630, "Bois des Fayes", 9, color="#4E7A35", italic=True)
text(18, 560, "Combe Noire", 8.5, color="#6B5B45", italic=True)
text(212, -60, "Lac du Mont", 8.5, color="#2F6F99", italic=True)
# car park
parts.append('<rect x="63" y="639" width="14" height="14" rx="2.5" fill="#2F6FB5"/>')
parts.append('<text x="70" y="650.5" font-family="Roboto, Arial, sans-serif" font-size="11" font-weight="700" fill="#fff" text-anchor="middle">P</text>')
text(82, 650, "Parking des Granges", 8.5, color="#2F4F70")
text(82, 660, "1180", 8)
parts.append('</svg>')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'docs', 'previews', 'p41-sortie', 'carte.svg')
with open(out, 'w', encoding='utf-8') as f:
    f.write("\n".join(parts) + "\n")
print("ok", sum(len(p) for p in parts))
