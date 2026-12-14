//! The shadow of the relief: the port of `fr.toolmap.core.relief.ShadowSweep.sweepReference` and `shadeReference`
//! (P41.4.3, docs/specs/relief-soleil-vue.md § 6 and § 8).
//!
//! No trigonometry: the Kotlin code passes the sines and cosines. Same `f64` operations in the same order, no fused
//! multiply-add, so the same `f32` results bit for bit.

const NO_CEILING: f64 = -1.0e9;
const SHADOW_COLOUR: i32 = 0x23395B;
const SUN_COLOUR: i32 = 0xF5B041;
const SHADOW_OPACITY: f64 = 0.46;
const SHADOW_FULL_DEPTH_M: f64 = 6.0;
const SUN_OPACITY: f64 = 0.34;
const SUN_COS_LOW: f64 = 0.30;
const SUN_COS_SPAN: f64 = 0.60;

/// The sizes `sweep` works on, checked before anything is read: a turned grid that holds the tile.
pub struct SweepShape {
    pub rows: usize,
    pub cols: usize,
    pub u_lo: i32,
    pub v_lo: i32,
    pub size: usize,
}

impl SweepShape {
    /// Whether every cell the back projection reads is inside the grid (as the Kotlin code builds it).
    pub fn holds_tile(&self, ux: f64, uy: f64) -> bool {
        if self.size == 0 || self.rows < 2 || self.cols < 2 {
            return false;
        }
        let half = self.size as f64 / 2.0;
        let (vx, vy) = (-uy, ux);
        for &dx in &[0.5 - half, half - 0.5] {
            for &dy in &[0.5 - half, half - 0.5] {
                let pu = dx * ux + dy * uy - self.u_lo as f64;
                let pv = dx * vx + dy * vy - self.v_lo as f64;
                if !(pu >= 0.0 && pv >= 0.0) || pu.floor() as usize + 1 >= self.rows || pv.floor() as usize + 1 >= self.cols {
                    return false;
                }
            }
        }
        true
    }
}

#[allow(clippy::too_many_arguments)]
pub fn sweep(
    grid: &[f32],
    shape: &SweepShape,
    curvature: f64,
    rise: f64,
    ux: f64,
    uy: f64,
    dem: &[f32],
    cell: f64,
    sun_x: f64,
    sun_y: f64,
    sun_z: f64,
    depth_out: &mut [f32],
    cos_out: &mut [f32],
) {
    let (rows, cols, size) = (shape.rows, shape.cols, shape.size);
    let mut depths = vec![0f64; rows * cols];
    let mut ceiling = vec![NO_CEILING; cols];
    for r in (0..rows).rev() {
        let u = (shape.u_lo + r as i32) as f64;
        for c in 0..cols {
            let v = (shape.v_lo + c as i32) as f64;
            let raw = grid[r * cols + c] as f64;
            let zc = raw - curvature * (u * u + v * v);
            if zc.is_nan() {
                depths[r * cols + c] = f64::NAN;
                ceiling[c] -= rise;
            } else {
                depths[r * cols + c] = ceiling[c] - zc;
                let m = if zc > ceiling[c] { zc } else { ceiling[c] };
                ceiling[c] = m - rise;
            }
        }
    }
    let (vx, vy) = (-uy, ux);
    let half = size as f64 / 2.0;
    let padded = size + 2;
    let two_cells = 2.0 * cell;
    for i in 0..size {
        let dy = i as f64 + 0.5 - half;
        for j in 0..size {
            let dx = j as f64 + 0.5 - half;
            let pu = dx * ux + dy * uy - shape.u_lo as f64;
            let pv = dx * vx + dy * vy - shape.v_lo as f64;
            let fu = pu.floor();
            let fv = pv.floor();
            let r0 = fu as usize;
            let c0 = fv as usize;
            let tu = pu - fu;
            let tv = pv - fv;
            let a = depths[r0 * cols + c0];
            let b = depths[r0 * cols + c0 + 1];
            let c = depths[(r0 + 1) * cols + c0];
            let d = depths[(r0 + 1) * cols + c0 + 1];
            let near = a + (b - a) * tv;
            let far = c + (d - c) * tv;
            depth_out[i * size + j] = (near + (far - near) * tu) as f32;
            let west = dem[(i + 1) * padded + j] as f64;
            let east = dem[(i + 1) * padded + j + 2] as f64;
            let north = dem[i * padded + j + 1] as f64;
            let south = dem[(i + 2) * padded + j + 1] as f64;
            let ge = (east - west) / two_cells;
            let gn = (north - south) / two_cells;
            cos_out[i * size + j] = ((sun_z - ge * sun_x - gn * sun_y) / (ge * ge + gn * gn + 1.0).sqrt()) as f32;
        }
    }
}

