package com.luishugomod01.client.lugo;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.resources.Identifier;

import java.util.List;

public record LugoChibiScenePiPRenderState(
        int x0,
        int y0,
        int x1,
        int y1,
        ScreenRectangle scissorArea,
        ScreenRectangle bounds,
        List<ChibiDrawEntry> entries
) implements PictureInPictureRenderState {

    public record ChibiDrawEntry(
            Identifier skinTexture,
            float screenX,
            float screenY,
            float zDepth,
            float scalePxPerBlock,
            float rotYDeg,
            float zRollDeg,
            float animTimeSec,
            int argbTint,
            int washArgb
    ) {
    }

    @Override
    public float scale() {
        return 1.0F;
    }
}
