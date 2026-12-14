"""Download Terrarium tiles (AWS open data) around a point at several zooms, into a cache folder."""
import math, os, sys, urllib.request

def tile_xy(lat, lon, z):
    n = 2 ** z
    x = (lon + 180.0) / 360.0 * n
    s = math.sin(math.radians(lat))
    y = (0.5 - math.log((1 + s) / (1 - s)) / (4 * math.pi)) * n
    return x, y

def fetch(z, x, y, cache):
    path = os.path.join(cache, f"{z}_{x}_{y}.png")
    if os.path.exists(path) and os.path.getsize(path) > 0:
        return path, os.path.getsize(path), False
    url = f"https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png"
    data = urllib.request.urlopen(url, timeout=60).read()
    with open(path, "wb") as f:
        f.write(data)
    return path, len(data), True

if __name__ == "__main__":
    lat, lon = float(sys.argv[1]), float(sys.argv[2])
    cache = sys.argv[3]
    plan = [tuple(map(int, a.split(":"))) for a in sys.argv[4:]]  # zoom:radius_in_tiles
    os.makedirs(cache, exist_ok=True)
    total = 0
    for z, r in plan:
        fx, fy = tile_xy(lat, lon, z)
        cx, cy = int(fx), int(fy)
        sizes = []
        for y in range(cy - r, cy + r + 1):
            for x in range(cx - r, cx + r + 1):
                p, size, new = fetch(z, x, y, cache)
                sizes.append(size)
        total += sum(sizes)
        print(f"z{z}: {len(sizes)} tiles around ({cx},{cy}), {sum(sizes)/1024:.0f} KiB, mean {sum(sizes)/len(sizes)/1024:.0f} KiB")
    print(f"total {total/1024/1024:.2f} MiB")
