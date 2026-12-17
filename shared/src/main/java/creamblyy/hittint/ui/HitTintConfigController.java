// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.ui;

import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintColorMath;
import creamblyy.hittint.logic.HitTintLogic;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class HitTintConfigController {
    private static final int ROW_WIDTH = 240;
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_GAP = 25;

    private static final int PALETTE_W = 240;
    private static final int PALETTE_H = 212;
    private static final int SV_SIZE = 128;
    private static final int HUE_W = 16;
    private static final int ALPHA_W = 212;
    private static final int ALPHA_H = 14;
    private static final int STEP_PX = 2;

    private enum DragTarget {
        NONE, SV, HUE, ALPHA
    }

    private final Runnable closeAction;

    // Draft config state (saved only when Done is clicked)
    private boolean draftEnabled;
    private int draftColor;
    private int draftOpacity;
    private HitTintConfig.TargetMode draftTargetMode;
    private boolean draftTintSelf;
    private boolean draftTintArmor;

    // Palette modal state
    private boolean paletteOpen;
    private float palHue;
    private float palSat;
    private float palVal;
    private int palAlphaPercent;
    private int palOriginalColor;
    private int palOriginalAlpha;
    private DragTarget dragTarget = DragTarget.NONE;
    private boolean updatingHexProgrammatically;

    // Screen geometry
    private int screenW;
    private int screenH;
    private int listLeft;
    private int listTop;
    private int swatchX;
    private int swatchY;
    private final int swatchW = 36;
    private final int swatchH = 20;

    // Palette geometry
    private int palX;
    private int palY;
    private int svX;
    private int svY;
    private int hueX;
    private int hueY;
    private int alphaX;
    private int alphaY;
    private int presetsX;
    private int presetsY;

    // Widgets
    private Button enabledBtn;
    private Button swatchBtn;
    private Button targetBtn;
    private Button tintSelfBtn;
    private Button tintArmorBtn;
    private Button resetBtn;
    private Button doneBtn;
    private Button cancelBtn;

    private EditBox hexBox;
    private Button paletteApplyBtn;
    private Button paletteCancelBtn;

    public HitTintConfigController(Runnable closeAction) {
        this.closeAction = closeAction;
        HitTintConfig cfg = HitTintConfig.getInstance();
        this.draftEnabled = cfg.enabled;
        this.draftColor = HitTintLogic.clampColor(cfg.hitColor);
        this.draftOpacity = HitTintLogic.clampOpacity(cfg.opacity);
        this.draftTargetMode = cfg.getTargetMode();
        this.draftTintSelf = cfg.tintSelf;
        this.draftTintArmor = cfg.tintArmor;
    }

    public void init(int width, int height, Font font, Consumer<Button> addButton, Consumer<EditBox> addEditBox) {
        this.screenW = width;
        this.screenH = height;
        this.listLeft = (width - ROW_WIDTH) / 2;
        this.listTop = Math.max(36, (height - 176) / 2);

        this.palX = (width - PALETTE_W) / 2;
        this.palY = Math.max(24, (height - PALETTE_H) / 2);
        this.svX = this.palX + 14;
        this.svY = this.palY + 26;
        this.hueX = this.svX + SV_SIZE + 8;
        this.hueY = this.svY;
        this.presetsX = this.hueX + HUE_W + 10;
        this.presetsY = this.svY + 34;
        this.alphaX = this.palX + 14;
        this.alphaY = this.svY + SV_SIZE + 12;

        // Row 0: Enable HitTint
        this.enabledBtn = Button.builder(this.enabledLabel(), b -> {
            this.draftEnabled = !this.draftEnabled;
            b.setMessage(this.enabledLabel());
        }).bounds(this.listLeft, this.listTop, ROW_WIDTH, ROW_HEIGHT).build();
        addButton.accept(this.enabledBtn);

        // Row 1: Color row (label left, swatch square right)
        int colorRowY = this.listTop + ROW_GAP;
        this.swatchX = this.listLeft + ROW_WIDTH - this.swatchW;
        this.swatchY = colorRowY;
        this.swatchBtn = Button.builder(Component.empty(), b -> this.openPalette())
            .bounds(this.swatchX, this.swatchY, this.swatchW, this.swatchH)
            .build();
        addButton.accept(this.swatchBtn);

        // Row 2: Target Mode
        this.targetBtn = Button.builder(this.targetLabel(), b -> {
            this.draftTargetMode = (this.draftTargetMode == HitTintConfig.TargetMode.ALL)
                ? HitTintConfig.TargetMode.PLAYERS_ONLY
                : HitTintConfig.TargetMode.ALL;
            b.setMessage(this.targetLabel());
        }).bounds(this.listLeft, this.listTop + ROW_GAP * 2, ROW_WIDTH, ROW_HEIGHT).build();
        addButton.accept(this.targetBtn);

        // Row 3: Tint Self
        this.tintSelfBtn = Button.builder(this.tintSelfLabel(), b -> {
            this.draftTintSelf = !this.draftTintSelf;
            b.setMessage(this.tintSelfLabel());
        }).bounds(this.listLeft, this.listTop + ROW_GAP * 3, ROW_WIDTH, ROW_HEIGHT).build();
        addButton.accept(this.tintSelfBtn);

        // Row 4: Tint Armor
        this.tintArmorBtn = Button.builder(this.tintArmorLabel(), b -> {
            this.draftTintArmor = !this.draftTintArmor;
            b.setMessage(this.tintArmorLabel());
        }).bounds(this.listLeft, this.listTop + ROW_GAP * 4, ROW_WIDTH, ROW_HEIGHT).build();
        addButton.accept(this.tintArmorBtn);

        // Bottom buttons
        int bottomY = this.listTop + ROW_GAP * 5 + 8;
        this.resetBtn = Button.builder(Component.translatable("ui.hittint.reset"), b -> this.resetDefaults())
            .bounds(this.listLeft, bottomY, 74, ROW_HEIGHT).build();
        this.doneBtn = Button.builder(CommonComponents.GUI_DONE, b -> this.saveAndClose())
            .bounds(this.listLeft + 80, bottomY, 80, ROW_HEIGHT).build();
        this.cancelBtn = Button.builder(CommonComponents.GUI_CANCEL, b -> this.closeAction.run())
            .bounds(this.listLeft + 166, bottomY, 74, ROW_HEIGHT).build();
        addButton.accept(this.resetBtn);
        addButton.accept(this.doneBtn);
        addButton.accept(this.cancelBtn);

        // Palette controls
        int palBottomY = this.palY + PALETTE_H - 28;
        this.hexBox = new EditBox(font, this.palX + 14, palBottomY, 68, 20, Component.literal("#RRGGBB"));
        this.hexBox.setMaxLength(7);
        this.hexBox.setResponder(this::onHexEdited);
        addEditBox.accept(this.hexBox);

        this.paletteApplyBtn = Button.builder(Component.translatable("ui.hittint.apply"), b -> this.applyPalette())
            .bounds(this.palX + 88, palBottomY, 70, 20).build();
        this.paletteCancelBtn = Button.builder(CommonComponents.GUI_CANCEL, b -> this.closePalette())
            .bounds(this.palX + 164, palBottomY, 62, 20).build();
        addButton.accept(this.paletteApplyBtn);
        addButton.accept(this.paletteCancelBtn);

        this.syncWidgetVisibility();
    }

    public boolean isPaletteOpen() {
        return this.paletteOpen;
    }

    public void renderPaletteBackground(DrawSurface surface) {
        if (!this.paletteOpen) {
            return;
        }
        // Panel background + crisp border (drawn before super.render widgets)
        surface.fill(this.palX, this.palY, this.palX + PALETTE_W, this.palY + PALETTE_H, 0xFF18181C);
        drawOutline(surface, this.palX, this.palY, PALETTE_W, PALETTE_H, 0xFF4A4A54);

        surface.drawCenteredText(
            Component.translatable("ui.hittint.palette_title"),
            this.palX + PALETTE_W / 2,
            this.palY + 9,
            0xFFFFFFFF
        );

        // 1. SV Square (Hue fixed, S left->right, V top->bottom)
        drawOutline(surface, this.svX - 1, this.svY - 1, SV_SIZE + 2, SV_SIZE + 2, 0xFF3F3F46);
        for (int py = 0; py < SV_SIZE; py += STEP_PX) {
            float v = 1.0F - (py + 0.5F) / SV_SIZE;
            for (int px = 0; px < SV_SIZE; px += STEP_PX) {
                float s = (px + 0.5F) / SV_SIZE;
                int rgb = HitTintColorMath.hsvToRgb(this.palHue, s, v);
                surface.fill(this.svX + px, this.svY + py, this.svX + px + STEP_PX, this.svY + py + STEP_PX, 0xFF000000 | rgb);
            }
        }
        int curSvX = this.svX + Math.round(this.palSat * (SV_SIZE - 1));
        int curSvY = this.svY + Math.round((1.0F - this.palVal) * (SV_SIZE - 1));
        drawOutline(surface, curSvX - 3, curSvY - 3, 7, 7, 0xFF000000);
        drawOutline(surface, curSvX - 2, curSvY - 2, 5, 5, 0xFFFFFFFF);

        // 2. Vertical Hue bar
        drawOutline(surface, this.hueX - 1, this.hueY - 1, HUE_W + 2, SV_SIZE + 2, 0xFF3F3F46);
        for (int py = 0; py < SV_SIZE; py += STEP_PX) {
            float h = (py + 0.5F) / SV_SIZE;
            int rgb = HitTintColorMath.hsvToRgb(h, 1.0F, 1.0F);
            surface.fill(this.hueX, this.hueY + py, this.hueX + HUE_W, this.hueY + py + STEP_PX, 0xFF000000 | rgb);
        }
        int curHueY = this.hueY + Math.round(this.palHue * (SV_SIZE - 1));
        surface.fill(this.hueX - 2, curHueY - 1, this.hueX + HUE_W + 2, curHueY + 2, 0xFFFFFFFF);
        surface.fill(this.hueX - 1, curHueY, this.hueX + HUE_W + 1, curHueY + 1, 0xFF000000);

        // 3. Before / After preview box (top-right inside palette)
        int previewW = 50;
        int previewH = 26;
        int previewX = this.presetsX;
        int previewY = this.svY;
        drawOutline(surface, previewX - 1, previewY - 1, previewW + 2, previewH + 2, 0xFF3F3F46);
        drawCheckerboard(surface, previewX, previewY, previewW, previewH, 4);
        int curRgb = HitTintColorMath.hsvToRgb(this.palHue, this.palSat, this.palVal);
        surface.fill(previewX, previewY, previewX + previewW / 2, previewY + previewH,
            HitTintColorMath.toGuiPreviewColor(this.palOriginalColor, this.palOriginalAlpha));
        surface.fill(previewX + previewW / 2, previewY, previewX + previewW, previewY + previewH,
            HitTintColorMath.toGuiPreviewColor(curRgb, this.palAlphaPercent));

        // 4. Quick preset swatches (2 columns next to hue bar)
        for (int i = 0; i < HitTintColorMath.PRESET_COLORS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int sx = this.presetsX + col * 24;
            int sy = this.presetsY + row * 22;
            int sw = 20;
            int sh = 18;
            boolean selected = (HitTintColorMath.PRESET_COLORS[i] == curRgb);
            drawOutline(surface, sx, sy, sw, sh, selected ? 0xFFFFFFFF : 0xFF3F3F46);
            surface.fill(sx + 1, sy + 1, sx + sw - 1, sy + sh - 1, 0xFF000000 | HitTintColorMath.PRESET_COLORS[i]);
        }

        // 5. Horizontal Alpha / Opacity bar
        drawOutline(surface, this.alphaX - 1, this.alphaY - 1, ALPHA_W + 2, ALPHA_H + 2, 0xFF3F3F46);
        drawCheckerboard(surface, this.alphaX, this.alphaY, ALPHA_W, ALPHA_H, 4);
        for (int px = 0; px < ALPHA_W; px += STEP_PX) {
            int pct = Math.round((px + 0.5F) * 100.0F / ALPHA_W);
            int argb = HitTintColorMath.toGuiPreviewColor(curRgb, pct);
            surface.fill(this.alphaX + px, this.alphaY, this.alphaX + px + STEP_PX, this.alphaY + ALPHA_H, argb);
        }
        int curAlphaX = this.alphaX + Math.round((this.palAlphaPercent / 100.0F) * (ALPHA_W - 1));
        surface.fill(curAlphaX - 1, this.alphaY - 2, curAlphaX + 2, this.alphaY + ALPHA_H + 2, 0xFFFFFFFF);
        surface.fill(curAlphaX, this.alphaY - 1, curAlphaX + 1, this.alphaY + ALPHA_H + 1, 0xFF000000);

        // Opacity % text right under alpha bar
        surface.drawText(
            Component.translatable("ui.hittint.opacity_value", this.palAlphaPercent),
            this.alphaX,
            this.alphaY + ALPHA_H + 4,
            0xFFD4D4D8
        );
    }

    public void renderForeground(DrawSurface surface, int mouseX, int mouseY) {
        if (this.paletteOpen) {
            return;
        }
        surface.drawCenteredText(
            Component.translatable("text.autoconfig.hittint.title"),
            this.screenW / 2,
            Math.max(12, this.listTop - 22),
            0xFFFFFFFF
        );

        // Color row label & current hex/opacity info
        int rowY = this.listTop + ROW_GAP;
        surface.drawText(
            Component.translatable("text.autoconfig.hittint.option.hitColor"),
            this.listLeft + 2,
            rowY + 6,
            0xFFE0E0E0
        );
        String summary = HitTintColorMath.formatHex(this.draftColor) + "  " + this.draftOpacity + "%";
        surface.drawText(
            summary,
            this.swatchX - 88,
            rowY + 6,
            0xFFA0A0A0
        );

        // Draw swatch preview over the swatch button
        boolean hoverSwatch = mouseX >= this.swatchX && mouseX < this.swatchX + this.swatchW
            && mouseY >= this.swatchY && mouseY < this.swatchY + this.swatchH;
        drawOutline(surface, this.swatchX, this.swatchY, this.swatchW, this.swatchH, hoverSwatch ? 0xFFFFFFFF : 0xFF8A8A8A);
        drawCheckerboard(surface, this.swatchX + 2, this.swatchY + 2, this.swatchW - 4, this.swatchH - 4, 4);
        int previewArgb = HitTintColorMath.toGuiPreviewColor(this.draftColor, this.draftOpacity);
        surface.fill(this.swatchX + 2, this.swatchY + 2, this.swatchX + this.swatchW - 2, this.swatchY + this.swatchH - 2, previewArgb);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.paletteOpen || button != 0) {
            return false;
        }
        if (inRect(mouseX, mouseY, this.svX, this.svY, SV_SIZE, SV_SIZE)) {
            this.dragTarget = DragTarget.SV;
            this.updateSvFromMouse(mouseX, mouseY);
            return true;
        }
        if (inRect(mouseX, mouseY, this.hueX, this.hueY, HUE_W, SV_SIZE)) {
            this.dragTarget = DragTarget.HUE;
            this.updateHueFromMouse(mouseY);
            return true;
        }
        if (inRect(mouseX, mouseY, this.alphaX, this.alphaY, ALPHA_W, ALPHA_H)) {
            this.dragTarget = DragTarget.ALPHA;
            this.updateAlphaFromMouse(mouseX);
            return true;
        }
        for (int i = 0; i < HitTintColorMath.PRESET_COLORS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int sx = this.presetsX + col * 24;
            int sy = this.presetsY + row * 22;
            if (inRect(mouseX, mouseY, sx, sy, 20, 18)) {
                this.setPaletteRgb(HitTintColorMath.PRESET_COLORS[i], true);
                return true;
            }
        }
        // Close palette if clicked completely outside panel
        if (!inRect(mouseX, mouseY, this.palX, this.palY, PALETTE_W, PALETTE_H)) {
            this.closePalette();
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        if (!this.paletteOpen || button != 0 || this.dragTarget == DragTarget.NONE) {
            return false;
        }
        switch (this.dragTarget) {
            case SV -> this.updateSvFromMouse(mouseX, mouseY);
            case HUE -> this.updateHueFromMouse(mouseY);
            case ALPHA -> this.updateAlphaFromMouse(mouseX);
            case NONE -> {}
        }
        return true;
    }

    public boolean mouseReleased(int button) {
        if (button == 0 && this.dragTarget != DragTarget.NONE) {
            this.dragTarget = DragTarget.NONE;
            return true;
        }
        return false;
    }

    public boolean handleEscapeKey() {
        if (this.paletteOpen) {
            this.closePalette();
            return true;
        }
        return false;
    }

    private void openPalette() {
        this.palOriginalColor = this.draftColor;
        this.palOriginalAlpha = this.draftOpacity;
        this.palAlphaPercent = this.draftOpacity;
        this.setPaletteRgb(this.draftColor, true);
        this.paletteOpen = true;
        this.dragTarget = DragTarget.NONE;
        this.syncWidgetVisibility();
    }

    private void applyPalette() {
        this.draftColor = HitTintColorMath.hsvToRgb(this.palHue, this.palSat, this.palVal);
        this.draftOpacity = this.palAlphaPercent;
        this.paletteOpen = false;
        this.dragTarget = DragTarget.NONE;
        this.syncWidgetVisibility();
    }

    private void closePalette() {
        this.paletteOpen = false;
        this.dragTarget = DragTarget.NONE;
        this.syncWidgetVisibility();
    }

    private void setPaletteRgb(int rgb, boolean syncHexBox) {
        float[] hsv = new float[3];
        HitTintColorMath.rgbToHsv(rgb, hsv);
        this.palHue = hsv[0];
        this.palSat = hsv[1];
        this.palVal = hsv[2];
        if (syncHexBox && this.hexBox != null) {
            this.updatingHexProgrammatically = true;
            this.hexBox.setValue(HitTintColorMath.formatHex(rgb));
            this.updatingHexProgrammatically = false;
        }
    }

    private void onHexEdited(String value) {
        if (this.updatingHexProgrammatically) {
            return;
        }
        Integer parsed = HitTintColorMath.parseHex(value);
        if (parsed != null) {
            this.setPaletteRgb(parsed, false);
        }
    }

    private void updateSvFromMouse(double mouseX, double mouseY) {
        this.palSat = clamp01((float) (mouseX - this.svX) / (SV_SIZE - 1));
        this.palVal = 1.0F - clamp01((float) (mouseY - this.svY) / (SV_SIZE - 1));
        this.syncHexFromHsv();
    }

    private void updateHueFromMouse(double mouseY) {
        this.palHue = clamp01((float) (mouseY - this.hueY) / (SV_SIZE - 1));
        this.syncHexFromHsv();
    }

    private void updateAlphaFromMouse(double mouseX) {
        float norm = clamp01((float) (mouseX - this.alphaX) / (ALPHA_W - 1));
        this.palAlphaPercent = HitTintLogic.clampOpacity(Math.round(norm * 100.0F));
    }

    private void syncHexFromHsv() {
        if (this.hexBox == null) {
            return;
        }
        int rgb = HitTintColorMath.hsvToRgb(this.palHue, this.palSat, this.palVal);
        this.updatingHexProgrammatically = true;
        this.hexBox.setValue(HitTintColorMath.formatHex(rgb));
        this.updatingHexProgrammatically = false;
    }

    private void syncWidgetVisibility() {
        boolean mainVisible = !this.paletteOpen;
        this.enabledBtn.visible = mainVisible;
        this.swatchBtn.visible = mainVisible;
        this.targetBtn.visible = mainVisible;
        this.tintSelfBtn.visible = mainVisible;
        this.tintArmorBtn.visible = mainVisible;
        this.resetBtn.visible = mainVisible;
        this.doneBtn.visible = mainVisible;
        this.cancelBtn.visible = mainVisible;

        this.hexBox.visible = this.paletteOpen;
        this.hexBox.setEditable(this.paletteOpen);
        this.paletteApplyBtn.visible = this.paletteOpen;
        this.paletteCancelBtn.visible = this.paletteOpen;
    }

    private void resetDefaults() {
        this.draftEnabled = true;
        this.draftColor = HitTintLogic.DEFAULT_COLOR_RGB;
        this.draftOpacity = HitTintLogic.DEFAULT_OPACITY;
        this.draftTargetMode = HitTintConfig.TargetMode.ALL;
        this.draftTintSelf = true;
        this.draftTintArmor = false;
        this.enabledBtn.setMessage(this.enabledLabel());
        this.targetBtn.setMessage(this.targetLabel());
        this.tintSelfBtn.setMessage(this.tintSelfLabel());
        this.tintArmorBtn.setMessage(this.tintArmorLabel());
    }

    private void saveAndClose() {
        HitTintConfig cfg = HitTintConfig.getInstance();
        cfg.enabled = this.draftEnabled;
        cfg.hitColor = this.draftColor;
        cfg.opacity = this.draftOpacity;
        cfg.targetMode = this.draftTargetMode;
        cfg.tintSelf = this.draftTintSelf;
        cfg.tintArmor = this.draftTintArmor;
        HitTintConfig.save();
        this.closeAction.run();
    }

    private Component enabledLabel() {
        return Component.translatable("text.autoconfig.hittint.option.enabled")
            .append(": ")
            .append(this.draftEnabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private Component targetLabel() {
        String key = "text.autoconfig.hittint.option.targetMode."
            + this.draftTargetMode.name().toLowerCase(java.util.Locale.ROOT);
        return Component.translatable("text.autoconfig.hittint.option.targetMode")
            .append(": ")
            .append(Component.translatable(key));
    }

    private Component tintSelfLabel() {
        return Component.translatable("text.autoconfig.hittint.option.tintSelf")
            .append(": ")
            .append(this.draftTintSelf ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private Component tintArmorLabel() {
        return Component.translatable("text.autoconfig.hittint.option.tintArmor")
            .append(": ")
            .append(this.draftTintArmor ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    private static void drawOutline(DrawSurface s, int x, int y, int w, int h, int color) {
        s.fill(x, y, x + w, y + 1, color);
        s.fill(x, y + h - 1, x + w, y + h, color);
        s.fill(x, y + 1, x + 1, y + h - 1, color);
        s.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static void drawCheckerboard(DrawSurface s, int x, int y, int w, int h, int cell) {
        for (int cy = 0; cy < h; cy += cell) {
            int rh = Math.min(cell, h - cy);
            for (int cx = 0; cx < w; cx += cell) {
                int rw = Math.min(cell, w - cx);
                boolean dark = (((cx / cell) + (cy / cell)) & 1) == 0;
                s.fill(x + cx, y + cy, x + cx + rw, y + cy + rh, dark ? 0xFF3A3A40 : 0xFF5A5A64);
            }
        }
    }
}
