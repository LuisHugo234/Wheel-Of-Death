package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BarridoInfernalClientManager {

    private static final long CAMERA_BLEND_MS = 380L;
    private static final long ALERTA_DURATION_MS = 1800L;
    private static final long SHAKE_DURATION_MS = 320L;
    private static final long FLASH_DURATION_MS = 240L;
    private static final long IMPACT_RING_DURATION_MS = 350L;

    private static BarridoInfernalSyncPayload current = null;
    private static long lastSyncMs = 0L;
    private static float renderLowAngle = 0.0F;
    private static float renderHighAngle = 180.0F;
    private static float renderHighDeploy = 0.0F;

    private static long lastAlertMs = 0L;
    private static int activeAlert = BarridoInfernalSyncPayload.ALERTA_NINGUNA;

    private static int lastHitId = 0;
    private static long lastHitMs = 0L;

    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static boolean wasFocusing = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private BarridoInfernalClientManager() {
    }

    public static void updateFromPayload(BarridoInfernalSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        if (current == null || !current.active()) {
            renderLowAngle = payload.lowAngleDeg();
            renderHighAngle = payload.highAngleDeg();
            renderHighDeploy = payload.highBarDeployProgress();
            lastHitId = payload.golpeRecienteId();
        } else {
            float errLow = Mth.wrapDegrees(payload.lowAngleDeg() - renderLowAngle);
            renderLowAngle = normDeg(renderLowAngle + errLow * 0.45F);
            float errHigh = Mth.wrapDegrees(payload.highAngleDeg() - renderHighAngle);
            renderHighAngle = normDeg(renderHighAngle + errHigh * 0.45F);
            renderHighDeploy = Mth.lerp(0.5F, renderHighDeploy, payload.highBarDeployProgress());
            if (payload.golpeRecienteId() != lastHitId) {
                lastHitId = payload.golpeRecienteId();
                lastHitMs = now;
            }
        }

        if (payload.alertaEvento() != BarridoInfernalSyncPayload.ALERTA_NINGUNA
                && (payload.alertaEvento() != activeAlert || now - lastAlertMs >= ALERTA_DURATION_MS)) {
            activeAlert = payload.alertaEvento();
            lastAlertMs = now;
        } else if (payload.alertaEvento() == BarridoInfernalSyncPayload.ALERTA_NINGUNA && now - lastAlertMs >= ALERTA_DURATION_MS) {
            activeAlert = BarridoInfernalSyncPayload.ALERTA_NINGUNA;
        }

        boolean nowFocus = payload.enfocarCamara();
        if (nowFocus && !wasFocusing) {
            focusStartMs = now;
        } else if (!nowFocus && wasFocusing) {
            focusEndMs = now;
        }
        wasFocusing = nowFocus;

        current = payload;
        lastSyncMs = now;
    }

    public static void reset() {
        current = null;
        lastSyncMs = 0L;
        renderLowAngle = 0.0F;
        renderHighAngle = 180.0F;
        renderHighDeploy = 0.0F;
        lastAlertMs = 0L;
        activeAlert = BarridoInfernalSyncPayload.ALERTA_NINGUNA;
        lastHitId = 0;
        lastHitMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        wasFocusing = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static BarridoInfernalSyncPayload getPayload() {
        return current;
    }

    public static float getInterpolatedLowAngleDeg() {
        if (current == null) {
            return 0.0F;
        }
        if (current.fase() != BarridoInfernalSyncPayload.FASE_JUGANDO) {
            return current.lowAngleDeg();
        }
        double dtSec = Mth.clamp((System.currentTimeMillis() - lastSyncMs) / 1000.0D, 0.0D, 1.5D);
        float pred = normDeg((float) (current.lowAngleDeg() + current.lowSpeedDegPerSec() * dtSec));
        float diff = Mth.wrapDegrees(pred - renderLowAngle);
        renderLowAngle = normDeg(renderLowAngle + diff * 0.35F);
        return renderLowAngle;
    }

    public static float getInterpolatedHighAngleDeg() {
        if (current == null) {
            return 180.0F;
        }
        if (!current.highBarActive() || current.fase() != BarridoInfernalSyncPayload.FASE_JUGANDO) {
            return current.highAngleDeg();
        }
        double dtSec = Mth.clamp((System.currentTimeMillis() - lastSyncMs) / 1000.0D, 0.0D, 1.5D);
        float pred = normDeg((float) (current.highAngleDeg() + current.highSpeedDegPerSec() * dtSec));
        float diff = Mth.wrapDegrees(pred - renderHighAngle);
        renderHighAngle = normDeg(renderHighAngle + diff * 0.35F);
        return renderHighAngle;
    }

    public static float getInterpolatedHighDeploy() {
        if (current == null || !current.highBarActive()) {
            return 0.0F;
        }
        float dtSec = Mth.clamp((System.currentTimeMillis() - lastSyncMs) / 1000.0F, 0.0F, 1.0F);
        float target = Mth.clamp(current.highBarDeployProgress() + dtSec * 1.25F, 0.0F, 1.0F);
        renderHighDeploy = Mth.lerp(0.35F, renderHighDeploy, target);
        return renderHighDeploy;
    }

    public static int getActiveAlert() {
        if (!isActive() || activeAlert == BarridoInfernalSyncPayload.ALERTA_NINGUNA) {
            return BarridoInfernalSyncPayload.ALERTA_NINGUNA;
        }
        long dt = System.currentTimeMillis() - lastAlertMs;
        return (dt >= 0L && dt < ALERTA_DURATION_MS) ? activeAlert : BarridoInfernalSyncPayload.ALERTA_NINGUNA;
    }

    public static float getAlertProgress() {
        if (lastAlertMs <= 0L) {
            return 1.0F;
        }
        return Mth.clamp((float) (System.currentTimeMillis() - lastAlertMs) / (float) ALERTA_DURATION_MS, 0.0F, 1.0F);
    }

    public static int getInterpolatedSectorWarnMs() {
        if (current == null || current.sectorWarningProgressMs() <= 0) {
            return 0;
        }
        long dt = Math.max(0L, System.currentTimeMillis() - lastSyncMs);
        return (int) Math.min(3200L, current.sectorWarningProgressMs() + dt);
    }

    public static float getImpactRingProgress() {
        if (lastHitMs <= 0L || !isActive()) {
            return -1.0F;
        }
        long dt = System.currentTimeMillis() - lastHitMs;
        if (dt < 0L || dt >= IMPACT_RING_DURATION_MS) {
            return -1.0F;
        }
        return (float) dt / (float) IMPACT_RING_DURATION_MS;
    }

    public static float getHitFlashAlpha() {
        if (lastHitMs <= 0L || !isActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastHitMs;
        if (dt < 0L || dt >= FLASH_DURATION_MS) {
            return 0.0F;
        }
        float f = 1.0F - (dt / (float) FLASH_DURATION_MS);
        return Mth.clamp(f * f * 0.34F, 0.0F, 0.34F);
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 33.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 39.0D) * amp * 0.72D);
    }

    private static float getShakeAmplitude() {
        if (lastHitMs <= 0L || !isActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastHitMs;
        if (dt >= 0L && dt < SHAKE_DURATION_MS) {
            float decay = 1.0F - (dt / (float) SHAKE_DURATION_MS);
            return 2.4F * decay * decay;
        }
        return 0.0F;
    }

    public static boolean isHudVisible() {
        if (current == null || !current.active()) {
            return false;
        }
        if (current.fase() != BarridoInfernalSyncPayload.FASE_PREPARACION
                && current.fase() != BarridoInfernalSyncPayload.FASE_JUGANDO) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && !mc.player.isSpectator();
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

    public static ReviveRitualClientManager.CameraPose computeCinematicCamera(LocalPlayer player, float partialTick) {
        if (player == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        Vec3 eyePos = player.getEyePosition(partialTick);
        float eyeYaw = player.getViewYRot(partialTick);
        float eyePitch = player.getViewXRot(partialTick);

        if (current != null && current.active() && current.enfocarCamara()) {
            double cx;
            double cy;
            double cz;
            Vec3 targetPos;
            float targetFov;

            if (current.fase() == BarridoInfernalSyncPayload.FASE_CAIDO) {
                cx = current.ultimoImpactoX();
                cy = current.ultimoImpactoY() + 0.4D;
                cz = current.ultimoImpactoZ();
                double toHubX = current.hubX() - cx;
                double toHubZ = current.hubZ() - cz;
                double len = Math.max(0.01D, Math.sqrt(toHubX * toHubX + toHubZ * toHubZ));
                targetPos = new Vec3(cx + (toHubX / len) * 3.6D, cy + 4.2D, cz + (toHubZ / len) * 3.6D);
                targetFov = -1.0F;
            } else {
                cx = current.hubX();
                cy = current.hubY() + 1.0D;
                cz = current.hubZ();
                double radius = current.ringRadius() + 6.5D;
                double camY = current.hubY() + 10.0D;
                double orbitRad = (now % 9000L) / 9000.0D * Math.PI * 2.0D;
                targetPos = new Vec3(cx + Math.cos(orbitRad) * radius, camY, cz + Math.sin(orbitRad) * radius);
                targetFov = -2.0F;
            }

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
            float blendedFov = Mth.lerp(enterT, 0.0F, targetFov);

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
                return new ReviveRitualClientManager.CameraPose(
                        lastCamPos.lerp(eyePos, exitT),
                        Mth.rotLerp(exitT, lastCamYaw, eyeYaw),
                        Mth.lerp(exitT, lastCamPitch, eyePitch),
                        Mth.lerp(exitT, lastCamFovDelta, 0.0F)
                );
            }
            lastCamPos = null;
        }
        return null;
    }

    private static float normDeg(float deg) {
        float r = deg % 360.0F;
        return r < 0.0F ? r + 360.0F : r;
    }

    private static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }
}
