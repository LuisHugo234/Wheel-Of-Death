package com.luishugomod01.client.lugo;

import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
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
import org.joml.Vector3f;

public final class ConstruirMemoriaWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private ConstruirMemoriaWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        ConstruirMemoriaSyncPayload p = ConstruirMemoriaClientManager.getPayload();
        if (p == null || !p.active()) {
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
        double baseX = p.padMinX() - camPos.x;
        double baseY = p.padMinY() - camPos.y;
        double baseZ = p.padMinZ() - camPos.z;
        if (baseX * baseX + baseZ * baseZ > 160.0D * 160.0D) {
            return;
        }

        long elapsed = ConstruirMemoriaClientManager.getElapsedMs();
        float progress = ConstruirMemoriaClientManager.getProgress();
        int fase = p.fase();

        renderJuezCentral(poseStack, collector, p, camPos, elapsed);
        if (fase == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA) {
            renderRayosJuez(poseStack, collector, p, camPos, elapsed);
        }

        poseStack.pushPose();
        poseStack.translate(baseX, baseY, baseZ);

        if (fase == ConstruirMemoriaSyncPayload.FASE_MEMORIZAR
                || fase == ConstruirMemoriaSyncPayload.FASE_DESINTEGRAR
                || fase == ConstruirMemoriaSyncPayload.FASE_CONSTRUIR) {
            renderMarcoHolografico(poseStack, collector, fase, p.facingYaw(), elapsed);
        }

        if (fase == ConstruirMemoriaSyncPayload.FASE_DESINTEGRAR) {
            float planeY = Mth.lerp(progress, 6.05F, 0.02F);
            renderPlanoLaser(poseStack, collector, planeY, 0.0F, 0.90F, 1.0F, 0.36F, 8.4F);
        } else if (fase == ConstruirMemoriaSyncPayload.FASE_ESCANEO || fase == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA) {
            float scanFrac = ConstruirMemoriaClientManager.getScanFraction();
            float planeY = fase == ConstruirMemoriaSyncPayload.FASE_ESCANEO ? scanFrac * 6.15F : 6.2F;
            if (fase == ConstruirMemoriaSyncPayload.FASE_ESCANEO && scanFrac < 0.99F) {
                renderPlanoLaser(poseStack, collector, planeY, 0.0F, 0.92F, 1.0F, 0.34F, 8.4F);
            }
            renderCeldasEvaluacion(poseStack, collector, p.celdas(), planeY, elapsed);
        } else if (fase == ConstruirMemoriaSyncPayload.FASE_CELEBRACION_FINAL) {
            renderCelebracion(poseStack, collector, elapsed);
        }

        poseStack.popPose();
    }

    private static void renderJuezCentral(PoseStack poseStack, SubmitNodeCollector collector, ConstruirMemoriaSyncPayload p, Vec3 camPos, long elapsed) {
        double jx = p.judgeX() - camPos.x;
        double jy = p.judgeY() - camPos.y;
        double jz = p.judgeZ() - camPos.z;
        if (jx * jx + jz * jz > 200.0D * 200.0D) {
            return;
        }
        boolean disparando = p.fase() == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA
                && p.elimTargets() != null
                && p.elimTargets().length >= 3;
        float bob = Mth.sin(elapsed * 0.0032F) * 0.35F;
        float spin = (elapsed * (disparando ? 0.16F : 0.055F)) % 360.0F;
        float cr = disparando ? 1.0F : 0.25F;
        float cg = disparando ? 0.22F : 0.88F;
        float cb = disparando ? 0.16F : 1.0F;
        float rr = disparando ? 1.0F : 1.0F;
        float rg = disparando ? 0.32F : 0.82F;
        float rb = disparando ? 0.12F : 0.18F;

        poseStack.pushPose();
        poseStack.translate(jx, jy + bob, jz);

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, spin);
        poseStack.rotateDegrees(Axis.XP, 35.0F);
        poseStack.rotateDegrees(Axis.ZP, 45.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float s = disparando ? 1.15F : 0.95F;
            drawTranslucentBox(vc, mat, -s, -s, -s, s, s, s, cr, cg, cb, 0.88F);
        });
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float s = disparando ? 1.24F : 1.04F;
            drawWireBox(vc, mat, -s, -s, -s, s, s, s, 0.055F, 1.0F, 0.96F, 0.88F, 0.92F);
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -spin * 1.3F);
        poseStack.rotateDegrees(Axis.ZP, 22.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 2.25F, 2.52F, 28, rr, rg, rb, 0.86F);
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, spin * 1.1F);
        poseStack.rotateDegrees(Axis.XP, 28.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 2.75F, 2.98F, 28, cr, cg, cb, 0.72F);
        });
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderRayosJuez(PoseStack poseStack, SubmitNodeCollector collector, ConstruirMemoriaSyncPayload p, Vec3 camPos, long elapsed) {
        int[] targets = p.elimTargets();
        if (targets == null || targets.length < 3) {
            return;
        }
        float jx = (float) (p.judgeX() - camPos.x);
        float jy = (float) (p.judgeY() - camPos.y);
        float jz = (float) (p.judgeZ() - camPos.z);

        for (int i = 0; i + 2 < targets.length; i += 3) {
            float tx = (float) (targets[i] + 0.5D - camPos.x);
            float ty = (float) (targets[i + 1] + 0.5D - camPos.y);
            float tz = (float) (targets[i + 2] + 0.5D - camPos.z);

            if (elapsed <= 1350L) {
                float pulse = 0.82F + 0.18F * Mth.sin(elapsed * 0.045F);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawBeam(vc, mat, jx, jy, jz, tx, ty, tz, 0.24F * pulse, 1.0F, 0.22F, 0.14F, 0.86F);
                    drawBeam(vc, mat, jx, jy, jz, tx, ty, tz, 0.09F * pulse, 1.0F, 0.96F, 0.84F, 0.98F);
                });
                poseStack.pushPose();
                poseStack.translate(tx, ty - 0.35F, tz);
                float rIn = 1.4F + 2.2F * Mth.clamp(elapsed / 1350.0F, 0.0F, 1.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    drawHorizRing(vc, pose.pose(), rIn, rIn + 0.45F, 24, 1.0F, 0.30F, 0.12F, 0.88F);
                });
                poseStack.popPose();
            }

            if (elapsed >= 1250L && elapsed <= 2300L) {
                float dt = (elapsed - 1250L) / 1050.0F;
                float sec = (elapsed - 1250L) / 1000.0F;
                float fade = Mth.clamp(1.0F - dt, 0.0F, 1.0F);
                poseStack.pushPose();
                poseStack.translate(tx, ty, tz);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    if (dt < 0.22F) {
                        float fs = Mth.lerp(dt / 0.22F, 1.4F, 3.8F);
                        float fa = (1.0F - dt / 0.22F) * 0.9F;
                        drawGlowBox(vc, mat, -fs, -fs, -fs, fs, fs, fs, 1.0F, 0.92F, 0.72F, fa);
                    }
                    int count = 14;
                    for (int k = 0; k < count; k++) {
                        float angle = (float) (k * (Math.PI * 2.0D / count) + (k % 3) * 0.22F);
                        float speedH = 5.0F + (k % 4) * 1.9F;
                        float speedV = 4.6F + (k % 3) * 2.2F;
                        float px = Mth.cos(angle) * speedH * sec;
                        float pz = Mth.sin(angle) * speedH * sec;
                        float py = speedV * sec - 9.8F * sec * sec;
                        float s = (0.30F + (k % 3) * 0.09F) * (0.45F + 0.55F * fade);
                        boolean hot = (k & 1) == 0;
                        drawGlowBox(vc, mat, px - s, py - s, pz - s, px + s, py + s, pz + s,
                                hot ? 1.0F : 0.92F, hot ? 0.62F : 0.24F, hot ? 0.16F : 0.10F, fade);
                    }
                });
                poseStack.popPose();
            }
        }
    }

    private static void renderMarcoHolografico(PoseStack poseStack, SubmitNodeCollector collector, int fase, float facingYaw, long elapsed) {
        float pulse = 0.55F + 0.25F * Mth.sin(elapsed * 0.006F);
        float cr = fase == ConstruirMemoriaSyncPayload.FASE_CONSTRUIR ? 0.18F : 0.10F;
        float cg = fase == ConstruirMemoriaSyncPayload.FASE_CONSTRUIR ? 0.92F : 0.85F;
        float cb = fase == ConstruirMemoriaSyncPayload.FASE_CONSTRUIR ? 0.45F : 1.0F;

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float len = 0.85F;
            float w = 0.032F;
            float lo = -0.02F;
            float hi = 5.02F;
            float hiY = 6.02F;
            drawCornerL(vc, mat, lo, lo, lo, 1, 1, 1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, hi, lo, lo, -1, 1, 1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, lo, lo, hi, 1, 1, -1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, hi, lo, hi, -1, 1, -1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, lo, hiY, lo, 1, -1, 1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, hi, hiY, lo, -1, -1, 1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, lo, hiY, hi, 1, -1, -1, len, w, cr, cg, cb, pulse);
            drawCornerL(vc, mat, hi, hiY, hi, -1, -1, -1, len, w, cr, cg, cb, pulse);
        });

        poseStack.pushPose();
        poseStack.translate(2.5F, 0.04F, 2.5F);
        poseStack.rotateDegrees(Axis.YP, facingYaw);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawBeam(vc, mat, 0.0F, 0.0F, 2.70F, 0.0F, 0.0F, 3.30F, 0.045F, 1.0F, 0.84F, 0.16F, pulse);
            drawBeam(vc, mat, 0.0F, 0.0F, 2.70F, -0.35F, 0.0F, 3.02F, 0.04F, 1.0F, 0.84F, 0.16F, pulse);
            drawBeam(vc, mat, 0.0F, 0.0F, 2.70F, 0.35F, 0.0F, 3.02F, 0.04F, 1.0F, 0.84F, 0.16F, pulse);
        });
        poseStack.popPose();
    }

    private static void renderPlanoLaser(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            float y,
            float r, float g, float b, float alpha,
            float topY
    ) {
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float lo = -0.08F;
            float hi = 5.08F;
            drawQuad(vc, mat, lo, y, lo, hi, y, lo, hi, y, hi, lo, y, hi, r, g, b, alpha);
            drawQuad(vc, mat, lo, y, hi, hi, y, hi, hi, y, lo, lo, y, lo, r, g, b, alpha);

            float w = 0.045F;
            drawBeam(vc, mat, lo, y, lo, hi, y, lo, w, 0.85F, 1.0F, 1.0F, 0.96F);
            drawBeam(vc, mat, hi, y, lo, hi, y, hi, w, 0.85F, 1.0F, 1.0F, 0.96F);
            drawBeam(vc, mat, hi, y, hi, lo, y, hi, w, 0.85F, 1.0F, 1.0F, 0.96F);
            drawBeam(vc, mat, lo, y, hi, lo, y, lo, w, 0.85F, 1.0F, 1.0F, 0.96F);

            float bw = 0.028F;
            drawBeam(vc, mat, lo, y, lo, lo, topY, lo, bw, r, g, b, 0.45F);
            drawBeam(vc, mat, hi, y, lo, hi, topY, lo, bw, r, g, b, 0.45F);
            drawBeam(vc, mat, lo, y, hi, lo, topY, hi, bw, r, g, b, 0.45F);
            drawBeam(vc, mat, hi, y, hi, hi, topY, hi, bw, r, g, b, 0.45F);
        });
    }

    private static void renderCeldasEvaluacion(PoseStack poseStack, SubmitNodeCollector collector, int[] celdas, float planeY, long elapsed) {
        if (celdas == null || celdas.length < 150) {
            return;
        }
        float errPulse = 0.65F + 0.35F * Mth.sin(elapsed * 0.014F);
        float ghostAlpha = 0.38F + 0.08F * Mth.sin(elapsed * 0.008F);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int y = 0; y < 6; y++) {
                if (planeY < y + 0.15F) {
                    continue;
                }
                for (int z = 0; z < 5; z++) {
                    for (int x = 0; x < 5; x++) {
                        int packed = celdas[y * 25 + z * 5 + x];
                        int st = (packed >>> 24) & 0xFF;
                        if (st == ConstruirMemoriaSyncPayload.CELDA_FALTANTE) {
                            int rgb = packed & 0xFFFFFF;
                            float br = ((rgb >> 16) & 0xFF) / 255.0F;
                            float bg = ((rgb >> 8) & 0xFF) / 255.0F;
                            float bb = (rgb & 0xFF) / 255.0F;
                            float fr = Mth.lerp(0.32F, br, 1.0F);
                            float fg = Mth.lerp(0.32F, bg, 0.80F);
                            float fb = Mth.lerp(0.32F, bb, 0.28F);
                            drawTranslucentBox(vc, mat, x + 0.08F, y + 0.08F, z + 0.08F, x + 0.92F, y + 0.92F, z + 0.92F, fr, fg, fb, ghostAlpha);
                        }
                    }
                }
            }
        });

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int y = 0; y < 6; y++) {
                if (planeY < y + 0.15F) {
                    continue;
                }
                for (int z = 0; z < 5; z++) {
                    for (int x = 0; x < 5; x++) {
                        int packed = celdas[y * 25 + z * 5 + x];
                        int st = (packed >>> 24) & 0xFF;
                        if (st == ConstruirMemoriaSyncPayload.CELDA_CORRECTO) {
                            drawWireBox(vc, mat, x - 0.015F, y - 0.015F, z - 0.015F, x + 1.015F, y + 1.015F, z + 1.015F, 0.025F, 0.18F, 0.90F, 0.42F, 0.90F);
                        } else if (st == ConstruirMemoriaSyncPayload.CELDA_INCORRECTO) {
                            drawWireBox(vc, mat, x - 0.025F, y - 0.025F, z - 0.025F, x + 1.025F, y + 1.025F, z + 1.025F, 0.036F, 1.0F, 0.23F, 0.19F, errPulse);
                            drawGlowBox(vc, mat, x - 0.01F, y - 0.01F, z - 0.01F, x + 1.01F, y + 1.01F, z + 1.01F, 1.0F, 0.20F, 0.18F, 0.18F * errPulse);
                        } else if (st == ConstruirMemoriaSyncPayload.CELDA_FALTANTE) {
                            drawWireBox(vc, mat, x + 0.04F, y + 0.04F, z + 0.04F, x + 0.96F, y + 0.96F, z + 0.96F, 0.026F, 1.0F, 0.80F, 0.27F, 0.85F);
                        }
                    }
                }
            }
        });
    }

    private static void renderCelebracion(PoseStack poseStack, SubmitNodeCollector collector, long elapsed) {
        float spin = (elapsed * 0.09F) % 360.0F;
        float bob = Mth.sin(elapsed * 0.005F) * 0.25F;
        poseStack.pushPose();
        poseStack.translate(2.5F, 0.0F, 2.5F);

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float c = 2.65F;
            float w = 0.045F;
            drawBeam(vc, mat, -c, 0.0F, -c, -c, 7.8F, -c, w, 1.0F, 0.84F, 0.18F, 0.55F);
            drawBeam(vc, mat, c, 0.0F, -c, c, 7.8F, -c, w, 1.0F, 0.84F, 0.18F, 0.55F);
            drawBeam(vc, mat, -c, 0.0F, c, -c, 7.8F, c, w, 1.0F, 0.84F, 0.18F, 0.55F);
            drawBeam(vc, mat, c, 0.0F, c, c, 7.8F, c, w, 1.0F, 0.84F, 0.18F, 0.55F);
        });

        poseStack.pushPose();
        poseStack.translate(0.0F, 2.4F + bob, 0.0F);
        poseStack.rotateDegrees(Axis.YP, spin);
        poseStack.rotateDegrees(Axis.ZP, 18.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 3.2F, 3.48F, 28, 1.0F, 0.84F, 0.16F, 0.72F);
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0F, 3.2F - bob, 0.0F);
        poseStack.rotateDegrees(Axis.YP, -spin * 1.25F);
        poseStack.rotateDegrees(Axis.ZP, -18.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 2.9F, 3.12F, 28, 0.35F, 0.92F, 1.0F, 0.65F);
        });
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void drawCornerL(VertexConsumer vc, Matrix4f mat, float x, float y, float z, float dx, float dy, float dz, float len, float w, float r, float g, float b, float a) {
        drawBeam(vc, mat, x, y, z, x + dx * len, y, z, w, r, g, b, a);
        drawBeam(vc, mat, x, y, z, x, y + dy * len, z, w, r, g, b, a);
        drawBeam(vc, mat, x, y, z, x, y, z + dz * len, w, r, g, b, a);
    }

    private static void drawWireBox(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0, float x1, float y1, float z1, float w, float r, float g, float b, float a) {
        drawBeam(vc, mat, x0, y0, z0, x1, y0, z0, w, r, g, b, a);
        drawBeam(vc, mat, x1, y0, z0, x1, y0, z1, w, r, g, b, a);
        drawBeam(vc, mat, x1, y0, z1, x0, y0, z1, w, r, g, b, a);
        drawBeam(vc, mat, x0, y0, z1, x0, y0, z0, w, r, g, b, a);
        drawBeam(vc, mat, x0, y1, z0, x1, y1, z0, w, r, g, b, a);
        drawBeam(vc, mat, x1, y1, z0, x1, y1, z1, w, r, g, b, a);
        drawBeam(vc, mat, x1, y1, z1, x0, y1, z1, w, r, g, b, a);
        drawBeam(vc, mat, x0, y1, z1, x0, y1, z0, w, r, g, b, a);
        drawBeam(vc, mat, x0, y0, z0, x0, y1, z0, w, r, g, b, a);
        drawBeam(vc, mat, x1, y0, z0, x1, y1, z0, w, r, g, b, a);
        drawBeam(vc, mat, x1, y0, z1, x1, y1, z1, w, r, g, b, a);
        drawBeam(vc, mat, x0, y0, z1, x0, y1, z1, w, r, g, b, a);
    }

    private static void drawTranslucentBox(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a) {
        drawTexQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawTexQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r, g, b, a);
        drawTexQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.92F, g * 0.92F, b * 0.92F, a);
        drawTexQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.92F, g * 0.92F, b * 0.92F, a);
        drawTexQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, Math.min(1.0F, r * 1.12F), Math.min(1.0F, g * 1.12F), Math.min(1.0F, b * 1.12F), a);
        drawTexQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.80F, g * 0.80F, b * 0.80F, a);
    }

    private static void drawTexQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, a).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
    }

    private static void drawGlowBox(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a) {
        drawQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, a);
        drawQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, a);
        drawQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, a);
        drawQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, a);
        drawQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, a);
        drawQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a);
    }

    private static void drawQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, a);
    }

    private static void drawHorizRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            drawQuad(vc, mat, c0 * rIn, 0.0F, s0 * rIn, c0 * rOut, 0.0F, s0 * rOut, c1 * rOut, 0.0F, s1 * rOut, c1 * rIn, 0.0F, s1 * rIn, r, g, b, a);
            drawQuad(vc, mat, c1 * rIn, 0.0F, s1 * rIn, c1 * rOut, 0.0F, s1 * rOut, c0 * rOut, 0.0F, s0 * rOut, c0 * rIn, 0.0F, s0 * rIn, r, g, b, a);
        }
    }

    private static void drawBeam(VertexConsumer vc, Matrix4f mat, float ax, float ay, float az, float bx, float by, float bz, float halfW, float r, float g, float b, float a) {
        Vector3f dir = new Vector3f(bx - ax, by - ay, bz - az);
        if (dir.lengthSquared() < 1.0E-6F) {
            return;
        }
        dir.normalize();
        Vector3f up = Math.abs(dir.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f side = new Vector3f(dir).cross(up).normalize().mul(halfW);
        Vector3f perp = new Vector3f(dir).cross(side).normalize().mul(halfW);

        drawQuad(vc, mat,
                ax - side.x, ay - side.y, az - side.z,
                ax + side.x, ay + side.y, az + side.z,
                bx + side.x, by + side.y, bz + side.z,
                bx - side.x, by - side.y, bz - side.z,
                r, g, b, a);
        drawQuad(vc, mat,
                ax - perp.x, ay - perp.y, az - perp.z,
                ax + perp.x, ay + perp.y, az + perp.z,
                bx + perp.x, by + perp.y, bz + perp.z,
                bx - perp.x, by - perp.y, bz - perp.z,
                r, g, b, a);
    }
}
