package com.luishugomod01.client.lugo;

import com.luishugomod01.network.SplashToonSyncPayload;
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

public final class SplashToonWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private SplashToonWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        SplashToonSyncPayload p = SplashToonClientManager.getPayload();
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
        long elapsed = SplashToonClientManager.getElapsedMs();
        float progress = SplashToonClientManager.getProgress();
        int fase = p.fase();

        if (fase == SplashToonSyncPayload.FASE_JUGANDO && p.powerUpActivo()) {
            renderPowerUpRodillo(poseStack, collector, p, camPos, elapsed);
        } else if (fase == SplashToonSyncPayload.FASE_REVELACION_GANADOR) {
            renderRevelacionGanador(poseStack, collector, p, camPos, progress);
        }
    }

    private static void renderPowerUpRodillo(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            SplashToonSyncPayload p,
            Vec3 camPos,
            long elapsed
    ) {
        double px = p.powerUpX() - camPos.x;
        double py = p.powerUpY() - camPos.y;
        double pz = p.powerUpZ() - camPos.z;
        if (px * px + pz * pz > 200.0D * 200.0D) {
            return;
        }

        float spin = (elapsed * 0.11F) % 360.0F;
        float bob = Mth.sin(elapsed * 0.0048F) * 0.22F;
        float pulse = 0.72F + 0.28F * Mth.sin(elapsed * 0.009F);

        poseStack.pushPose();
        poseStack.translate(px, py, pz);

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawBeam(vc, mat, 0.0F, 0.0F, 0.0F, 0.0F, 9.5F, 0.0F, 0.24F, 1.0F, 0.84F, 0.22F, 0.28F * pulse);
            drawBeam(vc, mat, 0.0F, 0.0F, 0.0F, 0.0F, 9.5F, 0.0F, 0.085F, 1.0F, 0.98F, 0.80F, 0.56F * pulse);
        });

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.08F, 0.0F);
        poseStack.rotateDegrees(Axis.YP, spin);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 1.05F, 1.28F, 28, 1.0F, 0.82F, 0.18F, 0.82F * pulse);
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.10F, 0.0F);
        poseStack.rotateDegrees(Axis.YP, -spin * 1.4F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawHorizRing(vc, pose.pose(), 0.70F, 0.82F, 24, 1.0F, 0.96F, 0.72F, 0.68F * pulse);
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.15F + bob, 0.0F);
        poseStack.rotateDegrees(Axis.YP, spin);
        poseStack.rotateDegrees(Axis.ZP, 22.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawSolidBox(vc, mat, -0.09F, -0.82F, -0.09F, 0.09F, -0.12F, 0.09F, 0.25F, 0.28F, 0.34F, 0.98F);
            drawSolidBox(vc, mat, -0.70F, -0.16F, -0.07F, 0.70F, -0.02F, 0.07F, 0.84F, 0.87F, 0.92F, 0.98F);
            drawSolidBox(vc, mat, -0.74F, -0.08F, -0.07F, -0.60F, 0.34F, 0.07F, 0.84F, 0.87F, 0.92F, 0.98F);
            drawSolidBox(vc, mat, 0.60F, -0.08F, -0.07F, 0.74F, 0.34F, 0.07F, 0.84F, 0.87F, 0.92F, 0.98F);
            drawSolidBox(vc, mat, -0.60F, 0.06F, -0.24F, 0.60F, 0.54F, 0.24F, 1.0F, 0.84F, 0.25F, 0.96F);
        });
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            drawWireBox(vc, pose.pose(), -0.62F, 0.04F, -0.26F, 0.62F, 0.56F, 0.26F, 0.03F, 1.0F, 0.98F, 0.82F, 0.90F * pulse);
        });
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderRevelacionGanador(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            SplashToonSyncPayload p,
            Vec3 camPos,
            float progress
    ) {
        double cx = p.arenaCenterX() - camPos.x;
        double cy = p.arenaCenterY() - camPos.y;
        double cz = p.arenaCenterZ() - camPos.z;
        if (cx * cx + cz * cz > 250.0D * 250.0D) {
            return;
        }

        float r;
        float g;
        float b;
        if (p.equipoGanador() == SplashToonSyncPayload.GANADOR_NARANJA) {
            r = 1.0F;
            g = 0.55F;
            b = 0.10F;
        } else if (p.equipoGanador() == SplashToonSyncPayload.GANADOR_CIAN) {
            r = 0.10F;
            g = 0.85F;
            b = 0.90F;
        } else {
            r = 1.0F;
            g = 0.84F;
            b = 0.12F;
        }

        float ep = SplashToonClientManager.easeOutCubic(progress);
        float radius1 = Mth.lerp(ep, 2.0F, 21.0F);
        float alpha1 = Mth.clamp((1.0F - progress * 0.65F) * 0.92F, 0.0F, 1.0F);

        float ep2 = SplashToonClientManager.easeOutCubic(Mth.clamp((progress - 0.14F) / 0.86F, 0.0F, 1.0F));
        float radius2 = Mth.lerp(ep2, 1.5F, 19.5F);
        float alpha2 = progress > 0.14F ? Mth.clamp((1.0F - progress * 0.60F) * 0.72F, 0.0F, 1.0F) : 0.0F;
        float borderAlpha = Mth.clamp((1.0F - progress * 0.45F) * 0.85F, 0.0F, 1.0F);

        poseStack.pushPose();
        poseStack.translate(cx, cy + 1.15D, cz);

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawHorizRing(vc, mat, radius1, radius1 + 0.95F, 48, r, g, b, alpha1);
            drawHorizRing(vc, mat, radius1 + 0.25F, radius1 + 0.55F, 48, 1.0F, 1.0F, 1.0F, alpha1 * 0.72F);
            if (alpha2 > 0.02F) {
                drawHorizRing(vc, mat, radius2, radius2 + 0.65F, 48, r, g, b, alpha2);
            }
            float edge = 17.0F;
            float borderY = 3.05F;
            float bw = 0.28F;
            drawBeam(vc, mat, -edge, borderY, -edge, edge, borderY, -edge, bw, r, g, b, borderAlpha);
            drawBeam(vc, mat, edge, borderY, -edge, edge, borderY, edge, bw, r, g, b, borderAlpha);
            drawBeam(vc, mat, edge, borderY, edge, -edge, borderY, edge, bw, r, g, b, borderAlpha);
            drawBeam(vc, mat, -edge, borderY, edge, -edge, borderY, -edge, bw, r, g, b, borderAlpha);
            float cw = 0.10F;
            drawBeam(vc, mat, -edge, borderY, -edge, edge, borderY, -edge, cw, 1.0F, 1.0F, 1.0F, borderAlpha * 0.78F);
            drawBeam(vc, mat, edge, borderY, -edge, edge, borderY, edge, cw, 1.0F, 1.0F, 1.0F, borderAlpha * 0.78F);
            drawBeam(vc, mat, edge, borderY, edge, -edge, borderY, edge, cw, 1.0F, 1.0F, 1.0F, borderAlpha * 0.78F);
            drawBeam(vc, mat, -edge, borderY, edge, -edge, borderY, -edge, cw, 1.0F, 1.0F, 1.0F, borderAlpha * 0.78F);
        });

        poseStack.popPose();
    }

    private static void drawSolidBox(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a) {
        drawTexQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawTexQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r, g, b, a);
        drawTexQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.90F, g * 0.90F, b * 0.90F, a);
        drawTexQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.90F, g * 0.90F, b * 0.90F, a);
        drawTexQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, Math.min(1.0F, r * 1.14F), Math.min(1.0F, g * 1.14F), Math.min(1.0F, b * 1.14F), a);
        drawTexQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.78F, g * 0.78F, b * 0.78F, a);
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
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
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
