package com.luishugomod01.client.gui;

import com.luishugomod01.client.vidas.VidasClientState;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public record OguhHudScale(float scaleFactor, int virtualW, int virtualH) {

    public static OguhHudScale compute(Minecraft mc, GuiGraphicsExtractor extractor) {
        Window window = mc.getWindow();
        float targetScale = Math.max(1.0f, (float) window.getHeight() / 540.0f);
        float currentGuiScale = Math.max(1.0f, (float) window.getGuiScale());
        float scaleFactor = targetScale / currentGuiScale;
        int virtualW = Math.max(1, Math.round(extractor.guiWidth() / scaleFactor));
        int virtualH = Math.max(1, Math.round(extractor.guiHeight() / scaleFactor));
        return new OguhHudScale(scaleFactor, virtualW, virtualH);
    }

    public float toVirtualX(float nativeX) {
        return nativeX / this.scaleFactor;
    }

    public float toVirtualY(float nativeY) {
        return nativeY / this.scaleFactor;
    }

    public int getVidasBottomVirtualY(Minecraft mc) {
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0.0) {
            guiScale = 1.0;
        }
        int topHeartsY = Math.max(8, (int) Math.round(10.0 / guiScale * 2.0));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0 / guiScale))
                : (Math.max(18, (int) Math.round(48.0 / guiScale)) + 11);
        return Math.round(toVirtualY(topHeartsY + heartsBlockH));
    }
}
