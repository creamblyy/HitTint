// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import creamblyy.hittint.OverlayTextureBridge;
import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintLogic;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayTexture.class)
public abstract class OverlayTextureMixin implements OverlayTextureBridge {
    @Shadow
    @Final
    private DynamicTexture texture;

    @Unique
    private long hittint$appliedRevision = -1L;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void hittint$applyInitialTint(CallbackInfo ci) {
        this.hittint$syncIfDirty();
    }

    @Override
    public void hittint$syncIfDirty() {
        long current = HitTintConfig.getRevision();
        if (current == this.hittint$appliedRevision) {
            return;
        }
        NativeImage pixels = this.texture.getPixels();
        if (pixels == null) {
            return;
        }
        int customArgb = HitTintLogic.resolveCustomPixelARGB(HitTintConfig.getInstance());
        for (int y = 0; y < 8; y++) {
            int pixel = (y <= 1) ? HitTintLogic.VANILLA_OVERLAY_ARGB : customArgb;
            for (int x = 0; x < 16; x++) {
                pixels.setPixel(x, y, pixel);
            }
        }
        this.texture.upload();
        this.hittint$appliedRevision = current;
    }
}
