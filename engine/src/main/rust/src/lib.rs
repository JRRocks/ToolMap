//! The native compute engine of ToolMap (ADR-119, docs/specs/native-engine.md).
//!
//! The modules hold plain Rust, tested by `cargo test`; this file is the JNI door, called by
//! `fr.toolmap.engine.NativeBridge`. Rules of the door:
//! - arrays are copied in and out by pieces (`Get…ArrayRegion` / `Set…ArrayRegion`), never pinned: the garbage
//!   collector is never held back, and no piece of memory of the JVM is touched outside those calls;
//! - sizes are checked before anything is read or written: a refusal leaves the caller's arrays as they were, and
//!   the Kotlin code then does the work itself;
//! - a panic never crosses the door: it becomes [PANICKED].

pub mod blend;
pub mod coverage;
pub mod mask;
pub mod paint;
pub mod relief;
pub mod risk;
pub mod simplify;
pub mod terrain;
pub mod tile_png;
pub mod view;

use jni_sys::{
    jarray, jboolean, jbooleanArray, jbyte, jbyteArray, jclass, jdouble, jdoubleArray, jfloat, jfloatArray, jint,
    jintArray, jsize, JNIEnv, JNI_TRUE,
};
use std::panic::{catch_unwind, AssertUnwindSafe};
use std::ptr;

/// Raised whenever a function of the door changes its arguments or its results: the Kotlin side refuses a library
/// that does not announce the version it was written for (a stale file left by an earlier build).
const ABI_VERSION: jint = 4;

const OK: jint = 0;
/// The arguments are not ones the engine works on; nothing was written.
const REFUSED: jint = -1;
/// A JNI call failed (its exception is pending) before anything was written.
const JNI_FAILED: jint = -2;
/// The engine panicked before anything was written.
const PANICKED: jint = -3;
/// A failure after a part of the result was written: the caller's array is no longer usable.
const BROKEN: jint = -4;

/// Pixels handled per piece: 256 KB per array, a few hundred microseconds of work.
const PIECE: usize = 64 * 1024;

/// The JNI environment of the calling thread, behind the few calls the engine needs.
#[derive(Clone, Copy)]
struct Env(*mut JNIEnv);

macro_rules! jni {
    ($env:expr, $name:ident $(, $arg:expr)*) => {{
        let env: *mut JNIEnv = $env.0;
        // The table of a live JNI environment has every function of its version: a missing one is a broken JVM.
        ((**env).$name.expect(concat!("JNI function ", stringify!($name))))(env $(, $arg)*)
    }};
}

impl Env {
    /// The length of `array`, or `None` for a null reference.
    unsafe fn len(self, array: jarray) -> Option<usize> {
        if array.is_null() {
            return None;
        }
        usize::try_from(jni!(self, GetArrayLength, array)).ok()
    }

    unsafe fn pending(self) -> bool {
        jni!(self, ExceptionCheck) == JNI_TRUE
    }

    unsafe fn get_ints(self, array: jintArray, start: usize, out: &mut [i32]) -> bool {
        jni!(self, GetIntArrayRegion, array, start as jsize, out.len() as jsize, out.as_mut_ptr());
        !self.pending()
    }

    unsafe fn set_ints(self, array: jintArray, start: usize, values: &[i32]) -> bool {
        jni!(self, SetIntArrayRegion, array, start as jsize, values.len() as jsize, values.as_ptr());
        !self.pending()
    }

    unsafe fn get_floats(self, array: jfloatArray, out: &mut [f32]) -> bool {
        jni!(self, GetFloatArrayRegion, array, 0, out.len() as jsize, out.as_mut_ptr());
        !self.pending()
    }

    unsafe fn set_floats(self, array: jfloatArray, values: &[f32]) -> bool {
        jni!(self, SetFloatArrayRegion, array, 0, values.len() as jsize, values.as_ptr());
        !self.pending()
    }

    unsafe fn set_doubles(self, array: jdoubleArray, values: &[f64]) -> bool {
        jni!(self, SetDoubleArrayRegion, array, 0, values.len() as jsize, values.as_ptr());
        !self.pending()
    }

