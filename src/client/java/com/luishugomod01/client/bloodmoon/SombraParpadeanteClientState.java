package com.luishugomod01.client.bloodmoon;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.phys.Vec3;

public final class SombraParpadeanteClientState {

    private static volatile int targetEndermanId = -1;
    private static volatile boolean silencioSepulcral = false;
    private static volatile float pullIntensity = 0.0F;
    private static float pulsePhase = 0.0F;
    private static long lastFrameNs = 0L;

    private SombraParpadeanteClientState() {
    }

    public static void updateFromPayload(int entityId, boolean silencio) {
        targetEndermanId = entityId;
        silencioSepulcral = silencio;
        if (entityId == -1) {
            lastFrameNs = 0L;
        }
    }

    public static boolean isSilencioSepulcralActive() {
        return silencioSepulcral;
    }

    public static float getPullIntensity() {
        return pullIntensity;
    }

    public static float getPulsePhase() {
        return pulsePhase;
    }

    public static float getMicroShakePitch() {
        return pullIntensity > 0.55F ? Mth.sin(pulsePhase * 7.3F) * 0.22F * pullIntensity * pullIntensity : 0.0F;
    }

    public static float getMicroShakeRoll() {
        return pullIntensity > 0.55F ? Mth.cos(pulsePhase * 6.1F) * 0.24F * pullIntensity * pullIntensity : 0.0F;
    }

    public static void reset() {
        targetEndermanId = -1;
        silencioSepulcral = false;
        pullIntensity = 0.0F;
        pulsePhase = 0.0F;
        lastFrameNs = 0L;
    }

    public static void tick(Minecraft client) {
        if (client == null || client.player == null || !client.player.isAlive()
                || client.player.isSpectator() || client.player.isCreative()) {
            reset();
        }
    }

    public static void applyFramePull(Minecraft mc, float partialTick) {
        if (mc == null || mc.player == null || mc.level == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.isCreative()) {
            reset();
            return;
        }
        if (mc.isPaused()) {
            lastFrameNs = 0L;
            return;
        }

        long nowNs = System.nanoTime();
        float dt = lastFrameNs == 0L ? 0.0F : Math.clamp((nowNs - lastFrameNs) / 1_000_000_000.0F, 0.0F, 0.05F);
        lastFrameNs = nowNs;
        if (dt <= 0.0F) {
            return;
        }

        Enderman activeTarget = null;
        double distSq = 0.0;
        if (targetEndermanId != -1 && (mc.gui == null || mc.gui.screen() == null)) {
            Entity entity = mc.level.getEntity(targetEndermanId);
            if (entity instanceof Enderman enderman && enderman.isAlive() && !enderman.isCreepy()) {
                double dSq = enderman.distanceToSqr(mc.player);
                if (dSq <= 169.0 && dSq >= 0.01) {
                    activeTarget = enderman;
                    distSq = dSq;
                }
            }
        }

        if (activeTarget == null) {
            pullIntensity = Math.max(0.0F, pullIntensity - dt * 3.0F);
            return;
        }

        Vec3 playerEye = mc.player.getEyePosition(partialTick);
        Vec3 targetEye = activeTarget.getEyePosition(partialTick);
        double dx = targetEye.x - playerEye.x;
        double dy = targetEye.y - playerEye.y;
        double dz = targetEye.z - playerEye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = (float) (-(Mth.atan2(dy, horiz) * (180.0 / Math.PI)));
        float deltaYaw = Mth.wrapDegrees(targetYaw - mc.player.getYRot());
        float deltaPitch = targetPitch - mc.player.getXRot();
        double angError = Math.hypot(deltaYaw, deltaPitch);

        double dist = Math.sqrt(distSq);
        float closeness = Mth.clamp((float) ((12.0 - dist) / 8.0), 0.0F, 1.0F);
        float angProximity = Mth.clamp(1.0F - (float) (angError / 90.0), 0.0F, 1.0F);
        float targetIntensity = Mth.clamp(0.30F + 0.35F * closeness + 0.35F * angProximity, 0.30F, 1.0F);
        pullIntensity += (targetIntensity - pullIntensity) * Math.min(1.0F, dt * 6.0F);
        pulsePhase += dt * (4.0F + 4.0F * pullIntensity);

        if (angError <= 2.5) {
            return;
        }

        float degPerSec = Mth.lerp(closeness, 28.0F, 55.0F);
        float maxStep = degPerSec * dt;
        float scale = (float) Math.min(1.0, maxStep / angError);
        float stepYaw = deltaYaw * scale;
        float stepPitch = deltaPitch * scale;

        float newYaw = mc.player.getYRot() + stepYaw;
        float newPitch = Mth.clamp(mc.player.getXRot() + stepPitch, -90.0F, 90.0F);
        mc.player.setYRot(newYaw);
        mc.player.setXRot(newPitch);
        mc.player.yRotO += stepYaw;
        mc.player.xRotO = Mth.clamp(mc.player.xRotO + stepPitch, -90.0F, 90.0F);
        mc.player.yHeadRot = newYaw;
    }
}
