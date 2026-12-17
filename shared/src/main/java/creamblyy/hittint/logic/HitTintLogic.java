// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.logic;

import creamblyy.hittint.config.HitTintConfig;

public final class HitTintLogic {
    public static final int DEFAULT_COLOR_RGB = 0xFF0000;
    public static final int DEFAULT_OPACITY = 30;
    public static final int VANILLA_OVERLAY_ARGB = 0xB2FF0000;
    public static final int VANILLA_OVERLAY_ABGR = 0xB20000FF;

    public static final int CUSTOM_OVERLAY_V = 3;
    public static final int VANILLA_OVERLAY_V = 0;

    private HitTintLogic() {
    }

    public static int clampColor(int rgb) {
        return rgb & 0x00FFFFFF;
    }

    public static int clampOpacity(int opacity) {
        return Math.max(0, Math.min(100, opacity));
    }

    /**
     * Minecraft's entity overlay shader blends using:
     * mix(overlay.rgb, base.rgb, overlay.a),
     * so 100% tint opacity maps to alpha=0 and 0% opacity maps to alpha=255.
     */
    public static int computeOverlayAlpha(int opacityPercent) {
        int clamped = clampOpacity(opacityPercent);
        return Math.round((100 - clamped) * 255.0F / 100.0F);
    }

    public static int packPixelARGB(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    public static int packPixelABGR(int rgb, int alpha) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return ((alpha & 0xFF) << 24) | (b << 16) | (g << 8) | r;
    }

    public static int resolveCustomPixelARGB(HitTintConfig config) {
        if (config == null || !config.enabled) {
            return VANILLA_OVERLAY_ARGB;
        }
        return packPixelARGB(clampColor(config.hitColor), computeOverlayAlpha(config.opacity));
    }

    public static int resolveCustomPixelABGR(HitTintConfig config) {
        if (config == null || !config.enabled) {
            return VANILLA_OVERLAY_ABGR;
        }
        return packPixelABGR(clampColor(config.hitColor), computeOverlayAlpha(config.opacity));
    }

    public static boolean shouldApplyCustomTint(HitTintConfig config, boolean isPlayer, boolean isSelf) {
        if (config == null || !config.enabled) {
            return false;
        }
        if (!config.tintSelf && isSelf) {
            return false;
        }
        return config.getTargetMode() != HitTintConfig.TargetMode.PLAYERS_ONLY || isPlayer;
    }

    public static int replaceOverlayV(int packedOverlay, int targetV) {
        return (packedOverlay & 0xFFFF) | ((targetV & 0xFFFF) << 16);
    }
}
