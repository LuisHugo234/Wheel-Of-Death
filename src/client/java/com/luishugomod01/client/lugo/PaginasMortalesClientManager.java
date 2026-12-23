package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PaginasMortalesClientManager {

    private static final long CAMERA_BLEND_MS = 350L;
    private static final long SQUASH_BLEND_MS = 140L;
    private static final long IMPACT_SHAKE_MS = 580L;

    private static final Map<UUID, PaginasMortalesSyncPayload.Aplastado> SQUASHED_MAP = new HashMap<>();

    private static PaginasMortalesSyncPayload current = null;
    private static long stateStartMs = 0L;
    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static long lastImpactMs = 0L;
    private static boolean lastImpactCrushed = false;
    private static boolean wasFocusing = false;
    private static boolean wasSquashCam = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private PaginasMortalesClientManager() {
    }

    public static void updateFromPayload(PaginasMortalesSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        SQUASHED_MAP.clear();
        if (payload.fase() == PaginasMortalesSyncPayload.FASE_IMPACTO && payload.aplastados() != null) {
            for (PaginasMortalesSyncPayload.Aplastado a : payload.aplastados()) {
                if (a != null && a.playerId() != null) {
                    SQUASHED_MAP.put(a.playerId(), a);
                }
            }
        }

        boolean nowSquashCam = isLocalPlayerSquashedInternal(payload);
        boolean nowFocusing = payload.enfocarCamara() || nowSquashCam;
        if (nowFocusing && !wasFocusing) {
            focusStartMs = now;
        } else if (!nowFocusing && wasFocusing) {
            if (wasSquashCam) {
                lastCamPos = null;
                focusEndMs = 0L;
            } else {
                focusEndMs = now;
            }
        }
        wasFocusing = nowFocusing;
        wasSquashCam = nowSquashCam;
        current = payload;
        stateStartMs = now;

        if (payload.fase() == PaginasMortalesSyncPayload.FASE_IMPACTO) {
            lastImpactMs = now;
            lastImpactCrushed = payload.jugadorAplastado();
        }
    }

    public static void reset() {
        SQUASHED_MAP.clear();
        current = null;
        stateStartMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        lastImpactMs = 0L;
        lastImpactCrushed = false;
        wasFocusing = false;
        wasSquashCam = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
    }

    public static PaginasMortalesSyncPayload getPayload() {
        return current;
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static boolean isPlayerSquashed(UUID uuid) {
        return current != null
                && current.active()
                && current.fase() == PaginasMortalesSyncPayload.FASE_IMPACTO
                && uuid != null
                && SQUASHED_MAP.containsKey(uuid);
    }

    private static boolean isLocalPlayerSquashedInternal(PaginasMortalesSyncPayload payload) {
        if (payload == null || !payload.active() || payload.fase() != PaginasMortalesSyncPayload.FASE_IMPACTO) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null && SQUASHED_MAP.containsKey(mc.player.getUUID())) {
            return true;
        }
        return payload.jugadorAplastado();
    }

    public static float getSquashScaleY() {
        long elapsed = getElapsedMs();
        if (elapsed < 70L) {
            return Mth.lerp(elapsed / 70.0F, 0.05F, 0.13F);
        }
        if (elapsed < 180L) {
            return Mth.lerp((elapsed - 70L) / 110.0F, 0.13F, 0.08F);
        }
        return 0.08F;
    }

    public static boolean isCinematicActive() {
        if (current != null && current.active() && (current.enfocarCamara() || isLocalPlayerSquashedInternal(current))) {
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

    public static float getPageAngleDegrees() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        int fase = current.fase();
        float p = getProgress();
        if (fase == PaginasMortalesSyncPayload.FASE_TELEGRAPH) {
            if (p <= 0.35F) {
                float u = p / 0.35F;
                return 84.0F * easeOutBackSubtle(u);
            }
            float holdMs = getElapsedMs() - current.duracionMs() * 0.35F;
            if (current.tier() >= 3) {
                float ramp = Mth.clamp((p - 0.35F) / 0.65F, 0.0F, 1.0F);
                float amp = Mth.lerp(ramp, 1.1F, 2.0F);
                float freq = Mth.lerp(ramp, 0.020F, 0.046F);
                return 84.0F + Mth.sin(holdMs * freq) * amp;
            }
            float osc = Mth.sin(holdMs * 0.016F) * 1.1F;
            return 84.0F + osc;
        }
        if (fase == PaginasMortalesSyncPayload.FASE_CAIDA) {
            float ease = p * p * p;
            return Mth.lerp(ease, 84.0F, 180.0F);
        }
        if (fase == PaginasMortalesSyncPayload.FASE_IMPACTO) {
            long elapsed = getElapsedMs();
            if (elapsed < 120L) {
                float frac = elapsed / 120.0F;
                float bounce = Mth.sin(frac * (float) Math.PI) * (1.0F - frac) * 3.0F;
                return 180.0F - bounce;
            }
            return 180.0F;
        }
        if (fase == PaginasMortalesSyncPayload.FASE_PASAR_HOJA) {
            return 180.0F;
        }
        return 0.0F;
    }

    public static float getPageAlpha() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        int fase = current.fase();
        if (fase == PaginasMortalesSyncPayload.FASE_TELEGRAPH
                || fase == PaginasMortalesSyncPayload.FASE_CAIDA
                || fase == PaginasMortalesSyncPayload.FASE_IMPACTO) {
            return 1.0F;
        }
        if (fase == PaginasMortalesSyncPayload.FASE_PASAR_HOJA) {
            return Mth.clamp(1.0F - getProgress(), 0.0F, 1.0F);
        }
        return 0.0F;
    }

    public static float getShadowAlpha() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        if (current.fase() == PaginasMortalesSyncPayload.FASE_CAIDA) {
            float frac = Mth.clamp((getPageAngleDegrees() - 84.0F) / 96.0F, 0.0F, 1.0F);
            return Mth.clamp((float) Math.pow(frac, 1.25D) * 0.62F, 0.0F, 0.62F);
        }
        return 0.0F;
    }

    public static float getImpactVignetteAlpha() {
        if (current == null || !current.active() || current.fase() != PaginasMortalesSyncPayload.FASE_IMPACTO) {
            return 0.0F;
        }
        float p = getProgress();
        float fade = p < 0.12F ? p / 0.12F : Math.max(0.0F, 1.0F - (p - 0.12F) / 0.88F);
        return current.jugadorAplastado() ? Mth.clamp(0.58F * fade, 0.0F, 0.60F) : Mth.clamp(0.24F * fade, 0.0F, 0.25F);
    }

    public static boolean isHudBarActive() {
        if (current == null || !current.active()) {
            return false;
        }
        return current.fase() == PaginasMortalesSyncPayload.FASE_TELEGRAPH
                || current.fase() == PaginasMortalesSyncPayload.FASE_CAIDA;
    }

    private static float easeOutBackSubtle(float t) {
        float u = Mth.clamp(t, 0.0F, 1.0F) - 1.0F;
        float c1 = 0.85F;
        float c3 = c1 + 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }

    private static float easeOutCubic(float t) {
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

        if (current != null && current.active()
                && current.fase() == PaginasMortalesSyncPayload.FASE_IMPACTO
                && isPlayerSquashed(player.getUUID())) {
            PaginasMortalesSyncPayload.Aplastado a = SQUASHED_MAP.get(player.getUUID());
            double cx = a != null ? a.x() : player.getX();
            double cy = current.pageY() + 0.42D;
            double cz = a != null ? a.z() : player.getZ();

            double dist = 3.4D;
            double camY = current.pageY() + 2.2D;
            double baseAngle = Math.toRadians(35.0D + getProgress() * 22.0D);
            double tx = cx + Math.cos(baseAngle) * dist;
            double tz = cz + Math.sin(baseAngle) * dist;
            Vec3 targetPos = new Vec3(tx, camY, tz);

            double dx = cx - targetPos.x;
            double dy = cy - targetPos.y;
            double dz = cz - targetPos.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - focusStartMs) / (float) SQUASH_BLEND_MS);
            Vec3 blendedPos = eyePos.lerp(targetPos, enterT);
            float blendedYaw = Mth.rotLerp(enterT, eyeYaw, targetYaw);
            float blendedPitch = Mth.lerp(enterT, eyePitch, targetPitch);
            float blendedFov = Mth.lerp(enterT, 0.0F, -6.0F);

            lastCamPos = blendedPos;
            lastCamYaw = blendedYaw;
            lastCamPitch = blendedPitch;
            lastCamFovDelta = blendedFov;
            return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
        }

        if (current != null && current.active() && current.enfocarCamara()) {
            double cx = current.spineX() + 0.5D;
            double cy = current.pageY() - 1.2D;
            double cz = current.pageCenterZ();

            float p = getProgress();
            double sizeScale = current.pageSize() / 11.0D;
            double angleRad = Math.PI * 0.25D + Math.PI * 2.0D * p;
            double radius = 21.5D * sizeScale;
            double camY = current.pageY() + 14.0D * sizeScale + Math.sin(Math.PI * 2.0D * p) * 0.8D;

            double tx = cx + Math.cos(angleRad) * radius;
            double tz = cz + Math.sin(angleRad) * radius;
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
            float blendedFov = Mth.lerp(enterT, 0.0F, -4.0F);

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
                Vec3 blendedPos = lastCamPos.lerp(eyePos, exitT);
                float blendedYaw = Mth.rotLerp(exitT, lastCamYaw, eyeYaw);
                float blendedPitch = Mth.lerp(exitT, lastCamPitch, eyePitch);
                float blendedFov = Mth.lerp(exitT, lastCamFovDelta, 0.0F);
                return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
            }
            lastCamPos = null;
        }
        return null;
    }

    private static float getShakeAmplitude() {
        if (lastImpactMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastImpactMs;
        if (dt >= 0L && dt < IMPACT_SHAKE_MS) {
            float decay = 1.0F - ((float) dt / (float) IMPACT_SHAKE_MS);
            float base = lastImpactCrushed ? 3.4F : 1.8F;
            return base * decay * decay;
        }
        return 0.0F;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 29.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 34.0D) * amp * 0.78D);
    }
}
