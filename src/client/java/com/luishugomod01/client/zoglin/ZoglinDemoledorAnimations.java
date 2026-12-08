package com.luishugomod01.client.zoglin;

import com.luishugomod01.entity.ZoglinDemoledorEntity;
import net.minecraft.util.Mth;

public final class ZoglinDemoledorAnimations {

    private static final float BASE_HEAD_XROT = 0.4887F;
    private static final float BASE_EAR_ZROT = 0.6500F;

    private ZoglinDemoledorAnimations() {
    }

    public static void apply(ZoglinDemoledorModel model, ZoglinDemoledorRenderState state) {
        float walkPos = state.walkAnimationPos;
        float walkSpeed = state.walkAnimationSpeed;
        float legSwing = Mth.cos(walkPos * 0.6662F) * 0.75F * walkSpeed;

        model.body.y = 10.0F + Math.abs(Mth.sin(walkPos * 0.6662F)) * 0.9F * walkSpeed;
        model.body.xRot = Mth.sin(walkPos * 1.3324F) * 0.05F * walkSpeed;
        model.body.zRot = Mth.cos(walkPos * 0.6662F) * 0.04F * walkSpeed;

        model.head.yRot = state.yRot * ((float) Math.PI / 180.0F) * 0.55F;
        model.head.xRot = BASE_HEAD_XROT + state.xRot * ((float) Math.PI / 180.0F) * 0.4F;
        model.head.zRot = 0.0F;

        model.frontLeftLeg.xRot = legSwing;
        model.frontRightLeg.xRot = -legSwing;
        model.backLeftLeg.xRot = -legSwing;
        model.backRightLeg.xRot = legSwing;

        float earFlap = Mth.clamp(
                Mth.cos(walkPos * 0.6662F) * 0.14F * walkSpeed + Mth.sin(state.ageInTicks * 0.14F) * 0.05F,
                -0.14F,
                0.14F
        );
        model.leftEar.zRot = BASE_EAR_ZROT + earFlap;
        model.rightEar.zRot = -BASE_EAR_ZROT - earFlap;
        model.tail.xRot = -0.4363F + Mth.sin(state.ageInTicks * 0.16F) * 0.08F;

        if (state.estado == ZoglinDemoledorEntity.ESTADO_PREPARANDO_CARGA) {
            float tremble = Mth.sin(state.ageInTicks * 2.1F) * 0.045F;
            float scrape = Mth.sin(state.ageInTicks * 1.45F) * 0.75F;
            float earTremor = Mth.sin(state.ageInTicks * 1.45F) * 0.12F;
            model.body.y = 11.2F;
            model.body.xRot = 0.16F;
            model.body.zRot = tremble;
            model.head.xRot = BASE_HEAD_XROT + 0.32F;
            model.head.yRot = tremble * 0.5F;
            model.frontRightLeg.xRot = -0.35F + scrape;
            model.frontLeftLeg.xRot = 0.18F;
            model.backLeftLeg.xRot = -0.15F;
            model.backRightLeg.xRot = -0.15F;
            model.leftEar.zRot = BASE_EAR_ZROT + 0.10F + earTremor;
            model.rightEar.zRot = -BASE_EAR_ZROT - 0.10F - earTremor;
        } else if (state.estado == ZoglinDemoledorEntity.ESTADO_CARGANDO) {
            float gallop = Mth.cos(state.ageInTicks * 1.05F) * 0.95F;
            float earGallop = Mth.sin(state.ageInTicks * 1.05F) * 0.14F;
            model.body.y = 10.4F + Math.abs(Mth.sin(state.ageInTicks * 1.05F)) * 0.85F;
            model.body.xRot = 0.11F + Mth.sin(state.ageInTicks * 1.05F) * 0.08F;
            model.head.xRot = BASE_HEAD_XROT + 0.36F;
            model.head.yRot = 0.0F;
            model.frontLeftLeg.xRot = gallop;
            model.frontRightLeg.xRot = gallop * 0.92F;
            model.backLeftLeg.xRot = -gallop;
            model.backRightLeg.xRot = -gallop * 0.92F;
            model.leftEar.zRot = BASE_EAR_ZROT + earGallop;
            model.rightEar.zRot = -BASE_EAR_ZROT - earGallop;
        }

        if (state.attackAnimTicks > 0) {
            float progress = Mth.clamp(1.0F - (state.attackAnimTicks / 12.0F), 0.0F, 1.0F);
            if (progress < 0.25F) {
                float dip = progress / 0.25F;
                model.head.xRot += dip * 0.22F;
            } else {
                float t = (progress - 0.25F) / 0.75F;
                float whip = Mth.sin(t * (float) Math.PI);
                model.head.xRot -= whip * 0.85F;
                model.body.xRot -= whip * 0.14F;
            }
        }
    }
}
