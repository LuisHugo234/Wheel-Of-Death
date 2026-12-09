package com.luishugomod01.client.gui;

import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ParasitoSculkHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!ParasitoSculkClientState.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int ticks = ParasitoSculkClientState.getPulseTicks();
        float pulse = 0.5F + 0.5F * Mth.sin(ticks * 0.30F);

        int centerX = sw / 2;
        int curIdx = Math.clamp(ParasitoSculkClientState.getCurrentIndex(), 0, 5);
        int keyIdx = ParasitoSculkClientState.getSequenceKey(curIdx);
        String label = ParasitoSculkClientState.labelForKey(keyIdx);
        int errTicks = ParasitoSculkClientState.getErrorFlashTicks();
        int okTicks = ParasitoSculkClientState.getSuccessFlashTicks();

        int boxW = (keyIdx == 7) ? 92 : 40;
        int boxH = 36;
        int boxX = centerX - boxW / 2;
        int boxY = sh / 2 + 18;

        if (errTicks > 0) {
            boxX += (errTicks % 2 == 0) ? 4 : -4;
        }

        Component titulo = Component.literal("§b§l¡QUÍTATELO DE ENCIMA!");
        int titleColor = errTicks > 0 ? 0xFFFF5566 : (pulse > 0.5F ? 0xFF78FFF5 : 0xFF32D9C8);
        int titleW = mc.font.width(titulo);
        extractor.text(mc.font, titulo, centerX - titleW / 2, boxY - 14, titleColor, true);

        int bgColor;
        int innerBevel;
        int outerBorder;
        int cornerAccent;
        int textColor;

        if (errTicks > 0) {
            bgColor = 0xEE3A0810;
            innerBevel = 0xFF7A1525;
            outerBorder = 0xFFFF3344;
            cornerAccent = 0xFFFF8899;
            textColor = 0xFFFFCCCC;
        } else if (okTicks > 0) {
            bgColor = 0xEE0F4A44;
            innerBevel = 0xFF2FA89B;
            outerBorder = 0xFF9EFFF8;
            cornerAccent = 0xFFFFFFFF;
            textColor = 0xFFFFFFFF;
        } else {
            bgColor = 0xEE06141C;
            innerBevel = 0xFF164252;
            outerBorder = pulse > 0.5F ? 0xFF38F5E0 : 0xFF1CC4B4;
            cornerAccent = 0xFF8CFFF8;
            textColor = 0xFFFFFFFF;
        }

        extractor.fill(boxX - 2, boxY - 2, boxX + boxW + 2, boxY + boxH + 2, 0xCC02080D);
        extractor.fill(boxX, boxY, boxX + boxW, boxY + boxH, bgColor);
        extractor.outline(boxX - 1, boxY - 1, boxW + 2, boxH + 2, outerBorder);
        extractor.outline(boxX + 1, boxY + 1, boxW - 2, boxH - 2, innerBevel);

        extractor.fill(boxX, boxY, boxX + 2, boxY + 2, cornerAccent);
        extractor.fill(boxX + boxW - 2, boxY, boxX + boxW, boxY + 2, cornerAccent);
        extractor.fill(boxX, boxY + boxH - 2, boxX + 2, boxY + boxH, cornerAccent);
        extractor.fill(boxX + boxW - 2, boxY + boxH - 2, boxX + boxW, boxY + boxH, cornerAccent);

        float textScale = (keyIdx == 7) ? 1.25F : 1.75F;
        int tw = mc.font.width(label);
        extractor.pose().pushMatrix();
        extractor.pose().translate(boxX + boxW / 2.0F, boxY + boxH / 2.0F);
        extractor.pose().scale(textScale, textScale);
        extractor.text(mc.font, Component.literal("§l" + label), -tw / 2, -mc.font.lineHeight / 2 + 1, textColor, true);
        extractor.pose().popMatrix();
    }
}
