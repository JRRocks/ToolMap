"""Cast shadows of the relief for a sun direction (prototype): a sweep along the sun direction on a rotated grid,
checked against per-pixel ray marching. Grids are local metric grids (x east, y south), cell c metres."""
import math
import numpy as np


def bilinear(g, x, y):
    """g sampled at fractional cell coordinates (cell centres at integers); -inf outside."""
    h, w = g.shape
    x0 = np.floor(x).astype(np.int64); y0 = np.floor(y).astype(np.int64)
    tx = x - x0; ty = y - y0
    ok = (x0 >= 0) & (y0 >= 0) & (x0 + 1 < w) & (y0 + 1 < h)
    x0c = np.clip(x0, 0, w - 2); y0c = np.clip(y0, 0, h - 2)
    a = g[y0c, x0c]; b = g[y0c, x0c + 1]; c = g[y0c + 1, x0c]; d = g[y0c + 1, x0c + 1]
    top = a + (b - a) * tx; bot = c + (d - c) * tx
    v = top + (bot - top) * ty
    return np.where(ok, v, -np.inf)


def sweep(g, cell, window, sun_az, tan_e, max_len=30000.0, k=0.13, r_earth=6371008.8):
    """Shadow depth (m, > 0 in shadow) for the cells of window = (x0, y0, w, h) of grid g.
    The grid around the window must hold the terrain toward the sun up to max_len."""
    x0, y0, w, h = window
    sx, sy = math.sin(math.radians(sun_az)), -math.cos(math.radians(sun_az))  # toward the sun, grid axes
    vx, vy = -sy, sx                                                         # across
    ox, oy = x0 + (w - 1) / 2.0, y0 + (h - 1) / 2.0                          # window centre (cells)
    corners = [(x0 - ox, y0 - oy), (x0 + w - 1 - ox, y0 - oy), (x0 - ox, y0 + h - 1 - oy), (x0 + w - 1 - ox, y0 + h - 1 - oy)]
    us = [cx * sx + cy * sy for cx, cy in corners]; vs = [cx * vx + cy * vy for cx, cy in corners]
    zmin = np.nanmin(g[y0:y0 + h, x0:x0 + w]); zmax = np.nanmax(g)
    length = min(max_len, max(0.0, (zmax - zmin) / max(tan_e, 1e-6))) / cell
    u_lo, u_hi = math.floor(min(us)) - 1, math.ceil(max(us) + length) + 1
    v_lo, v_hi = math.floor(min(vs)) - 1, math.ceil(max(vs)) + 1
    u = np.arange(u_lo, u_hi + 1, dtype=np.float64)
    v = np.arange(v_lo, v_hi + 1, dtype=np.float64)
    U, V = np.meshgrid(u, v, indexing="ij")              # rows: u (toward the sun), columns: v
    gx = ox + U * sx + V * vx; gy = oy + U * sy + V * vy
    z = bilinear(g, gx, gy)
    dist2 = ((gx - ox) ** 2 + (gy - oy) ** 2) * cell * cell
    z = z - dist2 / (2.0 * r_earth) * (1.0 - k)          # curvature once, around the window centre
    depth = np.empty_like(z)
    ceil = np.full(z.shape[1], -np.inf)
    step = cell * tan_e
    for i in range(z.shape[0] - 1, -1, -1):              # from the sun side to the far side
        depth[i] = ceil - z[i]
        ceil = np.maximum(ceil, z[i]) - step
    # Back to the window cells.
    wy, wx = np.mgrid[y0:y0 + h, x0:x0 + w].astype(np.float64)
    pu = (wx - ox) * sx + (wy - oy) * sy - u_lo
    pv = (wx - ox) * vx + (wy - oy) * vy - v_lo
    out = bilinear(depth.T, pu, pv)   # depth.T: rows v, columns u
    return out, depth.size


def raymarch(g, cell, window, sun_az, tan_e, max_len=30000.0, k=0.13, r_earth=6371008.8):
    """Reference: for each window cell, walk toward the sun one cell at a time, shadow depth = max over the walk of
    (terrain - ray). Same curvature model as sweep (drop from each pixel)."""
    x0, y0, w, h = window
    sx, sy = math.sin(math.radians(sun_az)), -math.cos(math.radians(sun_az))
    wy, wx = np.mgrid[y0:y0 + h, x0:x0 + w].astype(np.float64)
    z0 = bilinear(g, wx, wy)
    zmax = np.nanmax(g)
    best = np.full(z0.shape, -np.inf)
    n = int(max_len / cell)
    for s in range(1, n + 1):
        d = s * cell
        ray = z0 + d * tan_e
        if np.all(ray > zmax):
            break
        zt = bilinear(g, wx + s * sx, wy + s * sy) - d * d / (2.0 * r_earth) * (1.0 - k)
        best = np.maximum(best, zt - ray)
    return best


def depth_at(dem, X, Y, e_min, az, el, cell13, max_len=30000.0, top=4810.0):
    """Shadow depth (m, > 0 in shadow, -1 where unknown) at global zoom-13 pixel positions X, Y (arrays of one shape),
    for the sun at azimuth az and elevation el (degrees): the sweep on a composite grid around the points, zoom 13 up
    to 3 km away, then 12, 11 and 10 farther (the zooms of the horizon bands). e_min is the lowest elevation of the
    points and top the highest summit around (Mont Blanc), which bound how far a shadow can come from.
    Returns (depth, swept cells, reach in metres)."""
    tan_e = math.tan(math.radians(el))
    gx0, gy0 = int(math.floor(X.min())) - 2, int(math.floor(Y.min())) - 2
    gw, gh = int(math.ceil(X.max())) + 3 - gx0, int(math.ceil(Y.max())) + 3 - gy0
    reach = min(max_len, (top - float(e_min)) / tan_e)
    m = int(math.ceil(reach / cell13)) + 4
    cgx0, cgy0, cgw, cgh = gx0 - m, gy0 - m, gw + 2 * m, gh + 2 * m
    grid = np.full((cgh, cgw), np.nan, np.float32)
    for r0 in range(0, cgh, 400):
        rows = slice(r0, min(cgh, r0 + 400))
        yy, xx = np.mgrid[cgy0 + r0:cgy0 + rows.stop, cgx0:cgx0 + cgw].astype(np.float64)
        dxw = np.maximum(0, np.maximum(gx0 - xx, xx - (gx0 + gw - 1)))
        dyw = np.maximum(0, np.maximum(gy0 - yy, yy - (gy0 + gh - 1)))
        dist = np.maximum(dxw, dyw) * cell13
        block = np.full(xx.shape, np.nan, np.float32)
        for z, limit in ((13, 3000.0), (12, 6000.0), (11, 12000.0), (10, 1e9)):
            sel = np.isnan(block) & (dist <= limit)
            if sel.any():
                f = 2.0 ** (13 - z)
                block[sel] = dem.sample(z, (xx[sel] + 0.5) / f, (yy[sel] + 0.5) / f)
        grid[rows] = block
    grid = np.nan_to_num(grid, nan=-1e9)
    depth, cells = sweep(grid, cell13, (m, m, gw, gh), az, tan_e, max_len=max_len)
    # depth[i, j] is the cell whose centre is global (gx0 + j + 0.5, gy0 + i + 0.5)
    dd = bilinear(depth.astype(np.float64), X - gx0 - 0.5, Y - gy0 - 0.5)
    return np.where(np.isfinite(dd), dd, -1.0), cells, reach
