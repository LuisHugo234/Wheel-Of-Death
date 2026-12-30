package com.luishugomod01.client.oguh;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class BunkerBeaconWorldRenderer {

    private static final float MAX_BEAM_DIST = 165.0f;

    private BunkerBeaconWorldRenderer() {
    }

    public static void renderBeam(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            Vec3 camPos,
            double bunkerX,
            double bunkerY,
            double bunkerZ,
            float timeSec
    ) {
        double rawDx = bunkerX - camPos.x;
        double rawDy = bunkerY - camPos.y;
        double rawDz = bunkerZ - camPos.z;
        double horizDist = Math.sqrt(rawDx * rawDx + rawDz * rawDz);
        float scale = 1.0f;
        double bx = rawDx;
        double by = rawDy;
        double bz = rawDz;
        if (horizDist > MAX_BEAM_DIST && horizDist > 0.001D) {
            scale = (float) (MAX_BEAM_DIST / horizDist);
            bx = rawDx * scale;
            by = rawDy * scale;
            bz = rawDz * scale;
        }

        float pulse = 0.80f + 0.20f * Mth.sin(timeSec * 4.2f);
        float innerR = 0.55f * scale;
        float outerR = 1.45f * scale;
        float height = 140.0f * scale;

        poseStack.pushPose();
        poseStack.translate(bx, by, bz);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawCylinderColumn(vc, mat, innerR, height, 8, timeSec * 0.8f, 1.0f, 0.90f, 0.52f, 0.65f * pulse);
            drawCylinderColumn(vc, mat, outerR, height, 8, -timeSec * 0.5f, 1.0f, 0.56f, 0.16f, 0.28f * pulse);
        });
        poseStack.popPose();
    }

    private static void drawCylinderColumn(
            VertexConsumer vc,
            Matrix4f mat,
            float radius,
            float height,
            int sides,
            float spin,
            float r,
            float g,
            float b,
            float a
    ) {
        for (int i = 0; i < sides; i++) {
            float a0 = spin + Mth.TWO_PI * i / sides;
            float a1 = spin + Mth.TWO_PI * (i + 1) / sides;
            float x0 = Mth.cos(a0) * radius;
            float z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius;
            float z1 = Mth.sin(a1) * radius;

            vc.addVertex(mat, x0, 0.0f, z0).setColor(r, g, b, a);
            vc.addVertex(mat, x1, 0.0f, z1).setColor(r, g, b, a);
            vc.addVertex(mat, x1, height, z1).setColor(r, g, b, 0.0f);
            vc.addVertex(mat, x0, height, z0).setColor(r, g, b, 0.0f);
        }
    }
}
