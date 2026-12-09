package com.luishugomod01.client.gui;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ParasitoSculkMaskOverlay implements HudElement {

    private static final Identifier MASK_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_overlay.png");
    private static final Identifier GLOW_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_overlay_glow.png");
    private static final Identifier CLAW_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_claw.png");
    private static final Identifier CLAW_GLOW_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_claw_glow.png");
    private static final Identifier CLAW_RIGHT_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_claw_right.png");
    private static final Identifier CLAW_GLOW_RIGHT_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_claw_glow_right.png");
    private static final Identifier TENDRIL_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_tendril.png");
    private static final Identifier TENDRIL_RIGHT_TEXTURE = Ruleta_Hardcore.id("textures/gui/parasito_sculk_tendril_right.png");

    private static final float[] CLAW_Y_FRACS = new float[] { 0.22F, 0.46F, 0.68F, 0.26F, 0.50F, 0.71F };
    private static final float[] CLAW_BASE_ANGLES = new float[] { 14.0F, 0.0F, -16.0F, 12.0F, -2.0F, -14.0F };

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!ParasitoSculkClientState.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float partial = deltaTracker.getGameTimeDeltaPartialTick(true);
        float time = ParasitoSculkClientState.getPulseTicks() + partial;
        float sinBeat = Math.max(0.0F, Mth.sin(time * Mth.PI / 10.0F));
        float heartbeat = sinBeat * sinBeat * sinBeat * sinBeat;

        int errTicks = ParasitoSculkClientState.getErrorFlashTicks();
        int okTicks = ParasitoSculkClientState.getSuccessFlashTicks();
        float recoil = okTicks > 0 ? (okTicks / 8.0F) : 0.0F;

        float breathe = 1.01F + 0.01F * Mth.sin(time * 0.14F);
        float shakeX = errTicks > 0 ? ((errTicks % 2 == 0) ? 2.0F : -2.0F) : 0.0F;
        float shakeY = errTicks > 0 ? ((errTicks % 3 == 0) ? 1.5F : -1.5F) : 0.0F;

        extractor.pose().pushMatrix();
        extractor.pose().translate(sw / 2.0F + shakeX, sh / 2.0F + shakeY);
        extractor.pose().scale(breathe, breathe);
        extractor.pose().translate(-sw / 2.0F, -sh / 2.0F);

        extractor.blit(
                RenderPipelines.GUI_TEXTURED,
                MASK_TEXTURE,
                0, 0,
                0.0F, 0.0F,
                sw, sh,
                sw, sh,
                0xFFFFFFFF
        );

        float glowAlpha = Mth.lerp(heartbeat, 0.45F, 1.0F);
        int glowA = Math.clamp(Math.round(glowAlpha * 255.0F), 0, 255);
        int glowTint = errTicks > 0 ? 0xFFFF2E40 : ((glowA << 24) | 0xFFFFFF);

        extractor.blit(
                RenderPipelines.GUI_TEXTURED,
                GLOW_TEXTURE,
                0, 0,
                0.0F, 0.0F,
                sw, sh,
                sw, sh,
                glowTint
        );

        extractor.pose().popMatrix();

        int clawW = Math.max(36, Math.round(sw * 0.24F));
        int clawH = Math.max(18, Math.round(clawW * 0.5F));

        for (int i = 0; i < 6; i++) {
            boolean isRight = i >= 3;
            int sideIdx = i % 3;
            float swayDeg = Mth.sin(time * 0.14F + i * 1.35F) * 6.5F + Mth.sin(time * 0.43F + i * 2.1F) * 2.2F;
            float openDir = (sideIdx == 0) ? -1.0F : ((sideIdx == 2) ? 1.0F : 0.4F);
            float openDeg = openDir * recoil * 11.0F;
            float jitterDeg = errTicks > 0 ? Mth.sin(time * 2.6F + i * 1.7F) * 5.0F : 0.0F;
            float rotRad = (CLAW_BASE_ANGLES[i] + swayDeg + openDeg + jitterDeg) * Mth.DEG_TO_RAD;
            float reach = -6.0F + heartbeat * 7.0F - recoil * 13.0F + (errTicks > 0 ? 10.0F : 0.0F);
            float jitterY = errTicks > 0 ? Mth.cos(time * 3.1F + i) * 2.0F : 0.0F;

            extractor.pose().pushMatrix();
            if (isRight) {
                extractor.pose().translate(sw - reach, sh * CLAW_Y_FRACS[i] + jitterY);
                extractor.pose().rotate(-rotRad);
            } else {
                extractor.pose().translate(reach, sh * CLAW_Y_FRACS[i] + jitterY);
                extractor.pose().rotate(rotRad);
            }

            int drawX = isRight ? -clawW : 0;
            Identifier clawTex = isRight ? CLAW_RIGHT_TEXTURE : CLAW_TEXTURE;
            Identifier clawGlowTex = isRight ? CLAW_GLOW_RIGHT_TEXTURE : CLAW_GLOW_TEXTURE;

            extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    clawTex,
                    drawX, -clawH / 2,
                    0.0F, 0.0F,
                    clawW, clawH,
                    clawW, clawH,
                    0xFFFFFFFF
            );

            extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    clawGlowTex,
                    drawX, -clawH / 2,
                    0.0F, 0.0F,
                    clawW, clawH,
                    clawW, clawH,
                    glowTint
            );

            extractor.pose().popMatrix();
        }

        int tendrilW = Math.max(24, Math.round(sw * 0.14F));
        int tendrilH = Math.max(15, Math.round(tendrilW * 0.625F));
        int tendrilTint = errTicks > 0 ? 0xFFFF6677 : 0xFFFFFFFF;

        for (int side = 0; side < 2; side++) {
            boolean isRight = side == 1;
            float tendrilRot = Mth.sin(time * 0.11F + side * 1.8F) * 6.0F * Mth.DEG_TO_RAD;
            float tendrilShift = -recoil * 4.0F + heartbeat * 2.0F;

            extractor.pose().pushMatrix();
            if (isRight) {
                extractor.pose().translate(sw - tendrilShift, tendrilShift * 0.5F);
                extractor.pose().rotate(-tendrilRot);
            } else {
                extractor.pose().translate(tendrilShift, tendrilShift * 0.5F);
                extractor.pose().rotate(tendrilRot);
            }

            extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    isRight ? TENDRIL_RIGHT_TEXTURE : TENDRIL_TEXTURE,
                    isRight ? -tendrilW : 0, 0,
                    0.0F, 0.0F,
                    tendrilW, tendrilH,
                    tendrilW, tendrilH,
                    tendrilTint
            );

            extractor.pose().popMatrix();
        }
    }
}
