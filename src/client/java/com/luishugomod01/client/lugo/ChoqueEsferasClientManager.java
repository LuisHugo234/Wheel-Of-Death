package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.luishugomod01.network.ChoqueEsferasTurboPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ChoqueEsferasClientManager {

    private static final float SPHERE_RADIUS = 1.06F;
    private static final long CAMERA_BLEND_MS = 360L;
    private static final long ALERTA_DURATION_MS = 2200L;
    private static final long SHAKE_DURATION_MS = 280L;
    private static final long RING_DURATION_MS = 320L;
    private static final long SQUASH_DURATION_MS = 380L;
    private static final long TURBO_DEDUP_MS = 120L;
    private static final long TURBO_READY_FLASH_MS = 420L;
    private static final long TURBO_USE_POP_MS = 180L;

    public static final class PlayerVisualState {
        public final UUID playerId;
        public int colorRgb;
        public boolean embistiendo;
        public boolean eliminado;
        public int lastSquashTicks;
        public long squashStartMs;
        public final Quaternionf rollRot = new Quaternionf();
        public boolean hasPrevPos;
        public double prevX;
        public double prevZ;
        public float visualYaw = 180.0F;
        public float prevVisualYaw = 180.0F;
        public float targetVisualYaw = 180.0F;
        public boolean hasPrevMovePos;
        public double prevMoveX;
        public double prevMoveZ;

        PlayerVisualState(UUID playerId, int colorRgb) {
            this.playerId = playerId;
            this.colorRgb = colorRgb;
        }
    }

    public static final class BotVisualState {
        public final int botId;
        public double x;
        public double y;
        public double z;
        public double targetX;
        public double targetY;
        public double targetZ;
        public double vx;
        public double vz;
        public int colorRgb;
        public boolean embistiendo;
        public int lastSquashTicks;
        public long squashStartMs;
        public long lastSyncMs;
        public final Quaternionf rollRot = new Quaternionf();
        public boolean hasPrevRender;
        public double prevRenderX;
        public double prevRenderZ;
        public float facingYawRad;

        BotVisualState(ChoqueEsferasSyncPayload.EsferaBot b, long now) {
            this.botId = b.botId();
            this.x = b.x();
            this.y = b.y();
            this.z = b.z();
            this.targetX = b.x();
            this.targetY = b.y();
            this.targetZ = b.z();
            this.vx = b.vx();
            this.vz = b.vz();
            this.colorRgb = b.colorRgb();
            this.embistiendo = b.embistiendo();
            this.lastSquashTicks = b.squashTicks();
            this.squashStartMs = b.squashTicks() > 0 ? now : 0L;
            this.lastSyncMs = now;
            this.prevRenderX = b.x();
            this.prevRenderZ = b.z();
            this.hasPrevRender = true;
            if (Math.hypot(b.vx(), b.vz()) > 0.01D) {
                this.facingYawRad = (float) Math.atan2(b.vx(), b.vz());
            }
        }
    }

    private static final Map<UUID, PlayerVisualState> PLAYERS = new HashMap<>();
    private static final Map<Integer, BotVisualState> BOTS = new HashMap<>();

    private static ChoqueEsferasSyncPayload current = null;
    private static long lastSyncMs = 0L;
    private static int activeAlert = ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
    private static long lastAlertMs = 0L;

    private static int lastHitId = 0;
    private static long lastHitShakeMs = 0L;
    private static long lastRingMs = 0L;
    private static double lastRingX = 0.0D;
    private static double lastRingY = 0.0D;
    private static double lastRingZ = 0.0D;
    private static long lastTurboSentMs = 0L;
    private static float lastChargeProgress = 1.0F;
    private static long turboReadyFlashStartMs = 0L;
    private static long lastTurboUsePopMs = 0L;
    private static float aimDirX = 0.0F;
    private static float aimDirZ = -1.0F;

    private static long focusStartMs = 0L;
    private static long focusEndMs = 0L;
    private static boolean wasFocusing = false;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;
    private static double visualRadius = 12.0D;
    private static long lastCamFrameMs = 0L;

    private ChoqueEsferasClientManager() {
    }

    public static void updateFromPayload(ChoqueEsferasSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        if (current == null || !current.active()) {
            lastHitId = payload.golpeRecienteId();
            lastRingX = payload.ultimoChoqueX();
            lastRingY = payload.ultimoChoqueY();
            lastRingZ = payload.ultimoChoqueZ();
            lastRingMs = 0L;
            lastHitShakeMs = 0L;
            lastChargeProgress = payload.turboCooldownTicks() <= 0 ? 1.0F : 0.0F;
            turboReadyFlashStartMs = 0L;
            lastTurboUsePopMs = 0L;
            visualRadius = payload.radioActual();
            lastCamFrameMs = now;
        } else {
            boolean hitIncremented = payload.golpeRecienteId() != lastHitId;
            if (hitIncremented) {
                lastHitId = payload.golpeRecienteId();
                lastHitShakeMs = now;
                playUiSound(SoundEvents.SLIME_BLOCK_FALL, 0.94F, 0.90F);
                playUiSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.78F, 0.82F);
                playUiSound(SoundEvents.SLIME_SQUISH, 1.45F, 0.68F);
            }
            double distSqRing = (payload.ultimoChoqueX() - lastRingX) * (payload.ultimoChoqueX() - lastRingX)
                    + (payload.ultimoChoqueY() - lastRingY) * (payload.ultimoChoqueY() - lastRingY)
                    + (payload.ultimoChoqueZ() - lastRingZ) * (payload.ultimoChoqueZ() - lastRingZ);
            if (hitIncremented || (distSqRing > 0.0025D && (payload.ultimoChoqueX() != 0.0D || payload.ultimoChoqueZ() != 0.0D))) {
                lastRingX = payload.ultimoChoqueX();
                lastRingY = payload.ultimoChoqueY();
                lastRingZ = payload.ultimoChoqueZ();
                lastRingMs = now;
            }
        }

        if (payload.alertaEvento() == ChoqueEsferasSyncPayload.ALERTA_BORDE_CAYENDO
                || payload.alertaEvento() == ChoqueEsferasSyncPayload.ALERTA_MUERTE_SUBITA) {
            if (payload.alertaEvento() != activeAlert || now - lastAlertMs >= ALERTA_DURATION_MS) {
                activeAlert = payload.alertaEvento();
                lastAlertMs = now;
            }
        } else if (now - lastAlertMs >= ALERTA_DURATION_MS) {
            activeAlert = ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
        }

        Set<UUID> seenPlayers = new HashSet<>();
        if (payload.jugadores() != null) {
            for (ChoqueEsferasSyncPayload.EsferaJugador ej : payload.jugadores()) {
                if (ej == null || ej.playerId() == null) {
                    continue;
                }
                seenPlayers.add(ej.playerId());
                PlayerVisualState ps = PLAYERS.computeIfAbsent(ej.playerId(), id -> new PlayerVisualState(id, ej.colorRgb()));
                ps.colorRgb = ej.colorRgb();
                ps.embistiendo = ej.embistiendo();
                ps.eliminado = ej.eliminado();
                if (ej.squashTicks() > ps.lastSquashTicks && ej.squashTicks() > 0) {
                    ps.squashStartMs = now;
                }
                ps.lastSquashTicks = ej.squashTicks();
            }
        }
        PLAYERS.keySet().removeIf(id -> !seenPlayers.contains(id));

        Set<Integer> seenBots = new HashSet<>();
        if (payload.bots() != null) {
            for (ChoqueEsferasSyncPayload.EsferaBot eb : payload.bots()) {
                if (eb == null) {
                    continue;
                }
                seenBots.add(eb.botId());
                BotVisualState bs = BOTS.get(eb.botId());
                if (bs == null) {
                    BOTS.put(eb.botId(), new BotVisualState(eb, now));
                } else {
                    bs.targetX = eb.x();
                    bs.targetY = eb.y();
                    bs.targetZ = eb.z();
                    bs.vx = eb.vx();
                    bs.vz = eb.vz();
                    bs.colorRgb = eb.colorRgb();
                    bs.embistiendo = eb.embistiendo();
                    if (eb.squashTicks() > bs.lastSquashTicks && eb.squashTicks() > 0) {
                        bs.squashStartMs = now;
                    }
                    bs.lastSquashTicks = eb.squashTicks();
                    bs.lastSyncMs = now;
                    if (Math.hypot(eb.vx(), eb.vz()) > 0.02D) {
                        bs.facingYawRad = (float) Math.atan2(eb.vx(), eb.vz());
                    }
                }
            }
        }
        BOTS.keySet().removeIf(id -> !seenBots.contains(id));

        boolean nowFocus = payload.active();
        if (nowFocus && !wasFocusing) {
            focusStartMs = now;
        } else if (!nowFocus && wasFocusing) {
            focusEndMs = now;
        }
        wasFocusing = nowFocus;

        current = payload;
        lastSyncMs = now;
    }

    public static void tick(Minecraft client) {
        if (!isActive() || client == null) {
            return;
        }
        if (client.level == null) {
            reset();
            return;
        }
        updateAimDirection(client);
        for (PlayerVisualState ps : PLAYERS.values()) {
            ps.prevVisualYaw = ps.visualYaw;
            if (client.player != null && client.player.getUUID().equals(ps.playerId)) {
                ps.targetVisualYaw = (float) Math.toDegrees(Math.atan2(-aimDirX, aimDirZ));
            } else {
                for (AbstractClientPlayer cp : client.level.players()) {
                    if (cp.getUUID().equals(ps.playerId)) {
                        double cx = cp.getX();
                        double cz = cp.getZ();
                        if (ps.hasPrevMovePos) {
                            double dx = cx - ps.prevMoveX;
                            double dz = cz - ps.prevMoveZ;
                            double dSq = dx * dx + dz * dz;
                            if (dSq > 0.0004D && dSq < 9.0D) {
                                ps.targetVisualYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                            }
                        }
                        ps.prevMoveX = cx;
                        ps.prevMoveZ = cz;
                        ps.hasPrevMovePos = true;
                        break;
                    }
                }
            }
            ps.visualYaw = Mth.rotLerp(0.38F, ps.visualYaw, ps.targetVisualYaw);
        }
    }

    public static void updateAimDirection(Minecraft mc) {
        if (mc == null || !isActive()) {
            return;
        }
        if (mc.player != null && !mc.player.isSpectator()) {
            mc.player.setYRot(180.0F);
            mc.player.setXRot(0.0F);
            mc.player.yRotO = 180.0F;
            mc.player.xRotO = 0.0F;
            mc.player.setSprinting(false);
        }
        if (mc.options == null) {
            return;
        }
        float dx = 0.0F;
        float dz = 0.0F;
        if (mc.options.keyUp.isDown()) {
            dz -= 1.0F;
        }
        if (mc.options.keyDown.isDown()) {
            dz += 1.0F;
        }
        if (mc.options.keyLeft.isDown()) {
            dx -= 1.0F;
        }
        if (mc.options.keyRight.isDown()) {
            dx += 1.0F;
        }
        if (dx != 0.0F || dz != 0.0F) {
            float len = Mth.sqrt(dx * dx + dz * dz);
            aimDirX = dx / len;
            aimDirZ = dz / len;
        }
    }

    public static float getAimDirX() {
        return aimDirX;
    }

    public static float getAimDirZ() {
        return aimDirZ;
    }

    public static void reset() {
        current = null;
        lastSyncMs = 0L;
        activeAlert = ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
        lastAlertMs = 0L;
        lastHitId = 0;
        lastHitShakeMs = 0L;
        lastRingMs = 0L;
        lastRingX = 0.0D;
        lastRingY = 0.0D;
        lastRingZ = 0.0D;
        lastTurboSentMs = 0L;
        lastChargeProgress = 1.0F;
        turboReadyFlashStartMs = 0L;
        lastTurboUsePopMs = 0L;
        aimDirX = 0.0F;
        aimDirZ = -1.0F;
        focusStartMs = 0L;
        focusEndMs = 0L;
        wasFocusing = false;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
        visualRadius = 12.0D;
        lastCamFrameMs = 0L;
        PLAYERS.clear();
        BOTS.clear();
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static ChoqueEsferasSyncPayload getPayload() {
        return current;
    }

    public static PlayerVisualState getPlayerState(UUID uuid) {
        return uuid != null ? PLAYERS.get(uuid) : null;
    }

    public static Collection<BotVisualState> getBots() {
        return BOTS.values();
    }

    public static boolean isLocalEliminado() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return true;
        }
        PlayerVisualState ps = PLAYERS.get(mc.player.getUUID());
        return ps != null && ps.eliminado;
    }

    public static boolean isPreparing() {
        return current != null && current.active() && current.fase() == ChoqueEsferasSyncPayload.FASE_PREPARACION;
    }

    public static boolean shouldOverridePlayerVisualYaw(UUID playerId) {
        if (!isActive() || playerId == null) {
            return false;
        }
        PlayerVisualState ps = PLAYERS.get(playerId);
        return ps != null && !ps.eliminado;
    }

    public static float getVisualYawForPlayer(UUID playerId, float partialTick) {
        PlayerVisualState ps = PLAYERS.get(playerId);
        if (ps == null) {
            return 180.0F;
        }
        return Mth.rotLerp(partialTick, ps.prevVisualYaw, ps.visualYaw);
    }

    public static boolean isPlayingInputActive() {
        if (current == null || !current.active()) {
            return false;
        }
        if (current.fase() != ChoqueEsferasSyncPayload.FASE_JUGANDO || current.enfocarCamara()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.player.isSpectator()) {
            return false;
        }
        return !isLocalEliminado();
    }

    public static boolean isHudVisible() {
        return isPlayingInputActive();
    }

    public static void intentarEnviarTurbo() {
        if (!isPlayingInputActive()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastTurboSentMs < TURBO_DEDUP_MS) {
            return;
        }
        if (getDisplayedCooldownTicks() > 0.5F) {
            return;
        }
        lastTurboSentMs = now;
        lastTurboUsePopMs = now;
        updateAimDirection(Minecraft.getInstance());
        playUiSound(SoundEvents.BREEZE_SHOOT, 1.30F, 0.78F);
        playUiSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.35F, 0.45F);
        ClientPlayNetworking.send(new ChoqueEsferasTurboPayload(aimDirX, aimDirZ));
    }

    private static void playUiSound(SoundEvent sound, float pitch, float volume) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getSoundManager() != null && sound != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
        }
    }

    public static float getFixedFov() {
        if (current != null && current.fase() == ChoqueEsferasSyncPayload.FASE_CELEBRACION) {
            return 68.0F;
        }
        return 70.0F;
    }

    public static float getDisplayedCooldownTicks() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        float elapsedTicks = Math.max(0.0F, (System.currentTimeMillis() - lastSyncMs) / 50.0F);
        return Math.max(0.0F, current.turboCooldownTicks() - elapsedTicks);
    }

    public static float getTurboChargeProgress() {
        if (current == null || !current.active()) {
            lastChargeProgress = 1.0F;
            return 1.0F;
        }
        int maxCd = Math.max(1, current.turboMaxCooldownTicks());
        float cd = getDisplayedCooldownTicks();
        float prog = Mth.clamp(1.0F - (cd / maxCd), 0.0F, 1.0F);
        if (lastChargeProgress < 0.999F && prog >= 0.999F) {
            turboReadyFlashStartMs = System.currentTimeMillis();
        }
        lastChargeProgress = prog;
        return prog;
    }

    public static long getTurboReadyFlashMs() {
        if (turboReadyFlashStartMs <= 0L || !isActive()) {
            return -1L;
        }
        long dt = System.currentTimeMillis() - turboReadyFlashStartMs;
        if (dt < 0L || dt >= TURBO_READY_FLASH_MS) {
            return -1L;
        }
        return dt;
    }

    public static float getTurboUsePopProgress() {
        if (lastTurboUsePopMs <= 0L || !isActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastTurboUsePopMs;
        if (dt < 0L || dt >= TURBO_USE_POP_MS) {
            return 0.0F;
        }
        return 1.0F - ((float) dt / (float) TURBO_USE_POP_MS);
    }

    public static int getActiveAlert() {
        if (!isActive() || activeAlert == ChoqueEsferasSyncPayload.ALERTA_NINGUNA) {
            return ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
        }
        long dt = System.currentTimeMillis() - lastAlertMs;
        return (dt >= 0L && dt < ALERTA_DURATION_MS) ? activeAlert : ChoqueEsferasSyncPayload.ALERTA_NINGUNA;
    }

    public static float getAlertProgress() {
        if (lastAlertMs <= 0L) {
            return 1.0F;
        }
        return Mth.clamp((float) (System.currentTimeMillis() - lastAlertMs) / (float) ALERTA_DURATION_MS, 0.0F, 1.0F);
    }

    public static void updatePlayerRoll(PlayerVisualState ps, double x, double z) {
        if (ps.hasPrevPos) {
            double dx = x - ps.prevX;
            double dz = z - ps.prevZ;
            double dist = Math.hypot(dx, dz);
            if (dist > 1.0E-4D && dist < 1.25D) {
                float angle = (float) (dist / SPHERE_RADIUS);
                float ax = (float) (dz / dist);
                float az = (float) (-dx / dist);
                ps.rollRot.premul(new Quaternionf().fromAxisAngleRad(ax, 0.0F, az, angle)).normalize();
            }
        } else {
            ps.hasPrevPos = true;
        }
        ps.prevX = x;
        ps.prevZ = z;
    }

    public static void updateBotInterpolationAndRoll(BotVisualState bs, long nowMs) {
        float dtTicks = Mth.clamp((nowMs - bs.lastSyncMs) / 50.0F, 0.0F, 4.0F);
        double predX = bs.targetX + bs.vx * dtTicks;
        double predZ = bs.targetZ + bs.vz * dtTicks;
        double predY = bs.targetY;
        bs.x = Mth.lerp(0.32D, bs.x, predX);
        bs.y = Mth.lerp(0.38D, bs.y, predY);
        bs.z = Mth.lerp(0.32D, bs.z, predZ);
        if (bs.hasPrevRender) {
            double dx = bs.x - bs.prevRenderX;
            double dz = bs.z - bs.prevRenderZ;
            double dist = Math.hypot(dx, dz);
            if (dist > 1.0E-4D && dist < 1.25D) {
                float angle = (float) (dist / SPHERE_RADIUS);
                float ax = (float) (dz / dist);
                float az = (float) (-dx / dist);
                bs.rollRot.premul(new Quaternionf().fromAxisAngleRad(ax, 0.0F, az, angle)).normalize();
            }
        } else {
            bs.hasPrevRender = true;
        }
        bs.prevRenderX = bs.x;
        bs.prevRenderZ = bs.z;
    }

    public static void computeSquashScale(long squashStartMs, long nowMs, float[] out) {
        if (squashStartMs <= 0L) {
            out[0] = 1.0F;
            out[1] = 1.0F;
            return;
        }
        long dt = nowMs - squashStartMs;
        if (dt < 0L || dt >= SQUASH_DURATION_MS) {
            out[0] = 1.0F;
            out[1] = 1.0F;
            return;
        }
        float p = (float) dt / (float) SQUASH_DURATION_MS;
        float decay = (1.0F - p) * (1.0F - p);
        float wave = Mth.sin(p * (float) Math.PI * 3.0F);
        float amp = decay * 0.22F * wave;
        out[0] = 1.0F + amp;
        out[1] = Mth.clamp(1.0F - amp * 0.90F, 0.78F, 1.24F);
    }

    public static float getImpactRingProgress() {
        if (lastRingMs <= 0L || !isActive()) {
            return -1.0F;
        }
        long dt = System.currentTimeMillis() - lastRingMs;
        if (dt < 0L || dt >= RING_DURATION_MS) {
            return -1.0F;
        }
        return (float) dt / (float) RING_DURATION_MS;
    }

    public static double getLastRingX() {
        return lastRingX;
    }

    public static double getLastRingY() {
        return lastRingY;
    }

    public static double getLastRingZ() {
        return lastRingZ;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 34.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 41.0D) * amp * 0.72D);
    }

    private static float getShakeAmplitude() {
        if (lastHitShakeMs <= 0L || !isActive() || current == null) {
            return 0.0F;
        }
        if (current.fase() != ChoqueEsferasSyncPayload.FASE_JUGANDO || isLocalEliminado()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastHitShakeMs;
        if (dt >= 0L && dt < SHAKE_DURATION_MS) {
            float decay = 1.0F - (dt / (float) SHAKE_DURATION_MS);
            return 2.6F * decay * decay;
        }
        return 0.0F;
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

    public static ReviveRitualClientManager.CameraPose computeCinematicCamera(LocalPlayer player, float partialTick) {
        if (player == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        Vec3 eyePos = player.getEyePosition(partialTick);
        float eyeYaw = player.getViewYRot(partialTick);
        float eyePitch = player.getViewXRot(partialTick);

        if (current != null && current.active()) {
            double cx;
            double cy;
            double cz;
            Vec3 targetPos;
            float targetFov;

            if (current.fase() == ChoqueEsferasSyncPayload.FASE_CELEBRACION) {
                cx = current.centerX();
                cy = current.floorY() + 1.0D;
                cz = current.centerZ();
                double radius = current.radioInicial() + 7.0D;
                double camY = current.floorY() + 9.5D;
                double orbitRad = (now % 9000L) / 9000.0D * Math.PI * 2.0D;
                targetPos = new Vec3(cx + Math.cos(orbitRad) * radius, camY, cz + Math.sin(orbitRad) * radius);
                targetFov = -2.0F;
            } else {
                double dtSec = lastCamFrameMs > 0L ? Mth.clamp((now - lastCamFrameMs) / 1000.0D, 0.0D, 0.1D) : 0.016D;
                lastCamFrameMs = now;
                double alpha = 1.0D - Math.exp(-3.2D * dtSec);
                visualRadius = Mth.lerp(alpha, visualRadius, current.radioActual());
                double r = visualRadius;
                targetPos = new Vec3(
                        current.centerX(),
                        current.floorY() + r * 1.05D + 2.0D,
                        current.centerZ() + r * 1.10D + 2.4D
                );
                cx = current.centerX();
                cy = current.floorY();
                cz = current.centerZ() + r * 0.35D;
                targetFov = 0.0F;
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

    private static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }
}
