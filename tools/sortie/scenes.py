#!/usr/bin/env python3
"""The map of each scene of the previews of P41.6 to P41.8: carte.svg with what ToolMap draws over it at that moment.

    python3 tools/sortie/carte.py && python3 tools/sortie/carte_zone.py && python3 tools/sortie/scenes.py <folder>

writes <folder>/maps/<scene>.svg, then tools/sortie/rasterise.cjs turns them into PNG for OutingSceneRenderTest. The
lines follow the app (TrackOverlay, TrailLayers, NavLayers): the recorded track in its colour (#E53935) over a white
casing (+3 dp, 55 %), the trail of the last 30 min in blue (#1E88E5, 3 dp, 60 %) over it, which gives the violet of the
running recording; the way of « Aller vers » in #D81B60 (4 dp) over white (7 dp), the target ring (NavLayers: radius
12 dp, a 3 dp stroke outside it, 30 dp across), the position as MapLibre draws it. The times put the walker on the trail of trace.json as tools/sortie/demi_tour.py says.
"""

import json
import math
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.join(HERE, "..", "..", "docs", "previews", "p41-sortie", "carte.svg")
# The map of « Enregistrer une zone » (images 7c to 7e, question 17): tools/sortie/carte_zone.py, nothing drawn over it.
ZONE = os.path.join(HERE, "..", "..", "docs", "previews", "p41-sortie", "carte-zone.svg")
DATA = json.load(open(os.path.join(HERE, "trace.json"), encoding="utf-8"))
TRAIL = [tuple(p) for p in DATA["trail"]]
M_PER_DP = DATA["metersPerDp"]
# The GPS noise of a scene comes from a generator of its own, random.Random(<its name>), made by main() before drawing
# it: a change in one scene (the kilometres of 14b) leaves the noise of the others as it was.
NOISE = random.Random()

# When the walker of 8 December is where on the trail (km from the car park): demi_tour.py.
# The time not to pass is the last sun behind the ridges at the car park (16:06), the user's choice of 2026-12-08:
# half an hour before turning back at 12:30, the turnaround at 13:00, then 13:55 on the way back.
CLOCK = [(9 * 60 + 7, 0.0), (12 * 60 + 5, 5.2), (12 * 60 + 30, 5.80), (13 * 60, 6.53)]
TURN_KM = 6.53
BACK_KM = 4.71
BACK = [(13 * 60, TURN_KM), (13 * 60 + 55, BACK_KM)]  # on the way back


def km_at(minutes):
    for (t0, k0), (t1, k1) in zip(CLOCK, CLOCK[1:]):
        if t0 <= minutes <= t1:
            return k0 + (k1 - k0) * (minutes - t0) / (t1 - t0)
    raise ValueError(minutes)


def back_km_at(minutes):
    (t0, k0), (t1, k1) = BACK
    return k0 + (k1 - k0) * (minutes - t0) / (t1 - t0)


def cumulative():
    run = [0.0]
    for a, b in zip(TRAIL, TRAIL[1:]):
        run.append(run[-1] + math.dist(a, b) * M_PER_DP / 1000)
    return run


CUM = cumulative()


def point(km):
    for i in range(len(TRAIL) - 1):
        if CUM[i + 1] >= km:
            t = (km - CUM[i]) / (CUM[i + 1] - CUM[i])
            return TRAIL[i][0] + t * (TRAIL[i + 1][0] - TRAIL[i][0]), TRAIL[i][1] + t * (TRAIL[i + 1][1] - TRAIL[i][1])
    return TRAIL[-1]


def stretch(km0, km1, jitter=0.0):
    """The trail from km0 to km1 (either way), every ~25 m, with a little GPS noise when `jitter`."""
    n = max(2, int(abs(km1 - km0) * 40))
    pts = [point(km0 + (km1 - km0) * i / n) for i in range(n + 1)]
    if jitter:
        pts = [pts[0]] + [(x + NOISE.uniform(-jitter, jitter), y + NOISE.uniform(-jitter, jitter)) for x, y in pts[1:-1]] + [pts[-1]]
    return pts


def d(pts):
    return "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in pts)


def track(pts, color="#E53935", width=4.0):
    return (f'<path d="{d(pts)}" fill="none" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="{width + 3}" '
            f'stroke-linecap="round" stroke-linejoin="round"/>'
            f'<path d="{d(pts)}" fill="none" stroke="{color}" stroke-width="{width}" stroke-linecap="round" '
            f'stroke-linejoin="round"/>')


def trail(pts):
    return (f'<path d="{d(pts)}" fill="none" stroke="#1E88E5" stroke-opacity="0.6" stroke-width="3" '
            f'stroke-linecap="round" stroke-linejoin="round"/>')


def way(pts):
    return (f'<path d="{d(pts)}" fill="none" stroke="#FFFFFF" stroke-width="7" stroke-linecap="round" '
            f'stroke-linejoin="round"/>'
            f'<path d="{d(pts)}" fill="none" stroke="#D81B60" stroke-width="4" stroke-linecap="round" '
            f'stroke-linejoin="round"/>')


def target(km=None, xy=None):
    x, y = xy or point(km)
    return (f'<circle cx="{x:.2f}" cy="{y:.2f}" r="9" fill="#E53935" stroke="#FFFFFF" stroke-width="2"/>'
            f'<circle cx="{x:.2f}" cy="{y:.2f}" r="13.5" fill="none" stroke="#D81B60" stroke-width="3"/>')


