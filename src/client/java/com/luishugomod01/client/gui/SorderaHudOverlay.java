package com.luishugomod01.client.gui;

import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;

public class SorderaHudOverlay implements HudElement {

    private static final int VIGNETTE_RGB = 0x1E2633;
    private static final int SPEAKER_RGB = 0xF0F2F5;
    private static final int SLASH_RGB = 0xE05252;
    private static final int SHADOW_RGB = 0x0B0E14;
    private static final int SIDE_STRIPS = 10;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || (mc.gui != null && mc.gui.hud != null && mc.gui.hud.isHidden()) || !mc.player.isAlive() || mc.player.isSpectator()) {
            return;
        }
        int rem = BloodMoonClientState.getSorderaTicksRemaining();
        int elapsed = BloodMoonClientState.getSorderaElapsedTicks();
        if (!BloodMoonClientState.isPlayerDeafened() || rem <= 0) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float fadeIn = Mth.clamp((elapsed + partialTick) / 6.0F, 0.0F, 1.0F);
        float fadeOut = Mth.clamp((rem - partialTick) / 15.0F, 0.0F, 1.0F);
        float alpha = Math.min(fadeIn, fadeOut);
        if (alpha <= 0.01F) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        float elapsedSmooth = elapsed + partialTick;
        float remSmooth = Math.max(0.0F, rem - partialTick);
        float baseVig;
        if (elapsedSmooth < 30.0F) {
            baseVig = Mth.lerp(elapsedSmooth / 30.0F, 0.22F, 0.10F);
        } else {
            baseVig = 0.10F;
        }
        if (remSmooth < 40.0F) {
            baseVig *= Mth.clamp(remSmooth / 40.0F, 0.0F, 1.0F);
        }
        float vigAlpha = Mth.clamp(baseVig * fadeIn, 0.0F, 0.24F);
        if (vigAlpha > 0.004F) {
            int edgeAlpha = Mth.clamp(Math.round(vigAlpha * 255.0F), 0, 255);
            int edgeColor = (edgeAlpha << 24) | VIGNETTE_RGB;
            int borderW = Math.max(16, Math.round(sw * 0.11F));
            int borderH = Math.max(12, Math.round(sh * 0.12F));

            extractor.fillGradient(0, 0, sw, borderH, edgeColor, VIGNETTE_RGB);
            extractor.fillGradient(0, sh - borderH, sw, sh, VIGNETTE_RGB, edgeColor);

            int sideBase = Mth.clamp(Math.round(edgeAlpha * 0.85F), 0, 255);
            for (int i = 0; i < SIDE_STRIPS; i++) {
                float t0 = (float) i / SIDE_STRIPS;
                float t1 = (float) (i + 1) / SIDE_STRIPS;
                float f = 1.0F - (t0 + t1) * 0.5F;
                int sa = Mth.clamp(Math.round(sideBase * f * f), 0, 255);
                if (sa <= 0) {
                    continue;
                }
                int col = (sa << 24) | VIGNETTE_RGB;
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

        boolean hasBeneficial = false;
        boolean hasHarmful = false;
        for (MobEffectInstance inst : mc.player.getActiveEffects()) {
            if (!inst.showIcon()) {
                continue;
            }
            if (inst.getEffect().value().isBeneficial()) {
                hasBeneficial = true;
            } else {
                hasHarmful = true;
            }
        }
        int y = hasHarmful ? 64 : (hasBeneficial ? 36 : 8);

        int totalSec = (rem + 19) / 20;
        String timeText = String.format("%d:%02d", totalSec / 60, totalSec % 60);
        float blink = rem <= 60 ? (0.65F + 0.35F * Mth.sin(elapsedSmooth * 0.45F)) : 1.0F;
        float hudAlpha = Mth.clamp(alpha * blink, 0.0F, 1.0F);
        int iconA = Mth.clamp(Math.round(hudAlpha * 255.0F), 4, 255);
        int shadowA = Mth.clamp(Math.round(hudAlpha * 160.0F), 2, 255);
        int textRgb = rem <= 60 ? 0xCCCCCC : 0xEAEAEA;
        int textColor = (iconA << 24) | textRgb;
        int speakerCol = (iconA << 24) | SPEAKER_RGB;
        int slashCol = (iconA << 24) | SLASH_RGB;
        int shadowCol = (shadowA << 24) | SHADOW_RGB;

        int textW = mc.font.width(timeText);
        int margin = 8;
        int totalW = 12 + 4 + textW;
        int iconX = sw - margin - totalW;
        int iconY = y;

        extractor.fill(iconX + 2, iconY + 5, iconX + 5, iconY + 9, shadowCol);
        extractor.fill(iconX + 5, iconY + 4, iconX + 6, iconY + 10, shadowCol);
        extractor.fill(iconX + 6, iconY + 3, iconX + 7, iconY + 11, shadowCol);
        extractor.fill(iconX + 7, iconY + 2, iconX + 9, iconY + 12, shadowCol);

        extractor.fill(iconX + 1, iconY + 4, iconX + 4, iconY + 8, speakerCol);
        extractor.fill(iconX + 4, iconY + 3, iconX + 5, iconY + 9, speakerCol);
        extractor.fill(iconX + 5, iconY + 2, iconX + 6, iconY + 10, speakerCol);
        extractor.fill(iconX + 6, iconY + 1, iconX + 8, iconY + 11, speakerCol);

        for (int i = 0; i < 10; i++) {
            int sx = iconX + 1 + i;
            int sy = iconY + 1 + i;
            extractor.fill(sx + 1, sy + 1, sx + 2, sy + 3, shadowCol);
        }
        for (int i = 0; i < 10; i++) {
            int sx = iconX + 1 + i;
            int sy = iconY + 1 + i;
            extractor.fill(sx, sy, sx + 1, sy + 2, slashCol);
        }

        extractor.text(mc.font, timeText, iconX + 16, iconY + 2, textColor, true);
    }
}
