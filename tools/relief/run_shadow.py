import sys, time, math, datetime as dt
import numpy as np
sys.path.insert(0, sys.argv[1])
import dem as D, shadow as SH, sun as S
dem = D.Dem(sys.argv[2])
lat, lon = 45.9237, 6.8694
x13, y13 = D.lonlat_to_px(lon, lat, 13)
cx, cy = int(x13), int(y13)
half = 896
g = dem.levels[13].grid(cx - half, cy - half, 2 * half, 2 * half)
print("grid", g.shape, "nan", int(np.isnan(g).sum()), "min/max", float(np.nanmin(g)), float(np.nanmax(g)))
g = np.nan_to_num(g, nan=-1e9)
cell = D.metres_per_px(lat, 13)
for hour in (9.5, 11.0, 13.0, 15.0):
    t = dt.datetime(2026, 12, 8, int(hour) - 1, int((hour % 1) * 60), tzinfo=dt.timezone.utc).timestamp() * 1000
    el, az = S.position(t, lat, lon)
    win = (half - 128, half - 128, 256, 256)
    t0 = time.time(); sw, cells = SH.sweep(g, cell, win, az, math.tan(math.radians(el))); t1 = time.time()
    rm = SH.raymarch(g, cell, win, az, math.tan(math.radians(el))); t2 = time.time()
    a = sw > 0; b = rm > 0
    agree = (a == b).mean()
    print(f"{hour:5.1f} h: sun az {az:6.1f} el {el:5.1f} | shadow {a.mean()*100:5.1f}% (sweep) {b.mean()*100:5.1f}% (raymarch) "
          f"agree {agree*100:.2f}% | sweep cells {cells} {1000*(t1-t0):.0f} ms numpy, raymarch {1000*(t2-t1):.0f} ms numpy")
