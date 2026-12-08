"""Map backgrounds and figures of the p41-relief previews, computed from real elevations (Terrarium tiles) around a
public test place (Chamonix town centre). Writes JPEG map backgrounds and data.js, read by
docs/previews/p41-relief/index.html.

Usage: make_previews.py <dem cache> <output folder>
"""
import datetime as dt
import json
import math
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dem as D  # noqa: E402
import horizon as H  # noqa: E402
import shadow as SH  # noqa: E402
import sun as S  # noqa: E402
import view as V  # noqa: E402

cache, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
LAT, LON = 45.9237, 6.8694                    # town centre, a public place
TZ = dt.timezone(dt.timedelta(hours=1))       # CET in December
DAY = dt.date(2026, 12, 8)
SHADOW_TIME = dt.datetime(2026, 12, 8, 10, 30, tzinfo=TZ)
TZ_SUMMER = dt.timezone(dt.timedelta(hours=2))  # CEST
SUMMER_DAY = dt.date(2027, 6, 21)                # the next June solstice, a Monday
SUMMER_TIME = dt.datetime(2027, 6, 21, 10, 30, tzinfo=TZ_SUMMER)
DAYS_FR = ["lun.", "mar.", "mer.", "jeu.", "ven.", "sam.", "dim."]
MONTHS_FR = ["janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc."]
W_CSS, H_CSS, DPR = 412, 892, 2
S13 = 1.505                                   # z13 pixels per CSS pixel (about 20 m per CSS pixel)
ANCHOR = (206.0, 250.0)                       # where the town centre sits on the screen (CSS px)
dem = D.Dem(cache)
cell13 = D.metres_per_px(LAT, 13)
cx13, cy13 = D.lonlat_to_px(LON, LAT, 13)


def ms(t):
    return t.timestamp() * 1000.0


def hm(epoch_ms, tz=None):
    """Local time rounded to the nearest minute, as the app shows it."""
    return dt.datetime.fromtimestamp((epoch_ms + 30000.0) / 1000.0, tz or TZ).strftime("%H:%M")


# Device pixel centres -> global z13 pixel coordinates.
wd, hd = W_CSS * DPR, H_CSS * DPR
ix = (np.arange(wd) + 0.5) / DPR
iy = (np.arange(hd) + 0.5) / DPR
X = cx13 + (ix[None, :] - ANCHOR[0]) * S13 + np.zeros((hd, 1))
Y = cy13 + (iy[:, None] - ANCHOR[1]) * S13 + np.zeros((1, wd))
E = dem.sample(13, X.ravel(), Y.ravel()).reshape(hd, wd)
print(f"map: {wd}x{hd} device px, {W_CSS * S13 * cell13 / 1000:.1f} x {H_CSS * S13 * cell13 / 1000:.1f} km, "
      f"elevation {np.nanmin(E):.0f}..{np.nanmax(E):.0f} m, missing {int(np.isnan(E).sum())}")
E = np.where(np.isnan(E), np.nanmin(E), E)
cell_d = cell13 * S13 / DPR                    # metres per device pixel
dzy, dzx = np.gradient(E, cell_d)             # image rows go south
dzn = -dzy                                    # slope toward the north
norm = np.sqrt(1.0 + dzx * dzx + dzn * dzn)


def to_css(gx, gy):
    return ANCHOR[0] + (gx - cx13) / S13, ANCHOR[1] + (gy - cy13) / S13


# --- Base map: hypsometric tint, hillshade from the north-west, contours every 100 m.
stops = [(500, (224, 232, 205)), (1200, (231, 236, 212)), (1800, (237, 234, 216)), (2400, (241, 238, 228)),
         (3000, (246, 245, 241)), (4900, (252, 252, 252))]