#[inline(always)]
fn clamp_index(i: i64, size: usize) -> usize {
    if i < 0 {
        0
    } else if i > size as i64 - 1 {
        size - 1
    } else {
        i as usize
    }
}

#[inline(always)]
fn bilinear(values: &[f32], size: usize, px: f64, py: f64) -> f64 {
    let fx = px.floor();
    let fy = py.floor();
    let x0 = fx as i64;
    let y0 = fy as i64;
    let tx = px - fx;
    let ty = py - fy;
    let xa = clamp_index(x0, size);
    let xb = clamp_index(x0 + 1, size);
    let ya = clamp_index(y0, size);
    let yb = clamp_index(y0 + 1, size);
    let a = values[ya * size + xa] as f64;
    let b = values[ya * size + xb] as f64;
    let c = values[yb * size + xa] as f64;
    let d = values[yb * size + xb] as f64;
    let top = a + (b - a) * tx;
    let bottom = c + (d - c) * tx;
    top + (bottom - top) * ty
}

/// `ShadowSweep.colour`.
pub fn colour(depth: f64, cos_incidence: f64) -> i32 {
    if depth.is_nan() {
        return 0;
    }
    let mut s = depth / SHADOW_FULL_DEPTH_M;
    if s < 0.0 {
        s = 0.0;
    }
    if s > 1.0 {
        s = 1.0;
    }
    let shadow = SHADOW_OPACITY * s;
    let mut sun = 0.0;
    if !cos_incidence.is_nan() {
        sun = SUN_OPACITY * (cos_incidence - SUN_COS_LOW) / SUN_COS_SPAN;
        if sun < 0.0 {
            sun = 0.0;
        }
        if sun > SUN_OPACITY {
            sun = SUN_OPACITY;
        }
        sun *= 1.0 - s;
    }
    let under = sun * (1.0 - shadow);
    let alpha = shadow + under;
    if alpha <= 0.0 {
        return 0;
    }
    let channel = |shift: i32| -> i32 {
        let value = (((SHADOW_COLOUR >> shift) & 0xFF) as f64 * shadow + ((SUN_COLOUR >> shift) & 0xFF) as f64 * under) / alpha;
        (value + 0.5).floor() as i32
    };
    let a = (alpha * 255.0 + 0.5).floor() as i32;
    (a << 24) | (channel(16) << 16) | (channel(8) << 8) | channel(0)
}

/// `ShadowSweep.shadeReference`.
#[allow(clippy::too_many_arguments)]
pub fn shade(depths: &[f32], cosines: &[f32], size: usize, levels: u32, col: i32, row: i32, out_size: usize, out: &mut [i32]) {
    let scale = size as f64 / ((1u64 << levels) as f64 * out_size as f64);
    for i in 0..out_size {
        let py = ((row as f64 * out_size as f64 + i as f64) + 0.5) * scale - 0.5;
        for j in 0..out_size {
            let px = ((col as f64 * out_size as f64 + j as f64) + 0.5) * scale - 0.5;
            let d = bilinear(depths, size, px, py);
            let ci = bilinear(cosines, size, px, py);
            out[i * out_size + j] = colour(d, ci);
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn colours_of_the_specification() {
        assert_eq!(colour(10.0, 0.9), (117 << 24) | 0x23395B);
        assert_eq!(colour(-5.0, 1.0), (87 << 24) | 0xF5B041);
        assert_eq!(colour(-5.0, 0.1), 0);
        assert_eq!(colour(f64::NAN, 1.0), 0);
    }

    #[test]
    fn flat_ground_has_no_shadow() {
        let size = 4;
        let shape = SweepShape { rows: 12, cols: 8, u_lo: -4, v_lo: -4, size };
        assert!(shape.holds_tile(0.0, -1.0));
        let grid = vec![1000f32; 12 * 8];
        let dem = vec![1000f32; 36];
        let mut depth = vec![0f32; 16];
        let mut cos = vec![0f32; 16];
        sweep(&grid, &shape, 0.0, 1.0, 0.0, -1.0, &dem, 10.0, 0.0, 0.5, 0.8, &mut depth, &mut cos);
        assert!(depth.iter().all(|&d| d < 0.0));
        assert!(cos.iter().all(|&c| (c - 0.8).abs() < 1e-6));
    }
}