    unsafe fn get_doubles(self, array: jdoubleArray, out: &mut [f64]) -> bool {
        jni!(self, GetDoubleArrayRegion, array, 0, out.len() as jsize, out.as_mut_ptr());
        !self.pending()
    }

    unsafe fn get_bytes(self, array: jbyteArray, start: usize, out: &mut [u8]) -> bool {
        jni!(self, GetByteArrayRegion, array, start as jsize, out.len() as jsize, out.as_mut_ptr() as *mut jbyte);
        !self.pending()
    }

    /// A new `byte[]` holding `values`, or null (an exception is then pending: out of memory).
    unsafe fn new_bytes(self, values: &[u8]) -> jbyteArray {
        let Ok(len) = jsize::try_from(values.len()) else { return ptr::null_mut() };
        let array = jni!(self, NewByteArray, len);
        if array.is_null() {
            return ptr::null_mut();
        }
        jni!(self, SetByteArrayRegion, array, 0, len, values.as_ptr() as *const jbyte);
        if self.pending() {
            ptr::null_mut()
        } else {
            array
        }
    }

    /// A new `int[]` holding `values`, or null (an exception is then pending: out of memory).
    unsafe fn new_ints(self, values: &[i32]) -> jintArray {
        let Ok(len) = jsize::try_from(values.len()) else { return ptr::null_mut() };
        let array = jni!(self, NewIntArray, len);
        if array.is_null() {
            return ptr::null_mut();
        }
        if self.set_ints(array, 0, values) {
            array
        } else {
            ptr::null_mut()
        }
    }

    /// A new `boolean[]` holding `values`, or null (an exception is then pending).
    unsafe fn new_booleans(self, values: &[bool]) -> jbooleanArray {
        let Ok(len) = jsize::try_from(values.len()) else { return ptr::null_mut() };
        let array = jni!(self, NewBooleanArray, len);
        if array.is_null() {
            return ptr::null_mut();
        }
        // A Rust `bool` is one byte, 0 or 1: what a `jboolean` is.
        jni!(self, SetBooleanArrayRegion, array, 0, len, values.as_ptr() as *const jboolean);
        if self.pending() {
            ptr::null_mut()
        } else {
            array
        }
    }
}

/// Runs `work` and gives [PANICKED] if it panics.
fn guarded(work: impl FnOnce() -> jint) -> jint {
    catch_unwind(AssertUnwindSafe(work)).unwrap_or(PANICKED)
}

/// Runs `work` and gives null if it panics.
fn guarded_array(work: impl FnOnce() -> jarray) -> jarray {
    catch_unwind(AssertUnwindSafe(work)).unwrap_or(ptr::null_mut())
}

/// Reads `pixels` piece by piece, lets `work` change each piece, and writes it back. `work` gives false when it could
/// not do its piece (a JNI call of its own failed): nothing more is asked of the JVM then, as its rules demand
/// while an exception is pending.
unsafe fn in_place(env: Env, pixels: jintArray, mut work: impl FnMut(usize, &mut [i32]) -> bool) -> jint {
    let Some(total) = env.len(pixels) else { return REFUSED };
    let mut piece = vec![0i32; total.min(PIECE)];
    let mut start = 0;
    while start < total {
        let n = (total - start).min(PIECE);
        // Before the first piece is written back the caller's array is whole; after it, a failure leaves it broken.
        let failure = if start == 0 { JNI_FAILED } else { BROKEN };
        if !env.get_ints(pixels, start, &mut piece[..n]) || !work(start, &mut piece[..n]) {
            return failure;
        }
        if !env.set_ints(pixels, start, &piece[..n]) {
            return BROKEN;
        }
        start += n;
    }
    OK
}

/// The version of this door (`NativeBridge.ABI_VERSION` on the Kotlin side).
#[no_mangle]
pub extern "system" fn Java_fr_toolmap_engine_NativeBridge_abiVersion(_env: *mut JNIEnv, _class: jclass) -> jint {
    ABI_VERSION
}

