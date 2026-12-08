package com.luishugomod01.client.delfin;

import com.luishugomod01.entity.DelfinTorpedoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class DelfinTorpedoRenderer extends MobRenderer<DelfinTorpedoEntity, DelfinTorpedoRenderState, DelfinTorpedoModel> {

    public DelfinTorpedoRenderer(EntityRendererProvider.Context context) {
        super(context, new DelfinTorpedoModel(context.bakeLayer(DelfinTorpedoModel.LAYER_LOCATION)), 0.45F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, DelfinTorpedoRenderState state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(DelfinTorpedoModel.EYES_TEXTURE),
                        0x00F000F0,
                        OverlayTexture.NO_OVERLAY,
                        0xE0FF6038,
                        null,
                        0
                );
            }
        });
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, DelfinTorpedoRenderState state, float yRot, float xRot) {
                if (state.isInvisible || state.estado == DelfinTorpedoEntity.ESTADO_PATRULLA) {
                    return;
                }
                int alpha;
                if (state.estado == DelfinTorpedoEntity.ESTADO_LANZADO) {
                    alpha = 255;
                } else {
                    float strobe = 0.5F + 0.5F * Mth.sin(state.ageInTicks * 1.55F);
                    alpha = strobe > 0.40F ? 255 : 40;
                }
                int tint = (alpha << 24) | (255 << 16) | (75 << 8) | 35;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(DelfinTorpedoModel.ARMED_GLOW_TEXTURE),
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
    public DelfinTorpedoRenderState createRenderState() {
        return new DelfinTorpedoRenderState();
    }

    @Override
    public void extractRenderState(DelfinTorpedoEntity entity, DelfinTorpedoRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.estado = entity.getEstado();
        state.bodyPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
    }

    @Override
    public Identifier getTextureLocation(DelfinTorpedoRenderState state) {
        return DelfinTorpedoModel.TEXTURE;
    }
}
