// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint;

import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintColorMath;
import creamblyy.hittint.logic.HitTintLogic;
import creamblyy.hittint.logic.HitTintRenderContext;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class HitTintUnitTest {
    public static void main(String[] args) throws Exception {
        // 1. Color & opacity math
        assertEquals(0x00FF1122, HitTintLogic.clampColor(0xAABB1122 | 0xFF0000), "clampColor strips alpha bits");
        assertEquals(0, HitTintLogic.clampOpacity(-10), "clampOpacity min");
        assertEquals(100, HitTintLogic.clampOpacity(150), "clampOpacity max");

        assertEquals(255, HitTintLogic.computeOverlayAlpha(0), "0% opacity => alpha 255");
        assertEquals(0, HitTintLogic.computeOverlayAlpha(100), "100% opacity => alpha 0");
        assertEquals(179, HitTintLogic.computeOverlayAlpha(30), "30% opacity => alpha 179");
        assertEquals(102, HitTintLogic.computeOverlayAlpha(60), "60% opacity => alpha 102");

        // 2. ARGB vs ABGR pixel packing
        assertEquals(0x66123456, HitTintLogic.packPixelARGB(0x123456, 0x66), "packPixelARGB");
        assertEquals(0x66563412, HitTintLogic.packPixelABGR(0x123456, 0x66), "packPixelABGR");

        // 3. Overlay coordinate V replacement (preserving U in lower 16 bits)
        int packed = (7 & 0xFFFF) | (3 << 16);
        assertEquals(7, HitTintLogic.replaceOverlayV(packed, HitTintLogic.VANILLA_OVERLAY_V), "replaceOverlayV to 0");
        assertEquals((7 | (3 << 16)), HitTintLogic.replaceOverlayV(packed, HitTintLogic.CUSTOM_OVERLAY_V), "replaceOverlayV to 3");

        // 4. Target filtering
        HitTintConfig cfg = new HitTintConfig();
        cfg.enabled = true;
        cfg.targetMode = HitTintConfig.TargetMode.ALL;
        cfg.tintSelf = true;
        assertTrue(HitTintLogic.shouldApplyCustomTint(cfg, false, false), "ALL applies to mobs");
        assertTrue(HitTintLogic.shouldApplyCustomTint(cfg, true, true), "ALL + tintSelf applies to self");

        cfg.tintSelf = false;
        assertTrue(!HitTintLogic.shouldApplyCustomTint(cfg, true, true), "tintSelf=false skips self");
        assertTrue(HitTintLogic.shouldApplyCustomTint(cfg, true, false), "tintSelf=false applies to other players");

        cfg.targetMode = HitTintConfig.TargetMode.PLAYERS_ONLY;
        cfg.tintSelf = true;
        assertTrue(!HitTintLogic.shouldApplyCustomTint(cfg, false, false), "PLAYERS_ONLY skips mobs");
        assertTrue(HitTintLogic.shouldApplyCustomTint(cfg, true, false), "PLAYERS_ONLY applies to players");

        cfg.enabled = false;
        assertTrue(!HitTintLogic.shouldApplyCustomTint(cfg, true, false), "disabled skips everyone");
        assertEquals(HitTintLogic.VANILLA_OVERLAY_ARGB, HitTintLogic.resolveCustomPixelARGB(cfg), "disabled returns vanilla ARGB");
        assertEquals(HitTintLogic.VANILLA_OVERLAY_ABGR, HitTintLogic.resolveCustomPixelABGR(cfg), "disabled returns vanilla ABGR");

        // 5. Armor ThreadLocal context
        assertEquals(655360, HitTintRenderContext.resolveArmorOverlay(655360), "default armor overlay untouched");
        HitTintRenderContext.setArmorOverlay(0x30000);
        assertEquals(0x30000, HitTintRenderContext.resolveArmorOverlay(655360), "active armor overlay returned");
        HitTintRenderContext.clearArmorOverlay();
        assertEquals(655360, HitTintRenderContext.resolveArmorOverlay(655360), "cleared armor overlay restored");

        // 6. Config persistence & normalization
        File dir = Files.createTempDirectory("hittint-unit-cfg").toFile();
        File cfgFile = new File(dir, "hittint.json");
        Files.writeString(cfgFile.toPath(), "{\"hitColor\":-1,\"opacity\":250,\"targetMode\":\"BAD\"}\n", StandardCharsets.UTF_8);
        long revBefore = HitTintConfig.getRevision();
        HitTintConfig.load(cfgFile);
        HitTintConfig loaded = HitTintConfig.getInstance();
        assertEquals(0xFFFFFF, loaded.hitColor, "clamped color");
        assertEquals(100, loaded.opacity, "clamped opacity");
        assertEquals(HitTintConfig.TargetMode.ALL, loaded.getTargetMode(), "fallback targetMode");
        assertTrue(HitTintConfig.getRevision() > revBefore, "load increments revision");

        // 7. Color math (HSV <-> RGB, Hex, Preview ARGB)
        for (int preset : HitTintColorMath.PRESET_COLORS) {
            float[] hsv = new float[3];
            HitTintColorMath.rgbToHsv(preset, hsv);
            int roundtrip = HitTintColorMath.hsvToRgb(hsv[0], hsv[1], hsv[2]);
            assertEquals(preset, roundtrip, "HSV roundtrip for " + HitTintColorMath.formatHex(preset));
        }
        assertEquals("#00D4FF", HitTintColorMath.formatHex(0x00D4FF), "formatHex");
        assertEquals(0x00D4FF, HitTintColorMath.parseHex("#00d4ff"), "parseHex with #");
        assertEquals(0xFF0000, HitTintColorMath.parseHex("ff0000"), "parseHex without #");
        assertEquals(null, HitTintColorMath.parseHex("xyz"), "invalid hex");
        assertEquals(0x4DFF0000, HitTintColorMath.toGuiPreviewColor(0xFF0000, 30), "30% GUI alpha preview");

        System.out.println("HitTintUnitTest: all assertions passed.");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertTrue(boolean cond, String message) {
        if (!cond) {
            throw new AssertionError(message);
        }
    }
}
