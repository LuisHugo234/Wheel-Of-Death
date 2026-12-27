package com.luishugomod01.client.lugo;

import com.luishugomod01.network.BarridoInfernalSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class BarridoInfernalWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final long ORIGIN_MS = System.currentTimeMillis();
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private BarridoInfernalWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!BarridoInfernalClientManager.isActive()) {
            return;
        }
        BarridoInfernalSyncPayload p = BarridoInfernalClientManager.getPayload();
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

        Vec3 camPos = cameraState.pos;
        double rx = p.hubX() - camPos.x;
        double ry = p.hubY() - camPos.y;
        double rz = p.hubZ() - camPos.z;
        long now = System.currentTimeMillis() - ORIGIN_MS;
        float lowAngle = BarridoInfernalClientManager.getInterpolatedLowAngleDeg();
        float highAngle = BarridoInfernalClientManager.getInterpolatedHighAngleDeg();
        float highDeploy = BarridoInfernalClientManager.getInterpolatedHighDeploy();
        float barLen = p.ringRadius() + 0.35F;
        int alert = BarridoInfernalClientManager.getActiveAlert();

        poseStack.pushPose();
        poseStack.translate(rx, ry, rz);

        renderLowCollarAndRoller(poseStack, collector, lowAngle, barLen, alert, now);
        renderLowBarGuide(poseStack, collector, lowAngle, barLen);
        renderLowFlameTrail(poseStack, collector, lowAngle, p.lowSpeedDegPerSec(), barLen, now);

        if (p.highBarActive() && highDeploy > 0.02F) {
            float eased = easeOutBack(Mth.clamp(highDeploy, 0.0F, 1.0F));
            float yOffset = Mth.lerp(eased, 5.0F, 1.84F);
            renderHighBarShadow(poseStack, collector, highAngle, barLen, Mth.clamp(highDeploy, 0.0F, 1.0F));
            renderHighCollarAndBeam(poseStack, collector, highAngle, barLen, yOffset);
        }

        renderShakingSectors(poseStack, collector, p, now);

        poseStack.popPose();

        float impactProg = BarridoInfernalClientManager.getImpactRingProgress();
        if (impactProg >= 0.0F) {
            poseStack.pushPose();
            poseStack.translate(p.ultimoImpactoX() - camPos.x, (p.hubY() + 0.046D) - camPos.y, p.ultimoImpactoZ() - camPos.z);
            float rIn = Mth.lerp(impactProg, 0.15F, 1.65F);
            float rOut = rIn + Mth.lerp(impactProg, 0.42F, 0.18F);
            float alpha = (1.0F - impactProg) * 0.92F;
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawHorizRing(vc, mat, 0.0F, rIn, rOut, 24, 1.0F, 0.45F, 0.08F, alpha);
                drawHorizRing(vc, mat, 0.08F, rIn * 0.72F, rOut * 0.78F, 20, 1.0F, 0.88F, 0.25F, alpha * 0.85F);
            });
            poseStack.popPose();
        }
    }

    private static void renderLowCollarAndRoller(
            PoseStack poseStack, SubmitNodeCollector collector,
            float angleDeg, float barLen, int alert, long now
    ) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -angleDeg);

        float pulse = 0.90F + 0.10F * Mth.sin(now * 0.016F);
        float coreR;
        float coreG;
        float coreB;
        if (alert == BarridoInfernalSyncPayload.ALERTA_FRENO_SORPRESA) {
            float blink = 0.70F + 0.30F * Math.abs(Mth.sin(now * 0.032F));
            coreR = 1.0F;
            coreG = 0.96F * blink;
            coreB = 0.62F * blink;
        } else if (alert == BarridoInfernalSyncPayload.ALERTA_CAMBIO_SENTIDO) {
            float blink = 0.65F + 0.35F * Math.abs(Mth.sin(now * 0.030F));
            coreR = 0.72F;
            coreG = 0.95F;
            coreB = 1.0F * blink;
        } else {
            coreR = 1.0F;
            coreG = 0.64F * pulse;
            coreB = 0.16F;
        }

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            drawClosedCollar(vc, pose, 0.06F, 0.66F, 1.95F, 2.58F, 12,
                    0.15F, 0.15F, 0.18F,
                    0.82F, 0.62F, 0.22F);

            drawSolidBox(vc, pose, 2.20F, 0.10F, -0.34F, 2.74F, 0.62F, 0.34F, 0.18F, 0.17F, 0.20F, 1.0F);
            drawSolidBox(vc, pose, 2.68F, 0.12F, -0.30F, 2.82F, 0.60F, 0.30F, 0.80F, 0.60F, 0.22F, 1.0F);

            drawSolidBox(vc, pose, 2.74F, 0.14F, -0.22F, barLen, 0.22F, 0.22F, 0.14F, 0.14F, 0.17F, 1.0F);
            drawSolidBox(vc, pose, 2.74F, 0.50F, -0.23F, barLen, 0.58F, -0.16F, 0.18F, 0.18F, 0.21F, 1.0F);
            drawSolidBox(vc, pose, 2.74F, 0.50F, 0.16F, barLen, 0.58F, 0.23F, 0.18F, 0.18F, 0.21F, 1.0F);

            drawSolidBox(vc, pose, 2.74F, 0.20F, -0.23F, barLen, 0.52F, 0.23F, coreR, coreG, coreB, 1.0F);
            drawSolidBox(vc, pose, 2.74F, 0.52F, -0.16F, barLen, 0.58F, 0.16F, coreR, coreG, coreB, 1.0F);
            drawSolidBox(vc, pose, 2.74F, 0.28F, -0.24F, barLen, 0.44F, 0.24F, 1.0F, Math.min(1.0F, coreG + 0.34F), Math.min(1.0F, coreB + 0.52F), 1.0F);
            drawSolidBox(vc, pose, 2.74F, 0.54F, -0.11F, barLen, 0.59F, 0.11F, 1.0F, Math.min(1.0F, coreG + 0.38F), Math.min(1.0F, coreB + 0.56F), 1.0F);

            int bands = 4;
            float span = (barLen - 3.0F) / bands;
            for (int i = 1; i <= bands; i++) {
                float bx = 2.74F + i * span - 0.18F;
                drawSolidBox(vc, pose, bx, 0.12F, -0.27F, bx + 0.20F, 0.60F, 0.27F, 0.22F, 0.22F, 0.26F, 1.0F);
                drawSolidBox(vc, pose, bx + 0.04F, 0.16F, -0.28F, bx + 0.16F, 0.56F, 0.28F, 0.80F, 0.60F, 0.22F, 1.0F);
            }

            drawSolidBox(vc, pose, barLen - 0.22F, 0.10F, -0.30F, barLen + 0.22F, 0.62F, 0.30F, 0.18F, 0.17F, 0.21F, 1.0F);
            drawSolidBox(vc, pose, barLen + 0.22F, 0.18F, -0.20F, barLen + 0.38F, 0.54F, 0.20F, coreR, Math.min(1.0F, coreG + 0.20F), Math.min(1.0F, coreB + 0.15F), 1.0F);
        });

        poseStack.popPose();
    }

    private static void renderHighCollarAndBeam(
            PoseStack poseStack, SubmitNodeCollector collector,
            float angleDeg, float barLen, float yBase
    ) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -angleDeg);

        float yTop = yBase + 0.58F;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            drawClosedCollar(vc, pose, yBase - 0.10F, yTop + 0.10F, 1.95F, 2.58F, 12,
                    0.16F, 0.19F, 0.24F,
                    0.82F, 0.86F, 0.91F);

            drawSolidBox(vc, pose, 2.20F, yBase - 0.06F, -0.36F, 2.80F, yTop + 0.06F, 0.36F, 0.18F, 0.21F, 0.27F, 1.0F);
            drawSolidBox(vc, pose, 2.74F, yBase - 0.04F, -0.31F, 2.88F, yTop + 0.04F, 0.31F, 0.82F, 0.66F, 0.24F, 1.0F);

            drawSolidBox(vc, pose, 2.80F, yBase, -0.26F, barLen, yTop, 0.26F, 0.15F, 0.17F, 0.22F, 1.0F);
            drawSolidBox(vc, pose, 2.80F, yTop - 0.08F, -0.22F, barLen, yTop + 0.04F, 0.22F, 0.22F, 0.26F, 0.33F, 1.0F);
            drawSolidBox(vc, pose, 2.80F, yBase + 0.19F, -0.275F, barLen, yBase + 0.39F, 0.275F, 0.90F, 0.93F, 0.96F, 1.0F);

            int rivets = 5;
            float span = (barLen - 3.0F) / rivets;
            for (int i = 0; i < rivets; i++) {
                float rx = 3.10F + i * span;
                drawSolidBox(vc, pose, rx, yBase + 0.05F, -0.29F, rx + 0.14F, yBase + 0.16F, 0.29F, 0.84F, 0.68F, 0.26F, 1.0F);
                drawSolidBox(vc, pose, rx, yTop - 0.16F, -0.29F, rx + 0.14F, yTop - 0.05F, 0.29F, 0.84F, 0.68F, 0.26F, 1.0F);
            }

            drawSolidBox(vc, pose, barLen - 0.20F, yBase - 0.05F, -0.32F, barLen + 0.26F, yTop + 0.05F, 0.32F, 0.19F, 0.22F, 0.28F, 1.0F);
            drawSolidBox(vc, pose, barLen + 0.26F, yBase + 0.06F, -0.22F, barLen + 0.38F, yTop - 0.06F, 0.22F, 0.86F, 0.68F, 0.24F, 1.0F);
        });

        poseStack.popPose();
    }

    private static void renderLowFlameTrail(
            PoseStack poseStack, SubmitNodeCollector collector,
            float angleDeg, float speedDegPerSec, float barLen, long now
    ) {
        float trailSign = speedDegPerSec >= 0.0F ? 1.0F : -1.0F;
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int segs = 8;
            for (int i = 0; i < segs; i++) {
                float f0 = i / (float) segs;
                float f1 = (i + 1.0F) / segs;
                double a0 = Math.toRadians(angleDeg - trailSign * (i * 3.8F));
                double a1 = Math.toRadians(angleDeg - trailSign * ((i + 1.0F) * 3.8F));
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                float alpha = (1.0F - f0) * 0.38F;
                float yBot = 0.20F + f0 * 0.08F + Mth.sin(now * 0.02F + i) * 0.02F;
                float yTop = 0.52F - f0 * 0.10F;
                float rIn = 2.75F;
                float rOut = barLen - 0.10F;

                vc.addVertex(mat, c0 * rIn, yBot, s0 * rIn).setColor(1.0F, 0.54F, 0.08F, alpha * 0.65F);
                vc.addVertex(mat, c0 * rOut, yBot, s0 * rOut).setColor(1.0F, 0.34F, 0.04F, alpha);
                vc.addVertex(mat, c1 * rOut, yTop, s1 * rOut).setColor(1.0F, 0.18F, 0.02F, (1.0F - f1) * 0.32F);
                vc.addVertex(mat, c1 * rIn, yTop, s1 * rIn).setColor(1.0F, 0.42F, 0.06F, (1.0F - f1) * 0.20F);
            }
        });
    }

    private static void renderLowBarGuide(PoseStack poseStack, SubmitNodeCollector collector, float angleDeg, float barLen) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -angleDeg);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float y = 0.026F;
            vc.addVertex(mat, 2.65F, y, -0.32F).setColor(1.0F, 0.68F, 0.16F, 0.42F);
            vc.addVertex(mat, barLen, y, -0.32F).setColor(1.0F, 0.48F, 0.10F, 0.42F);
            vc.addVertex(mat, barLen, y, 0.32F).setColor(1.0F, 0.48F, 0.10F, 0.42F);
            vc.addVertex(mat, 2.65F, y, 0.32F).setColor(1.0F, 0.68F, 0.16F, 0.42F);
        });
        poseStack.popPose();
    }

    private static void renderHighBarShadow(PoseStack poseStack, SubmitNodeCollector collector, float angleDeg, float barLen, float alphaScale) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -angleDeg);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float y = 0.018F;
            drawSolidQuad(vc, pose,
                    2.65F, y, -0.40F,
                    barLen, y, -0.40F,
                    barLen, y, 0.40F,
                    2.65F, y, 0.40F,
                    0, 1, 0,
                    0.05F, 0.06F, 0.08F, 0.56F * alphaScale);
            drawSolidQuad(vc, pose,
                    2.65F, y + 0.001F, -0.42F,
                    barLen, y + 0.001F, -0.42F,
                    barLen, y + 0.001F, -0.37F,
                    2.65F, y + 0.001F, -0.37F,
                    0, 1, 0,
                    0.88F, 0.91F, 0.95F, 0.44F * alphaScale);
            drawSolidQuad(vc, pose,
                    2.65F, y + 0.001F, 0.37F,
                    barLen, y + 0.001F, 0.37F,
                    barLen, y + 0.001F, 0.42F,
                    2.65F, y + 0.001F, 0.42F,
                    0, 1, 0,
                    0.88F, 0.91F, 0.95F, 0.44F * alphaScale);
        });
        poseStack.popPose();
    }

    private static void renderShakingSectors(PoseStack poseStack, SubmitNodeCollector collector, BarridoInfernalSyncPayload p, long now) {
        float warnFrac = Mth.clamp(BarridoInfernalClientManager.getInterpolatedSectorWarnMs() / 3200.0F, 0.0F, 1.0F);
        float freq = Mth.lerp(warnFrac, 0.009F, 0.036F);
        float pulse = 0.52F + 0.45F * Math.abs(Mth.sin(now * freq));
        float rIn = 2.65F;
        float rOut = p.ringRadius() + 0.18F;
        float y = 0.036F;

        for (int s = 0; s < 8; s++) {
            if (p.getSectorState(s) != BarridoInfernalSyncPayload.SECTOR_TEMBLANDO) {
                continue;
            }
            double startDeg = s * 45.0D;
            double endDeg = (s + 1) * 45.0D;
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                int steps = 6;
                for (int i = 0; i < steps; i++) {
                    double a0 = Math.toRadians(Mth.lerp(i / (float) steps, (float) startDeg, (float) endDeg));
                    double a1 = Math.toRadians(Mth.lerp((i + 1.0F) / steps, (float) startDeg, (float) endDeg));
                    float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                    float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                    vc.addVertex(mat, c0 * rIn, y, s0 * rIn).setColor(1.0F, 0.22F, 0.06F, pulse * 0.45F);
                    vc.addVertex(mat, c0 * rOut, y, s0 * rOut).setColor(1.0F, 0.16F, 0.04F, pulse * 0.52F);
                    vc.addVertex(mat, c1 * rOut, y, s1 * rOut).setColor(1.0F, 0.16F, 0.04F, pulse * 0.52F);
                    vc.addVertex(mat, c1 * rIn, y, s1 * rIn).setColor(1.0F, 0.22F, 0.06F, pulse * 0.45F);
                }

                double rS = Math.toRadians(startDeg);
                double rE = Math.toRadians(endDeg);
                drawWallLine(vc, mat, (float) Math.cos(rS) * rIn, (float) Math.sin(rS) * rIn, (float) Math.cos(rS) * rOut, (float) Math.sin(rS) * rOut, y, 0.48F * pulse, 1.0F, 0.30F, 0.06F, pulse);
                drawWallLine(vc, mat, (float) Math.cos(rE) * rIn, (float) Math.sin(rE) * rIn, (float) Math.cos(rE) * rOut, (float) Math.sin(rE) * rOut, y, 0.48F * pulse, 1.0F, 0.30F, 0.06F, pulse);

                for (int i = 0; i < steps; i++) {
                    double a0 = Math.toRadians(Mth.lerp(i / (float) steps, (float) startDeg, (float) endDeg));
                    double a1 = Math.toRadians(Mth.lerp((i + 1.0F) / steps, (float) startDeg, (float) endDeg));
                    drawWallLine(vc, mat, (float) Math.cos(a0) * rOut, (float) Math.sin(a0) * rOut, (float) Math.cos(a1) * rOut, (float) Math.sin(a1) * rOut, y, 0.40F * pulse, 1.0F, 0.18F, 0.05F, pulse);
                }
            });
        }
    }

    private static void drawClosedCollar(
            VertexConsumer vc, PoseStack.Pose pose,
            float y0, float y1, float rIn, float rOut, int segs,
            float br, float bg, float bb,
            float tr, float tg, float tb
    ) {
        float rimH = Math.min(0.08F, (y1 - y0) * 0.16F);
        float yMid0 = y0 + rimH;
        float yMid1 = y1 - rimH;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float nx = Mth.cos((a0 + a1) * 0.5F);
            float nz = Mth.sin((a0 + a1) * 0.5F);
            float shade = 0.86F + 0.14F * (i % 2 == 0 ? 1.0F : 0.0F);

            drawSolidQuad(vc, pose,
                    c0 * rOut, yMid0, s0 * rOut,
                    c1 * rOut, yMid0, s1 * rOut,
                    c1 * rOut, yMid1, s1 * rOut,
                    c0 * rOut, yMid1, s0 * rOut,
                    nx, 0.0F, nz, br * shade, bg * shade, bb * shade, 1.0F);

            drawSolidQuad(vc, pose,
                    c0 * rOut, y0, s0 * rOut,
                    c1 * rOut, y0, s1 * rOut,
                    c1 * rOut, yMid0, s1 * rOut,
                    c0 * rOut, yMid0, s0 * rOut,
                    nx, 0.0F, nz, tr, tg, tb, 1.0F);

            drawSolidQuad(vc, pose,
                    c0 * rOut, yMid1, s0 * rOut,
                    c1 * rOut, yMid1, s1 * rOut,
                    c1 * rOut, y1, s1 * rOut,
                    c0 * rOut, y1, s0 * rOut,
                    nx, 0.0F, nz, tr, tg, tb, 1.0F);

            drawSolidQuad(vc, pose,
                    c0 * rIn, y1, s0 * rIn,
                    c0 * rOut, y1, s0 * rOut,
                    c1 * rOut, y1, s1 * rOut,
                    c1 * rIn, y1, s1 * rIn,
                    0.0F, 1.0F, 0.0F, tr, tg, tb, 1.0F);

            drawSolidQuad(vc, pose,
                    c0 * rOut, y0, s0 * rOut,
                    c0 * rIn, y0, s0 * rIn,
                    c1 * rIn, y0, s1 * rIn,
                    c1 * rOut, y0, s1 * rOut,
                    0.0F, -1.0F, 0.0F, tr * 0.85F, tg * 0.85F, tb * 0.85F, 1.0F);
        }
    }

    private static void drawWallLine(VertexConsumer vc, Matrix4f mat, float x0, float z0, float x1, float z1, float yBase, float height, float r, float g, float b, float a) {
        vc.addVertex(mat, x0, yBase, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, yBase, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x1, yBase + height, z1).setColor(r, g, b, 0.0F);
        vc.addVertex(mat, x0, yBase + height, z0).setColor(r, g, b, 0.0F);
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
        drawSolidQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawSolidQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r * 0.9F, g * 0.9F, b * 0.9F, a);
        drawSolidQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawSolidQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawSolidQuad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a);
        drawSolidQuad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.8F, g * 0.8F, b * 0.8F, a);
    }

    private static void drawSolidQuad(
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

    private static float easeOutBack(float t) {
        float u = Mth.clamp(t, 0.0F, 1.0F) - 1.0F;
        float c1 = 1.25F;
        float c3 = c1 + 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }
}