/// `Blend.composite`: `above` drawn over `below`, in place in `below`.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_composite(
    env: *mut JNIEnv,
    _class: jclass,
    below: jintArray,
    above: jintArray,
    mode: jint,
    opacity: jfloat,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let Some(mode) = blend::Mode::from_ordinal(mode) else { return REFUSED };
        let (Some(total), Some(above_len)) = (env.len(below), env.len(above)) else { return REFUSED };
        if total != above_len {
            return REFUSED;
        }
        let mut source = vec![0i32; total.min(PIECE)];
        in_place(env, below, |start, piece| {
            let n = piece.len();
            if !env.get_ints(above, start, &mut source[..n]) {
                return false;
            }
            blend::composite_part(piece, &source[..n], mode, opacity, total);
            true
        })
    })
}

/// `Blend.tint`: the hue and saturation of `tint` given to `pixels`, in place.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_tint(
    env: *mut JNIEnv,
    _class: jclass,
    pixels: jintArray,
    tint: jint,
    intensity: jfloat,
) -> jint {
    guarded(|| {
        in_place(Env(env), pixels, |_, piece| {
            blend::tint(piece, tint, intensity);
            true
        })
    })
}

/// `Blend.adjust`: a 4 × 5 colour matrix applied to `pixels`, in place.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_adjust(
    env: *mut JNIEnv,
    _class: jclass,
    pixels: jintArray,
    matrix: jfloatArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        if env.len(matrix) != Some(blend::MATRIX_SIZE) {
            return REFUSED;
        }
        let mut values = [0f32; blend::MATRIX_SIZE];
        if !env.get_floats(matrix, &mut values) {
            return JNI_FAILED;
        }
        in_place(env, pixels, |_, piece| {
            blend::adjust(piece, &values);
            true
        })
    })
}

/// `MaskRaster.alphas(MaskRaster.elevations(…))`: the opacity of each pixel of a tile for an elevation band.
/// `low` and `high` are the bounds in metres, NaN for none. Null when the arguments are refused.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_maskAlphas(
    env: *mut JNIEnv,
    _class: jclass,
    dem: jfloatArray,
    dem_size: jint,
    depth: jint,
    col: jint,
    row: jint,
    size: jint,
    low: jfloat,
    high: jfloat,
) -> jbyteArray {
    guarded_array(|| {
        let env = Env(env);
        let (Ok(dem_size), Ok(size)) = (usize::try_from(dem_size), usize::try_from(size)) else {
            return ptr::null_mut();
        };
        let sides_ok = (1..=mask::MAX_SIDE).contains(&dem_size) && (1..=mask::MAX_SIDE).contains(&size);
        if !sides_ok || !(0..=mask::MAX_DEPTH).contains(&depth) || env.len(dem) != Some(dem_size * dem_size) {
            return ptr::null_mut();
        }
        let mut elevations = vec![0f32; dem_size * dem_size];
        if !env.get_floats(dem, &mut elevations) {
            return ptr::null_mut();
        }
        let bound = |v: jfloat| if v.is_nan() { None } else { Some(v) };
        let heights = mask::elevations(&elevations, dem_size, depth, col, row, size);
        env.new_bytes(&mask::alphas(&heights, size, bound(low), bound(high)))
    })
}

/// `TerrainRaster.tileAlphasReference`: the opacity of each pixel of a map tile for an elevation band, slope bounds and
/// aspects, from the padded elevation tile and its row spans. `low` and `high` are the band in metres, NaN for none;
/// `limits` holds the tangent and width of the lower and upper slope bounds (NaN for none), tan 22.5° and tan² 5°.
/// Null when the arguments are refused.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_terrainAlphas(
    env: *mut JNIEnv,
    _class: jclass,
    padded: jfloatArray,
    dem_size: jint,
    spans: jfloatArray,
    depth: jint,
    col: jint,
    row: jint,
    size: jint,
    low: jfloat,
    high: jfloat,
    limits: jfloatArray,
    aspects: jint,
) -> jbyteArray {
    guarded_array(|| {
        let env = Env(env);
        let (Ok(dem_size), Ok(size)) = (usize::try_from(dem_size), usize::try_from(size)) else {
            return ptr::null_mut();
        };
        let sides_ok = (1..=mask::MAX_SIDE).contains(&dem_size) && (1..=mask::MAX_SIDE).contains(&size);
        if !sides_ok
            || !(0..=mask::MAX_DEPTH).contains(&depth)
            || !(0..=0xFF).contains(&aspects)
            || env.len(padded) != Some((dem_size + 2) * (dem_size + 2))
            || env.len(spans) != Some(dem_size)
            || env.len(limits) != Some(6)
        {
            return ptr::null_mut();
        }
        let mut grid = vec![0f32; (dem_size + 2) * (dem_size + 2)];
        let mut row_spans = vec![0f32; dem_size];
        let mut values = [0f32; 6];
        let read = env.get_floats(padded, &mut grid)
            && env.get_floats(spans, &mut row_spans)
            && env.get_floats(limits, &mut values);
        if !read {
            return ptr::null_mut();
        }
        let bound = |v: jfloat| if v.is_nan() { None } else { Some(v) };
        let l = terrain::Limits {
            low_tan: values[0],
            low_width: values[1],
            high_tan: values[2],
            high_width: values[3],
            aspects: aspects as u32,
            sector_tan: values[4],
            flat_tan2: values[5],
        };
        let out = terrain::tile_alphas(&grid, dem_size, &row_spans, depth, col, row, size, bound(low), bound(high), &l);
        env.new_bytes(&out)
    })
}

