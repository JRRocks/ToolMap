//! Cost of the relief computations proposed for :engine (prototype, no dependency).
//! Input: a square f32 little-endian elevation grid (side n, cell size c metres), as written by export_grid.py.
use std::time::Instant;

struct Grid { n: usize, z: Vec<f32> }

impl Grid {
    #[inline]
    fn bilinear(&self, x: f64, y: f64) -> f64 {
        // Cell centres at integer coordinates; outside: no terrain.
        if !(x >= 0.0 && y >= 0.0) { return f64::NEG_INFINITY; }
        let x0 = x as usize; let y0 = y as usize;
        if x0 + 1 >= self.n || y0 + 1 >= self.n { return f64::NEG_INFINITY; }
        let tx = x - x0 as f64; let ty = y - y0 as f64;
        let i = y0 * self.n + x0;
        let a = self.z[i] as f64; let b = self.z[i + 1] as f64;
        let c = self.z[i + self.n] as f64; let d = self.z[i + self.n + 1] as f64;
        let top = a + (b - a) * tx; let bot = c + (d - c) * tx;
        top + (bot - top) * ty
    }

    #[inline]
    fn node(&self, x: f64, y: f64) -> f64 {
        if !(x >= 0.0 && y >= 0.0) || x as usize >= self.n || y as usize >= self.n { return f64::NEG_INFINITY; }
        self.z[y as usize * self.n + x as usize] as f64
    }
}

/// Shadow depth for a w x w window at (x0, y0), sun direction (sx, sy) in grid axes, tan of its elevation.
fn sweep(g: &Grid, cell: f64, x0: usize, y0: usize, w: usize, sx: f64, sy: f64, tan_e: f64, len_cells: f64,
         work: &mut Vec<f64>, out: &mut [f32]) -> usize {
    let (vx, vy) = (-sy, sx);
    let ox = x0 as f64 + (w as f64 - 1.0) / 2.0; let oy = y0 as f64 + (w as f64 - 1.0) / 2.0;
    let half = (w as f64 - 1.0) / 2.0;
    let mut umin = f64::MAX; let mut umax = f64::MIN; let mut vmin = f64::MAX; let mut vmax = f64::MIN;
    for (cx, cy) in [(-half, -half), (half, -half), (-half, half), (half, half)] {
        let u = cx * sx + cy * sy; let v = cx * vx + cy * vy;
        umin = umin.min(u); umax = umax.max(u); vmin = vmin.min(v); vmax = vmax.max(v);
    }
    let u_lo = umin.floor() - 1.0; let u_hi = (umax + len_cells).ceil() + 1.0;
    let v_lo = vmin.floor() - 1.0; let v_hi = vmax.ceil() + 1.0;
    let nu = (u_hi - u_lo) as usize + 1; let nv = (v_hi - v_lo) as usize + 1;
    work.clear(); work.resize(nu * nv, 0.0);
    let k = (1.0 - 0.13) / (2.0 * 6371008.8) * cell * cell;
    // Fill: one bilinear sample per working cell (rows: u, columns: v), curvature around the window centre.
    for iu in 0..nu {
        let u = u_lo + iu as f64;
        let row = iu * nv;
        for iv in 0..nv {
            let v = v_lo + iv as f64;
            let dx = u * sx + v * vx; let dy = u * sy + v * vy;
            work[row + iv] = g.bilinear(ox + dx, oy + dy) - (dx * dx + dy * dy) * k;
        }
    }
    // Sweep from the sun side; work becomes the depth under the shadow ceiling.
    let step = cell * tan_e;
    let mut ceil = vec![f64::NEG_INFINITY; nv];
    for iu in (0..nu).rev() {
        let row = iu * nv;
        for iv in 0..nv {
            let z = work[row + iv];
            work[row + iv] = ceil[iv] - z;
            let c = if z > ceil[iv] { z } else { ceil[iv] };
            ceil[iv] = c - step;
        }
    }
    // Back to the window: bilinear depth.
    for j in 0..w {
        for i in 0..w {
            let px = i as f64 - half; let py = j as f64 - half;
            let pu = px * sx + py * sy - u_lo; let pv = px * vx + py * vy - v_lo;
            let u0 = pu as usize; let v0 = pv as usize;
            let tu = pu - u0 as f64; let tv = pv - v0 as f64;
            let a = work[u0 * nv + v0]; let b = work[u0 * nv + v0 + 1];
            let c = work[(u0 + 1) * nv + v0]; let d = work[(u0 + 1) * nv + v0 + 1];
            let top = a + (b - a) * tv; let bot = c + (d - c) * tv;
            out[j * w + i] = (top + (bot - top) * tu) as f32;
        }
    }
    nu * nv
}

