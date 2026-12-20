// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Peanuts Native, igawa6 and contributors, ControlsPainter.java.
// Original source: https://github.com/igawa6/peanuts-native
// Skin loading removed; default vector controls, or the button style's pictures (PadSkin, PadSkinArt).
package dev.nxnative.android;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;



/**
 * The on-screen controls' look, flat and bold: full fills without a white ring, a soft shadow that lifts them off a bright picture, bold labels, − and +
 * drawn as bars. A pressed button turns white with a dark label and sinks a little; the D-pad's pressed direction gets a white dot under its arrow (a
 * cross D-pad's arm turns white instead); a
 * stick's knob has light from above and turns white while held. Each control's fill comes from Colors (NONE: the dark default, more see-through than a
 * colour), its label white or dark by contrast. Opacity makes the fills more see-through; labels, arrows and the faint edge stay clear down to 40 %.
 */
final class ControlsPainter {
    static final int NONE = -1, DARK = 0x121213;
    private static final int DARK_INK = Color.rgb(20, 20, 24);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG),
            bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float dp;
    float opacity = 0.7f;
    /** The button style (PadSkin) and its pictures; DEFAULT or no art: the vector look */
    int skin = PadSkin.DEFAULT;
    PadSkinArt art;
    private final Paint pic = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    ControlsPainter(float dp) {
        this.dp = dp;
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(dp);
        ink.setTextAlign(Paint.Align.CENTER);
        ink.setTypeface(Typeface.DEFAULT_BOLD);
        bar.setStyle(Paint.Style.STROKE);
        bar.setStrokeCap(Paint.Cap.ROUND);
        bar.setStrokeJoin(Paint.Join.ROUND);
    }

    // The default dark fill is see-through (56 % at the default opacity of 70 %), a colour stronger (88 %); labels and arrows fade only below 40 %.
    // Above 70 % every part ramps to fully solid, so 100 % is opaque: the dark fill, the stick's base and the pressed white included
    private float solid() { return Math.max(0, Math.min(1, (opacity - 0.7f) / 0.3f)); }
    private float toward1(float a) { return a + (1 - a) * solid(); }
    private float fillA(int rgb) { return toward1(Math.min(1, (rgb == NONE ? 0.8f : 1.25f) * opacity)); }
    private float clear() { return Math.min(1, opacity / 0.4f); }
    private static int argb(float a, int rgb) { return Color.argb(Math.round(255 * Math.max(0, Math.min(1, a))), rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255); }

    /** A fill with its shadow and the faint edge */
    private void base(int rgb, boolean held) {
        fill.setShader(null);
        fill.setColor(held ? argb(toward1(0.93f * clear()), 0xFFFFFF) : argb(fillA(rgb), rgb == NONE ? DARK : rgb));
        fill.setShadowLayer(2.5f * dp, 0, 1.5f * dp, argb(0.42f * Math.min(1, opacity / 0.7f), 0));
        edge.setColor(argb(0.22f * clear(), 0xFFFFFF));
    }

    private int inkFor(int rgb, boolean held) { float a = toward1(0.95f * clear()); return held || darkInk(rgb) ? argb(a, DARK_INK) : argb(a, 0xFFFFFF); }

    private boolean skinned() { return skin != PadSkin.DEFAULT && art != null; }
    /** The pictures follow Opacity as the default fills do (a little stronger: the art is dark); fully solid from 80 % */
    private int picAlpha() { return Math.round(255 * Math.max(0, Math.min(1, 1.25f * opacity))); }

    /** Draws path's picture in the box w x h centred on (x, y); false when there is none (the caller draws the default look) */
    private boolean picture(Canvas c, String path, float x, float y, float w, float h) {
        if (path == null) return false;
        Bitmap b = art.get(path, Math.round(Math.max(w, h)));
        if (b == null) return false;
        pic.setAlpha(picAlpha());
        rect.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
        c.drawBitmap(b, null, rect, pic);
        return true;
    }

    /** A round button, or a shoulder's pill (2r wide, 1.24r high); id the control's (its skin picture), rgb its fill (Colors.fill) */
    void button(Canvas c, String id, float x, float y, float r, String label, boolean shoulder, boolean held, int rgb) {
        if (skinned()) {   // a style's picture: 2r wide, as high as its shape; its pressed picture glows instead of sinking
            float a = PadSkin.aspect(skin, id), w = (a > 2 ? 3f : 2f) * r;   // Select / Start: wider than their round touch area, so the words stay readable
            if (picture(c, PadSkin.button(skin, id, held), x, y, w, w / a)) return;
        }
        if (held) r *= 0.94f;   // a pressed button sinks a little
        base(rgb, held);
        if (shoulder) {
            float hh = r * 0.62f;
            rect.set(x - r, y - hh, x + r, y + hh);
            c.drawRoundRect(rect, hh, hh, fill);
            c.drawRoundRect(rect, hh, hh, edge);
        } else {
            c.drawCircle(x, y, r, fill);
            c.drawCircle(x, y, r, edge);
        }
        label(c, x, y, r, label, shoulder, held, rgb);
    }

    /** A button's label, or − and + drawn as bars */
    private void label(Canvas c, float x, float y, float r, String label, boolean shoulder, boolean held, int rgb) {
        float th = shoulder ? r * 0.62f : r * (label.length() > 1 ? 0.56f : 0.82f);
        int col = inkFor(rgb, held);
        if (label.equals("−") || label.equals("+")) {   // drawn, not a font glyph, so it stays sharp when small
            float l = (shoulder ? r * 0.62f : r) * 0.40f;
            bar.setColor(col);
            bar.setStrokeWidth(Math.max(2.6f, 0.16f * r));
            c.drawLine(x - l, y, x + l, y, bar);
            if (label.equals("+")) c.drawLine(x, y - l, x, y + l, bar);
            return;
        }
        ink.setColor(col);
        ink.setTextSize(th);
        c.drawText(label, x, y - (ink.descent() + ink.ascent()) / 2, ink);
    }

    /** The D-pad: a disc with four bold arrows, or (cross) a "+" of four arms reaching r, an arrow in each; held: up, right, down, left as pressed now (a
     *  diagonal lights two). A skin's pictures go before either */
    void dpad(Canvas c, float x, float y, float r, boolean[] held, int rgb, boolean cross) {
        if (skinned()) {
            if (cross) {   // the whole cross, one picture per state (diagonals included)
                if (picture(c, PadSkin.dpadFull(held[0], held[1], held[2], held[3]), x, y, 2 * r, 2 * r)) return;
            } else {       // four separate arms around the middle
                float s = PadSkin.ARM * r, m = PadSkin.ARM_AT * r;
                boolean all = true;
                for (int k = 0; k < 4 && all; k++) all = art.get(PadSkin.dpadArm(k, held[k]), Math.round(s)) != null;
                if (all) {
                    for (int k = 0; k < 4; k++) { float[] o = rot(0, -m, k); picture(c, PadSkin.dpadArm(k, held[k]), x + o[0], y + o[1], s, s); }
                    return;
                }
            }
        }
        if (cross) { cross(c, x, y, r, held, rgb); return; }
        base(rgb, false);
        c.drawCircle(x, y, r, fill);
        c.drawCircle(x, y, r, edge);
        float s = r * 0.17f, m = r * 0.58f;
        bar.setStrokeWidth(Math.max(2.6f, r * 0.1f));
        fill.setShadowLayer(0, 0, 0, 0);
        for (int k = 0; k < 4; k++) {
            if (held[k]) {   // a white dot under the pressed direction's arrow
                float[] o = rot(0, -m, k);
                fill.setColor(argb(toward1(0.93f * clear()), 0xFFFFFF));
                c.drawCircle(x + o[0], y + o[1], r * 0.24f, fill);
            }
            float[] a = rot(-s, -m + s * 0.5f, k), b = rot(0, -m - s * 0.5f, k), d = rot(s, -m + s * 0.5f, k);
            path.reset();
            path.moveTo(x + a[0], y + a[1]); path.lineTo(x + b[0], y + b[1]); path.lineTo(x + d[0], y + d[1]);
            bar.setColor(held[k] ? argb(toward1(0.95f * clear()), DARK_INK) : inkFor(rgb, false));
            c.drawPath(path, bar);
        }
    }

    private final Path arm = new Path();

    /** The cross D-pad: two rounded bars 0.72r wide and 2r long as one shape, its fill and edge as a button's; a pressed arm white with a dark arrow */
    private void cross(Canvas c, float x, float y, float r, boolean[] held, int rgb) {
        float a = r * 0.36f, k = r * 0.14f;
        path.reset(); arm.reset();
        rect.set(x - a, y - r, x + a, y + r); path.addRoundRect(rect, k, k, Path.Direction.CW);
        rect.set(x - r, y - a, x + r, y + a); arm.addRoundRect(rect, k, k, Path.Direction.CW);
        path.op(arm, Path.Op.UNION);
        base(rgb, false);
        c.drawPath(path, fill);
        c.drawPath(path, edge);
        fill.setShadowLayer(0, 0, 0, 0);
        float s = r * 0.15f, m = r * 0.64f;
        bar.setStrokeWidth(Math.max(2.6f, r * 0.09f));
        for (int d = 0; d < 4; d++) {
            if (held[d]) {   // the arm from past the middle to its end, white
                float[] p = rot(-a, -r, d), q = rot(a, -a * 0.9f, d);
                rect.set(x + Math.min(p[0], q[0]), y + Math.min(p[1], q[1]), x + Math.max(p[0], q[0]), y + Math.max(p[1], q[1]));
                fill.setColor(argb(toward1(0.93f * clear()), 0xFFFFFF));
                c.drawRoundRect(rect, k, k, fill);
            }
            float[] p = rot(-s, -m + s * 0.5f, d), b = rot(0, -m - s * 0.5f, d), q = rot(s, -m + s * 0.5f, d);
            arm.reset();
            arm.moveTo(x + p[0], y + p[1]); arm.lineTo(x + b[0], y + b[1]); arm.lineTo(x + q[0], y + q[1]);
            bar.setColor(held[d] ? argb(toward1(0.95f * clear()), DARK_INK) : inkFor(rgb, false));
            c.drawPath(arm, bar);
        }
    }

    /** A quarter turn clockwise k times (up, right, down, left) */
    private static float[] rot(float px, float py, int k) {
        for (int t = 0; t < k; t++) { float q = px; px = -py; py = q; }
        return new float[] {px, py};
    }

    /** A stick: its base and a large knob with light from above, moved by (sx, sy) of -1..1 (up positive), white while held */
    void stick(Canvas c, String id, float x, float y, float r, float sx, float sy, int rgb) {
        boolean held = sx != 0 || sy != 0;
        if (skinned() && art.get(PadSkin.stickBase(), Math.round(2 * r)) != null && art.get(PadSkin.stickCap(held), Math.round(2 * r * PadSkin.CAP)) != null) {
            picture(c, PadSkin.stickBase(), x, y, 2 * r, 2 * r);
            float k = 2 * r * PadSkin.CAP;
            picture(c, PadSkin.stickCap(held), x + sx * r * PadSkin.TRAVEL, y - sy * r * PadSkin.TRAVEL, k, k);
            return;
        }
        float kr = r * 0.52f, kx = x + sx * r * 0.5f, ky = y - sy * r * 0.5f, a = toward1(0.95f * clear());
        base(rgb, false);
        fill.setColor(argb(toward1(fillA(rgb) * 0.7f), rgb == NONE ? DARK : rgb));
        c.drawCircle(x, y, r, fill);
        c.drawCircle(x, y, r, edge);
        int top, bottom;
        if (held) { top = 0xFFFFFF; bottom = 0xCFCFD6; }
        else if (rgb == NONE) { top = 0x55555E; bottom = 0x232329; }
        else { top = mix(rgb, 0xFFFFFF, 0.25f); bottom = mix(rgb, 0, 0.15f); }
        fill.setShader(new RadialGradient(kx, ky - kr * 0.36f, kr * 1.4f, argb(a, top), argb(a, bottom), Shader.TileMode.CLAMP));
        c.drawCircle(kx, ky, kr, fill);
        fill.setShader(null);
        fill.setShadowLayer(0, 0, 0, 0);
        c.drawCircle(kx, ky, kr, edge);
    }

    private static boolean darkInk(int rgb) {
        if (rgb == NONE) return false;
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            double v = ((rgb >> (16 - 8 * i)) & 255) / 255.0;
            sum += (i == 0 ? 0.2126 : i == 1 ? 0.7152 : 0.0722)
                    * (v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4));
        }
        return 1.05 / (sum + 0.05) < 3;
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t),
                bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | g << 8 | bl;
    }

    /** The show / hide button: the same look, quieter; on: the controls are shown (a pad outline), off: hidden (struck through) */
    void toggle(Canvas c, float x, float y, float r, boolean on) {
        float t = on ? 1f : 0.7f;
        fill.setShader(null);
        fill.setShadowLayer(0, 0, 0, 0);
        fill.setColor(argb(0.38f * t, DARK));
        c.drawCircle(x, y, r, fill);
        edge.setColor(argb(0.22f * t, 0xFFFFFF));
        c.drawCircle(x, y, r, edge);
        bar.setColor(argb(0.75f * t, 0xFFFFFF));
        bar.setStrokeWidth(Math.max(1.5f, 1.4f * dp));
        rect.set(x - r * 0.55f, y - r * 0.28f, x + r * 0.55f, y + r * 0.32f);
        c.drawRoundRect(rect, r * 0.28f, r * 0.28f, bar);
        if (!on) c.drawLine(x - r * 0.6f, y + r * 0.6f, x + r * 0.6f, y - r * 0.6f, bar);
    }
}
