package com.luishugomod01.client.gui;

import com.luishugomod01.client.oguh.OguhExtraClientManager;
import com.luishugomod01.client.vidas.VidasClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

import java.util.Random;

public class OguhSilenceHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.font == null) {
            return;
        }

        int width = extractor.guiWidth();
        int height = extractor.guiHeight();
        long now = System.currentTimeMillis();

        OguhExtraClientManager.ActiveBanishment localBan = OguhExtraClientManager.getLocalBanishment();
        boolean jugadorVivo = mc.player != null && mc.player.isAlive() && !mc.player.isSpectator();

        if (OguhExtraClientManager.isSilencioActivo() && localBan == null && jugadorVivo) {
            renderizarMedidorRuido(extractor, mc, width, now);
        }

        if (localBan != null) {
            renderizarOverlayDestierro(extractor, width, height, localBan, now);
        }
    }

    private void renderizarMedidorRuido(GuiGraphicsExtractor extractor, Minecraft mc, int screenWidth, long now) {
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0) {
            guiScale = 1.0;
        }
        int topHeartsY = Math.max(8, (int) Math.round(10.0 / guiScale * 2.0));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0 / guiScale))
                : (Math.max(18, (int) Math.round(48.0 / guiScale)) + 11);

        int centerX = screenWidth / 2;
        int boxY = topHeartsY + heartsBlockH + 49;

        float pct = OguhExtraClientManager.getSmoothNoisePct();
        boolean haciendo = OguhExtraClientManager.isHaciendoRuido();
        float spike = OguhExtraClientManager.getSpikePulse();
        float ratio = Mth.clamp(pct / 100.0f, 0.0f, 1.0f);

        int shakeX = (pct >= 75.0f && haciendo) ? Math.round(Mth.sin(now * 0.09f) * (1.2f + (pct - 75.0f) * 0.05f)) : 0;
        int panelW = 164;
        int panelH = 15;
        int left = centerX - panelW / 2 + shakeX;

        int bgStep = 3;
        float halfW = panelW * 0.5f;
        for (int dx = 0; dx < panelW; dx += bgStep) {
            int x0 = left + dx;
            int x1 = Math.min(left + panelW, x0 + bgStep);
            float u = Math.min(1.0f, Math.abs((dx + bgStep * 0.5f) - halfW) / halfW);
            float e = 1.0f - u * u;
            int a = Math.round(155.0f * e * e);
            if (a <= 2) continue;
            extractor.fillGradient(x0, boxY, x1, boxY + panelH, (a << 24) | 0x0E0812, (Math.round(a * 0.72f) << 24) | 0x16050B);
        }

        int barRgb;
        if (ratio < 0.35f) {
            barRgb = mixRgb(0x34D399, 0xFBBF24, ratio / 0.35f);
        } else if (ratio < 0.72f) {
            barRgb = mixRgb(0xFBBF24, 0xF97316, (ratio - 0.35f) / 0.37f);
        } else {
            float p = 0.5f + 0.5f * Mth.sin(now * 0.015f);
            barRgb = mixRgb(0xEF4444, 0xFF1E42, p);
        }
        if (spike > 0.05f) {
            barRgb = mixRgb(barRgb, 0xFFFFFF, spike * 0.45f);
        }

        int eqX = left + 10;
        int eqBaseY = boxY + 11;
        for (int b = 0; b < 5; b++) {
            float amp = haciendo
                    ? (0.35f + 0.65f * Math.abs(Mth.sin(now * 0.018f + b * 0.9f)))
                    : (0.18f + 0.14f * Math.abs(Mth.sin(now * 0.005f + b * 0.7f)));
            int bh = Math.max(2, Math.round((2.5f + ratio * 5.5f) * amp));
            int bx = eqX + b * 3;
            extractor.fill(bx, eqBaseY - bh, bx + 2, eqBaseY, 0xFF000000 | barRgb);
        }

        int pctInt = Math.round(pct);
        int pctRgb = ratio >= 0.72f ? barRgb : 0xFFFFFF;
        Component pctComp = Component.literal(pctInt + "%").withStyle(Style.EMPTY.withColor(pctRgb).withBold(true));
        int pctW = mc.font.width(pctComp);
        extractor.text(mc.font, pctComp, left + panelW - 10 - pctW, boxY + 4, 0xFFFFFFFF, true);

        int meterX = eqX + 19;
        int meterY = boxY + 5;
        int meterW = Math.max(40, (left + panelW - 15 - pctW) - meterX);
        int meterH = 5;
        extractor.fill(meterX, meterY, meterX + meterW, meterY + meterH, 0x8808060B);
        int fillW = Math.round(meterW * ratio);
        if (fillW > 0) {
            extractor.fill(meterX, meterY, meterX + fillW, meterY + meterH, 0xF0000000 | barRgb);
        }
    }

    private void renderizarOverlayDestierro(
            GuiGraphicsExtractor extractor,
            int width, int height,
            OguhExtraClientManager.ActiveBanishment ban,
            long now
    ) {
        long nowNano = System.nanoTime();
        float sec = Mth.clamp(ban.normalizedSeconds(nowNano), 0.0f, 5.6f);

        float fadeIn = Mth.clamp(sec / 0.40f, 0.0f, 1.0f);
        float impactBoost = (sec >= 1.32f && sec <= 1.75f)
                ? Mth.sin(((sec - 1.32f) / 0.43f) * Mth.PI) * 0.35f
                : 0.0f;
        float suctionBoost = sec >= 2.50f
                ? Mth.clamp((sec - 2.50f) / 2.00f, 0.0f, 1.0f) * 0.35f
                : 0.0f;
        float pulse = 0.86f + 0.14f * Mth.sin(sec * 7.5f);
        float edgeStrength = Mth.clamp((0.46f + impactBoost + suctionBoost) * fadeIn * pulse, 0.0f, 0.92f);

        int vigAlpha = Math.round(170.0f * edgeStrength);
        int vigRgb = sec >= 2.20f ? 0x2A0208 : 0x3D030C;
        int vigCol = (Mth.clamp(vigAlpha, 0, 205) << 24) | vigRgb;
        int vigTransparent = vigRgb;

        int bandV = Math.max(24, Math.round(height * 0.22f));
        extractor.fillGradient(0, height - bandV, width, height, vigTransparent, vigCol);

        int cornerW = Math.max(0, width / 2 - 120);
        if (cornerW > 0) {
            int cornerSteps = 6;
            for (int s = 0; s < cornerSteps; s++) {
                float u0 = (float) s / cornerSteps;
                float u1 = (float) (s + 1) / cornerSteps;
                float falloff = 1.0f - (u0 + u1) * 0.5f;
                int ca = Math.round(vigAlpha * 0.78f * falloff * falloff);
                if (ca <= 2) {
                    continue;
                }
                int col = (ca << 24) | vigRgb;
                int lx0 = Math.round(u0 * cornerW);
                int lx1 = Math.round(u1 * cornerW);
                extractor.fillGradient(lx0, 0, lx1, bandV, col, vigTransparent);
                extractor.fillGradient(width - lx1, 0, width - lx0, bandV, col, vigTransparent);
            }
        }

        int bandH = Math.max(28, Math.round(width * 0.14f));
        int sideSteps = 6;
        for (int s = 0; s < sideSteps; s++) {
            float u0 = (float) s / sideSteps;
            float u1 = (float) (s + 1) / sideSteps;
            float uMid = 1.0f - (u0 + u1) * 0.5f;
            int sa = Math.round(vigAlpha * 0.72f * uMid * uMid);
            if (sa <= 2) {
                continue;
            }
            int col = (sa << 24) | vigRgb;
            int lx0 = Math.round(u0 * bandH);
            int lx1 = Math.round(u1 * bandH);
            extractor.fill(lx0, 0, lx1, height, col);
            extractor.fill(width - lx1, 0, width - lx0, height, col);
        }

        if (sec < 5.40f) {
            Random rnd = new Random(now / 45L);
            int marginH = Math.max(16, Math.round(height * 0.16f));
            for (int i = 0; i < 6; i++) {
                int ly = Math.max(0, height - 1 - rnd.nextInt(marginH));
                int la = Math.round((10.0f + 14.0f * rnd.nextFloat()) * fadeIn);
                int rgb = (i % 3 == 0) ? 0xFF2436 : 0x8F0818;
                extractor.fill(0, ly, width, Math.min(height, ly + 1), (la << 24) | rgb);
            }
        }

        if (sec >= 4.70f) {
            float fadeU = Mth.clamp((sec - 4.70f) / 0.62f, 0.0f, 1.0f);
            float ease = fadeU * fadeU * (3.0f - 2.0f * fadeU);
            int blackA = Math.round(255.0f * ease);
            int fadeRgb = fadeU < 0.35f ? mixRgb(0x180104, 0x000000, fadeU / 0.35f) : 0x000000;
            extractor.fill(0, 0, width, height, (blackA << 24) | fadeRgb);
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
