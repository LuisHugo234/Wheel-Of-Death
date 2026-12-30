package com.luishugomod01.client.oguh;

import com.luishugomod01.network.TornadosAbismoSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class TornadosAbismoClientManager {

    public static final class ClientTornado {
        public final int id;
        public double prevX;
        public double prevY;
        public double prevZ;
        public double currX;
        public double currY;
        public double currZ;
        public double targetX;
        public double targetY;
        public double targetZ;
        public float prevSpin;
        public float currSpin;
        public float targetSpin;
        public float baseRadius;
        public float height;
        public int debrisRgb;
        public boolean lightningFlash;
        public float lightningGlow;
        public long lastThunderTick;

        ClientTornado(TornadosAbismoSyncPayload.TornadoData d) {
            this.id = d.id();
            this.prevX = d.x();
            this.prevY = d.y();
            this.prevZ = d.z();
            this.currX = d.x();
            this.currY = d.y();
            this.currZ = d.z();
            this.targetX = d.x();
            this.targetY = d.y();
            this.targetZ = d.z();
            this.prevSpin = d.spinPhase();
            this.currSpin = d.spinPhase();
            this.targetSpin = d.spinPhase();
            this.baseRadius = d.baseRadius();
            this.height = d.height();
            this.debrisRgb = d.debrisRgb();
            this.lightningFlash = d.lightningFlash();
            this.lightningGlow = d.lightningFlash() ? 1.0f : 0.0f;
            this.lastThunderTick = -100L;
        }

        void applyTarget(TornadosAbismoSyncPayload.TornadoData d) {
            double distSq = (d.x() - this.currX) * (d.x() - this.currX)
                    + (d.z() - this.currZ) * (d.z() - this.currZ);
            if (distSq > 400.0D) {
                this.prevX = d.x();
                this.prevY = d.y();
                this.prevZ = d.z();
                this.currX = d.x();
                this.currY = d.y();
                this.currZ = d.z();
            }
            this.targetX = d.x();
            this.targetY = d.y();
            this.targetZ = d.z();
            if (d.spinPhase() < this.currSpin - 100.0f) {
                this.prevSpin = d.spinPhase();
                this.currSpin = d.spinPhase();
            }
            this.targetSpin = d.spinPhase();
            this.baseRadius = d.baseRadius();
            this.height = d.height();
            this.debrisRgb = d.debrisRgb();
            if (d.lightningFlash() && !this.lightningFlash) {
                this.lightningGlow = 1.0f;
            }
            this.lightningFlash = d.lightningFlash();
        }

        void tick() {
            this.prevX = this.currX;
            this.prevY = this.currY;
            this.prevZ = this.currZ;
            this.prevSpin = this.currSpin;
            this.currX = Mth.lerp(0.55D, this.currX, this.targetX);
            this.currY = Mth.lerp(0.55D, this.currY, this.targetY);
            this.currZ = Mth.lerp(0.55D, this.currZ, this.targetZ);
            this.currSpin = Mth.lerp(0.55f, this.currSpin, this.targetSpin);
            if (this.lightningFlash) {
                this.lightningGlow = Math.max(this.lightningGlow, 0.90f);
            } else {
                this.lightningGlow = Math.max(0.0f, this.lightningGlow - 0.14f);
            }
        }
    }

    private static final class TornadoWindLoopSound extends AbstractTickableSoundInstance {
        private float targetVolume = 0.0f;
        private float targetPitch = 0.55f;

        TornadoWindLoopSound() {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.01f;
            this.pitch = 0.55f;
            this.relative = false;
            this.attenuation = SoundInstance.Attenuation.LINEAR;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        void updateTarget(double sx, double sy, double sz, float vol, float pt) {
            this.x = sx;
            this.y = sy;
            this.z = sz;
            this.targetVolume = vol;
            this.targetPitch = pt;
        }

        void stopNow() {
            this.stop();
        }

        @Override
        public void tick() {
            if (!active) {
                this.stop();
                return;
            }
            this.volume = Mth.lerp(0.18f, this.volume, this.targetVolume);
            this.pitch = Mth.lerp(0.15f, this.pitch, this.targetPitch);
        }
    }

    private static boolean active = false;
    private static int fase = TornadosAbismoSyncPayload.FASE_INACTIVO;
    private static float targetIntensidad01 = 0.0f;
    private static float smoothIntensidad01 = 0.0f;
    private static boolean dentroDelBunker = false;
    private static boolean enNether = false;
    private static int bunkerX = 0;
    private static int bunkerZ = 0;
    private static int tiempoRestanteTicks = 0;
    private static long lastSyncMs = 0L;
    private static long megaCiclonStartNano = 0L;
    private static final long THUNDER_COOLDOWN_TICKS = 90L;
    private static long lastGlobalThunderTick = -200L;
    private static long clientTickCounter = 0L;
    private static double nearestTornadoDist = Double.MAX_VALUE;
    private static String lastClientDim = "";

    private static final Map<Integer, ClientTornado> TORNADOS = new LinkedHashMap<>();
    private static TornadoWindLoopSound windLoopSound = null;

    private TornadosAbismoClientManager() {
    }

    public static void manejarSync(TornadosAbismoSyncPayload payload) {
        if (payload == null || !payload.active() || payload.fase() == TornadosAbismoSyncPayload.FASE_INACTIVO) {
            reset();
            return;
        }
        int prevFase = fase;
        if (!active) {
            smoothIntensidad01 = Mth.clamp(payload.intensidad01(), 0.0f, 1.0f);
            megaCiclonStartNano = 0L;
        }
        active = true;
        fase = payload.fase();
        targetIntensidad01 = Mth.clamp(payload.intensidad01(), 0.0f, 1.0f);
        dentroDelBunker = payload.dentroDelBunker();
        enNether = payload.enNether();
        bunkerX = payload.bunkerX();
        bunkerZ = payload.bunkerZ();
        tiempoRestanteTicks = Math.max(0, payload.tiempoRestanteTicks());
        lastSyncMs = System.currentTimeMillis();

        if (fase == TornadosAbismoSyncPayload.FASE_MEGA_CICLON
                && prevFase != TornadosAbismoSyncPayload.FASE_MEGA_CICLON) {
            megaCiclonStartNano = System.nanoTime();
        }

        Set<Integer> seen = new HashSet<>();
        Minecraft mc = Minecraft.getInstance();
        for (TornadosAbismoSyncPayload.TornadoData d : payload.tornados()) {
            seen.add(d.id());
            ClientTornado existing = TORNADOS.get(d.id());
            boolean triggerThunder = false;
            if (existing == null) {
                existing = new ClientTornado(d);
                TORNADOS.put(d.id(), existing);
                triggerThunder = d.lightningFlash();
            } else {
                boolean wasFlash = existing.lightningFlash;
                existing.applyTarget(d);
                triggerThunder = d.lightningFlash() && !wasFlash;
            }
            if (triggerThunder && mc != null && mc.level != null && mc.player != null
                    && mc.level.dimension().equals(Level.OVERWORLD)
                    && (clientTickCounter - lastGlobalThunderTick) >= THUNDER_COOLDOWN_TICKS
                    && (clientTickCounter - existing.lastThunderTick) >= 25L) {
                double dist = Math.hypot(mc.player.getX() - existing.currX, mc.player.getZ() - existing.currZ);
                if (dist <= 135.0D) {
                    existing.lastThunderTick = clientTickCounter;
                    lastGlobalThunderTick = clientTickCounter;
                    float prox = 1.0f - Mth.clamp((float) (dist / 135.0D), 0.0f, 1.0f);
                    float vol = (0.16f + 0.42f * prox) * (dentroDelBunker ? 0.35f : 1.0f);
                    float pt = Mth.lerp(prox, 0.62f, 0.96f);
                    double sx = mc.player.getX() + (existing.currX - mc.player.getX()) * Math.min(1.0D, 14.0D / Math.max(1.0D, dist));
                    double sz = mc.player.getZ() + (existing.currZ - mc.player.getZ()) * Math.min(1.0D, 14.0D / Math.max(1.0D, dist));
                    mc.level.playLocalSound(sx, mc.player.getY() + 10.0D, sz,
                            SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, vol, pt, false);
                }
            }
        }
        TORNADOS.keySet().removeIf(id -> !seen.contains(id));
    }

    public static void tick(Minecraft client) {
        clientTickCounter++;
        if (client == null || client.level == null || client.player == null) {
            if (active) {
                reset();
            }
            return;
        }
        String currentDim = client.level.dimension().identifier().toString();
        if (!lastClientDim.isEmpty() && !lastClientDim.equals(currentDim)) {
            stopWindSound();
        }
        lastClientDim = currentDim;

        if (!active) {
            return;
        }
        if (lastSyncMs > 0L && (System.currentTimeMillis() - lastSyncMs) > 10000L) {
            reset();
            return;
        }

        smoothIntensidad01 = Mth.lerp(0.18f, smoothIntensidad01, targetIntensidad01);
        for (ClientTornado t : TORNADOS.values()) {
            t.tick();
        }

        LocalPlayer player = client.player;
        if (!client.level.dimension().equals(Level.OVERWORLD) || TORNADOS.isEmpty()) {
            nearestTornadoDist = Double.MAX_VALUE;
            stopWindSound();
            return;
        }

        ClientTornado nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (ClientTornado t : TORNADOS.values()) {
            double d = Math.hypot(player.getX() - t.currX, player.getZ() - t.currZ);
            if (d < bestDist) {
                bestDist = d;
                nearest = t;
            }
        }
        nearestTornadoDist = bestDist;

        if (nearest == null) {
            stopWindSound();
            return;
        }

        float prox = 1.0f - Mth.clamp((float) (bestDist / 75.0D), 0.0f, 1.0f);
        float baseVol = (0.04f + 0.50f * prox * prox) * (0.75f + 0.40f * smoothIntensidad01);
        if (fase == TornadosAbismoSyncPayload.FASE_MEGA_CICLON) {
            baseVol = Math.max(baseVol, 0.58f);
        }
        float finalVol = Mth.clamp(baseVol * (dentroDelBunker ? 0.28f : 1.0f), 0.02f, 0.72f);
        float finalPitch = Mth.lerp(prox, 0.50f, 0.92f) * (dentroDelBunker ? 0.72f : 1.0f);

        double dx = nearest.currX - player.getX();
        double dz = nearest.currZ - player.getZ();
        double len = Math.max(0.001D, Math.hypot(dx, dz));
        double soundDist = Math.min(4.0D, len);
        double sx = player.getX() + (dx / len) * soundDist;
        double sy = player.getY() + 1.5D;
        double sz = player.getZ() + (dz / len) * soundDist;

        if (windLoopSound == null || windLoopSound.isStopped()) {
            windLoopSound = new TornadoWindLoopSound();
            windLoopSound.updateTarget(sx, sy, sz, finalVol, finalPitch);
            client.getSoundManager().play(windLoopSound);
        } else {
            windLoopSound.updateTarget(sx, sy, sz, finalVol, finalPitch);
        }

        if (clientTickCounter % 30L == 0L && bestDist < 48.0D) {
            float gustProx = 1.0f - Mth.clamp((float) (bestDist / 48.0D), 0.0f, 1.0f);
            float gustVol = (0.14f + 0.30f * gustProx) * (dentroDelBunker ? 0.26f : 1.0f);
            boolean whirl = ((clientTickCounter / 30L) & 1L) == 0L;
            client.level.playLocalSound(
                    sx, sy, sz,
                    whirl ? SoundEvents.BREEZE_WHIRL : SoundEvents.BREEZE_IDLE_AIR,
                    SoundSource.AMBIENT,
                    gustVol,
                    whirl ? (0.62f + 0.18f * gustProx) : (0.58f + 0.12f * gustProx),
                    false
            );
        }
    }

    private static void stopWindSound() {
        if (windLoopSound != null) {
            windLoopSound.stopNow();
            windLoopSound = null;
        }
    }

    public static void reset() {
        active = false;
        fase = TornadosAbismoSyncPayload.FASE_INACTIVO;
        targetIntensidad01 = 0.0f;
        smoothIntensidad01 = 0.0f;
        dentroDelBunker = false;
        enNether = false;
        bunkerX = 0;
        bunkerZ = 0;
        tiempoRestanteTicks = 0;
        lastSyncMs = 0L;
        megaCiclonStartNano = 0L;
        lastGlobalThunderTick = -200L;
        nearestTornadoDist = Double.MAX_VALUE;
        TORNADOS.clear();
        stopWindSound();
    }

    public static boolean isActive() {
        return active;
    }

    public static int getFase() {
        return fase;
    }

    public static float getSmoothIntensidad01() {
        return smoothIntensidad01;
    }

    public static boolean isDentroDelBunker() {
        return dentroDelBunker;
    }

    public static boolean isEnNether() {
        return enNether;
    }

    public static int getBunkerX() {
        return bunkerX;
    }

    public static int getBunkerZ() {
        return bunkerZ;
    }

    public static int getTiempoRestanteTicks() {
        return tiempoRestanteTicks;
    }

    public static double getNearestTornadoDist() {
        return nearestTornadoDist;
    }

    public static Collection<ClientTornado> getTornados() {
        return TORNADOS.values();
    }

    public static float getMegaCiclonElapsedSec() {
        if (!active || fase != TornadosAbismoSyncPayload.FASE_MEGA_CICLON || megaCiclonStartNano == 0L) {
            return 0.0f;
        }
        return Math.max(0.0f, (System.nanoTime() - megaCiclonStartNano) * 1.0e-9f);
    }

    private static float getShakeAmplitude() {
        if (!active) {
            return 0.0f;
        }
        float amp = 0.0f;
        if (nearestTornadoDist < 34.0D) {
            float u = 1.0f - Mth.clamp((float) (nearestTornadoDist / 34.0D), 0.0f, 1.0f);
            amp = (0.12f + 1.15f * u * u) * (0.85f + 0.40f * smoothIntensidad01);
        }
        if (fase == TornadosAbismoSyncPayload.FASE_MEGA_CICLON) {
            float sec = getMegaCiclonElapsedSec();
            float env = 1.0f - Mth.clamp(sec / 2.5f, 0.0f, 1.0f) * 0.55f;
            amp = Math.max(amp, 1.55f * env);
        }
        if (dentroDelBunker) {
            amp *= 0.14f;
        }
        return amp;
    }

    public static float getShakeYawOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001f) {
            return 0.0f;
        }
        double t = System.nanoTime() * 1.0e-9D;
        return (float) ((Math.sin(t * 47.0D) * 0.65D + Math.cos(t * 79.0D) * 0.35D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getShakeAmplitude();
        if (amp <= 0.001f) {
            return 0.0f;
        }
        double t = System.nanoTime() * 1.0e-9D;
        return (float) ((Math.cos(t * 59.0D) * 0.65D + Math.sin(t * 97.0D) * 0.35D) * amp);
    }
}
