// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.logic;

import java.util.Locale;

public final class HitTintColorMath {
    public static final int[] PRESET_COLORS = {
        0xFF0000, // Vanilla Red
        0x00D4FF, // Cyan
        0xA855F7, // Purple
        0xFF4FA3, // Pink
        0x22FF66, // Neon Green
        0xFFCC00, // Gold
        0xFFFFFF  // White
    };

    private HitTintColorMath() {
    }

    public static void rgbToHsv(int rgb, float[] out) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        float rf = r / 255.0F;
        float gf = g / 255.0F;
        float bf = b / 255.0F;

        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;

        float h;
        if (delta == 0.0F) {
            h = 0.0F;
        } else if (max == rf) {
            h = ((gf - bf) / delta) % 6.0F;
            if (h < 0.0F) {
                h += 6.0F;
            }
            h /= 6.0F;
        } else if (max == gf) {
            h = (((bf - rf) / delta) + 2.0F) / 6.0F;
        } else {
            h = (((rf - gf) / delta) + 4.0F) / 6.0F;
        }

        float s = (max == 0.0F) ? 0.0F : (delta / max);
        out[0] = clamp01(h);
        out[1] = clamp01(s);
        out[2] = clamp01(max);
    }

    public static int hsvToRgb(float h, float s, float v) {
        float hh = (h - (float) Math.floor(h)) * 6.0F;
        float ss = clamp01(s);
        float vv = clamp01(v);

        int sector = (int) Math.floor(hh) % 6;
        float f = hh - (float) Math.floor(hh);
        float p = vv * (1.0F - ss);
        float q = vv * (1.0F - ss * f);
        float t = vv * (1.0F - ss * (1.0F - f));

        float rf;
        float gf;
        float bf;
        switch (sector) {
            case 0 -> { rf = vv; gf = t; bf = p; }
            case 1 -> { rf = q; gf = vv; bf = p; }
            case 2 -> { rf = p; gf = vv; bf = t; }
            case 3 -> { rf = p; gf = q; bf = vv; }
            case 4 -> { rf = t; gf = p; bf = vv; }
            default -> { rf = vv; gf = p; bf = q; }
        }

        int r = Math.round(rf * 255.0F) & 0xFF;
        int g = Math.round(gf * 255.0F) & 0xFF;
        int b = Math.round(bf * 255.0F) & 0xFF;
        return (r << 16) | (g << 8) | b;
    }

    public static String formatHex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0x00FFFFFF);
    }

    public static Integer parseHex(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        }
        if (trimmed.length() != 6) {
            return null;
        }
        try {
            return Integer.parseInt(trimmed, 16) & 0x00FFFFFF;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static int toGuiPreviewColor(int rgb, int opacityPercent) {
        int alpha = Math.round(HitTintLogic.clampOpacity(opacityPercent) * 255.0F / 100.0F);
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    private static float clamp01(float val) {
        return Math.max(0.0F, Math.min(1.0F, val));
    }
}
