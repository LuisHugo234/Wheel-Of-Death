package com.luishugomod01.client.gui;

import com.luishugomod01.client.frogzilla.FrogzillaClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class FrogzillaDevourHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!FrogzillaClientState.isDevoured()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float pulse = 0.5F + 0.5F * Mth.sin(FrogzillaClientState.getPulseTicks() * 0.35F);

        // Pantalla completamente negra (interior del estómago de Frogzilla)
        extractor.fill(0, 0, sw, sh, 0xFF000000);

        int pct = FrogzillaClientState.getProgressPct();
        int centerX = sw / 2;
        int barW = 210;
        int barH = 14;
        int barX = centerX - barW / 2;
        int barY = sh / 2 + 12;

        Component titulo = Component.literal("¡PRESIONA ESPACIO PARA ESCAPAR!");
        int titleColor = (pulse > 0.55F) ? 0xFFFFE066 : 0xFFFF5555;
        extractor.centeredText(mc.font, titulo, centerX, barY - 22, titleColor);

        extractor.fill(barX - 2, barY - 2, barX + barW + 2, barY + barH + 2, 0xFF120C0E);
        extractor.outline(barX - 2, barY - 2, barW + 4, barH + 4, 0xFFD9A836);

        int fillW = (int) ((barW * pct) / 100.0F);
        if (fillW > 0) {
            int barTop = pct >= 70 ? 0xFF66EE77 : 0xFFE8B438;
            int barBot = pct >= 70 ? 0xFF28A844 : 0xFFC23B2B;
            extractor.fillGradient(barX, barY, barX + fillW, barY + barH, barTop, barBot);
        }
    }
}
