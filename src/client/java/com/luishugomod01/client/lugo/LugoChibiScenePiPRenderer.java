package com.luishugomod01.client.lugo;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class LugoChibiScenePiPRenderer extends PictureInPictureRenderer<LugoChibiScenePiPRenderState> {

    @Override
    public Class<LugoChibiScenePiPRenderState> getRenderStateClass() {
        return LugoChibiScenePiPRenderState.class;
    }

    @Override
    protected String getTextureLabel() {
        return "momento_lugo_chibi_scene";
    }

    @Override
    protected boolean textureIsReadyToBlit(LugoChibiScenePiPRenderState state) {
        return false;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height * 0.5F;
    }

    @Override
    protected void renderToTexture(
            LugoChibiScenePiPRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector
    ) {
        LugoBbModel model = MomentoLugoAnuncioClientManager.getBbModel();
        if (model == null || state.entries() == null || state.entries().isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gameRenderer != null) {
            mc.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        }

        float halfW = (state.x1() - state.x0()) * 0.5F;
        float halfH = (state.y1() - state.y0()) * 0.5F;

        for (LugoChibiScenePiPRenderState.ChibiDrawEntry entry : state.entries()) {
            float s = entry.scalePxPerBlock();
            float sz = Math.min(s, 80.0F);
            poseStack.pushPose();
            poseStack.translate(entry.screenX() - halfW, entry.screenY() - halfH, entry.zDepth());
            poseStack.scale(s, s, sz);
            poseStack.rotateDegrees(Axis.ZP, entry.zRollDeg());
            poseStack.rotateDegrees(Axis.YP, entry.rotYDeg());
            collector.submitCustomGeometry(
                    poseStack,
                    RenderTypes.entityCutout(entry.skinTexture()),
                    (pose, vc) -> model.render(
                            pose,
                            vc,
                            entry.animTimeSec(),
                            entry.argbTint(),
                            15728880,
                            OverlayTexture.NO_OVERLAY,
                            false
                    )
            );
            if ((entry.washArgb() >>> 24) > 2) {
                poseStack.pushPose();
                poseStack.scale(1.006F, 1.006F, 1.006F);
                collector.submitCustomGeometry(
                        poseStack,
                        RenderTypes.eyes(MomentoLugoAnuncioClientManager.getWhiteTexture()),
                        (pose, vc) -> model.render(
                                pose,
                                vc,
                                entry.animTimeSec(),
                                entry.washArgb(),
                                15728880,
                                OverlayTexture.NO_OVERLAY,
                                true
                        )
                );
                poseStack.popPose();
            }
            poseStack.popPose();
        }
    }
}
