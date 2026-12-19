// SPDX-License-Identifier: GPL-3.0-only
// Positions adapted from Peanuts Native's dev.peanuts.touch.Defaults (igawa6/contributors).
package dev.nxnative.android;

final class PadDefaults {
    private PadDefaults() {}
    // The first fifteen Peanuts controls, in BananaNative's existing layout order.
    private static final float[][] PLACES = {
        {0.033f, 0.169f, 0.207f, 0.838f}, {0.033f, 0.287f, 0.069f, 0.786f},
        {0.967f, 0.169f, 0.793f, 0.838f}, {0.967f, 0.287f, 0.931f, 0.786f},
        {0.033f, 0.818f, 0.401f, 0.782f}, {0.967f, 0.818f, 0.599f, 0.782f},
        {0.095f, 0.556f, 0.216f, 0.634f}, {0.245f, 0.800f, 0.216f, 0.431f},
        {0.033f, 0.052f, 0.344f, 0.889f}, {0.962f, 0.556f, 0.885f, 0.634f},
        {0.905f, 0.658f, 0.784f, 0.691f}, {0.905f, 0.455f, 0.784f, 0.577f},
        {0.848f, 0.556f, 0.683f, 0.634f}, {0.755f, 0.800f, 0.784f, 0.431f},
        {0.967f, 0.052f, 0.656f, 0.889f},
    };

    static float clamp(float value, float radius, float span) {
        return radius * 2 >= span ? span / 2 : Math.max(radius, Math.min(span - radius, value));
    }

    static void place(int w, int h, float bandHeight, int n, float[] x, float[] y, float[] r) {
        boolean landscape = w >= h;
        for (int i = 0; i < Math.min(n, PLACES.length); i++) {
            x[i] = clamp(w * PLACES[i][landscape ? 0 : 2], r[i], w);
            y[i] = clamp(landscape ? h - bandHeight + bandHeight * PLACES[i][1] : h * PLACES[i][3], r[i], h);
        }
        // Repel overlapping default control circles in both axes, clamping each
        // pass. Unlike custom layouts, defaults must keep controls separable.
        for (int pass = 0; pass < 12; pass++)
            for (int j = 1; j < n; j++)
                for (int i = 0; i < j; i++) {
                    float dx = x[j] - x[i], dy = y[j] - y[i];
                    float d = (float) Math.hypot(dx, dy), need = r[i] + r[j];
                    if (d >= need || need <= 0) continue;
                    float ux = d > 0.01f ? dx / d : 1f, uy = d > 0.01f ? dy / d : 0f;
                    float gap = (need - d) * 0.52f;
                    x[j] = clamp(x[j] + ux * gap, r[j], w);
                    y[j] = clamp(y[j] + uy * gap, r[j], h);
                    x[i] = clamp(x[i] - ux * gap, r[i], w);
                    y[i] = clamp(y[i] - uy * gap, r[i], h);
                }
    }
}
