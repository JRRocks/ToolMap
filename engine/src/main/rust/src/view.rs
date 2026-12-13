//! What is seen from a point: the port of `fr.toolmap.core.relief.Viewshed.raysReference` and
//! `clearancesReference` (P41.5.1, P41.5.2; docs/specs/relief-soleil-vue.md § 7.1 and § 8).
//!
//! No trigonometry: a pixel finds its ray towards the cells of the border of a square by a division and a rounding.
//! Same `f64` operations in the same order as the Kotlin code.

/// `Viewshed.raysReference`: along each ray the running maximum of the obstacle slopes, inclusive.
pub fn rays(elevations: &[f32], rays: usize, samples: usize, distances: &[f64], drops: &[f64], eye: f64, out: &mut [f32]) {
    for r in 0..rays {
        let mut best = f64::NEG_INFINITY;
        for s in 0..samples {
            let z = elevations[r * samples + s] as f64;
            if !z.is_nan() {
                let slope = (z - drops[s] - eye) / distances[s];
                if slope > best {
                    best = slope;
                }
            }
            out[r * samples + s] = best as f32;
        }
    }
}

/// `Viewshed.rayOf`: the ray of the offset (e, n), -1 at the observer.
pub fn ray_of(e: f64, n: f64, half: i32) -> i64 {
    let m = half as f64;
    let ae = e.abs();
    let an = n.abs();
    if ae == 0.0 && an == 0.0 {
        return -1;
    }
    let half = half as i64;
    let total = 8 * half;
    let index = if ae >= an {
        if e > 0.0 {
            (n * m / ae + 0.5).floor() as i64 + half
        } else {
            4 * half + half - (n * m / ae + 0.5).floor() as i64
        }
    } else if n > 0.0 {
        2 * half + half - (e * m / an + 0.5).floor() as i64
    } else {
        6 * half + (e * m / an + 0.5).floor() as i64 + half
    };
    ((index % total) + total) % total
}

/// `Viewshed.clearancesReference`.
#[allow(clippy::too_many_arguments)]
pub fn clearances(
    grounds: &[f32],
    size: usize,
    east0: f64,
    north0: f64,
    pixel_m: f64,
    half: i32,
    distances: &[f64],
    running_max: &[f32],
    eye: f64,
    target: f64,
    drop_coefficient: f64,
    radius: f64,
    out: &mut [f64],
) {
    let samples = distances.len();
    if eye.is_nan() {
        out[..size * size].fill(f64::NAN);
        return;
    }
    for i in 0..size {
        let n = north0 - i as f64 * pixel_m;
        for j in 0..size {
            let e = east0 + j as f64 * pixel_m;
            let ground = grounds[i * size + j] as f64;
            let d = (e * e + n * n).sqrt();
            if d > radius || ground.is_nan() {
                out[i * size + j] = f64::NAN;
                continue;
            }
            let ray = ray_of(e, n, half);
            let (mut lo, mut hi) = (0usize, samples);
            while lo < hi {
                let mid = (lo + hi) >> 1;
                if distances[mid] < d {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            let obstacle = if lo >= 1 && ray >= 0 {
                running_max[ray as usize * samples + lo - 1] as f64
            } else {
                f64::NEG_INFINITY
            };
            let safe = if d < 1.0 { 1.0 } else { d };
            let target_slope = (ground + target - safe * safe * drop_coefficient - eye) / safe;
            out[i * size + j] = if obstacle == f64::NEG_INFINITY { f64::INFINITY } else { (target_slope - obstacle) * safe };
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn rays_of_the_square_border() {
        let half = 5;
        assert_eq!(ray_of(5.0, -5.0, half), 0);
        assert_eq!(ray_of(1.0, 0.0, half), 5);
        assert_eq!(ray_of(0.0, 3.0, half), 15);
        assert_eq!(ray_of(-2.0, 0.0, half), 25);
        assert_eq!(ray_of(0.0, -1.0, half), 35);
        assert_eq!(ray_of(0.0, 0.0, half), -1);
    }

    #[test]
    fn a_wall_hides_what_is_behind() {
        let distances = [10.0, 20.0, 30.0];
        let elevations = [0f32, 50.0, 0.0];
        let mut out = [0f32; 3];
        rays(&elevations, 1, 3, &distances, &[0.0; 3], 1.7, &mut out);
        assert!(out[2] > 2.0);
    }
}