alts = np.array([s[0] for s in stops], dtype=float)
tint = np.stack([np.interp(E, alts, [s[1][c] for s in stops]) for c in range(3)], axis=-1)
la, laz = math.radians(45.0), math.radians(315.0)
light = (math.sin(laz) * math.cos(la), math.cos(laz) * math.cos(la), math.sin(la))
hs = (-dzx * light[0] - dzn * light[1] + light[2]) / norm
base = tint * (0.68 + 0.32 * np.clip(hs / math.sin(la), 0.0, 1.25))[..., None]
c100 = np.floor(E / 100.0)
c500 = np.floor(E / 500.0)
edge100 = np.zeros(E.shape, bool)
edge500 = np.zeros(E.shape, bool)
edge100[:, :-1] |= c100[:, :-1] != c100[:, 1:]
edge100[:-1, :] |= c100[:-1, :] != c100[1:, :]
edge500[:, :-1] |= c500[:, :-1] != c500[:, 1:]
edge500[:-1, :] |= c500[:-1, :] != c500[1:, :]
edge500[1:, :] |= edge500[:-1, :].copy()
brown = np.array([150.0, 110.0, 72.0])
base = np.where(edge100[..., None], base * 0.70 + brown * 0.30, base)
base = np.where(edge500[..., None], base * 0.35 + brown * 0.65, base)
base = np.clip(base, 0, 255)


def save(rgb, name):
    Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8)).save(os.path.join(out, name), quality=86, optimize=True)


def over(rgb, color, alpha):
    return rgb * (1.0 - alpha[..., None]) + np.array(color, float) * alpha[..., None]


save(base, "carte.jpg")

# --- Shadow of the relief at SHADOW_TIME: sweep on a composite grid (z13 near, coarser zooms far away).
el, az = S.position(ms(SHADOW_TIME), LAT, LON)
dd, cells, reach = SH.depth_at(dem, X, Y, float(E.min()), az, el, cell13)
shade = np.clip(dd / 6.0, 0.0, 1.0)
sun_vec = (math.sin(math.radians(az)) * math.cos(math.radians(el)),
           math.cos(math.radians(az)) * math.cos(math.radians(el)), math.sin(math.radians(el)))
cos_inc = (-dzx * sun_vec[0] - dzn * sun_vec[1] + sun_vec[2]) / norm
warm = 0.34 * np.clip((cos_inc - 0.30) / 0.60, 0.0, 1.0) * (1.0 - shade)
save(over(base, (35, 57, 91), 0.46 * shade), "carte-ombre-a.jpg")
save(over(over(base, (245, 176, 65), warm), (35, 57, 91), 0.46 * shade), "carte-ombre-b.jpg")
x_town, y_town = ANCHOR
town_i, town_j = int(y_town * DPR), int(x_town * DPR)
visible_rows = slice(0, 470 * DPR)
print(f"shadow {SHADOW_TIME:%H:%M}: sun az {az:.1f} el {el:.1f}, reach {reach / 1000:.1f} km, sweep {cells} cells, "
      f"shadowed {np.mean(dd[visible_rows] > 0) * 100:.0f}% of the visible map, town centre depth {dd[town_i, town_j]:.0f} m")

# --- Sun card for the town centre: horizon, sun path, times; on the previews' day and on the next June solstice, when
# the sun rises in the north-east and climbs to 67 degrees (the strip widens, spec § 5).
haz, hor, hdist, helev, ground = H.horizon(dem, LAT, LON, step_deg=0.5, max_dist=60000.0)


