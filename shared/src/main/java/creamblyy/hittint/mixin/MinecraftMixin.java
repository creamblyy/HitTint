// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.mixin;

import creamblyy.hittint.OverlayTextureBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Final
    public GameRenderer gameRenderer;

    @Inject(method = "tick", at = @At("TAIL"))
    private void hittint$syncOverlayOnTick(CallbackInfo ci) {
        if (this.gameRenderer != null && this.gameRenderer.overlayTexture() instanceof OverlayTextureBridge bridge) {
            bridge.hittint$syncIfDirty();
        }
    }
}
