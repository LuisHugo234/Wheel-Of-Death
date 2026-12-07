package com.luishugomod01.client.bleaze;

import com.luishugomod01.entity.BleazeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BleazeRenderer extends MobRenderer<BleazeEntity, BleazeRenderState, BleazeModel> {

    public BleazeRenderer(EntityRendererProvider.Context context) {
        super(context, new BleazeModel(context.bakeLayer(BleazeModel.LAYER_LOCATION)), 0.4F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, BleazeRenderState state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                float wave = 0.5F + 0.5F * Mth.sin(state.ageInTicks * (state.isCharging ? 0.48F : 0.12F));
                float alphaNorm = state.isCharging ? 1.0F : Mth.lerp(wave, 0.55F, 0.92F);
                int r = (int) Mth.lerp(alphaNorm, 175.0F, 240.0F);
                int g = 255;
                int b = 255;
                int a = (int) Mth.clamp(alphaNorm * 255.0F, 140.0F, 255.0F);
                int tint = (a << 24) | (r << 16) | (g << 8) | b;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(BleazeModel.EYES_TEXTURE),
                        0x00F000F0,
                        OverlayTexture.NO_OVERLAY,
                        tint,
                        null,
                        0
                );
            }
        });
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, BleazeRenderState state, float yRot, float xRot) {
                if (state.isInvisible || (!state.isCharging && state.chargeProgress <= 0.0F)) {
                    return;
                }
                float chargeAlpha = Mth.clamp(state.chargeProgress, 0.0F, 1.0F);
                int a = (int) Mth.clamp(chargeAlpha * 255.0F, 0.0F, 255.0F);
                if (a <= 0) {
                    return;
                }
                int tint = (a << 24) | (216 << 16) | (250 << 8) | 255;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(BleazeModel.CHARGE_GLOW_TEXTURE),
                        0x00F000F0,
                        OverlayTexture.NO_OVERLAY,
                        tint,
                        null,
                        0
                );
            }
        });
    }

    @Override
    public BleazeRenderState createRenderState() {
        return new BleazeRenderState();
    }

    @Override
    public void extractRenderState(BleazeEntity entity, BleazeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.chargeAnimationState.copyFrom(entity.chargeAnimationState);
        state.isCharging = entity.isCharging();
        state.chargeProgress = entity.isCharging() ? Math.min(1.0F, entity.getChargeTicks() / 30.0F) : 0.0F;
    }

    @Override
    public Identifier getTextureLocation(BleazeRenderState state) {
        return BleazeModel.TEXTURE;
    }
}