def sun_card(day, tz, first_hour, last_hour):
    day_utc = ms(dt.datetime(day.year, day.month, day.day, tzinfo=dt.timezone.utc))
    local_midnight = ms(dt.datetime(day.year, day.month, day.day, tzinfo=tz))
    ev = S.day_events(day_utc, LAT, LON)
    direct = H.direct_sun(haz, hor, LAT, LON, local_midnight)
    path = []
    for k in range(0, (last_hour - first_hour) * 60 + 1, 4):
        t = local_midnight + (first_hour * 60 + k) * 60000.0
        e, a = S.position(t, LAT, LON)
        h = float(np.interp(a, np.append(haz, 360.0), np.append(hor, hor[0])))
        path.append([round(a, 2), round(e, 2), bool(e + 0.266 > h), hm(t, tz)])
    noon_el, noon_az = S.position(ev["noon"], LAT, LON)
    return {
        "ground": round(ground), "horizon": [[float(a), round(float(h), 2)] for a, h in zip(haz, hor)],
        "path": path, "direct": [[hm(a, tz), hm(b, tz)] for a, b in direct],
        "direct_minutes": round(sum(b - a for a, b in direct) / 60000.0),
        "noon": hm(ev["noon"], tz), "noon_el": round(noon_el, 1),
        "events": {k: hm(v, tz) for k, v in ev.items() if v is not None and k != "noon"},
        "south_horizon": round(float(hor[int(180 / 0.5)]), 1), "south_dist_km": round(float(hdist[int(180 / 0.5)]) / 1000, 1),
        "rise_az": round(S.position(ev["sun_rise"], LAT, LON)[1], 1), "set_az": round(S.position(ev["sun_set"], LAT, LON)[1], 1),
        "date": f"{DAYS_FR[day.weekday()]} {day.day} {MONTHS_FR[day.month - 1]}",
    }


card = sun_card(DAY, TZ, 6, 19)
card_summer = sun_card(SUMMER_DAY, TZ_SUMMER, 4, 23)
for name, c in (("card", card), ("summer card", card_summer)):
    print(f"{name} {c['date']}: ground {c['ground']} m, direct sun {c['direct']}, noon {c['noon']} ({c['noon_el']} deg), "
          f"rise az {c['rise_az']}, set az {c['set_az']}, events {c['events']}")

# Shadow and sun-facing slopes on the summer morning (choice 2 b), behind the summer card.
el_s, az_s = S.position(ms(SUMMER_TIME), LAT, LON)
dd_s, cells_s, reach_s = SH.depth_at(dem, X, Y, float(E.min()), az_s, el_s, cell13)
shade_s = np.clip(dd_s / 6.0, 0.0, 1.0)
sun_s = (math.sin(math.radians(az_s)) * math.cos(math.radians(el_s)),
         math.cos(math.radians(az_s)) * math.cos(math.radians(el_s)), math.sin(math.radians(el_s)))
cos_s = (-dzx * sun_s[0] - dzn * sun_s[1] + sun_s[2]) / norm
warm_s = 0.34 * np.clip((cos_s - 0.30) / 0.60, 0.0, 1.0) * (1.0 - shade_s)
save(over(over(base, (245, 176, 65), warm_s), (35, 57, 91), 0.46 * shade_s), "carte-ete-ombre-b.jpg")
print(f"summer shadow {SUMMER_TIME:%H:%M}: sun az {az_s:.1f} el {el_s:.1f}, reach {reach_s / 1000:.1f} km, "
      f"shadowed {np.mean(dd_s[visible_rows] > 0) * 100:.0f}% of the visible map")

# --- Viewshed from the Brévent, a summit north-west of the town, opened from a waypoint at its summit that carries the
# official altitude: the 30 m relief puts the summit lower and rounder, so the eye stands on the known altitude
# (spec § 7.1; measured by test_view.py and near_field.py).
NAME, A_LON, A_LAT, A_KNOWN = "Le Brévent", 6.8370, 45.9343, 2525.0
ox, oy = D.lonlat_to_px(A_LON, A_LAT, 13)
EYE, TARGET, RADIUS, K = 1.7, 1.7, 5000.0, 0.13
polar = V.viewshed(dem, ox, oy, EYE, RADIUS, K, rays=2880, known=A_KNOWN)
oground = polar["h0"] - EYE
a_relief = float(dem.sample(13, [ox], [oy])[0])
clear = V.clearance(polar, X, Y, E, TARGET)        # metres to spare (visible) or missing (hidden), NaN outside
inside = ~np.isnan(clear)
visible = inside & (clear >= 0.0)
vis_pct = visible.sum() / inside.sum() * 100
save(over(base, (20, 145, 140), 0.40 * visible), "carte-vue-a.jpg")
save(over(base, (27, 42, 51), 0.38 * (inside & ~visible)), "carte-vue-b.jpg")
ocss = to_css(ox, oy)
view = {"observer_css": [round(ocss[0], 1), round(ocss[1], 1)], "name": NAME, "ground": round(oground),
        "relief": round(a_relief), "eye": EYE, "target": TARGET,
        "radius_km": RADIUS / 1000, "radius_css": round(RADIUS / cell13 / S13, 1), "visible_pct": round(vis_pct),
        "rays": polar["rays"], "samples_per_ray": len(polar["ds"])}
