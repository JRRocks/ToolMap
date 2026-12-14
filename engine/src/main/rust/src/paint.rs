//! The drawing of a tile of the mobile network: the port of `fr.toolmap.core.network.NetworkPaint.paintReference`
//! (P41.12.5; docs/specs/calques-donnees.md § 4.4 and § 4.7).
//!
//! Integer arithmetic only (16.16 fixed point, bilinear weights in `i64`), in the same order as the Kotlin code: the
//! pixels are the same to the bit.

pub const SIZE: usize = 256;
pub const PARAMS: usize = 7;
pub const COLORS: usize = 5;
pub const NO_LEVEL: u8 = 1;
pub const NO_CLASS: i8 = 4;
const HATCH_PERIOD: i32 = 14;
const HATCH_BAND: i32 = 4;
const ONE: i32 = 65_536;

fn clamp(c: i32, size: usize) -> usize {
    if c < 0 {
        0
    } else if c as usize >= size {
        size - 1
    } else {
        c as usize
    }
}

fn level(levels: &[u8], at: usize, own: u8) -> i64 {
    let l = levels[at];
    (if l == NO_LEVEL { own } else { l }) as i64
}

/// `NetworkPaint.paintReference`: `levels` and `classes` empty or `width` × `height`; returns whether a pixel is drawn.
pub fn paint(
    levels: &[u8],
    classes: &[i8],
    width: usize,
    height: usize,
    params: &[i32; PARAMS],
    palette: &[i32; COLORS],
    out: &mut [i32],
) -> bool {
    let [u0, v0, step, phase, good, fair, weak] = *params;
    let good = (good as i64) << 32;
    let fair = (fair as i64) << 32;
    let weak = (weak as i64) << 32;
    let one = ONE as i64;
    let mut any = false;
    for j in 0..SIZE {
        let v = v0 + j as i32 * step;
        let cy = clamp(v >> 16, height);
        let cy1 = clamp((v >> 16) + 1, height);
        let fy = (v & 0xFFFF) as i64;
        let ny = clamp((v + ONE / 2) >> 16, height);
        for i in 0..SIZE {
            let u = u0 + i as i32 * step;
            let nx = clamp((u + ONE / 2) >> 16, width);
            let nearest = ny * width + nx;
            let mut cls = if classes.is_empty() { NO_CLASS as i32 } else { classes[nearest] as i32 };
            if cls == NO_CLASS as i32 {
                let own = if levels.is_empty() { NO_LEVEL } else { levels[nearest] };
                if own == NO_LEVEL {
                    out[j * SIZE + i] = 0;
                    continue;
                }
                let cx = clamp(u >> 16, width);
                let cx1 = clamp((u >> 16) + 1, width);
                let fx = (u & 0xFFFF) as i64;
                let a = level(levels, cy * width + cx, own);
                let b = level(levels, cy * width + cx1, own);
                let c = level(levels, cy1 * width + cx, own);
                let d = level(levels, cy1 * width + cx1, own);
                let top = a * (one - fx) + b * fx;
                let bottom = c * (one - fx) + d * fx;
                let value = top * (one - fy) + bottom * fy;
                cls = if value >= good {
                    3
                } else if value >= fair {
                    2
                } else if value >= weak {
                    1
                } else {
                    0
                };
            }
            out[j * SIZE + i] = if cls == 0 && (phase + i as i32 + j as i32) % HATCH_PERIOD < HATCH_BAND {
                palette[COLORS - 1]
            } else {
                palette[(cls & 3) as usize]
            };
            any = true;
        }
    }
    any
}

#[cfg(test)]
mod tests {
    use super::*;

    const PALETTE: [i32; COLORS] = [1, 2, 3, 4, 5];

    #[test]
    fn one_level_gives_one_class_and_hatches_where_there_is_none() {
        let mut out = vec![0; SIZE * SIZE];
        // A 4 × 4 window, one cell of margin: steady 60 (« bon » threshold) on the left, 0 on the right.
        let levels: Vec<u8> = (0..16).map(|k| if k % 4 < 2 { 60 } else { 0 }).collect();
        let params = [0, 0, 768, 0, 60, 50, 40];
        assert!(paint(&levels, &[], 4, 4, &params, &PALETTE, &mut out));
        assert_eq!(out[0], 4);
        let right = out[SIZE * 10 + 255];
        assert!(right == 1 || right == 5, "{right}");
    }

    #[test]
    fn a_class_of_the_map_wins_and_no_data_stays_clear() {
        let mut out = vec![7; SIZE * SIZE];
        let levels = vec![NO_LEVEL; 16];
        let mut classes = vec![NO_CLASS; 16];
        classes[0] = 2;
        let params = [0, 0, 768, 0, 60, 50, 40];
        assert!(paint(&levels, &classes, 4, 4, &params, &PALETTE, &mut out));
        assert_eq!(out[0], 3);
        assert_eq!(out[SIZE * 255 + 255], 0);
    }
}
