package com.luishugomod01.client.vidas;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public final class ConejismoClientState {

    private static final int JOLT_DURATION = 8;
    private static final float JOLT_PEAK_DEGREES = 7.0F;

    private static int remainingTicks = 0;
    private static int joltTicks = 0;
    private static int joltSign = 1;
    private static float prevRollDegrees = 0.0F;
    private static float currentRollDegrees = 0.0F;
    private static float prevFadeProgress = 0.0F;
    private static float fadeProgress = 0.0F;
    private static int pulseTicks = 0;

    private ConejismoClientState() {
    }

    public static void apply(int durationTicks) {
        int clamped = Math.max(0, durationTicks);
        if (clamped <= 0) {
            reset();
            return;
        }
        remainingTicks = Math.max(remainingTicks, clamped);
        joltTicks = JOLT_DURATION;
        joltSign = -joltSign;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null) {
            mc.player.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.55F, 1.45F);
        }
    }

    public static void tick(Minecraft client) {
        prevRollDegrees = currentRollDegrees;
        prevFadeProgress = fadeProgress;

        if (client == null || client.player == null || !client.player.isAlive() || client.player.isSpectator()) {
            remainingTicks = 0;
            joltTicks = 0;
            currentRollDegrees = 0.0F;
            prevRollDegrees = 0.0F;
            fadeProgress = 0.0F;
            prevFadeProgress = 0.0F;
            return;
        }

        if (client.isPaused()) {
            return;
        }

        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks == 0) {
                client.player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.45F, 1.25F);
            }
            fadeProgress = Math.min(1.0F, fadeProgress + 0.14F);
            pulseTicks++;
        } else {
            fadeProgress = Math.max(0.0F, fadeProgress - 0.10F);
        }

        if (joltTicks > 0) {
            int elapsed = JOLT_DURATION - joltTicks + 1;
            float envelope;
            if (elapsed <= 2) {
                envelope = elapsed / 2.0F;
            } else {
                float decay = (float) (JOLT_DURATION - elapsed) / (JOLT_DURATION - 2.0F);
                envelope = Mth.clamp(decay * decay, 0.0F, 1.0F);
            }
            currentRollDegrees = joltSign * JOLT_PEAK_DEGREES * envelope;
            joltTicks--;
        } else {
            currentRollDegrees = 0.0F;
        }
    }

    public static void reset() {
        remainingTicks = 0;
        joltTicks = 0;
        joltSign = 1;
        prevRollDegrees = 0.0F;
        currentRollDegrees = 0.0F;
        prevFadeProgress = 0.0F;
        fadeProgress = 0.0F;
        pulseTicks = 0;
    }

    public static boolean isInverted() {
        return remainingTicks > 0;
    }

    public static boolean hasActiveRoll() {
        return joltTicks > 0 || Math.abs(prevRollDegrees) > 0.001F || Math.abs(currentRollDegrees) > 0.001F;
    }

    public static float getInterpolatedRollDegrees(float partialTick) {
        return Mth.lerp(partialTick, prevRollDegrees, currentRollDegrees);
    }

    public static float getVignetteAlpha(float partialTick) {
        float fade = Mth.lerp(partialTick, prevFadeProgress, fadeProgress);
        if (fade <= 0.001F) {
            return 0.0F;
        }
        float breath = 0.78F + 0.22F * Mth.sin((pulseTicks + partialTick) * 0.10F);
        return Mth.clamp(fade * breath, 0.0F, 1.0F);
    }
}