fn raymarch(g: &Grid, cell: f64, x0: usize, y0: usize, w: usize, sx: f64, sy: f64, tan_e: f64, zmax: f64,
            len_cells: usize, out: &mut [f32]) -> usize {
    let k = (1.0 - 0.13) / (2.0 * 6371008.8);
    let mut samples = 0usize;
    for j in 0..w {
        for i in 0..w {
            let x = (x0 + i) as f64; let y = (y0 + j) as f64;
            let z0 = g.bilinear(x, y);
            let mut best = f64::NEG_INFINITY;
            for s in 1..=len_cells {
                let d = s as f64 * cell;
                let ray = z0 + d * tan_e;
                if ray > zmax { break; }
                let zt = g.bilinear(x + s as f64 * sx, y + s as f64 * sy) - d * d * k;
                samples += 1;
                if zt - ray > best { best = zt - ray; if best > 0.0 { break; } }
            }
            out[j * w + i] = best as f32;
        }
    }
    samples
}

/// Viewshed: rays to every perimeter cell of a square of half side r (cells); along each ray one sample per metre up
/// to near_m (the ground next to the observer, see tools/relief/view.py), then one sample per cell.
/// Returns (rays, samples, visible fraction of samples).
/// What hides near the eye (tools/relief/view.py): the ground every metre (the rule), or a rule measured against it.
#[derive(Clone, Copy, Debug)]
enum Near { Metre, Nodes, Skip(f64), Edge(f64) }

fn viewshed(g: &Grid, cell: f64, ox: f64, oy: f64, eye: f64, target: f64, r: usize, near_m: f64, rule: Near, known: f64,
            clear: &mut Vec<f32>) -> (usize, usize, f64) {
    let k = (1.0 - 0.13) / (2.0 * 6371008.8);
    let h0 = g.bilinear(ox, oy).max(known) + eye; // known altitude of the point, NEG_INFINITY when there is none
    let mut dirs: Vec<(f64, f64)> = Vec::with_capacity(8 * r);
    let rf = r as f64;
    for t in 0..(2 * r) {
        let a = -rf + t as f64;
        dirs.push((a, -rf)); dirs.push((rf, a)); dirs.push((-a, rf)); dirs.push((-rf, -a));
    }
    clear.clear();
    let mut samples = 0usize; let mut visible = 0usize;
    for &(dx, dy) in &dirs {
        let len = (dx * dx + dy * dy).sqrt();
        let (ux, uy) = (dx / len, dy / len);
        let near = near_m as usize;
        let first = (near_m / cell).floor() as usize + 1; // first cell sample beyond the near field
        let total = near + (r + 1 - first); // up to the circle of radius r
        let mut best = f64::NEG_INFINITY;
        for i in 0..total {
            let d = if i < near { (i + 1) as f64 } else { (first + i - near) as f64 * cell };
            let z = g.bilinear(ox + ux * d / cell, oy + uy * d / cell);
            if z == f64::NEG_INFINITY { break; }
            let drop = d * d * k;
            let slope_t = (z + target - drop - h0) / d;
            let c = slope_t - best;
            clear.push(c as f32);
            samples += 1;
            if c >= 0.0 { visible += 1; }
            let slope = match rule {
                Near::Metre => (z - drop - h0) / d,
                Near::Nodes if i < near => {
                    // the grid node nearest to the sample, at its own distance; the observer's node hides nothing
                    let (nx, ny) = ((ox + ux * d / cell).round(), (oy + uy * d / cell).round());
                    if nx == ox.round() && ny == oy.round() { f64::NEG_INFINITY } else {
                        let dn = ((nx - ox) * (nx - ox) + (ny - oy) * (ny - oy)).sqrt() * cell;
                        (g.node(nx, ny) - dn * dn * k - h0) / dn
                    }
                }
                Near::Nodes => (z - drop - h0) / d,
                Near::Skip(m) => if d < m { f64::NEG_INFINITY } else { (z - drop - h0) / d },
                Near::Edge(m) => { let s = (z - drop - h0) / d; if d < m && s <= 0.0 { f64::NEG_INFINITY } else { s } }
            };
            if slope > best { best = slope; }
        }
    }
    (dirs.len(), samples, visible as f64 / samples.max(1) as f64)
}

fn median(mut v: Vec<f64>) -> f64 { v.sort_by(|a, b| a.partial_cmp(b).unwrap()); v[v.len() / 2] }

