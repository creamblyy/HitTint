// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"))
    private void hittint$pushArmorOverlay(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        HitTintConfig config = HitTintConfig.getInstance();
        if (config != null && config.enabled && config.tintArmor && state.hasRedOverlay) {
            HitTintRenderContext.setArmorOverlay(LivingEntityRenderer.getOverlayCoords(state, 0.0F));
        } else {
            HitTintRenderContext.clearArmorOverlay();
        }
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("RETURN"))
    private void hittint$popArmorOverlay(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        HitTintRenderContext.clearArmorOverlay();
    }
}
