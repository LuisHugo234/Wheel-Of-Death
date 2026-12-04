package com.luishugomod01.client.vidas;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.SpectatorSwitchPayload;
import com.luishugomod01.network.SpectatorSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class ControlledSpectatorClientManager {

    private static volatile boolean active = false;
    private static volatile int mode = 0;
    private static volatile UUID targetUuid = SpectatorSyncPayload.EMPTY_UUID;
    private static volatile String targetName = "";
    private static volatile int aliveCount = 0;
    private static volatile double anchorX = 0.0;
    private static volatile double anchorY = 64.0;
    private static volatile double anchorZ = 0.0;
    private static volatile String dimensionId = "";

    private static Vec3 smoothPivot = null;
    private static long lastSwitchRequestMs = 0L;

    private ControlledSpectatorClientManager() {
    }

    public static void onSync(SpectatorSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        boolean targetChanged = !active
                || !payload.targetUuid().equals(targetUuid);
        active = true;
        mode = payload.mode();
        targetUuid = payload.targetUuid();
        targetName = payload.targetName() != null ? payload.targetName() : "";
        aliveCount = payload.aliveCount();
        anchorX = payload.anchorX();
        anchorY = payload.anchorY();
        anchorZ = payload.anchorZ();
        dimensionId = payload.dimensionId() != null ? payload.dimensionId() : "";
        if (targetChanged) {
            smoothPivot = null;
        }
    }

    public static void reset() {
        active = false;
        mode = 0;
        targetUuid = SpectatorSyncPayload.EMPTY_UUID;
        targetName = "";
        aliveCount = 0;
        anchorX = 0.0;
        anchorY = 64.0;
        anchorZ = 0.0;
        dimensionId = "";
        smoothPivot = null;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean hasLiveTarget() {
        return aliveCount > 0 && targetUuid != null && !targetUuid.equals(SpectatorSyncPayload.EMPTY_UUID);
    }

    public static boolean isControlledCameraActive() {
        return active && (mode == 2 || mode == 3) && hasLiveTarget();
    }

    public static int getMode() {
        return mode;
    }

    public static String getTargetName() {
        return targetName;
    }

    public static int getAliveCount() {
        return aliveCount;
    }

    public static void requestSwitchTarget(int delta) {
        if (!isControlledCameraActive() || aliveCount <= 1) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSwitchRequestMs < 120L) {
            return;
        }
        lastSwitchRequestMs = now;
        ClientPlayNetworking.send(new SpectatorSwitchPayload(delta));
    }

    public static boolean shouldHideSpectatorAvatar(Avatar avatar) {
        if (!isControlledCameraActive() || avatar == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return (mc != null && avatar == mc.player) || avatar.isSpectator();
    }

    public static ReviveRitualClientManager.CameraPose computeSpectatorCamera(LocalPlayer player, float partialTick) {
        if (!isControlledCameraActive() || player == null) {
            return null;
        }

        Vec3 rawPivot = null;
        if (targetUuid != null && !targetUuid.equals(SpectatorSyncPayload.EMPTY_UUID)) {
            Player target = player.level().getPlayerByUUID(targetUuid);
            if (target != null && target != player && target.isAlive() && !target.isSpectator()) {
                rawPivot = target.getPosition(partialTick).add(0.0, target.getEyeHeight() * 0.92, 0.0);
            }
        }
        if (rawPivot == null) {
            return null;
        }

        if (smoothPivot == null || smoothPivot.distanceToSqr(rawPivot) >= 144.0) {
            smoothPivot = rawPivot;
        } else {
            smoothPivot = smoothPivot.lerp(rawPivot, 0.35);
        }

        float yaw = player.getViewYRot(partialTick);
        float pitch = Mth.clamp(player.getViewXRot(partialTick), -75.0f, 75.0f);

        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        double cosPitch = Math.cos(pitchRad);
        Vec3 forward = new Vec3(
                -Math.sin(yawRad) * cosPitch,
                -Math.sin(pitchRad),
                Math.cos(yawRad) * cosPitch
        );

        double desiredDist = 4.2;
        Vec3 desiredPos = smoothPivot.subtract(forward.scale(desiredDist));

        BlockHitResult hit = player.level().clip(new ClipContext(
                smoothPivot,
                desiredPos,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                player
        ));

        Vec3 finalPos = desiredPos;
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 hitPos = hit.getLocation();
            double dist = smoothPivot.distanceTo(hitPos);
            double safeDist = Math.max(0.45, dist - 0.25);
            finalPos = smoothPivot.subtract(forward.scale(safeDist));
        }

        return new ReviveRitualClientManager.CameraPose(finalPos, yaw, pitch, 0.0f);
    }
}
