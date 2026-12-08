"""Write a square z13 elevation grid around a point as raw f32 (for the Rust and Java benches)."""
import sys
import numpy as np
sys.path.insert(0, sys.argv[1])
import dem as D
d = D.Dem(sys.argv[2])
lat, lon, half = float(sys.argv[3]), float(sys.argv[4]), int(sys.argv[5])
x, y = D.lonlat_to_px(lon, lat, 13)
g = d.levels[13].grid(int(x) - half, int(y) - half, 2 * half, 2 * half)
g = np.nan_to_num(g, nan=-1e30).astype("<f4")
g.tofile(sys.argv[6])
print(2 * half, D.metres_per_px(lat, 13))
