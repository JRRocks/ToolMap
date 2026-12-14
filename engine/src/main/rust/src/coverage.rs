//! The per-cell budget of the mobile network: the port of `fr.toolmap.core.network.CoverageBudget.budgetReference`
//! (P41.12.4; docs/specs/calques-donnees.md § 4.3, point 4).
//!
//! Only +, -, *, /, sqrt and readings of the tables computed by Kotlin (log10 of the mantissa, atan of a ratio): same
//! `f64` operations in the same order as the Kotlin code, so the levels are the same to the bit.

const TABLE: usize = 4096;
const LOG10_2: f64 = 0.30102999566398120;
const PHONE_M: f64 = 1.5;
/// Values and layers per system (`CoverageBudget.STRIDE`, `CoverageBudget.LAYERS`).
pub const STRIDE: usize = 6;
pub const LAYERS: usize = 4;

/// `CoverageBudget.log10`.
pub fn log10(x: f64, table: &[f64]) -> f64 {
    let bits = x.to_bits();
    let e = ((bits >> 52) & 0x7FF) as i32 - 1023;
    let m = f64::from_bits((bits & 0x000F_FFFF_FFFF_FFFF) | 0x3FF0_0000_0000_0000);
    let t = (m - 1.0) * TABLE as f64;
    let i = t as usize;
    let f = t - i as f64;
    e as f64 * LOG10_2 + (table[i] + (table[i + 1] - table[i]) * f)
}

fn lerp(table: &[f64], r: f64) -> f64 {
    let t = r * TABLE as f64;
    let i = t as usize;
    if i >= TABLE {
        return table[TABLE];
    }
    let f = t - i as f64;
    table[i] + (table[i + 1] - table[i]) * f
}

/// `CoverageBudget.atan2Deg`.
pub fn atan2_deg(y: f64, x: f64, table: &[f64]) -> f64 {
    let ax = x.abs();
    let ay = y.abs();
    if ax == 0.0 && ay == 0.0 {
        return 0.0;
    }
    let mut a = if ay <= ax { lerp(table, ay / ax) } else { 90.0 - lerp(table, ax / ay) };
    if x < 0.0 {
        a = 180.0 - a;
    }
    if y < 0.0 {
        a = -a;
    }
    a
}

/// The tables and the systems of one site.
pub struct Site<'a> {
    pub antenna_alt: f64,
    pub values: &'a [f64],
    pub layers: &'a [i32],
    pub azimuth_starts: &'a [i32],
    pub azimuths: &'a [f64],
    pub log10: &'a [f64],
    pub atan: &'a [f64],
}

