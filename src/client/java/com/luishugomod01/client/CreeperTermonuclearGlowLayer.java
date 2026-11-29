package com.luishugomod01.client;

import com.luishugomod01.client.creeper.CreeperTermonuclearModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class CreeperTermonuclearGlowLayer extends RenderLayer<CreeperRenderState, CreeperModel> {

    private final CreeperTermonuclearModel glowModel;

    public CreeperTermonuclearGlowLayer(RenderLayerParent<CreeperRenderState, CreeperModel> parent) {
        super(parent);
        this.glowModel = new CreeperTermonuclearModel(CreeperTermonuclearModel.createBodyLayer().bakeRoot());
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CreeperRenderState state, float yRot, float xRot) {
        if (!(state instanceof CreeperRenderStateAccessor acc) || !acc.ruleta$isTermonuclear()) {
            return;
        }
        int temp = acc.ruleta$getTemperaturaTermonuclear();
        float heat = Mth.clamp(temp / 100.0F, 0.0F, 1.0F);
        float age = acc.ruleta$getAgeInTicks() > 0.0F ? acc.ruleta$getAgeInTicks() : state.ageInTicks;

        int r, g, b, a;
        if (heat >= 0.85F) {
            // 85-100%: Flash crítico Rojo Intenso <-> Blanco Incandescente
            boolean flash = Mth.sin(age * 1.85F) > 0.0F;
            r = 255;
            g = flash ? 248 : 42;
            b = flash ? 232 : 24;
            a = 255;
        } else if (heat >= 0.50F) {
            // 50-85%: Transición de Verde Uranio -> Naranja Fundido -> Rojo Caliente
            float t = (heat - 0.50F) / 0.35F;
            if (t < 0.5F) {
                float u = t * 2.0F;
                r = (int) Mth.lerp(u, 86.0F, 255.0F);
                g = (int) Mth.lerp(u, 245.0F, 138.0F);
                b = (int) Mth.lerp(u, 76.0F, 30.0F);
            } else {
                float u = (t - 0.5F) * 2.0F;
                r = 255;
                g = (int) Mth.lerp(u, 138.0F, 64.0F);
                b = (int) Mth.lerp(u, 30.0F, 20.0F);
            }
            a = (int) Mth.lerp(t, 210.0F, 255.0F);
        } else {
            // 0-50%: Verde Radiactivo Uranio con pulso respiratorio
            float pulse = 0.78F + 0.22F * Mth.sin(age * 0.22F);
            r = 77;
            g = 255;
            b = 59;
            a = (int) Mth.clamp((155.0F + heat * 120.0F) * pulse, 120.0F, 225.0F);
        }
        int tint = (a << 24) | (r << 16) | (g << 8) | b;

        this.glowModel.setupAnim(state);
        collector.submitModel(
                this.glowModel,
                state,
                poseStack,
                RenderTypes.eyes(CreeperTermonuclearModel.GLOW_TEXTURE),
                0x00F000F0,
                OverlayTexture.NO_OVERLAY,
                tint,
                null,
                0
        );
    }
}
