// SPDX-License-Identifier: Apache-2.0
package org.amblight.core;

/**
 * Lamba konumu (duvar görünümü, 0..1) -> ekran kenarı piksellerinin ağırlıklı ortalaması.
 * Tuval 16:9; TV dikdörtgeni sabit.
 */
public final class Mapper {
    public static final float ASPECT = 16f / 9f;
    public static final float TV_L = 0.28f, TV_R = 0.72f, TV_T = 0.26f, TV_B = 0.70f;

    private Mapper() {}

    public static final class Weights {
        public final int[] idx;
        public final float[] w;

        Weights(int[] idx, float[] w) {
            this.idx = idx;
            this.w = w;
        }
    }

    /**
     * Piksel merkezleri, karşıdan bakan izleyiciye göre.
     * Normal sıra: sol alttan yukarı, üst soldan sağa, sağ yukarıdan aşağı, alt sağdan sola.
     * reverse=true tüm yönleri ters çevirir.
     * @return [n][3] -> x, y, kenar (0 sol, 1 üst, 2 sağ, 3 alt)
     */
    public static float[][] pixelPositions(int nl, int nt, int nr, int nb, boolean reverse) {
        float[][] p = new float[nl + nt + nr + nb][];
        int o = 0;
        for (int i = 0; i < nl; i++) {
            float f = frac(i, nl, reverse);
            p[o++] = new float[]{TV_L, TV_B - f * (TV_B - TV_T), 0};
        }
        for (int i = 0; i < nt; i++) {
            float f = frac(i, nt, reverse);
            p[o++] = new float[]{TV_L + f * (TV_R - TV_L), TV_T, 1};
        }
        for (int i = 0; i < nr; i++) {
            float f = frac(i, nr, reverse);
            p[o++] = new float[]{TV_R, TV_T + f * (TV_B - TV_T), 2};
        }
        for (int i = 0; i < nb; i++) {
            float f = frac(i, nb, reverse);
            p[o++] = new float[]{TV_R - f * (TV_R - TV_L), TV_B, 3};
        }
        return p;
    }

    private static float frac(int i, int n, boolean reverse) {
        float f = (i + 0.5f) / n;
        return reverse ? 1f - f : f;
    }

    /** spread 1..10 */
    public static float sigmaFor(int spread) {
        return 0.03f + Math.max(1, Math.min(10, spread)) * 0.03f;
    }

    public static Weights compute(float lx, float ly, float[][] pos, float sigma) {
        int n = pos.length;
        if (n == 0) return new Weights(new int[0], new float[0]);
        float[] raw = new float[n];
        float max = 0;
        float minD = Float.MAX_VALUE;
        int nearest = 0;
        for (int i = 0; i < n; i++) {
            float dx = (pos[i][0] - lx) * ASPECT;
            float dy = pos[i][1] - ly;
            float d = (float) Math.sqrt(dx * dx + dy * dy);
            if (d < minD) {
                minD = d;
                nearest = i;
            }
            raw[i] = d;
        }
        // Mesafeyi en yakın piksele göre ölç: uzaktaki lambalar da en yakın kenarı izlesin.
        for (int i = 0; i < n; i++) {
            float rel = (raw[i] - minD) / sigma;
            raw[i] = (float) Math.exp(-rel * rel);
            if (raw[i] > max) max = raw[i];
        }
        int cnt = 0;
        for (int i = 0; i < n; i++) if (raw[i] >= max * 0.01f) cnt++;
        int[] idx = new int[cnt];
        float[] w = new float[cnt];
        float sum = 0;
        int k = 0;
        for (int i = 0; i < n; i++) {
            if (raw[i] >= max * 0.01f) {
                idx[k] = i;
                w[k] = raw[i];
                sum += raw[i];
                k++;
            }
        }
        if (sum <= 0) return new Weights(new int[]{nearest}, new float[]{1f});
        for (int i = 0; i < cnt; i++) w[i] /= sum;
        return new Weights(idx, w);
    }

    /** @return {r,g,b} 0..255 float */
    public static void mix(int[] colors, Weights wt, float[] out) {
        float r = 0, g = 0, b = 0;
        for (int i = 0; i < wt.idx.length; i++) {
            int j = wt.idx[i];
            if (j >= colors.length) continue;
            int c = colors[j];
            float w = wt.w[i];
            r += ((c >> 16) & 0xff) * w;
            g += ((c >> 8) & 0xff) * w;
            b += (c & 0xff) * w;
        }
        out[0] = r;
        out[1] = g;
        out[2] = b;
    }
}
