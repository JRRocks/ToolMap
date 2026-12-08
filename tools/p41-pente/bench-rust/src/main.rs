//! P41.1 design prototype (not app code, docs/specs/slope-zone-maps.md): the per-tile work of a layer drawn by slope,
//! aspect and elevation, and of the avalanche-risk layer, as the Rust engine of :engine would do it. Same operations,
//! in the same order, as ../bench-java/SlopeBench.java: the two print the same digests (bit parity).
//!
//!   python3 tools/p41-pente/slope_proto.py bench-data <dir>
//!   cargo run --release --manifest-path tools/p41-pente/bench-rust/Cargo.toml -- <dir>

use std::hint::black_box;
use std::time::Instant;

const S: usize = 256;
const A: usize = S + 2;

/// Horn's gradient of each pixel of the tile from its 258 x 258 window: dz/d east and dz/d south, m/m.
fn horn(dem: &[f32], res: &[f64], east: &mut [f32], south: &mut [f32]) {
    for j in 0..S {
        let eight_res = (8.0 * res[j]) as f32;
        let (up, mid, down) = (j * A, (j + 1) * A, (j + 2) * A);
        for i in 0..S {
            let (a, b, c) = (dem[up + i], dem[up + i + 1], dem[up + i + 2]);
            let (d, f) = (dem[mid + i], dem[mid + i + 2]);
            let (g, h, k) = (dem[down + i], dem[down + i + 1], dem[down + i + 2]);
            east[j * S + i] = ((c + 2.0 * f + k) - (a + 2.0 * d + g)) / eight_res;
            south[j * S + i] = ((g + 2.0 * h + k) - (a + 2.0 * b + c)) / eight_res;
        }
    }
}

/// One grid (elevations or a gradient component) interpolated like MaskRaster.elevations.
fn sample(grid: &[f32], depth: u32, col: i32, row: i32, out: &mut [f32]) {
    let side = (1i32 << depth) as f64;
    let last = (S - 1) as i32;
    let mut xs = [0f64; S];
    for (i, x) in xs.iter_mut().enumerate() {
        *x = (col as f64 + (i as f64 + 0.5) / S as f64) / side * S as f64 - 0.5;
    }
    for j in 0..S {
        let py = (row as f64 + (j as f64 + 0.5) / S as f64) / side * S as f64 - 0.5;
        let y0 = py.floor() as i32;
        let ty = (py - y0 as f64) as f32;
        let r0 = (y0.clamp(0, last) as usize) * S;
        let r1 = ((y0 + 1).clamp(0, last) as usize) * S;
        for i in 0..S {
            let px = xs[i];
            let x0 = px.floor() as i32;
            let tx = (px - x0 as f64) as f32;
            let c0 = x0.clamp(0, last) as usize;
            let c1 = (x0 + 1).clamp(0, last) as usize;
            let top = grid[r0 + c0] + (grid[r0 + c1] - grid[r0 + c0]) * tx;
            let bottom = grid[r1 + c0] + (grid[r1 + c1] - grid[r1 + c0]) * tx;
            out[j * S + i] = top + (bottom - top) * ty;
        }
    }
}

/// Sector 0..7 (N, NE, E, SE, S, SW, W, NW) the slope faces, -1 when flatter than `flat2` (a squared tangent).
#[inline(always)]
fn sector(e: f32, s: f32, flat2: f32, tan22: f32) -> i32 {
    if e * e + s * s < flat2 {
        return -1;
    }
    let (de, dn) = (-e, s);
    let (ae, an) = (de.abs(), dn.abs());
    if ae <= tan22 * an {
        return if dn > 0.0 { 0 } else { 4 };
    }
    if an <= tan22 * ae {
        return if de > 0.0 { 2 } else { 6 };
    }
    if de > 0.0 {
        if dn > 0.0 { 1 } else { 3 }
    } else if dn > 0.0 {
        7
    } else {
        5
    }
}

