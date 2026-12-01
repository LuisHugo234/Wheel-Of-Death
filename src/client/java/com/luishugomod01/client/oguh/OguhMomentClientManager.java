package com.luishugomod01.client.oguh;

import com.luishugomod01.client.gui.FantasmaMuerteHudOverlay;
import com.luishugomod01.client.gui.OguhChallengeHudOverlay;
import com.luishugomod01.client.gui.RuletaHudOverlay;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Gestor cliente de la secuencia del Momento Oguh:
 * - Fase 1 (0.0s .. 5.1s): Giro de ruleta desvaneciéndose visual y sonoramente hasta el silencio.
 * - Fase 2 (5.1s .. 10.2s): Calavera riendo en pantalla sin textos ni contador de vidas.
 * - Fase 3A (10.2s .. 17.2s): Mancha superpuesta con borde orgánico amplio que nace desde el cenit
 *   sobre el cielo actual (sin alterar día/noche, sol, luna ni niebla base) y despliega las nubes de tormenta estáticas.
 * - Fase 3B (17.2s .. 19.2s): Grieta eléctrica roja rasgando el ojo central de la tormenta.
 * - Fase 3C (19.2s .. 21.4s): Apertura de la grieta espacial amplia con Oguh asomándose nítido en su interior.
 * - Fase 3D (21.4s .. 54.0s): Relámpagos internos irregulares en las nubes y cabezazos periódicos con ondas de domo completo.
 * - Fase 3E (54.0s .. 60.6s): Cierre de la grieta y repliegue continuo de la mancha descubriendo el cielo intacto.
 */
public final class OguhMomentClientManager {

    public static final long PHASE_SKULL_HUD_START_MS = 5100L;
    public static final long PHASE_SKY_START_MS = 10200L;
    public static final long PHASE_BLANKET_FULL_MS = 18700L; // expansion del cielo: 8.5s desde PHASE_SKY_START_MS
    public static final long PHASE_CRACK_FULL_MS = 21300L; // fin de la tension previa; inicio del desgarro
    public static final long CRACK_PROPAGATE_MS = 2200L;
    public static final long CRACK_TENSION_MS = 400L;
    public static final long PHASE_RIFT_OPEN_MS = 22100L; // desgarro de 0.8s

    public static final long DEFAULT_CLOSE_START_MS = 54000L;
    public static final long CLOSE_RIFT_MS = 1350L;
    public static final long CLOSE_CRACK_MS = 2050L;
    public static final long CLOSE_STAIN_DURATION_MS = 6000L;
    public static final long CLOSE_TOTAL_MS = CLOSE_CRACK_MS + CLOSE_STAIN_DURATION_MS;

    public static final long CABEZAZO_INTERVAL_MS = 6500L;
    public static final long CABEZAZO_FIRST_DELAY_MS = 1700L;
    public static final long CABEZAZO_WINDUP_MS = 240L;
    public static final long CABEZAZO_LUNGE_PEAK_MS = 430L;
    public static final long CABEZAZO_SNAPBACK_END_MS = 740L;

    public static final class CabezazoBurst {
        public final long impactStartMs;
        public final long seed;

        CabezazoBurst(long impactStartMs, long seed) {
            this.impactStartMs = impactStartMs;
            this.seed = seed;
        }
    }

    /** Pulso localizado de relámpago interno detrás de las nubes del espiral estático. */
    public static final class StormLightningFlash {
        public final long startMs;
        public final long durationMs;
        public final float centerAngleRad;
        public final float centerPhiRad;
        public final float angularSpreadRad;
        public final float radialSpreadRad;
        public final float peakIntensity;
        public final int flickerPattern;

        StormLightningFlash(
                long startMs,
                long durationMs,
                float centerAngleRad,
                float centerPhiRad,
                float angularSpreadRad,
                float radialSpreadRad,
                float peakIntensity,
                int flickerPattern
        ) {
            this.startMs = startMs;
            this.durationMs = durationMs;
            this.centerAngleRad = centerAngleRad;
            this.centerPhiRad = centerPhiRad;
            this.angularSpreadRad = angularSpreadRad;
            this.radialSpreadRad = radialSpreadRad;
            this.peakIntensity = peakIntensity;
            this.flickerPattern = flickerPattern;
        }