/// `RiskRaster.tilePixelsReference`: the colour (ARGB, straight) of each pixel of a map tile of the avalanche risk
/// layer, from the padded elevation tile and its row spans, the zone of each pixel (`zones`, 0 outside every massif)
/// and the table of their bulletins (`altitudes`, 16 `levels` and the `exposed` aspects of each zone), the 6
/// `colors` and 12 `alphas` of the style; `slope` holds the tangent and width of the minimum slope, tan 22.5° and
/// tan² 5°. Null when the arguments are refused.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_riskPixels(
    env: *mut JNIEnv,
    _class: jclass,
    padded: jfloatArray,
    dem_size: jint,
    spans: jfloatArray,
    depth: jint,
    col: jint,
    row: jint,
    size: jint,
    zones: jbyteArray,
    altitudes: jfloatArray,
    levels: jbyteArray,
    exposed: jintArray,
    colors: jintArray,
    alphas: jfloatArray,
    slope: jfloatArray,
) -> jintArray {
    guarded_array(|| {
        let env = Env(env);
        let (Ok(dem_size), Ok(size)) = (usize::try_from(dem_size), usize::try_from(size)) else {
            return ptr::null_mut();
        };
        let sides_ok = (1..=mask::MAX_SIDE).contains(&dem_size) && (1..=mask::MAX_SIDE).contains(&size);
        let Some(zone_count) = env.len(altitudes) else { return ptr::null_mut() };
        if !sides_ok
            || !(0..=mask::MAX_DEPTH).contains(&depth)
            || env.len(padded) != Some((dem_size + 2) * (dem_size + 2))
            || env.len(spans) != Some(dem_size)
            || env.len(zones) != Some(size * size)
            || zone_count > risk::MAX_ZONES
            || env.len(levels) != Some(zone_count * risk::PER_ZONE)
            || env.len(exposed) != Some(zone_count)
            || env.len(colors) != Some(risk::LEVELS)
            || env.len(alphas) != Some(2 * risk::LEVELS)
            || env.len(slope) != Some(4)
        {
            return ptr::null_mut();
        }
        let mut grid = vec![0f32; (dem_size + 2) * (dem_size + 2)];
        let mut row_spans = vec![0f32; dem_size];
        let mut zone_of = vec![0u8; size * size];
        let mut alts = vec![0f32; zone_count];
        let mut lv = vec![0u8; zone_count * risk::PER_ZONE];
        let mut exp = vec![0i32; zone_count];
        let mut col_rgb = [0i32; risk::LEVELS];
        let mut alp = [0f32; 2 * risk::LEVELS];
        let mut values = [0f32; 4];
        let read = env.get_floats(padded, &mut grid)
            && env.get_floats(spans, &mut row_spans)
            && env.get_bytes(zones, 0, &mut zone_of)
            && env.get_floats(altitudes, &mut alts)
            && env.get_bytes(levels, 0, &mut lv)
            && env.get_ints(exposed, 0, &mut exp)
            && env.get_ints(colors, 0, &mut col_rgb)
            && env.get_floats(alphas, &mut alp)
            && env.get_floats(slope, &mut values);
        if !read {
            return ptr::null_mut();
        }
        let table = risk::Table { altitudes: &alts, levels: &lv, exposed: &exp, colors: &col_rgb, alphas: &alp };
        if !table.fits(&zone_of) {
            return ptr::null_mut();
        }
        let l = terrain::Limits {
            low_tan: f32::NAN,
            low_width: f32::NAN,
            high_tan: f32::NAN,
            high_width: f32::NAN,
            aspects: 0,
            sector_tan: values[2],
            flat_tan2: values[3],
        };
        let out = risk::tile_pixels(
            &grid, dem_size, &row_spans, depth, col, row, size, &zone_of, &table, values[0], values[1], &l,
        );
        env.new_ints(&out)
    })
}

