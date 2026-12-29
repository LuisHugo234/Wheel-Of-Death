package com.luishugomod01.client.oguh;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

public final class CalizSangreWorldRenderer {

    private static final int TRAIL_SEGMENTS = 6;
    private static final double MAX_RENDER_DIST_SQR = 128.0 * 128.0;

    private CalizSangreWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        List<CalizSangreClientManager.BloodOrb> orbs = CalizSangreClientManager.getActiveOrbs();
        if (orbs.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        String currentDim = mc.level.dimension().identifier().toString();
        long now = System.currentTimeMillis();
        Vec3 camPos = cameraState.pos;

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (CalizSangreClientManager.BloodOrb orb : orbs) {
                if (!orb.dimensionId.equals(currentDim)) {
                    continue;
                }
                long elapsed = now - orb.startTimeMs;
                if (elapsed < 0L || elapsed >= orb.durationMs) {
                    continue;
                }
                double dx = orb.startX - camPos.x;
                double dz = orb.startZ - camPos.z;
                if (dx * dx + dz * dz > MAX_RENDER_DIST_SQR) {
                    continue;
                }
                float t = Mth.clamp((float) elapsed / (float) orb.durationMs, 0.0f, 1.0f);
                float alpha = Mth.sin(t * Mth.PI) * 0.92f;
                if (alpha <= 0.02f) {
                    continue;
                }

                float ox = evalX(orb, t) - (float) camPos.x;
                float oy = evalY(orb, t) - (float) camPos.y;
                float oz = evalZ(orb, t) - (float) camPos.z;
                float r = orb.scale * (1.0f - t * 0.45f);

                drawOctahedron(vc, mat, ox, oy, oz, r * 0.65f, 1.0f, 0.68f, 0.72f, alpha);
                drawOctahedron(vc, mat, ox, oy, oz, r * 1.35f, 0.92f, 0.08f, 0.18f, alpha * 0.55f);

                for (int s = 0; s < TRAIL_SEGMENTS; s++) {
                    float t0 = Math.max(0.0f, t - s * 0.032f);
                    float t1 = Math.max(0.0f, t - (s + 1) * 0.032f);
                    if (t0 <= t1 + 0.001f) {
                        continue;
                    }
                    float x0 = evalX(orb, t0) - (float) camPos.x;
                    float y0 = evalY(orb, t0) - (float) camPos.y;
                    float z0 = evalZ(orb, t0) - (float) camPos.z;
                    float x1 = evalX(orb, t1) - (float) camPos.x;
                    float y1 = evalY(orb, t1) - (float) camPos.y;
                    float z1 = evalZ(orb, t1) - (float) camPos.z;
                    float fade0 = (1.0f - (float) s / TRAIL_SEGMENTS) * alpha * 0.70f;
                    float fade1 = (1.0f - (float) (s + 1) / TRAIL_SEGMENTS) * alpha * 0.70f;
                    float w0 = r * 0.34f * (1.0f - (float) s / TRAIL_SEGMENTS);
                    float w1 = r * 0.24f * (1.0f - (float) (s + 1) / TRAIL_SEGMENTS);
                    drawRibbonSegment(vc, mat, x0, y0, z0, x1, y1, z1, w0, w1, fade0, fade1);
                }
            }
        });
    }

    private static float evalX(CalizSangreClientManager.BloodOrb orb, float t) {
        float rad = orb.radius * (1.0f - t * 0.62f);
        float ang = orb.angleOffset + t * orb.spinSpeed * 2.2f;
        return (float) orb.startX + Mth.cos(ang) * rad;
    }

    private static float evalY(CalizSangreClientManager.BloodOrb orb, float t) {
        float ease = t * (0.45f + 0.55f * t);
        return (float) orb.startY + ease * orb.height;
    }

    private static float evalZ(CalizSangreClientManager.BloodOrb orb, float t) {
        float rad = orb.radius * (1.0f - t * 0.62f);
        float ang = orb.angleOffset + t * orb.spinSpeed * 2.2f;
        return (float) orb.startZ + Mth.sin(ang) * rad;
    }

    private static void drawRibbonSegment(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float w0, float w1,
            float a0, float a1
    ) {
        vc.addVertex(mat, x0 - w0, y0, z0).setColor(0.95f, 0.10f, 0.20f, a0);
        vc.addVertex(mat, x0 + w0, y0, z0).setColor(0.95f, 0.10f, 0.20f, a0);
        vc.addVertex(mat, x1 + w1, y1, z1).setColor(0.60f, 0.03f, 0.10f, a1);
        vc.addVertex(mat, x1 - w1, y1, z1).setColor(0.60f, 0.03f, 0.10f, a1);

        vc.addVertex(mat, x0, y0, z0 - w0).setColor(0.95f, 0.10f, 0.20f, a0);
        vc.addVertex(mat, x0, y0, z0 + w0).setColor(0.95f, 0.10f, 0.20f, a0);
        vc.addVertex(mat, x1, y1, z1 + w1).setColor(0.60f, 0.03f, 0.10f, a1);
        vc.addVertex(mat, x1, y1, z1 - w1).setColor(0.60f, 0.03f, 0.10f, a1);
    }

    private static void drawOctahedron(
            VertexConsumer vc, Matrix4f mat,
            float cx, float cy, float cz,
            float r, float red, float g, float b, float a
    ) {
        drawFace(vc, mat, cx, cy + r, cz, cx + r, cy, cz, cx, cy, cz + r, red, g, b, a);
        drawFace(vc, mat, cx, cy + r, cz, cx, cy, cz + r, cx - r, cy, cz, red, g, b, a);
        drawFace(vc, mat, cx, cy + r, cz, cx - r, cy, cz, cx, cy, cz - r, red, g, b, a);
        drawFace(vc, mat, cx, cy + r, cz, cx, cy, cz - r, cx + r, cy, cz, red, g, b, a);

        drawFace(vc, mat, cx, cy - r, cz, cx, cy, cz + r, cx + r, cy, cz, red, g, b, a);
        drawFace(vc, mat, cx, cy - r, cz, cx - r, cy, cz, cx, cy, cz + r, red, g, b, a);
        drawFace(vc, mat, cx, cy - r, cz, cx, cy, cz - r, cx - r, cy, cz, red, g, b, a);
        drawFace(vc, mat, cx, cy - r, cz, cx + r, cy, cz, cx, cy, cz - r, red, g, b, a);
    }

    private static void drawFace(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
    }
}
