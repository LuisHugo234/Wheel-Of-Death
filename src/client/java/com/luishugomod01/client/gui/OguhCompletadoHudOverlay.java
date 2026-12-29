package com.luishugomod01.client.gui;

import com.luishugomod01.client.oguh.OguhCompletadoClientManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public class OguhCompletadoHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!OguhCompletadoClientManager.isActive()) {
            return;
        }
        float intensity = OguhCompletadoClientManager.getIntensity01(System.currentTimeMillis());
        if (intensity <= 0.005f) {
            return;
        }

        int width = extractor.guiWidth();
        int height = extractor.guiHeight();
        int baseRgb = OguhCompletadoClientManager.getColorRgb();
        int edgeRgb = mixRgb(baseRgb, 0x88FFBB, 0.45f);

        int bandV = Math.max(16, Math.round(height * 0.11f));
        int bandH = Math.max(18, Math.round(width * 0.11f));
        int steps = 10;
        float maxGlowAlpha = 148.0f * intensity;

        for (int i = 0; i < steps; i++) {
            float u0 = (float) i / steps;
            float u1 = (float) (i + 1) / steps;
            float falloff = 1.0f - (u0 + u1) * 0.5f;
            float expFalloff = falloff * falloff * falloff;
            int a = Math.round(maxGlowAlpha * expFalloff);
            if (a <= 1) {
                continue;
            }
            int col = (Mth.clamp(a, 0, 220) << 24) | (baseRgb & 0xFFFFFF);

            int ty0 = Math.round(u0 * bandV);
            int ty1 = Math.max(ty0 + 1, Math.round(u1 * bandV));
            extractor.fill(0, ty0, width, ty1, col);
            extractor.fill(0, height - ty1, width, height - ty0, col);

            int lx0 = Math.round(u0 * bandH);
            int lx1 = Math.max(lx0 + 1, Math.round(u1 * bandH));
            extractor.fill(lx0, 0, lx1, height, col);
            extractor.fill(width - lx1, 0, width - lx0, height, col);
        }

        int borderA = Mth.clamp(Math.round(230.0f * intensity), 0, 255);
        int borderCol = (borderA << 24) | edgeRgb;
        int rim = 2;
        extractor.fill(0, 0, width, rim, borderCol);
        extractor.fill(0, height - rim, width, height, borderCol);
        extractor.fill(0, rim, rim, height - rim, borderCol);
        extractor.fill(width - rim, rim, width, height - rim, borderCol);
    }

    private static int mixRgb(int rgbA, int rgbB, float t) {
        float k = Mth.clamp(t, 0.0f, 1.0f);
        int r = Math.round(Mth.lerp(k, (rgbA >> 16) & 255, (rgbB >> 16) & 255));
        int g = Math.round(Mth.lerp(k, (rgbA >> 8) & 255, (rgbB >> 8) & 255));
        int b = Math.round(Mth.lerp(k, rgbA & 255, rgbB & 255));
        return (r << 16) | (g << 8) | b;
    }
}
