// P41.1 design prototype (not app code, docs/specs/slope-zone-maps.md): the per-tile work of a layer drawn by slope,
// aspect and elevation, and of the avalanche-risk layer, on the JVM, as the Kotlin reference of :core would do it.
// Same operations, in the same order, as ../bench-rust/src/main.rs: the two print the same digests (bit parity).
//
//   python3 tools/p41-pente/slope_proto.py bench-data <dir>
//   java tools/p41-pente/bench-java/SlopeBench.java <dir>
//
// Input: <dir>/dem-13-4252-2915.f32 (258 x 258 float32, the elevation tile with a one-pixel apron taken from its
// neighbours) and <dir>/res-13-4252-2915.f64 (ground size of a pixel on each of its 256 rows, metres).

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class SlopeBench {
    static final int S = 256;
    static final int A = S + 2;
    static final float TAN_22_5 = (float) Math.tan(Math.toRadians(22.5));

    /** Horn's gradient of each pixel of the tile from its 258 x 258 window: dz/d east and dz/d south, m/m. */
    static void horn(float[] dem, double[] res, float[] east, float[] south) {
        for (int j = 0; j < S; j++) {
            float eightRes = (float) (8.0 * res[j]);
            int up = j * A, mid = (j + 1) * A, down = (j + 2) * A;
            for (int i = 0; i < S; i++) {
                float a = dem[up + i], b = dem[up + i + 1], c = dem[up + i + 2];
                float d = dem[mid + i], f = dem[mid + i + 2];
                float g = dem[down + i], h = dem[down + i + 1], k = dem[down + i + 2];
                east[j * S + i] = ((c + 2f * f + k) - (a + 2f * d + g)) / eightRes;
                south[j * S + i] = ((g + 2f * h + k) - (a + 2f * b + c)) / eightRes;
            }
        }
    }

    /** One grid (elevations or a gradient component) interpolated like MaskRaster.elevations. */
    static void sample(float[] grid, int depth, int col, int row, float[] out) {
        double side = 1 << depth;
        int last = S - 1;
        double[] xs = new double[S];
        for (int i = 0; i < S; i++) xs[i] = (col + (i + 0.5) / S) / side * S - 0.5;
        for (int j = 0; j < S; j++) {
            double py = (row + (j + 0.5) / S) / side * S - 0.5;
            int y0 = (int) Math.floor(py);
            float ty = (float) (py - y0);
            int r0 = Math.min(Math.max(y0, 0), last) * S;
            int r1 = Math.min(Math.max(y0 + 1, 0), last) * S;
            for (int i = 0; i < S; i++) {
                double px = xs[i];
                int x0 = (int) Math.floor(px);
                float tx = (float) (px - x0);
                int c0 = Math.min(Math.max(x0, 0), last);
                int c1 = Math.min(Math.max(x0 + 1, 0), last);
                float top = grid[r0 + c0] + (grid[r0 + c1] - grid[r0 + c0]) * tx;
                float bottom = grid[r1 + c0] + (grid[r1 + c1] - grid[r1 + c0]) * tx;
                out[j * S + i] = top + (bottom - top) * ty;
            }
        }
    }

    /** Sector 0..7 (N, NE, E, SE, S, SW, W, NW) the slope faces, -1 when flatter than [flat2] (a squared tangent). */
    static int sector(float e, float s, float flat2) {
        if (e * e + s * s < flat2) return -1;
        float de = -e, dn = s;
        float ae = Math.abs(de), an = Math.abs(dn);
        if (ae <= TAN_22_5 * an) return dn > 0f ? 0 : 4;
        if (an <= TAN_22_5 * ae) return de > 0f ? 2 : 6;
        if (de > 0f) return dn > 0f ? 1 : 3;
        return dn > 0f ? 7 : 5;
    }

    static float ramp(float x, float edge, float width) {
        float v = (x - edge) / width + 0.5f;
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    /** Opacity of a layer drawn above [low] m, on slopes of [minTan] and steeper, facing the sectors of [aspects]. */
    static void mask(float[] elev, float[] east, float[] south, float low, float elevStep, float minTan,
            float tanWidth, int aspects, float flat2, byte[] out) {
        for (int p = 0; p < S * S; p++) {
            float e = east[p], s = south[p];
            float t = (float) Math.sqrt(e * e + s * s);
            float a = Math.min(ramp(elev[p], low, elevStep), ramp(t, minTan, tanWidth));
            int sec = sector(e, s, flat2);
            if (sec < 0 || ((aspects >> sec) & 1) == 0) a = 0f;
            out[p] = (byte) (int) (a * 255f + 0.5f);
        }
    }

    /** ARGB of the risk layer: slopes of [minTan] and steeper, the colour of the level of their zone. */
    static void risk(float[] elev, float[] east, float[] south, float altitude, int above, int below, int exposed,
            int[] palette, float minTan, float tanWidth, float flat2, float exposedAlpha, float otherAlpha, int[] out) {
        for (int p = 0; p < S * S; p++) {
            float e = east[p], s = south[p];
            float t = (float) Math.sqrt(e * e + s * s);
            int level = elev[p] >= altitude ? above : below;
            int sec = sector(e, s, flat2);
            boolean strong = sec >= 0 && ((exposed >> sec) & 1) != 0;
            float a = ramp(t, minTan, tanWidth) * (strong ? exposedAlpha : otherAlpha);
            int alpha = (int) (a * 255f + 0.5f);
            out[p] = (alpha << 24) | (palette[level] & 0x00FFFFFF);
        }
    }

    /** Sutherland-Hodgman clip of a ring (x, y pairs) to the tile; even-odd fill copes with the border edges. */
    static double[] clip(double[] ring) {
        double[] pts = ring;
        for (int side = 0; side < 4 && pts.length >= 6; side++) {
            double[] out = new double[pts.length * 2 + 4];
            int n = 0, count = pts.length / 2;
            for (int i = 0; i < count; i++) {
                int p = (i + count - 1) % count;
                double ax = pts[2 * p], ay = pts[2 * p + 1], bx = pts[2 * i], by = pts[2 * i + 1];
                boolean ina = inside(side, ax, ay), inb = inside(side, bx, by);
                if (inb) {
                    if (!ina) { double[] c = cross(side, ax, ay, bx, by); out[n++] = c[0]; out[n++] = c[1]; }
                    out[n++] = bx; out[n++] = by;
                } else if (ina) {
                    double[] c = cross(side, ax, ay, bx, by); out[n++] = c[0]; out[n++] = c[1];
                }
            }
            pts = Arrays.copyOf(out, n);
        }
        return pts;
    }

    static boolean inside(int side, double x, double y) {
        switch (side) {
            case 0: return x >= 0;
            case 1: return x <= S;
            case 2: return y >= 0;
            default: return y <= S;
        }
    }

    static double[] cross(int side, double ax, double ay, double bx, double by) {
        if (side < 2) {
            double x = side == 0 ? 0 : S;
            return new double[] {x, ay + (by - ay) * (x - ax) / (bx - ax)};
        }
        double y = side == 2 ? 0 : S;
        return new double[] {ax + (bx - ax) * (y - ay) / (by - ay), y};
    }

    /** Opacity of the zone: even-odd fill, four sub-rows per row, exact horizontal coverage. */
    static void zoneMask(double[][] rings, byte[] out) {
        float[] cov = new float[S + 1];
        int edges = 0;
        for (double[] r : rings) edges += r.length / 2;
        double[] xs = new double[edges];
        for (int j = 0; j < S; j++) {
            Arrays.fill(cov, 0f);
            for (int k = 0; k < 4; k++) {
                double y = j + (k + 0.5) / 4;
                int n = 0;
                for (double[] r : rings) {
                    int count = r.length / 2;
                    for (int i = 0; i < count; i++) {
                        int p = (i + count - 1) % count;
                        double ay = r[2 * p + 1], by = r[2 * i + 1];
                        if ((ay <= y) != (by <= y)) {
                            double ax = r[2 * p], bx = r[2 * i];
                            xs[n++] = ax + (y - ay) / (by - ay) * (bx - ax);
                        }
                    }
                }
                Arrays.sort(xs, 0, n);
                for (int m = 0; m + 1 < n; m += 2) span(cov, xs[m], xs[m + 1]);
            }
            for (int i = 0; i < S; i++) out[j * S + i] = (byte) (int) (Math.min(cov[i], 1f) * 255f + 0.5f);
        }
    }

    static void span(float[] cov, double a, double b) {
        a = Math.max(a, 0); b = Math.min(b, S);
        if (b <= a) return;
        int ia = (int) a, ib = (int) b;
        if (ia == ib) { cov[ia] += (float) ((b - a) * 0.25); return; }
        cov[ia] += (float) ((ia + 1 - a) * 0.25);
        for (int i = ia + 1; i < ib; i++) cov[i] += 0.25f;
        cov[ib] += (float) ((b - ib) * 0.25);
    }

    static long fnv(byte[] bytes) {
        long h = 0xcbf29ce484222325L;
        for (byte b : bytes) { h ^= (b & 0xFF); h *= 0x100000001b3L; }
        return h;
    }

    static long fnv(float[] values) {
        ByteBuffer bb = ByteBuffer.allocate(values.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (float v : values) bb.putFloat(v);
        return fnv(bb.array());
    }

    static long fnv(int[] values) {
        ByteBuffer bb = ByteBuffer.allocate(values.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int v : values) bb.putInt(v);
        return fnv(bb.array());
    }

    interface Work { void run(); }

    /** Median of [runs] timings in milliseconds, after [warm] runs. */
    static double time(Work w, int warm, int runs) {
        for (int i = 0; i < warm; i++) w.run();
        double[] t = new double[runs];
        for (int i = 0; i < runs; i++) {
            long s = System.nanoTime();
            w.run();
            t[i] = (System.nanoTime() - s) / 1e6;
        }
        Arrays.sort(t);
        return t[runs / 2];
    }

    public static void main(String[] args) throws IOException {
        Path dir = Path.of(args[0]);
        ByteBuffer demBytes = ByteBuffer.wrap(Files.readAllBytes(dir.resolve("dem-13-4252-2915.f32")))
                .order(ByteOrder.LITTLE_ENDIAN);
        float[] dem = new float[A * A];
        for (int i = 0; i < dem.length; i++) dem[i] = demBytes.getFloat();
        ByteBuffer resBytes = ByteBuffer.wrap(Files.readAllBytes(dir.resolve("res-13-4252-2915.f64")))
                .order(ByteOrder.LITTLE_ENDIAN);
        double[] res = new double[S];
        for (int i = 0; i < S; i++) res[i] = resBytes.getDouble();
        float[] inner = new float[S * S];
        for (int j = 0; j < S; j++) System.arraycopy(dem, (j + 1) * A + 1, inner, j * S, S);

        float[] east = new float[S * S], south = new float[S * S];
        float[] se = new float[S * S], sx = new float[S * S], ss = new float[S * S];
        byte[] alphas = new byte[S * S];
        int[] argb = new int[S * S];
        // Parameters the Kotlin side would compute once per layer (no trigonometry in the loops).
        float minTan = (float) Math.tan(Math.toRadians(30));
        float tanWidth = (float) (Math.tan(Math.toRadians(30.5)) - Math.tan(Math.toRadians(29.5)));
        float flat2 = (float) Math.pow(Math.tan(Math.toRadians(5)), 2);
        int aspects = 0b10000111; // NW, N, NE, E
        int[] palette = {0, 0xCCFF66, 0xFFFF00, 0xFF9900, 0xFF0000, 0xFF0000};

        double tHorn = time(() -> horn(dem, res, east, south), 300, 101);
        System.out.printf("horn (one elevation tile, 256 px, once per tile): %.3f ms%n", tHorn);
        for (int depth = 0; depth <= 3; depth++) {
            final int d = depth;
            double tSample = time(() -> {
                sample(inner, d, 0, 0, se);
                sample(east, d, 0, 0, sx);
                sample(south, d, 0, 0, ss);
            }, 200, 101);
            double tMask = time(() -> mask(se, sx, ss, 2200f, 15f, minTan, tanWidth, aspects, flat2, alphas), 200, 101);
            double tRisk = time(() -> risk(se, sx, ss, 2200f, 3, 2, aspects, palette, minTan, tanWidth, flat2,
                    0.78f, 0.30f, argb), 200, 101);
            System.out.printf("zoom %d tile: interpolation of 3 grids %.3f ms, mask %.3f ms, risk colours %.3f ms%n",
                    13 + depth, tSample, tMask, tRisk);
        }
        // Digests of a zoom 15 tile (depth 2, cell 1, 2) for the comparison with Rust.
        horn(dem, res, east, south);
        sample(inner, 2, 1, 2, se);
        sample(east, 2, 1, 2, sx);
        sample(south, 2, 1, 2, ss);
        mask(se, sx, ss, 2200f, 15f, minTan, tanWidth, aspects, flat2, alphas);
        risk(se, sx, ss, 2200f, 3, 2, aspects, palette, minTan, tanWidth, flat2, 0.78f, 0.30f, argb);
        System.out.printf("digest east %016x south %016x elev %016x mask %016x risk %016x%n",
                fnv(east), fnv(south), fnv(se), fnv(alphas), fnv(argb));
        // Zone mask of N2: the outline of France, cut once to its zoom 8 cell, then to the tile at each draw.
        Path zoneFile = dir.resolve("zone-14-FRA.f64");
        if (Files.exists(zoneFile)) {
            ByteBuffer zb = ByteBuffer.wrap(Files.readAllBytes(zoneFile)).order(ByteOrder.LITTLE_ENDIAN);
            int ringCount = (int) zb.getDouble();
            double[][] cell = new double[ringCount][];
            int points = 0;
            for (int r = 0; r < ringCount; r++) {
                int n = (int) zb.getDouble();
                cell[r] = new double[2 * n];
                for (int i = 0; i < 2 * n; i++) cell[r][i] = zb.getDouble();
                points += n;
            }
            double[][] tile = new double[ringCount][];
            byte[] zoneAlphas = new byte[S * S];
            double tClip = time(() -> { for (int r = 0; r < ringCount; r++) tile[r] = clip(cell[r]); }, 2000, 1001);
            double tFill = time(() -> zoneMask(tile, zoneAlphas), 500, 501);
            int full = 0, part = 0;
            for (byte b : zoneAlphas) { if ((b & 0xFF) == 255) full++; else if (b != 0) part++; }
            int kept = 0;
            for (double[] r : tile) kept += r.length / 2;
            System.out.printf("zone (France, tile 14 on the border): clip %d points of the zoom 8 cell to %d: %.4f ms;"
                    + " fill %.3f ms; %d pixels inside, %d on the edge%n", points, kept, tClip, tFill, full, part);
        }
        int shown = 0;
        for (byte b : alphas) if (b != 0) shown++;
        System.out.printf("zoom 15 tile: %d of %d pixels drawn by the mask%n", shown, S * S);
        System.out.printf("parameters minTan %08x tanWidth %08x flat2 %08x tan22.5 %08x%n",
                Float.floatToIntBits(minTan), Float.floatToIntBits(tanWidth), Float.floatToIntBits(flat2),
                Float.floatToIntBits(TAN_22_5));
    }
}
