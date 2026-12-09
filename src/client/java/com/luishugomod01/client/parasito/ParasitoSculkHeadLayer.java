package com.luishugomod01.client.parasito;

import com.luishugomod01.client.vidas.VidasRenderStateAccessor;
import com.luishugomod01.entity.ParasitoSculkEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class ParasitoSculkHeadLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private final ParasitoSculkModel parasitoModel;
    private final ParasitoSculkRenderState parasitoState;

    public ParasitoSculkHeadLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.parasitoModel = new ParasitoSculkModel(modelSet.bakeLayer(ParasitoSculkModel.LAYER_LOCATION));
        this.parasitoState = new ParasitoSculkRenderState();
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState avatarState, float yRot, float xRot) {
        if (avatarState.isInvisible || !(avatarState instanceof VidasRenderStateAccessor acc) || !acc.ruleta$hasMountedParasito()) {
            return;
        }
        this.parasitoState.estado = ParasitoSculkEntity.ESTADO_MONTADO;
        this.parasitoState.ageInTicks = avatarState.ageInTicks;
        this.parasitoState.walkAnimationPos = 0.0F;
        this.parasitoState.walkAnimationSpeed = 0.0F;
        this.parasitoState.yRot = 0.0F;
        this.parasitoState.xRot = 0.0F;
        this.parasitoState.isInvisible = false;

        poseStack.pushPose();
        this.getParentModel().head.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.25F, -0.27F);
        poseStack.rotateDegrees(Axis.XP, 90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        poseStack.scale(0.86F, 0.86F, 0.86F);
        poseStack.translate(0.0F, -1.25F, 0.0F);

        collector.submitModel(
                this.parasitoModel,
                this.parasitoState,
                poseStack,
                RenderTypes.entitySolid(ParasitoSculkModel.TEXTURE),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                0
        );

        float pulse = 0.5F + 0.5F * Mth.sin(avatarState.ageInTicks * 0.35F);
        int alpha = (int) Mth.lerp(pulse, 180.0F, 255.0F);
        int tint = (alpha << 24) | 0xFFFFFF;
        collector.submitModel(
                this.parasitoModel,
                this.parasitoState,
                poseStack,
                RenderTypes.eyes(ParasitoSculkModel.EYES_TEXTURE),
                0x00F000F0,
                OverlayTexture.NO_OVERLAY,
                tint,
                null,
                0
        );

        poseStack.popPose();
    }
}