/// The opacity of each pixel of `pixels` scaled by its mask value in `alphas`, in place.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_applyAlphas(
    env: *mut JNIEnv,
    _class: jclass,
    pixels: jintArray,
    alphas: jbyteArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let (Some(total), Some(mask_len)) = (env.len(pixels), env.len(alphas)) else { return REFUSED };
        if total != mask_len {
            return REFUSED;
        }
        let mut values = vec![0u8; total.min(PIECE)];
        in_place(env, pixels, |start, piece| {
            let n = piece.len();
            if !env.get_bytes(alphas, start, &mut values[..n]) {
                return false;
            }
            mask::apply(piece, &values[..n]);
            true
        })
    })
}

/// The PNG of `pixels` (`width` × `height` ARGB ints with straight colours). `effort`: 0 fastest, 1 smaller.
/// Null when the arguments are refused or the image cannot be written.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_encodePng(
    env: *mut JNIEnv,
    _class: jclass,
    pixels: jintArray,
    width: jint,
    height: jint,
    effort: jint,
) -> jbyteArray {
    guarded_array(|| {
        let env = Env(env);
        let (Ok(w), Ok(h)) = (u32::try_from(width), u32::try_from(height)) else { return ptr::null_mut() };
        let Some(count) = (w as usize).checked_mul(h as usize) else { return ptr::null_mut() };
        if w == 0 || h == 0 || count > tile_png::MAX_PIXELS || env.len(pixels) != Some(count) {
            return ptr::null_mut();
        }
        let mut argb = vec![0i32; count];
        if !env.get_ints(pixels, 0, &mut argb) {
            return ptr::null_mut();
        }
        let effort = if effort == 1 { tile_png::Effort::Fast } else { tile_png::Effort::Fastest };
        match tile_png::encode(&argb, w, h, effort) {
            Ok(bytes) => env.new_bytes(&bytes),
            Err(_) => ptr::null_mut(),
        }
    })
}

/// `PathSimplifier.keptIndices`: Douglas-Peucker on flat coordinates. Null when the arguments are refused.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_keptIndices(
    env: *mut JNIEnv,
    _class: jclass,
    xs: jdoubleArray,
    ys: jdoubleArray,
    tolerance: jdouble,
) -> jbooleanArray {
    guarded_array(|| {
        let env = Env(env);
        let (Some(n), Some(m)) = (env.len(xs), env.len(ys)) else { return ptr::null_mut() };
        if n != m {
            return ptr::null_mut();
        }
        let mut px = vec![0f64; n];
        let mut py = vec![0f64; n];
        if !env.get_doubles(xs, &mut px) || !env.get_doubles(ys, &mut py) {
            return ptr::null_mut();
        }
        env.new_booleans(&simplify::kept_indices(&px, &py, tolerance))
    })
}

/// The largest turned grid of `reliefShadow`: a tile at zoom 13 with 30 km of relief towards the sun is about
/// 2 700 × 400 cells.
const MAX_SHADOW_CELLS: usize = 8 * 1024 * 1024;

