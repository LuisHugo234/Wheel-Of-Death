package com.luishugomod01.client.delfin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public final class DelfinTorpedoAnimations {

    private DelfinTorpedoAnimations() {
    }

    public static void apply(
            DelfinTorpedoRenderState state,
            ModelPart body,
            ModelPart tailBase,
            ModelPart tailTip,
            ModelPart leftFin,
            ModelPart rightFin,
            ModelPart propeller
    ) {
        float t = state.ageInTicks;
        body.xRot = state.bodyPitch * ((float) Math.PI / 180.0F);
        body.zRot = 0.0F;

        if (state.estado == 0) {
            float wave1 = Mth.sin(t * 0.26F) * 0.22F;
            float wave2 = Mth.sin(t * 0.26F - 0.85F) * 0.26F;
            tailBase.xRot = wave1;
            tailTip.xRot = wave2;
            float finFlap = Mth.sin(t * 0.26F + 0.4F) * 0.14F;
            leftFin.zRot = 0.3840F + finFlap;
            rightFin.zRot = -0.3840F - finFlap;
            propeller.zRot = t * 0.20F;
        } else if (state.estado == 1) {
            tailBase.xRot = Mth.sin(t * 0.85F) * 0.05F;
            tailTip.xRot = Mth.sin(t * 0.85F) * 0.06F;
            body.zRot = Mth.sin(t * 1.9F) * 0.045F;
            leftFin.zRot = 0.3840F;
            rightFin.zRot = -0.3840F;
            propeller.zRot = t * 0.75F;
        } else {
            tailBase.xRot = 0.0F;
            tailTip.xRot = 0.0F;
            leftFin.zRot = 0.30F;
            rightFin.zRot = -0.30F;
            propeller.zRot = t * 1.65F;
        }
    }
}
