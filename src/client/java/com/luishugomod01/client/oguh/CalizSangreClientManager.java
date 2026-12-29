package com.luishugomod01.client.oguh;

import com.luishugomod01.network.CalizSangreOrbePayload;
import com.luishugomod01.network.CalizSangreSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class CalizSangreClientManager {

    public static final class BloodOrb {
        public final String dimensionId;
        public final double startX;
        public final double startY;
        public final double startZ;
        public final float radius;
        public final float angleOffset;
        public final float spinSpeed;
        public final float height;
        public final float scale;
        public final long startTimeMs;
        public final long durationMs;

        BloodOrb(String dimensionId, double startX, double startY, double startZ,
                 float radius, float angleOffset, float spinSpeed, float height, float scale,
                 long startTimeMs, long durationMs) {
            this.dimensionId = dimensionId;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.radius = radius;
            this.angleOffset = angleOffset;
            this.spinSpeed = spinSpeed;
            this.height = height;
            this.scale = scale;
            this.startTimeMs = startTimeMs;
            this.durationMs = durationMs;
        }
    }

    public static final class HitPopup {
        public final float hearts;
        public final long startTimeMs;
        public final float offsetX;

        HitPopup(float hearts, long startTimeMs, float offsetX) {
            this.hearts = hearts;
            this.startTimeMs = startTimeMs;
            this.offsetX = offsetX;
        }
    }

    private static boolean active = false;
    private static float progresoGlobal = 0.0f;
    private static float metaGlobal = 50.0f;
    private static float tuAporte = 0.0f;
    private static float minimoPersonal = 50.0f;
    private static boolean evaporando = false;
    private static boolean sellado = false;
    private static boolean quebrado = false;
    private static int tiempoRestanteTicks = 0;
    private static List<CalizSangreSyncPayload.TopEntry> top3 = List.of();

    private static float smoothFillRatio = 0.0f;
    private static float bounceOffset = 0.0f;
    private static float bounceVel = 0.0f;
    private static float rubyPulse = 0.0f;
    private static long lastHitMs = 0L;

    private static final List<BloodOrb> ORBS = new ArrayList<>();
    private static final List<HitPopup> POPUPS = new ArrayList<>();
    private static final int MAX_ORBS = 160;
    private static final int MAX_POPUPS = 10;

    private CalizSangreClientManager() {
    }

    public static boolean isActive() {
        return active;
    }

    public static float getProgresoGlobal() {
        return progresoGlobal;
    }

    public static float getMetaGlobal() {
        return metaGlobal;
    }

    public static float getTuAporte() {
        return tuAporte;
    }

    public static float getMinimoPersonal() {
        return minimoPersonal;
    }

    public static boolean isEvaporando() {
        return evaporando;
    }

    public static boolean isSellado() {
        return sellado;
    }

    public static boolean isQuebrado() {
        return quebrado;
    }

    public static int getTiempoRestanteTicks() {
        return tiempoRestanteTicks;
    }

    public static List<CalizSangreSyncPayload.TopEntry> getTop3() {
        return top3;
    }

    public static float getSmoothFillRatio() {
        return smoothFillRatio;
    }

    public static float getBounceOffset() {
        return bounceOffset;
    }

    public static float getRubyPulse() {
        return rubyPulse;
    }

    public static long getLastHitMs() {
        return lastHitMs;
    }

    public static List<BloodOrb> getActiveOrbs() {
        return ORBS;
    }

    public static List<HitPopup> getActivePopups() {
        return POPUPS;
    }

    public static void manejarSync(CalizSangreSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        boolean wasActive = active;
        active = true;
        progresoGlobal = Math.max(0.0f, payload.progresoGlobal());
        metaGlobal = Math.max(1.0f, payload.metaGlobal());
        tuAporte = Math.max(0.0f, payload.tuAporte());
        minimoPersonal = Math.max(0.0f, payload.minimoPersonal());
        evaporando = payload.evaporando();
        sellado = payload.sellado();
        quebrado = payload.quebrado();
        tiempoRestanteTicks = Math.max(0, payload.tiempoRestanteTicks());
        top3 = payload.top3() != null ? List.copyOf(payload.top3()) : List.of();

        if (!wasActive) {
            smoothFillRatio = Mth.clamp(progresoGlobal / metaGlobal, 0.0f, 1.0f);
        }

        if (payload.ultimoGolpeDelta() > 0.05f) {
            long now = System.currentTimeMillis();
            lastHitMs = now;
            bounceVel -= Math.min(2.6f, 0.9f + payload.ultimoGolpeDelta() * 0.25f);
            rubyPulse = 1.0f;
            float ox = (ThreadLocalRandom.current().nextFloat() - 0.5f) * 14.0f;
            POPUPS.add(new HitPopup(payload.ultimoGolpeDelta(), now, ox));
            while (POPUPS.size() > MAX_POPUPS) {
                POPUPS.removeFirst();
            }
        }
    }

    public static void manejarOrbe(CalizSangreOrbePayload payload) {
        if (payload == null) {
            return;
        }
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int orbCount = payload.corazones() >= 6.0f ? 4 : (payload.corazones() >= 3.0f ? 3 : 2);
        long now = System.currentTimeMillis();
        for (int i = 0; i < orbCount; i++) {
            float radius = 0.45f + rnd.nextFloat() * 0.85f;
            float angle = (float) (i * (Math.PI * 2.0 / orbCount)) + rnd.nextFloat() * 0.8f;
            float spin = (rnd.nextBoolean() ? 1.0f : -1.0f) * (2.6f + rnd.nextFloat() * 1.4f);
            float height = 16.0f + rnd.nextFloat() * 10.0f;
            float scale = 0.16f + Math.min(0.16f, payload.corazones() * 0.02f) + rnd.nextFloat() * 0.05f;
            long dur = 1650L + rnd.nextInt(320);
            ORBS.add(new BloodOrb(
                    payload.dimensionId(),
                    payload.x(),
                    payload.y(),
                    payload.z(),
                    radius,
                    angle,
                    spin,
                    height,
                    scale,
                    now + i * 55L,
                    dur
            ));
        }
        while (ORBS.size() > MAX_ORBS) {
            ORBS.removeFirst();
        }

        if (payload.golpeLocal()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                float pitch = Mth.lerp(Mth.clamp(payload.llenadoRatio(), 0.0f, 1.0f), 0.65f, 1.45f);
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, pitch, 0.45f));
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, pitch * 0.92f, 0.35f));
            }
        }
    }

    public static void tick(Minecraft client) {
        long now = System.currentTimeMillis();
        if (!ORBS.isEmpty()) {
            Iterator<BloodOrb> it = ORBS.iterator();
            while (it.hasNext()) {
                BloodOrb orb = it.next();
                if (now - orb.startTimeMs > orb.durationMs) {
                    it.remove();
                }
            }
        }
        if (!POPUPS.isEmpty()) {
            POPUPS.removeIf(p -> now - p.startTimeMs > 1050L);
        }

        if (!active) {
            return;
        }
        float target = quebrado ? Math.max(0.0f, smoothFillRatio - 0.055f) : Mth.clamp(progresoGlobal / metaGlobal, 0.0f, 1.0f);
        smoothFillRatio = Mth.lerp(quebrado ? 0.35f : 0.22f, smoothFillRatio, target);

        bounceVel += -bounceOffset * 0.34f;
        bounceVel *= 0.72f;
        bounceOffset += bounceVel;
        if (Math.abs(bounceOffset) < 0.01f && Math.abs(bounceVel) < 0.01f) {
            bounceOffset = 0.0f;
            bounceVel = 0.0f;
        }
        rubyPulse = Math.max(0.0f, rubyPulse - 0.08f);
    }

    public static void reset() {
        active = false;
        progresoGlobal = 0.0f;
        metaGlobal = 50.0f;
        tuAporte = 0.0f;
        minimoPersonal = 50.0f;
        evaporando = false;
        sellado = false;
        quebrado = false;
        tiempoRestanteTicks = 0;
        top3 = List.of();
        smoothFillRatio = 0.0f;
        bounceOffset = 0.0f;
        bounceVel = 0.0f;
        rubyPulse = 0.0f;
        lastHitMs = 0L;
        ORBS.clear();
        POPUPS.clear();
    }
}
