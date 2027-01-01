package com.luishugomod01.client.gui;

import com.luishugomod01.client.bloodmoon.SombraParpadeanteClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public class SombraParpadeanteHudOverlay implements HudElement {

    private static final int SIDE_STRIPS = 12;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null
                || (mc.gui != null && mc.gui.hud != null && mc.gui.hud.isHidden())
                || !mc.player.isAlive() || mc.player.isSpectator()) {
            return;
        }

        float pull = SombraParpadeanteClientState.getPullIntensity();
        if (pull <= 0.01F) {
            return;
        }

        float pulse = 0.88F + 0.12F * Mth.sin(SombraParpadeanteClientState.getPulsePhase());
        float alpha = Mth.clamp(pull * 0.38F * pulse, 0.0F, 0.38F);
        int edgeAlpha = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
        if (edgeAlpha <= 0) {
            return;
        }

        int r = Mth.clamp(Math.round(Mth.lerp(pull, 0x2A, 0x4B)), 0, 255);
        int g = Mth.clamp(Math.round(Mth.lerp(pull, 0x08, 0x12)), 0, 255);
        int b = Mth.clamp(Math.round(Mth.lerp(pull, 0x45, 0x75)), 0, 255);
        int rgb = (r << 16) | (g << 8) | b;
        int edgeColor = (edgeAlpha << 24) | rgb;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int borderW = Math.max(18, Math.round(sw * 0.16F));
        int borderH = Math.max(14, Math.round(sh * 0.16F));

        extractor.fillGradient(0, 0, sw, borderH, edgeColor, rgb);
        extractor.fillGradient(0, sh - borderH, sw, sh, rgb, edgeColor);

        int sideBase = Mth.clamp(Math.round(edgeAlpha * 0.88F), 0, 255);
        for (int i = 0; i < SIDE_STRIPS; i++) {
            float t0 = (float) i / SIDE_STRIPS;
            float t1 = (float) (i + 1) / SIDE_STRIPS;
            float f = 1.0F - (t0 + t1) * 0.5F;
            int sa = Mth.clamp(Math.round(sideBase * f * f), 0, 255);
            if (sa <= 0) {
                continue;
            }
            int col = (sa << 24) | rgb;
            int lx0 = Math.round(t0 * borderW);
            int lx1 = Math.round(t1 * borderW);
            if (lx1 > lx0) {
                extractor.fill(lx0, 0, lx1, sh, col);
            }
            int rx0 = sw - lx1;
            int rx1 = sw - lx0;
            if (rx1 > rx0) {
                extractor.fill(rx0, 0, rx1, sh, col);
            }
        }
    }
}