#[inline(always)]
fn ramp(x: f32, edge: f32, width: f32) -> f32 {
    let v = (x - edge) / width + 0.5;
    if v < 0.0 {
        0.0
    } else if v > 1.0 {
        1.0
    } else {
        v
    }
}

struct Params {
    min_tan: f32,
    tan_width: f32,
    flat2: f32,
    tan22: f32,
}

/// Opacity of a layer drawn above `low` m, on slopes of `min_tan` and steeper, facing the sectors of `aspects`.
fn mask(elev: &[f32], east: &[f32], south: &[f32], low: f32, elev_step: f32, aspects: u32, p: &Params, out: &mut [u8]) {
    for i in 0..S * S {
        let (e, s) = (east[i], south[i]);
        let t = (e * e + s * s).sqrt();
        let mut a = ramp(elev[i], low, elev_step).min(ramp(t, p.min_tan, p.tan_width));
        let sec = sector(e, s, p.flat2, p.tan22);
        if sec < 0 || (aspects >> sec) & 1 == 0 {
            a = 0.0;
        }
        out[i] = (a * 255.0 + 0.5) as i32 as u8;
    }
}

/// ARGB of the risk layer: slopes of `min_tan` and steeper, the colour of the level of their zone.
#[allow(clippy::too_many_arguments)]
fn risk(
    elev: &[f32], east: &[f32], south: &[f32], altitude: f32, above: usize, below: usize, exposed: u32,
    palette: &[u32; 6], exposed_alpha: f32, other_alpha: f32, p: &Params, out: &mut [u32],
) {
    for i in 0..S * S {
        let (e, s) = (east[i], south[i]);
        let t = (e * e + s * s).sqrt();
        let level = if elev[i] >= altitude { above } else { below };
        let sec = sector(e, s, p.flat2, p.tan22);
        let strong = sec >= 0 && (exposed >> sec) & 1 != 0;
        let a = ramp(t, p.min_tan, p.tan_width) * if strong { exposed_alpha } else { other_alpha };
        let alpha = (a * 255.0 + 0.5) as i32 as u32;
        out[i] = (alpha << 24) | (palette[level] & 0x00FF_FFFF);
    }
}

fn fnv(bytes: impl Iterator<Item = u8>) -> u64 {
    let mut h: u64 = 0xcbf2_9ce4_8422_2325;
    for b in bytes {
        h ^= b as u64;
        h = h.wrapping_mul(0x0000_0100_0000_01b3);
    }
    h
}

fn fnv_f32(v: &[f32]) -> u64 {
    fnv(v.iter().flat_map(|x| x.to_le_bytes()))
}

fn fnv_u32(v: &[u32]) -> u64 {
    fnv(v.iter().flat_map(|x| x.to_le_bytes()))
}

/// Median of `runs` timings in milliseconds, after `warm` runs.
fn time(mut w: impl FnMut(), warm: usize, runs: usize) -> f64 {
    for _ in 0..warm {
        w();
    }
    let mut t: Vec<f64> = (0..runs)
        .map(|_| {
            let s = Instant::now();
            w();
            s.elapsed().as_secs_f64() * 1e3
        })
        .collect();
    t.sort_by(|a, b| a.partial_cmp(b).unwrap());
    t[runs / 2]
}

fn read_le<const N: usize>(path: &std::path::Path) -> Vec<[u8; N]> {
    let bytes = std::fs::read(path).unwrap_or_else(|e| panic!("{}: {e}", path.display()));
    bytes.chunks_exact(N).map(|c| c.try_into().unwrap()).collect()
}

