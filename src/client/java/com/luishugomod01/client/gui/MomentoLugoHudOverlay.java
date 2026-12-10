package com.luishugomod01.client.gui;

import com.luishugomod01.client.lugo.MomentoLugoClientState;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.MomentoLugoHudPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class MomentoLugoHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        MomentoLugoHudPayload data = MomentoLugoClientState.getPayload();
        if (data == null || !data.active() || data.fase() != 1) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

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

        int y = topHeartsY + heartsBlockH + 6;
        int seg = Math.max(0, data.segundosRestantes());
        String colorTiempo = seg <= 10 ? "§c§l" : "§e§l";
        String texto = "§6§lMomento Lugo §7inicia en " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60);
        Component comp = Component.literal(texto);
        int x = sw / 2 - mc.font.width(comp) / 2;
        extractor.text(mc.font, comp, x, y, 0xFFFFFFFF, true);
    }
}
