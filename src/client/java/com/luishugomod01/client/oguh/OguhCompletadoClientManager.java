package com.luishugomod01.client.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.OguhCompletadoFeedbackPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;

public final class OguhCompletadoClientManager {

    private static boolean active = false;
    private static int colorRgb = OguhCompletadoFeedbackPayload.DEFAULT_COLOR_RGB;
    private static long startTimeMs = 0L;
    private static long durationMs = OguhCompletadoFeedbackPayload.DEFAULT_DURATION_TICKS * 50L;

    private OguhCompletadoClientManager() {
    }

    public static void manejarFeedback(OguhCompletadoFeedbackPayload payload) {
        if (payload == null) {
            return;
        }
        active = true;
        colorRgb = payload.colorRgb() & 0xFFFFFF;
        durationMs = Math.max(400L, payload.duracionTicks() * 50L);
        startTimeMs = System.currentTimeMillis();

        if (payload.reproducirSonido()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(Ruleta_Hardcore.SONIDO_OGUH_COMPLETADO, 1.0f, 0.80f));
            }
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static int getColorRgb() {
        return colorRgb;
    }

    public static float getIntensity01(long nowMs) {
        if (!active) {
            return 0.0f;
        }
        long elapsed = nowMs - startTimeMs;
        if (elapsed < 0L) {
            return 0.0f;
        }
        if (elapsed >= durationMs) {
            active = false;
            return 0.0f;
        }
        float t = (float) elapsed;
        float fadeInEnd = Math.min(180.0f, durationMs * 0.25f);
        if (t <= fadeInEnd) {
            float u = t / fadeInEnd;
            return 1.0f - (1.0f - u) * (1.0f - u);
        }
        float outU = Mth.clamp((t - fadeInEnd) / Math.max(1.0f, durationMs - fadeInEnd), 0.0f, 1.0f);
        float baseFade = (1.0f - outU) * (1.0f - outU);
        float pulse = outU < 0.28f ? (0.90f + 0.14f * Mth.sin((outU / 0.28f) * Mth.PI)) : 1.0f;
        return Mth.clamp(baseFade * pulse, 0.0f, 1.0f);
    }

    public static void reset() {
        active = false;
        colorRgb = OguhCompletadoFeedbackPayload.DEFAULT_COLOR_RGB;
        startTimeMs = 0L;
        durationMs = OguhCompletadoFeedbackPayload.DEFAULT_DURATION_TICKS * 50L;
    }
}
