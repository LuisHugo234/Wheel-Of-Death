package com.luishugomod01.client.lugo;

import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class MomentoLugoClientState {

    private static MomentoLugoHudPayload payload = MomentoLugoHudPayload.inactivo();
    private static MomentoLugoBriefingPayload briefingPayload = MomentoLugoBriefingPayload.inactivo();
    private static float animProgress = 0.0F;

    private MomentoLugoClientState() {
    }

    public static void updateFromPayload(MomentoLugoHudPayload p) {
        payload = p != null ? p : MomentoLugoHudPayload.inactivo();
    }

    public static void updateFromBriefingPayload(MomentoLugoBriefingPayload p) {
        briefingPayload = p != null ? p : MomentoLugoBriefingPayload.inactivo();
    }

    public static void tick(Minecraft client) {
        float target = (payload != null && payload.active()) ? 1.0F : 0.0F;
        if (animProgress < target) {
            animProgress = Math.min(1.0F, animProgress + 0.16F);
        } else if (animProgress > target) {
            animProgress = Math.max(0.0F, animProgress - 0.16F);
        }
    }

    public static void reset() {
        payload = MomentoLugoHudPayload.inactivo();
        briefingPayload = MomentoLugoBriefingPayload.inactivo();
        animProgress = 0.0F;
    }

    public static MomentoLugoHudPayload getPayload() {
        return payload;
    }

    public static MomentoLugoBriefingPayload getBriefingPayload() {
        return briefingPayload;
    }

    public static float getAnimProgress() {
        return Mth.clamp(animProgress, 0.0F, 1.0F);
    }
}
