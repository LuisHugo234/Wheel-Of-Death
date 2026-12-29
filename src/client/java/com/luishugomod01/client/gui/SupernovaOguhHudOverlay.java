package com.luishugomod01.client.gui;

import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class SupernovaOguhHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!SupernovaOguhClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return;
        }

        int width = extractor.guiWidth();
        int height = extractor.guiHeight();
        int fase = SupernovaOguhClientManager.getFase();
        int remTicks = SupernovaOguhClientManager.getTiempoRestanteTicks();
        boolean enBunker = SupernovaOguhClientManager.isJugadorEnBunker();
        float timeSec = (System.nanoTime() % 1_000_000_000_000L) * 1.0e-9f;

        if (mc.level != null && mc.level.dimension().equals(Level.NETHER)
                && (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO || fase == SupernovaOguhSyncPayload.FASE_SELLANDO)) {
            OguhHudScale scale = OguhHudScale.compute(mc, extractor);
            int nx = Math.floorDiv((int) Math.floor(SupernovaOguhClientManager.getBunkerX()), 8);
            int nz = Math.floorDiv((int) Math.floor(SupernovaOguhClientManager.getBunkerZ()), 8);
            String msg = "VUELVE AL OVERWORLD - PORTAL NETHER X:" + nx + " Z:" + nz;
            int msgW = mc.font.width(msg);
            int cx = scale.virtualW() / 2;
            int yTop = Math.max(28, scale.getVidasBottomVirtualY(mc) + 6) + 28;
            extractor.pose().pushMatrix();
            extractor.pose().scale(scale.scaleFactor(), scale.scaleFactor());
            extractor.fill(cx - msgW / 2 - 6, yTop - 3, cx + msgW / 2 + 6, yTop + 11, 0xB8000000);
            extractor.centeredText(mc.font, msg, cx, yTop, 0xFFFFD166);
            extractor.pose().popMatrix();
        }

        if (enBunker) {
            if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO || fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
                float pulse = 0.55f + 0.45f * Mth.sin(timeSec * 4.2f);
                int maxAlpha = Math.round(36.0f * pulse);
                drawEdgeVignette(extractor, width, height, 0x8F1818, maxAlpha, 0.14f);
            }
            return;
        }

        if ((fase == SupernovaOguhSyncPayload.FASE_CRECIENDO && remTicks <= 300)
                || fase == SupernovaOguhSyncPayload.FASE_SELLANDO) {
            float u = 1.0f - Mth.clamp(remTicks / 300.0f, 0.0f, 1.0f);
            float pulse = 0.85f + 0.15f * Mth.sin(timeSec * (5.0f + 5.0f * u));
            int alpha = Math.round((42.0f + 98.0f * u) * pulse);
            int rgb = mixRgb(0xF97316, 0xDC2626, u);
            drawEdgeVignette(extractor, width, height, rgb, alpha, 0.22f);
            if (SupernovaOguhClientManager.isImploding()) {
                float imp = SupernovaOguhClientManager.getImplosionProgress01();
                if (imp > 0.62f) {
                    float flashU = Mth.clamp((imp - 0.62f) / 0.38f, 0.0f, 1.0f);
                    int impAlpha = Math.round(215.0f * flashU * flashU);
                    int impRgb = mixRgb(0x7CE8FF, 0xF5FEFF, flashU);
                    extractor.fill(0, 0, width, height, (Mth.clamp(impAlpha, 0, 255) << 24) | impRgb);
                }
            }
        } else if (fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
            float detSec = SupernovaOguhClientManager.getDetonationElapsedSec();
            if (detSec < 1.2f) {
                float u = detSec / 1.2f;
                float flashStrength = 1.0f - u * u;
                int flashAlpha = Math.round(245.0f * flashStrength);
                int flashRgb = mixRgb(0xFFFBE6, 0xFF9E2C, u);
                extractor.fill(0, 0, width, height, (Mth.clamp(flashAlpha, 0, 255) << 24) | flashRgb);
            } else {
                float u = Mth.clamp((detSec - 1.2f) / 13.8f, 0.0f, 1.0f);
                int tintAlpha = Math.round(Mth.lerp(u, 88.0f, 24.0f));
                extractor.fill(0, 0, width, height, (tintAlpha << 24) | 0xFF4F1F);
            }
            int vigAlpha = Math.round(140.0f * (1.0f - Mth.clamp(detSec / 15.0f, 0.0f, 1.0f) * 0.45f));
            drawEdgeVignette(extractor, width, height, 0xFF3311, vigAlpha, 0.26f);
        } else if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            float fade = SupernovaOguhClientManager.getDissipateFade01();
            if (fade > 0.01f) {
                drawEdgeVignette(extractor, width, height, 0xFF6B2B, Math.round(55.0f * fade), 0.18f);
            }
        }
    }

    private static void drawEdgeVignette(
            GuiGraphicsExtractor extractor,
            int width,
            int height,
            int rgb,
            int maxAlpha,
            float sizeRatio
    ) {
        if (maxAlpha <= 1) {
            return;
        }
        int a = Mth.clamp(maxAlpha, 0, 220);
        int edgeCol = (a << 24) | (rgb & 0xFFFFFF);
        int clearCol = rgb & 0xFFFFFF;

        int bandV = Math.max(18, Math.round(height * sizeRatio));
        extractor.fillGradient(0, 0, width, bandV, edgeCol, clearCol);
        extractor.fillGradient(0, height - bandV, width, height, clearCol, edgeCol);

        int bandH = Math.max(18, Math.round(width * sizeRatio * 0.72f));
        int steps = 6;
        for (int i = 0; i < steps; i++) {
            float u0 = (float) i / steps;
            float u1 = (float) (i + 1) / steps;
            float falloff = 1.0f - (u0 + u1) * 0.5f;
            int sa = Math.round(a * 0.85f * falloff * falloff);
            if (sa <= 1) {
                continue;
            }
            int col = (sa << 24) | (rgb & 0xFFFFFF);
            int lx0 = Math.round(u0 * bandH);
            int lx1 = Math.round(u1 * bandH);
            extractor.fill(lx0, 0, lx1, height, col);
            extractor.fill(width - lx1, 0, width - lx0, height, col);
        }
    }

    private static int mixRgb(int rgbA, int rgbB, float t) {
        float k = Mth.clamp(t, 0.0f, 1.0f);
        int r = Math.round(Mth.lerp(k, (rgbA >> 16) & 255, (rgbB >> 16) & 255));
        int g = Math.round(Mth.lerp(k, (rgbA >> 8) & 255, (rgbB >> 8) & 255));
        int b = Math.round(Mth.lerp(k, rgbA & 255, rgbB & 255));
        return (r << 16) | (g << 8) | b;
    }
}
