// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.logic;

public final class HitTintRenderContext {
    private static final int NO_ACTIVE_OVERLAY = -1;
    private static final ThreadLocal<Integer> ARMOR_OVERLAY = ThreadLocal.withInitial(() -> NO_ACTIVE_OVERLAY);

    private HitTintRenderContext() {
    }

    public static void setArmorOverlay(int overlayCoords) {
        ARMOR_OVERLAY.set(overlayCoords);
    }

    public static void clearArmorOverlay() {
        ARMOR_OVERLAY.remove();
    }

    public static int resolveArmorOverlay(int defaultNoOverlay) {
        int active = ARMOR_OVERLAY.get();
        return active != NO_ACTIVE_OVERLAY ? active : defaultNoOverlay;
    }
}
