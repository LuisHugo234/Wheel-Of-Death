package com.luishugomod01.client.lugo;

import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class ChoqueEsferasWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final long ORIGIN_MS = System.currentTimeMillis();
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static final int LAT_RINGS = 10;
    private static final int LON_SEGS = 14;
    private static final int CORE_LAT = 6;
    private static final int CORE_LON = 10;
    private static final float SPHERE_RADIUS = 1.06F;
    private static final float CORE_RADIUS = 0.50F;

    private static final float[][][] UNIT_SPHERE = buildUnitSphere(LAT_RINGS, LON_SEGS);
    private static final float[][][] CORE_SPHERE = buildUnitSphere(CORE_LAT, CORE_LON);
    private static final Matrix4f ROLL_MATRIX = new Matrix4f();

    private ChoqueEsferasWorldRenderer() {
    }

    private static float[][][] buildUnitSphere(int latRings, int lonSegs) {
        float[][][] grid = new float[latRings + 1][lonSegs + 1][3];
        for (int i = 0; i <= latRings; i++) {
            double theta = (Math.PI * i) / latRings;
            float sinT = (float) Math.sin(theta);
            float cosT = (float) Math.cos(theta);
            for (int j = 0; j <= lonSegs; j++) {
                double phi = (Math.PI * 2.0D * j) / lonSegs;
                grid[i][j][0] = sinT * (float) Math.cos(phi);
                grid[i][j][1] = cosT;
                grid[i][j][2] = sinT * (float) Math.sin(phi);
            }
        }
        return grid;
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!ChoqueEsferasClientManager.isActive()) {
            return;
        }
        ChoqueEsferasSyncPayload p = ChoqueEsferasClientManager.getPayload();
        if (p == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        if (!mc.level.dimension().identifier().toString().equals(p.dimensionId())) {
            return;
        }

        ChoqueEsferasClientManager.updateAimDirection(mc);

        Vec3 camPos = cameraState.pos;
        long nowAbs = System.currentTimeMillis();
        long nowRel = nowAbs - ORIGIN_MS;
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float[] squash = new float[2];
        float aimX = ChoqueEsferasClientManager.getAimDirX();
        float aimZ = ChoqueEsferasClientManager.getAimDirZ();
        float turboCharge = ChoqueEsferasClientManager.getTurboChargeProgress();
        long readyFlashMs = ChoqueEsferasClientManager.getTurboReadyFlashMs();
        boolean mostrarIndicadoresLocal = p.fase() == ChoqueEsferasSyncPayload.FASE_PREPARACION
                || p.fase() == ChoqueEsferasSyncPayload.FASE_JUGANDO;

        for (AbstractClientPlayer cp : mc.level.players()) {
            ChoqueEsferasClientManager.PlayerVisualState ps = ChoqueEsferasClientManager.getPlayerState(cp.getUUID());
            if (ps == null || ps.eliminado) {
                continue;
            }
            double px = Mth.lerp(partialTick, cp.xo, cp.getX());
            double py = Mth.lerp(partialTick, cp.yo, cp.getY());
            double pz = Mth.lerp(partialTick, cp.zo, cp.getZ());
            ChoqueEsferasClientManager.updatePlayerRoll(ps, px, pz);
            ChoqueEsferasClientManager.computeSquashScale(ps.squashStartMs, nowAbs, squash);

            boolean isLocal = mc.player != null && mc.player.getUUID().equals(cp.getUUID());
            double distCentro = Math.hypot(px - p.centerX(), pz - p.centerZ());
            boolean sobreIsla = distCentro <= p.radioActual() + 0.55D && py >= p.floorY() - 0.35D;

            if (sobreIsla) {
                renderFloorShadow(poseStack, collector, px, pz, py - p.floorY(), p.floorY(), camPos);
            }

            if (isLocal && mostrarIndicadoresLocal) {
                boolean turboListoLocal = turboCharge >= 0.999F;
                if (sobreIsla) {
                    renderLocalFloorMarkers(poseStack, collector, px, pz, p.floorY(), camPos, aimX, aimZ, turboCharge, readyFlashMs, nowRel);
                }
                if (turboListoLocal) {
                    renderLocalTurboReadyAura(poseStack, collector, px, py, pz, camPos, nowRel);
                }
                renderLocalFloatingArrow(poseStack, collector, px, py, pz, camPos, turboListoLocal, nowRel);
            }

            poseStack.pushPose();
            poseStack.translate(px - camPos.x, py + SPHERE_RADIUS - camPos.y, pz - camPos.z);
            renderFullBumperSphere(poseStack, collector, ps.colorRgb, ps.rollRot, squash[0], squash[1], ps.embistiendo, false, 0.0F, isLocal, nowRel);
            poseStack.popPose();
        }

        for (ChoqueEsferasClientManager.BotVisualState bs : ChoqueEsferasClientManager.getBots()) {
            ChoqueEsferasClientManager.updateBotInterpolationAndRoll(bs, nowAbs);
            ChoqueEsferasClientManager.computeSquashScale(bs.squashStartMs, nowAbs, squash);
            double distCentro = Math.hypot(bs.x - p.centerX(), bs.z - p.centerZ());
            if (distCentro <= p.radioActual() + 0.55D && bs.y >= p.floorY() - 0.35D) {
                renderFloorShadow(poseStack, collector, bs.x, bs.z, bs.y - p.floorY(), p.floorY(), camPos);
            }
            poseStack.pushPose();
            poseStack.translate(bs.x - camPos.x, bs.y + SPHERE_RADIUS - camPos.y, bs.z - camPos.z);
            renderFullBumperSphere(poseStack, collector, bs.colorRgb, bs.rollRot, squash[0], squash[1], bs.embistiendo, true, bs.facingYawRad, false, nowRel);
            poseStack.popPose();
        }

        if (p.bordeTemblando()) {
            renderShrinkingBorder(poseStack, collector, p, camPos, nowRel);
        }

        float ringProg = ChoqueEsferasClientManager.getImpactRingProgress();
        if (ringProg >= 0.0F) {
            poseStack.pushPose();
            poseStack.translate(
                    ChoqueEsferasClientManager.getLastRingX() - camPos.x,
                    ChoqueEsferasClientManager.getLastRingY() - camPos.y,
                    ChoqueEsferasClientManager.getLastRingZ() - camPos.z
            );
            float rIn = Mth.lerp(ringProg, 0.18F, 1.85F);
            float rOut = rIn + Mth.lerp(ringProg, 0.36F, 0.14F);
            float alpha = (1.0F - ringProg) * 0.90F;
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawHorizRing(vc, mat, 0.0F, rIn, rOut, 24, 1.0F, 0.92F, 0.38F, alpha);
                drawHorizRing(vc, mat, 0.06F, rIn * 0.72F, rOut * 0.76F, 20, 0.35F, 0.95F, 1.0F, alpha * 0.85F);
            });
            poseStack.popPose();
        }
    }

    private static void renderFloorShadow(
            PoseStack poseStack, SubmitNodeCollector collector,
            double x, double z, double heightAboveFloor, double floorY, Vec3 camPos
    ) {
        float h = (float) Math.max(0.0D, heightAboveFloor);
        float frac = Mth.clamp(h / 2.2F, 0.0F, 1.0F);
        float radius = Mth.lerp(frac, 0.96F, 0.46F);
        float alpha = Mth.lerp(frac, 0.44F, 0.14F);
        poseStack.pushPose();
        poseStack.translate(x - camPos.x, floorY + 0.018D - camPos.y, z - camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            int segs = 18;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (Math.PI * 2.0D * i / segs);
                float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
                float x0 = Mth.cos(a0) * radius;
                float z0 = Mth.sin(a0) * radius;
                float x1 = Mth.cos(a1) * radius;
                float z1 = Mth.sin(a1) * radius;
                drawQuad(vc, pose,
                        0.0F, 0.0F, 0.0F,
                        x1, 0.0F, z1,
                        x0, 0.0F, z0,
                        0.0F, 0.0F, 0.0F,
                        0.0F, 1.0F, 0.0F,
                        0.02F, 0.03F, 0.06F, alpha);
            }
        });
        poseStack.popPose();
    }

    private static void renderLocalFloorMarkers(
            PoseStack poseStack, SubmitNodeCollector collector,
            double px, double pz, double floorY, Vec3 camPos,
            float aimX, float aimZ, float turboCharge, long readyFlashMs, long nowRel
    ) {
        boolean turboListo = turboCharge >= 0.999F;
        float pulse = 0.84F + 0.16F * Mth.sin(nowRel * 0.011F);
        float perpX = -aimZ;
        float perpZ = aimX;

        poseStack.pushPose();
        poseStack.translate(px - camPos.x, floorY + 0.036D - camPos.y, pz - camPos.z);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            int segs = 36;
            drawSolidRing(vc, pose, 0.0F, 1.22F, 1.76F, segs, 0.03F, 0.04F, 0.07F, 0.82F);

            if (turboListo) {
                drawSolidRing(vc, pose, 0.004F, 1.28F, 1.70F, segs, 0.0F, 1.0F, 1.0F, 0.96F);
                drawSolidRing(vc, pose, 0.008F, 1.44F, 1.54F, segs, 1.0F, 1.0F, 1.0F, 0.65F + 0.35F * pulse);
            } else if (turboCharge > 0.005F) {
                float startRad = (float) (-Math.PI * 0.5D);
                float totalRad = (float) (Math.PI * 2.0D) * turboCharge;
                int arcSegs = Math.max(1, Math.min(36, (int) Math.ceil(36.0F * turboCharge)));
                float rIn = 1.28F;
                float rOut = 1.70F;
                for (int i = 0; i < arcSegs; i++) {
                    float f0 = (float) i / (float) arcSegs;
                    float f1 = (float) (i + 1) / (float) arcSegs;
                    float a0 = startRad + totalRad * f0;
                    float a1 = startRad + totalRad * f1;
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                    drawQuad(vc, pose,
                            c0 * rIn, 0.004F, s0 * rIn,
                            c1 * rIn, 0.004F, s1 * rIn,
                            c1 * rOut, 0.004F, s1 * rOut,
                            c0 * rOut, 0.004F, s0 * rOut,
                            0.0F, 1.0F, 0.0F,
                            1.0F, 0.62F, 0.17F, 0.88F);
                }
            }

            if (turboListo) {
                float y = 0.006F;
                float baseDist = 1.76F;
                float tipDist = 2.70F;
                float halfW = 0.56F;
                float notch = baseDist + 0.24F;
                drawFloorChevron(vc, pose, y, aimX, aimZ, perpX, perpZ, baseDist - 0.08F, tipDist + 0.12F, halfW + 0.10F, notch - 0.04F, 0.03F, 0.04F, 0.07F, 0.88F);
                drawFloorChevron(vc, pose, y + 0.004F, aimX, aimZ, perpX, perpZ, baseDist, tipDist, halfW, notch, 0.0F, 1.0F, 1.0F, 0.96F);
                drawFloorChevron(vc, pose, y + 0.008F, aimX, aimZ, perpX, perpZ, baseDist + 0.18F, tipDist - 0.22F, halfW * 0.46F, notch + 0.14F, 1.0F, 1.0F, 1.0F, 0.82F + 0.16F * pulse);
            } else {
                float y = 0.006F;
                float baseDist = 1.62F;
                float tipDist = 2.38F;
                float halfW = 0.46F;
                float notch = baseDist + 0.20F;
                drawFloorChevron(vc, pose, y, aimX, aimZ, perpX, perpZ, baseDist, tipDist, halfW, notch, 0.55F, 0.60F, 0.66F, 0.35F);
            }
        });

        if (turboListo && readyFlashMs >= 0L) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
                float t = Mth.clamp((float) readyFlashMs / 420.0F, 0.0F, 1.0F);
                float waveIn = Mth.lerp(t, 1.35F, 2.67F);
                float waveOut = waveIn + 0.28F;
                float waveA = (1.0F - t) * 0.92F;
                drawSolidRing(vc, pose, 0.016F, waveIn, waveOut, 36, 0.0F, 1.0F, 1.0F, waveA);
            });
        }
        poseStack.popPose();
    }

    private static void renderLocalTurboReadyAura(
            PoseStack poseStack, SubmitNodeCollector collector,
            double px, double py, double pz, Vec3 camPos, long nowRel
    ) {
        float spin = (nowRel % 2600L) / 2600.0F * 360.0F;
        poseStack.pushPose();
        poseStack.translate(px - camPos.x, py + SPHERE_RADIUS - camPos.y, pz - camPos.z);
        poseStack.rotateDegrees(Axis.YP, spin);
        poseStack.rotateDegrees(Axis.ZP, 18.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawHorizRing(vc, mat, 0.0F, 1.18F, 1.28F, 32, 0.0F, 1.0F, 1.0F, 0.85F);
            drawHorizRing(vc, mat, 0.02F, 1.20F, 1.26F, 32, 1.0F, 1.0F, 1.0F, 0.45F);
        });
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, 1.15F, -0.08F, -0.08F, 1.31F, 0.08F, 0.08F, 0.85F, 1.0F, 1.0F, 0.96F);
            drawSolidBox(vc, pose, -1.31F, -0.08F, -0.08F, -1.15F, 0.08F, 0.08F, 0.85F, 1.0F, 1.0F, 0.96F);
        });
        poseStack.popPose();
    }

    private static void renderLocalFloatingArrow(
            PoseStack poseStack, SubmitNodeCollector collector,
            double px, double py, double pz, Vec3 camPos, boolean turboListo, long nowRel
    ) {
        float bob = 0.14F * Mth.sin(nowRel * 0.007F);
        float spin = (nowRel % 4000L) / 4000.0F * 360.0F;
        poseStack.pushPose();
        poseStack.translate(px - camPos.x, py + 2.60D + bob - camPos.y, pz - camPos.z);
        poseStack.rotateDegrees(Axis.YP, spin);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float w = 0.28F;
            float h = 0.60F;
            float fR = turboListo ? 0.0F : 1.0F;
            float fG = turboListo ? 1.0F : 0.86F;
            float fB = turboListo ? 1.0F : 0.18F;
            drawQuad(vc, pose, -w, h, w, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, w, h, w, 0.0F, -0.4F, 0.9F, fR, fG, fB, 0.98F);
            drawQuad(vc, pose, w, h, -w, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -w, h, -w, 0.0F, -0.4F, -0.9F, fR * 0.94F, fG * 0.94F, fB * 0.94F, 0.98F);
            drawQuad(vc, pose, w, h, w, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, w, h, -w, 0.9F, -0.4F, 0.0F, fR * 0.96F, fG * 0.96F, fB * 0.96F, 0.98F);
            drawQuad(vc, pose, -w, h, -w, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -w, h, w, -0.9F, -0.4F, 0.0F, fR * 0.90F, fG * 0.90F, fB * 0.90F, 0.98F);
            drawQuad(vc, pose, -w, h, w, w, h, w, w, h, -w, -w, h, -w, 0.0F, 1.0F, 0.0F, 1.0F, 0.88F, 0.20F, 0.98F);
        });
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            if (turboListo) {
                drawHorizRing(vc, mat, 0.59F, 0.24F, 0.36F, 16, 1.0F, 0.88F, 0.20F, 0.92F);
                drawHorizRing(vc, mat, 0.04F, 0.0F, 0.22F, 12, 0.0F, 1.0F, 1.0F, 0.95F);
            } else {
                drawHorizRing(vc, mat, 0.04F, 0.0F, 0.16F, 12, 0.25F, 0.96F, 1.0F, 0.85F);
            }
        });
        poseStack.popPose();
    }

    private static void drawSolidRing(
            VertexConsumer vc, PoseStack.Pose pose, float y,
            float rIn, float rOut, int segs,
            float r, float g, float b, float a
    ) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            drawQuad(vc, pose,
                    c0 * rIn, y, s0 * rIn,
                    c1 * rIn, y, s1 * rIn,
                    c1 * rOut, y, s1 * rOut,
                    c0 * rOut, y, s0 * rOut,
                    0.0F, 1.0F, 0.0F, r, g, b, a);
        }
    }

    private static void drawFloorChevron(
            VertexConsumer vc, PoseStack.Pose pose, float y,
            float aimX, float aimZ, float perpX, float perpZ,
            float baseDist, float tipDist, float halfW, float notchDist,
            float r, float g, float b, float a
    ) {
        float nx = aimX * notchDist;
        float nz = aimZ * notchDist;
        float tx = aimX * tipDist;
        float tz = aimZ * tipDist;
        float bx = aimX * baseDist;
        float bz = aimZ * baseDist;
        float wx = perpX * halfW;
        float wz = perpZ * halfW;
        drawQuad(vc, pose,
                nx, y, nz,
                bx + wx, y, bz + wz,
                tx, y, tz,
                nx, y, nz,
                0.0F, 1.0F, 0.0F, r, g, b, a);
        drawQuad(vc, pose,
                nx, y, nz,
                tx, y, tz,
                bx - wx, y, bz - wz,
                nx, y, nz,
                0.0F, 1.0F, 0.0F, r, g, b, a);
    }

    private static void renderFullBumperSphere(
            PoseStack poseStack, SubmitNodeCollector collector,
            int colorRgb, Quaternionf rollRot,
            float scaleXZ, float scaleY,
            boolean embistiendo, boolean isBot, float botYawRad,
            boolean isLocal, long nowRel
    ) {
        float cr = ((colorRgb >> 16) & 0xFF) / 255.0F;
        float cg = ((colorRgb >> 8) & 0xFF) / 255.0F;
        float cb = (colorRgb & 0xFF) / 255.0F;

        if (!isLocal) {
            float lum = cr * 0.299F + cg * 0.587F + cb * 0.114F;
            cr = Mth.lerp(0.32F, cr, lum) * 0.66F;
            cg = Mth.lerp(0.32F, cg, lum) * 0.66F;
            cb = Mth.lerp(0.32F, cb, lum) * 0.66F;
        }
        final float fCr = cr;
        final float fCg = cg;
        final float fCb = cb;
        final float baseAlpha = isLocal ? 0.62F : 0.68F;
        final float bandMix = isLocal ? 0.72F : 0.30F;
        final float bandTarget = isLocal ? 1.0F : 0.82F;
        final float specAlpha = isLocal ? 0.44F : 0.18F;

        poseStack.pushPose();
        poseStack.scale(scaleXZ, scaleY, scaleXZ);

        if (isBot) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, (float) Math.toDegrees(botYawRad));
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
                drawCoreSphere(vc, pose, CORE_RADIUS, 0.12F, 0.14F, 0.19F, 0.95F);
                float eyeR = embistiendo ? 1.0F : 0.88F;
                float eyeG = embistiendo ? 0.28F : 0.92F;
                float eyeB = embistiendo ? 0.12F : 0.94F;
                drawSolidBox(vc, pose, -0.20F, 0.02F, 0.36F, -0.07F, 0.18F, 0.45F, eyeR, eyeG, eyeB, 1.0F);
                drawSolidBox(vc, pose, 0.07F, 0.02F, 0.36F, 0.20F, 0.18F, 0.45F, eyeR, eyeG, eyeB, 1.0F);
                drawSolidBox(vc, pose, -0.15F, 0.05F, 0.45F, -0.10F, 0.11F, 0.47F, 0.08F, 0.10F, 0.14F, 1.0F);
                drawSolidBox(vc, pose, 0.10F, 0.05F, 0.45F, 0.15F, 0.11F, 0.47F, 0.08F, 0.10F, 0.14F, 1.0F);
            });
            poseStack.popPose();
        }

        poseStack.pushPose();
        ROLL_MATRIX.rotation(rollRot);
        poseStack.mulPose(ROLL_MATRIX);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            drawTexturedBandSphere(vc, pose, SPHERE_RADIUS, fCr, fCg, fCb, baseAlpha, bandMix, bandTarget);
        });
        poseStack.popPose();

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            drawSpecularHighlight(vc, pose, SPHERE_RADIUS + 0.015F, specAlpha);
        });

        if (embistiendo) {
            float spin = nowRel * 0.018F;
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, (float) Math.toDegrees(spin));
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawHorizRing(vc, mat, 0.0F, SPHERE_RADIUS + 0.08F, SPHERE_RADIUS + 0.24F, 20, 0.55F, 0.96F, 1.0F, isLocal ? 0.80F : 0.62F);
                drawHorizRing(vc, mat, 0.28F, SPHERE_RADIUS - 0.04F, SPHERE_RADIUS + 0.12F, 18, 1.0F, 1.0F, 1.0F, isLocal ? 0.66F : 0.44F);
                drawHorizRing(vc, mat, -0.28F, SPHERE_RADIUS - 0.04F, SPHERE_RADIUS + 0.12F, 18, 1.0F, 1.0F, 1.0F, isLocal ? 0.66F : 0.44F);
            });
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void drawCoreSphere(
            VertexConsumer vc, PoseStack.Pose pose, float radius,
            float r, float g, float b, float a
    ) {
        for (int i = 0; i < CORE_LAT; i++) {
            for (int j = 0; j < CORE_LON; j++) {
                float[] v00 = CORE_SPHERE[i][j];
                float[] v01 = CORE_SPHERE[i][j + 1];
                float[] v11 = CORE_SPHERE[i + 1][j + 1];
                float[] v10 = CORE_SPHERE[i + 1][j];
                float nx = (v00[0] + v01[0] + v11[0] + v10[0]) * 0.25F;
                float ny = (v00[1] + v01[1] + v11[1] + v10[1]) * 0.25F;
                float nz = (v00[2] + v01[2] + v11[2] + v10[2]) * 0.25F;
                float shade = 0.72F + 0.28F * Mth.clamp(ny * 0.5F + 0.5F, 0.0F, 1.0F);
                drawQuad(vc, pose,
                        v00[0] * radius, v00[1] * radius, v00[2] * radius,
                        v01[0] * radius, v01[1] * radius, v01[2] * radius,
                        v11[0] * radius, v11[1] * radius, v11[2] * radius,
                        v10[0] * radius, v10[1] * radius, v10[2] * radius,
                        nx, ny, nz, r * shade, g * shade, b * shade, a);
            }
        }
    }

    private static void drawTexturedBandSphere(
            VertexConsumer vc, PoseStack.Pose pose, float radius,
            float cr, float cg, float cb, float baseAlpha, float bandMix, float bandTarget
    ) {
        for (int i = 0; i < LAT_RINGS; i++) {
            boolean esEcuatorial = i == 4 || i == 5;
            for (int j = 0; j < LON_SEGS; j++) {
                boolean esMeridiano = j == 0 || j == 7;
                float[] v00 = UNIT_SPHERE[i][j];
                float[] v01 = UNIT_SPHERE[i][j + 1];
                float[] v11 = UNIT_SPHERE[i + 1][j + 1];
                float[] v10 = UNIT_SPHERE[i + 1][j];
                float nx = (v00[0] + v01[0] + v11[0] + v10[0]) * 0.25F;
                float ny = (v00[1] + v01[1] + v11[1] + v10[1]) * 0.25F;
                float nz = (v00[2] + v01[2] + v11[2] + v10[2]) * 0.25F;
                float shade = 0.78F + 0.22F * Mth.clamp(ny * 0.5F + 0.5F, 0.0F, 1.0F);
                float r;
                float g;
                float b;
                float a;
                if (esEcuatorial) {
                    r = Mth.lerp(bandMix, cr, bandTarget);
                    g = Mth.lerp(bandMix, cg, bandTarget);
                    b = Mth.lerp(bandMix, cb, bandTarget);
                    a = Math.min(0.86F, baseAlpha + 0.18F);
                } else if (esMeridiano) {
                    r = Mth.lerp(bandMix * 0.78F, cr, bandTarget);
                    g = Mth.lerp(bandMix * 0.78F, cg, bandTarget);
                    b = Mth.lerp(bandMix * 0.78F, cb, bandTarget);
                    a = Math.min(0.80F, baseAlpha + 0.12F);
                } else {
                    r = cr * shade;
                    g = cg * shade;
                    b = cb * shade;
                    a = baseAlpha;
                }
                drawQuad(vc, pose,
                        v00[0] * radius, v00[1] * radius, v00[2] * radius,
                        v01[0] * radius, v01[1] * radius, v01[2] * radius,
                        v11[0] * radius, v11[1] * radius, v11[2] * radius,
                        v10[0] * radius, v10[1] * radius, v10[2] * radius,
                        nx, ny, nz, r, g, b, a);
            }
        }
    }

    private static void drawSpecularHighlight(VertexConsumer vc, PoseStack.Pose pose, float radius, float alpha) {
        int i = 1;
        for (int j = 2; j <= 5; j++) {
            float[] v00 = UNIT_SPHERE[i][j];
            float[] v01 = UNIT_SPHERE[i][j + 1];
            float[] v11 = UNIT_SPHERE[i + 1][j + 1];
            float[] v10 = UNIT_SPHERE[i + 1][j];
            float nx = (v00[0] + v01[0] + v11[0] + v10[0]) * 0.25F;
            float ny = (v00[1] + v01[1] + v11[1] + v10[1]) * 0.25F;
            float nz = (v00[2] + v01[2] + v11[2] + v10[2]) * 0.25F;
            drawQuad(vc, pose,
                    v00[0] * radius, v00[1] * radius, v00[2] * radius,
                    v01[0] * radius, v01[1] * radius, v01[2] * radius,
                    v11[0] * radius, v11[1] * radius, v11[2] * radius,
                    v10[0] * radius, v10[1] * radius, v10[2] * radius,
                    nx, ny, nz, 1.0F, 1.0F, 1.0F, alpha);
        }
    }

    private static void renderShrinkingBorder(
            PoseStack poseStack, SubmitNodeCollector collector,
            ChoqueEsferasSyncPayload p, Vec3 camPos, long nowRel
    ) {
        float nextRadio = calcularSiguienteRadio(p.radioInicial(), p.etapaEncogimiento());
        float pulse = 0.55F + 0.45F * Math.abs(Mth.sin(nowRel * 0.018F));
        float rOuter = p.radioActual() + 0.22F;
        float rInner = nextRadio + 0.22F;

        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, p.floorY() + 0.06D - camPos.y, p.centerZ() - camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawHorizRing(vc, mat, 0.0F, rOuter - 0.26F, rOuter + 0.14F, 40, 1.0F, 0.20F, 0.18F, 0.78F * pulse);
            drawHorizRing(vc, mat, 0.04F, rInner - 0.16F, rInner + 0.16F, 36, 1.0F, 0.92F, 0.92F, 0.85F * pulse);
            int segs = 36;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (Math.PI * 2.0D * i / segs);
                float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
                float x0 = Mth.cos(a0) * rInner;
                float z0 = Mth.sin(a0) * rInner;
                float x1 = Mth.cos(a1) * rInner;
                float z1 = Mth.sin(a1) * rInner;
                vc.addVertex(mat, x0, 0.0F, z0).setColor(1.0F, 0.22F, 0.20F, 0.65F * pulse);
                vc.addVertex(mat, x1, 0.0F, z1).setColor(1.0F, 0.22F, 0.20F, 0.65F * pulse);
                vc.addVertex(mat, x1, 0.55F * pulse, z1).setColor(1.0F, 1.0F, 1.0F, 0.0F);
                vc.addVertex(mat, x0, 0.55F * pulse, z0).setColor(1.0F, 1.0F, 1.0F, 0.0F);
            }
        });
        poseStack.popPose();
    }

    private static int calcularSiguienteRadio(int radioInicial, int etapa) {
        int[] radios;
        if (radioInicial <= 12) {
            radios = new int[]{12, 9, 7, 5};
        } else if (radioInicial <= 15) {
            radios = new int[]{15, 12, 9, 6};
        } else {
            radios = new int[]{18, 14, 10, 7};
        }
        int nextIdx = Math.min(3, Math.max(0, etapa + 1));
        return radios[nextIdx];
    }

    private static void drawHorizRing(VertexConsumer vc, Matrix4f mat, float y, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, y, s0 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rOut, y, s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rOut, y, s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rIn, y, s1 * rIn).setColor(r, g, b, a);
        }
    }

    private static void drawSolidBox(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        drawQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r * 0.9F, g * 0.9F, b * 0.9F, a);
        drawQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawQuad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a);
        drawQuad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.8F, g * 0.8F, b * 0.8F, a);
    }

    private static void drawQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            float r, float g, float b, float a
    ) {
        Matrix4f mat = pose.pose();
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, a).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }
}
