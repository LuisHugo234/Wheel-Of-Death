package com.luishugomod01.client.parasito;

import com.luishugomod01.entity.ParasitoSculkEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ParasitoSculkRenderer extends MobRenderer<ParasitoSculkEntity, ParasitoSculkRenderState, ParasitoSculkModel> {

    public ParasitoSculkRenderer(EntityRendererProvider.Context context) {
        super(context, new ParasitoSculkModel(context.bakeLayer(ParasitoSculkModel.LAYER_LOCATION)), 0.45F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, ParasitoSculkRenderState state, float yRot, float xRot) {
                if (state.isInvisible || state.ocultarPorPrimeraPersona) {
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
        if (state.ocultarPorPrimeraPersona) {
            return;
        }
        if (state.estado == ParasitoSculkEntity.ESTADO_MONTADO) {
            poseStack.pushPose();
            poseStack.translate(state.renderOffsetX, state.renderOffsetY, state.renderOffsetZ);
            super.submit(state, poseStack, collector, cameraRenderState);
            poseStack.popPose();
        } else {
            super.submit(state, poseStack, collector, cameraRenderState);
        }
    }

    @Override
    protected void setupRotations(ParasitoSculkRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        if (state.estado == ParasitoSculkEntity.ESTADO_MONTADO) {
            poseStack.translate(0.0F, 0.25F, 0.0F);
            poseStack.rotateDegrees(Axis.XP, 90.0F);
            poseStack.translate(0.0F, -0.25F, 0.0F);
        }
    }

    @Override
    public ParasitoSculkRenderState createRenderState() {
        return new ParasitoSculkRenderState();
    }

    @Override
    public void extractRenderState(ParasitoSculkEntity entity, ParasitoSculkRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.estado = entity.getEstado();
        state.ocultarPorPrimeraPersona = false;
        state.renderOffsetX = 0.0;
        state.renderOffsetY = 0.0;
        state.renderOffsetZ = 0.0;

        if (state.estado == ParasitoSculkEntity.ESTADO_MONTADO && entity.getHostEntityId() != -1) {
            Entity hostEnt = entity.level().getEntity(entity.getHostEntityId());
            if (hostEnt instanceof LivingEntity host) {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && host == mc.player && mc.options.getCameraType().isFirstPerson()) {
                    state.ocultarPorPrimeraPersona = true;
                    return;
                }
                Vec3 hostPos = host.getPosition(partialTicks);
                float headYaw = Mth.rotLerp(partialTicks, host.yHeadRotO, host.yHeadRot);
                double rad = Math.toRadians(headYaw);
                double fx = -Math.sin(rad);
                double fz = Math.cos(rad);
                double desiredX = hostPos.x + fx * 0.36;
                double desiredY = hostPos.y + host.getEyeHeight() - 0.34;
                double desiredZ = hostPos.z + fz * 0.36;
                Vec3 entPos = entity.getPosition(partialTicks);
                state.renderOffsetX = desiredX - entPos.x;
                state.renderOffsetY = desiredY - entPos.y;
                state.renderOffsetZ = desiredZ - entPos.z;
                state.hostHeadYaw = headYaw;
                state.bodyRot = headYaw + 180.0F;
                state.yRot = 0.0F;
            }
        }
    }

    @Override
    public Identifier getTextureLocation(ParasitoSculkRenderState state) {
        return ParasitoSculkModel.TEXTURE;
    }
}
