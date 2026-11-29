package com.luishugomod01.client.vfx;

import com.luishugomod01.network.OndaSueloPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Renderizador 3D de ondas circulares expansivas en el suelo (mismo estilo luminoso
 * suave de Ritual de Revivir con RenderTypes.lightning(), parametrizable en radio y color).
 */
public final class GroundShockwaveWorldRenderer {

    private static final class ActiveWave {
        final String dimensionId;
        final double x;
        final double y;
        final double z;
        final float startRadius;
        final float maxRadius;
        final int durationMs;
        final float r;
        final float g;
        final float b;
        final long startTimeMs;

        ActiveWave(OndaSueloPayload payload) {
            this.dimensionId = payload.dimensionId();
            this.x = payload.x();
            this.y = payload.y();
            this.z = payload.z();
            this.startRadius = payload.startRadius();
            this.maxRadius = payload.maxRadius();
            this.durationMs = Math.max(150, payload.durationMs());
            int rgb = payload.rgbColor();
            this.r = ((rgb >> 16) & 0xFF) / 255.0f;
            this.g = ((rgb >> 8) & 0xFF) / 255.0f;
            this.b = (rgb & 0xFF) / 255.0f;
            this.startTimeMs = System.currentTimeMillis();
        }
    }

    private static final List<ActiveWave> ACTIVE_WAVES = new ArrayList<>();

    private GroundShockwaveWorldRenderer() {}

    public static void addWave(OndaSueloPayload payload) {
        if (ACTIVE_WAVES.size() > 32) {
            ACTIVE_WAVES.removeFirst();
        }
        ACTIVE_WAVES.add(new ActiveWave(payload));
    }

    public static void reset() {
        ACTIVE_WAVES.clear();
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (ACTIVE_WAVES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        String currentDim = mc.level.dimension().identifier().toString();
        Vec3 camPos = cameraState.pos;

        Iterator<ActiveWave> it = ACTIVE_WAVES.iterator();
        while (it.hasNext()) {
            ActiveWave w = it.next();
            long elapsed = now - w.startTimeMs;
            if (elapsed >= w.durationMs) {
                it.remove();
                continue;
            }
            if (elapsed < 0L || !w.dimensionId.equals(currentDim)) {
                continue;
            }

            double dx = w.x - camPos.x;
            double dy = (w.y + 0.16) - camPos.y;
            double dz = w.z - camPos.z;
            if (dx * dx + dz * dz > 160.0 * 160.0) {
                continue;
            }

            float t = (float) elapsed / (float) w.durationMs;
            float eased = 1.0f - (1.0f - t) * (1.0f - t);
            float outerR = Mth.lerp(eased, w.startRadius, w.maxRadius);
            float bandWidth = Mth.lerp(t, 2.2f, 0.75f);
            float innerR = Math.max(0.25f, outerR - bandWidth);
            float crestInR = Math.max(innerR, outerR - Mth.lerp(t, 0.38f, 0.18f));
            float featherOutR = outerR + 0.24f;

            float alpha = (1.0f - t) * (1.0f - t) * 0.78f;
            if (alpha <= 0.01f) {
                continue;
            }

            // Cresta brillante ligeramente aclarada en el borde frontal de la onda
            float crestR = Mth.lerp(0.45f, w.r, 1.0f);
            float crestG = Mth.lerp(0.45f, w.g, 1.0f);
            float crestB = Mth.lerp(0.45f, w.b, 1.0f);

            // Anillo secundario interior sutil (eco de impacto tipo Ritual de Revivir)
            float secOuterR = outerR * 0.68f;
            float secInnerR = Math.max(0.2f, secOuterR - bandWidth * 0.55f);
            float secAlpha = alpha * 0.36f;

            poseStack.pushPose();
            poseStack.translate(dx, dy, dz);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                int segs = 48;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

                    // 1. Estela interior suave (0 -> alpha)
                    emitRingBand(vc, mat, c0, s0, c1, s1,
                            innerR, crestInR,
                            w.r, w.g, w.b, 0.0f,
                            w.r, w.g, w.b, alpha * 0.85f);

                    // 2. Cresta frontal luminosa marcando el borde exacto de la onda
                    emitRingBand(vc, mat, c0, s0, c1, s1,
                            crestInR, outerR,
                            w.r, w.g, w.b, alpha * 0.85f,
                            crestR, crestG, crestB, alpha);

                    // 3. Difuminado exterior suave (alpha -> 0)
                    emitRingBand(vc, mat, c0, s0, c1, s1,
                            outerR, featherOutR,
                            crestR, crestG, crestB, alpha,
                            w.r, w.g, w.b, 0.0f);

                    // 4. Eco interior secundario
                    if (secOuterR > w.startRadius * 0.8f && secAlpha > 0.015f) {
                        emitRingBand(vc, mat, c0, s0, c1, s1,
                                secInnerR, secOuterR,
                                w.r, w.g, w.b, 0.0f,
                                w.r, w.g, w.b, secAlpha);
                    }
                }
            });
            poseStack.popPose();
        }
    }

    private static void emitRingBand(
            VertexConsumer vc,
            Matrix4f mat,
            float c0, float s0,
            float c1, float s1,
            float rIn, float rOut,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1
    ) {
        float ix0 = c0 * rIn, iz0 = s0 * rIn;
        float ox0 = c0 * rOut, oz0 = s0 * rOut;
        float ix1 = c1 * rIn, iz1 = s1 * rIn;
        float ox1 = c1 * rOut, oz1 = s1 * rOut;

        vc.addVertex(mat, ix0, 0.0f, iz0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, ox0, 0.0f, oz0).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ox1, 0.0f, oz1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ix1, 0.0f, iz1).setColor(r0, g0, b0, a0);

        vc.addVertex(mat, ix1, 0.0f, iz1).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, ox1, 0.0f, oz1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ox0, 0.0f, oz0).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ix0, 0.0f, iz0).setColor(r0, g0, b0, a0);
    }
}
