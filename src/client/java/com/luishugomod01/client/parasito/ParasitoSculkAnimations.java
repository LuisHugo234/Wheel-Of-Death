package com.luishugomod01.client.parasito;

import com.luishugomod01.entity.ParasitoSculkEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public final class ParasitoSculkAnimations {

    private ParasitoSculkAnimations() {
    }

    public static void apply(
            ParasitoSculkRenderState state,
            ModelPart bodyFront,
            ModelPart bodyMid,
            ModelPart bodyRear,
            ModelPart tailTip,
            ModelPart head,
            ModelPart leftTendril,
            ModelPart rightTendril,
            ModelPart leftJawUpper,
            ModelPart rightJawUpper,
            ModelPart leftJawLower,
            ModelPart rightJawLower,
            ModelPart leftLeg1,
            ModelPart leftLeg1Lower,
            ModelPart rightLeg1,
            ModelPart rightLeg1Lower,
            ModelPart leftLeg2,
            ModelPart leftLeg2Lower,
            ModelPart rightLeg2,
            ModelPart rightLeg2Lower,
            ModelPart leftLeg3,
            ModelPart leftLeg3Lower,
            ModelPart rightLeg3,
            ModelPart rightLeg3Lower
    ) {
        float t = state.ageInTicks;

        leftTendril.xRot = 0.4363F + Mth.sin(t * 0.45F) * 0.14F;
        rightTendril.xRot = 0.4363F - Mth.sin(t * 0.45F) * 0.14F;

        if (state.estado == ParasitoSculkEntity.ESTADO_MONTADO) {
            float pulse = Mth.sin(t * 0.45F);
            bodyFront.y += pulse * 0.28F;
            bodyMid.xRot = -0.28F + pulse * 0.10F;
            bodyRear.xRot = -0.32F + pulse * 0.12F;
            tailTip.xRot = -0.24F + Mth.cos(t * 0.45F) * 0.16F;

            leftTendril.xRot = 0.55F + Mth.sin(t * 0.65F) * 0.22F;
            rightTendril.xRot = 0.55F - Mth.sin(t * 0.65F) * 0.22F;

            leftLeg1.yRot = 0.26F;
            leftLeg1.zRot = -0.88F;
            leftLeg1Lower.zRot = -0.78F;
            rightLeg1.yRot = -0.26F;
            rightLeg1.zRot = 0.88F;
            rightLeg1Lower.zRot = 0.78F;

            leftLeg2.yRot = 0.16F;
            leftLeg2.zRot = -0.92F;
            leftLeg2Lower.zRot = -0.82F;
            rightLeg2.yRot = -0.16F;
            rightLeg2.zRot = 0.92F;
            rightLeg2Lower.zRot = 0.82F;

            leftLeg3.yRot = -0.12F;
            leftLeg3.zRot = -0.86F;
            leftLeg3Lower.zRot = -0.76F;
            rightLeg3.yRot = 0.12F;
            rightLeg3.zRot = 0.86F;
            rightLeg3Lower.zRot = 0.76F;

            float bite = 0.5F + 0.5F * Mth.sin(t * 0.55F);
            leftJawUpper.yRot = -0.18F - bite * 0.18F;
            rightJawUpper.yRot = 0.18F + bite * 0.18F;
            leftJawLower.yRot = -0.18F - bite * 0.18F;
            rightJawLower.yRot = 0.18F + bite * 0.18F;
            return;
        }

        if (state.estado == ParasitoSculkEntity.ESTADO_SALTANDO) {
            bodyFront.xRot = -0.28F;
            bodyMid.xRot = 0.18F;
            bodyRear.xRot = 0.22F;
            leftJawUpper.xRot = -0.62F;
            rightJawUpper.xRot = -0.62F;
            leftJawLower.xRot = 0.62F;
            rightJawLower.xRot = 0.62F;
            leftJawUpper.yRot = -0.50F;
            rightJawUpper.yRot = 0.50F;
            leftJawLower.yRot = -0.50F;
            rightJawLower.yRot = 0.50F;
            return;
        }

        float walkSpeed = (state.estado == ParasitoSculkEntity.ESTADO_HUYENDO) ? 1.15F : 0.75F;
        float walkAmp = Math.min(1.0F, state.walkAnimationSpeed * 1.4F);
        float wp = state.walkAnimationPos * walkSpeed;

        leftLeg1.yRot = Mth.sin(wp) * 0.45F * walkAmp;
        rightLeg1.yRot = -Mth.sin(wp) * 0.45F * walkAmp;
        leftLeg2.yRot = -Mth.sin(wp) * 0.45F * walkAmp;
        rightLeg2.yRot = Mth.sin(wp) * 0.45F * walkAmp;
        leftLeg3.yRot = Mth.sin(wp) * 0.45F * walkAmp;
        rightLeg3.yRot = -Mth.sin(wp) * 0.45F * walkAmp;

        leftLeg1.zRot = Mth.cos(wp) * 0.18F * walkAmp;
        rightLeg1.zRot = -Mth.cos(wp) * 0.18F * walkAmp;
        leftLeg2.zRot = -Mth.cos(wp) * 0.18F * walkAmp;
        rightLeg2.zRot = Mth.cos(wp) * 0.18F * walkAmp;
        leftLeg3.zRot = Mth.cos(wp) * 0.18F * walkAmp;
        rightLeg3.zRot = -Mth.cos(wp) * 0.18F * walkAmp;

        bodyMid.yRot = Mth.sin(t * 0.18F) * 0.08F;
        bodyRear.yRot = Mth.sin(t * 0.18F - 0.8F) * 0.12F;
        tailTip.yRot = Mth.sin(t * 0.18F - 1.6F) * 0.18F;

        head.yRot = state.yRot * ((float) Math.PI / 180.0F) * 0.45F;
        head.xRot = state.xRot * ((float) Math.PI / 180.0F) * 0.45F;
    }
}