/// `ShadowSweep.sweepReference`: the shadow sweep on a turned grid, back to the tile's pixels, and the incidence of
/// the sun on their slopes, written in `depth_out` and `cos_out`.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_reliefShadow(
    env: *mut JNIEnv,
    _class: jclass,
    grid: jfloatArray,
    rows: jint,
    cols: jint,
    u_lo: jint,
    v_lo: jint,
    curvature: jdouble,
    rise: jdouble,
    ux: jdouble,
    uy: jdouble,
    dem: jfloatArray,
    size: jint,
    cell: jdouble,
    sun_x: jdouble,
    sun_y: jdouble,
    sun_z: jdouble,
    depth_out: jfloatArray,
    cos_out: jfloatArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let (Ok(rows), Ok(cols), Ok(size)) = (usize::try_from(rows), usize::try_from(cols), usize::try_from(size)) else {
            return REFUSED;
        };
        let shape = relief::SweepShape { rows, cols, u_lo, v_lo, size };
        let cells = rows.checked_mul(cols).unwrap_or(usize::MAX);
        if cells > MAX_SHADOW_CELLS
            || !(1..=mask::MAX_SIDE).contains(&size)
            || !shape.holds_tile(ux, uy)
            || env.len(grid) != Some(cells)
            || env.len(dem) != Some((size + 2) * (size + 2))
            || env.len(depth_out) != Some(size * size)
            || env.len(cos_out) != Some(size * size)
        {
            return REFUSED;
        }
        let mut g = vec![0f32; cells];
        let mut d = vec![0f32; (size + 2) * (size + 2)];
        if !env.get_floats(grid, &mut g) || !env.get_floats(dem, &mut d) {
            return JNI_FAILED;
        }
        let mut depths = vec![0f32; size * size];
        let mut cosines = vec![0f32; size * size];
        relief::sweep(&g, &shape, curvature, rise, ux, uy, &d, cell, sun_x, sun_y, sun_z, &mut depths, &mut cosines);
        if !env.set_floats(depth_out, &depths) {
            return JNI_FAILED;
        }
        if !env.set_floats(cos_out, &cosines) {
            return BROKEN;
        }
        OK
    })
}

/// `ShadowSweep.shadeReference`: the colours of a map tile cut from a shadow field, written in `out`.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_reliefShade(
    env: *mut JNIEnv,
    _class: jclass,
    depths: jfloatArray,
    cosines: jfloatArray,
    size: jint,
    levels: jint,
    col: jint,
    row: jint,
    out_size: jint,
    out: jintArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let (Ok(size), Ok(out_size)) = (usize::try_from(size), usize::try_from(out_size)) else { return REFUSED };
        if !(1..=mask::MAX_SIDE).contains(&size)
            || !(1..=mask::MAX_SIDE).contains(&out_size)
            || !(0..=mask::MAX_DEPTH).contains(&levels)
            || env.len(depths) != Some(size * size)
            || env.len(cosines) != Some(size * size)
            || env.len(out) != Some(out_size * out_size)
        {
            return REFUSED;
        }
        let mut d = vec![0f32; size * size];
        let mut c = vec![0f32; size * size];
        if !env.get_floats(depths, &mut d) || !env.get_floats(cosines, &mut c) {
            return JNI_FAILED;
        }
        let mut pixels = vec![0i32; out_size * out_size];
        relief::shade(&d, &c, size, levels as u32, col, row, out_size, &mut pixels);
        if !env.set_ints(out, 0, &pixels) {
            return BROKEN;
        }
        OK
    })
}

/// The most samples of `viewshedRays`: 1 800 rays × 1 000 samples is a radius of 60 km.
const MAX_VIEW_CELLS: usize = 8 * 1024 * 1024;

/// `Viewshed.raysReference`: the running maximum of the obstacle slopes along each ray, written in `out`.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_viewshedRays(
    env: *mut JNIEnv,
    _class: jclass,
    elevations: jfloatArray,
    rays: jint,
    samples: jint,
    distances: jdoubleArray,
    drops: jdoubleArray,
    eye: jdouble,
    out: jfloatArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let (Ok(rays), Ok(samples)) = (usize::try_from(rays), usize::try_from(samples)) else { return REFUSED };
        let cells = rays.checked_mul(samples).unwrap_or(usize::MAX);
        if cells == 0
            || cells > MAX_VIEW_CELLS
            || env.len(elevations) != Some(cells)
            || env.len(out) != Some(cells)
            || env.len(distances) != Some(samples)
            || env.len(drops) != Some(samples)
        {
            return REFUSED;
        }
        let mut e = vec![0f32; cells];
        let mut d = vec![0f64; samples];
        let mut c = vec![0f64; samples];
        if !env.get_floats(elevations, &mut e) || !env.get_doubles(distances, &mut d) || !env.get_doubles(drops, &mut c) {
            return JNI_FAILED;
        }
        let mut result = vec![0f32; cells];
        view::rays(&e, rays, samples, &d, &c, eye, &mut result);
        if !env.set_floats(out, &result) {
            return BROKEN;
        }
        OK
    })
}

