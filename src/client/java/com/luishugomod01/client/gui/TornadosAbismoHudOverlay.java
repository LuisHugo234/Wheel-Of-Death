package com.luishugomod01.client.gui;

import com.luishugomod01.client.oguh.TornadosAbismoClientManager;
import com.luishugomod01.network.TornadosAbismoSyncPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class TornadosAbismoHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!TornadosAbismoClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return;
        }

        int width = extractor.guiWidth();
        int height = extractor.guiHeight();
        int fase = TornadosAbismoClientManager.getFase();
        boolean enBunker = TornadosAbismoClientManager.isDentroDelBunker();
        float timeSec = (System.nanoTime() % 1_000_000_000_000L) * 1.0e-9f;

        if (mc.level != null && mc.level.dimension().equals(Level.NETHER)
                && (fase == TornadosAbismoSyncPayload.FASE_TORMENTA || fase == TornadosAbismoSyncPayload.FASE_SELLANDO)) {
            OguhHudScale scale = OguhHudScale.compute(mc, extractor);
            int nx = Math.floorDiv(TornadosAbismoClientManager.getBunkerX(), 8);
            int nz = Math.floorDiv(TornadosAbismoClientManager.getBunkerZ(), 8);
            String msg = "VUELVE AL OVERWORLD - PORTAL NETHER X:" + nx + " Z:" + nz;
            int msgW = mc.font.width(msg);
            int cx = scale.virtualW() / 2;
            int yTop = Math.max(28, scale.getVidasBottomVirtualY(mc) + 6) + 28;
            extractor.pose().pushMatrix();
            extractor.pose().scale(scale.scaleFactor(), scale.scaleFactor());
            extractor.fill(cx - msgW / 2 - 6, yTop - 3, cx + msgW / 2 + 6, yTop + 11, 0xB8000000);
            extractor.centeredText(mc.font, msg, cx, yTop, 0xFFFFD166);
            extractor.pose().popMatrix();
            return;
        }

        if (enBunker || mc.level == null || !mc.level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        if (fase == TornadosAbismoSyncPayload.FASE_MEGA_CICLON) {
            float sec = TornadosAbismoClientManager.getMegaCiclonElapsedSec();
            float env = 1.0f - Mth.clamp(sec / 2.5f, 0.0f, 1.0f) * 0.55f;
            float pulse = 0.80f + 0.20f * Mth.sin(timeSec * 14.0f);
            int alpha = Math.round(135.0f * env * pulse);
            drawEdgeVignette(extractor, width, height, 0x4A192C, alpha, 0.24f);
            return;
        }

        double nearest = TornadosAbismoClientManager.getNearestTornadoDist();
        if (nearest < 26.0D) {
            float u = 1.0f - Mth.clamp((float) (nearest / 26.0D), 0.0f, 1.0f);
            float pulse = 0.82f + 0.18f * Mth.sin(timeSec * (5.0f + 4.5f * u));
            int alpha = Math.round((28.0f + 86.0f * u * u) * pulse);
            int rgb = fase == TornadosAbismoSyncPayload.FASE_SELLANDO ? mixRgb(0x261E2B, 0x4A192C, u) : 0x261E2B;
            drawEdgeVignette(extractor, width, height, rgb, alpha, 0.18f + 0.06f * u);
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
        int a = Mth.clamp(maxAlpha, 0, 200);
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
