"""The 24 hours drawn in the previews of P41.3 (docs/previews/p41-barometre): one simulated day, made with the
estimator of sim.py, so that the curve, the tendency and the alert of the previews are the ones the design gives.

Day 1, 9 h: the walker starts recording at 1 200 m, climbs to 2 350 m by 13 h (a 10-minute break each hour), stops
30 minutes, crosses to a bivouac at 2 300 m (16 h 30) and stops recording at 17 h. The night: the position is off,
the veille reads the barometer every 10 minutes. A front comes at 2 h 30 (1.4 hPa an hour). The preview's « now » is
6 h 30, day 2; before 9 h on day 1 nothing was measured (ToolMap was not open).

Run: python3 -I tools/baro-sim/preview_series.py > <file>.json
"""

import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sim  # noqa: E402

START_CLOCK_H = 9.0  # t = 0 is 9 h on day 1
END_T_H = 21.5  # 6 h 30 on day 2
GPS_OFF_T_H = 8.0  # 17 h
FRONT = (17.5, 1.4, 6.0)  # 2 h 30 on day 2


def route(ts):
    """Ground altitude, distance along the path and moving flag at ts seconds after 9 h."""
    th = ts / 3600.0
    on_break = (ts % 3600.0) >= 3000.0
    walk_h = (ts // 3600.0) * (50 / 60) + min(ts % 3600.0, 3000.0) / 3600.0  # the clock stops during the breaks
    if th < 4.0:
        up = min(walk_h / (4.0 * 50 / 60), 1.0)
        return 1200.0 + 1150.0 * up, 3000.0 * walk_h, not on_break
    if th < 4.5:
        return 2350.0, 10_000.0, False
    if th < 7.5:
        f = (th - 4.5) / 3.0
        alt = 2350.0 - 100.0 * np.sin(np.pi * f) - 50.0 * f
        return alt, 10_000.0 + 2500.0 * (th - 4.5), not on_break
    return 2300.0, 17_500.0, False


def main():
    sim.START_HOUR = START_CLOCK_H
    rng = np.random.default_rng(11)
    n = int(END_T_H * 3600) + 1
    p0 = sim.weather(rng, END_T_H, [FRONT]) + 1.0
    dem = sim.dem_error(rng, 20_000.0, 10.0)
    gerr = sim.gps_alt_error(rng, n)
    est = sim.Estimator(smooth=True)
    last = None
    for ts in range(0, n):
        alt, x, moving = route(ts)
        h = alt + 1.0
        if ts < GPS_OFF_T_H * 3600:
            if ts % 2 == 0:
                last = sim.sensor(rng, sim.station_hpa(p0[ts], h))
                est.alt.on_pressure(last, ts * 1000)
                gx = x + 4.0 * rng.standard_normal()
                est.on_fix(ts, gx, alt + dem(gx) + 2.0 * rng.standard_normal(), h + gerr[ts], 8.0)
        elif ts % 600 == 0:
            last = float(np.mean([sim.sensor(rng, sim.station_hpa(p0[ts], h)) for _ in range(10)]))
            est.alt.on_pressure(last, ts * 1000)
            est.on_burst(ts, last, moved=False)
        est.tick(ts)
    hist = est.history
    alerts = sim.alerts(hist, 3.0, "R2")
    tend = [sim.tendency(hist, i) for i in range(len(hist))]
    offset_min = int((START_CLOCK_H - 6.5) * 60)  # minutes from 6 h 30 on day 1 to 9 h
    points = [[offset_min + int(t // 60), None if p is None else round(p, 2), s] for t, p, s in hist]
    alt_now = route(n - 1)[0]
    out = {
        "start": "06:30 (jour 1)",
        "points": points,
        "tendency": [None if d is None else round(d, 2) for d in tend],
        "alerts_min": [offset_min + int(a // 60) for a in alerts],
        "alert_tendency": [round(tend[int(a // sim.HISTORY_STEP_S)], 2) for a in alerts],
        "alert_p0": [round(hist[int(a // sim.HISTORY_STEP_S)][1], 2) for a in alerts],
        "now_p0": round(hist[-1][1], 2),
        "now_tendency": round(tend[-1], 2) if tend[-1] is not None else None,
        "now_station_hpa": round(last, 2),
        "now_altitude_m": round(alt_now),
        "truth_now_p0": round(float(p0[-1]), 2),
    }
    json.dump(out, sys.stdout, ensure_ascii=False)
    print()


if __name__ == "__main__":
    main()
