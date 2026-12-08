"""Error of the Library's SolarCalculator method (declination at noon, one hour angle) vs NREL SPA."""
import math, sys
import numpy as np, pandas as pd, pvlib
sys.path.insert(0, sys.argv[1])
import sun
DEG = math.pi / 180
places = {"Chamonix": (45.9237, 6.8694), "Paris": (48.8566, 2.3522), "Tromso": (69.65, 18.96)}
days = pd.date_range("2026-01-01", "2027-12-31", freq="3D", tz="UTC")
for name, (lat, lon) in places.items():
    ref = pvlib.solarposition.sun_rise_set_transit_spa(days + pd.Timedelta(hours=12), lat, lon)
    er, es = [], []
    for i, d in enumerate(days):
        start = d.value / 1e6
        # Library: jd of the UTC date containing local noon; noon two passes; declination at noon; ZENITH 90.833
        jd = sun.julian_day(start)  # 00:00 UT
        t_rough = sun.julian_centuries(jd)
        noon_rough = 720.0 - 4.0 * lon - sun.equation_of_time(t_rough)
        t = sun.julian_centuries(jd + noon_rough / 1440.0)
        eqt = sun.equation_of_time(t); dec = sun.declination(t)
        noon = 720.0 - 4.0 * lon - eqt
        cosh = math.cos(90.833 * DEG) / (math.cos(lat * DEG) * math.cos(dec * DEG)) - math.tan(lat * DEG) * math.tan(dec * DEG)
        if abs(cosh) > 1: continue
        ha = 4.0 * math.acos(cosh) / DEG
        rise = start + (noon - ha) * 60000; sett = start + (noon + ha) * 60000
        r, s = ref["sunrise"].iloc[i], ref["sunset"].iloc[i]
        if not pd.isna(r): er.append(abs(rise - r.value / 1e6) / 1000)
        if not pd.isna(s): es.append(abs(sett - s.value / 1e6) / 1000)
    er = np.array(er); es = np.array(es); er = er[er < 43200]; es = es[es < 43200]
    print(f"{name:9s} Library method: sunrise max {er.max():.0f} s mean {er.mean():.0f} s | sunset max {es.max():.0f} s mean {es.mean():.0f} s")
