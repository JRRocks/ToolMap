//! Slope and aspect masks of the layers (P41.1): the port of `fr.toolmap.core.terrain.Horn` and
//! `fr.toolmap.core.terrain.TerrainRaster`.
//!
//! Same operations in the same order as the Kotlin code, single precision, square roots correctly rounded and no
//! trigonometry: the tangents of the bounds and of the sectors, and the size of the pixels, come from the Kotlin side.
//! The opacities are the same bit for bit (`EngineParityTest`).

use crate::blend::{coerce_unit, jmax, jmin};
use crate::mask;

const MIN_STEP: f32 = 0.01;
const OPAQUE: f32 = 255.0;

const N: u32 = 1;
const NE: u32 = 2;
const E: u32 = 4;
const SE: u32 = 8;
const S: u32 = 16;
const SW: u32 = 32;
const W: u32 = 64;
const NW: u32 = 128;

/// The slope and aspect limits of a layer, as `TerrainLimits` gives them (NaN = no bound, `aspects` 0 = no aspect
/// condition), with tan 22.5° and tan² 5°.
#[derive(Clone, Copy, Debug)]
pub struct Limits {
    pub low_tan: f32,
    pub low_width: f32,
    pub high_tan: f32,
    pub high_width: f32,
    pub aspects: u32,
    pub sector_tan: f32,
    pub flat_tan2: f32,
}

impl Limits {
    fn has_slope(&self) -> bool {
        !self.low_tan.is_nan() || !self.high_tan.is_nan()
    }
}

/// Horn's gradient of every pixel of a `size` × `size` tile from its `padded` elevations ((`size` + 2)², a one pixel
/// border) and `spans` (8 × the size of a pixel, per row): `Horn.gradient`.
pub fn gradient(padded: &[f32], size: usize, spans: &[f32]) -> (Vec<f32>, Vec<f32>) {
    let side = size + 2;
    let mut east = vec![0f32; size * size];
    let mut south = vec![0f32; size * size];
    for r in 0..size {
        let up = r * side;
        let mid = up + side;
        let down = mid + side;
        let span = spans[r];
        for c in 0..size {
            let a = padded[up + c];
            let b = padded[up + c + 1];
            let cc = padded[up + c + 2];
            let d = padded[mid + c];
            let f = padded[mid + c + 2];
            let g = padded[down + c];
            let h = padded[down + c + 1];
            let i = padded[down + c + 2];
            east[r * size + c] = (cc + 2.0 * f + i - (a + 2.0 * d + g)) / span;
            south[r * size + c] = (g + 2.0 * h + i - (a + 2.0 * b + cc)) / span;
        }
    }
    (east, south)
}

/// The centre of a padded tile: the elevations as the masks of the elevation band read them.
pub fn center(padded: &[f32], size: usize) -> Vec<f32> {
    let side = size + 2;
    let mut out = Vec::with_capacity(size * size);
    for r in 0..size {
        let start = (r + 1) * side + 1;
        out.extend_from_slice(&padded[start..start + size]);
    }
    out
}

/// `TerrainRaster.interpolate`: a gradient component at the pixel centres of the map tile, copied at the elevations'
/// own zoom and size.
pub fn interpolate(grid: &[f32], dem_size: usize, depth: i32, col: i32, row: i32, size: usize) -> Vec<f32> {
    if depth == 0 && size == dem_size {
        grid.to_vec()
    } else {
        mask::elevations(grid, dem_size, depth, col, row, size)
    }
}

#[inline(always)]
fn lower(t: f32, l: &Limits) -> f32 {
    if l.low_tan.is_nan() {
        1.0
    } else {
        coerce_unit((t - l.low_tan) / l.low_width + 0.5)
    }
}

#[inline(always)]
fn upper(t: f32, l: &Limits) -> f32 {
    if l.high_tan.is_nan() {
        1.0
    } else {
        coerce_unit((l.high_tan - t) / l.high_width + 0.5)
    }
}

/// `TerrainRaster.sector`: the aspect bit of a slope whose gradient is (`east`, `south`), 0 for flat terrain.
#[inline(always)]
pub fn sector(east: f32, south: f32, l: &Limits) -> u32 {
    if east * east + south * south < l.flat_tan2 {
        return 0;
    }
    let x = -east;
    let y = south;
    let ax = x.abs();
    let ay = y.abs();
    let t = l.sector_tan;
    if ax <= t * ay {
        if y > 0.0 {
            N
        } else {
            S
        }
    } else if ay <= t * ax {
        if x > 0.0 {
            E
        } else {
            W
        }
    } else if y > 0.0 {
        if x > 0.0 {
            NE
        } else {
            NW
        }
    } else if x > 0.0 {
        SE
    } else {
        SW
    }
}

