package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.LugoDiceAccionPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class LugoDiceClientManager {

    private static final long CAMERA_BLEND_MS = 350L;
    private static final long RAISE_ANIM_MS = 160L;
    private static final long LOWER_ANIM_MS = 180L;
    private static final long POST_AMAGUE_BANNER_MS = 750L;

    private static final class PlayerFlagAnim {
        int flag;
        int lastFlag;
        long changeMs;
        boolean raising;
    }

    private static final Map<UUID, PlayerFlagAnim> PLAYER_ANIMS = new HashMap<>();

    private static LugoDiceSyncPayload current = null;
    private static long stateStartMs = 0L;
    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static boolean wasFocusing = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private static int lastFaseAnim = LugoDiceSyncPayload.FASE_INACTIVO;
    private static int lastSentRound = -1;
    private static int lastSentFase = -1;
    private static long lastSentMs = 0L;
    private static int localOptimisticChoice = LugoDiceSyncPayload.ELECCION_NINGUNA;

    private static long flashStartMs = 0L;
    private static int flashRgb = 0x2EE66B;
    private static int lastLocalResultado = LugoDiceSyncPayload.RESULTADO_PENDIENTE;
    private static long lastShakeMs = 0L;
    private static long postAmagueBannerStartMs = 0L;
    private static boolean amagueTriggeredThisPhase = false;

    private LugoDiceClientManager() {
    }

    public static void updateFromPayload(LugoDiceSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        boolean phaseChanged = current == null
                || current.ronda() != payload.ronda()
                || current.fase() != payload.fase();

        int prevFase = current != null ? current.fase() : LugoDiceSyncPayload.FASE_INACTIVO;
        if (phaseChanged) {
            lastFaseAnim = current != null ? current.fase() : LugoDiceSyncPayload.FASE_ESPERA;
            stateStartMs = now;
            localOptimisticChoice = LugoDiceSyncPayload.ELECCION_NINGUNA;
            boolean prevEraAmague = prevFase == LugoDiceSyncPayload.FASE_AMAGUE_BLANCA
                    || prevFase == LugoDiceSyncPayload.FASE_AMAGUE_ROJA;
            if (prevEraAmague && payload.fase() == LugoDiceSyncPayload.FASE_ESPERA) {
                postAmagueBannerStartMs = now;
            }
            if (payload.fase() == LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                    || payload.fase() == LugoDiceSyncPayload.FASE_ORDEN_ROJA
                    || payload.fase() == LugoDiceSyncPayload.FASE_VEREDICTO
                    || payload.fase() == LugoDiceSyncPayload.FASE_CELEBRACION) {
                postAmagueBannerStartMs = 0L;
            }
            if (payload.fase() == LugoDiceSyncPayload.FASE_AMAGUE_BLANCA
                    || payload.fase() == LugoDiceSyncPayload.FASE_AMAGUE_ROJA) {
                amagueTriggeredThisPhase = false;
            }
        }

        boolean nowFocusing = payload.active();
        if (nowFocusing && !wasFocusing) {
            focusStartMs = now;
        } else if (!nowFocusing && wasFocusing) {
            focusEndMs = now;
        }
        wasFocusing = nowFocusing;

        if (payload.jugadores() != null) {
            Minecraft mcLocal = Minecraft.getInstance();
            UUID localId = (mcLocal != null && mcLocal.player != null) ? mcLocal.player.getUUID() : null;
            for (LugoDiceSyncPayload.EstadoJugador e : payload.jugadores()) {
                if (e == null) {
                    continue;
                }
                if (!amagueTriggeredThisPhase && e.resultado() == LugoDiceSyncPayload.RESULTADO_AMAGUE) {
                    amagueTriggeredThisPhase = true;
                    postAmagueBannerStartMs = now;
                }
                int desired = e.eleccion();
                if (desired == LugoDiceSyncPayload.ELECCION_NINGUNA && localId != null && localId.equals(e.playerId())) {
                    desired = localOptimisticChoice;
                }
                setPlayerAnimState(e.playerId(), desired, now);
            }
        }

        LugoDiceSyncPayload.EstadoJugador local = encontrarLocal(payload);
        if (local != null) {
            if (local.eleccion() != LugoDiceSyncPayload.ELECCION_NINGUNA) {
                localOptimisticChoice = local.eleccion();
            }
            int res = local.resultado();
            if (res != lastLocalResultado && res != LugoDiceSyncPayload.RESULTADO_PENDIENTE) {
                flashStartMs = now;
                if (res == LugoDiceSyncPayload.RESULTADO_ACIERTO) {
                    flashRgb = 0x2EE66B;
                } else {
                    flashRgb = 0xE62E2E;
                    lastShakeMs = now;
                }
            }
            lastLocalResultado = res;
        } else {
            lastLocalResultado = LugoDiceSyncPayload.RESULTADO_PENDIENTE;
        }

        current = payload;
    }

    public static void reset() {
        current = null;
        stateStartMs = 0L;
        focusStartMs = 0L;
        focusEndMs = 0L;
        wasFocusing = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
        lastFaseAnim = LugoDiceSyncPayload.FASE_INACTIVO;
        lastSentRound = -1;
        lastSentFase = -1;
        lastSentMs = 0L;
        localOptimisticChoice = LugoDiceSyncPayload.ELECCION_NINGUNA;
        flashStartMs = 0L;
        lastLocalResultado = LugoDiceSyncPayload.RESULTADO_PENDIENTE;
        lastShakeMs = 0L;
        postAmagueBannerStartMs = 0L;
        amagueTriggeredThisPhase = false;
        PLAYER_ANIMS.clear();
    }

    public static LugoDiceSyncPayload getPayload() {
        return current;
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static boolean isPlayingInputActive() {
        if (current == null || !current.active()) {
            return false;
        }
        int f = current.fase();
        if (f != LugoDiceSyncPayload.FASE_AMAGUE_BLANCA
                && f != LugoDiceSyncPayload.FASE_AMAGUE_ROJA
                && f != LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                && f != LugoDiceSyncPayload.FASE_ORDEN_ROJA) {
            return false;
        }
        LugoDiceSyncPayload.EstadoJugador local = encontrarLocal(current);
        return local != null
                && local.eleccion() == LugoDiceSyncPayload.ELECCION_NINGUNA
                && local.resultado() == LugoDiceSyncPayload.RESULTADO_PENDIENTE;
    }

    public static void enviarEleccion(int bandera) {
        if (!isPlayingInputActive()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (current.ronda() == lastSentRound && current.fase() == lastSentFase) {
            return;
        }
        if (now - lastSentMs < 60L) {
            return;
        }
        lastSentRound = current.ronda();
        lastSentFase = current.fase();
        lastSentMs = now;
        localOptimisticChoice = bandera;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null) {
            setPlayerAnimState(mc.player.getUUID(), bandera, now);
        }
        ClientPlayNetworking.send(new LugoDiceAccionPayload(bandera));
    }

    private static void setPlayerAnimState(UUID uuid, int targetFlag, long now) {
        if (uuid == null) {
            return;
        }
        PlayerFlagAnim anim = PLAYER_ANIMS.computeIfAbsent(uuid, k -> new PlayerFlagAnim());
        if (targetFlag != 0) {
            if (anim.flag != targetFlag || !anim.raising) {
                anim.lastFlag = anim.flag != 0 ? anim.flag : targetFlag;
                anim.flag = targetFlag;
                anim.raising = true;
                anim.changeMs = now;
            }
        } else {
            if (anim.flag != 0 && anim.raising) {
                anim.lastFlag = anim.flag;
                anim.flag = 0;
                anim.raising = false;
                anim.changeMs = now;
            }
        }
    }

    public static int getPlayerRaisedFlag(UUID playerId) {
        if (!isActive() || playerId == null) {
            return 0;
        }
        PlayerFlagAnim anim = PLAYER_ANIMS.get(playerId);
        if (anim == null) {
            return 0;
        }
        if (anim.raising && anim.flag != 0) {
            return anim.flag;
        }
        long dt = System.currentTimeMillis() - anim.changeMs;
        if (anim.lastFlag != 0 && dt >= 0L && dt < LOWER_ANIM_MS) {
            return anim.lastFlag;
        }
        return 0;
    }

    public static float getPlayerRaiseProgress(UUID playerId) {
        if (!isActive() || playerId == null) {
            return 0.0F;
        }
        PlayerFlagAnim anim = PLAYER_ANIMS.get(playerId);
        if (anim == null) {
            return 0.0F;
        }
        long dt = Math.max(0L, System.currentTimeMillis() - anim.changeMs);
        if (anim.raising && anim.flag != 0) {
            return easeOutBack(Mth.clamp((float) dt / (float) RAISE_ANIM_MS, 0.0F, 1.0F));
        }
        if (anim.lastFlag != 0 && dt < LOWER_ANIM_MS) {
            return 1.0F - easeOutCubic(Mth.clamp((float) dt / (float) LOWER_ANIM_MS, 0.0F, 1.0F));
        }
        return 0.0F;
    }

    public static boolean isPostAmagueBannerVisible() {
        if (!isActive() || postAmagueBannerStartMs <= 0L) {
            return false;
        }
        long dt = System.currentTimeMillis() - postAmagueBannerStartMs;
        return dt >= 0L && dt < POST_AMAGUE_BANNER_MS;
    }

    public static int getDisplayedLocalChoice() {
        LugoDiceSyncPayload.EstadoJugador local = getLocalEstado();
        if (local != null && local.eleccion() != LugoDiceSyncPayload.ELECCION_NINGUNA) {
            return local.eleccion();
        }
        return localOptimisticChoice;
    }

    public static LugoDiceSyncPayload.EstadoJugador getLocalEstado() {
        return current != null ? encontrarLocal(current) : null;
    }

    private static LugoDiceSyncPayload.EstadoJugador encontrarLocal(LugoDiceSyncPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || payload.jugadores() == null) {
            return null;
        }
        UUID id = mc.player.getUUID();
        for (LugoDiceSyncPayload.EstadoJugador e : payload.jugadores()) {
            if (e != null && id.equals(e.playerId())) {
                return e;
            }
        }
        return null;
    }

    public static boolean isCinematicActive() {
        if (current != null && current.active()) {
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

    public static boolean isHudVisible() {
        if (current == null || !current.active()) {
            return false;
        }
        return current.fase() != LugoDiceSyncPayload.FASE_INACTIVO
                && current.fase() != LugoDiceSyncPayload.FASE_CELEBRACION;
    }

    public static float getFeedbackFlashAlpha() {
        if (flashStartMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - flashStartMs;
        if (dt < 0L || dt >= 380L) {
            return 0.0F;
        }
        float frac = 1.0F - (dt / 380.0F);
        return Mth.clamp(frac * frac * 0.34F, 0.0F, 0.34F);
    }

    public static int getFeedbackFlashRgb() {
        return flashRgb;
    }

    public static float getRightArmDeg() {
        if (current == null) {
            return 10.0F;
        }
        float p = getProgress();
        long ms = getElapsedMs();
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_ORDEN_BLANCA -> 10.0F + 140.0F * easeOutBack(Mth.clamp(ms / 220.0F, 0.0F, 1.0F));
            case LugoDiceSyncPayload.FASE_AMAGUE_BLANCA -> p < 0.45F
                    ? 10.0F + 55.0F * easeOutCubic(p / 0.45F) + Mth.sin(ms * 0.06F) * 5.0F
                    : 10.0F + 55.0F * (1.0F - Mth.clamp((p - 0.45F) / 0.25F, 0.0F, 1.0F));
            case LugoDiceSyncPayload.FASE_VEREDICTO -> lastFaseAnim == LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                    ? 10.0F + 140.0F * (1.0F - easeOutCubic(Mth.clamp(p / 0.45F, 0.0F, 1.0F)))
                    : 10.0F;
            case LugoDiceSyncPayload.FASE_CELEBRACION -> 140.0F + Mth.sin(ms * 0.012F) * 18.0F;
            default -> 10.0F + Mth.sin(ms * 0.004F) * 1.8F;
        };
    }

    public static float getLeftArmDeg() {
        if (current == null) {
            return 10.0F;
        }
        float p = getProgress();
        long ms = getElapsedMs();
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_ORDEN_ROJA -> 10.0F + 140.0F * easeOutBack(Mth.clamp(ms / 220.0F, 0.0F, 1.0F));
            case LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> p < 0.45F
                    ? 10.0F + 55.0F * easeOutCubic(p / 0.45F) + Mth.sin(ms * 0.06F) * 5.0F
                    : 10.0F + 55.0F * (1.0F - Mth.clamp((p - 0.45F) / 0.25F, 0.0F, 1.0F));
            case LugoDiceSyncPayload.FASE_VEREDICTO -> lastFaseAnim == LugoDiceSyncPayload.FASE_ORDEN_ROJA
                    ? 10.0F + 140.0F * (1.0F - easeOutCubic(Mth.clamp(p / 0.45F, 0.0F, 1.0F)))
                    : 10.0F;
            case LugoDiceSyncPayload.FASE_CELEBRACION -> 140.0F - Mth.sin(ms * 0.012F) * 18.0F;
            default -> 10.0F - Mth.sin(ms * 0.004F) * 1.8F;
        };
    }

    public static float getArmForwardPitchDeg(boolean isWhite) {
        if (current == null) {
            return 8.0F;
        }
        int f = current.fase();
        if ((isWhite && f == LugoDiceSyncPayload.FASE_AMAGUE_BLANCA)
                || (!isWhite && f == LugoDiceSyncPayload.FASE_AMAGUE_ROJA)) {
            return 18.0F;
        }
        return 8.0F;
    }

    public static float getHeadYawDeg() {
        if (current == null) {
            return 0.0F;
        }
        long ms = getElapsedMs();
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_ORDEN_BLANCA, LugoDiceSyncPayload.FASE_AMAGUE_BLANCA -> -14.0F;
            case LugoDiceSyncPayload.FASE_ORDEN_ROJA, LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> 14.0F;
            case LugoDiceSyncPayload.FASE_CELEBRACION -> Mth.sin(ms * 0.006F) * 14.0F;
            default -> Mth.sin(ms * 0.0025F) * 6.0F;
        };
    }

    public static float getHeadPitchDeg() {
        if (current == null) {
            return 2.0F;
        }
        long ms = getElapsedMs();
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_ORDEN_BLANCA, LugoDiceSyncPayload.FASE_ORDEN_ROJA -> -10.0F;
            case LugoDiceSyncPayload.FASE_AMAGUE_BLANCA, LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> 12.0F;
            case LugoDiceSyncPayload.FASE_CELEBRACION -> -6.0F + Mth.sin(ms * 0.010F) * 5.0F;
            default -> 2.0F + Mth.sin(ms * 0.003F) * 2.0F;
        };
    }

    public static float getHeadRollDeg() {
        if (current == null) {
            return 0.0F;
        }
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_AMAGUE_BLANCA -> -18.0F;
            case LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> 18.0F;
            default -> 0.0F;
        };
    }

    public static float getTorsoLeanDeg() {
        if (current == null) {
            return 0.0F;
        }
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_ORDEN_BLANCA -> -7.0F;
            case LugoDiceSyncPayload.FASE_ORDEN_ROJA -> 7.0F;
            case LugoDiceSyncPayload.FASE_AMAGUE_BLANCA -> -5.0F * (1.0F - getProgress());
            case LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> 5.0F * (1.0F - getProgress());
            default -> 0.0F;
        };
    }

    public static float getTorsoPitchDeg() {
        if (current == null) {
            return 0.0F;
        }
        return switch (current.fase()) {
            case LugoDiceSyncPayload.FASE_AMAGUE_BLANCA, LugoDiceSyncPayload.FASE_AMAGUE_ROJA -> 14.0F * (1.0F - Mth.clamp((getProgress() - 0.55F) / 0.45F, 0.0F, 1.0F));
            default -> 0.0F;
        };
    }

    private static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }

    private static float easeOutBack(float t) {
        float u = Mth.clamp(t, 0.0F, 1.0F) - 1.0F;
        float c1 = 1.25F;
        float c3 = c1 + 1.0F;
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

        if (current != null && current.active()) {
            boolean esCelebracion = current.fase() == LugoDiceSyncPayload.FASE_CELEBRACION || current.enfocarCamara();
            Vec3 targetPos;
            double lookX;
            double lookY;
            double lookZ;
            float targetFov;

            if (esCelebracion) {
                lookX = current.hostX();
                lookY = current.hostY() + 4.8D;
                lookZ = current.hostZ() + 0.5D;

                float p = getProgress();
                double sweepDeg = Mth.lerp(p, -34.0D, 34.0D);
                double rad = Math.toRadians(sweepDeg);
                double radius = 16.5D;
                double camY = current.hostY() + 6.8D + Math.sin(p * Math.PI * 2.0D) * 0.7D;

                targetPos = new Vec3(lookX + Math.sin(rad) * radius, camY, lookZ + Math.cos(rad) * radius);
                targetFov = -4.0F;
            } else {
                double roomCenterX = current.hostX();
                double baseY = current.hostY() - 1.5D;
                double raftZ = current.hostZ() + 13.0D;

                targetPos = new Vec3(roomCenterX, baseY + 5.4D, raftZ + 7.6D);
                lookX = roomCenterX;
                lookY = baseY + 1.8D;
                lookZ = current.hostZ() + 5.0D;
                targetFov = 4.0F;

                LugoDiceSyncPayload.EstadoJugador local = encontrarLocal(current);
                if (local != null
                        && (local.resultado() == LugoDiceSyncPayload.RESULTADO_FALLO
                        || local.resultado() == LugoDiceSyncPayload.RESULTADO_AMAGUE)
                        && player.getY() < baseY + 0.5D) {
                    double fallFrac = Mth.clamp((baseY + 0.5D - player.getY()) / 4.5D, 0.0D, 1.0D);
                    lookX = Mth.lerp(fallFrac, lookX, player.getX());
                    lookY = Mth.lerp(fallFrac, lookY, Math.max(baseY - 6.5D, player.getY() + 0.6D));
                    lookZ = Mth.lerp(fallFrac, lookZ, player.getZ());
                }
            }

            double dx = lookX - targetPos.x;
            double dy = lookY - targetPos.y;
            double dz = lookZ - targetPos.z;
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
        if (lastShakeMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastShakeMs;
        if (dt >= 0L && dt < 360L) {
            float decay = 1.0F - (dt / 360.0F);
            return 2.0F * decay * decay;
        }
        return 0.0F;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 31.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 37.0D) * amp * 0.72D);
    }
}
