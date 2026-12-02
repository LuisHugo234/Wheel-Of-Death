package com.luishugomod01.client.oguh;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.OguhDestierroPayload;
import com.luishugomod01.network.OguhMeteoroPayload;
import com.luishugomod01.network.OguhSilencioSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class OguhExtraClientManager {

    public static final class ActiveMeteor {
        public final String dimensionId;
        public final double startX;
        public final double startY;
        public final double startZ;
        public final double impactX;
        public final double impactY;
        public final double impactZ;
        public final float radius;
        public final int warningMs;
        public final int fireMs;
        public final long startTimeMs;
        public boolean impactTriggered = false;

        ActiveMeteor(OguhMeteoroPayload p) {
            this.dimensionId = p.dimensionId();
            this.startX = p.startX();
            this.startY = p.startY();
            this.startZ = p.startZ();
            this.impactX = p.impactX();
            this.impactY = p.impactY();
            this.impactZ = p.impactZ();
            this.radius = p.radius();
            this.warningMs = Math.max(500, p.warningMs());
            this.fireMs = Math.max(1000, p.fireMs());
            this.startTimeMs = System.currentTimeMillis();
        }
    }

    public static final class ActiveBanishment {
        public final UUID playerUuid;
        public final String playerName;
        public final String dimensionId;
        public final double x;
        public final double y;
        public final double z;
        public final float baseYawDeg;
        public final float basePitchDeg;
        public final Vec3 eyeStartPos;
        public final long startTimeMs;
        public final long startNano;
        public final long durationMs;

        public boolean phaseInvokePlayed = false;
        public boolean phaseChainLaunchPlayed = false;
        public boolean phaseChainImpactPlayed = false;
        public boolean phaseAbyssYankPlayed = false;
        public boolean phaseSuctionPlayed = false;
        public boolean phasePactClosePlayed = false;

        ActiveBanishment(OguhDestierroPayload p, float baseYawDeg, float basePitchDeg, Vec3 eyeStartPos) {
            this.playerUuid = p.jugadorUuid();
            this.playerName = p.nombreJugador();
            this.dimensionId = p.dimensionId();
            this.x = p.x();
            this.y = p.y();
            this.z = p.z();
            this.baseYawDeg = baseYawDeg;
            this.basePitchDeg = basePitchDeg;
            this.eyeStartPos = eyeStartPos;
            this.startTimeMs = System.currentTimeMillis();
            this.startNano = System.nanoTime();
            this.durationMs = Math.max(3000L, p.durationMs());
        }

        public long elapsedMs(long now) {
            return Math.max(0L, now - this.startTimeMs);
        }

        public float elapsedSeconds(long nowNano) {
            return Math.max(0.0f, (nowNano - this.startNano) * 1.0e-9f);
        }

        public float normalizedSeconds(long nowNano) {
            float durSec = Math.max(0.1f, this.durationMs * 0.001f);
            return elapsedSeconds(nowNano) * (5.6f / durSec);
        }

        public boolean isExpired(long now) {
            return elapsedMs(now) >= this.durationMs;
        }
    }

    private static final List<ActiveMeteor> ACTIVE_METEORS = new ArrayList<>();
    private static final List<ActiveBanishment> ACTIVE_BANISHMENTS = new ArrayList<>();

    private static boolean silencioActivo = false;
    private static float targetNoisePct = 0.0f;
    private static float smoothNoisePct = 0.0f;
    private static boolean haciendoRuido = false;
    private static boolean silencioSeguro = true;
    private static String detalleRuido = "";
    private static long lastNoiseUpdateNano = 0L;
    private static float spikePulse = 0.0f;

    private OguhExtraClientManager() {}

    public static void manejarMeteoro(OguhMeteoroPayload payload) {
        if (payload == null) {
            return;
        }
        if (payload.limpiarTodo()) {
            ACTIVE_METEORS.clear();
            return;
        }
        if (ACTIVE_METEORS.size() > 64) {
            ACTIVE_METEORS.removeFirst();
        }
        ACTIVE_METEORS.add(new ActiveMeteor(payload));
    }

    public static void manejarSilencioSync(OguhSilencioSyncPayload payload) {
        if (payload == null || !payload.activo()) {
            silencioActivo = false;
            targetNoisePct = 0.0f;
            smoothNoisePct = 0.0f;
            haciendoRuido = false;
            silencioSeguro = true;
            detalleRuido = "";
            spikePulse = 0.0f;
            return;
        }
        if (payload.ruidoPct() - targetNoisePct >= 4.0f) {
            spikePulse = 1.0f;
        }
        silencioActivo = true;
        targetNoisePct = Mth.clamp(payload.ruidoPct(), 0.0f, 100.0f);
        haciendoRuido = payload.haciendoRuido();
        silencioSeguro = payload.silencioSeguro();
        detalleRuido = payload.detalleRuido() != null ? payload.detalleRuido() : "";
    }

    public static void manejarDestierro(OguhDestierroPayload payload) {
        if (payload == null) {
            return;
        }
        if (payload.cancelar()) {
            ACTIVE_BANISHMENTS.removeIf(b -> b.playerUuid.equals(payload.jugadorUuid()));
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float yaw = 0.0f;
        float pitch = 0.0f;
        Vec3 eyePos = new Vec3(payload.x(), payload.y() + 1.62, payload.z());
        if (mc != null && mc.player != null) {
            if (mc.player.getUUID().equals(payload.jugadorUuid())) {
                yaw = mc.player.getYRot();
                pitch = mc.player.getXRot();
                eyePos = mc.player.getEyePosition(1.0f);
            } else {
                double dx = mc.player.getX() - payload.x();
                double dz = mc.player.getZ() - payload.z();
                yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
            }
        }
        ACTIVE_BANISHMENTS.removeIf(b -> b.playerUuid.equals(payload.jugadorUuid()));
        ACTIVE_BANISHMENTS.add(new ActiveBanishment(payload, yaw, pitch, eyePos));
    }

    public static void reset() {
        ACTIVE_METEORS.clear();
        ACTIVE_BANISHMENTS.clear();
        silencioActivo = false;
        targetNoisePct = 0.0f;
        smoothNoisePct = 0.0f;
        haciendoRuido = false;
        silencioSeguro = true;
        detalleRuido = "";
        lastNoiseUpdateNano = 0L;
        spikePulse = 0.0f;
    }

    public static List<ActiveMeteor> getActiveMeteors() {
        return ACTIVE_METEORS;
    }

    public static List<ActiveBanishment> getActiveBanishments() {
        return ACTIVE_BANISHMENTS;
    }

    public static boolean isSilencioActivo() {
        return silencioActivo;
    }

    public static float getSmoothNoisePct() {
        long nowNano = System.nanoTime();
        if (lastNoiseUpdateNano == 0L) {
            lastNoiseUpdateNano = nowNano;
        }
        float dt = Math.min(0.1f, Math.max(0.0f, (nowNano - lastNoiseUpdateNano) * 1.0e-9f));
        lastNoiseUpdateNano = nowNano;
        float k = 1.0f - (float) Math.exp(-dt * 12.0f);
        smoothNoisePct = Mth.lerp(k, smoothNoisePct, targetNoisePct);
        spikePulse = Math.max(0.0f, spikePulse - dt * 2.8f);
        return smoothNoisePct;
    }

    public static boolean isHaciendoRuido() {
        return haciendoRuido;
    }

    public static boolean isSilencioSeguro() {
        return silencioSeguro;
    }

    public static String getDetalleRuido() {
        return detalleRuido;
    }

    public static float getSpikePulse() {
        return spikePulse;
    }

    public static ActiveBanishment getLocalBanishment() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null || ACTIVE_BANISHMENTS.isEmpty()) {
            return null;
        }
        long now = System.currentTimeMillis();
        String dim = mc.level.dimension().identifier().toString();
        UUID localId = mc.player.getUUID();
        for (ActiveBanishment b : ACTIVE_BANISHMENTS) {
            if (!b.isExpired(now) && b.playerUuid.equals(localId) && b.dimensionId.equals(dim)) {
                return b;
            }
        }
        return null;
    }

    public static boolean isLocalPlayerBanished() {
        return getLocalBanishment() != null;
    }

    public static boolean shouldHideBanishedPlayer(UUID uuid) {
        if (uuid == null || ACTIVE_BANISHMENTS.isEmpty()) {
            return false;
        }
        long now = System.currentTimeMillis();
        for (ActiveBanishment b : ACTIVE_BANISHMENTS) {
            if (b.playerUuid.equals(uuid) && !b.isExpired(now)) {
                return true;
            }
        }
        return false;
    }

    public static ReviveRitualClientManager.CameraPose computeBanishmentCamera(LocalPlayer player, float partialTick) {
        ActiveBanishment b = getLocalBanishment();
        if (b == null) {
            return null;
        }
        long nowNano = System.nanoTime();
        float sec = Mth.clamp(b.normalizedSeconds(nowNano), 0.0f, 5.6f);
        float tNorm = Mth.clamp(sec / 5.6f, 0.0f, 1.0f);

        float startOrbitDeg = b.baseYawDeg + 142.0f;
        float orbitSweep = 40.0f * easeInOutCubic(tNorm);
        double rad = Math.toRadians(startOrbitDeg + orbitSweep);

        double radius;
        double camHeight;
        double lookY;
        float fovDelta;

        if (sec < 0.85f) {
            float e = easeInOutCubic(sec / 0.85f);
            radius = Mth.lerp(e, 1.25, 4.22);
            camHeight = Mth.lerp(e, 1.92, 2.42);
            lookY = Mth.lerp(e, b.y + 0.92, b.y + 0.60);
            fovDelta = Mth.lerp(e, 0.0f, 4.8f);
        } else if (sec < 2.20f) {
            float u = (sec - 0.85f) / 1.35f;
            float e = easeInOutCubic(u);
            radius = Mth.lerp(e, 4.22, 4.10);
            camHeight = Mth.lerp(e, 2.42, 2.38);
            lookY = Mth.lerp(e, b.y + 0.60, b.y + 0.56);
            fovDelta = Mth.lerp(e, 4.8f, 3.2f);
        } else if (sec < 4.80f) {
            float u = (sec - 2.20f) / 2.60f;
            float e = easeInOutCubic(u);
            radius = Mth.lerp(e, 4.10, 3.50);
            camHeight = Mth.lerp(e, 2.38, 2.24);
            lookY = Mth.lerp(e, b.y + 0.56, b.y - 0.38);
            fovDelta = Mth.lerp(e, 3.2f, -3.5f);
        } else {
            float u = Mth.clamp((sec - 4.80f) / 0.80f, 0.0f, 1.0f);
            float e = easeInOutCubic(u);
            radius = Mth.lerp(e, 3.50, 3.12);
            camHeight = Mth.lerp(e, 2.24, 2.10);
            lookY = Mth.lerp(e, b.y - 0.38, b.y - 0.44);
            fovDelta = Mth.lerp(e, -3.5f, -5.2f);
        }

        double shakePosX = 0.0;
        double shakePosY = 0.0;
        double shakePosZ = 0.0;
        float shakeYaw = 0.0f;
        float shakePitch = 0.0f;

        if (sec >= 1.05f && sec < 1.48f) {
            float u = (sec - 1.05f) / 0.43f;
            float env = Mth.sin(u * Mth.PI) * (1.0f - u * 0.55f);
            shakePosX += Mth.sin(sec * 78.0f) * 0.088 * env;
            shakePosY += Mth.cos(sec * 94.0f) * 0.120 * env;
            shakePosZ += Mth.sin(sec * 64.0f + 1.3f) * 0.088 * env;
            shakeYaw += Mth.sin(sec * 86.0f) * 1.50f * env;
            shakePitch += Mth.cos(sec * 102.0f) * 1.70f * env;
        }

        if (sec >= 2.20f && sec < 2.58f) {
            float u = (sec - 2.20f) / 0.38f;
            float env = (1.0f - u) * (1.0f - u);
            shakePosY -= 0.095 * env;
            shakePitch += 1.35f * Mth.sin(u * 42.0f) * env;
            shakeYaw += 0.85f * Mth.cos(u * 38.0f) * env;
        }

        if (sec >= 2.70f && sec < 4.80f) {
            float u = (sec - 2.70f) / 2.10f;
            float amp = Mth.lerp(u * u, 0.012f, 0.064f);
            float angAmp = Mth.lerp(u * u, 0.22f, 1.30f);
            shakePosX += Mth.sin(sec * 69.0f) * amp;
            shakePosY += Mth.cos(sec * 83.0f) * amp * 1.15f;
            shakePosZ += Mth.sin(sec * 74.0f + 2.1f) * amp;
            shakeYaw += Mth.sin(sec * 63.0f) * angAmp;
            shakePitch += Mth.cos(sec * 77.0f) * angAmp;
        }

        if (sec >= 4.80f && sec < 5.15f) {
            float u = (sec - 4.80f) / 0.35f;
            float env = (1.0f - u) * (1.0f - u);
            shakePosY += Mth.sin(sec * 52.0f) * 0.055 * env;
            shakePitch += Mth.cos(sec * 48.0f) * 0.90f * env;
        }

        Vec3 orbitDesired = new Vec3(
                b.x + Math.cos(rad) * radius + shakePosX,
                b.y + camHeight + shakePosY,
                b.z + Math.sin(rad) * radius + shakePosZ
        );
        Vec3 camPos = clipCamera(player, new Vec3(b.x, b.y + 1.15, b.z), orbitDesired);
        Vec3 lookTarget = new Vec3(b.x, lookY, b.z);

        float[] rot = lookAt(camPos, lookTarget);
        float finalYaw = rot[0] + shakeYaw;
        float finalPitch = Mth.clamp(rot[1] + shakePitch, -89.0f, 89.0f);
        return new ReviveRitualClientManager.CameraPose(camPos, finalYaw, finalPitch, fovDelta);
    }

    private static Vec3 clipCamera(LocalPlayer player, Vec3 anchor, Vec3 desired) {
        if (player.level() == null) {
            return desired;
        }
        HitResult hit = player.level().clip(new ClipContext(
                anchor,
                desired,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                player
        ));
        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 dir = desired.subtract(anchor);
            double len = dir.length();
            if (len > 0.4) {
                double safe = Math.max(1.25, anchor.distanceTo(hit.getLocation()) - 0.35);
                return anchor.add(dir.scale(safe / len));
            }
        }
        return desired;
    }

    private static float[] lookAt(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yRot = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
        float xRot = (float) -(Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG);
        return new float[]{yRot, Mth.clamp(xRot, -89.0f, 89.0f)};
    }

    public static void tick(Minecraft client) {
        if (client == null || client.level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        ClientLevel level = client.level;
        String currentDim = level.dimension().identifier().toString();
        LocalPlayer localPlayer = client.player;
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        Iterator<ActiveMeteor> mit = ACTIVE_METEORS.iterator();
        while (mit.hasNext()) {
            ActiveMeteor m = mit.next();
            long elapsed = now - m.startTimeMs;
            if (elapsed >= (long) m.warningMs + m.fireMs) {
                mit.remove();
                continue;
            }
            if (!m.dimensionId.equals(currentDim)) {
                continue;
            }
            if (elapsed < m.warningMs) {
                if (elapsed >= 150L) {
                    float t = Mth.clamp((float) (elapsed - 150L) / (float) (m.warningMs - 150L), 0.0f, 1.0f);
                    float fallT = t * t * (0.25f + 0.75f * t);
                    double mx = Mth.lerp(fallT, m.startX, m.impactX);
                    double my = Mth.lerp(fallT, m.startY, m.impactY + 0.35);
                    double mz = Mth.lerp(fallT, m.startZ, m.impactZ);
                    level.addParticle(ParticleTypes.FLAME, mx, my, mz, (rng.nextDouble() - 0.5) * 0.05, 0.05, (rng.nextDouble() - 0.5) * 0.05);
                    level.addParticle(ParticleTypes.WITCH, mx, my, mz, (rng.nextDouble() - 0.5) * 0.06, 0.04, (rng.nextDouble() - 0.5) * 0.06);
                }
            } else {
                if (!m.impactTriggered) {
                    m.impactTriggered = true;
                    if (localPlayer != null) {
                        double dSq = localPlayer.distanceToSqr(m.impactX, m.impactY, m.impactZ);
                        if (dSq < 36.0 * 36.0) {
                            float dist = (float) Math.sqrt(dSq);
                            float str = Mth.clamp(2.1f * (1.0f - dist / 36.0f), 0.25f, 2.1f);
                            ReviveRitualClientManager.triggerShake(str, 340L);
                        }
                    }
                    for (int i = 0; i < 18; i++) {
                        double ang = rng.nextDouble() * Math.PI * 2.0;
                        double spd = 0.12 + rng.nextDouble() * 0.24;
                        level.addParticle(i % 2 == 0 ? ParticleTypes.WITCH : ParticleTypes.SOUL_FIRE_FLAME,
                                m.impactX, m.impactY + 0.35, m.impactZ,
                                Math.cos(ang) * spd, 0.10 + rng.nextDouble() * 0.20, Math.sin(ang) * spd);
                    }
                }
                if (!client.isPaused()) {
                    for (int i = 0; i < 3; i++) {
                        double ang = rng.nextDouble() * Math.PI * 2.0;
                        double r = rng.nextDouble() * (m.radius * 0.82);
                        level.addParticle(i == 0 ? ParticleTypes.WITCH : ParticleTypes.PORTAL,
                                m.impactX + Math.cos(ang) * r,
                                m.impactY + 0.12 + rng.nextDouble() * 0.4,
                                m.impactZ + Math.sin(ang) * r,
                                0.0, 0.06 + rng.nextDouble() * 0.05, 0.0);
                    }
                }
            }
        }

        long nowNano = System.nanoTime();
        Iterator<ActiveBanishment> bit = ACTIVE_BANISHMENTS.iterator();
        while (bit.hasNext()) {
            ActiveBanishment b = bit.next();
            long elapsed = b.elapsedMs(now);
            if (elapsed >= b.durationMs) {
                bit.remove();
                continue;
            }
            if (!b.dimensionId.equals(currentDim)) {
                continue;
            }
            boolean isLocal = localPlayer != null && localPlayer.getUUID().equals(b.playerUuid);
            boolean near = isLocal || (localPlayer != null && localPlayer.distanceToSqr(b.x, b.y, b.z) <= 56.0 * 56.0);
            if (!near) {
                continue;
            }

            float sec = b.normalizedSeconds(nowNano);

            if (!b.phaseInvokePlayed && sec >= 0.0f) {
                b.phaseInvokePlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_SONIC_CHARGE, 0.56f, 0.85f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.55f, 0.85f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ANCIENT_DEBRIS_BREAK, 0.52f, 0.90f));
                }
                if (isLocal) {
                    ReviveRitualClientManager.triggerShake(1.1f, 650L);
                }
            }
            if (!b.phaseChainLaunchPlayed && sec >= 0.80f) {
                b.phaseChainLaunchPlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_PLACE, 1.15f, 0.90f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_STEP, 0.85f, 0.95f));
                }
            }
            if (!b.phaseChainImpactPlayed && sec >= 1.15f) {
                b.phaseChainImpactPlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_BREAK, 0.55f, 1.0f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ANCIENT_DEBRIS_BREAK, 0.48f, 1.0f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GHAST_SCREAM, 0.48f, 0.62f));
                }
                if (isLocal) {
                    ReviveRitualClientManager.triggerShake(2.35f, 380L);
                }
                for (int i = 0; i < 8; i++) {
                    double ang = rng.nextDouble() * Math.PI * 2.0;
                    double spd = 0.12 + rng.nextDouble() * 0.18;
                    double py = b.y + 0.72 + rng.nextDouble() * 0.62;
                    var pType = (i % 2 == 0) ? ParticleTypes.LAVA : ParticleTypes.CRIMSON_SPORE;
                    level.addParticle(pType,
                            b.x + Math.cos(ang) * 0.25, py, b.z + Math.sin(ang) * 0.25,
                            Math.cos(ang) * spd, 0.05 + rng.nextDouble() * 0.12, Math.sin(ang) * spd);
                }
            }
            if (!b.phaseAbyssYankPlayed && sec >= 2.20f) {
                b.phaseAbyssYankPlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_ROAR, 0.56f, 0.88f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SOUL_ESCAPE.value(), 0.58f, 0.92f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_BREAK, 0.62f, 0.95f));
                }
                if (isLocal) {
                    ReviveRitualClientManager.triggerShake(1.95f, 400L);
                }
            }
            if (!b.phaseSuctionPlayed && sec >= 2.70f) {
                b.phaseSuctionPlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PORTAL_TRIGGER, 0.52f, 0.72f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WITHER_DEATH, 0.50f, 0.62f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GHAST_HURT, 0.48f, 0.72f));
                }
                if (isLocal) {
                    ReviveRitualClientManager.triggerShake(2.25f, 1850L);
                }
            }
            if (!b.phasePactClosePlayed && sec >= 4.80f) {
                b.phasePactClosePlayed = true;
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_DEACTIVATE, 0.52f, 0.88f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.55f, 0.95f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.48f, 0.90f));
                }
                if (isLocal) {
                    ReviveRitualClientManager.triggerShake(1.7f, 600L);
                }
            }

            if (!client.isPaused() && sec >= 0.15f && sec < 5.05f) {
                if (sec < 2.20f) {
                    if (localPlayer == null || localPlayer.tickCount % 2 == 0) {
                        double ang = rng.nextDouble() * Math.PI * 2.0;
                        double rad = 1.75 + rng.nextDouble() * 0.85;
                        level.addParticle(ParticleTypes.CRIMSON_SPORE,
                                b.x + Math.cos(ang) * rad, b.y + 0.06, b.z + Math.sin(ang) * rad,
                                0.0, 0.03 + rng.nextDouble() * 0.05, 0.0);
                    }
                } else {
                    for (int i = 0; i < 2; i++) {
                        double ang = rng.nextDouble() * Math.PI * 2.0;
                        double rad = 0.88 + rng.nextDouble() * 0.36;
                        var pType = (i == 0) ? ParticleTypes.SMOKE : ParticleTypes.CRIMSON_SPORE;
                        level.addParticle(pType,
                                b.x + Math.cos(ang) * rad, b.y + 0.06, b.z + Math.sin(ang) * rad,
                                (rng.nextDouble() - 0.5) * 0.015, 0.06 + rng.nextDouble() * 0.09, (rng.nextDouble() - 0.5) * 0.015);
                    }
                }
            }
        }
    }

    private static float easeOutCubic(float t) {
        float u = 1.0f - Mth.clamp(t, 0.0f, 1.0f);
        return 1.0f - u * u * u;
    }

    private static float easeInOutCubic(float t) {
        float c = Mth.clamp(t, 0.0f, 1.0f);
        return c < 0.5f ? 4.0f * c * c * c : 1.0f - (float) Math.pow(-2.0f * c + 2.0f, 3.0) * 0.5f;
    }
}
