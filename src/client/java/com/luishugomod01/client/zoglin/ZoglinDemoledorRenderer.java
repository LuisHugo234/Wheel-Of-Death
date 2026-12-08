package com.luishugomod01.client.zoglin;

import com.luishugomod01.entity.ZoglinDemoledorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ZoglinDemoledorRenderer extends MobRenderer<ZoglinDemoledorEntity, ZoglinDemoledorRenderState, ZoglinDemoledorModel> {

    public ZoglinDemoledorRenderer(EntityRendererProvider.Context context) {
        super(context, new ZoglinDemoledorModel(context.bakeLayer(ZoglinDemoledorModel.LAYER_LOCATION)), 1.05F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, ZoglinDemoledorRenderState state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                int alpha = 215;
                int green = 48;
                int blue = 44;
                if (state.estado == ZoglinDemoledorEntity.ESTADO_PREPARANDO_CARGA || state.estado == ZoglinDemoledorEntity.ESTADO_CARGANDO) {
                    float pulse = 0.5F + 0.5F * Mth.sin(state.ageInTicks * 0.90F);
                    alpha = (int) Mth.lerp(pulse, 200.0F, 255.0F);
                    green = (int) Mth.lerp(pulse, 42.0F, 94.0F);
                    blue = (int) Mth.lerp(pulse, 42.0F, 58.0F);
                }
                int tint = (alpha << 24) | (255 << 16) | (green << 8) | blue;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(ZoglinDemoledorModel.EYES_TEXTURE),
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
    public ZoglinDemoledorRenderState createRenderState() {
        return new ZoglinDemoledorRenderState();
    }

    @Override
    public void extractRenderState(ZoglinDemoledorEntity entity, ZoglinDemoledorRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.estado = entity.getEstado();
        state.attackAnimTicks = entity.getAttackAnimTicks();
    }

    @Override
    public Identifier getTextureLocation(ZoglinDemoledorRenderState state) {
        return ZoglinDemoledorModel.TEXTURE;
    }
}
