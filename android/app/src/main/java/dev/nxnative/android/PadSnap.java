// SPDX-License-Identifier: GPL-3.0-only
package dev.nxnative.android;

/**
 * The layout editor's Snap (TouchControls): while a control is dragged, each axis of its centre is pulled onto the nearest line within reach (another control's
 * centre, that centre mirrored across the screen, the screen's middle), else onto a grid; a pinch keeps the size in 5 % steps. Pure Java, so PeanutsPadJvmTest checks it.
 */
final class PadSnap {
    private PadSnap() {}

    /** Snaps raw on one axis: the nearest of targets[0..count) within near (guide[0] = that line), else the nearest grid step (guide[0] = NaN); grid 0: no grid */
    static float axis(float raw, float[] targets, int count, float near, float grid, float[] guide) {
        float best = Float.NaN, bd = near;
        for (int i = 0; i < count; i++) {
            float d = Math.abs(raw - targets[i]);
            if (d <= bd) { bd = d; best = targets[i]; }
        }
        guide[0] = best;
        if (!Float.isNaN(best)) return best;
        return grid > 0 ? Math.round(raw / grid) * grid : raw;
    }

    /** The lines a control at index skip lines up with on one axis: the other controls' centres (c), with mirror also each mirrored across size (the left and right
     *  sides line up), and size's middle; out holds 2n + 1; returns how many */
    static int targets(float[] c, int n, int skip, float size, boolean mirror, float[] out) {
        int k = 0;
        out[k++] = size / 2;
        for (int i = 0; i < n; i++) {
            if (i == skip) continue;
            out[k++] = c[i];
            if (mirror) out[k++] = size - c[i];
        }
        return k;
    }

    /** A size in 5 % steps */
    static float scale(float s) { return Math.round(s * 20f) / 20f; }
}
