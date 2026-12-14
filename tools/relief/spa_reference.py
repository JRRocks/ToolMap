"""Writes the SPA reference table of the sun tests of :core (P41.4.1): core/src/test/resources/sun/spa-reference.csv.

NREL's SPA through pvlib (pip install pvlib). Lines:
  P,place,lat,lon,epochMs,apparentElevationDeg,azimuthDeg            a sun position
  E,place,lat,lon,dayStartMs,event,epochMs|-                         an event of the day starting at dayStartMs
dayStartMs is the UTC midnight shifted by the place's rounded longitude hour (a "local" midnight, as SunDay.of takes).
Events are the instants when the geometric elevation of the sun's centre crosses h0 (SPA's sunrise and sunset use
-0.8333°), found on a minute grid then a second grid; '-' when it does not happen that day.
Usage: python tools/relief/spa_reference.py core/src/test/resources/sun/spa-reference.csv
"""
import sys
import numpy as np
import pandas as pd
import pvlib

PLACES = {"Chamonix": (45.9237, 6.8694), "Paris": (48.8566, 2.3522), "Quito": (-0.18, -78.47),
          "Ushuaia": (-54.80, -68.30), "Tromso": (69.65, 18.96), "Longyearbyen": (78.22, 15.65)}
EVENTS = [("sunrise", -0.8333, True), ("sunset", -0.8333, False), ("civilDawn", -6.0, True), ("civilDusk", -6.0, False),
          ("nauticalDawn", -12.0, True), ("nauticalDusk", -12.0, False),
          ("astronomicalDawn", -18.0, True), ("astronomicalDusk", -18.0, False),
          ("blueHourEnd", -4.0, True), ("blueHourStart", -4.0, False),
          ("goldenHourEnd", 6.0, True), ("goldenHourStart", 6.0, False)]


def spa(times, lat, lon):
    return pvlib.solarposition.spa_python(times, lat, lon, altitude=0, pressure=101325, temperature=12)


def main(out):
    lines = []
    for name, (lat, lon) in PLACES.items():
        # Positions: every 9 days and 7 h 37 min from 2026 to 2030.
        times = pd.date_range("2026-01-01 00:13", "2030-12-31", freq="12757min", tz="UTC")
        sp = spa(times, lat, lon)
        for t, row in zip(times, sp.itertuples()):
            lines.append(f"P,{name},{lat},{lon},{t.value // 10**6},{row.apparent_elevation:.6f},{row.azimuth:.6f}")
        # Events: every 61 days.
        shift = round(lon / 15.0) * 3600000
        for d in pd.date_range("2026-01-03", "2030-12-31", freq="61D", tz="UTC"):
            start = d.value // 10**6 - shift
            noon_guess = start + 12 * 3600000
            grid = pd.to_datetime(np.arange(noon_guess - 14 * 3600000, noon_guess + 14 * 3600000 + 1, 60000), unit="ms", utc=True)
            el = spa(grid, lat, lon)["elevation"].values
            transit = int(grid[int(np.argmax(el))].value // 10**6)
            for ev, h0, rising in EVENTS:
                idx = np.arange(len(grid))
                tg = grid.values.astype("datetime64[ms]").astype(np.int64)
                f = el - h0
                if rising:
                    sel = (tg < transit) & (tg >= transit - 12 * 3600000)
                else:
                    sel = (tg > transit) & (tg <= transit + 12 * 3600000)
                ii = idx[sel]
                cross = [i for i in ii[:-1] if (f[i] < 0) != (f[i + 1] < 0)]
                if rising:
                    cross = [i for i in cross if f[i] < 0]
                else:
                    cross = [i for i in cross if f[i] >= 0]
                if not cross:
                    lines.append(f"E,{name},{lat},{lon},{start},{ev},-")
                    continue
                i = cross[-1] if rising else cross[0]  # the crossing nearest to noon
                fine = pd.to_datetime(np.arange(tg[i], tg[i] + 60001, 1000), unit="ms", utc=True)
                fe = spa(fine, lat, lon)["elevation"].values - h0
                j = int(np.argmax((fe[:-1] < 0) != (fe[1:] < 0)))
                frac = fe[j] / (fe[j] - fe[j + 1])
                ms = int(round(fine[j].value // 10**6 + frac * 1000))
                lines.append(f"E,{name},{lat},{lon},{start},{ev},{ms}")
    with open(out, "w") as fh:
        fh.write("# SPA (NREL, pvlib) reference of the sun tests; written by tools/relief/spa_reference.py\n")
        fh.write("\n".join(lines) + "\n")
    print(len(lines), "lines")


if __name__ == "__main__":
    main(sys.argv[1])
