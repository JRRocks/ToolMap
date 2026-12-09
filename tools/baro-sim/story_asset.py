"""The story of the previews of P41.3 as the testing tools of the app inject it (P41.3.7, spec § 11.2).

Reads the series drawn in the retained previews (`const S` of docs/previews/p41-barometre/index.html, made by
preview_series.py) and writes app/src/debug/assets/weather/story.json, an asset of the debug APK only:

- 72 hours, the minutes counted from the last point (06:30 on day 2 of the story: the app puts it at « now »);
- each point: [minute, sea-level pressure (hPa), pressure read (hPa) or null, state, measured by the watch];
- the alert of the story at 04:25 (minute -125), already given when the story is put in place.

The last point is the one the screens show: the barometer reads 763.38 hPa at 2300 m. Its sea-level pressure is the
one the app computes from them (standard atmosphere, fr.toolmap.core.altitude.Atmosphere), 1010.07 hPa, where the
simulation of the previews says 1010.41 hPa: the « Pression mesurée » line then says « 763,38 hPa à 2300 m », as the
previews do, and the tendency stays « -4,4 hPa en 3 h » (the median of the last 15 minutes is 1010.63 hPa either way).

Points before 09:00 on day 1 (at home, then the drive to the start) and after 17:00 (the night) were measured by the
watch, the GPS off; from 09:00 to 17:00 and at 06:30 on day 2, the position was on.

Run: python3 -I tools/baro-sim/story_asset.py
"""

import json
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
PREVIEW = os.path.join(ROOT, "docs", "previews", "p41-barometre", "index.html")
ASSET = os.path.join(ROOT, "app", "src", "debug", "assets", "weather", "story.json")

END = 1440  # 06:30 on day 2, in minutes from 06:30 on day 1
ALERT = 1315  # 04:25 on day 2
WALK = (150, 630)  # 09:00 to 17:00 on day 1: the position on
READ_HPA = 763.38
ALTITUDE_M = 2300.0
STATES = {"R": "REST", "B": "BLIND", "REST": "REST", "WALK": "WALK"}

# fr.toolmap.core.altitude.Atmosphere
HEIGHT_SCALE = 44_330.77
EXPONENT = 5.255876


def sea_level(pressure_hpa, altitude_m):
    return pressure_hpa / (1.0 - altitude_m / HEIGHT_SCALE) ** EXPONENT


def main():
    with open(PREVIEW, encoding="utf-8") as f:
        html = f.read()
    series = json.loads(re.search(r"const S = (\{.*?\});\n", html).group(1))
    rows = series["before"] + series["points"]
    assert rows[-1][0] == END, rows[-1]
    points = []
    for minute, hpa, state in rows:
        last = minute == END
        watch = not last and not (WALK[0] <= minute <= WALK[1])
        level = round(sea_level(READ_HPA, ALTITUDE_M), 2) if last else hpa
        points.append([minute - END, level, READ_HPA if last else None, STATES[state], watch])
    lines = [
        "{",
        '  "about": "L’histoire des aperçus de P41.3 (docs/previews/p41-barometre), pour l’outil d’essai du '
        'baromètre (P41.3.7) : 72 h, minutes comptées depuis le dernier point. Écrit par tools/baro-sim/story_asset.py.",',
        f'  "alertMinute": {ALERT - END},',
        '  "points": [',
    ]
    for i, point in enumerate(points):
        lines.append("    " + json.dumps(point) + ("," if i < len(points) - 1 else ""))
    lines += ["  ]", "}"]
    os.makedirs(os.path.dirname(ASSET), exist_ok=True)
    with open(ASSET, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")
    print(f"{ASSET}: {len(points)} points, from {points[0][0]} to {points[-1][0]} min, last {points[-1]}")


if __name__ == "__main__":
    main()
