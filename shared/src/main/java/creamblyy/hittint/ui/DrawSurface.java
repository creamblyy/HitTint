// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.ui;

import net.minecraft.network.chat.Component;

public interface DrawSurface {
    void fill(int x1, int y1, int x2, int y2, int color);

    void drawText(Component text, int x, int y, int color);

    void drawText(String text, int x, int y, int color);

    void drawCenteredText(Component text, int centerX, int y, int color);
}
