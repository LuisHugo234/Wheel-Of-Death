package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.SillasLocasSentarsePayload;
import com.luishugomod01.network.SillasLocasSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SillasLocasClientManager {

    private static final long ORIGIN_MS = System.currentTimeMillis();
    private static final long CAMERA_BLEND_MS = 320L;
    private static final long ALERT_DURATION_MS = 2100L;
    private static final long SIT_DEDUP_MS = 120L;
    private static final long RING_FLASH_MS = 450L;
    private static final double DIST_SENTARSE = 3.8D;

    private static final int[] CLUB_THEMES_RGB = {
            0xFF2AE8, 0x00F0FF, 0x9D4EDD, 0xFFD12E, 0x2BFF78
    };

    public static final class BotVisualState {
        public final int botId;
        public double x;
        public double y;
        public double z;
        public double targetX;
        public double targetY;
        public double targetZ;
        public float yawDeg;
        public float targetYawDeg;
        public int colorRgb;
        public boolean sentado;
        public boolean eliminado;
        public boolean lanzando;
        public float dancePhase;
        public long lastFrameMs;

        BotVisualState(SillasLocasSyncPayload.BotDiscoEstado be, long now) {
            this.botId = be.botId();
            this.x = be.x();
            this.y = be.y();
            this.z = be.z();
            this.targetX = be.x();
            this.targetY = be.y();
            this.targetZ = be.z();
            this.yawDeg = be.yawDeg();
            this.targetYawDeg = be.yawDeg();
            this.colorRgb = be.colorRgb();
            this.sentado = be.sentado();
            this.eliminado = be.eliminado();
            this.lanzando = be.lanzando();
            this.lastFrameMs = now;
        }
    }

    private static final Map<Integer, BotVisualState> BOTS = new HashMap<>();

    private static SillasLocasSyncPayload current = null;
    private static long lastSyncMs = 0L;
    private static int lastFase = SillasLocasSyncPayload.FASE_INACTIVO;
    private static int lastBeatCounter = 0;
    private static long lastBeatMs = 0L;
    private static long ringFlashStartMs = 0L;
    private static int activeAlert = SillasLocasSyncPayload.ALERTA_NINGUNA;
    private static long lastAlertMs = 0L;
    private static long lastSitSentMs = 0L;

    private static boolean wasCamOverride = false;
    private static long camStartMs = 0L;
    private static long camEndMs = 0L;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private SillasLocasClientManager() {
    }

    public static void updateFromPayload(SillasLocasSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();

        if (lastFase != SillasLocasSyncPayload.FASE_BUSCAR_SILLA
                && payload.fase() == SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
            ringFlashStartMs = now;
        }
        lastFase = payload.fase();

        if (payload.beatCounter() != lastBeatCounter) {
            lastBeatCounter = payload.beatCounter();
            lastBeatMs = now;
        }

        if (payload.alertaEvento() != SillasLocasSyncPayload.ALERTA_NINGUNA) {
            if (payload.alertaEvento() != activeAlert || now - lastAlertMs >= ALERT_DURATION_MS) {
                activeAlert = payload.alertaEvento();
                lastAlertMs = now;
            }
        } else if (now - lastAlertMs >= ALERT_DURATION_MS) {
            activeAlert = SillasLocasSyncPayload.ALERTA_NINGUNA;
        }

        boolean seatedCam = payload.jugadorLocalSentado()
                && (payload.fase() == SillasLocasSyncPayload.FASE_BUSCAR_SILLA
                || payload.fase() == SillasLocasSyncPayload.FASE_VEREDICTO);
        boolean wantOverride = seatedCam || payload.fase() == SillasLocasSyncPayload.FASE_CELEBRACION;
        if (wantOverride && !wasCamOverride) {
            camStartMs = now;
        } else if (!wantOverride && wasCamOverride) {
            if (payload.fase() == SillasLocasSyncPayload.FASE_BAILE
                    || (!payload.jugadorLocalSentado() && payload.fase() == SillasLocasSyncPayload.FASE_VEREDICTO)) {
                lastCamPos = null;
                camEndMs = 0L;
            } else {
                camEndMs = now;
            }
        }
        wasCamOverride = wantOverride;

        Set<Integer> seen = new HashSet<>();
        if (payload.bots() != null) {
            for (SillasLocasSyncPayload.BotDiscoEstado be : payload.bots()) {
                if (be == null) {
                    continue;
                }
                seen.add(be.botId());
                BotVisualState bs = BOTS.get(be.botId());
                if (bs == null) {
                    BOTS.put(be.botId(), new BotVisualState(be, now));
                } else {
                    bs.targetX = be.x();
                    bs.targetY = be.y();
                    bs.targetZ = be.z();
                    bs.targetYawDeg = be.yawDeg();
                    bs.colorRgb = be.colorRgb();
                    bs.sentado = be.sentado();
                    bs.eliminado = be.eliminado();
                    bs.lanzando = be.lanzando();
                }
            }
        }
        BOTS.keySet().removeIf(id -> !seen.contains(id));

        current = payload;
        lastSyncMs = now;
    }

    public static void reset() {
        current = null;
        lastSyncMs = 0L;
        lastFase = SillasLocasSyncPayload.FASE_INACTIVO;
        lastBeatCounter = 0;
        lastBeatMs = 0L;
        ringFlashStartMs = 0L;
        activeAlert = SillasLocasSyncPayload.ALERTA_NINGUNA;
        lastAlertMs = 0L;
        lastSitSentMs = 0L;
        wasCamOverride = false;
        camStartMs = 0L;
        camEndMs = 0L;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
        BOTS.clear();
        SillasLocasWorldRenderer.resetTrails();
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static SillasLocasSyncPayload getPayload() {
        return current;
    }

    public static Collection<BotVisualState> getBots() {
        return BOTS.values();
    }

    public static long getRelativeTimeMs() {
        return System.currentTimeMillis() - ORIGIN_MS;
    }

    public static int getClubThemeRgb() {
        if (current == null || !current.active()) {
            return CLUB_THEMES_RGB[0];
        }
        int step = current.modificadorRonda() == SillasLocasSyncPayload.MOD_HORA_LOCA ? 2 : 6;
        int idx = Math.floorMod(current.beatCounter() / step, CLUB_THEMES_RGB.length);
        return CLUB_THEMES_RGB[idx];
    }

    public static void getClubThemeFloats(float[] out) {
        int rgb = getClubThemeRgb();
        out[0] = ((rgb >> 16) & 0xFF) / 255.0F;
        out[1] = ((rgb >> 8) & 0xFF) / 255.0F;
        out[2] = (rgb & 0xFF) / 255.0F;
    }

    public static float getBeatPulse() {
        if (lastBeatMs <= 0L) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - lastBeatMs;
        if (dt < 0L || dt > 260L) {
            return 0.0F;
        }
        return 1.0F - (dt / 260.0F);
    }

    public static float getRingFlashProgress() {
        if (ringFlashStartMs <= 0L) {
            return -1.0F;
        }
        long dt = System.currentTimeMillis() - ringFlashStartMs;
        if (dt < 0L || dt >= RING_FLASH_MS) {
            return -1.0F;
        }
        return dt / (float) RING_FLASH_MS;
    }

    public static int getActiveAlert() {
        if (activeAlert == SillasLocasSyncPayload.ALERTA_NINGUNA) {
            return SillasLocasSyncPayload.ALERTA_NINGUNA;
        }
        if (System.currentTimeMillis() - lastAlertMs >= ALERT_DURATION_MS) {
            activeAlert = SillasLocasSyncPayload.ALERTA_NINGUNA;
        }
        return activeAlert;
    }

    public static int getEstadoRitmoLocal() {
        if (current == null || !current.active()) {
            return SillasLocasSyncPayload.RITMO_NORMAL;
        }
        return current.estadoRitmoLocal();
    }

    public static float getDisplayedRemainingTicks() {
        if (current == null || !current.active()) {
            return 0.0F;
        }
        float elapsed = Mth.clamp((System.currentTimeMillis() - lastSyncMs) / 50.0F, 0.0F, 20.0F);
        return Math.max(0.0F, current.tiempoFaseRestanteTicks() - elapsed);
    }

    public static boolean isPlayingInputActive() {
        if (current == null || !current.active()) {
            return false;
        }
        if (current.fase() != SillasLocasSyncPayload.FASE_BUSCAR_SILLA
                || current.jugadorLocalSentado()
                || current.jugadorLocalEliminado()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && !mc.player.isSpectator();
    }

    public static boolean isChairPillVisible() {
        return isPlayingInputActive();
    }

    public static boolean isNearFreeChair(LocalPlayer player) {
        if (player == null || !isPlayingInputActive() || current == null || current.sillas() == null) {
            return false;
        }
        for (SillasLocasSyncPayload.SillaEstado se : current.sillas()) {
            if (!se.desbloqueada() || se.ocupada()) {
                continue;
            }
            if (Math.hypot(se.x() - player.getX(), se.z() - player.getZ()) <= DIST_SENTARSE) {
                return true;
            }
        }
        return false;
    }

    public static void intentarSentarse() {
        if (!isPlayingInputActive()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSitSentMs < SIT_DEDUP_MS) {
            return;
        }
        lastSitSentMs = now;
        ClientPlayNetworking.send(new SillasLocasSentarsePayload());
    }

    public static void updateBotInterpolation(BotVisualState bs, long nowMs) {
        double dtSec = bs.lastFrameMs > 0L ? Mth.clamp((nowMs - bs.lastFrameMs) / 1000.0D, 0.0D, 0.1D) : 0.016D;
        bs.lastFrameMs = nowMs;
        double alpha = 1.0D - Math.exp(-15.0D * dtSec);
        bs.x = Mth.lerp(alpha, bs.x, bs.targetX);
        bs.y = Mth.lerp(alpha, bs.y, bs.targetY);
        bs.z = Mth.lerp(alpha, bs.z, bs.targetZ);
        bs.yawDeg = Mth.rotLerp((float) alpha, bs.yawDeg, bs.targetYawDeg);
        bs.dancePhase += (float) (dtSec * 8.5D);
    }

    public static boolean isSeatedCameraActive() {
        if (current == null || !current.active()) {
            return false;
        }
        return current.jugadorLocalSentado()
                && (current.fase() == SillasLocasSyncPayload.FASE_BUSCAR_SILLA
                || current.fase() == SillasLocasSyncPayload.FASE_VEREDICTO);
    }

    public static boolean isSeatedOrCelebration() {
        if (current == null || !current.active()) {
            return false;
        }
        return isSeatedCameraActive() || current.fase() == SillasLocasSyncPayload.FASE_CELEBRACION;
    }

    public static boolean isCinematicActive() {
        if (current != null && current.active()) {
            if (current.fase() == SillasLocasSyncPayload.FASE_CELEBRACION || isSeatedCameraActive()) {
                return true;
            }
        }
        if (lastCamPos != null && camEndMs > 0L) {
            long sinceEnd = System.currentTimeMillis() - camEndMs;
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

        if (current != null && current.active() && current.fase() == SillasLocasSyncPayload.FASE_CELEBRACION) {
            double cx = current.centerX();
            double cy = current.floorY() + 2.0D;
            double cz = current.centerZ();
            double radius = Math.max(6.0D, current.arenaRadius() - 1.0D);
            double camY = current.floorY() + 9.2D;
            double orbitRad = (now % 9000L) / 9000.0D * Math.PI * 2.0D;
            Vec3 targetPos = new Vec3(cx + Math.cos(orbitRad) * radius, camY, cz + Math.sin(orbitRad) * radius);

            double dx = cx - targetPos.x;
            double dy = cy - targetPos.y;
            double dz = cz - targetPos.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - camStartMs) / (float) CAMERA_BLEND_MS);
            Vec3 blendedPos = eyePos.lerp(targetPos, enterT);
            float blendedYaw = Mth.rotLerp(enterT, eyeYaw, targetYaw);
            float blendedPitch = Mth.lerp(enterT, eyePitch, targetPitch);
            float blendedFov = Mth.lerp(enterT, 0.0F, -2.0F);

            lastCamPos = blendedPos;
            lastCamYaw = blendedYaw;
            lastCamPitch = blendedPitch;
            lastCamFovDelta = blendedFov;
            return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
        }

        if (isSeatedCameraActive()) {
            double yawRad = Math.toRadians(eyeYaw);
            double pitchRad = Math.toRadians(Mth.clamp(eyePitch, -38.0F, 52.0F));
            double lookX = -Math.sin(yawRad) * Math.cos(pitchRad);
            double lookY = -Math.sin(pitchRad);
            double lookZ = Math.cos(yawRad) * Math.cos(pitchRad);

            double tx = eyePos.x - lookX * 3.5D;
            double ty = Mth.clamp(eyePos.y - lookY * 3.5D + 1.05D, current.floorY() + 1.1D, current.floorY() + 16.0D);
            double tz = eyePos.z - lookZ * 3.5D;

            double rdx = tx - current.centerX();
            double rdz = tz - current.centerZ();
            double r = Math.hypot(rdx, rdz);
            double maxR = Math.max(4.0D, current.arenaRadius() - 0.6D);
            if (r > maxR) {
                tx = current.centerX() + (rdx / r) * maxR;
                tz = current.centerZ() + (rdz / r) * maxR;
            }
            Vec3 targetPos = new Vec3(tx, ty, tz);

            double focusX = eyePos.x;
            double focusY = eyePos.y - 0.08D;
            double focusZ = eyePos.z;
            double dx = focusX - tx;
            double dy = focusY - ty;
            double dz = focusZ - tz;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - camStartMs) / (float) CAMERA_BLEND_MS);
            Vec3 blendedPos = eyePos.lerp(targetPos, enterT);
            float blendedYaw = Mth.rotLerp(enterT, eyeYaw, targetYaw);
            float blendedPitch = Mth.lerp(enterT, eyePitch, targetPitch);

            lastCamPos = blendedPos;
            lastCamYaw = blendedYaw;
            lastCamPitch = blendedPitch;
            lastCamFovDelta = 0.0F;
            return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, 0.0F);
        }

        if (lastCamPos != null && camEndMs > 0L) {
            long sinceEnd = now - camEndMs;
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
