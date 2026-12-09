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
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();

        if (firstPerson) {
            renderFirstPersonObstruction(extractor, sw, sh, ticks, pulse);
        } else {
            int vigAlpha = (int) Mth.lerp(pulse, 70.0F, 110.0F);
            int vigEdge = (vigAlpha << 24) | 0x052830;
            int bandV = Math.max(14, sh / 9);
            int bandH = Math.max(14, sw / 14);
            extractor.fillGradient(0, 0, sw, bandV, vigEdge, 0x00052830);
            extractor.fillGradient(0, sh - bandV, sw, sh, 0x00052830, vigEdge);
            extractor.fill(0, 0, bandH, sh, (vigAlpha / 2 << 24) | 0x041C24);
            extractor.fill(sw - bandH, 0, sw, sh, (vigAlpha / 2 << 24) | 0x041C24);
        }

        int centerX = sw / 2;
        int curIdx = Math.clamp(ParasitoSculkClientState.getCurrentIndex(), 0, 5);
        int keyIdx = ParasitoSculkClientState.getSequenceKey(curIdx);
        String label = ParasitoSculkClientState.labelForKey(keyIdx);
        int errTicks = ParasitoSculkClientState.getErrorFlashTicks();
        int okTicks = ParasitoSculkClientState.getSuccessFlashTicks();

        int boxW = (keyIdx == 7) ? 84 : 38;
        int boxH = 34;
        int boxX = centerX - boxW / 2;
        int boxY = sh / 2 + 24;

        if (errTicks > 0) {
            boxX += (errTicks % 2 == 0) ? 4 : -4;
        }

        Component titulo = Component.literal("§b§l¡QUÍTATELO DE ENCIMA!");
        int titleColor = errTicks > 0 ? 0xFFFF5566 : (pulse > 0.5F ? 0xFF78FFF5 : 0xFF32D9C8);
        extractor.centeredText(mc.font, titulo, centerX, boxY - 14, titleColor);

        int bgColor;
        int outerBorder;
        int innerBorder;
        int textColor;

        if (errTicks > 0) {
            bgColor = 0xEE3A0810;
            outerBorder = 0xFFFF3344;
            innerBorder = 0xFFFF7788;
            textColor = 0xFFFFCCCC;
        } else if (okTicks > 0) {
            bgColor = 0xEE0F4A44;
            outerBorder = 0xFF9EFFF8;
            innerBorder = 0xFFFFFFFF;
            textColor = 0xFFFFFFFF;
        } else {
            bgColor = 0xEE06121A;
            outerBorder = pulse > 0.5F ? 0xFF38F5E0 : 0xFF1BB8A8;
            innerBorder = 0xFF78FFF5;
            textColor = 0xFFFFFFFF;
        }

        extractor.fill(boxX - 2, boxY - 2, boxX + boxW + 2, boxY + boxH + 2, 0xAA02060A);
        extractor.fill(boxX, boxY, boxX + boxW, boxY + boxH, bgColor);
        extractor.outline(boxX - 1, boxY - 1, boxW + 2, boxH + 2, outerBorder);
        extractor.outline(boxX + 1, boxY + 1, boxW - 2, boxH - 2, innerBorder);

        float textScale = (keyIdx == 7) ? 1.25F : 1.75F;
        int tw = mc.font.width(label);
        extractor.pose().pushMatrix();
        extractor.pose().translate(boxX + boxW / 2.0F, boxY + boxH / 2.0F);
        extractor.pose().scale(textScale, textScale);
        extractor.text(mc.font, Component.literal("§l" + label), -tw / 2, -mc.font.lineHeight / 2 + 1, textColor, true);
        extractor.pose().popMatrix();

        int segW = 14;
        int segH = 5;
        int segGap = 3;
        int totalSegW = 6 * segW + 5 * segGap;
        int segStartX = centerX - totalSegW / 2;
        int segY = boxY + boxH + 6;
        int realCur = ParasitoSculkClientState.getCurrentIndex();

        for (int i = 0; i < 6; i++) {
            int sx = segStartX + i * (segW + segGap);
            if (i < realCur) {
                extractor.fill(sx, segY, sx + segW, segY + segH, 0xFF38F5E0);
            } else if (i == realCur) {
                extractor.fill(sx, segY, sx + segW, segY + segH, 0xCC0D232E);
                extractor.outline(sx, segY, segW, segH, 0xFFFFFFFF);
            } else {
                extractor.fill(sx, segY, sx + segW, segY + segH, 0xAA081018);
                extractor.outline(sx, segY, segW, segH, 0xFF284654);
            }
        }

        extractor.centeredText(mc.font, Component.literal("§7" + realCur + " / 6"), centerX, segY + 8, 0xFFB8C2B0);
    }

    private void renderFirstPersonObstruction(GuiGraphicsExtractor extractor, int sw, int sh, int ticks, float pulse) {
        int breathe = (int) (Mth.sin(ticks * 0.25F) * 4.0F);
        int slitHalfH = Math.max(22, sh / 8) - breathe / 2;
        int centerY = sh / 2;
        int topWallY = Math.max(0, centerY - slitHalfH);
        int botWallY = Math.min(sh, centerY + slitHalfH);

        extractor.fill(0, 0, sw, sw > 0 ? topWallY : 0, 0xDE030A10);
        extractor.fill(0, botWallY, sw, sh, 0xDE030A10);
        int sideW = Math.max(36, sw / 5) + breathe;
        extractor.fill(0, topWallY, sideW, botWallY, 0xD2030A10);
        extractor.fill(sw - sideW, topWallY, sw, botWallY, 0xD2030A10);

        extractor.fillGradient(0, topWallY, sw, topWallY + 18, 0xCC07141C, 0x0007141C);
        extractor.fillGradient(0, botWallY - 18, sw, botWallY, 0x0007141C, 0xCC07141C);

        int carapaceHalfW = Math.max(60, sw / 4);
        int cx = sw / 2;
        extractor.fill(cx - carapaceHalfW, 0, cx + carapaceHalfW, Math.max(12, topWallY - 4), 0xEE07141C);
        extractor.fill(cx - carapaceHalfW + 14, 0, cx + carapaceHalfW - 14, Math.max(8, topWallY - 10), 0xEE0D232E);
        extractor.fill(cx - carapaceHalfW + 18, botWallY + 6, cx + carapaceHalfW - 18, sh, 0xEE07141C);

        int ribColor = 0xCCB8C2B0;
        int veinAlpha = (int) Mth.lerp(pulse, 150.0F, 225.0F);
        int veinColor = (veinAlpha << 24) | 0x00E8D8;

        for (int i = -2; i <= 2; i++) {
            int rx = cx + i * 26;
            extractor.fill(rx - 3, 6, rx + 3, Math.max(12, topWallY - 12), ribColor);
            if (i % 2 == 0) {
                extractor.fill(rx - 2, Math.max(12, topWallY - 14), rx + 2, Math.max(14, topWallY - 6), veinColor);
            }
        }

        int[] legBaseYs = new int[] {
                (int) (sh * 0.22F),
                (int) (sh * 0.50F),
                (int) (sh * 0.76F)
        };
        for (int idx = 0; idx < 3; idx++) {
            int sway = (int) (Mth.sin(ticks * 0.35F + idx * 1.4F) * 5.0F);
            int ly = legBaseYs[idx] + sway;
            int reach = (int) (sw * 0.26F) + (idx == 1 ? 18 : 0) + breathe;

            extractor.fill(0, ly - 10, reach, ly + 10, 0xF007141C);
            extractor.fill(reach - 10, ly - 7, reach + 24, ly + 7, 0xF00D232E);
            extractor.fill(reach + 18, ly - 4, reach + 38, ly + 4, 0xEEB8C2B0);
            extractor.fill(reach - 18, ly - 2, reach + 12, ly + 2, veinColor);

            int ry = legBaseYs[idx] - sway;
            extractor.fill(sw - reach, ry - 10, sw, ry + 10, 0xF007141C);
            extractor.fill(sw - reach - 24, ry - 7, sw - reach + 10, ry + 7, 0xF00D232E);
            extractor.fill(sw - reach - 38, ry - 4, sw - reach - 18, ry + 4, 0xEEB8C2B0);
            extractor.fill(sw - reach - 12, ry - 2, sw - reach + 18, ry + 2, veinColor);
        }
    }
}