/// `Viewshed.clearancesReference`: the clearance of a target on each pixel of a grid, written in `out`.
///
/// # Safety
/// Called by the JVM with its own environment and array references.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_viewshedClearances(
    env: *mut JNIEnv,
    _class: jclass,
    grounds: jfloatArray,
    size: jint,
    east0: jdouble,
    north0: jdouble,
    pixel_m: jdouble,
    half: jint,
    distances: jdoubleArray,
    running_max: jfloatArray,
    eye: jdouble,
    target: jdouble,
    drop_coefficient: jdouble,
    radius: jdouble,
    out: jdoubleArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let Ok(size) = usize::try_from(size) else { return REFUSED };
        let (Some(samples), Some(cells)) = (env.len(distances), env.len(running_max)) else { return REFUSED };
        if !(1..=mask::MAX_SIDE).contains(&size)
            || !(1..=1_000_000).contains(&half)
            || samples == 0
            || cells != samples * 8 * half as usize
            || env.len(grounds) != Some(size * size)
            || env.len(out) != Some(size * size)
        {
            return REFUSED;
        }
        let mut g = vec![0f32; size * size];
        let mut d = vec![0f64; samples];
        let mut r = vec![0f32; cells];
        if !env.get_floats(grounds, &mut g) || !env.get_doubles(distances, &mut d) || !env.get_floats(running_max, &mut r) {
            return JNI_FAILED;
        }
        let mut result = vec![0f64; size * size];
        view::clearances(&g, size, east0, north0, pixel_m, half, &d, &r, eye, target, drop_coefficient, radius, &mut result);
        if !env.set_doubles(out, &result) {
            return BROKEN;
        }
        OK
    })
}

/// `CoverageBudget.budgetReference` (P41.12.4): the levels of one site over a grid, kept in `best` when higher.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_coverageBudget(
    env: *mut JNIEnv,
    _class: jclass,
    grounds: jfloatArray,
    angles: jdoubleArray,
    obstacles: jdoubleArray,
    size: jint,
    east0: jdouble,
    north0: jdouble,
    pixel_m: jdouble,
    antenna_alt: jdouble,
    values: jdoubleArray,
    layers: jintArray,
    azimuth_starts: jintArray,
    azimuths: jdoubleArray,
    log10: jdoubleArray,
    atan: jdoubleArray,
    best: jdoubleArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let Ok(size) = usize::try_from(size) else { return REFUSED };
        let n = size * size;
        let (Some(v_len), Some(l_len), Some(s_len), Some(a_len), Some(log_len), Some(atan_len), Some(b_len)) = (
            env.len(values),
            env.len(layers),
            env.len(azimuth_starts),
            env.len(azimuths),
            env.len(log10),
            env.len(atan),
            env.len(best),
        ) else {
            return REFUSED;
        };
        let count = l_len / coverage::LAYERS;
        if !(1..=mask::MAX_SIDE).contains(&size)
            || env.len(grounds) != Some(n)
            || env.len(angles) != Some(n)
            || env.len(obstacles) != Some(n)
            || l_len % coverage::LAYERS != 0
            || v_len != count * coverage::STRIDE
            || s_len != count + 1
            || log_len != 4097
            || atan_len != 4097
            || b_len == 0
            || b_len % n != 0
            || !antenna_alt.is_finite()
        {
            return REFUSED;
        }
        let mut g = vec![0f32; n];
        let mut an = vec![0f64; n];
        let mut ob = vec![0f64; n];
        let mut v = vec![0f64; v_len];
        let mut l = vec![0i32; l_len];
        let mut s = vec![0i32; s_len];
        let mut a = vec![0f64; a_len];
        let mut lg = vec![0f64; log_len];
        let mut at = vec![0f64; atan_len];
        let mut b = vec![0f64; b_len];
        if !env.get_floats(grounds, &mut g)
            || !env.get_doubles(angles, &mut an)
            || !env.get_doubles(obstacles, &mut ob)
            || !env.get_doubles(values, &mut v)
            || !env.get_ints(layers, 0, &mut l)
            || !env.get_ints(azimuth_starts, 0, &mut s)
            || !env.get_doubles(azimuths, &mut a)
            || !env.get_doubles(log10, &mut lg)
            || !env.get_doubles(atan, &mut at)
            || !env.get_doubles(best, &mut b)
        {
            return JNI_FAILED;
        }
        let layer_count = (b_len / n) as i32;
        let starts_ok = s.first() == Some(&0)
            && s.last().map(|&e| e as usize) == Some(a_len)
            && s.windows(2).all(|w| w[0] <= w[1]);
        if !starts_ok || l.iter().any(|&x| x < -1 || x >= layer_count) {
            return REFUSED;
        }
        let site = coverage::Site {
            antenna_alt,
            values: &v,
            layers: &l,
            azimuth_starts: &s,
            azimuths: &a,
            log10: &lg,
            atan: &at,
        };
        coverage::budget(&g, &an, &ob, size, east0, north0, pixel_m, &site, &mut b);
        if !env.set_doubles(best, &b) {
            return BROKEN;
        }
        OK
    })
}

