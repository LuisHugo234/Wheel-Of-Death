package com.luishugomod01.client.gui;

import com.luishugomod01.client.vidas.ConejismoClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public class ConejismoHudOverlay implements HudElement {

    private static final int VIOLET_RGB = 0xA832E8;
    private static final int MAX_EDGE_ALPHA = 0x32;
    private static final int SIDE_STRIPS = 12;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || !mc.player.isAlive() || mc.player.isSpectator()) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float alpha = ConejismoClientState.getVignetteAlpha(partialTick);
        if (alpha <= 0.005F) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int borderW = Math.max(16, Math.round(sw * 0.13F));
        int borderH = Math.max(12, Math.round(sh * 0.13F));

        int edgeAlpha = Mth.clamp(Math.round(alpha * MAX_EDGE_ALPHA), 0, 255);
        if (edgeAlpha <= 0) {
            return;
        }

        int edgeColor = (edgeAlpha << 24) | VIOLET_RGB;
        int clearColor = VIOLET_RGB;

        extractor.fillGradient(0, 0, sw, borderH, edgeColor, clearColor);
        extractor.fillGradient(0, sh - borderH, sw, sh, clearColor, edgeColor);

        int sideAlpha = Mth.clamp(Math.round(alpha * (MAX_EDGE_ALPHA * 0.85F)), 0, 255);
        for (int i = 0; i < SIDE_STRIPS; i++) {
            float t0 = (float) i / SIDE_STRIPS;
            float t1 = (float) (i + 1) / SIDE_STRIPS;
            float fadeFactor = (1.0F - (t0 + t1) * 0.5F);
            int stripAlpha = Mth.clamp(Math.round(sideAlpha * fadeFactor * fadeFactor), 0, 255);
            if (stripAlpha <= 0) {
                continue;
            }
            int col = (stripAlpha << 24) | VIOLET_RGB;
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
