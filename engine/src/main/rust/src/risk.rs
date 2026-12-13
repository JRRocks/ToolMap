//! The avalanche risk layer (P41.1.7.2): the port of `fr.toolmap.core.terrain.RiskRaster`.
//!
//! Same operations in the same order as the Kotlin code, single precision, square root correctly rounded: the
//! colours are the same bit for bit (`EngineParityTest`).

use crate::blend::coerce_unit;
use crate::mask;
use crate::terrain::{self, Limits};

const OPAQUE: f32 = 255.0;
/// Index 0 (no valid bulletin) and the levels 1 to 5.
pub const LEVELS: usize = 6;
/// Levels of a zone: 8 sectors above the altitude, then 8 below.
pub const PER_ZONE: usize = 16;
const BELOW: usize = 8;
/// Zones of a tile: a byte per pixel.
pub const MAX_ZONES: usize = 256;

/// The risk of each zone of a tile, as `RiskTable` holds it, and the colours of `RiskStyle`.
pub struct Table<'a> {
    pub altitudes: &'a [f32],
    pub levels: &'a [u8],
    pub exposed: &'a [i32],
    pub colors: &'a [i32],
    pub alphas: &'a [f32],
}

impl Table<'_> {
    /// True when every zone of `zones` has its altitude, its 16 levels (0 to 5) and its aspects, with 6 colours and
    /// 12 opacities: what the pixel loop may index without a check.
    pub fn fits(&self, zones: &[u8]) -> bool {
        let n = self.altitudes.len();
        n >= 1
            && self.levels.len() == n * PER_ZONE
            && self.exposed.len() == n
            && self.colors.len() == LEVELS
            && self.alphas.len() == 2 * LEVELS
            && self.levels.iter().all(|&l| (l as usize) < LEVELS)
            && self.exposed.iter().all(|&e| (0..=0xFF).contains(&e))
            && zones.iter().all(|&z| (z as usize) < n)
    }
}

/// `RiskRaster.pixels`: the ARGB of each pixel, the colour of the level of its zone, sector and altitude on slopes
/// from `min_tan` (ramp `min_width` wide), at the opacity of its aspect; 0 outside every massif. `table` must fit
/// `zones` ([Table::fits]).
#[allow(clippy::too_many_arguments)]
pub fn pixels(
    elevations: &[f32],
    east: &[f32],
    south: &[f32],
    size: usize,
    zones: &[u8],
    table: &Table,
    min_tan: f32,
    min_width: f32,
    l: &Limits,
) -> Vec<i32> {
    let mut out = vec![0i32; size * size];
    for p in 0..size * size {
        let zone = zones[p] as usize;
        if zone == 0 {
            continue;
        }
        let ge = east[p];
        let gs = south[p];
        let t = (ge * ge + gs * gs).sqrt();
        let ramp = coerce_unit((t - min_tan) / min_width + 0.5);
        let bit = terrain::sector(ge, gs, l);
        if bit == 0 {
            continue;
        }
        let base = zone * PER_ZONE + bit.trailing_zeros() as usize;
        let above = elevations[p] >= table.altitudes[zone];
        let level = table.levels[if above { base } else { base + BELOW }] as usize;
        let strong = (table.exposed[zone] as u32) & bit != 0;
        let a = ramp * table.alphas[if strong { level } else { LEVELS + level }];
        let alpha = (a * OPAQUE + 0.5) as i32;
        if alpha != 0 {
            out[p] = ((alpha as u32) << 24 | (table.colors[level] as u32 & 0x00FF_FFFF)) as i32;
        }
    }
    out
}

/// `RiskRaster.tilePixelsReference`: from the padded elevation tile to the colour of each pixel of the map tile under
/// the cell (`col`, `row`) of a 2^`depth` grid of it.
#[allow(clippy::too_many_arguments)]
pub fn tile_pixels(
    padded: &[f32],
    dem_size: usize,
    spans: &[f32],
    depth: i32,
    col: i32,
    row: i32,
    size: usize,
    zones: &[u8],
    table: &Table,
    min_tan: f32,
    min_width: f32,
    l: &Limits,
) -> Vec<i32> {
    let dem = terrain::center(padded, dem_size);
    let (east, south) = terrain::gradient(padded, dem_size, spans);
    let heights = mask::elevations(&dem, dem_size, depth, col, row, size);
    let e = terrain::interpolate(&east, dem_size, depth, col, row, size);
    let s = terrain::interpolate(&south, dem_size, depth, col, row, size);
    pixels(&heights, &e, &s, size, zones, table, min_tan, min_width, l)
}

#[cfg(test)]
mod tests {
    use super::*;

    const COLORS: [i32; LEVELS] = [0x6B737A, 0xFFECA0, 0xFFCE40, 0xFF8800, 0xD62418, 0x601050];
    const ALPHAS: [f32; 2 * LEVELS] = [0.42, 0.78, 0.78, 0.78, 0.78, 0.78, 0.42, 0.30, 0.30, 0.30, 0.30, 0.30];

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

    fn levels(above: u8, below: u8) -> Vec<u8> {
        let mut l = vec![0u8; 2 * PER_ZONE];
        l[PER_ZONE..PER_ZONE + 8].fill(above);
        l[PER_ZONE + 8..].fill(below);
        l
    }

    #[test]
    fn a_steep_north_slope_takes_the_colour_of_its_level() {
        let lv = levels(3, 2);
        let table = Table { altitudes: &[f32::NAN, 2200.0], levels: &lv, exposed: &[0, 1], colors: &COLORS, alphas: &ALPHAS };
        // Facing north (the way down points north), tan 0.8 (39°): fully over a 30° minimum.
        let out = pixels(&[2500.0, 1800.0], &[0.0, 0.0], &[0.8, 0.8], 1, &[1], &table, 0.577_35, 0.020_3, &limits());
        assert_eq!(((0.78f32 * 255.0 + 0.5) as u32) << 24 | 0xFF8800, out[0] as u32);
        let low = pixels(&[1800.0], &[0.0], &[0.8], 1, &[1], &table, 0.577_35, 0.020_3, &limits());
        assert_eq!(((0.78f32 * 255.0 + 0.5) as u32) << 24 | 0xFFCE40, low[0] as u32);
    }

    #[test]
    fn gentle_slopes_and_pixels_outside_the_massifs_stay_empty() {
        let lv = levels(3, 3);
        let table = Table { altitudes: &[f32::NAN, f32::NAN], levels: &lv, exposed: &[0, 0xFF], colors: &COLORS, alphas: &ALPHAS };
        assert_eq!(vec![0], pixels(&[2500.0], &[0.0], &[0.3], 1, &[1], &table, 0.577_35, 0.020_3, &limits()));
        assert_eq!(vec![0], pixels(&[2500.0], &[0.0], &[0.8], 1, &[0], &table, 0.577_35, 0.020_3, &limits()));
    }

    #[test]
    fn a_table_that_does_not_fit_is_refused() {
        let lv = levels(3, 6);
        let table = Table { altitudes: &[f32::NAN, 0.0], levels: &lv, exposed: &[0, 0], colors: &COLORS, alphas: &ALPHAS };
        assert!(!table.fits(&[1]));
        let ok = levels(3, 2);
        let table = Table { altitudes: &[f32::NAN, 0.0], levels: &ok, exposed: &[0, 0], colors: &COLORS, alphas: &ALPHAS };
        assert!(table.fits(&[0, 1]));
        assert!(!table.fits(&[2]));
    }
}