/// `NetworkPaint.paintReference` (P41.12.5): the pixels of a tile of the mobile network, written in `out`.
#[no_mangle]
#[allow(clippy::too_many_arguments)]
pub unsafe extern "system" fn Java_fr_toolmap_engine_NativeBridge_networkPaint(
    env: *mut JNIEnv,
    _class: jclass,
    levels: jbyteArray,
    classes: jbyteArray,
    width: jint,
    height: jint,
    params: jintArray,
    palette: jintArray,
    out: jintArray,
) -> jint {
    guarded(|| {
        let env = Env(env);
        let (Ok(width), Ok(height)) = (usize::try_from(width), usize::try_from(height)) else { return REFUSED };
        let n = width * height;
        let (Some(l_len), Some(c_len)) = (env.len(levels), env.len(classes)) else { return REFUSED };
        if !(1..=mask::MAX_SIDE).contains(&width)
            || !(1..=mask::MAX_SIDE).contains(&height)
            || (l_len != 0 && l_len != n)
            || (c_len != 0 && c_len != n)
            || env.len(params) != Some(paint::PARAMS)
            || env.len(palette) != Some(paint::COLORS)
            || env.len(out) != Some(paint::SIZE * paint::SIZE)
        {
            return REFUSED;
        }
        let mut l = vec![0u8; l_len];
        let mut c = vec![0u8; c_len];
        let mut p = [0i32; paint::PARAMS];
        let mut colors = [0i32; paint::COLORS];
        if !env.get_bytes(levels, 0, &mut l)
            || !env.get_bytes(classes, 0, &mut c)
            || !env.get_ints(params, 0, &mut p)
            || !env.get_ints(palette, 0, &mut colors)
        {
            return JNI_FAILED;
        }
        // A step that reads past the window, or a pixel offset out of it, is refused: the Kotlin code clamps the same
        // cells, but a caller that sends them is wrong.
        let span = |start: i32, step: i32, size: usize| {
            let last = start as i64 + step as i64 * (paint::SIZE as i64 - 1);
            start >= 0 && step > 0 && (last >> 16) < size as i64 + 1
        };
        if !span(p[0], p[2], width) || !span(p[1], p[2], height) || p[3] < 0 {
            return REFUSED;
        }
        let classes: Vec<i8> = c.iter().map(|&b| b as i8).collect();
        let mut pixels = vec![0i32; paint::SIZE * paint::SIZE];
        paint::paint(&l, &classes, width, height, &p, &colors, &mut pixels);
        if !env.set_ints(out, 0, &pixels) {
            return JNI_FAILED;
        }
        OK
    })
}