def puck(km=None, xy=None):
    x, y = xy or point(km)
    return (f'<circle cx="{x:.2f}" cy="{y + 0.8:.2f}" r="9.5" fill="#000000" fill-opacity="0.18"/>'
            f'<circle cx="{x:.2f}" cy="{y:.2f}" r="9" fill="#FFFFFF"/>'
            f'<circle cx="{x:.2f}" cy="{y:.2f}" r="6" fill="#1E88E5"/>')


def walked(now_minutes, km_now):
    """The running recording from the car park to the walker, with its trail of the last 30 minutes."""
    since = km_at(max(now_minutes - 30, CLOCK[0][0]))
    return track(stretch(0.0, km_now, 0.6)) + trail(stretch(since, km_now, 0.6))


def scene_noon():
    return walked(12 * 60 + 5, 5.2) + way(stretch(5.2, DATA["trailKm"])) + target(DATA["trailKm"]) + puck(5.2)


def scene_soon():
    return walked(12 * 60 + 30, 5.80) + way(stretch(5.80, DATA["trailKm"])) + target(DATA["trailKm"]) + puck(5.80)


def scene_turn():
    return walked(13 * 60, TURN_KM) + way(stretch(TURN_KM, DATA["trailKm"])) + target(DATA["trailKm"]) + puck(TURN_KM)


def scene_return():
    """13:55, on the way back: the recording goes on over the outward track; the walker is at 4.71 km."""
    now = 13 * 60 + 55
    back = stretch(TURN_KM, BACK_KM, 0.6)
    since = back_km_at(now - 30)
    return track(stretch(0.0, TURN_KM, 0.6) + back) + trail(stretch(since, BACK_KM, 0.6)) + puck(BACK_KM)


# Images 14a and 14b, an example of their own (demi_tour.py, detour_story): the way out went to the shore of Lac Vert
# and back at 3.35 km (0.64 km, 12 min). The turnaround time counts the way back of the variant: A (out-and-back
# skipped) turns back at 13:05 at 6.36 km of the trail, B (walked again) at 12:55 at 6.12 km. Then A 55 min later, B
# 56 min (its rounded figures add up): where the walker is, and where the trail of the last 30 min starts.
DETOUR = {"a": (6.36, 4.52, 5.57), "b": (6.12, 4.21, 5.29)}  # turnaround, now (14:00, 13:51), 30 min before: km


def scene_return_detour(variant):
    turn_km, back_km, since_km = DETOUR[variant]
    out = with_detour(stretch(0.0, turn_km, 0.6))
    back = stretch(turn_km, back_km, 0.6)
    return track(out + back) + trail(stretch(since_km, back_km, 0.6)) + puck(back_km)


LAKE_FORK_KM = 3.35
LAKE_SHORE = (191.0, 609.0)


def with_detour(pts):
    """The outward track with an out-and-back to the shore of Lac Vert at 3.35 km (images 14a and 14b)."""
    fork = point(LAKE_FORK_KM)
    i = min(range(len(pts)), key=lambda j: math.dist(pts[j], fork))
    spur = [fork, ((fork[0] + LAKE_SHORE[0]) / 2 + 1.5, (fork[1] + LAKE_SHORE[1]) / 2 - 2.5), LAKE_SHORE]
    back = [(x + 0.8, y + 0.8) for x, y in reversed(spur[:-1])]
    return pts[: i + 1] + spur + back + pts[i + 1:]


def scene_start():
    """09:07, at the car park, the start sheet of « Aller vers » open: the way to the summit, no recording yet."""
    return way(stretch(0.0, DATA["trailKm"])) + target(DATA["trailKm"]) + puck(0.0)


def scene_follow_plan():
    """12:05, following a planned track to the summit (its own colour, blue) while recording."""
    plan = track(stretch(0.0, DATA["trailKm"]), color="#1E88E5")
    return plan + walked(12 * 60 + 5, 5.2) + puck(5.2)


def scene_saturday():
    """Saturday 12 December, 16:42: the planned way on the watcher's phone. The last position received (0.74 km from the
    car park) is not a position dot, which would be the watcher's own: OutingSceneRenderTest draws the walker's token
    over it, faded and named, as ShareLayers does for an old position."""
    return way(stretch(0.0, DATA["trailKm"]))


SCENES = {
    "noon": scene_noon,
    "soon": scene_soon,
    "turn": scene_turn,
    "return": scene_return,
    "return-detour-a": lambda: scene_return_detour("a"),
    "return-detour-b": lambda: scene_return_detour("b"),
    "start": scene_start,
    "follow-plan": scene_follow_plan,
    "saturday": scene_saturday,
}


def main():
    global NOISE
    out = os.path.join(sys.argv[1], "maps")
    os.makedirs(out, exist_ok=True)
    base = open(BASE, encoding="utf-8").read()
    for name, draw in SCENES.items():
        NOISE = random.Random(name)
        svg = base.replace("</svg>", draw() + "\n</svg>")
        with open(os.path.join(out, f"{name}.svg"), "w", encoding="utf-8") as f:
            f.write(svg)
    with open(os.path.join(out, "zone.svg"), "w", encoding="utf-8") as f:
        f.write(open(ZONE, encoding="utf-8").read())
    print("scenes:", ", ".join(SCENES), "and zone")
    for name, km in (("12:05", 5.2), ("13:10", 6.77), ("13:40", TURN_KM), ("14:30", 5.90), ("16:42 samedi", 0.74)):
        x, y = point(km)
        print(f"  {name}: {km} km at {x:.0f},{y:.0f}")


if __name__ == "__main__":
    main()
