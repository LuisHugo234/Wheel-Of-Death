package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ConstruirMemoriaClientManager {

    private static final long CAMERA_BLEND_MS = 350L;
    private static final long SCAN_SWEEP_MS = 2200L;
    private static final long ELIMINATION_SHAKE_MS = 750L;

    private static ConstruirMemoriaSyncPayload current = null;
    private static long stateStartMs = 0L;
    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static long lastEliminationMs = 0L;
    private static boolean wasFocusing = false;
    private static boolean currentHasErrors = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private ConstruirMemoriaClientManager() {
    }

    public static void updateFromPayload(ConstruirMemoriaSyncPayload payload) {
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
        current = payload;
        stateStartMs = now;

        boolean hasErr = false;
        int[] celdas = payload.celdas();
        if (celdas != null) {
            for (int packed : celdas) {
                int st = (packed >>> 24) & 0xFF;
                if (st == ConstruirMemoriaSyncPayload.CELDA_INCORRECTO || st == ConstruirMemoriaSyncPayload.CELDA_FALTANTE) {
                    hasErr = true;
                    break;
                }
            }
        }
        currentHasErrors = hasErr;

        if (payload.fase() == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA
                && payload.estadoResultado() == ConstruirMemoriaSyncPayload.RESULTADO_ELIMINADO) {
            lastEliminationMs = now;
        }
    }

    public static void reset() {
        current = null;
        stateStartMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        lastEliminationMs = 0L;
        wasFocusing = false;
        currentHasErrors = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
    }

    public static ConstruirMemoriaSyncPayload getPayload() {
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
            return sinceEnd >= 0L && sinceEnd < CAMERA_BLEND_MS;
        }
        return false;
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

    public static float getScanFraction() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        if (current.fase() == ConstruirMemoriaSyncPayload.FASE_ESCANEO) {
            return Mth.clamp((float) getElapsedMs() / (float) SCAN_SWEEP_MS, 0.0F, 1.0F);
        }
        if (current.fase() == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA) {
            return 1.0F;
        }
        return 0.0F;
    }

    public static int getDisplayedPercent() {
        if (current == null || !current.active()) {
            return 0;
        }
        float frac = easeOutCubic(getScanFraction());
        return Mth.clamp(Math.round(current.porcentajeFinal() * frac), 0, 100);
    }

    public static boolean isHudBarActive() {
        if (current == null || !current.active()) {
            return false;
        }
        return current.fase() == ConstruirMemoriaSyncPayload.FASE_ESCANEO
                || current.fase() == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA;
    }

    public static float getRedVignetteAlpha() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        if (current.fase() != ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA
                || current.estadoResultado() != ConstruirMemoriaSyncPayload.RESULTADO_ELIMINADO) {
            return 0.0F;
        }
        float p = getProgress();
        float pulse = 0.65F + 0.35F * Mth.sin(getElapsedMs() * 0.016F);
        float fade = p < 0.15F ? p / 0.15F : (p > 0.85F ? (1.0F - p) / 0.15F : 1.0F);
        return Mth.clamp(0.55F * pulse * fade, 0.0F, 0.6F);
    }

    public static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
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
            double cx = current.padMinX() + 2.5D;
            double cy = current.padMinY() + 2.5D;
            double cz = current.padMinZ() + 2.5D;

            float p = getProgress();
            double angleRad;
            double radius;
            double camY;
            float fovDelta;

            if (current.fase() == ConstruirMemoriaSyncPayload.FASE_CELEBRACION_FINAL) {
                angleRad = Math.toRadians(current.facingYaw()) + Math.PI * 2.0D * p;
                radius = 5.8D;
                camY = current.padMinY() + 5.0D + Math.sin(Math.PI * 2.0D * p) * 0.35D;
                fovDelta = -5.0F;
            } else {
                double sweepDeg = current.fase() == ConstruirMemoriaSyncPayload.FASE_ESCANEO
                        ? Mth.lerp(p, -18.0D, 18.0D)
                        : Mth.lerp(p, 18.0D, -10.0D);
                angleRad = Math.toRadians(current.facingYaw() + sweepDeg);
                radius = 5.6D;
                camY = current.padMinY() + 5.1D;
                fovDelta = -4.0F;
            }

            double tx = cx + Math.sin(angleRad) * radius;
            double tz = cz + Math.cos(angleRad) * radius;
            Vec3 targetPos = new Vec3(tx, camY, tz);

            double dx = cx - targetPos.x;
            double dy = cy - targetPos.y;
            double dz = cz - targetPos.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - focusStartMs) / (float) CAMERA_BLEND_MS);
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
            if (sinceEnd >= 0L && sinceEnd < CAMERA_BLEND_MS) {
                float exitT = easeOutCubic((float) sinceEnd / (float) CAMERA_BLEND_MS);
                float safePitch = Mth.clamp(eyePitch, -18.0F, 14.0F);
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
        long now = System.currentTimeMillis();
        float amp = 0.0F;
        if (current != null && current.active()
                && current.fase() == ConstruirMemoriaSyncPayload.FASE_ESCANEO
                && currentHasErrors) {
            amp = Math.max(amp, 0.18F);
        }
        if (lastEliminationMs > 0L) {
            long dt = now - lastEliminationMs;
            if (dt >= 0L && dt < ELIMINATION_SHAKE_MS) {
                float decay = 1.0F - ((float) dt / (float) ELIMINATION_SHAKE_MS);
                amp = Math.max(amp, 2.8F * decay * decay);
            }
        }
        return amp;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 27.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 31.0D) * amp * 0.72D);
    }
}
