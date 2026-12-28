package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarManoCelebracionPesca(
            float partialTick,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            PlayerRenderState playerRenderState,
            FirstPersonHandsAndItemsRenderState handsState,
            CallbackInfo ci
    ) {
        if (PescaTesorosClientManager.isCinematicActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "applyItemArmTransform", at = @At("TAIL"))
    private void ruleta$animarCanaPescaTesoros(PoseStack poseStack, HumanoidArm arm, float equipProgress, CallbackInfo ci) {
        if (!PescaTesorosClientManager.isActive() || PescaTesorosClientManager.isCinematicActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || arm != mc.player.getMainArm()) {
            return;
        }
        if (!mc.player.getMainHandItem().is(Items.FISHING_ROD)) {
            return;
        }

        float sign = (arm == HumanoidArm.RIGHT) ? 1.0F : -1.0F;
        float tSec = (System.currentTimeMillis() % 60000L) * 0.001F;
        boolean charging = PescaTesorosClientManager.isCharging();
        float whipT = PescaTesorosClientManager.getCastWhipProgress();
        float tugT = PescaTesorosClientManager.getCatchTugProgress();
        boolean reeling = PescaTesorosClientManager.isLocalReeling();
        boolean lineOut = PescaTesorosClientManager.isLocalLineOut();
        boolean stunned = PescaTesorosClientManager.getDisplayedStunTicks() > 0.0F;

        if (stunned) {
            float wobble = Mth.sin(tSec * 16.0F) * 4.0F;
            poseStack.translate(0.0F, -0.06F, 0.01F);
            poseStack.rotateDegrees(Axis.XP, -14.0F);
            poseStack.rotateDegrees(Axis.ZP, sign * (6.0F + wobble));
            return;
        }

        if (charging) {
            float p = PescaTesorosClientManager.getChargePower();
            float jitter = 0.0F;
            if (p > 0.78F) {
                float intensity = (p - 0.78F) / 0.22F;
                jitter = Mth.sin(tSec * 65.0F) * 0.006F * intensity;
            }
            poseStack.translate(sign * 0.02F * p + jitter, 0.04F * p + jitter * 0.5F, 0.08F * p);
            poseStack.rotateDegrees(Axis.XP, 24.0F * p);
            poseStack.rotateDegrees(Axis.ZP, -sign * 4.0F * p);
            return;
        }

        if (whipT > 0.0F) {
            float ease = (float) Math.pow(whipT, 0.65D);
            float whip = Mth.sin(ease * (float) Math.PI);
            poseStack.translate(0.0F, -0.04F * whip, -0.10F * whip);
            poseStack.rotateDegrees(Axis.XP, -26.0F * whip);
            return;
        }

        if (reeling || tugT > 0.0F) {
            float tug = tugT > 0.0F ? Mth.sin(tugT * (float) Math.PI) : 0.0F;
            float vibe = reeling ? Mth.sin(tSec * 36.0F) * 1.8F : 0.0F;
            float lift = reeling ? 0.035F : 0.0F;
            poseStack.translate(0.0F, lift + 0.045F * tug, 0.035F * tug);
            poseStack.rotateDegrees(Axis.XP, (reeling ? 14.0F : 0.0F) + 8.0F * tug + vibe);
            return;
        }

        if (lineOut) {
            poseStack.translate(0.0F, -0.015F, -0.04F);
            poseStack.rotateDegrees(Axis.XP, -6.0F);
            return;
        }

        float swayY = Mth.sin(tSec * 2.2F) * 0.008F;
        float swayX = Mth.sin(tSec * 1.7F) * 1.5F;
        poseStack.translate(0.0F, swayY, 0.0F);
        poseStack.rotateDegrees(Axis.XP, swayX);
    }
}
