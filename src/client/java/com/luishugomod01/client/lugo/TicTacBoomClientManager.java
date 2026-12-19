package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.TicTacBoomSyncPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class TicTacBoomClientManager {

    private static final long CAMERA_BLEND_MS = 350L;
    private static final long DETONATION_SHAKE_MS = 900L;
    private static final long FLASH_DURATION_MS = 220L;

    private static TicTacBoomSyncPayload current = null;
    private static long stateStartMs = 0L;
    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static long lastDetonationMs = 0L;
    private static boolean wasFocusing = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private TicTacBoomClientManager() {
    }

    public static void updateFromPayload(TicTacBoomSyncPayload payload) {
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
        if (payload.estado() == TicTacBoomSyncPayload.ESTADO_DETONACION) {
            lastDetonationMs = now;
        }
    }

    public static void reset() {
        current = null;
        stateStartMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        lastDetonationMs = 0L;
        wasFocusing = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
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

    public static TicTacBoomSyncPayload getPayload() {
        return current;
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
        int dur = Math.max(1, current.duracionEstadoMs());
        return Mth.clamp((float) getElapsedMs() / (float) dur, 0.0F, 1.0F);
    }

    public static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }

    public static float easeOutBack(float t) {
        float c1 = 1.70158F;
        float c3 = c1 + 1.0F;
        float u = Mth.clamp(t, 0.0F, 1.0F) - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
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
            double radYaw = Math.toRadians(current.bombFacingYaw());
            double fx = -Math.sin(radYaw);
            double fz = Math.cos(radYaw);
            double rx = Math.cos(radYaw);
            double rz = Math.sin(radYaw);

            float p = getProgress();
            double dist = 9.2D;
            double sideOffset = 1.35D;
            double heightOffset = 1.05D;
            float fovDelta = -2.0F;

            if (current.estado() == TicTacBoomSyncPayload.ESTADO_PAUSA_MORTAL) {
                dist = Mth.lerp(easeOutCubic(p), 9.0D, 7.8D);
                sideOffset = Mth.lerp(p, 1.2D, 0.65D);
                fovDelta = Mth.lerp(p, -2.0F, -5.5F);
            } else if (current.estado() == TicTacBoomSyncPayload.ESTADO_SOBRECARGA) {
                dist = Mth.lerp(easeOutCubic(p), 7.8D, 7.2D);
                sideOffset = 0.55D;
                heightOffset = 1.35D;
                fovDelta = Mth.lerp(p, -5.5F, -8.0F);
            } else if (current.estado() == TicTacBoomSyncPayload.ESTADO_DETONACION) {
                dist = Mth.lerp(easeOutCubic(p), 7.2D, 10.2D);
                sideOffset = 0.8D;
                heightOffset = 1.6D;
                fovDelta = Mth.lerp(easeOutCubic(p), -6.0F, 5.0F);
            } else if (current.estado() == TicTacBoomSyncPayload.ESTADO_SEGURO) {
                dist = 9.4D;
                sideOffset = 1.1D;
                fovDelta = -1.5F;
            }

            Vec3 targetPos = new Vec3(
                    current.bombX() + fx * dist + rx * sideOffset,
                    current.bombY() + heightOffset,
                    current.bombZ() + fz * dist + rz * sideOffset
            );
            Vec3 lookTarget = new Vec3(current.bombX(), current.bombY() + 0.15D, current.bombZ());
            double dx = lookTarget.x - targetPos.x;
            double dy = lookTarget.y - targetPos.y;
            double dz = lookTarget.z - targetPos.z;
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
                float safePitch = Mth.clamp(eyePitch, -20.0F, 4.0F);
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
        if (current != null && current.active()) {
            long elapsed = getElapsedMs();
            float p = getProgress();
            if (current.estado() == TicTacBoomSyncPayload.ESTADO_PAUSA_MORTAL) {
                if ((elapsed >= 160L && elapsed <= 320L) || (elapsed >= 680L && elapsed <= 840L)) {
                    float beat = elapsed <= 320L
                            ? 1.0F - Math.abs(elapsed - 240L) / 80.0F
                            : 1.0F - Math.abs(elapsed - 760L) / 80.0F;
                    amp = Math.max(amp, 0.45F * Mth.clamp(beat, 0.0F, 1.0F));
                }
            } else if (current.estado() == TicTacBoomSyncPayload.ESTADO_SOBRECARGA) {
                amp = Math.max(amp, Mth.lerp(p * p, 0.12F, 1.85F));
            }
        }
        if (lastDetonationMs > 0L) {
            long dt = now - lastDetonationMs;
            if (dt >= 0L && dt < DETONATION_SHAKE_MS) {
                float decay = 1.0F - ((float) dt / (float) DETONATION_SHAKE_MS);
                amp = Math.max(amp, 4.2F * decay * decay);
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
        return (float) (Math.sin(t * 23.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 29.0D) * amp * 0.78D);
    }

    public static float getVignetteAlpha() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        float p = getProgress();
        if (current.estado() == TicTacBoomSyncPayload.ESTADO_PAUSA_MORTAL) {
            float fade = Math.min(1.0F, p * 4.0F);
            return 0.52F * fade;
        }
        if (current.estado() == TicTacBoomSyncPayload.ESTADO_SOBRECARGA) {
            float pulse = 0.5F + 0.5F * Mth.sin(getElapsedMs() * (0.012F + 0.025F * p));
            return (0.30F + 0.35F * p) * (0.65F + 0.35F * pulse);
        }
        return 0.0F;
    }

    public static int getVignetteRgb() {
        if (current != null && current.active() && current.estado() == TicTacBoomSyncPayload.ESTADO_SOBRECARGA) {
            return 0xC61A1A;
        }
        return 0x06060A;
    }

    public static float getFlashAlpha() {
        if (lastDetonationMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastDetonationMs;
        if (dt < 0L || dt >= FLASH_DURATION_MS) {
            return 0.0F;
        }
        float t = (float) dt / (float) FLASH_DURATION_MS;
        return 0.90F * (1.0F - easeOutCubic(t));
    }
}
