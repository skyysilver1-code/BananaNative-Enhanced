// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Peanuts Native's StickFloat (igawa6 and contributors).
// The hit radii and pointer routing match BananaNative's input_map.c.
package dev.nxnative.android;

final class StickFloat {
    static final int FIXED = 0, FLOATING = 1, HIDDEN = 2;
    static final int STICK = 1, DPAD = 2;
    static final float ZONE = 2.5f;
    private StickFloat() {}

    static int mode(int value) {
        return value >= FIXED && value <= HIDDEN ? value : FIXED;
    }

    // Match BananaNative native hit order/radii, not Peanuts' larger button radius.
    static int hit(int n, int[] kind, float[] cx, float[] cy, float[] r, float x, float y) {
        int best = -1;
        float distance = Float.POSITIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            if (r[i] <= 0) continue;
            float d = (float) Math.hypot(x - cx[i], y - cy[i]) / r[i];
            float grab = kind[i] == STICK ? 1.4f : kind[i] == DPAD ? 1.3f : 1f;
            if (d <= grab && d < distance) { best = i; distance = d; }
        }
        return best;
    }

    // Buttons, D-pad and fixed sticks always win their normal native hit areas.
    // A floating candidate must be on its own side, within its zone (or anywhere
    // on its side for Hidden). Each stick owns at most one Android pointer.
    static int pick(int n, int[] kind, int[] stick, float[] cx, float[] cy, float[] r,
                    int[] taken, float x, float y, int[] modes, float mid) {
        int host = hit(n, kind, cx, cy, r, x, y);
        if (host >= 0 && (kind[host] != STICK || modes[stick[host]] == FIXED)) return -1;
        if (host >= 0 && taken[stick[host]] < 0) return host;
        int best = -1;
        float distance = Float.POSITIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            if (kind[i] != STICK || r[i] <= 0 || taken[stick[i]] >= 0) continue;
            int s = stick[i], mode = modes[s];
            if (mode == FIXED || (x < mid) != (cx[i] < mid)) continue;
            float d = (float) Math.hypot(x - cx[i], y - cy[i]) / r[i];
            if ((mode == HIDDEN || d <= ZONE) && d < distance) { best = i; distance = d; }
        }
        return best;
    }

    // Park each floating stick at a different off-screen normalized X; native
    // accepts unclamped coordinates and still handles deadzones, tilt and release.
    static float parkedX(int stick) { return -2f - 2f * stick; }
    static float mappedX(int stick, float downX, float x, float width) {
        return parkedX(stick) + (x - downX) / width;
    }
    static float mappedY(float homeY, float downY, float y, float height) {
        return (homeY + y - downY) / height;
    }
}
