// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.mixin;

import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getOverlayCoords", at = @At("RETURN"), cancellable = true)
    private static void hittint$filterOverlayTarget(LivingEntityRenderState state, float u, CallbackInfoReturnable<Integer> cir) {
        if (!state.hasRedOverlay) {
            return;
        }
        HitTintConfig config = HitTintConfig.getInstance();
        Minecraft mc = Minecraft.getInstance();
        boolean isPlayer = state instanceof PlayerRenderState;
        boolean isSelf = isPlayer && mc != null && mc.player != null && ((PlayerRenderState) state).id == mc.player.getId();
        if (!HitTintLogic.shouldApplyCustomTint(config, isPlayer, isSelf)) {
            cir.setReturnValue(HitTintLogic.replaceOverlayV(cir.getReturnValueI(), HitTintLogic.VANILLA_OVERLAY_V));
        }
    }
}
