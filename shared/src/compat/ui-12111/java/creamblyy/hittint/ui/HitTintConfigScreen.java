// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HitTintConfigScreen extends Screen {
    private final Screen parent;
    private final HitTintConfigController controller;

    public HitTintConfigScreen(Screen parent) {
        super(Component.translatable("text.autoconfig.hittint.title"));
        this.parent = parent;
        this.controller = new HitTintConfigController(() -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        });
    }

    @Override
    protected void init() {
        this.controller.init(this.width, this.height, this.font, this::addRenderableWidget, this::addRenderableWidget);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        this.controller.renderPaletteBackground(wrapSurface(graphics));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.controller.renderForeground(wrapSurface(graphics), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (this.controller.mouseClicked(event.x(), event.y(), event.button())) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.controller.mouseDragged(event.x(), event.y(), event.button())) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.controller.mouseReleased(event.button())) {
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        if (!this.controller.handleEscapeKey() && this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private DrawSurface wrapSurface(GuiGraphics graphics) {
        return new DrawSurface() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int color) {
                graphics.fill(x1, y1, x2, y2, color);
            }

            @Override
            public void drawText(Component text, int x, int y, int color) {
                graphics.drawString(HitTintConfigScreen.this.font, text, x, y, color, true);
            }

            @Override
            public void drawText(String text, int x, int y, int color) {
                graphics.drawString(HitTintConfigScreen.this.font, text, x, y, color, true);
            }

            @Override
            public void drawCenteredText(Component text, int centerX, int y, int color) {
                graphics.drawCenteredString(HitTintConfigScreen.this.font, text, centerX, y, color);
            }
        };
    }
}