fn main() {
    let dir = std::path::PathBuf::from(std::env::args().nth(1).expect("usage: slope-bench <dir>"));
    let dem: Vec<f32> = read_le::<4>(&dir.join("dem-13-4252-2915.f32")).into_iter().map(f32::from_le_bytes).collect();
    let res: Vec<f64> = read_le::<8>(&dir.join("res-13-4252-2915.f64")).into_iter().map(f64::from_le_bytes).collect();
    assert_eq!(dem.len(), A * A);
    assert_eq!(res.len(), S);
    let mut inner = vec![0f32; S * S];
    for j in 0..S {
        inner[j * S..(j + 1) * S].copy_from_slice(&dem[(j + 1) * A + 1..(j + 1) * A + 1 + S]);
    }
    let (mut east, mut south) = (vec![0f32; S * S], vec![0f32; S * S]);
    let (mut se, mut sx, mut ss) = (vec![0f32; S * S], vec![0f32; S * S], vec![0f32; S * S]);
    let mut alphas = vec![0u8; S * S];
    let mut argb = vec![0u32; S * S];
    // Parameters the Kotlin side would compute once per layer and pass in (no trigonometry in the loops).
    let p = Params {
        min_tan: 30f64.to_radians().tan() as f32,
        tan_width: (30.5f64.to_radians().tan() - 29.5f64.to_radians().tan()) as f32,
        flat2: 5f64.to_radians().tan().powi(2) as f32,
        tan22: 22.5f64.to_radians().tan() as f32,
    };
    let aspects: u32 = 0b1000_0111; // NW, N, NE, E
    let palette: [u32; 6] = [0, 0xCCFF66, 0xFFFF00, 0xFF9900, 0xFF0000, 0xFF0000];

    let t_horn = time(|| horn(black_box(&dem), black_box(&res), &mut east, &mut south), 300, 101);
    println!("horn (one elevation tile, 256 px, once per tile): {t_horn:.3} ms");
    for depth in 0..=3u32 {
        let t_sample = time(
            || {
                sample(black_box(&inner), depth, 0, 0, &mut se);
                sample(black_box(&east), depth, 0, 0, &mut sx);
                sample(black_box(&south), depth, 0, 0, &mut ss);
            },
            200,
            101,
        );
        let t_mask = time(|| mask(black_box(&se), &sx, &ss, 2200.0, 15.0, aspects, &p, &mut alphas), 200, 101);
        let t_risk = time(
            || risk(black_box(&se), &sx, &ss, 2200.0, 3, 2, aspects, &palette, 0.78, 0.30, &p, &mut argb),
            200,
            101,
        );
        black_box((&alphas, &argb));
        println!(
            "zoom {} tile: interpolation of 3 grids {t_sample:.3} ms, mask {t_mask:.3} ms, risk colours {t_risk:.3} ms",
            13 + depth
        );
    }
    // Digests of a zoom 15 tile (depth 2, cell 1, 2) for the comparison with Java.
    horn(&dem, &res, &mut east, &mut south);
    sample(&inner, 2, 1, 2, &mut se);
    sample(&east, 2, 1, 2, &mut sx);
    sample(&south, 2, 1, 2, &mut ss);
    mask(&se, &sx, &ss, 2200.0, 15.0, aspects, &p, &mut alphas);
    risk(&se, &sx, &ss, 2200.0, 3, 2, aspects, &palette, 0.78, 0.30, &p, &mut argb);
    println!(
        "digest east {:016x} south {:016x} elev {:016x} mask {:016x} risk {:016x}",
        fnv_f32(&east),
        fnv_f32(&south),
        fnv_f32(&se),
        fnv(alphas.iter().copied()),
        fnv_u32(&argb)
    );
    let shown = alphas.iter().filter(|&&b| b != 0).count();
    println!("zoom 15 tile: {shown} of {} pixels drawn by the mask", S * S);
    println!(
        "parameters minTan {:08x} tanWidth {:08x} flat2 {:08x} tan22.5 {:08x}",
        p.min_tan.to_bits(),
        p.tan_width.to_bits(),
        p.flat2.to_bits(),
        p.tan22.to_bits()
    );
}
