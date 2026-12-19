package com.luishugomod01.client.gui;

import com.luishugomod01.client.lugo.MomentoLugoClientState;
import com.luishugomod01.client.lugo.TicTacBoomClientManager;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class MomentoLugoHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        float vignetteAlpha = TicTacBoomClientManager.getVignetteAlpha();
        if (vignetteAlpha > 0.01F) {
            int vRgb = TicTacBoomClientManager.getVignetteRgb() & 0x00FFFFFF;
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (vignetteAlpha * f * f * 255.0F)));
                int col = (a << 24) | vRgb;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        float flashAlpha = TicTacBoomClientManager.getFlashAlpha();
        if (flashAlpha > 0.01F) {
            int a = Math.max(0, Math.min(255, (int) (flashAlpha * 255.0F)));
            extractor.fill(0, 0, sw, sh, (a << 24) | 0xFFFFFF);
        }
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0.0D) {
            guiScale = 1.0D;
        }

        int topHeartsY = Math.max(8, (int) Math.round(10.0D / guiScale * 2.0D));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0D / guiScale))
                : (Math.max(18, (int) Math.round(48.0D / guiScale)) + 11);

        MomentoLugoHudPayload data = MomentoLugoClientState.getPayload();
        if (data != null && data.active() && data.fase() == 1) {
            int y = topHeartsY + heartsBlockH + 6;
            int seg = Math.max(0, data.segundosRestantes());
            String colorTiempo = seg <= 10 ? "§c§l" : "§e§l";
            String texto = "§6§lMomento Lugo §7inicia en " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60);
            Component comp = Component.literal(texto);
            int x = sw / 2 - mc.font.width(comp) / 2;
            extractor.text(mc.font, comp, x, y, 0xFFFFFFFF, true);
            return;
        }
        if (data != null && data.active() && data.fase() == 3) {
            int y = topHeartsY + heartsBlockH + 6;
            int seg = Math.max(0, data.segundosRestantes());
            String colorTiempo = seg <= 10 ? "§c§l" : "§e§l";
            String titulo = (data.titulo() != null && !data.titulo().isBlank()) ? data.titulo() : "Momento Lugo";
            Component topComp = Component.literal("§6§l" + titulo + " §8| " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60));
            extractor.text(mc.font, topComp, sw / 2 - mc.font.width(topComp) / 2, y, 0xFFFFFFFF, true);
            if (data.subtitulo() != null && !data.subtitulo().isBlank()) {
                Component subComp = Component.literal(data.subtitulo());
                extractor.text(mc.font, subComp, sw / 2 - mc.font.width(subComp) / 2, y + 11, 0xFFFFFFFF, true);
            }
            return;
        }

        MomentoLugoBriefingPayload briefing = MomentoLugoClientState.getBriefingPayload();
        if (briefing == null || !briefing.active()) {
            return;
        }

        int topY = topHeartsY + heartsBlockH + 6;
        int seg = Math.max(0, briefing.segundosRestantes());
        String colorTiempo = seg <= 5 ? "§c§l" : "§e§l";
        Component topComp = Component.literal("§6§l" + briefing.nombreMinijuego() + " §7inicia en " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60));
        extractor.text(mc.font, topComp, sw / 2 - mc.font.width(topComp) / 2, topY, 0xFFFFFFFF, true);

        float scale = 0.85F;
        int panelW = Math.min(180, Math.max(150, sw / 3));
        int padLeft = 8;
        int padRight = 7;
        int padY = 7;
        int innerScaledW = Math.max(80, (int) ((panelW - padLeft - padRight) / scale));

        List<FormattedCharSequence> objLines = mc.font.split(
                Component.literal("§e" + briefing.objetivo()),
                innerScaledW
        );
        List<List<FormattedCharSequence>> ruleBlocks = new ArrayList<>();
        int totalRuleLines = 0;
        if (briefing.reglas() != null) {
            for (String regla : briefing.reglas()) {
                List<FormattedCharSequence> wrapped = mc.font.split(
                        Component.literal("§6• §f" + regla),
                        innerScaledW
                );
                ruleBlocks.add(wrapped);
                totalRuleLines += wrapped.size();
            }
        }
        List<FormattedCharSequence> footerLines = mc.font.split(
                Component.literal("§7" + briefing.infoPodio()),
                innerScaledW
        );

        int lineH = 10;
        int ruleBlockGaps = Math.max(0, ruleBlocks.size() - 1) * 2;
        int scaledContentH = 11 + 3 + objLines.size() * lineH + 4
                + totalRuleLines * lineH + ruleBlockGaps + 5 + footerLines.size() * lineH;

        int panelH = padY * 2 + (int) Math.ceil(scaledContentH * scale);
        int panelX = sw - panelW - 8;
        int panelY = Math.max(46, (sh - panelH) / 2 - 10);

        extractor.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0x880A0D14);
        extractor.fill(panelX, panelY, panelX + 2, panelY + panelH, 0xFFE6B422);

        extractor.pose().pushMatrix();
        extractor.pose().translate(panelX + padLeft, panelY + padY);
        extractor.pose().scale(scale, scale);

        int curY = 0;
        extractor.text(mc.font, Component.literal("§6§l✦ INSTRUCCIONES"), 0, curY, 0xFFFFFFFF, true);
        curY += 11 + 3;

        for (FormattedCharSequence seq : objLines) {
            extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
            curY += lineH;
        }
        curY += 4;

        for (int i = 0; i < ruleBlocks.size(); i++) {
            for (FormattedCharSequence seq : ruleBlocks.get(i)) {
                extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
                curY += lineH;
            }
            if (i + 1 < ruleBlocks.size()) {
                curY += 2;
            }
        }
        curY += 5;

        for (FormattedCharSequence seq : footerLines) {
            extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
            curY += lineH;
        }

        extractor.pose().popMatrix();
    }
}