print(f"viewshed: {NAME}, eye on {oground:.0f} m (relief {a_relief:.0f} m) at css {ocss[0]:.0f},{ocss[1]:.0f}, "
      f"visible {vis_pct:.0f}% of the {RADIUS / 1000:.0f} km disc "
      f"(pixels of the screen), {polar['rays']} rays x {len(polar['ds'])} samples")

# --- Line of sight from the observer to B, a point 3.6 km away hidden behind a bump at 3.3 km (chosen in the first version
# of the previews among the hidden points 2.5 to 5 km away, visible on screen above the panel; kept since).
B_LON, B_LAT = 6.875019, 45.952402
bxg, byg = D.lonlat_to_px(B_LON, B_LAT, 13)
sight = V.line_of_sight(dem, ox, oy, bxg, byg, EYE, TARGET, K, known=A_KNOWN)
L, dline, prof = sight["length"], sight["d"], sight["z"]
bcss = to_css(bxg, byg)
step = max(1, len(dline) // 220)
los_data = {
    "a_css": [round(ocss[0], 1), round(ocss[1], 1)], "b_css": [round(bcss[0], 1), round(bcss[1], 1)],
    "length_m": round(L), "profile": [[round(float(d)), round(float(z), 1)] for d, z in zip(dline[::step], prof[::step])],
    "name": NAME, "a_ground": round(sight["a_ground"]), "a_relief": round(float(prof[0])),
    "b_ground": round(float(prof[-1])), "eye": EYE, "target": TARGET,
    "block_d": round(sight["block_d"]), "block_z": round(sight["block_z"]), "block_gap": round(sight["block_gap"], 1),
}
print(f"line of sight: {L:.0f} m, A {sight['a_ground']:.0f} m (relief {prof[0]:.0f} m) -> B {prof[-1]:.0f} m, "
      f"blocked at {sight['block_d']:.0f} m "
      f"({sight['block_z']:.0f} m), {sight['block_gap']:.1f} m above the line; at B the line of sight misses "
      f"{-sight['clearance']:.1f} m, the viewshed {-float(V.clearance(polar, [bxg], [byg], [prof[-1]], TARGET)[0]):.1f} m")

data = {"day": DAY.isoformat(), "shadow_time": SHADOW_TIME.strftime("%H:%M"), "sun": {"az": round(az, 1), "el": round(el, 1)},
        "town_css": list(ANCHOR), "card": card, "card_summer": card_summer,
        "summer": {"time": SUMMER_TIME.strftime("%H:%M"), "az": round(az_s, 1), "el": round(el_s, 1)},
        "view": view, "los": los_data,
        "map_km": [round(W_CSS * S13 * cell13 / 1000, 1), round(H_CSS * S13 * cell13 / 1000, 1)],
        "metres_per_css_px": round(S13 * cell13, 2)}
with open(os.path.join(out, "data.js"), "w") as f:
    f.write("// Computed by tools/relief/make_previews.py from Terrarium elevations; do not edit by hand.\n")
    f.write("window.RELIEF = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
print("written", os.listdir(out))
