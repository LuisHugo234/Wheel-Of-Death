package com.luishugomod01.client.parasito;

import com.luishugomod01.entity.ParasitoSculkEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ParasitoSculkRenderer extends MobRenderer<ParasitoSculkEntity, ParasitoSculkRenderState, ParasitoSculkModel> {

    public ParasitoSculkRenderer(EntityRendererProvider.Context context) {
        super(context, new ParasitoSculkModel(context.bakeLayer(ParasitoSculkModel.LAYER_LOCATION)), 0.45F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, ParasitoSculkRenderState state, float yRot, float xRot) {
                if (state.isInvisible || state.ocultarPorMontura) {
                    return;
                }
                float speed = (state.estado == ParasitoSculkEntity.ESTADO_MONTADO) ? 0.35F : 0.14F;
                float pulse = 0.5F + 0.5F * Mth.sin(state.ageInTicks * speed);
                int alpha = (state.estado == ParasitoSculkEntity.ESTADO_MONTADO)
                        ? (int) Mth.lerp(pulse, 180.0F, 255.0F)
                        : (int) Mth.lerp(pulse, 195.0F, 240.0F);
                int tint = (alpha << 24) | 0xFFFFFF;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(ParasitoSculkModel.EYES_TEXTURE),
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
    public void submit(ParasitoSculkRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        if (state.ocultarPorMontura) {
            return;
        }
        super.submit(state, poseStack, collector, cameraRenderState);
    }

    @Override
    public ParasitoSculkRenderState createRenderState() {
        return new ParasitoSculkRenderState();
    }

    @Override
    public void extractRenderState(ParasitoSculkEntity entity, ParasitoSculkRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.estado = entity.getEstado();
        boolean mountedOnValidHost = state.estado == ParasitoSculkEntity.ESTADO_MONTADO
                && entity.getHostEntityId() != -1
                && entity.level().getEntity(entity.getHostEntityId()) != null;
        state.ocultarPorMontura = mountedOnValidHost;
        state.shadowRadius = mountedOnValidHost ? 0.0F : 0.45F;
    }

    @Override
    public Identifier getTextureLocation(ParasitoSculkRenderState state) {
        return ParasitoSculkModel.TEXTURE;
    }
}