        public float evaluateEnvelope(long now) {
            long dt = now - this.startMs;
            if (dt < 0L || dt >= this.durationMs) {
                return 0.0f;
            }
            float u = (float) dt / (float) this.durationMs;
            // Pulsos irregulares de doble/triple destello simulando relámpagos internos entre nubes
            float leader = (float) Math.exp(-Math.pow((u - 0.11f) / 0.055f, 2.0));
            float mainStroke = (float) Math.exp(-Math.pow((u - 0.29f) / 0.085f, 2.0));
            float secondary = (this.flickerPattern % 2 == 0)
                    ? 0.72f * (float) Math.exp(-Math.pow((u - 0.50f) / 0.075f, 2.0))
                    : 0.55f * (float) Math.exp(-Math.pow((u - 0.44f) / 0.060f, 2.0))
                      + 0.48f * (float) Math.exp(-Math.pow((u - 0.64f) / 0.070f, 2.0));
            float afterglow = 0.34f * Mth.clamp(1.0f - u, 0.0f, 1.0f) * Mth.clamp(u / 0.16f, 0.0f, 1.0f);
            return Mth.clamp(Math.max(Math.max(leader * 0.82f, mainStroke), secondary) + afterglow, 0.0f, 1.25f)
                    * this.peakIntensity;
        }
    }

    private static boolean active = false;
    private static long sequenceStartMs = 0L;
    private static long closeTriggerMs = -1L;
    private static float fixedRiftYawDeg = 0.0f;

    // Estado de interpolación continua por deltaTime en cada frame de renderizado
    private static long lastFrameNano = 0L;
    private static float smoothCoverState = 0.0f;

    private static boolean triggeredSkullHud = false;
    private static boolean triggeredSkyStartSound = false;
    private static boolean triggeredCrackSound = false;
    private static boolean triggeredRiftOpenSound = false;
    private static boolean triggeredCloseSound = false;

    private static long currentCabezazoStartMs = -1L;
    private static boolean currentCabezazoImpactFired = false;
    private static long nextAutoCabezazoMs = -1L;
    private static long lastAmbientPulseMs = 0L;
    private static long nextStormLightningMs = 0L;
    private static int cabezazoCounter = 0;

    private static final Random LIGHTNING_RND = new Random(739182645L);
    private static final List<CabezazoBurst> ACTIVE_BURSTS = new ArrayList<>();
    private static final List<StormLightningFlash> ACTIVE_LIGHTNING = new ArrayList<>();

    private OguhMomentClientManager() {}

    public static void manejarAccion(String accion) {
        if (accion == null) {
            accion = "iniciar";
        }
        switch (accion.toLowerCase()) {
            case "mantener" -> iniciarSecuencia(true);
            case "cabezazo" -> forzarCabezazoManual();
            case "cerrar" -> solicitarCierreSuave();
            case "reset" -> reset();
            default -> iniciarSecuencia(false);
        }
    }

    public static void iniciarSecuencia(boolean mantenerIndefinido) {
        Minecraft mc = Minecraft.getInstance();
        reset();

        long now = System.currentTimeMillis();
        active = true;
        sequenceStartMs = now;
        lastFrameNano = System.nanoTime();
        smoothCoverState = 0.0f;
        closeTriggerMs = mantenerIndefinido ? -1L : (sequenceStartMs + DEFAULT_CLOSE_START_MS);
        fixedRiftYawDeg = (mc != null && mc.player != null) ? mc.player.getYRot() : 0.0f;
        nextAutoCabezazoMs = sequenceStartMs + PHASE_RIFT_OPEN_MS + CABEZAZO_FIRST_DELAY_MS;
        nextStormLightningMs = sequenceStartMs + PHASE_SKY_START_MS + 1400L;

        RuletaHudOverlay.iniciarGiroDesvanecidoOguh(5000L);
    }

    public static void forzarCabezazoManual() {
        if (!active) {
            return;
        }
        long now = System.currentTimeMillis();
        long elapsed = now - sequenceStartMs;
        if (elapsed < PHASE_CRACK_FULL_MS + 400L || isClosing(now)) {
            return;
        }
        dispararCabezazo(now);
        nextAutoCabezazoMs = now + CABEZAZO_INTERVAL_MS;
    }

