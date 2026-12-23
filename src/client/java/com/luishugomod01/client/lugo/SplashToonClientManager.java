package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.SplashToonSyncPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class SplashToonClientManager {

    private static final long CAMERA_ENTER_MS = 450L;
    private static final long CAMERA_EXIT_MS = 380L;
    private static final long REVEAL_SHAKE_MS = 550L;

    private static SplashToonSyncPayload current = null;
    private static long stateStartMs = 0L;
    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static long revealShakeStartMs = 0L;
    private static boolean wasFocusing = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private SplashToonClientManager() {
    }

    public static void updateFromPayload(SplashToonSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        boolean nowFocusing = payload.enfocarCamara();
        if (nowFocusing && !wasFocusing) {
            focusStartMs = now;
        } else if (!nowFocusing && wasFocusing) {
            focusEndMs = now;
        }
        wasFocusing = nowFocusing;

        if (payload.fase() == SplashToonSyncPayload.FASE_REVELACION_GANADOR) {
            revealShakeStartMs = now;
        }

        current = payload;
        stateStartMs = now;
    }

    public static void reset() {
        current = null;
        stateStartMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        revealShakeStartMs = 0L;
        wasFocusing = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
    }

    public static SplashToonSyncPayload getPayload() {
        return current;
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static boolean isCinematicActive() {
        if (current != null && current.active() && current.enfocarCamara()) {
            return true;
        }
        if (lastCamPos != null && focusEndMs > 0L) {
            long sinceEnd = System.currentTimeMillis() - focusEndMs;
            return sinceEnd >= 0L && sinceEnd < CAMERA_EXIT_MS;
        }
        return false;
    }

    public static boolean isHudVerdictActive() {
        if (current == null || !current.active()) {
            return false;
        }
        return current.fase() == SplashToonSyncPayload.FASE_CONTEO_FINAL
                || current.fase() == SplashToonSyncPayload.FASE_REVELACION_GANADOR;
    }

    public static long getElapsedMs() {
        if (current == null) {
            return 0L;
        }
        return Math.max(0L, System.currentTimeMillis() - stateStartMs);
    }

    public static float getProgress() {
        if (current == null) {
            return 0.0F;
        }
        int dur = Math.max(1, current.duracionMs());
        return Mth.clamp((float) getElapsedMs() / (float) dur, 0.0F, 1.0F);
    }

    public static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }

    public static int getDisplayedNaranja() {
        if (current == null || !current.active()) {
            return 0;
        }
        if (current.fase() == SplashToonSyncPayload.FASE_CONTEO_FINAL) {
            float frac = easeOutCubic(getProgress());
            return Mth.clamp(Math.round(current.porcentajeNaranja() * frac), 0, 100);
        }
        return Mth.clamp(current.porcentajeNaranja(), 0, 100);
    }

    public static int getDisplayedCian() {
        if (current == null || !current.active()) {
            return 0;
        }
        if (current.fase() == SplashToonSyncPayload.FASE_CONTEO_FINAL) {
            float frac = easeOutCubic(getProgress());
            return Mth.clamp(Math.round(current.porcentajeCian() * frac), 0, 100);
        }
        return Mth.clamp(current.porcentajeCian(), 0, 100);
    }

    public static ReviveRitualClientManager.CameraPose computeCinematicCamera(LocalPlayer player, float partialTick) {
        if (player == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        Vec3 eyePos = player.getEyePosition(partialTick);
        float eyeYaw = player.getViewYRot(partialTick);
        float eyePitch = player.getViewXRot(partialTick);

        if (current != null && current.active() && current.enfocarCamara()) {
            double cx = current.arenaCenterX();
            double cy = current.arenaCenterY() + 0.5D;
            double cz = current.arenaCenterZ();
            float p = getProgress();

            double angleDeg;
            double radius;
            double height;
            float fovDelta;

            if (current.fase() == SplashToonSyncPayload.FASE_REVELACION_GANADOR) {
                float ep = easeOutCubic(p);
                angleDeg = Mth.lerp(ep, 12.0F, 38.0F);
                radius = Mth.lerp(ep, 9.0F, 10.5F);
                height = Mth.lerp(ep, 35.0F, 30.5F);
                fovDelta = Mth.lerp(ep, 4.0F, -1.0F);
            } else {
                angleDeg = Mth.lerp(p, 0.0F, 12.0F);
                radius = 9.0D;
                height = 35.0D;
                fovDelta = 4.0F;
            }

            double angleRad = Math.toRadians(angleDeg);
            double tx = cx + Math.sin(angleRad) * radius;
            double ty = current.arenaCenterY() + height;
            double tz = cz + Math.cos(angleRad) * radius;
            Vec3 targetPos = new Vec3(tx, ty, tz);

            double dx = cx - targetPos.x;
            double dy = cy - targetPos.y;
            double dz = cz - targetPos.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - focusStartMs) / (float) CAMERA_ENTER_MS);
            Vec3 blendedPos = eyePos.lerp(targetPos, enterT);
            float blendedYaw = Mth.rotLerp(enterT, eyeYaw, targetYaw);
            float blendedPitch = Mth.lerp(enterT, eyePitch, targetPitch);
            float blendedFov = Mth.lerp(enterT, 0.0F, fovDelta);

            lastCamPos = blendedPos;
            lastCamYaw = blendedYaw;
            lastCamPitch = blendedPitch;
            lastCamFovDelta = blendedFov;
            return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
        }

        if (lastCamPos != null && focusEndMs > 0L) {
            long sinceEnd = now - focusEndMs;
            if (sinceEnd >= 0L && sinceEnd < CAMERA_EXIT_MS) {
                float exitT = easeOutCubic((float) sinceEnd / (float) CAMERA_EXIT_MS);
                float safePitch = Mth.clamp(eyePitch, -20.0F, 18.0F);
                Vec3 blendedPos = lastCamPos.lerp(eyePos, exitT);
                float blendedYaw = Mth.rotLerp(exitT, lastCamYaw, eyeYaw);
                float blendedPitch = Mth.lerp(exitT, lastCamPitch, safePitch);
                float blendedFov = Mth.lerp(exitT, lastCamFovDelta, 0.0F);
                return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
            }
            lastCamPos = null;
        }
        return null;
    }

    private static float getShakeAmplitude() {
        if (revealShakeStartMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - revealShakeStartMs;
        if (dt < 0L || dt >= REVEAL_SHAKE_MS) {
            return 0.0F;
        }
        float decay = 1.0F - ((float) dt / (float) REVEAL_SHAKE_MS);
        return 1.35F * decay * decay;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 25.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 29.0D) * amp * 0.75D);
    }
}