/// `CoverageBudget.budgetReference`.
#[allow(clippy::too_many_arguments)]
pub fn budget(
    grounds: &[f32],
    angles: &[f64],
    obstacles: &[f64],
    size: usize,
    east0: f64,
    north0: f64,
    pixel_m: f64,
    site: &Site,
    best: &mut [f64],
) {
    let n = size * size;
    let count = site.layers.len() / LAYERS;
    for i in 0..size {
        let north = north0 - i as f64 * pixel_m;
        for j in 0..size {
            let k = i * size + j;
            let angle = angles[k];
            if angle.is_nan() {
                continue;
            }
            let east = east0 + j as f64 * pixel_m;
            let ground = grounds[k] as f64;
            let mut d = (east * east + north * north).sqrt();
            if d < 1.0 {
                d = 1.0;
            }
            let dz = site.antenna_alt - (ground + PHONE_M);
            let slant = (d * d + dz * dz).sqrt();
            let bearing = atan2_deg(east, north, site.atan);
            let elevation = atan2_deg(-dz, d, site.atan);
            let mut height = site.antenna_alt - ground;
            if height < 30.0 {
                height = 30.0;
            }
            if height > 300.0 {
                height = 300.0;
            }
            let lh = log10(height, site.log10);
            let km = d / 1000.0;
            let ld = log10(if km > 1.0 { km } else { 1.0 }, site.log10);
            let ls = log10(slant, site.log10);
            let e = (elevation + 3.0) / 10.0;
            let mut vertical = 12.0 * e * e;
            if vertical > 25.0 {
                vertical = 25.0;
            }
            let obstacle = obstacles[k];
            for s in 0..count {
                let o = s * STRIDE;
                let v = &site.values[o..o + STRIDE];
                if d > v[2] {
                    continue;
                }
                let mut horizontal = 0.0;
                let from = site.azimuth_starts[s] as usize;
                let to = site.azimuth_starts[s + 1] as usize;
                if to > from {
                    horizontal = f64::NEG_INFINITY;
                    for a in from..to {
                        let off = (((bearing - site.azimuths[a] + 180.0) % 360.0 + 360.0) % 360.0 - 180.0).abs();
                        let q = off / 65.0;
                        let mut loss = 12.0 * q * q;
                        if loss > 25.0 {
                            loss = 25.0;
                        }
                        if -loss > horizontal {
                            horizontal = -loss;
                        }
                    }
                }
                let mut pattern = -(horizontal - vertical);
                if pattern > 25.0 {
                    pattern = 25.0;
                }
                pattern = -pattern;
                let free = v[3] + 20.0 * ls;
                let hata = v[4] - 13.82 * lh + (44.9 - 6.55 * lh) * ld;
                let path = if free > hata { free } else { hata };
                let mut diffraction = 0.0;
                if angle > 0.0 && !obstacle.is_nan() {
                    let d1 = if obstacle > 1.0 { obstacle } else { 1.0 };
                    let rest = d - obstacle;
                    let d2 = if rest > 1.0 { rest } else { 1.0 };
                    let nu = angle * obstacle * (2.0 * d / (d1 * d2)).sqrt() / v[5].sqrt();
                    if nu > -0.78 {
                        let w = nu - 0.1;
                        diffraction = 6.9 + 20.0 * log10((w * w + 1.0).sqrt() + w, site.log10);
                    }
                }
                let gap = v[0] + pattern - path - diffraction - v[1];
                for l in 0..LAYERS {
                    let layer = site.layers[s * LAYERS + l];
                    if layer < 0 {
                        continue;
                    }
                    let at = layer as usize * n + k;
                    if gap > best[at] {
                        best[at] = gap;
                    }
                }
            }
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn tables() -> (Vec<f64>, Vec<f64>) {
        let log: Vec<f64> = (0..=TABLE).map(|i| (1.0 + i as f64 / TABLE as f64).log10()).collect();
        let atan: Vec<f64> = (0..=TABLE).map(|i| (i as f64 / TABLE as f64).atan().to_degrees()).collect();
        (log, atan)
    }

    #[test]
    fn tables_give_log10_and_atan() {
        let (log, atan) = tables();
        for x in [1.0, 2.5, 30.0, 1234.5, 98765.4] {
            assert!((log10(x, &log) - x.log10()).abs() < 1e-6);
        }
        assert_eq!(atan2_deg(0.0, 0.0, &atan), 0.0);
        assert!((atan2_deg(1.0, -1.0, &atan) - 135.0).abs() < 1e-6);
        assert!((atan2_deg(-3.0, 0.0, &atan) + 90.0).abs() < 1e-9);
    }

    #[test]
    fn a_seen_cell_gets_a_level_in_its_layers_only() {
        let (log, atan) = tables();
        // One LTE 800 system of the first operator: constants as Kotlin computes them.
        let lf = 800f64.log10();
        let mobile = (1.1 * lf - 0.7) * 1.5 - (1.56 * lf - 0.8);
        let base = 69.55 + 26.16 * lf;
        let values = [28.0, -100.0, 30_000.0, 32.44 - 60.0 + 20.0 * lf, base - mobile - 4.78 * lf * lf + 18.33 * lf - 40.94, 299.792458 / 800.0];
        let layers = [0, 1, 8, 9];
        let site = Site { antenna_alt: 1_030.0, values: &values, layers: &layers, azimuth_starts: &[0, 0], azimuths: &[], log10: &log, atan: &atan };
        let mut best = vec![f64::NEG_INFINITY; 10];
        budget(&[1_000.0], &[0.0], &[f64::NAN], 1, 2_000.0, 0.0, 1.0, &site, &mut best);
        assert!(best[0] > 0.0 && best[0] == best[1] && best[0] == best[8] && best[0] == best[9]);
        assert!(best[2] == f64::NEG_INFINITY);
    }
}