    public static void solicitarCierreSuave() {
        if (!active) {
            return;
        }
        long now = System.currentTimeMillis();
        long elapsed = now - sequenceStartMs;
        if (elapsed < PHASE_SKY_START_MS) {
            reset();
            return;
        }
        if (closeTriggerMs < 0L || now < closeTriggerMs) {
            closeTriggerMs = now;
        }
    }

    public static void reset() {
        active = false;
        sequenceStartMs = 0L;
        closeTriggerMs = -1L;
        lastFrameNano = 0L;
        smoothCoverState = 0.0f;
        triggeredSkullHud = false;
        triggeredSkyStartSound = false;
        triggeredCrackSound = false;
        triggeredRiftOpenSound = false;
        triggeredCloseSound = false;
        currentCabezazoStartMs = -1L;
        currentCabezazoImpactFired = false;
        nextAutoCabezazoMs = -1L;
        lastAmbientPulseMs = 0L;
        nextStormLightningMs = 0L;
        cabezazoCounter = 0;
        ACTIVE_BURSTS.clear();
        ACTIVE_LIGHTNING.clear();
        RuletaHudOverlay.reset();
        FantasmaMuerteHudOverlay.reset();
        OguhChallengeHudOverlay.reset();
    }

    public static void tick(Minecraft client) {
        if (!active || client == null || client.level == null) {
            return;
        }

        long now = System.currentTimeMillis();
        long elapsed = now - sequenceStartMs;

        Iterator<CabezazoBurst> it = ACTIVE_BURSTS.iterator();
        while (it.hasNext()) {
            if (now - it.next().impactStartMs > 3800L) {
                it.remove();
            }
        }

        Iterator<StormLightningFlash> lit = ACTIVE_LIGHTNING.iterator();
        while (lit.hasNext()) {
            StormLightningFlash f = lit.next();
            if (now - f.startMs >= f.durationMs) {
                lit.remove();
            }
        }

        if (closeTriggerMs > 0L && now >= closeTriggerMs + stainCloseDelayMs() + CLOSE_STAIN_DURATION_MS && smoothCoverState <= 0.004f) {
            active = false;
            ACTIVE_BURSTS.clear();
            ACTIVE_LIGHTNING.clear();
            return;
        }

        if (!triggeredSkullHud && elapsed >= PHASE_SKULL_HUD_START_MS) {
            triggeredSkullHud = true;
            FantasmaMuerteHudOverlay.iniciarModoOguh();
        }

        if (!triggeredSkyStartSound && elapsed >= PHASE_SKY_START_MS) {
            triggeredSkyStartSound = true;
            if (client.player != null) {
                fixedRiftYawDeg = client.player.getYRot();
            }
            if (client.getSoundManager() != null) {
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_ACTIVATE, 0.52f, 0.75f));
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.75f, 0.90f));
            }
        }

        // Generar relámpagos internos irregulares detrás de las nubes de tormenta del espiral
        float targetCover = computeTargetBlanketCover(now);
        if (elapsed >= PHASE_SKY_START_MS + 900L && targetCover > 0.22f && now >= nextStormLightningMs) {
            int clusterCount = LIGHTNING_RND.nextFloat() < 0.38f ? 2 : 1;
            for (int c = 0; c < clusterCount; c++) {
                long delay = c * (90L + LIGHTNING_RND.nextInt(140));
                long dur = 480L + LIGHTNING_RND.nextInt(460);
                float angle = LIGHTNING_RND.nextFloat() * ((float) Math.PI * 2.0f);
                float maxAllowedPhi = Math.max(0.22f, targetCover * 1.38f);
                float phi = 0.16f + LIGHTNING_RND.nextFloat() * Math.min(1.22f, maxAllowedPhi);
                float angSpread = 0.62f + LIGHTNING_RND.nextFloat() * 0.75f;
                float radSpread = 0.28f + LIGHTNING_RND.nextFloat() * 0.34f;
                float peak = 0.85f + LIGHTNING_RND.nextFloat() * 0.55f;
                ACTIVE_LIGHTNING.add(new StormLightningFlash(
                        now + delay, dur, angle, phi, angSpread, radSpread, peak, LIGHTNING_RND.nextInt(4)
                ));
            }
            nextStormLightningMs = now + 380L + LIGHTNING_RND.nextInt(780);
        }

        if (!triggeredCrackSound && elapsed >= PHASE_BLANKET_FULL_MS) {
            triggeredCrackSound = true;
            ReviveRitualClientManager.triggerShake(1.25f, 450L);
            if (client.getSoundManager() != null) {
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.78f, 0.85f));
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.TRIDENT_THUNDER.value(), 0.62f, 0.65f));
            }
        }

        if (!triggeredRiftOpenSound && elapsed >= PHASE_CRACK_FULL_MS) {
            triggeredRiftOpenSound = true;
            ReviveRitualClientManager.triggerShake(2.15f, 750L);
            if (client.getSoundManager() != null) {
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_ROAR, 0.58f, 0.88f));
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WITHER_SPAWN, 0.52f, 0.55f));
            }
        }

        if (elapsed >= PHASE_SKY_START_MS && !isClosing(now) && now - lastAmbientPulseMs >= 2800L) {
            lastAmbientPulseMs = now;
            if (client.getSoundManager() != null) {
                float vol = 0.48f * targetCover;
                if (vol > 0.08f) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.68f, vol));
                }
            }
        }

        if (elapsed >= PHASE_RIFT_OPEN_MS && !isClosing(now) && nextAutoCabezazoMs > 0L && now >= nextAutoCabezazoMs) {
            if (closeTriggerMs < 0L || now + 1400L < closeTriggerMs) {
                dispararCabezazo(now);
            }
            nextAutoCabezazoMs = now + CABEZAZO_INTERVAL_MS;
        }

        if (currentCabezazoStartMs > 0L && !currentCabezazoImpactFired) {
            long cElapsed = now - currentCabezazoStartMs;
            if (cElapsed >= CABEZAZO_LUNGE_PEAK_MS) {
                currentCabezazoImpactFired = true;
                cabezazoCounter++;
                ACTIVE_BURSTS.add(new CabezazoBurst(now, 918273L * cabezazoCounter + currentCabezazoStartMs));
                // Al dar el cabezazo también estallan relámpagos internos en múltiples brazos del espiral
                for (int k = 0; k < 3; k++) {
                    float a = (float) (k * Math.PI * 2.0 / 3.0) + LIGHTNING_RND.nextFloat() * 0.8f;
                    ACTIVE_LIGHTNING.add(new StormLightningFlash(
                            now + k * 55L, 620L, a, 0.35f + k * 0.28f, 1.35f, 0.52f, 1.35f, k
                    ));
                }
                ReviveRitualClientManager.triggerShake(2.4f, 450L);
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_SONIC_BOOM, 0.66f, 0.88f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.60f, 0.72f));
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WITHER_HURT, 0.54f, 0.75f));
                }
            }
        }

        if (!triggeredCloseSound && isClosing(now)) {
            triggeredCloseSound = true;
            if (client.getSoundManager() != null) {
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.55f, 0.75f));
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_DEACTIVATE, 0.65f, 0.85f));
            }
        }
    }

    private static void dispararCabezazo(long now) {
        currentCabezazoStartMs = now;
        currentCabezazoImpactFired = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getSoundManager() != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_SONIC_CHARGE, 1.35f, 0.75f));
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean shouldMuteAmbientSounds() {
        if (!active) {
            return false;
        }
        long now = System.currentTimeMillis();
        long elapsed = now - sequenceStartMs;
        if (elapsed < 2200L) {
            return false;
        }
        if (isClosing(now)) {
            return computeTargetBlanketCover(now) > 0.20f;
        }
        return true;
    }

    public static boolean isClosing(long now) {
        return closeTriggerMs > 0L && now >= closeTriggerMs;
    }

    private static long stainCloseDelayMs() {
        if (closeTriggerMs <= 0L) return CLOSE_CRACK_MS;
        long elapsedAtClose = closeTriggerMs - sequenceStartMs;
        if (elapsedAtClose < PHASE_BLANKET_FULL_MS + 100L) {
            return 0L;
        }
        return CLOSE_CRACK_MS;
    }

    /** Multiplicador de fade-out gradual (~2.55s) al cerrarse la mancha del espiral. */
    public static float getClosingStainFade(long now) {
        if (!active || !isClosing(now)) {
            return 1.0f;
        }
        long closeDt = now - closeTriggerMs;
        long delay = stainCloseDelayMs();
        if (closeDt <= delay) {
            return 1.0f;
        }
        float retractT = Mth.clamp((float) (closeDt - delay) / (float) CLOSE_STAIN_DURATION_MS, 0.0f, 1.0f);
        float fadeT = Mth.clamp((retractT - 0.10f) / 0.90f, 0.0f, 1.0f); // fade muy progresivo (~5.4s)
        return 1.0f - smoothstep(fadeT);
    }

    /** Progreso objetivo analítico con curva smootherstep C2 continua (0..1) y cierre de ~2.55s. */
    public static float computeTargetBlanketCover(long now) {
        if (!active) return 0.0f;
        long elapsed = now - sequenceStartMs;
        if (elapsed < PHASE_SKY_START_MS) return 0.0f;

        float expandT = Mth.clamp(
                (float) (elapsed - PHASE_SKY_START_MS) / (float) (PHASE_BLANKET_FULL_MS - PHASE_SKY_START_MS),
                0.0f,
                1.0f
        );
        // Inicio muy lento (punto oscuro que se extiende despacio) y luego expansion fluida hasta 8.5s
        float cover = smootherstep((float) Math.pow(expandT, 1.5));

        if (isClosing(now)) {
            long closeDt = now - closeTriggerMs;
            long delay = stainCloseDelayMs();
            if (closeDt > delay) {
                float retractT = Mth.clamp(
                        (float) (closeDt - delay) / (float) CLOSE_STAIN_DURATION_MS,
                        0.0f,
                        1.0f
                );
                cover *= (1.0f - smootherstep(retractT));
            }
        }
        return Mth.clamp(cover, 0.0f, 1.0f);
    }

    /**
     * Avanza y devuelve la cobertura suavizada por deltaTime en tiempo real de renderizado,
     * eliminando cualquier salto discreto entre cuadros.
     */
    public static float updateAndGetSmoothBlanketCover(long now) {
        if (!active) {
            smoothCoverState = 0.0f;
            return 0.0f;
        }
        long nano = System.nanoTime();
        float dtSec = (lastFrameNano == 0L) ? (1.0f / 60.0f) : Mth.clamp((nano - lastFrameNano) * 1.0E-9f, 0.0005f, 0.10f);
        lastFrameNano = nano;

        float target = computeTargetBlanketCover(now);
        float response = 1.0f - (float) Math.exp(-dtSec * 11.5);
        smoothCoverState = Mth.lerp(response, smoothCoverState, target);
        if (target <= 0.0001f && smoothCoverState < 0.0015f) {
            smoothCoverState = 0.0f;
        } else if (target >= 0.9999f && smoothCoverState > 0.9985f) {
            smoothCoverState = 1.0f;
        }
        return smoothCoverState;
    }

    public static float getBlanketCoverProgress(long now) {
        return smoothCoverState > 0.0f ? smoothCoverState : computeTargetBlanketCover(now);
    }

    public static List<StormLightningFlash> getActiveLightningFlashes() {
        return ACTIVE_LIGHTNING;
    }

    public static float getCrackLengthProgress(long now) {
        if (!active) return 0.0f;
        long elapsed = now - sequenceStartMs;
        if (elapsed < PHASE_BLANKET_FULL_MS) return 0.0f;
        float p = Mth.clamp((float) (elapsed - PHASE_BLANKET_FULL_MS) / (float) CRACK_PROPAGATE_MS, 0.0f, 1.0f);
        // Avance irregular: rafagas de propagacion mezcladas con progreso continuo
        float k = p * 16.0f;
        float fl = (float) Math.floor(k);
        float stepped = (fl + smoothstep(k - fl)) / 16.0f;
        float open = Mth.clamp(0.45f * p + 0.55f * stepped, 0.0f, 1.0f);
        if (isClosing(now)) {
            long closeDt = now - closeTriggerMs;
            float ct = Mth.clamp((float) (closeDt - CLOSE_RIFT_MS) / (float) (CLOSE_CRACK_MS - CLOSE_RIFT_MS), 0.0f, 1.0f);
            open *= (1.0f - smoothstep(ct));
        }
        return Mth.clamp(open, 0.0f, 1.0f);
    }

    public static float getRiftOpenProgress(long now) {
        if (!active) return 0.0f;
        long elapsed = now - sequenceStartMs;
        if (elapsed < PHASE_CRACK_FULL_MS) return 0.0f;
        float p = Mth.clamp((float) (elapsed - PHASE_CRACK_FULL_MS) / (float) (PHASE_RIFT_OPEN_MS - PHASE_CRACK_FULL_MS), 0.0f, 1.0f);
        // Tiron rapido con ligero rebote (ease-out-back)
        float q = p - 1.0f;
        float open = p >= 1.0f ? 1.0f : 1.0f + 1.9f * q * q * q + 0.9f * q * q;
        if (isClosing(now)) {
            long closeDt = now - closeTriggerMs;
            float ct = Mth.clamp((float) closeDt / (float) CLOSE_RIFT_MS, 0.0f, 1.0f);
            open *= (1.0f - smoothstep(ct));
        }
        float impactStrain = getLatestCabezazoFlash(now) * 0.11f * open;
        return Mth.clamp(open + impactStrain, 0.0f, 1.14f);
    }

    /** Tension previa: la fisura completa (aun cerrada) vibra y brilla durante los ultimos ~0.4s antes del desgarro. */
    public static float getRiftTension(long now) {
        if (!active || isClosing(now)) return 0.0f;
        long elapsed = now - sequenceStartMs;
        long start = PHASE_CRACK_FULL_MS - CRACK_TENSION_MS;
        if (elapsed < start || elapsed >= PHASE_CRACK_FULL_MS + 120L) return 0.0f;
        if (elapsed >= PHASE_CRACK_FULL_MS) {
            return 1.0f - (float) (elapsed - PHASE_CRACK_FULL_MS) / 120.0f;
        }
        float u = (float) (elapsed - start) / (float) CRACK_TENSION_MS;
        return 0.25f + 0.75f * u;
    }

    public static float getCabezazoLungeOffset(long now) {
        if (currentCabezazoStartMs < 0L) return 0.0f;
        long dt = now - currentCabezazoStartMs;
        if (dt < 0L || dt >= CABEZAZO_SNAPBACK_END_MS) {
            return 0.0f;
        }
        if (dt < CABEZAZO_WINDUP_MS) {
            float u = (float) dt / (float) CABEZAZO_WINDUP_MS;
            return -0.24f * Mth.sin(u * Mth.PI);
        }
        if (dt < CABEZAZO_LUNGE_PEAK_MS) {
            float u = (float) (dt - CABEZAZO_WINDUP_MS) / (float) (CABEZAZO_LUNGE_PEAK_MS - CABEZAZO_WINDUP_MS);
            return easeOutCubic(u);
        }
        float u = (float) (dt - CABEZAZO_LUNGE_PEAK_MS) / (float) (CABEZAZO_SNAPBACK_END_MS - CABEZAZO_LUNGE_PEAK_MS);
        return 1.0f - easeOutCubic(u);
    }

    public static float getLatestCabezazoFlash(long now) {
        float best = 0.0f;
        for (CabezazoBurst b : ACTIVE_BURSTS) {
            long dt = now - b.impactStartMs;
            if (dt >= 0L && dt < 650L) {
                float f = 1.0f - (float) dt / 650.0f;
                best = Math.max(best, f * f);
            }
        }
        return best;
    }

    public static List<CabezazoBurst> getActiveBursts() {
        return ACTIVE_BURSTS;
    }

    public static float getFixedRiftYawDeg() {
        return fixedRiftYawDeg;
    }

    public static long getSequenceElapsedMs(long now) {
        return active ? Math.max(0L, now - sequenceStartMs) : 0L;
    }

    private static float smoothstep(float t) {
        float c = Mth.clamp(t, 0.0f, 1.0f);
        return c * c * (3.0f - 2.0f * c);
    }

    private static float smootherstep(float t) {
        float c = Mth.clamp(t, 0.0f, 1.0f);
        return c * c * c * (c * (c * 6.0f - 15.0f) + 10.0f);
    }

    private static float easeOutCubic(float t) {
        float u = 1.0f - Mth.clamp(t, 0.0f, 1.0f);
        return 1.0f - u * u * u;
    }
}
