package com.luishugomod01.client.gui;

import com.luishugomod01.client.lugo.MomentoLugoClientState;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.MomentoLugoHudPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class MomentoLugoHudOverlay implements HudElement {

    private static final int RGB_GOLD = 0xF5B82E;
    private static final int RGB_CREAM = 0xFFF3D6;
    private static final int RGB_MUTED = 0xB8C2CC;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        float prog = MomentoLugoClientState.getAnimProgress();
        MomentoLugoHudPayload data = MomentoLugoClientState.getPayload();
        if (prog <= 0.02F && (data == null || !data.active())) {
            return;
        }
        if (data == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        float ease = 1.0F - (1.0F - prog) * (1.0F - prog) * (1.0F - prog);
        int sw = mc.getWindow().getGuiScaledWidth();
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0.0D) {
            guiScale = 1.0D;
        }

        int topHeartsY = Math.max(8, (int) Math.round(10.0D / guiScale * 2.0D));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0D / guiScale))
                : (Math.max(18, (int) Math.round(48.0D / guiScale)) + 11);

        int slideY = Math.round((1.0F - ease) * -10.0F);
        int boxY = topHeartsY + heartsBlockH + 5 + slideY;

        String titleText = data.titulo() == null ? "MOMENTO LUGO" : data.titulo();
        String subText = data.subtitulo() == null ? "" : data.subtitulo();
        int seg = Math.max(0, data.segundosRestantes());
        int tot = Math.max(1, data.segundosTotales());
        String clockText = String.format("%02d:%02d", seg / 60, seg % 60);
        String countText = data.fase() == 1
                ? ("Inscritos: " + data.inscritosOVivos() + "/" + data.cupoOMaximo())
                : ("Vivos: " + data.inscritosOVivos());

        int line1W = mc.font.width("✦ " + titleText) + 16 + mc.font.width(clockText);
        int line3W = mc.font.width(subText) + 16 + mc.font.width(countText);
        int boxW = Math.clamp(Math.max(228, Math.max(line1W, line3W) + 18), 228, 300);
        int boxH = 34;
        int boxX = sw / 2 - boxW / 2;

        int accent = data.acentoRgb() & 0xFFFFFF;
        int bgAlpha = Math.round(204.0F * ease);
        int borderAlpha = Math.round(235.0F * ease);
        int shadowAlpha = Math.round(115.0F * ease);
        int textAlpha = Math.clamp(Math.round(255.0F * ease), 4, 255);

        extractor.fill(boxX - 2, boxY - 1, boxX + boxW + 2, boxY + boxH + 2, (shadowAlpha << 24) | 0x05070B);
        extractor.fill(boxX, boxY, boxX + boxW, boxY + boxH, (bgAlpha << 24) | 0x0C1018);
        extractor.outline(boxX, boxY, boxW, boxH, (borderAlpha << 24) | accent);
        extractor.fill(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + 2, (borderAlpha << 24) | accent);

        int cornerCol = (borderAlpha << 24) | RGB_GOLD;
        extractor.fill(boxX, boxY, boxX + 3, boxY + 1, cornerCol);
        extractor.fill(boxX, boxY, boxX + 1, boxY + 3, cornerCol);
        extractor.fill(boxX + boxW - 3, boxY, boxX + boxW, boxY + 1, cornerCol);
        extractor.fill(boxX + boxW - 1, boxY, boxX + boxW, boxY + 3, cornerCol);
        extractor.fill(boxX, boxY + boxH - 1, boxX + 3, boxY + boxH, cornerCol);
        extractor.fill(boxX, boxY + boxH - 3, boxX + 1, boxY + boxH, cornerCol);
        extractor.fill(boxX + boxW - 3, boxY + boxH - 1, boxX + boxW, boxY + boxH, cornerCol);
        extractor.fill(boxX + boxW - 1, boxY + boxH - 3, boxX + boxW, boxY + boxH, cornerCol);

        int textY1 = boxY + 5;
        String star = "✦ ";
        int starW = mc.font.width(star);
        extractor.text(mc.font, Component.literal("§l" + star), boxX + 7, textY1, (textAlpha << 24) | RGB_GOLD, true);
        extractor.text(mc.font, Component.literal("§l" + titleText), boxX + 7 + starW, textY1, (textAlpha << 24) | RGB_CREAM, true);

        int clockCol = RGB_GOLD;
        if (seg <= 10 && data.fase() != 4) {
            float pulse = 0.5F + 0.5F * Mth.sin(System.currentTimeMillis() * 0.015F);
            clockCol = pulse > 0.5F ? 0xFF4757 : 0xFFD166;
        } else if (seg <= 30 && data.fase() == 1) {
            clockCol = 0xFF9F43;
        }
        int clockW = mc.font.width(clockText);
        extractor.text(mc.font, Component.literal("§l" + clockText), boxX + boxW - 7 - clockW, textY1, (textAlpha << 24) | clockCol, true);

        int barX = boxX + 7;
        int barY = boxY + 16;
        int barW = boxW - 14;
        int barH = 3;
        float ratio = Mth.clamp((float) seg / (float) tot, 0.0F, 1.0F);
        int fillW = Math.round(barW * ratio);
        extractor.fill(barX, barY, barX + barW, barY + barH, (Math.round(160.0F * ease) << 24) | 0x161E29);
        if (fillW > 0) {
            extractor.fill(barX, barY, barX + fillW, barY + barH, (borderAlpha << 24) | accent);
        }

        int textY3 = boxY + 22;
        extractor.text(mc.font, Component.literal(subText), boxX + 7, textY3, (textAlpha << 24) | RGB_MUTED, true);
        int countW = mc.font.width(countText);
        extractor.text(mc.font, Component.literal(countText), boxX + boxW - 7 - countW, textY3, (textAlpha << 24) | RGB_GOLD, true);
    }
}
