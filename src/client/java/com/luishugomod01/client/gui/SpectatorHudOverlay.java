package com.luishugomod01.client.gui;

import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class SpectatorHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!ControlledSpectatorClientManager.isActive()) {
            return;
        }
        int mode = ControlledSpectatorClientManager.getMode();
        if (mode != 2 && mode != 3) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.font == null || mc.player == null) {
            return;
        }

        int width = extractor.guiWidth();
        int height = extractor.guiHeight();
        int centerX = width / 2;

        String targetName = ControlledSpectatorClientManager.getTargetName();
        String line1 = (targetName != null && !targetName.isEmpty())
                ? "Observando a " + targetName
                : "Sin jugadores vivos";

        boolean canSwitch = ControlledSpectatorClientManager.getAliveCount() > 1;
        String line2 = canSwitch ? "[Clic Izq / Der] Cambiar jugador" : null;

        String line3 = switch (mode) {
            case 2 -> "Revivirás al terminar el Momento Oguh";
            case 3 -> "Sin vidas restantes";
            default -> "";
        };

        int y = height - (canSwitch ? 40 : 30);
        drawCentered(extractor, mc, line1, centerX, y, 0xFFFFFFFF);
        y += 10;
        if (line2 != null) {
            drawCentered(extractor, mc, line2, centerX, y, 0xFFE0E0E0);
            y += 10;
        }
        if (!line3.isEmpty()) {
            int color3 = mode == 3 ? 0xFFFFB0B0 : 0xFFFFFFFF;
            drawCentered(extractor, mc, line3, centerX, y, color3);
        }
    }

    private static void drawCentered(GuiGraphicsExtractor extractor, Minecraft mc, String text, int centerX, int y, int color) {
        Component comp = Component.literal(text);
        int textW = mc.font.width(comp);
        extractor.text(mc.font, comp, centerX - textW / 2, y, color, true);
    }
}