fn main() {
    let args: Vec<String> = std::env::args().collect();
    let path = &args[1]; let n: usize = args[2].parse().unwrap(); let cell: f64 = args[3].parse().unwrap();
    let bytes = std::fs::read(path).unwrap();
    let z: Vec<f32> = bytes.chunks_exact(4).map(|b| f32::from_le_bytes([b[0], b[1], b[2], b[3]])).collect();
    assert_eq!(z.len(), n * n);
    let zmax = z.iter().cloned().fold(f32::MIN, f32::max) as f64;
    let g = Grid { n, z };
    let w = 256; let x0 = n / 2 - 128; let y0 = n / 2 - 128;
    let mut work = Vec::new(); let mut out = vec![0f32; w * w];
    println!("grid {} x {}, cell {:.2} m", n, n, cell);
    for &(az, el) in &[(139.7f64, 10.9f64), (159.5, 18.8), (188.8, 20.9), (216.4, 12.9), (180.0, 5.0), (180.0, 40.0)] {
        let (sx, sy) = (az.to_radians().sin(), -az.to_radians().cos());
        let tan_e = el.to_radians().tan();
        let len_cells = ((zmax - 580.0) / tan_e).min(30000.0) / cell;
        let mut ts = Vec::new(); let mut cells = 0;
        for _ in 0..15 { let t = Instant::now(); cells = sweep(&g, cell, x0, y0, w, sx, sy, tan_e, len_cells, &mut work, &mut out); ts.push(t.elapsed().as_secs_f64() * 1e3); }
        let shade = out.iter().filter(|&&d| d > 0.0).count() as f64 / out.len() as f64;
        let mut rm = vec![0f32; w * w];
        let t = Instant::now(); let samples = raymarch(&g, cell, x0, y0, w, sx, sy, tan_e, zmax, len_cells as usize, &mut rm); let trm = t.elapsed().as_secs_f64() * 1e3;
        let agree = out.iter().zip(rm.iter()).filter(|(a, b)| (**a > 0.0) == (**b > 0.0)).count() as f64 / out.len() as f64;
        println!("sun az {:5.1} el {:4.1}: sweep {:.2} ms ({} cells, context {:.1} km), shadow {:.1}% | raymarch {:.1} ms ({} samples) | agree {:.2}%",
                 az, el, median(ts), cells, len_cells * cell / 1000.0, shade * 100.0, trm, samples, agree * 100.0);
    }
    let mut clear = Vec::new();
    for &r_m in &[2500.0f64, 5000.0, 10000.0] {
        let r = (r_m / cell) as usize;
        for &near_m in &[0.0f64, 100.0] {
            let mut ts = Vec::new(); let mut res = (0, 0, 0.0);
            for _ in 0..7 { let t = Instant::now(); res = viewshed(&g, cell, (n / 2) as f64, (n / 2) as f64, 1.7, 1.7, r, near_m, Near::Metre, f64::NEG_INFINITY, &mut clear); ts.push(t.elapsed().as_secs_f64() * 1e3); }
            println!("viewshed radius {:.1} km (single resolution, every metre up to {} m): {:.1} ms, {} rays, {} samples, visible {:.1}%",
                     r_m / 1000.0, near_m, median(ts), res.0, res.1, res.2 * 100.0);
        }
    }
    // Near-field rules and the known altitude (P41.5): same radius, measured in turns so that the load of the machine
    // falls on all of them alike.
    let r = (5000.0 / cell) as usize;
    let (cx, cy) = ((n / 2) as f64, (n / 2) as f64);
    let ground = g.bilinear(cx, cy);
    let cases: [(&str, Near, f64); 6] = [("every metre near the eye", Near::Metre, f64::NEG_INFINITY),
        ("grid nodes near the eye", Near::Nodes, f64::NEG_INFINITY), ("one cell ignored (13 m)", Near::Skip(13.3), f64::NEG_INFINITY),
        ("ground below the eye ignored within 30 m", Near::Edge(30.0), f64::NEG_INFINITY),
        ("... within 100 m", Near::Edge(100.0), f64::NEG_INFINITY), ("known altitude (relief + 50 m)", Near::Metre, ground + 50.0)];
    let mut ts: Vec<Vec<f64>> = vec![Vec::new(); cases.len()];
    for _ in 0..9 {
        for (c, &(_, rule, known)) in cases.iter().enumerate() {
            let t = Instant::now(); viewshed(&g, cell, cx, cy, 1.7, 1.7, r, 100.0, rule, known, &mut clear); ts[c].push(t.elapsed().as_secs_f64() * 1e3);
        }
    }
    for (c, &(name, _, _)) in cases.iter().enumerate() {
        println!("viewshed 5 km, {}: {:.1} ms", name, median(ts[c].clone()));
    }
}
