package com.luishugomod01.client.oguh;

import com.luishugomod01.network.SupernovaOguhSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class SupernovaOguhClientManager {

    private static boolean active = false;
    private static String dimensionId = "";
    private static double starX = 0.0;
    private static double starY = 230.0;
    private static double starZ = 0.0;
    private static double bunkerX = 0.0;
    private static double bunkerY = 64.0;
    private static double bunkerZ = 0.0;
    private static int fase = SupernovaOguhSyncPayload.FASE_INACTIVO;
    private static int tiempoRestanteTicks = 0;
    private static int tiempoTotalTicks = 3600;
    private static float targetIntensidad01 = 0.0f;
    private static float smoothIntensidad01 = 0.0f;
    private static boolean jugadorEnBunker = false;
    private static boolean compuertaCerrada = false;

    private static long activeStartNano = 0L;
    private static long lastFrameNano = 0L;
    private static long implosionStartNano = 0L;
    private static long detonationStartNano = 0L;
    private static long dissipateStartNano = 0L;
    private static long lastSyncMs = 0L;
    private static String lastClientDim = "";

    private SupernovaOguhClientManager() {
    }

    public static void manejarSync(SupernovaOguhSyncPayload payload) {
        if (payload == null || !payload.active() || payload.fase() == SupernovaOguhSyncPayload.FASE_INACTIVO) {
            reset();
            return;
        }
        int prevFase = fase;
        long nowNano = System.nanoTime();
        if (!active) {
            activeStartNano = nowNano;
            lastFrameNano = nowNano;
            smoothIntensidad01 = Mth.clamp(payload.intensidad01(), 0.0f, 1.0f);
            implosionStartNano = 0L;
        }
        active = true;
        dimensionId = payload.dimensionId() != null ? payload.dimensionId() : "";
        starX = payload.starX();
        starY = payload.starY();
        starZ = payload.starZ();
        bunkerX = payload.bunkerX();
        bunkerY = payload.bunkerY();
        bunkerZ = payload.bunkerZ();
        fase = payload.fase();
        tiempoRestanteTicks = Math.max(0, payload.tiempoRestanteTicks());
        tiempoTotalTicks = Math.max(1, payload.tiempoTotalTicks());
        targetIntensidad01 = Mth.clamp(payload.intensidad01(), 0.0f, 1.0f);
        jugadorEnBunker = payload.jugadorEnBunker();
        compuertaCerrada = payload.compuertaCerrada();
        lastSyncMs = System.currentTimeMillis();

        if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO && tiempoRestanteTicks <= 40 && implosionStartNano == 0L) {
            implosionStartNano = nowNano;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_DETONACION && prevFase != SupernovaOguhSyncPayload.FASE_DETONACION) {
            detonationStartNano = nowNano;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO && prevFase != SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            dissipateStartNano = nowNano;
        }
    }

    public static void tick(Minecraft client) {
        if (client == null || client.level == null) {
            if (active) {
                reset();
            }
            return;
        }
        String currentDim = client.level.dimension().identifier().toString();
        if (!lastClientDim.isEmpty() && !lastClientDim.equals(currentDim)) {
            reset();
        }
        lastClientDim = currentDim;
        if (active && lastSyncMs > 0L && (System.currentTimeMillis() - lastSyncMs) > 10000L) {
            reset();
        }
    }

    public static void reset() {
        active = false;
        dimensionId = "";
        starX = 0.0;
        starY = 230.0;
        starZ = 0.0;
        bunkerX = 0.0;
        bunkerY = 64.0;
        bunkerZ = 0.0;
        fase = SupernovaOguhSyncPayload.FASE_INACTIVO;
        tiempoRestanteTicks = 0;
        tiempoTotalTicks = 3600;
        targetIntensidad01 = 0.0f;
        smoothIntensidad01 = 0.0f;
        jugadorEnBunker = false;
        compuertaCerrada = false;
        activeStartNano = 0L;
        lastFrameNano = 0L;
        implosionStartNano = 0L;
        detonationStartNano = 0L;
        dissipateStartNano = 0L;
        lastSyncMs = 0L;
    }

    public static boolean isActive() {
        return active;
    }

    public static String getDimensionId() {
        return dimensionId;
    }

    public static double getStarX() {
        return starX;
    }

    public static double getStarY() {
        return starY;
    }

    public static double getStarZ() {
        return starZ;
    }

    public static double getBunkerX() {
        return bunkerX;
    }

    public static double getBunkerY() {
        return bunkerY;
    }

    public static double getBunkerZ() {
        return bunkerZ;
    }

    public static int getFase() {
        return fase;
    }

    public static int getTiempoRestanteTicks() {
        return tiempoRestanteTicks;
    }

    public static int getTiempoTotalTicks() {
        return tiempoTotalTicks;
    }

    public static boolean isJugadorEnBunker() {
        return jugadorEnBunker;
    }

    public static boolean isCompuertaCerrada() {
        return compuertaCerrada;
    }

    public static float getActiveElapsedSec() {
        if (!active || activeStartNano == 0L) {
            return 0.0f;
        }
        return Math.max(0.0f, (System.nanoTime() - activeStartNano) * 1.0e-9f);
    }

    public static boolean shouldOverrideSky() {
        if (!active) {
            return false;
        }
        return getActiveElapsedSec() >= 4.5f || fase >= SupernovaOguhSyncPayload.FASE_SELLANDO;
    }

    public static boolean shouldSuppressOguhHeadbuttAudio() {
        return shouldOverrideSky();
    }

    public static boolean allowSupernovaSonicCharge() {
        return isImploding();
    }

    public static boolean allowSupernovaSonicBoom() {
        return active && fase == SupernovaOguhSyncPayload.FASE_DETONACION;
    }

    public static float getSkyCover01() {
        if (!shouldOverrideSky()) {
            return 0.0f;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            return getDissipateFade01();
        }
        if (fase >= SupernovaOguhSyncPayload.FASE_SELLANDO) {
            return 1.0f;
        }
        float elapsed = getActiveElapsedSec();
        float u = Mth.clamp((elapsed - 4.5f) / 1.8f, 0.0f, 1.0f);
        return u * u * (3.0f - 2.0f * u);
    }

    public static float getSupernovaAppear01() {
        if (!shouldOverrideSky()) {
            return 0.0f;
        }
        if (fase >= SupernovaOguhSyncPayload.FASE_SELLANDO) {
            return 1.0f;
        }
        float elapsed = getActiveElapsedSec();
        float u = Mth.clamp((elapsed - 4.5f) / 1.8f, 0.0f, 1.0f);
        return u * u * (3.0f - 2.0f * u);
    }

    public static float getStarAzimuthRad() {
        double dx = starX - bunkerX;
        double dz = starZ - bunkerZ;
        if ((dx * dx + dz * dz) < 1.0) {
            return 0.65f;
        }
        return (float) Math.atan2(dz, dx);
    }

    public static boolean isImploding() {
        return active && fase == SupernovaOguhSyncPayload.FASE_SELLANDO && tiempoRestanteTicks <= 40;
    }

    public static float getImplosionProgress01() {
        if (!active) {
            return 0.0f;
        }
        if (fase >= SupernovaOguhSyncPayload.FASE_DETONACION) {
            return 1.0f;
        }
        if (!isImploding()) {
            return 0.0f;
        }
        if (implosionStartNano == 0L) {
            return Mth.clamp(1.0f - (tiempoRestanteTicks / 40.0f), 0.0f, 1.0f);
        }
        float elapsed = Math.max(0.0f, (System.nanoTime() - implosionStartNano) * 1.0e-9f);
        return Mth.clamp(elapsed / 2.0f, 0.0f, 1.0f);
    }

    public static float getSmoothIntensidad01() {
        if (!active) {
            return 0.0f;
        }
        long nowNano = System.nanoTime();
        if (lastFrameNano == 0L) {
            lastFrameNano = nowNano;
        }
        float dt = Mth.clamp((nowNano - lastFrameNano) * 1.0e-9f, 0.0005f, 0.1f);
        lastFrameNano = nowNano;
        float k = 1.0f - (float) Math.exp(-dt * 8.0f);
        smoothIntensidad01 = Mth.lerp(k, smoothIntensidad01, targetIntensidad01);
        return Mth.clamp(smoothIntensidad01, 0.0f, 1.0f);
    }

    public static float getDetonationElapsedSec() {
        if (!active || fase < SupernovaOguhSyncPayload.FASE_DETONACION || detonationStartNano == 0L) {
            return 0.0f;
        }
        return Math.max(0.0f, (System.nanoTime() - detonationStartNano) * 1.0e-9f);
    }

    public static float getDissipateFade01() {
        if (!active || fase != SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            return 1.0f;
        }
        if (dissipateStartNano == 0L) {
            return targetIntensidad01;
        }
        float sec = Math.max(0.0f, (System.nanoTime() - dissipateStartNano) * 1.0e-9f);
        float u = Mth.clamp(1.0f - (sec / 2.4f), 0.0f, 1.0f);
        return u * u * (3.0f - 2.0f * u);
    }

    private static float getShakeAmplitude() {
        if (!active) {
            return 0.0f;
        }
        float damp = jugadorEnBunker ? 0.32f : 1.0f;
        if (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO) {
            if (tiempoRestanteTicks > 400) {
                return 0.0f;
            }
            float u = 1.0f - Mth.clamp(tiempoRestanteTicks / 400.0f, 0.0f, 1.0f);
            return (0.14f + 0.52f * u * u) * damp;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO) {
            float u = 1.0f - Mth.clamp(tiempoRestanteTicks / 160.0f, 0.0f, 1.0f);
            float base = 0.55f + 0.60f * u;
            if (isImploding()) {
                float imp = getImplosionProgress01();
                base += 0.95f * imp * imp;
            }
            return base * damp;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
            float detSec = getDetonationElapsedSec();
            float env = 1.0f - Mth.clamp(detSec / 15.0f, 0.0f, 1.0f) * 0.55f;
            float spike = detSec < 2.4f ? (1.0f + (1.0f - detSec / 2.4f) * 1.05f) : 1.0f;
            return 1.85f * env * spike * damp;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            return 0.50f * getDissipateFade01() * damp;
        }
        return 0.0f;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001f) {
            return 0.0f;
        }
        double t = System.nanoTime() * 1.0e-9;
        return (float) ((Math.sin(t * 43.0) * 0.65 + Math.cos(t * 71.0) * 0.35) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001f) {
            return 0.0f;
        }
        double t = System.nanoTime() * 1.0e-9;
        return (float) ((Math.cos(t * 53.0) * 0.65 + Math.sin(t * 89.0) * 0.35) * amp);
    }
}
