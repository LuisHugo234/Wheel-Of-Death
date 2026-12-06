package com.luishugomod01.client.vidas;

import net.minecraft.client.Minecraft;

public final class ConejismoClientState {

    private static int remainingTicks = 0;

    private ConejismoClientState() {
    }

    public static void apply(int durationTicks) {
        remainingTicks = Math.max(remainingTicks, Math.max(0, durationTicks));
    }

    public static void tick(Minecraft client) {
        if (remainingTicks <= 0) {
            return;
        }
        if (client == null || client.player == null || !client.player.isAlive() || client.player.isSpectator()) {
            remainingTicks = 0;
            return;
        }
        if (!client.isPaused()) {
            remainingTicks--;
        }
    }

    public static void reset() {
        remainingTicks = 0;
    }

    public static boolean isInverted() {
        return remainingTicks > 0;
    }
}
