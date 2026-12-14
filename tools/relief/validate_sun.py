import math, sys, datetime as dt
import numpy as np, pandas as pd, pvlib
sys.path.insert(0, sys.argv[1])
import sun

places = {"Chamonix": (45.9237, 6.8694), "Paris": (48.8566, 2.3522), "Quito": (-0.18, -78.47),
          "Ushuaia": (-54.80, -68.30), "Tromso": (69.65, 18.96), "Longyearbyen": (78.22, 15.65)}
times = pd.date_range("2026-01-01", "2030-12-31 23:00", freq="97min", tz="UTC")
print(f"{len(times)} instants per place, 2026-2030")
for name, (lat, lon) in places.items():
    spa = pvlib.solarposition.spa_python(times, lat, lon, altitude=0, pressure=101325, temperature=12)
    el = np.empty(len(times)); az = np.empty(len(times))
    for i, t in enumerate(times):
        e, a = sun.position(t.value / 1e6, lat, lon, refract=True)
        el[i] = e; az[i] = a
    up = spa["apparent_elevation"].values > 1.0
    de = np.abs(el - spa["apparent_elevation"].values)[up]
    da = np.abs((az - spa["azimuth"].values + 180) % 360 - 180)[up & (spa["apparent_elevation"].values < 85)]
    print(f"{name:13s} elevation err max {de.max():.4f}° p99 {np.percentile(de,99):.4f}° | azimuth err max {da.max():.4f}° p99 {np.percentile(da,99):.4f}°")

# Sunrise / sunset / transit vs SPA (pvlib uses -0.8333 deg), every 3 days 2026-2027
days = pd.date_range("2026-01-01", "2027-12-31", freq="3D", tz="UTC")
for name, (lat, lon) in places.items():
    ref = pvlib.solarposition.sun_rise_set_transit_spa(days + pd.Timedelta(hours=12) - pd.Timedelta(hours=lon/15), lat, lon)
    errs_r, errs_s, errs_n = [], [], []
    for i, d in enumerate(days):
        start = (d - pd.Timedelta(hours=lon / 15)).floor("D").value / 1e6  # UTC day start near the local day
        start = d.value / 1e6
        ev = sun.day_events(start, lat, lon)
        r, s, n = ref["sunrise"].iloc[i], ref["sunset"].iloc[i], ref["transit"].iloc[i]
        if ev["sun_rise"] is not None and not pd.isna(r):
            errs_r.append(abs(ev["sun_rise"] - r.value / 1e6) / 1000)
        if ev["sun_set"] is not None and not pd.isna(s):
            errs_s.append(abs(ev["sun_set"] - s.value / 1e6) / 1000)
        if not pd.isna(n):
            errs_n.append(abs(ev["noon"] - n.value / 1e6) / 1000)
    def st(a):
        a = np.array(a)
        a = a[a < 43200]  # ignore a day mismatch (polar edges)
        return f"max {a.max():.0f} s, mean {a.mean():.0f} s, n={len(a)}" if len(a) else "n/a"
    print(f"{name:13s} sunrise {st(errs_r)} | sunset {st(errs_s)} | noon {st(errs_n)}")
