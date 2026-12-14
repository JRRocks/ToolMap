import sys, time, datetime as dt, math
import numpy as np
sys.path.insert(0, sys.argv[1])
import dem as D, horizon as H, sun as S
dem = D.Dem(sys.argv[2])
lat, lon = 45.9237, 6.8694  # Chamonix, centre
def hm(ms, tz=1):
    t = dt.datetime.fromtimestamp(ms / 1000, dt.timezone(dt.timedelta(hours=tz)))
    return t.strftime("%H:%M:%S")
day = dt.datetime(2026, 12, 8, tzinfo=dt.timezone.utc).timestamp() * 1000 - 3600000  # local midnight (UTC+1)
for maxd in (5000, 15000, 30000, 60000):
    t0 = time.time()
    az, hor, bd, bz, ground = H.horizon(dem, lat, lon, max_dist=maxd)
    el = time.time() - t0
    iv = H.direct_sun(az, hor, lat, lon, day)
    print(f"max {maxd/1000:>4.0f} km: ground {ground:.0f} m, horizon S {hor[360]:.2f}° (at {bd[360]/1000:.1f} km, {bz[360]:.0f} m), "
          f"max {hor.max():.1f}° | direct sun {[ (hm(a), hm(b)) for a,b in iv ]} | {el*1000:.0f} ms numpy")
ev = S.day_events(dt.datetime(2026, 12, 8, tzinfo=dt.timezone.utc).timestamp()*1000, lat, lon)
print("ideal horizon: rise", hm(ev["sun_rise"]), "set", hm(ev["sun_set"]), "noon", hm(ev["noon"]),
      "civil", hm(ev["civil_rise"]), hm(ev["civil_set"]), "golden", hm(ev["golden_rise"]), hm(ev["golden_set"]),
      "blue", hm(ev["blue_rise"]), hm(ev["blue_set"]))
e,a = S.position(ev["noon"], lat, lon)
print(f"noon elevation {e:.1f}° az {a:.1f}")
# step 1 deg vs 0.5 deg
az1, hor1, *_ = H.horizon(dem, lat, lon, step_deg=1.0)
az2, hor2, *_ = H.horizon(dem, lat, lon, step_deg=0.25)
i1 = H.direct_sun(az1, hor1, lat, lon, day); i2 = H.direct_sun(az2, hor2, lat, lon, day)
print("step 1°:", [(hm(a), hm(b)) for a,b in i1], " step 0.25°:", [(hm(a), hm(b)) for a,b in i2])
np.save(sys.argv[3], np.vstack([az2, hor2]))
