package com.luishugomod01.client.gui;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.oguh.CalizSangreClientManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class CalizSangreHudOverlay implements HudElement {

    private static final Identifier TEX_FONDO = Ruleta_Hardcore.id("textures/gui/caliz_sangre_fondo.png");
    private static final Identifier TEX_MARCO = Ruleta_Hardcore.id("textures/gui/caliz_sangre_marco.png");
    private static final Identifier TEX_GRIETA = Ruleta_Hardcore.id("textures/gui/caliz_sangre_grieta.png");

    private static final int TEX_W = 64;
    private static final int TEX_H = 84;
    private static final int BASE_OPAQUE_HEIGHT = 83;
    private static final float CENTER_X = 31.5f;
    private static final int CAVITY_TOP_Y = 7;
    private static final int CAVITY_BOT_Y = 43;

    private static final int[] CAVITY_X_MIN = new int[TEX_H];
    private static final int[] CAVITY_X_MAX = new int[TEX_H];

    static {
        for (int y = 0; y < TEX_H; y++) {
            CAVITY_X_MIN[y] = 1;
            CAVITY_X_MAX[y] = 0;
        }
        CAVITY_X_MIN[6] = 14; CAVITY_X_MAX[6] = 49;
        CAVITY_X_MIN[7] = 11; CAVITY_X_MAX[7] = 52;
        CAVITY_X_MIN[8] = 10; CAVITY_X_MAX[8] = 53;
        CAVITY_X_MIN[9] = 11; CAVITY_X_MAX[9] = 52;
        CAVITY_X_MIN[10] = 14; CAVITY_X_MAX[10] = 49;
        CAVITY_X_MIN[11] = 20; CAVITY_X_MAX[11] = 43;
        for (int y = 12; y <= 26; y++) {
            CAVITY_X_MIN[y] = 11;
            CAVITY_X_MAX[y] = 52;
        }
        for (int y = 27; y <= 29; y++) {
            CAVITY_X_MIN[y] = 12;
            CAVITY_X_MAX[y] = 51;
        }
        for (int y = 30; y <= 32; y++) {
            CAVITY_X_MIN[y] = 13;
            CAVITY_X_MAX[y] = 50;
        }
        CAVITY_X_MIN[33] = 14; CAVITY_X_MAX[33] = 49;
        CAVITY_X_MIN[34] = 14; CAVITY_X_MAX[34] = 49;
        CAVITY_X_MIN[35] = 15; CAVITY_X_MAX[35] = 48;
        CAVITY_X_MIN[36] = 16; CAVITY_X_MAX[36] = 47;
        CAVITY_X_MIN[37] = 16; CAVITY_X_MAX[37] = 47;
        CAVITY_X_MIN[38] = 17; CAVITY_X_MAX[38] = 46;
        CAVITY_X_MIN[39] = 18; CAVITY_X_MAX[39] = 45;
        CAVITY_X_MIN[40] = 19; CAVITY_X_MAX[40] = 44;
        CAVITY_X_MIN[41] = 20; CAVITY_X_MAX[41] = 43;
        CAVITY_X_MIN[42] = 21; CAVITY_X_MAX[42] = 42;
        CAVITY_X_MIN[43] = 22; CAVITY_X_MAX[43] = 41;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!CalizSangreClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        int screenW = extractor.guiWidth();
        long now = System.currentTimeMillis();
        float timeSec = (now % 1_000_000L) * 0.001f;
        OguhHudScale scale = OguhHudScale.compute(mc, extractor);

        boolean evap = CalizSangreClientManager.isEvaporando();
        boolean sellado = CalizSangreClientManager.isSellado();
        boolean quebrado = CalizSangreClientManager.isQuebrado();
        float aporte = CalizSangreClientManager.getTuAporte();
        float minPers = CalizSangreClientManager.getMinimoPersonal();
        float fillRatio = Mth.clamp(CalizSangreClientManager.getSmoothFillRatio(), 0.0f, 1.0f);
        boolean cumplePers = aporte >= minPers - 0.001f;

        String alertTag = null;
        if (quebrado) {
            alertTag = "§4-1 CORAZON";
        } else if (sellado && !cumplePers) {
            alertTag = "§4DEUDA";
        } else if (evap && !sellado) {
            alertTag = ((now / 260L) % 2L == 0L) ? "§cDRENANDO" : "§4DRENANDO";
        }

        int offhandOffset = (mc.player.getMainArm() == HumanoidArm.LEFT && !mc.player.getOffhandItem().isEmpty()) ? 28 : 0;
        float nativeHotbarRightX = screenW / 2.0f + 91.0f + offhandOffset;
        float virtualHotbarRightX = scale.toVirtualX(nativeHotbarRightX);
        int shakeX = (evap || quebrado) ? (((now / 65L) % 2L == 0L) ? -1 : 1) : 0;
        int chaliceBaseX = Math.min(scale.virtualW() - TEX_W - 6, Math.round(virtualHotbarRightX) + 10);
        int chaliceX = chaliceBaseX + shakeX;
        int chaliceY = scale.virtualH() - BASE_OPAQUE_HEIGHT;
        int chaliceCenterX = chaliceBaseX + TEX_W / 2;

        extractor.pose().pushMatrix();
        extractor.pose().scale(scale.scaleFactor(), scale.scaleFactor());

        float hitPulse = CalizSangreClientManager.getRubyPulse();
        if (((sellado || fillRatio >= 0.80f) && !quebrado) || (hitPulse > 0.12f && !quebrado)) {
            int haloRgb = sellado ? 0xFFD166 : 0xFF334B;
            float pulse = 0.65f + 0.35f * Mth.sin(timeSec * (sellado ? 4.5f : 7.0f));
            int alpha = Math.round(Math.max(
                    (sellado || fillRatio >= 0.80f) ? 24.0f * pulse : 0.0f,
                    hitPulse * 34.0f
            ));
            drawSoftHalo(extractor, chaliceX + TEX_W / 2, chaliceY + 30, 34, 30, haloRgb, alpha);
        }

        extractor.blit(RenderPipelines.GUI_TEXTURED, TEX_FONDO, chaliceX, chaliceY, 0.0f, 0.0f, TEX_W, TEX_H, TEX_W, TEX_H, TEX_W, TEX_H, 0xFFFFFFFF);

        renderBloodLiquid(extractor, chaliceX, chaliceY, fillRatio, timeSec, evap, sellado, quebrado);

        extractor.blit(RenderPipelines.GUI_TEXTURED, TEX_MARCO, chaliceX, chaliceY, 0.0f, 0.0f, TEX_W, TEX_H, TEX_W, TEX_H, TEX_W, TEX_H, 0xFFFFFFFF);

        if (fillRatio >= 0.95f && !quebrado) {
            renderRimDrips(extractor, chaliceX, chaliceY, timeSec);
        }

        if (hitPulse > 0.08f && !quebrado) {
            int rimFlashA = Mth.clamp(Math.round(hitPulse * 140.0f), 0, 175);
            extractor.fill(chaliceX + 12, chaliceY + 6, chaliceX + 52, chaliceY + 11, (rimFlashA << 24) | 0xFF99A8);
        }

        renderRubyGlow(extractor, chaliceX, chaliceY, fillRatio, timeSec, quebrado);

        if (evap && !sellado && !quebrado) {
            renderEvapSteam(extractor, chaliceX, chaliceY, timeSec);
        }

        if (quebrado) {
            extractor.blit(RenderPipelines.GUI_TEXTURED, TEX_GRIETA, chaliceX, chaliceY, 0.0f, 0.0f, TEX_W, TEX_H, TEX_W, TEX_H, TEX_W, TEX_H, 0xFFFFFFFF);
        }

        if (alertTag != null) {
            extractor.centeredText(mc.font, Component.literal(alertTag), chaliceCenterX, chaliceY - 11, 0xFFFFFFFF);
        }
        extractor.pose().popMatrix();
    }

    private static void drawSoftHalo(GuiGraphicsExtractor extractor, int cx, int cy, int rx, int ry, int rgb, int maxAlpha) {
        if (maxAlpha <= 1) {
            return;
        }
        int rings = 4;
        for (int i = rings; i >= 1; i--) {
            float u = (float) i / rings;
            int a = Math.round(maxAlpha * (1.0f - u * 0.72f) / rings);
            if (a <= 0) {
                continue;
            }
            int hw = Math.round(rx * u);
            int hh = Math.round(ry * u);
            extractor.fill(cx - hw, cy - hh, cx + hw, cy + hh, (a << 24) | (rgb & 0xFFFFFF));
        }
    }

    private static boolean isInnerMouth(int x, int y) {
        float dx = (x - CENTER_X) / 21.6f;
        float dy = (y - 8.0f) / 3.6f;
        return (dx * dx + dy * dy) <= 1.0f;
    }

    private static void renderBloodLiquid(
            GuiGraphicsExtractor extractor,
            int cx,
            int cy,
            float fillRatio,
            float timeSec,
            boolean evap,
            boolean sellado,
            boolean quebrado
    ) {
        if (fillRatio <= 0.005f) {
            return;
        }
        float bounce = CalizSangreClientManager.getBounceOffset();
        float span = CAVITY_BOT_Y - CAVITY_TOP_Y;
        float baseTop = CAVITY_BOT_Y - span * fillRatio + bounce * 0.55f;
        int rubyGlowBoost = (fillRatio >= 0.80f && !quebrado)
                ? Math.round(18.0f * (0.5f + 0.5f * Mth.sin(timeSec * 8.0f)))
                : 0;

        for (int py = CAVITY_TOP_Y; py <= CAVITY_BOT_Y; py++) {
            int x0 = CAVITY_X_MIN[py];
            int x1 = CAVITY_X_MAX[py];
            if (x0 > x1) {
                continue;
            }
            float hw = Math.max(1.0f, (x1 - x0) * 0.5f);
            for (int px = x0; px <= x1; px++) {
                if (py <= 11 && !isInnerMouth(px, py)) {
                    continue;
                }
                float wave = Mth.sin(timeSec * (evap ? 6.5f : 3.2f) + px * 0.34f) * (fillRatio >= 0.99f ? 0.35f : 0.85f);
                float surfaceY = baseTop + wave;
                if (py < surfaceY) {
                    continue;
                }
                float distFromSurface = py - surfaceY;
                float depthRatio = Mth.clamp(distFromSurface / Math.max(1.0f, CAVITY_BOT_Y - baseTop), 0.0f, 1.0f);
                float u = (px - CENTER_X) / hw;
                int col;
                if (distFromSurface < 1.1f) {
                    if (sellado && ((px + Math.round(timeSec * 6.0f)) % 6 == 0)) {
                        col = 0xFFFFE08A;
                    } else if (((px + Math.round(timeSec * 4.0f)) % 5) == 0) {
                        col = 0xFFFF99A3;
                    } else {
                        col = 0xFFFF5C6A;
                    }
                } else if (distFromSurface < 2.4f) {
                    col = 0xFFDE1F33;
                } else if (depthRatio < 0.45f) {
                    col = 0xFFA80D20;
                } else if (depthRatio < 0.78f) {
                    col = 0xFF7A0817;
                } else {
                    col = 0xFF4A040C;
                }

                if (Math.abs(u) > 0.78f && distFromSurface >= 1.2f) {
                    col = darken(col, 28);
                } else if (u >= -0.62f && u <= -0.36f && distFromSurface >= 1.4f) {
                    col = brighten(col, 28);
                }
                if (rubyGlowBoost > 0) {
                    col = brighten(col, rubyGlowBoost);
                }

                int drawX = cx + px;
                int drawY = cy + py;
                extractor.fill(drawX, drawY, drawX + 1, drawY + 1, col);
            }
        }

        if (!quebrado && fillRatio > 0.14f) {
            int maxBubbleY = CAVITY_BOT_Y - 1;
            int minBubbleY = Math.max(CAVITY_TOP_Y + 2, Math.round(baseTop + 2));
            if (maxBubbleY > minBubbleY) {
                int spanB = maxBubbleY - minBubbleY;
                for (int b = 0; b < 6; b++) {
                    float t = (timeSec * (0.42f + b * 0.09f) + b * 0.21f) % 1.0f;
                    int by = maxBubbleY - Math.round(t * spanB);
                    int bxSide = (b % 2 == 0) ? (14 + (b * 3) % 7) : (42 + (b * 3) % 7);
                    int bx = Mth.clamp(bxSide + Math.round(Mth.sin(timeSec * 3.8f + b * 1.7f)), CAVITY_X_MIN[by] + 1, CAVITY_X_MAX[by] - 1);
                    if (by >= 12 && bx >= CAVITY_X_MIN[by] && bx <= CAVITY_X_MAX[by]) {
                        int alpha = Math.round(Mth.sin(t * Mth.PI) * 205.0f);
                        if (alpha > 20) {
                            int drawX = cx + bx;
                            int drawY = cy + by;
                            extractor.fill(drawX, drawY, drawX + 1, drawY + 1, (alpha << 24) | 0xFFA6B0);
                        }
                    }
                }
            }
        }
    }

    private static void renderRimDrips(
            GuiGraphicsExtractor extractor,
            int cx,
            int cy,
            float timeSec
    ) {
        int[] xs = { 18, 24, 44 };
        int[] baseLens = { 4, 5, 4 };
        for (int i = 0; i < xs.length; i++) {
            float cycle = (timeSec * 0.55f + i * 0.37f) % 1.0f;
            int ln = baseLens[i] + (cycle > 0.5f ? 1 : 0);
            int y0 = 12 + (i == 1 ? 1 : 0);
            for (int k = 0; k < ln; k++) {
                int col = (k == ln - 1) ? 0xFFFF5C6A : (k == 0 ? 0xFFDE1F33 : 0xFFA80D20);
                int drawX = cx + xs[i];
                int drawY = cy + y0 + k;
                extractor.fill(drawX, drawY, drawX + 1, drawY + 1, col);
                if (k < ln - 2) {
                    extractor.fill(drawX + 1, drawY, drawX + 2, drawY + 1, 0xFF7A0817);
                }
            }
        }
    }

    private static void renderRubyGlow(
            GuiGraphicsExtractor extractor,
            int cx,
            int cy,
            float fillRatio,
            float timeSec,
            boolean quebrado
    ) {
        if (quebrado) {
            return;
        }
        float frenesi = fillRatio >= 0.80f ? 1.0f : 0.0f;
        float baseWave = 0.5f + 0.5f * Mth.sin(timeSec * (frenesi > 0.0f ? 9.0f : 3.2f));
        float hitPulse = CalizSangreClientManager.getRubyPulse();
        float intensity = Mth.clamp(fillRatio * 0.55f + frenesi * 0.30f * baseWave + hitPulse * 0.60f, 0.0f, 1.0f);
        if (intensity < 0.05f) {
            return;
        }
        int alpha = Math.round(intensity * (frenesi > 0.0f ? 155.0f : 95.0f));
        int glowCol = (Mth.clamp(alpha, 0, 190) << 24) | (hitPulse > 0.3f ? 0xFFB5B5 : 0xFF2B3D);
        extractor.fill(cx + 27, cy + 23, cx + 37, cy + 35, glowCol);
        int outerA = Math.round(alpha * 0.38f);
        if (outerA > 8) {
            extractor.fill(cx + 25, cy + 21, cx + 39, cy + 37, (outerA << 24) | 0xFF1A2A);
        }
    }

    private static void renderEvapSteam(
            GuiGraphicsExtractor extractor,
            int cx,
            int cy,
            float timeSec
    ) {
        for (int i = 0; i < 6; i++) {
            float t = (timeSec * (0.72f + i * 0.11f) + i * 0.19f) % 1.0f;
            int px = 16 + i * 6 + Math.round(Mth.sin(timeSec * 3.0f + i * 1.4f) * 1.8f);
            int py = 6 - Math.round(t * 9.0f);
            int alpha = Math.round(Mth.sin(t * Mth.PI) * 165.0f);
            if (alpha > 10) {
                int drawX = cx + px;
                int drawY = cy + py;
                extractor.fill(drawX, drawY, drawX + 1, drawY + 1, (alpha << 24) | 0xC8C0C4);
            }
        }
    }

    private static int brighten(int argb, int amount) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >>> 16) & 0xFF) + amount);
        int g = Math.min(255, ((argb >>> 8) & 0xFF) + amount / 2);
        int b = Math.min(255, (argb & 0xFF) + amount / 2);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int darken(int argb, int amount) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.max(0, ((argb >>> 16) & 0xFF) - amount);
        int g = Math.max(0, ((argb >>> 8) & 0xFF) - amount / 2);
        int b = Math.max(0, (argb & 0xFF) - amount / 2);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