/// `TerrainRaster.alphas`: the opacity (0..255) of each pixel for the elevation band `low`..`high` (`None`:
/// unbounded), the slope bounds and the aspects of `l`; the lowest of them.
pub fn alphas(
    elevations: &[f32],
    east: &[f32],
    south: &[f32],
    size: usize,
    low: Option<f32>,
    high: Option<f32>,
    l: &Limits,
) -> Vec<u8> {
    let mut out = vec![0u8; size * size];
    let last = size - 1;
    let slopes = l.has_slope();
    for j in 0..size {
        let up = j.saturating_sub(1) * size;
        let down = (j + 1).min(last) * size;
        let line = j * size;
        for i in 0..size {
            let e = elevations[line + i];
            let gx = (elevations[line + (i + 1).min(last)] - elevations[line + i.saturating_sub(1)]).abs() * 0.5;
            let gy = (elevations[down + i] - elevations[up + i]).abs() * 0.5;
            let step = jmax(jmax(gx, gy), MIN_STEP);
            let mut a = 1.0f32;
            if let Some(low) = low {
                a = jmin(a, coerce_unit((e - low) / step + 0.5));
            }
            if let Some(high) = high {
                a = jmin(a, coerce_unit((high - e) / step + 0.5));
            }
            let ge = east[line + i];
            let gs = south[line + i];
            if slopes {
                let t = (ge * ge + gs * gs).sqrt();
                a = jmin(a, jmin(lower(t, l), upper(t, l)));
            }
            if l.aspects != 0 && sector(ge, gs, l) & l.aspects == 0 {
                a = 0.0;
            }
            out[line + i] = ((a * OPAQUE + 0.5) as i32) as u8;
        }
    }
    out
}

/// `TerrainRaster.tileAlphas`: from the padded elevation tile to the opacity of each pixel of the map tile under the
/// cell (`col`, `row`) of a 2^`depth` grid of it.
#[allow(clippy::too_many_arguments)]
pub fn tile_alphas(
    padded: &[f32],
    dem_size: usize,
    spans: &[f32],
    depth: i32,
    col: i32,
    row: i32,
    size: usize,
    low: Option<f32>,
    high: Option<f32>,
    l: &Limits,
) -> Vec<u8> {
    let dem = center(padded, dem_size);
    let (east, south) = gradient(padded, dem_size, spans);
    let heights = mask::elevations(&dem, dem_size, depth, col, row, size);
    let e = interpolate(&east, dem_size, depth, col, row, size);
    let s = interpolate(&south, dem_size, depth, col, row, size);
    alphas(&heights, &e, &s, size, low, high, l)
}

#[cfg(test)]
mod tests {
    use super::*;

    fn limits() -> Limits {
        Limits {
            low_tan: f32::NAN,
            low_width: f32::NAN,
            high_tan: f32::NAN,
            high_width: f32::NAN,
            aspects: 0,
            sector_tan: 0.414_213_57,
            flat_tan2: 0.007_654_9,
        }
    }

    #[test]
    fn a_plane_rising_eastwards_has_a_constant_gradient() {
        // 4 × 4 tile, 10 m more per pixel eastwards, pixels of 20 m.
        let padded: Vec<f32> = (0..36).map(|k| (k % 6) as f32 * 10.0).collect();
        let (east, south) = gradient(&padded, 4, &[160.0; 4]);
        assert!(east.iter().all(|&v| v == 0.5));
        assert!(south.iter().all(|&v| v == 0.0));
    }

    #[test]
    fn sectors_follow_the_way_down() {
        let l = limits();
        assert_eq!(N, sector(0.0, 0.5, &l));
        assert_eq!(S, sector(0.0, -0.5, &l));
        assert_eq!(E, sector(-0.5, 0.0, &l));
        assert_eq!(W, sector(0.5, 0.0, &l));
        assert_eq!(NE, sector(-0.5, 0.5, &l));
        assert_eq!(0, sector(0.01, 0.01, &l));
    }

    #[test]
    fn without_slope_or_aspect_the_bytes_are_those_of_the_elevation_mask() {
        let el: Vec<f32> = (0..64 * 64).map(|i| 1400.0 + ((i * 37) % 300) as f32).collect();
        let zeros = vec![0.3f32; 64 * 64];
        let a = alphas(&el, &zeros, &zeros, 64, Some(1500.0), None, &limits());
        assert_eq!(mask::alphas(&el, 64, Some(1500.0), None), a);
    }
}
