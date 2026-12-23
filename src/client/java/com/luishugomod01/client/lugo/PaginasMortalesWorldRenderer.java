package com.luishugomod01.client.lugo;

import com.luishugomod01.network.PaginasMortalesSyncPayload;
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

public final class PaginasMortalesWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static final float PAGE_HALF_THICK = 0.12F;

    private PaginasMortalesWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        PaginasMortalesSyncPayload p = PaginasMortalesClientManager.getPayload();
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
        double dx = (p.spineX() + 0.5D) - camPos.x;
        double dz = p.pageCenterZ() - camPos.z;
        if (dx * dx + dz * dz > 160.0D * 160.0D) {
            return;
        }

        float pageAlpha = PaginasMortalesClientManager.getPageAlpha();
        float shadowAlpha = PaginasMortalesClientManager.getShadowAlpha();

        boolean mostrarGuia = p.mostrarGuiaSuelo()
                && (p.fase() == PaginasMortalesSyncPayload.FASE_TELEGRAPH || p.fase() == PaginasMortalesSyncPayload.FASE_CAIDA);
        if (shadowAlpha > 0.005F || mostrarGuia) {
            poseStack.pushPose();
            poseStack.translate(p.spineX() - camPos.x, p.pageY() - camPos.y, p.pageCenterZ() - camPos.z);
            if (shadowAlpha > 0.005F) {
                renderSombraProyectada(poseStack, collector, p, shadowAlpha);
            }
            if (mostrarGuia) {
                renderGuiaSueloRondaUno(poseStack, collector, p);
            }
            poseStack.popPose();
        }

        if (pageAlpha > 0.01F) {
            float angleDeg = PaginasMortalesClientManager.getPageAngleDegrees();
            poseStack.pushPose();
            poseStack.translate((p.spineX() + 0.5D) - camPos.x, (p.pageY() + 0.13D) - camPos.y, p.pageCenterZ() - camPos.z);
            poseStack.rotateDegrees(Axis.ZP, -angleDeg);
            renderPagina3D(poseStack, collector, p, pageAlpha);
            if (p.tier() >= 3) {
                renderAuraPeligro(poseStack, collector, p, pageAlpha);
            }
            if (p.fase() == PaginasMortalesSyncPayload.FASE_CAIDA) {
                renderEstelaCaida(poseStack, collector, p.pageSize(), PaginasMortalesClientManager.getProgress());
            }
            poseStack.popPose();
        }

        if (p.fase() == PaginasMortalesSyncPayload.FASE_IMPACTO && p.aplastados() != null && !p.aplastados().isEmpty()) {
            renderAplastadosVfx(poseStack, collector, p, camPos);
        }
    }

    private static void renderPagina3D(PoseStack poseStack, SubmitNodeCollector collector, PaginasMortalesSyncPayload p, float alpha) {
        int size = p.pageSize();
        float half = size * 0.5F;
        boolean altoRiesgo = p.tier() >= 3;
        float pulse = altoRiesgo ? (0.5F + 0.5F * Mth.sin(PaginasMortalesClientManager.getElapsedMs() * 0.016F)) : 0.0F;

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float y0 = -PAGE_HALF_THICK;
            float y1 = PAGE_HALF_THICK;

            float fr = 0.969F, fg = 0.941F, fb = 0.875F;
            float br = 0.925F, bg = 0.886F, bb = 0.792F;
            float sxr = 0.790F, sxg = 0.725F, sxb = 0.590F;
            float szr = 0.750F, szg = 0.680F, szb = 0.545F;
            float ir = 0.740F, ig = 0.660F, ib = 0.530F;
            float hr = 0.310F, hg = 0.220F, hb = 0.145F;

            float tr = altoRiesgo ? Mth.lerp(pulse, 0.840F, 0.960F) : 0.170F;
            float tg = altoRiesgo ? Mth.lerp(pulse, 0.160F, 0.680F) : 0.125F;
            float tb = altoRiesgo ? Mth.lerp(pulse, 0.140F, 0.180F) : 0.090F;

            float gr = altoRiesgo ? Mth.lerp(pulse, 0.860F, 0.950F) : 0.830F;
            float gg = altoRiesgo ? Mth.lerp(pulse, 0.200F, 0.720F) : 0.650F;
            float gb = altoRiesgo ? Mth.lerp(pulse, 0.140F, 0.220F) : 0.220F;

            for (int gz = 0; gz < size; gz++) {
                float z0 = gz - half;
                float z1 = z0 + 1.0F;
                for (int gx = 0; gx < size; gx++) {
                    if (p.isHole(gx, gz)) {
                        continue;
                    }
                    float x0 = -(1.5F + gx);
                    float x1 = -(0.5F + gx);

                    drawTexQuad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, fr, fg, fb, alpha);
                    drawTexQuad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, br, bg, bb, alpha);

                    boolean holeWest = gx == size - 1 || p.isHole(gx + 1, gz);
                    boolean holeEast = gx == 0 || p.isHole(gx - 1, gz);
                    boolean holeNorth = gz == 0 || p.isHole(gx, gz - 1);
                    boolean holeSouth = gz == size - 1 || p.isHole(gx, gz + 1);

                    if (holeWest) {
                        drawTexQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, sxr, sxg, sxb, alpha);
                    }
                    if (holeEast) {
                        drawTexQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, sxr, sxg, sxb, alpha);
                    }
                    if (holeNorth) {
                        drawTexQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, szr, szg, szb, alpha);
                    }
                    if (holeSouth) {
                        drawTexQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, szr, szg, szb, alpha);
                    }

                    boolean adjHoleW = gx < size - 1 && p.isHole(gx + 1, gz);
                    boolean adjHoleE = gx > 0 && p.isHole(gx - 1, gz);
                    boolean adjHoleN = gz > 0 && p.isHole(gx, gz - 1);
                    boolean adjHoleS = gz < size - 1 && p.isHole(gx, gz + 1);

                    float trim = altoRiesgo ? 0.105F : 0.085F;
                    float fy = y1 + 0.003F;
                    float by = y0 - 0.003F;

                    if (adjHoleW) {
                        drawDoubleQuadY(vc, pose, x0, x0 + trim, z0, z1, fy, by, tr, tg, tb, alpha);
                    }
                    if (adjHoleE) {
                        drawDoubleQuadY(vc, pose, x1 - trim, x1, z0, z1, fy, by, tr, tg, tb, alpha);
                    }
                    if (adjHoleN) {
                        drawDoubleQuadY(vc, pose, x0, x1, z0, z0 + trim, fy, by, tr, tg, tb, alpha);
                    }
                    if (adjHoleS) {
                        drawDoubleQuadY(vc, pose, x0, x1, z1 - trim, z1, fy, by, tr, tg, tb, alpha);
                    }

                    if (gx == size - 1 || gx == 0 || gz == 0 || gz == size - 1) {
                        float bt = 0.075F;
                        if (gx == size - 1) {
                            drawDoubleQuadY(vc, pose, x0, x0 + bt, z0, z1, fy, by, gr, gg, gb, alpha);
                        }
                        if (gx == 0) {
                            drawDoubleQuadY(vc, pose, x1 - bt, x1, z0, z1, fy, by, gr, gg, gb, alpha);
                        }
                        if (gz == 0) {
                            drawDoubleQuadY(vc, pose, x0, x1, z0, z0 + bt, fy, by, gr, gg, gb, alpha);
                        }
                        if (gz == size - 1) {
                            drawDoubleQuadY(vc, pose, x0, x1, z1 - bt, z1, fy, by, gr, gg, gb, alpha);
                        }
                    }

                    if ((gx == 1 || gx == size - 2) && gz >= 1 && gz <= size - 2) {
                        float ruleW = 0.03F;
                        float rx = gx == size - 2 ? x0 + 0.06F : x1 - 0.09F;
                        drawDoubleQuadY(vc, pose, rx, rx + ruleW, z0, z1, fy - 0.001F, by + 0.001F, ir, ig, ib, alpha * 0.72F);
                    }
                    if ((gz == 1 || gz == size - 2) && gx >= 1 && gx <= size - 2) {
                        float ruleW = 0.03F;
                        float rz = gz == 1 ? z0 + 0.06F : z1 - 0.09F;
                        drawDoubleQuadY(vc, pose, x0, x1, rz, rz + ruleW, fy - 0.001F, by + 0.001F, ir, ig, ib, alpha * 0.72F);
                    }

                    if (gx == size - 2 && gz >= 2 && gz <= size - 3) {
                        drawDoubleQuadY(vc, pose, x0 + 0.30F, x1 - 0.30F, z0 + 0.08F, z1 - 0.08F, fy - 0.001F, by + 0.001F, hr, hg, hb, alpha * 0.85F);
                        drawDoubleQuadY(vc, pose, x0 + 0.14F, x0 + 0.22F, z0 + 0.05F, z1 - 0.05F, fy - 0.001F, by + 0.001F, gr, gg, gb, alpha * 0.82F);
                    } else if (!adjHoleW && !adjHoleE && !adjHoleN && !adjHoleS && gx >= 1 && gx <= size - 3) {
                        float lineAlpha = alpha * 0.52F;
                        drawDoubleQuadY(vc, pose, x0 + 0.22F, x0 + 0.30F, z0 + 0.12F, z1 - 0.12F, fy - 0.001F, by + 0.001F, ir, ig, ib, lineAlpha);
                        drawDoubleQuadY(vc, pose, x0 + 0.62F, x0 + 0.70F, z0 + 0.12F, z1 - 0.12F, fy - 0.001F, by + 0.001F, ir, ig, ib, lineAlpha);
                    }
                }
            }
        });
    }

    private static void renderAuraPeligro(PoseStack poseStack, SubmitNodeCollector collector, PaginasMortalesSyncPayload p, float alpha) {
        int size = p.pageSize();
        float half = size * 0.5F;
        float pulse = 0.50F + 0.45F * Mth.sin(PaginasMortalesClientManager.getElapsedMs() * 0.018F);
        float a = alpha * pulse;
        float r = 1.0F;
        float g = Mth.lerp(pulse, 0.22F, 0.68F);
        float b = 0.12F;
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float xLo = -(size + 0.56F);
            float xHi = -0.44F;
            float zLo = -(half + 0.06F);
            float zHi = half + 0.06F;
            float w = 0.065F;
            drawBeam(vc, mat, xLo, 0.0F, zLo, xLo, 0.0F, zHi, w, r, g, b, a);
            drawBeam(vc, mat, xHi, 0.0F, zLo, xHi, 0.0F, zHi, w, r, g, b, a);
            drawBeam(vc, mat, xLo, 0.0F, zLo, xHi, 0.0F, zLo, w, r, g, b, a);
            drawBeam(vc, mat, xLo, 0.0F, zHi, xHi, 0.0F, zHi, w, r, g, b, a);
        });
    }

    private static void renderEstelaCaida(PoseStack poseStack, SubmitNodeCollector collector, int size, float progress) {
        float half = size * 0.5F;
        float trailAlpha = Mth.clamp(progress * 0.62F, 0.08F, 0.62F);
        float trailLen = 0.9F + progress * 2.4F;
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float xEdge = -(size + 0.5F);
            float zLo = -half;
            float zHi = half;
            drawColorQuad(vc, mat, xEdge, PAGE_HALF_THICK, zLo, xEdge, PAGE_HALF_THICK, zHi,
                    xEdge, PAGE_HALF_THICK + trailLen, zHi, xEdge, PAGE_HALF_THICK + trailLen, zLo,
                    0.98F, 0.94F, 0.86F, trailAlpha * 0.45F);
            drawColorQuad(vc, mat, xEdge, PAGE_HALF_THICK, zHi, xEdge, PAGE_HALF_THICK, zLo,
                    xEdge, PAGE_HALF_THICK + trailLen, zLo, xEdge, PAGE_HALF_THICK + trailLen, zHi,
                    0.98F, 0.94F, 0.86F, trailAlpha * 0.45F);
            drawBeam(vc, mat, xEdge, PAGE_HALF_THICK, zLo, xEdge, PAGE_HALF_THICK + trailLen, zLo, 0.07F, 1.0F, 0.96F, 0.88F, trailAlpha);
            drawBeam(vc, mat, xEdge, PAGE_HALF_THICK, zHi, xEdge, PAGE_HALF_THICK + trailLen, zHi, 0.07F, 1.0F, 0.96F, 0.88F, trailAlpha);
        });
    }

    private static void renderSombraProyectada(PoseStack poseStack, SubmitNodeCollector collector, PaginasMortalesSyncPayload p, float alpha) {
        int size = p.pageSize();
        float half = size * 0.5F;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float y = 0.020F;
            for (int gz = 0; gz < size; gz++) {
                float z0 = gz - half;
                float z1 = z0 + 1.0F;
                for (int gx = 0; gx < size; gx++) {
                    if (p.isHole(gx, gz)) {
                        continue;
                    }
                    float x0 = 1.0F + gx;
                    float x1 = 2.0F + gx;
                    drawTexQuad(vc, pose, x0, y, z1, x1, y, z1, x1, y, z0, x0, y, z0, 0, 1, 0, 0.09F, 0.065F, 0.045F, alpha);
                }
            }
        });
    }

    private static void renderGuiaSueloRondaUno(PoseStack poseStack, SubmitNodeCollector collector, PaginasMortalesSyncPayload p) {
        int size = p.pageSize();
        float half = size * 0.5F;
        float pulse = 0.55F + 0.25F * Mth.sin(PaginasMortalesClientManager.getElapsedMs() * 0.008F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float yFill = 0.025F;
            float yBorder = 0.028F;
            float w = 0.09F;
            for (int gz = 0; gz < size; gz++) {
                float z0 = gz - half;
                float z1 = z0 + 1.0F;
                for (int gx = 0; gx < size; gx++) {
                    if (!p.isHole(gx, gz)) {
                        continue;
                    }
                    float x0 = 1.0F + gx;
                    float x1 = 2.0F + gx;
                    drawTexQuad(vc, pose, x0, yFill, z1, x1, yFill, z1, x1, yFill, z0, x0, yFill, z0, 0, 1, 0, 0.18F, 0.90F, 0.42F, 0.22F);
                    if (!p.isHole(gx - 1, gz)) {
                        drawTexQuad(vc, pose, x0, yBorder, z1, x0 + w, yBorder, z1, x0 + w, yBorder, z0, x0, yBorder, z0, 0, 1, 0, 0.18F, 0.90F, 0.42F, pulse);
                    }
                    if (!p.isHole(gx + 1, gz)) {
                        drawTexQuad(vc, pose, x1 - w, yBorder, z1, x1, yBorder, z1, x1, yBorder, z0, x1 - w, yBorder, z0, 0, 1, 0, 0.18F, 0.90F, 0.42F, pulse);
                    }
                    if (!p.isHole(gx, gz - 1)) {
                        drawTexQuad(vc, pose, x0, yBorder, z0 + w, x1, yBorder, z0 + w, x1, yBorder, z0, x0, yBorder, z0, 0, 1, 0, 0.18F, 0.90F, 0.42F, pulse);
                    }
                    if (!p.isHole(gx, gz + 1)) {
                        drawTexQuad(vc, pose, x0, yBorder, z1, x1, yBorder, z1, x1, yBorder, z1 - w, x0, yBorder, z1 - w, 0, 1, 0, 0.18F, 0.90F, 0.42F, pulse);
                    }
                }
            }
        });
    }

    private static void renderAplastadosVfx(PoseStack poseStack, SubmitNodeCollector collector, PaginasMortalesSyncPayload p, Vec3 camPos) {
        long elapsed = PaginasMortalesClientManager.getElapsedMs();
        float expandT = Mth.clamp(elapsed / 200.0F, 0.0F, 1.0F);
        float invT = 1.0F - expandT;
        float expandEase = 1.0F - invT * invT * invT;
        float rx = Mth.lerp(expandEase, 0.35F, 0.96F);
        float rz = Mth.lerp(expandEase, 0.30F, 0.84F);
        float rIn = Mth.lerp(expandEase, 0.28F, 0.92F);
        float rOut = rIn + 0.14F;
        float ringAlpha = 0.85F * (1.0F - expandT * 0.45F);
        float baseAngle = elapsed * 0.0042F;
        float starSpin = elapsed * 0.25F;

        for (PaginasMortalesSyncPayload.Aplastado a : p.aplastados()) {
            if (a == null) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(a.x() - camPos.x, p.pageY() - camPos.y, a.z() - camPos.z);

            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
                int segs = 16;
                float y = 0.258F;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (Math.PI * 2.0D * i / segs);
                    float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
                    float x0 = Mth.cos(a0) * rx;
                    float z0 = Mth.sin(a0) * rz;
                    float x1 = Mth.cos(a1) * rx;
                    float z1 = Mth.sin(a1) * rz;
                    drawTexQuad(vc, pose, 0.0F, y, 0.0F, x1, y, z1, x0, y, z0, 0.0F, y, 0.0F, 0, 1, 0, 0.12F, 0.09F, 0.07F, 0.46F);
                }
            });

            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                int segs = 20;
                float y = 0.262F;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (Math.PI * 2.0D * i / segs);
                    float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                    drawColorQuad(vc, mat,
                            c0 * rIn, y, s0 * rIn,
                            c0 * rOut, y, s0 * rOut,
                            c1 * rOut, y, s1 * rOut,
                            c1 * rIn, y, s1 * rIn,
                            1.0F, 0.90F, 0.58F, ringAlpha);
                    drawColorQuad(vc, mat,
                            c1 * rIn, y, s1 * rIn,
                            c1 * rOut, y, s1 * rOut,
                            c0 * rOut, y, s0 * rOut,
                            c0 * rIn, y, s0 * rIn,
                            1.0F, 0.90F, 0.58F, ringAlpha);
                }
            });

            for (int i = 0; i < 4; i++) {
                float ang = baseAngle + i * ((float) Math.PI * 0.5F);
                float sx = Mth.cos(ang) * 0.62F;
                float sz = Mth.sin(ang) * 0.62F;
                float sy = 0.62F + Mth.sin(elapsed * 0.009F + i * 1.57F) * 0.07F;

                poseStack.pushPose();
                poseStack.translate(sx, sy, sz);
                poseStack.rotateDegrees(Axis.YP, starSpin + i * 90.0F);

                collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
                    drawEstrella3D(vc, pose, 0.21F, 0.082F, 0.062F, 1.0F, 0.90F, 0.14F, 0.98F);
                });
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawGlowDiamond(vc, mat, 0.095F, 0.095F, 1.0F, 1.0F, 0.95F, 0.96F);
                });
                poseStack.popPose();
            }

            poseStack.popPose();
        }
    }

    private static void drawEstrella3D(VertexConsumer vc, PoseStack.Pose pose, float arm, float mid, float thick, float r, float g, float b, float a) {
        drawTexQuad(vc, pose, -arm, 0.0F, 0.0F, 0.0F, mid, thick, arm, 0.0F, 0.0F, 0.0F, -mid, thick, 0, 0, 1, r, g, b, a);
        drawTexQuad(vc, pose, arm, 0.0F, 0.0F, 0.0F, mid, -thick, -arm, 0.0F, 0.0F, 0.0F, -mid, -thick, 0, 0, -1, r * 0.92F, g * 0.92F, b * 0.92F, a);
        drawTexQuad(vc, pose, 0.0F, -arm, 0.0F, thick, 0.0F, mid, 0.0F, arm, 0.0F, -thick, 0.0F, mid, 0, 0, 1, r, g * 0.96F, b * 0.72F, a);
        drawTexQuad(vc, pose, 0.0F, arm, 0.0F, thick, 0.0F, -mid, 0.0F, -arm, 0.0F, -thick, 0.0F, -mid, 0, 0, -1, r * 0.94F, g * 0.90F, b * 0.66F, a);
        drawTexQuad(vc, pose, 0.0F, 0.0F, -arm, mid, thick, 0.0F, 0.0F, 0.0F, arm, -mid, thick, 0.0F, 0, 1, 0, r, g * 0.98F, b * 0.80F, a);
        drawTexQuad(vc, pose, 0.0F, 0.0F, arm, mid, -thick, 0.0F, 0.0F, 0.0F, -arm, -mid, -thick, 0.0F, 0, -1, 0, r * 0.90F, g * 0.84F, b * 0.62F, a);
    }

    private static void drawGlowDiamond(VertexConsumer vc, Matrix4f mat, float w, float h, float r, float g, float b, float a) {
        drawColorQuad(vc, mat, 0.0F, h, 0.0F, w, 0.0F, 0.0F, 0.0F, -h, 0.0F, -w, 0.0F, 0.0F, r, g, b, a);
        drawColorQuad(vc, mat, 0.0F, h, 0.0F, -w, 0.0F, 0.0F, 0.0F, -h, 0.0F, w, 0.0F, 0.0F, r, g, b, a);
        drawColorQuad(vc, mat, 0.0F, h, 0.0F, 0.0F, 0.0F, w, 0.0F, -h, 0.0F, 0.0F, 0.0F, -w, r, g, b, a);
        drawColorQuad(vc, mat, 0.0F, h, 0.0F, 0.0F, 0.0F, -w, 0.0F, -h, 0.0F, 0.0F, 0.0F, w, r, g, b, a);
    }

    private static void drawDoubleQuadY(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float x1, float z0, float z1,
            float fy, float by,
            float r, float g, float b, float a
    ) {
        drawTexQuad(vc, pose, x0, fy, z1, x1, fy, z1, x1, fy, z0, x0, fy, z0, 0, 1, 0, r, g, b, a);
        drawTexQuad(vc, pose, x0, by, z0, x1, by, z0, x1, by, z1, x0, by, z1, 0, -1, 0, r * 0.94F, g * 0.94F, b * 0.94F, a);
    }

    private static void drawTexQuad(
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

    private static void drawColorQuad(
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

    private static void drawBeam(VertexConsumer vc, Matrix4f mat, float ax, float ay, float az, float bx, float by, float bz, float halfW, float r, float g, float b, float a) {
        Vector3f dir = new Vector3f(bx - ax, by - ay, bz - az);
        if (dir.lengthSquared() < 1.0E-6F) {
            return;
        }
        dir.normalize();
        Vector3f up = Math.abs(dir.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f side = new Vector3f(dir).cross(up).normalize().mul(halfW);
        Vector3f perp = new Vector3f(dir).cross(side).normalize().mul(halfW);

        drawColorQuad(vc, mat,
                ax - side.x, ay - side.y, az - side.z,
                ax + side.x, ay + side.y, az + side.z,
                bx + side.x, by + side.y, bz + side.z,
                bx - side.x, by - side.y, bz - side.z,
                r, g, b, a);
        drawColorQuad(vc, mat,
                ax - perp.x, ay - perp.y, az - perp.z,
                ax + perp.x, ay + perp.y, az + perp.z,
                bx + perp.x, by + perp.y, bz + perp.z,
                bx - perp.x, by - perp.y, bz - perp.z,
                r, g, b, a);
    }
}
