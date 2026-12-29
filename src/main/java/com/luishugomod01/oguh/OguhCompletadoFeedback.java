package com.luishugomod01.oguh;

import com.luishugomod01.network.OguhCompletadoFeedbackPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class OguhCompletadoFeedback {

    private OguhCompletadoFeedback() {
    }

    public static void notificarCompletado(ServerPlayer player) {
        notificarCompletado(
                player,
                OguhCompletadoFeedbackPayload.DEFAULT_COLOR_RGB,
                OguhCompletadoFeedbackPayload.DEFAULT_DURATION_TICKS,
                true
        );
    }

    public static void notificarCompletado(
            ServerPlayer player,
            int colorRgb,
            int duracionTicks,
            boolean reproducirSonido
    ) {
        if (player == null || player.hasDisconnected() || player.connection == null) {
            return;
        }
        ServerPlayNetworking.send(player, new OguhCompletadoFeedbackPayload(colorRgb, duracionTicks, reproducirSonido));
    }

    public static void notificarCompletadoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        OguhCompletadoFeedbackPayload payload = new OguhCompletadoFeedbackPayload(
                OguhCompletadoFeedbackPayload.DEFAULT_COLOR_RGB,
                OguhCompletadoFeedbackPayload.DEFAULT_DURATION_TICKS,
                true
        );
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (sp != null && !sp.hasDisconnected() && sp.connection != null) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }
}
