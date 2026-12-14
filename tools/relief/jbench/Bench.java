// JVM cost of the same sweep and viewshed as relief/bench (an estimate of the Kotlin fallback, ADR-119).
import java.nio.*;
import java.nio.file.*;
import java.util.*;

public class Bench {
    static int n; static float[] z;

    static double bilinear(double x, double y) {
        if (!(x >= 0.0 && y >= 0.0)) return Double.NEGATIVE_INFINITY;
        int x0 = (int) x, y0 = (int) y;
        if (x0 + 1 >= n || y0 + 1 >= n) return Double.NEGATIVE_INFINITY;
        double tx = x - x0, ty = y - y0;
        int i = y0 * n + x0;
        double a = z[i], b = z[i + 1], c = z[i + n], d = z[i + n + 1];
        double top = a + (b - a) * tx, bot = c + (d - c) * tx;
        return top + (bot - top) * ty;
    }

    static double[] work = new double[0];

    static int sweep(double cell, int x0, int y0, int w, double sx, double sy, double tanE, double lenCells, float[] out) {
        double vx = -sy, vy = sx;
        double ox = x0 + (w - 1) / 2.0, oy = y0 + (w - 1) / 2.0, half = (w - 1) / 2.0;
        double umin = Double.MAX_VALUE, umax = -Double.MAX_VALUE, vmin = Double.MAX_VALUE, vmax = -Double.MAX_VALUE;
        double[][] cs = {{-half, -half}, {half, -half}, {-half, half}, {half, half}};
        for (double[] c : cs) {
            double u = c[0] * sx + c[1] * sy, v = c[0] * vx + c[1] * vy;
            umin = Math.min(umin, u); umax = Math.max(umax, u); vmin = Math.min(vmin, v); vmax = Math.max(vmax, v);
        }
        double uLo = Math.floor(umin) - 1, uHi = Math.ceil(umax + lenCells) + 1, vLo = Math.floor(vmin) - 1, vHi = Math.ceil(vmax) + 1;
        int nu = (int) (uHi - uLo) + 1, nv = (int) (vHi - vLo) + 1;
        if (work.length < nu * nv) work = new double[nu * nv];
        double k = (1.0 - 0.13) / (2.0 * 6371008.8) * cell * cell;
        for (int iu = 0; iu < nu; iu++) {
            double u = uLo + iu; int row = iu * nv;
            for (int iv = 0; iv < nv; iv++) {
                double v = vLo + iv, dx = u * sx + v * vx, dy = u * sy + v * vy;
                work[row + iv] = bilinear(ox + dx, oy + dy) - (dx * dx + dy * dy) * k;
            }
        }
        double step = cell * tanE;
        double[] ceil = new double[nv]; Arrays.fill(ceil, Double.NEGATIVE_INFINITY);
        for (int iu = nu - 1; iu >= 0; iu--) {
            int row = iu * nv;
            for (int iv = 0; iv < nv; iv++) {
                double zz = work[row + iv];
                work[row + iv] = ceil[iv] - zz;
                ceil[iv] = (zz > ceil[iv] ? zz : ceil[iv]) - step;
            }
        }
        for (int j = 0; j < w; j++) for (int i = 0; i < w; i++) {
            double px = i - half, py = j - half;
            double pu = px * sx + py * sy - uLo, pv = px * vx + py * vy - vLo;
            int u0 = (int) pu, v0 = (int) pv; double tu = pu - u0, tv = pv - v0;
            double a = work[u0 * nv + v0], b = work[u0 * nv + v0 + 1], c = work[(u0 + 1) * nv + v0], d = work[(u0 + 1) * nv + v0 + 1];
            double top = a + (b - a) * tv, bot = c + (d - c) * tv;
            out[j * w + i] = (float) (top + (bot - top) * tu);
        }
        return nu * nv;
    }

    static int viewshed(double cell, double ox, double oy, double eye, double target, int r, double nearM, float[] clear) {
        double k = (1.0 - 0.13) / (2.0 * 6371008.8);
        double h0 = bilinear(ox, oy) + eye;
        int samples = 0;
        for (int t = 0; t < 2 * r; t++) {
            double a = -r + t;
            double[][] ds = {{a, -r}, {r, a}, {-a, r}, {-r, -a}};
            for (double[] dd : ds) {
                double len = Math.sqrt(dd[0] * dd[0] + dd[1] * dd[1]), ux = dd[0] / len, uy = dd[1] / len;
                double best = Double.NEGATIVE_INFINITY;
                int near = (int) nearM, first = (int) Math.floor(nearM / cell) + 1, total = near + (r + 1 - first);
                for (int i = 0; i < total; i++) {
                    double d = i < near ? i + 1 : (first + i - near) * cell, zz = bilinear(ox + ux * d / cell, oy + uy * d / cell);
                    if (zz == Double.NEGATIVE_INFINITY) break;
                    double drop = d * d * k, slopeT = (zz + target - drop - h0) / d;
                    clear[samples++ % clear.length] = (float) (slopeT - best);
                    double slope = (zz - drop - h0) / d;
                    if (slope > best) best = slope;
                }
            }
        }
        return samples;
    }

    public static void main(String[] args) throws Exception {
        byte[] bytes = Files.readAllBytes(Paths.get(args[0]));
        n = Integer.parseInt(args[1]); double cell = Double.parseDouble(args[2]);
        z = new float[n * n];
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(z);
        double zmax = -1e30; for (float v : z) zmax = Math.max(zmax, v);
        int w = 256, x0 = n / 2 - 128, y0 = n / 2 - 128;
        float[] out = new float[w * w];
        double[][] cases = {{139.7, 10.9}, {159.5, 18.8}, {188.8, 20.9}, {216.4, 12.9}, {180.0, 5.0}, {180.0, 40.0}};
        for (double[] c : cases) {
            double sx = Math.sin(Math.toRadians(c[0])), sy = -Math.cos(Math.toRadians(c[0])), tanE = Math.tan(Math.toRadians(c[1]));
            double lenCells = Math.min((zmax - 580.0) / tanE, 30000.0) / cell;
            double[] ts = new double[25];
            for (int it = 0; it < ts.length; it++) { long t0 = System.nanoTime(); sweep(cell, x0, y0, w, sx, sy, tanE, lenCells, out); ts[it] = (System.nanoTime() - t0) / 1e6; }
            double[] warm = Arrays.copyOfRange(ts, 10, ts.length); Arrays.sort(warm);
            System.out.printf(Locale.ROOT, "JVM sweep az %.1f el %.1f: first %.1f ms, warm median %.2f ms%n", c[0], c[1], ts[0], warm[warm.length / 2]);
        }
        float[] clear = new float[1 << 20];
        for (double rm : new double[]{2500, 5000, 10000}) {
            for (double nearM : new double[]{0, 100}) {
                int r = (int) (rm / cell); double[] ts = new double[9];
                for (int it = 0; it < ts.length; it++) { long t0 = System.nanoTime(); viewshed(cell, n / 2, n / 2, 1.7, 1.7, r, nearM, clear); ts[it] = (System.nanoTime() - t0) / 1e6; }
                double[] warm = Arrays.copyOfRange(ts, 3, ts.length); Arrays.sort(warm);
                System.out.printf(Locale.ROOT, "JVM viewshed %.1f km (every metre up to %.0f m): first %.1f ms, warm median %.1f ms%n", rm / 1000, nearM, ts[0], warm[warm.length / 2]);
            }
        }
    }
}
