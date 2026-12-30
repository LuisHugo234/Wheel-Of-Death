package com.luishugomod01.client.oguh;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.network.TornadosAbismoSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Collection;

public final class TornadosAbismoWorldRenderer {

    private static final int RINGS = 26;
    private static final int SEGMENTS = 20;
    private static final int DEBRIS_COUNT = 22;
    private static final double MAX_RENDER_DIST_SQR = 260.0D * 260.0D;
    private static final float[] COS_TABLE = new float[SEGMENTS + 1];
    private static final float[] SIN_TABLE = new float[SEGMENTS + 1];

    static {
        for (int j = 0; j <= SEGMENTS; j++) {
            float a = Mth.TWO_PI * (j % SEGMENTS) / SEGMENTS;
            COS_TABLE[j] = Mth.cos(a);
            SIN_TABLE[j] = Mth.sin(a);
        }
    }

    private TornadosAbismoWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!TornadosAbismoClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || !mc.level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        float timeSec = (System.nanoTime() % 1_000_000_000_000L) * 1.0e-9f;
        Vec3 camPos = cameraState.pos;
        int fase = TornadosAbismoClientManager.getFase();
        if (fase == TornadosAbismoSyncPayload.FASE_TORMENTA || fase == TornadosAbismoSyncPayload.FASE_SELLANDO) {
            int bx = TornadosAbismoClientManager.getBunkerX();
            int bz = TornadosAbismoClientManager.getBunkerZ();
            double by = mc.level.hasChunk(bx >> 4, bz >> 4)
                    ? mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz)
                    : Math.max(mc.level.getSeaLevel(), Math.floor(camPos.y) - 6.0D);
            BunkerBeaconWorldRenderer.renderBeam(poseStack, collector, camPos, bx + 0.5D, by, bz + 0.5D, timeSec);
        }

        Collection<TornadosAbismoClientManager.ClientTornado> tornados = TornadosAbismoClientManager.getTornados();
        if (tornados.isEmpty()) {
            return;
        }

        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        for (TornadosAbismoClientManager.ClientTornado t : tornados) {
            double ix = Mth.lerp(partialTick, t.prevX, t.currX);
            double iy = Mth.lerp(partialTick, t.prevY, t.currY);
            double iz = Mth.lerp(partialTick, t.prevZ, t.currZ);
            double dx = ix - camPos.x;
            double dz = iz - camPos.z;
            if (dx * dx + dz * dz > MAX_RENDER_DIST_SQR) {
                continue;
            }
            float spin = Mth.lerp(partialTick, t.prevSpin, t.currSpin);
            float baseR = t.baseRadius;
            float height = t.height;
            int seed = t.id * 97 + 13;
            int debrisRgb = t.debrisRgb;
            float glow = t.lightningGlow;
            float intensity = TornadosAbismoClientManager.getSmoothIntensidad01();

            poseStack.pushPose();
            poseStack.translate(dx, iy - camPos.y, dz);

            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawFunnelCore(vc, mat, baseR, height, spin, timeSec, seed, glow);
                drawAshShroud(vc, mat, baseR, height, spin, timeSec, seed, glow);
                drawGroundDustSkirt(vc, mat, baseR, spin, timeSec, seed, debrisRgb);
                drawSupercellCloud(vc, mat, height, spin, timeSec, seed);
                drawDebrisCubes(vc, mat, baseR, height, spin, timeSec, seed, debrisRgb);
            });

            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawShearRibbons(vc, mat, baseR, height, spin, timeSec, seed, intensity);
                float pulseArc = Mth.sin(timeSec * 14.0f + seed * 1.7f) > 0.94f && intensity > 0.55f ? 0.55f : 0.0f;
                float arcStrength = Math.max(glow, pulseArc);
                if (arcStrength > 0.05f) {
                    drawInternalLightning(vc, mat, baseR, height, spin, timeSec, seed, arcStrength);
                }
            });

            poseStack.popPose();
        }
    }

    private static float spineX(float u, float t, int seed) {
        float anchor = Mth.clamp(u * 2.6f, 0.0f, 1.0f);
        float s1 = Mth.sin(u * 4.2f - t * 1.15f + seed * 0.17f) * (1.2f + 4.8f * u * (1.0f - 0.35f * u));
        float s2 = Mth.sin(u * 2.1f + t * 0.65f + seed * 0.31f) * (1.5f * u);
        return (s1 + s2) * anchor;
    }

    private static float spineZ(float u, float t, int seed) {
        float anchor = Mth.clamp(u * 2.6f, 0.0f, 1.0f);
        float s1 = Mth.cos(u * 3.7f - t * 1.05f + seed * 0.23f) * (1.2f + 4.4f * u * (1.0f - 0.35f * u));
        float s2 = Mth.cos(u * 1.9f - t * 0.55f + seed * 0.43f) * (1.4f * u);
        return (s1 + s2) * anchor;
    }

    private static float funnelRadius(float u, float baseR) {
        float baseFlare = u < 0.12f ? (1.0f - u / 0.12f) : 0.0f;
        float topCurve = (float) Math.pow(u, 2.35D);
        return baseR + 0.55f * baseFlare * baseFlare + 25.0f * topCurve;
    }

    private static void drawFunnelCore(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float height,
            float spin,
            float timeSec,
            int seed,
            float glow
    ) {
        float yMin = -1.5f;
        float span = height + 1.5f;
        for (int i = 0; i < RINGS; i++) {
            float u0 = (float) i / RINGS;
            float u1 = (float) (i + 1) / RINGS;
            float y0 = yMin + span * u0;
            float y1 = yMin + span * u1;
            float ox0 = spineX(u0, timeSec, seed);
            float oz0 = spineZ(u0, timeSec, seed);
            float ox1 = spineX(u1, timeSec, seed);
            float oz1 = spineZ(u1, timeSec, seed);
            float rBase0 = funnelRadius(u0, baseR);
            float rBase1 = funnelRadius(u1, baseR);

            float topFade0 = u0 > 0.90f ? (1.0f - (u0 - 0.90f) / 0.10f) : 1.0f;
            float topFade1 = u1 > 0.90f ? (1.0f - (u1 - 0.90f) / 0.10f) : 1.0f;

            for (int j = 0; j < SEGMENTS; j++) {
                float a0 = Mth.TWO_PI * j / SEGMENTS;
                float a1 = Mth.TWO_PI * (j + 1) / SEGMENTS;
                float c0 = COS_TABLE[j];
                float s0 = SIN_TABLE[j];
                float c1 = COS_TABLE[j + 1];
                float s1 = SIN_TABLE[j + 1];

                float wob00 = 1.0f + 0.055f * Mth.sin(a0 * 3.0f + y0 * 0.25f - spin * 3.6f);
                float wob01 = 1.0f + 0.055f * Mth.sin(a1 * 3.0f + y0 * 0.25f - spin * 3.6f);
                float wob11 = 1.0f + 0.055f * Mth.sin(a1 * 3.0f + y1 * 0.25f - spin * 3.6f);
                float wob10 = 1.0f + 0.055f * Mth.sin(a0 * 3.0f + y1 * 0.25f - spin * 3.6f);

                float b00 = 0.5f + 0.5f * Mth.sin(a0 * 3.0f + y0 * 0.35f - spin * 4.0f);
                float b01 = 0.5f + 0.5f * Mth.sin(a1 * 3.0f + y0 * 0.35f - spin * 4.0f);
                float b11 = 0.5f + 0.5f * Mth.sin(a1 * 3.0f + y1 * 0.35f - spin * 4.0f);
                float b10 = 0.5f + 0.5f * Mth.sin(a0 * 3.0f + y1 * 0.35f - spin * 4.0f);

                addCoreVertex(vc, mat, ox0 + c0 * rBase0 * wob00, y0, oz0 + s0 * rBase0 * wob00, b00, glow, topFade0);
                addCoreVertex(vc, mat, ox0 + c1 * rBase0 * wob01, y0, oz0 + s1 * rBase0 * wob01, b01, glow, topFade0);
                addCoreVertex(vc, mat, ox1 + c1 * rBase1 * wob11, y1, oz1 + s1 * rBase1 * wob11, b11, glow, topFade1);
                addCoreVertex(vc, mat, ox1 + c0 * rBase1 * wob10, y1, oz1 + s0 * rBase1 * wob10, b10, glow, topFade1);
            }
        }
    }

    private static void addCoreVertex(
            VertexConsumer vc,
            Matrix4f mat,
            float x,
            float y,
            float z,
            float band,
            float glow,
            float topFade
    ) {
        float r = Mth.lerp(band, 0.043f, 0.118f);
        float g = Mth.lerp(band, 0.035f, 0.094f);
        float b = Mth.lerp(band, 0.063f, 0.141f);
        if (glow > 0.01f) {
            float flash = glow * (0.20f + 0.80f * band * band);
            r = Mth.lerp(flash, r, 0.72f);
            g = Mth.lerp(flash, g, 0.16f);
            b = Mth.lerp(flash, b, 0.34f);
        }
        float a = Mth.lerp(band, 0.86f, 0.94f) * (0.55f + 0.45f * topFade);
        vc.addVertex(mat, x, y, z).setColor(r, g, b, a);
    }

    private static void drawAshShroud(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float height,
            float spin,
            float timeSec,
            int seed,
            float glow
    ) {
        float yMin = -1.2f;
        float span = height + 1.2f;
        for (int i = 0; i < RINGS; i++) {
            float u0 = (float) i / RINGS;
            float u1 = (float) (i + 1) / RINGS;
            float y0 = yMin + span * u0;
            float y1 = yMin + span * u1;
            float ox0 = spineX(u0, timeSec, seed);
            float oz0 = spineZ(u0, timeSec, seed);
            float ox1 = spineX(u1, timeSec, seed);
            float oz1 = spineZ(u1, timeSec, seed);
            float rBase0 = funnelRadius(u0, baseR) * 1.28f;
            float rBase1 = funnelRadius(u1, baseR) * 1.28f;
            float edgeFade0 = Mth.clamp((1.0f - u0) * 6.0f, 0.0f, 1.0f);
            float edgeFade1 = Mth.clamp((1.0f - u1) * 6.0f, 0.0f, 1.0f);

            for (int j = 0; j < SEGMENTS; j++) {
                float a0 = Mth.TWO_PI * j / SEGMENTS;
                float a1 = Mth.TWO_PI * (j + 1) / SEGMENTS;
                float c0 = COS_TABLE[j];
                float s0 = SIN_TABLE[j];
                float c1 = COS_TABLE[j + 1];
                float s1 = SIN_TABLE[j + 1];

                float sp00 = 0.5f + 0.5f * Mth.sin(a0 * 2.0f - y0 * 0.24f - spin * 3.1f + 1.3f);
                float sp01 = 0.5f + 0.5f * Mth.sin(a1 * 2.0f - y0 * 0.24f - spin * 3.1f + 1.3f);
                float sp11 = 0.5f + 0.5f * Mth.sin(a1 * 2.0f - y1 * 0.24f - spin * 3.1f + 1.3f);
                float sp10 = 0.5f + 0.5f * Mth.sin(a0 * 2.0f - y1 * 0.24f - spin * 3.1f + 1.3f);

                float rw00 = rBase0 * (0.94f + 0.14f * sp00);
                float rw01 = rBase0 * (0.94f + 0.14f * sp01);
                float rw11 = rBase1 * (0.94f + 0.14f * sp11);
                float rw10 = rBase1 * (0.94f + 0.14f * sp10);

                addShroudVertex(vc, mat, ox0 + c0 * rw00, y0, oz0 + s0 * rw00, sp00, glow, edgeFade0);
                addShroudVertex(vc, mat, ox0 + c1 * rw01, y0, oz0 + s1 * rw01, sp01, glow, edgeFade0);
                addShroudVertex(vc, mat, ox1 + c1 * rw11, y1, oz1 + s1 * rw11, sp11, glow, edgeFade1);
                addShroudVertex(vc, mat, ox1 + c0 * rw10, y1, oz1 + s0 * rw10, sp10, glow, edgeFade1);
            }
        }
    }

    private static void addShroudVertex(
            VertexConsumer vc,
            Matrix4f mat,
            float x,
            float y,
            float z,
            float spiral,
            float glow,
            float edgeFade
    ) {
        float r = Mth.lerp(spiral, 0.16f, 0.26f);
        float g = Mth.lerp(spiral, 0.14f, 0.22f);
        float b = Mth.lerp(spiral, 0.19f, 0.29f);
        if (glow > 0.01f) {
            float fl = glow * 0.35f * spiral;
            r = Mth.lerp(fl, r, 0.85f);
            g = Mth.lerp(fl, g, 0.22f);
            b = Mth.lerp(fl, b, 0.42f);
        }
        float a = Mth.lerp(spiral, 0.38f, 0.55f) * (0.35f + 0.65f * edgeFade);
        vc.addVertex(mat, x, y, z).setColor(r, g, b, a);
    }

    private static void drawGroundDustSkirt(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float spin,
            float timeSec,
            int seed,
            int debrisRgb
    ) {
        float dr = ((debrisRgb >> 16) & 255) / 255.0f;
        float dg = ((debrisRgb >> 8) & 255) / 255.0f;
        float db = (debrisRgb & 255) / 255.0f;

        float mr = Mth.lerp(0.45f, 0.16f, dr);
        float mg = Mth.lerp(0.45f, 0.14f, dg);
        float mb = Mth.lerp(0.45f, 0.17f, db);

        for (int layer = 0; layer < 2; layer++) {
            float y0 = layer == 0 ? -1.0f : 3.5f;
            float y1 = layer == 0 ? 7.5f : 14.0f;
            float r0 = (layer == 0 ? 10.5f : 13.5f) + baseR * 0.55f;
            float r1 = (layer == 0 ? 15.5f : 18.0f) + baseR * 0.45f;
            float rot = spin * (layer == 0 ? 2.4f : -1.9f) + layer * 1.1f;
            float ox1 = spineX(y1 / 75.0f, timeSec, seed);
            float oz1 = spineZ(y1 / 75.0f, timeSec, seed);
            float baseAlpha = layer == 0 ? 0.56f : 0.34f;

            for (int j = 0; j < SEGMENTS; j++) {
                float a0 = Mth.TWO_PI * j / SEGMENTS + rot;
                float a1 = Mth.TWO_PI * (j + 1) / SEGMENTS + rot;
                float c0 = Mth.cos(a0);
                float s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1);
                float s1 = Mth.sin(a1);
                float p0 = 0.72f + 0.28f * Mth.sin(a0 * 3.0f);
                float p1 = 0.72f + 0.28f * Mth.sin(a1 * 3.0f);

                vc.addVertex(mat, c0 * r0, y0, s0 * r0).setColor(mr, mg, mb, baseAlpha * p0);
                vc.addVertex(mat, c1 * r0, y0, s1 * r0).setColor(mr, mg, mb, baseAlpha * p1);
                vc.addVertex(mat, ox1 + c1 * r1, y1, oz1 + s1 * r1).setColor(mr * 0.75f, mg * 0.75f, mb * 0.75f, 0.0f);
                vc.addVertex(mat, ox1 + c0 * r1, y1, oz1 + s0 * r1).setColor(mr * 0.75f, mg * 0.75f, mb * 0.75f, 0.0f);
            }
        }
    }

    private static void drawSupercellCloud(
            VertexConsumer vc,
            Matrix4f mat,
            float height,
            float spin,
            float timeSec,
            int seed
    ) {
        float ox = spineX(1.0f, timeSec, seed);
        float oz = spineZ(1.0f, timeSec, seed);

        for (int band = 0; band < 3; band++) {
            float rIn = 10.0f + band * 13.0f;
            float rOut = 28.0f + band * 14.0f;
            float cy = height - 4.0f + band * 5.2f;
            float aIn = band == 0 ? 0.84f : (band == 1 ? 0.62f : 0.36f);
            float rot = spin * (band == 1 ? -0.32f : 0.24f) + band * 0.9f;

            for (int j = 0; j < SEGMENTS; j++) {
                float a0 = Mth.TWO_PI * j / SEGMENTS + rot;
                float a1 = Mth.TWO_PI * (j + 1) / SEGMENTS + rot;
                float c0 = Mth.cos(a0);
                float s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1);
                float s1 = Mth.sin(a1);
                float yW0 = Mth.sin(a0 * 3.0f + timeSec * 1.4f + band) * 1.6f;
                float yW1 = Mth.sin(a1 * 3.0f + timeSec * 1.4f + band) * 1.6f;

                vc.addVertex(mat, ox + c0 * rIn, cy + yW0, oz + s0 * rIn).setColor(0.071f, 0.055f, 0.094f, aIn);
                vc.addVertex(mat, ox + c1 * rIn, cy + yW1, oz + s1 * rIn).setColor(0.071f, 0.055f, 0.094f, aIn);
                vc.addVertex(mat, ox + c1 * rOut, cy + 2.8f + yW1, oz + s1 * rOut).setColor(0.055f, 0.043f, 0.078f, 0.0f);
                vc.addVertex(mat, ox + c0 * rOut, cy + 2.8f + yW0, oz + s0 * rOut).setColor(0.055f, 0.043f, 0.078f, 0.0f);
            }
        }
    }

    private static void drawShearRibbons(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float height,
            float spin,
            float timeSec,
            int seed,
            float intensity
    ) {
        int ribbons = 4;
        int steps = 22;
        float gain = 0.24f + 0.22f * intensity;
        for (int rb = 0; rb < ribbons; rb++) {
            float startAng = Mth.TWO_PI * rb / ribbons + spin * 2.1f;
            boolean crimson = (rb & 1) == 0;
            float cr = crimson ? 0.68f : 0.64f;
            float cg = crimson ? 0.12f : 0.60f;
            float cb = crimson ? 0.22f : 0.72f;

            for (int i = 0; i < steps; i++) {
                float u0 = (float) i / steps;
                float u1 = (float) (i + 1) / steps;
                float y0 = height * (0.04f + 0.88f * u0);
                float y1 = height * (0.04f + 0.88f * u1);
                float r0 = funnelRadius(u0, baseR) * 1.18f + 0.45f;
                float r1 = funnelRadius(u1, baseR) * 1.18f + 0.45f;
                float a0 = startAng + u0 * 9.5f;
                float a1 = startAng + u1 * 9.5f;
                float x0 = spineX(u0, timeSec, seed) + Mth.cos(a0) * r0;
                float z0 = spineZ(u0, timeSec, seed) + Mth.sin(a0) * r0;
                float x1 = spineX(u1, timeSec, seed) + Mth.cos(a1) * r1;
                float z1 = spineZ(u1, timeSec, seed) + Mth.sin(a1) * r1;
                float w0 = 0.35f + 0.75f * u0;
                float w1 = 0.35f + 0.75f * u1;
                float al0 = Mth.sin(u0 * Mth.PI) * gain;
                float al1 = Mth.sin(u1 * Mth.PI) * gain;

                vc.addVertex(mat, x0, y0 - w0, z0).setColor(cr, cg, cb, al0);
                vc.addVertex(mat, x0, y0 + w0, z0).setColor(cr, cg, cb, al0);
                vc.addVertex(mat, x1, y1 + w1, z1).setColor(cr, cg, cb, al1);
                vc.addVertex(mat, x1, y1 - w1, z1).setColor(cr, cg, cb, al1);
            }
        }
    }

    private static void drawInternalLightning(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float height,
            float spin,
            float timeSec,
            int seed,
            float strength
    ) {
        int arcs = strength > 0.65f ? 3 : 2;
        int steps = 10;
        int flickerFrame = (int) (timeSec * 16.0f);

        for (int arc = 0; arc < arcs; arc++) {
            float baseAngle = Mth.TWO_PI * arc / arcs + spin * 1.15f + (flickerFrame % 7) * 0.61f;
            float uPrev = 0.08f;
            float angPrev = baseAngle;
            float rPrev = funnelRadius(uPrev, baseR) * 1.12f;
            float px = spineX(uPrev, timeSec, seed) + Mth.cos(angPrev) * rPrev;
            float py = height * uPrev;
            float pz = spineZ(uPrev, timeSec, seed) + Mth.sin(angPrev) * rPrev;

            for (int s = 1; s <= steps; s++) {
                float u = 0.08f + (0.80f * s / steps);
                float hash = Mth.sin(s * 19.7f + arc * 43.3f + flickerFrame * 7.1f + seed);
                float ang = baseAngle + hash * 0.55f + u * 2.2f;
                float r = funnelRadius(u, baseR) * (1.06f + 0.16f * Math.abs(hash));
                float nx = spineX(u, timeSec, seed) + Mth.cos(ang) * r;
                float ny = height * u;
                float nz = spineZ(u, timeSec, seed) + Mth.sin(ang) * r;

                float hwHalo = 0.85f + 0.55f * u;
                float hwCore = 0.28f + 0.18f * u;
                drawBoltSegment(vc, mat, px, py, pz, nx, ny, nz, hwHalo, 1.0f, 0.165f, 0.294f, 0.72f * strength);
                drawBoltSegment(vc, mat, px, py, pz, nx, ny, nz, hwCore, 1.0f, 0.902f, 0.941f, 0.96f * strength);

                px = nx;
                py = ny;
                pz = nz;
            }
        }
    }

    private static void drawBoltSegment(
            VertexConsumer vc,
            Matrix4f mat,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float hw,
            float r,
            float g,
            float b,
            float a
    ) {
        vc.addVertex(mat, x0 - hw, y0, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x0 + hw, y0, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1 + hw, y1, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x1 - hw, y1, z1).setColor(r, g, b, a);

        vc.addVertex(mat, x0, y0, z0 - hw).setColor(r, g, b, a);
        vc.addVertex(mat, x0, y0, z0 + hw).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1 + hw).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1 - hw).setColor(r, g, b, a);
    }

    private static void drawDebrisCubes(
            VertexConsumer vc,
            Matrix4f mat,
            float baseR,
            float height,
            float spin,
            float timeSec,
            int seed,
            int debrisRgb
    ) {
        float dr = ((debrisRgb >> 16) & 255) / 255.0f;
        float dg = ((debrisRgb >> 8) & 255) / 255.0f;
        float db = (debrisRgb & 255) / 255.0f;

        for (int i = 0; i < DEBRIS_COUNT; i++) {
            float phase = ((float) i / DEBRIS_COUNT + spin * (0.045f + (i % 5) * 0.008f)) % 1.0f;
            float u = 0.03f + phase * 0.82f;
            float y = u * height;
            float orbitR = funnelRadius(u, baseR) * (1.26f + 0.34f * ((i * 37) % 11) / 10.0f);
            float ang = i * 2.39996f + spin * (1.55f + (i % 3) * 0.45f) + seed * 0.07f;
            float cx = spineX(u, timeSec, seed) + Mth.cos(ang) * orbitR;
            float cz = spineZ(u, timeSec, seed) + Mth.sin(ang) * orbitR;
            float half = 0.32f + ((i * 17) % 7) * 0.075f;

            float cr;
            float cg;
            float cb;
            int variant = i % 3;
            if (variant == 0) {
                cr = dr * 0.90f;
                cg = dg * 0.90f;
                cb = db * 0.90f;
            } else if (variant == 1) {
                cr = Mth.lerp(0.55f, dr, 0.32f);
                cg = Mth.lerp(0.55f, dg, 0.22f);
                cb = Mth.lerp(0.55f, db, 0.14f);
            } else {
                cr = Mth.lerp(0.60f, dr, 0.25f);
                cg = Mth.lerp(0.60f, dg, 0.26f);
                cb = Mth.lerp(0.60f, db, 0.29f);
            }
            float alpha = Mth.sin(phase * Mth.PI) * 0.92f;
            if (alpha <= 0.08f) {
                continue;
            }

            float rx = timeSec * (1.8f + (i % 4) * 0.6f) + i * 0.7f;
            float ry = timeSec * (2.3f + (i % 3) * 0.8f) + i * 1.1f;
            float rz = timeSec * (1.4f + (i % 5) * 0.4f) + i * 0.5f;
            drawRotatedCube(vc, mat, cx, y, cz, half, rx, ry, rz, cr, cg, cb, alpha);
        }
    }

    private static void drawRotatedCube(
            VertexConsumer vc,
            Matrix4f mat,
            float cx,
            float cy,
            float cz,
            float h,
            float rx,
            float ry,
            float rz,
            float r,
            float g,
            float b,
            float a
    ) {
        float sx = Mth.sin(rx), cxr = Mth.cos(rx);
        float sy = Mth.sin(ry), cyr = Mth.cos(ry);
        float sz = Mth.sin(rz), czr = Mth.cos(rz);

        float axX = cyr * czr;
        float axY = sx * sy * czr + cxr * sz;
        float axZ = -cxr * sy * czr + sx * sz;

        float ayX = -cyr * sz;
        float ayY = -sx * sy * sz + cxr * czr;
        float ayZ = cxr * sy * sz + sx * czr;

        float azX = sy;
        float azY = -sx * cyr;
        float azZ = cxr * cyr;

        float exX = axX * h, exY = axY * h, exZ = axZ * h;
        float eyX = ayX * h, eyY = ayY * h, eyZ = ayZ * h;
        float ezX = azX * h, ezY = azY * h, ezZ = azZ * h;

        float x000 = cx - exX - eyX - ezX, y000 = cy - exY - eyY - ezY, z000 = cz - exZ - eyZ - ezZ;
        float x100 = cx + exX - eyX - ezX, y100 = cy + exY - eyY - ezY, z100 = cz + exZ - eyZ - ezZ;
        float x110 = cx + exX + eyX - ezX, y110 = cy + exY + eyY - ezY, z110 = cz + exZ + eyZ - ezZ;
        float x010 = cx - exX + eyX - ezX, y010 = cy - exY + eyY - ezY, z010 = cz - exZ + eyZ - ezZ;
        float x001 = cx - exX - eyX + ezX, y001 = cy - exY - eyY + ezY, z001 = cz - exZ - eyZ + ezZ;
        float x101 = cx + exX - eyX + ezX, y101 = cy + exY - eyY + ezY, z101 = cz + exZ - eyZ + ezZ;
        float x111 = cx + exX + eyX + ezX, y111 = cy + exY + eyY + ezY, z111 = cz + exZ + eyZ + ezZ;
        float x011 = cx - exX + eyX + ezX, y011 = cy - exY + eyY + ezY, z011 = cz - exZ + eyZ + ezZ;

        addQuad(vc, mat, x010, y010, z010, x110, y110, z110, x111, y111, z111, x011, y011, z011, r, g, b, a);
        addQuad(vc, mat, x000, y000, z000, x001, y001, z001, x101, y101, z101, x100, y100, z100, r * 0.58f, g * 0.58f, b * 0.58f, a);
        addQuad(vc, mat, x001, y001, z001, x011, y011, z011, x111, y111, z111, x101, y101, z101, r * 0.84f, g * 0.84f, b * 0.84f, a);
        addQuad(vc, mat, x000, y000, z000, x100, y100, z100, x110, y110, z110, x010, y010, z010, r * 0.72f, g * 0.72f, b * 0.72f, a);
        addQuad(vc, mat, x100, y100, z100, x101, y101, z101, x111, y111, z111, x110, y110, z110, r * 0.90f, g * 0.90f, b * 0.90f, a);
        addQuad(vc, mat, x000, y000, z000, x010, y010, z010, x011, y011, z011, x001, y001, z001, r * 0.66f, g * 0.66f, b * 0.66f, a);
    }

    private static void addQuad(
            VertexConsumer vc,
            Matrix4f mat,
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
}
