package com.luishugomod01.client.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Random;

public final class SupernovaOguhWorldRenderer {

    private static final float STAR_SKY_DIST = 145.0f;
    private static final float STAR_ELEV_RAD = (float) Math.toRadians(40.0);
    private static final float MAX_BEAM_DIST = 165.0f;
    private static final float DISK_TILT_X = (float) Math.toRadians(16.0);
    private static final float DISK_TILT_Z = (float) Math.toRadians(-10.0);

    private static final RenderPipeline PIPELINE_SUPERNOVA_CORE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Ruleta_Hardcore.id("pipeline/supernova_oguh_core"))
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), true))
                    .withCull(false)
                    .build()
    );

    private static final RenderType SUPERNOVA_CORE_SOLID = RenderType.create(
            "ruleta_supernova_oguh_core",
            RenderSetup.builder(PIPELINE_SUPERNOVA_CORE)
                    .createRenderSetup()
    );

    private static final RenderPipeline PIPELINE_COSMIC_DOME_OPAQUE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Ruleta_Hardcore.id("pipeline/supernova_oguh_dome_opaque"))
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
                    .withCull(false)
                    .build()
    );

    private static final RenderType COSMIC_DOME_OPAQUE = RenderType.create(
            "ruleta_supernova_oguh_dome_opaque",
            RenderSetup.builder(PIPELINE_COSMIC_DOME_OPAQUE)
                    .createRenderSetup()
    );

    private static final int STAR_COUNT = 140;
    private static final float[] STAR_DIR_X = new float[STAR_COUNT];
    private static final float[] STAR_DIR_Y = new float[STAR_COUNT];
    private static final float[] STAR_DIR_Z = new float[STAR_COUNT];
    private static final float[] STAR_SIZE = new float[STAR_COUNT];
    private static final float[] STAR_BRIGHT = new float[STAR_COUNT];
    private static final float[] STAR_PHASE = new float[STAR_COUNT];

    private static final int SPARK_COUNT = 16;
    private static final float[] SPARK_AZ = new float[SPARK_COUNT];
    private static final float[] SPARK_PITCH = new float[SPARK_COUNT];
    private static final float[] SPARK_PHASE = new float[SPARK_COUNT];
    private static final float[] SPARK_SPEED = new float[SPARK_COUNT];

    private static final int RAY_COUNT = 12;
    private static final float[] RAY_ANGLE = new float[RAY_COUNT];
    private static final float[] RAY_LENGTH = new float[RAY_COUNT];
    private static final float[] RAY_WIDTH = new float[RAY_COUNT];
    private static final float[] RAY_PHASE = new float[RAY_COUNT];

    private static final int PROM_COUNT = 7;
    private static final float[] PROM_AZ = new float[PROM_COUNT];
    private static final float[] PROM_LAT = new float[PROM_COUNT];
    private static final float[] PROM_TILT = new float[PROM_COUNT];
    private static final float[] PROM_HEIGHT = new float[PROM_COUNT];
    private static final float[] PROM_SPAN = new float[PROM_COUNT];
    private static final float[] PROM_PHASE = new float[PROM_COUNT];

    private static final int SPIRAL_ARMS = 3;
    private static final float[] ARM_TILT_X = { 0.42f, -0.58f, 0.24f };
    private static final float[] ARM_TILT_Z = { -0.35f, 0.48f, 0.72f };
    private static final float[] ARM_OFFSET = { 0.0f, 2.094f, 4.188f };
    private static final float[] ARM_SPEED = { 0.46f, -0.38f, 0.54f };

    static {
        Random rnd = new Random(90210773L);
        for (int i = 0; i < STAR_COUNT; i++) {
            float az = rnd.nextFloat() * Mth.TWO_PI;
            float sinElev = 0.08f + rnd.nextFloat() * 0.90f;
            float elev = (float) Math.asin(sinElev);
            float ce = Mth.cos(elev);
            STAR_DIR_X[i] = ce * Mth.cos(az);
            STAR_DIR_Y[i] = sinElev;
            STAR_DIR_Z[i] = ce * Mth.sin(az);
            STAR_SIZE[i] = 0.42f + rnd.nextFloat() * 0.55f;
            STAR_BRIGHT[i] = 0.55f + rnd.nextFloat() * 0.45f;
            STAR_PHASE[i] = rnd.nextFloat() * Mth.TWO_PI;
        }
        for (int i = 0; i < SPARK_COUNT; i++) {
            SPARK_AZ[i] = rnd.nextFloat() * Mth.TWO_PI;
            SPARK_PITCH[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 1.05f;
            SPARK_PHASE[i] = rnd.nextFloat();
            SPARK_SPEED[i] = 0.55f + rnd.nextFloat() * 0.85f;
        }
        for (int i = 0; i < RAY_COUNT; i++) {
            float baseAng = Mth.TWO_PI * i / RAY_COUNT;
            RAY_ANGLE[i] = baseAng + (rnd.nextFloat() - 0.5f) * 0.28f;
            RAY_LENGTH[i] = (i % 3 == 0)
                    ? (4.1f + rnd.nextFloat() * 1.15f)
                    : (2.35f + rnd.nextFloat() * 1.35f);
            RAY_WIDTH[i] = (i % 3 == 0)
                    ? (0.20f + rnd.nextFloat() * 0.08f)
                    : (0.11f + rnd.nextFloat() * 0.07f);
            RAY_PHASE[i] = rnd.nextFloat() * Mth.TWO_PI;
        }
        for (int i = 0; i < PROM_COUNT; i++) {
            PROM_AZ[i] = Mth.TWO_PI * i / PROM_COUNT + (rnd.nextFloat() - 0.5f) * 0.35f;
            PROM_LAT[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 0.68f;
            PROM_TILT[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 1.15f;
            PROM_HEIGHT[i] = 1.30f + rnd.nextFloat() * 0.34f;
            PROM_SPAN[i] = 0.55f + rnd.nextFloat() * 0.42f;
            PROM_PHASE[i] = rnd.nextFloat() * Mth.TWO_PI;
        }
    }

    private SupernovaOguhWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!SupernovaOguhClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        String currentDim = mc.level.dimension().identifier().toString();
        if (!SupernovaOguhClientManager.getDimensionId().equals(currentDim)) {
            return;
        }

        Vec3 camPos = cameraState.pos;
        int fase = SupernovaOguhClientManager.getFase();
        int remTicks = SupernovaOguhClientManager.getTiempoRestanteTicks();
        float intensity = SupernovaOguhClientManager.getSmoothIntensidad01();
        float skyCover = SupernovaOguhClientManager.getSkyCover01();
        float appear = SupernovaOguhClientManager.getSupernovaAppear01();
        float detSec = SupernovaOguhClientManager.getDetonationElapsedSec();
        float disFade = SupernovaOguhClientManager.getDissipateFade01();
        float imp = SupernovaOguhClientManager.getImplosionProgress01();
        boolean imploding = SupernovaOguhClientManager.isImploding();
        float timeSec = (System.nanoTime() % 1_000_000_000_000L) * 1.0e-9f;

        if ((fase == SupernovaOguhSyncPayload.FASE_CRECIENDO || fase == SupernovaOguhSyncPayload.FASE_SELLANDO)
                && !SupernovaOguhClientManager.isCompuertaCerrada()) {
            renderBunkerBeam(poseStack, collector, camPos, timeSec);
        }

        if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO && disFade <= 0.004f) {
            return;
        }

        if (!SupernovaOguhClientManager.shouldOverrideSky() || skyCover <= 0.005f) {
            return;
        }

        float az = SupernovaOguhClientManager.getStarAzimuthRad();
        float ce = Mth.cos(STAR_ELEV_RAD);
        float starDirX = ce * Mth.cos(az);
        float starDirY = Mth.sin(STAR_ELEV_RAD);
        float starDirZ = ce * Mth.sin(az);

        float renderDistBlocks = mc.options.getEffectiveRenderDistance() * 16.0f;
        float domeRadius = Mth.clamp(renderDistBlocks * 1.12f, 190.0f, 340.0f);

        renderCosmicDomeAndStars(
                poseStack, collector, domeRadius, skyCover,
                intensity, fase, remTicks, detSec, disFade,
                starDirX, starDirY, starDirZ, timeSec
        );

        float sx = starDirX * STAR_SKY_DIST;
        float sy = starDirY * STAR_SKY_DIST;
        float sz = starDirZ * STAR_SKY_DIST;

        float expGrowth = (float) Math.pow(intensity, 1.35);
        float baseRadius = Mth.lerp(expGrowth, 17.0f, 44.0f);
        float appearScale = Mth.lerp(appear, 0.18f, 1.0f);
        float beatFreq = Mth.lerp(intensity, 1.8f, 6.2f);
        float beatWave = Mth.sin(timeSec * beatFreq) + 0.45f * Mth.sin(timeSec * beatFreq * 2.0f + 0.9f);
        float beatAmp = Mth.lerp(intensity, 0.025f, 0.075f);
        float pulse = 1.0f + beatAmp * beatWave;
        float coreRadius = baseRadius * pulse * appearScale;

        if (imploding) {
            float collapseEase = imp * imp * (3.0f - 2.0f * imp);
            float jitter = 1.0f + 0.06f * imp * Mth.sin(timeSec * 38.0f);
            coreRadius = Mth.lerp(collapseEase, 44.0f, 4.5f) * jitter;
        } else if (fase == SupernovaOguhSyncPayload.FASE_DETONACION || fase == SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            coreRadius = 0.0f;
        }

        final float stagePos = computeStagePosition(fase, intensity, remTicks, imploding, imp);
        boolean apocalyptic = (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO && remTicks <= 600)
                || fase == SupernovaOguhSyncPayload.FASE_SELLANDO;

        poseStack.pushPose();
        poseStack.translate(sx, sy, sz);

        if (coreRadius > 0.2f) {
            final float rSolid = coreRadius;
            final float appearGain = Mth.lerp(appear, 0.35f, 1.0f);
            collector.submitCustomGeometry(poseStack, SUPERNOVA_CORE_SOLID, (pose, vc) -> {
                drawLivingStellarCore(vc, pose.pose(), rSolid, 24, 36, stagePos, timeSec, appearGain);
            });
        }

        final float starR = coreRadius;
        final float toCamX = -starDirX;
        final float toCamY = -starDirY;
        final float toCamZ = -starDirZ;
        final float birthFlare = appear < 0.99f ? Mth.sin(appear * Mth.PI) : 0.0f;
        final boolean showSparks = apocalyptic && starR > 0.2f;

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            if (birthFlare > 0.01f) {
                drawCameraRadialHalo(vc, mat, toCamX, toCamY, toCamZ, 58.0f * (0.4f + 0.6f * appear),
                        1.0f, 0.88f, 0.66f, 0.52f * birthFlare);
            }

            if (starR > 0.2f) {
                float coronaPulse = 0.90f + 0.10f * beatWave;
                float visualScale = imploding ? Mth.lerp(imp, 1.0f, 0.55f) : 1.0f;

                float[] nebColor = evalNebulaColor(stagePos);
                float[] midColor = evalMidCoronaColor(stagePos);
                float[] innerColor = evalInnerGlowColor(stagePos);

                drawCameraRadialHalo(vc, mat, toCamX, toCamY, toCamZ, starR * 5.8f * visualScale,
                        nebColor[0], nebColor[1], nebColor[2], (0.20f + 0.16f * intensity) * appear * coronaPulse);
                drawCameraRadialHalo(vc, mat, toCamX, toCamY, toCamZ, starR * 3.2f * visualScale,
                        midColor[0], midColor[1], midColor[2], (0.34f + 0.22f * intensity) * appear * coronaPulse);
                drawCameraRadialHalo(vc, mat, toCamX, toCamY, toCamZ, starR * 1.8f * visualScale,
                        innerColor[0], innerColor[1], innerColor[2], (0.42f + 0.24f * intensity) * appear * coronaPulse);

                drawBoilingPhotosphere(vc, mat, starR * 1.06f, 20, 32,
                        toCamX, toCamY, toCamZ, stagePos, timeSec, appear, intensity);

                drawSolarProminences(vc, mat, starR, timeSec,
                        toCamX, toCamY, toCamZ, stagePos, appear, intensity);

                drawAsymmetricStarRays(vc, mat, starR * visualScale, timeSec,
                        toCamX, toCamY, toCamZ, stagePos, appear, intensity);

                drawSpiralPlasmaVortex(vc, mat, starR * visualScale, timeSec,
                        toCamX, toCamY, toCamZ, stagePos, appear, intensity, imploding, imp);

                if (showSparks) {
                    drawApocalypticSparks(vc, mat, starR, timeSec, toCamX, toCamY, toCamZ, appear);
                }

                if (imploding) {
                    float rRing1 = Mth.lerp(imp, 68.0f, 6.0f);
                    float rRing2 = Mth.lerp(imp * imp, 92.0f, 8.5f);
                    drawFlatTiltedRing(vc, mat, Math.max(1.5f, rRing1 - 2.6f), rRing1,
                            DISK_TILT_X, DISK_TILT_Z, timeSec * 1.8f, 0.72f, 0.94f, 1.0f, 0.70f * (0.4f + 0.6f * imp));
                    drawFlatTiltedRing(vc, mat, Math.max(2.0f, rRing2 - 3.2f), rRing2,
                            -DISK_TILT_X * 1.4f, DISK_TILT_Z * 1.2f, -timeSec * 2.2f, 0.95f, 0.98f, 1.0f, 0.55f * imp);
                }
            }

            if (fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
                float u = Mth.clamp(detSec / 15.0f, 0.0f, 1.0f);
                float easeOut = 1.0f - (float) Math.pow(1.0f - u, 3.0);
                float fadeFast = (1.0f - u) * (1.0f - u);
                float fadeMid = (1.0f - u) * (1.0f - u * 0.50f);

                float blastR = Mth.lerp(easeOut, 4.5f, 165.0f);
                drawSoftBlastSphere(vc, mat, blastR, 24, 40, toCamX, toCamY, toCamZ,
                        1.0f, Mth.lerp(u, 0.96f, 0.58f), Mth.lerp(u, 0.86f, 0.24f), 0.52f * fadeFast);

                float ringR1 = Mth.lerp(easeOut, 8.0f, 225.0f);
                float ringW1 = Mth.lerp(u, 14.0f, 26.0f);
                drawShockBandDoubleFade(vc, mat, Math.max(1.0f, ringR1 - ringW1), ringR1,
                        DISK_TILT_X, DISK_TILT_Z, timeSec * 0.45f,
                        1.0f, Mth.lerp(u, 0.96f, 0.72f), Mth.lerp(u, 0.82f, 0.24f), 0.82f * fadeMid, 64);

                float ringR2 = Mth.lerp(easeOut, 6.0f, 200.0f);
                float ringW2 = Mth.lerp(u, 11.0f, 22.0f);
                drawShockBandDoubleFade(vc, mat, Math.max(1.0f, ringR2 - ringW2), ringR2,
                        -DISK_TILT_X * 1.9f, -DISK_TILT_Z * 2.2f, -timeSec * 0.35f,
                        Mth.lerp(u, 0.55f, 0.95f), Mth.lerp(u, 0.92f, 0.18f), Mth.lerp(u, 1.0f, 0.38f), 0.72f * fadeMid, 64);

                float nebR = Mth.lerp((float) Math.pow(u, 0.72), 12.0f, 240.0f);
                drawSoftBlastSphere(vc, mat, nebR, 24, 40, toCamX, toCamY, toCamZ,
                        Mth.lerp(u, 0.95f, 0.72f), Mth.lerp(u, 0.24f, 0.14f), Mth.lerp(u, 0.34f, 0.52f), 0.34f * fadeMid);
            } else if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO && disFade > 0.01f) {
                float r = Mth.lerp(1.0f - disFade, 200.0f, 240.0f);
                drawSoftBlastSphere(vc, mat, r, 24, 40, toCamX, toCamY, toCamZ,
                        0.78f, 0.22f, 0.38f, 0.22f * disFade);
                drawShockBandDoubleFade(vc, mat, r * 0.88f, r * 1.02f,
                        DISK_TILT_X, DISK_TILT_Z, timeSec * 0.25f, 0.95f, 0.58f, 0.28f, 0.30f * disFade, 64);
            }
        });

        poseStack.popPose();
    }

    private static void renderCosmicDomeAndStars(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            float domeRadius,
            float skyCover,
            float intensity,
            int fase,
            int remTicks,
            float detSec,
            float disFade,
            float starDirX,
            float starDirY,
            float starDirZ,
            float timeSec
    ) {
        float horizonHeat = intensity;
        float detBloom = 0.0f;
        if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO) {
            horizonHeat = 1.0f;
        } else if (fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
            horizonHeat = 1.0f;
            float u = Mth.clamp(detSec / 15.0f, 0.0f, 1.0f);
            detBloom = (1.0f - u * 0.65f);
        } else if (fase == SupernovaOguhSyncPayload.FASE_DISIPANDO) {
            horizonHeat = disFade;
        }

        float starFade;
        if (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO) {
            starFade = remTicks <= 400 ? Mth.clamp(remTicks / 400.0f, 0.0f, 1.0f) : 1.0f;
        } else {
            starFade = 0.0f;
        }
        starFade *= skyCover;

        final float hHeat = horizonHeat;
        final float dBloom = detBloom;
        final float sFade = starFade;

        final boolean opaqueDome = skyCover >= 0.99f;
        final float aDome = opaqueDome ? 1.0f : Mth.clamp(skyCover, 0.0f, 1.0f);
        RenderType domeType = opaqueDome ? COSMIC_DOME_OPAQUE : ModVfxRenderTypes.translucentNoDepthWrite();

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, domeType, (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int stacks = 22;
            int slices = 40;
            for (int i = 0; i < stacks; i++) {
                float phi0 = (float) (-Math.PI * 0.14 + Math.PI * 0.64 * i / stacks);
                float phi1 = (float) (-Math.PI * 0.14 + Math.PI * 0.64 * (i + 1) / stacks);
                float cp0 = Mth.cos(phi0), sp0 = Mth.sin(phi0);
                float cp1 = Mth.cos(phi1), sp1 = Mth.sin(phi1);

                for (int j = 0; j < slices; j++) {
                    float th0 = Mth.TWO_PI * j / slices;
                    float th1 = Mth.TWO_PI * (j + 1) / slices;
                    float ct0 = Mth.cos(th0), st0 = Mth.sin(th0);
                    float ct1 = Mth.cos(th1), st1 = Mth.sin(th1);

                    float x00 = cp0 * ct0, y00 = sp0, z00 = cp0 * st0;
                    float x01 = cp0 * ct1, y01 = sp0, z01 = cp0 * st1;
                    float x11 = cp1 * ct1, y11 = sp1, z11 = cp1 * st1;
                    float x10 = cp1 * ct0, y10 = sp1, z10 = cp1 * st0;

                    float[] c00 = evalDomeColor(x00, y00, z00, starDirX, starDirY, starDirZ, hHeat, dBloom);
                    float[] c01 = evalDomeColor(x01, y01, z01, starDirX, starDirY, starDirZ, hHeat, dBloom);
                    float[] c11 = evalDomeColor(x11, y11, z11, starDirX, starDirY, starDirZ, hHeat, dBloom);
                    float[] c10 = evalDomeColor(x10, y10, z10, starDirX, starDirY, starDirZ, hHeat, dBloom);

                    vc.addVertex(mat, x00 * domeRadius, y00 * domeRadius, z00 * domeRadius).setColor(c00[0], c00[1], c00[2], aDome);
                    vc.addVertex(mat, x01 * domeRadius, y01 * domeRadius, z01 * domeRadius).setColor(c01[0], c01[1], c01[2], aDome);
                    vc.addVertex(mat, x11 * domeRadius, y11 * domeRadius, z11 * domeRadius).setColor(c11[0], c11[1], c11[2], aDome);
                    vc.addVertex(mat, x10 * domeRadius, y10 * domeRadius, z10 * domeRadius).setColor(c10[0], c10[1], c10[2], aDome);
                }
            }
        });

        if (sFade > 0.01f) {
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                float sr = domeRadius - 4.0f;
                for (int i = 0; i < STAR_COUNT; i++) {
                    float dx = STAR_DIR_X[i];
                    float dy = STAR_DIR_Y[i];
                    float dz = STAR_DIR_Z[i];
                    float dotStar = dx * starDirX + dy * starDirY + dz * starDirZ;
                    if (dotStar > 0.88f) {
                        continue;
                    }
                    float twinkle = 0.72f + 0.28f * Mth.sin(timeSec * 2.2f + STAR_PHASE[i]);
                    float a = STAR_BRIGHT[i] * twinkle * sFade;
                    float sz = STAR_SIZE[i];
                    float cx = dx * sr;
                    float cy = dy * sr;
                    float cz = dz * sr;

                    float rx = -dz;
                    float rz = dx;
                    float rLen = Mth.sqrt(rx * rx + rz * rz);
                    if (rLen < 0.001f) {
                        rx = 1.0f;
                        rz = 0.0f;
                    } else {
                        rx /= rLen;
                        rz /= rLen;
                    }
                    float ux = dy * rz;
                    float uy = dz * rx - dx * rz;
                    float uz = -dy * rx;

                    vc.addVertex(mat, cx - rx * sz - ux * sz, cy - uy * sz, cz - rz * sz - uz * sz).setColor(0.95f, 0.96f, 1.0f, a);
                    vc.addVertex(mat, cx + rx * sz - ux * sz, cy - uy * sz, cz + rz * sz - uz * sz).setColor(0.95f, 0.96f, 1.0f, a);
                    vc.addVertex(mat, cx + rx * sz + ux * sz, cy + uy * sz, cz + rz * sz + uz * sz).setColor(0.95f, 0.96f, 1.0f, a);
                    vc.addVertex(mat, cx - rx * sz + ux * sz, cy + uy * sz, cz - rz * sz + uz * sz).setColor(0.95f, 0.96f, 1.0f, a);
                }
            });
        }
        poseStack.popPose();
    }

    private static float[] evalDomeColor(
            float dx, float dy, float dz,
            float sdx, float sdy, float sdz,
            float heat, float detBloom
    ) {
        float y01 = Mth.clamp(dy, 0.0f, 1.0f);
        float zR = 5.0f / 255.0f, zG = 4.0f / 255.0f, zB = 15.0f / 255.0f;
        float mR = 22.0f / 255.0f, mG = 11.0f / 255.0f, mB = 46.0f / 255.0f;

        float hR = Mth.lerp(heat, 118.0f / 255.0f, 1.0f);
        float hG = Mth.lerp(heat, 42.0f / 255.0f, 196.0f / 255.0f);
        float hB = Mth.lerp(heat, 14.0f / 255.0f, 76.0f / 255.0f);

        float r;
        float g;
        float b;
        if (y01 < 0.42f) {
            float u = y01 / 0.42f;
            float e = u * (2.0f - u);
            r = Mth.lerp(e, hR, mR);
            g = Mth.lerp(e, hG, mG);
            b = Mth.lerp(e, hB, mB);
        } else {
            float u = (y01 - 0.42f) / 0.58f;
            r = Mth.lerp(u, mR, zR);
            g = Mth.lerp(u, mG, zG);
            b = Mth.lerp(u, mB, zB);
        }

        float dot = Mth.clamp(dx * sdx + dy * sdy + dz * sdz, 0.0f, 1.0f);
        float neb = (float) Math.pow(dot, 3.2) * (0.28f + 0.45f * heat + 0.35f * detBloom);
        float nebWide = (float) Math.pow(dot, 1.6) * (0.14f + 0.22f * heat);
        r = Mth.clamp(r + neb * 0.92f + nebWide * 0.42f, 0.0f, 1.0f);
        g = Mth.clamp(g + neb * 0.48f + nebWide * 0.14f, 0.0f, 1.0f);
        b = Mth.clamp(b + neb * 0.26f + nebWide * 0.34f, 0.0f, 1.0f);

        if (detBloom > 0.01f) {
            float bloom = detBloom * (0.18f + 0.36f * (float) Math.pow(dot, 2.0));
            r = Mth.lerp(bloom, r, 1.0f);
            g = Mth.lerp(bloom, g, 0.72f);
            b = Mth.lerp(bloom, b, 0.36f);
        }
        return new float[] { r, g, b };
    }

    private static void renderBunkerBeam(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            Vec3 camPos,
            float timeSec
    ) {
        double rawDx = SupernovaOguhClientManager.getBunkerX() - camPos.x;
        double rawDy = SupernovaOguhClientManager.getBunkerY() - camPos.y;
        double rawDz = SupernovaOguhClientManager.getBunkerZ() - camPos.z;
        double horizDist = Math.sqrt(rawDx * rawDx + rawDz * rawDz);
        float scale = 1.0f;
        double bx = rawDx;
        double by = rawDy;
        double bz = rawDz;
        if (horizDist > MAX_BEAM_DIST && horizDist > 0.001) {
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

    private static float computeStagePosition(int fase, float intensity, int remTicks, boolean imploding, float imp) {
        if (imploding) {
            return 2.0f + imp;
        }
        if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO) {
            return Mth.lerp(1.0f - Mth.clamp(remTicks / 160.0f, 0.0f, 1.0f), 1.80f, 2.0f);
        }
        float clamped = Mth.clamp(intensity, 0.0f, 1.0f);
        if (clamped <= 0.50f) {
            return Mth.lerp(clamped / 0.50f, 0.0f, 0.35f);
        }
        if (clamped <= 0.86f) {
            return Mth.lerp((clamped - 0.50f) / 0.36f, 0.35f, 1.35f);
        }
        return Mth.lerp((clamped - 0.86f) / 0.14f, 1.35f, 2.0f);
    }

    private static float evalTurbulence3D(float nx, float ny, float nz, float timeSec, float spinRate) {
        float angY = timeSec * spinRate;
        float cy = Mth.cos(angY);
        float sy = Mth.sin(angY);
        float rx = nx * cy - nz * sy;
        float rz = nx * sy + nz * cy;
        float angX = timeSec * spinRate * 0.45f;
        float cx = Mth.cos(angX);
        float sx = Mth.sin(angX);
        float ry = ny * cx - rz * sx;
        float rz2 = ny * sx + rz * cx;

        float o1 = Mth.sin(rx * 3.1f + timeSec * 0.85f)
                * Mth.cos(ry * 3.1f - timeSec * 0.62f)
                * Mth.sin(rz2 * 3.1f + timeSec * 0.74f);
        float o2 = Mth.sin(ry * 6.7f + rz2 * 4.2f - timeSec * 1.45f)
                * Mth.cos(rx * 6.7f - ry * 3.5f + timeSec * 1.18f);
        float o3 = Mth.sin(rz2 * 13.3f - rx * 7.8f + timeSec * 2.35f)
                * Mth.cos(ry * 13.3f + rx * 8.1f - timeSec * 1.95f);

        float val = 0.50f + 0.28f * o1 + 0.16f * o2 + 0.08f * o3;
        return Mth.clamp(val, 0.0f, 1.0f);
    }

    private static float[] evalCoreVertexColor(float nx, float ny, float nz, float stagePos, float timeSec, float gain) {
        float spinRate = 0.10f + 0.08f * Math.min(stagePos, 2.5f);
        float n = evalTurbulence3D(nx, ny, nz, timeSec, spinRate);
        float ridge = 1.0f - Math.abs(n * 2.0f - 1.0f);
        float veins = ridge * ridge * ridge;
        float spot = Mth.clamp((0.36f - n) / 0.36f, 0.0f, 1.0f);

        float r1 = Mth.lerp(n, 0.608f, 1.0f);
        float g1 = Mth.lerp(n, 0.067f, 0.306f);
        float b1 = Mth.lerp(n, 0.118f, 0.0f);
        r1 = Mth.lerp(veins, r1, 1.0f);
        g1 = Mth.lerp(veins, g1, 0.820f);
        b1 = Mth.lerp(veins, b1, 0.400f);
        r1 *= (1.0f - 0.32f * spot);
        g1 *= (1.0f - 0.48f * spot);
        b1 *= (1.0f - 0.42f * spot);

        float r2 = Mth.lerp(n, 1.0f, 1.0f);
        float g2 = Mth.lerp(n, 0.549f, 0.945f);
        float b2 = Mth.lerp(n, 0.102f, 0.659f);
        float hot2 = veins * 0.85f + Mth.clamp((n - 0.72f) / 0.28f, 0.0f, 1.0f) * 0.55f;
        hot2 = Mth.clamp(hot2, 0.0f, 1.0f);
        r2 = Mth.lerp(hot2, r2, 1.0f);
        g2 = Mth.lerp(hot2, g2, 0.990f);
        b2 = Mth.lerp(hot2, b2, 0.860f);
        r2 *= (1.0f - 0.18f * spot);
        g2 *= (1.0f - 0.28f * spot);
        b2 *= (1.0f - 0.34f * spot);

        float r3 = Mth.lerp(n, 1.0f, 0.910f);
        float g3 = Mth.lerp(n, 0.920f, 0.984f);
        float b3 = Mth.lerp(n, 0.660f, 1.0f);
        float arc = Mth.clamp(veins * 1.15f + (stagePos > 2.0f ? (stagePos - 2.0f) * 0.55f : 0.0f), 0.0f, 1.0f);
        r3 = Mth.lerp(arc, r3, 0.910f);
        g3 = Mth.lerp(arc, g3, 0.984f);
        b3 = Mth.lerp(arc, b3, 1.0f);

        float r;
        float g;
        float b;
        if (stagePos <= 1.0f) {
            float t = Mth.clamp(stagePos, 0.0f, 1.0f);
            r = Mth.lerp(t, r1, r2);
            g = Mth.lerp(t, g1, g2);
            b = Mth.lerp(t, b1, b2);
        } else {
            float t = Mth.clamp(stagePos - 1.0f, 0.0f, 1.0f);
            r = Mth.lerp(t, r2, r3);
            g = Mth.lerp(t, g2, g3);
            b = Mth.lerp(t, b2, b3);
        }
        return new float[] { Mth.clamp(r * gain, 0.0f, 1.0f), Mth.clamp(g * gain, 0.0f, 1.0f), Mth.clamp(b * gain, 0.0f, 1.0f) };
    }

    private static float[] evalInnerGlowColor(float stagePos) {
        if (stagePos <= 1.0f) {
            float t = Mth.clamp(stagePos, 0.0f, 1.0f);
            return new float[] { 1.0f, Mth.lerp(t, 0.66f, 0.94f), Mth.lerp(t, 0.24f, 0.62f) };
        }
        float t = Mth.clamp(stagePos - 1.0f, 0.0f, 1.0f);
        return new float[] { Mth.lerp(t, 1.0f, 0.91f), Mth.lerp(t, 0.94f, 0.98f), Mth.lerp(t, 0.62f, 1.0f) };
    }

    private static float[] evalMidCoronaColor(float stagePos) {
        if (stagePos <= 1.0f) {
            float t = Mth.clamp(stagePos, 0.0f, 1.0f);
            return new float[] { 1.0f, Mth.lerp(t, 0.30f, 0.56f), Mth.lerp(t, 0.12f, 0.16f) };
        }
        float t = Mth.clamp(stagePos - 1.0f, 0.0f, 1.0f);
        return new float[] { Mth.lerp(t, 1.0f, 0.72f), Mth.lerp(t, 0.56f, 0.88f), Mth.lerp(t, 0.16f, 1.0f) };
    }

    private static float[] evalNebulaColor(float stagePos) {
        if (stagePos <= 1.0f) {
            float t = Mth.clamp(stagePos, 0.0f, 1.0f);
            return new float[] { Mth.lerp(t, 0.74f, 0.88f), Mth.lerp(t, 0.12f, 0.22f), Mth.lerp(t, 0.38f, 0.30f) };
        }
        float t = Mth.clamp(stagePos - 1.0f, 0.0f, 1.0f);
        return new float[] { Mth.lerp(t, 0.88f, 0.48f), Mth.lerp(t, 0.22f, 0.42f), Mth.lerp(t, 0.30f, 0.92f) };
    }

    private static void drawLivingStellarCore(
            VertexConsumer vc,
            Matrix4f mat,
            float radius,
            int stacks,
            int slices,
            float stagePos,
            float timeSec,
            float gain
    ) {
        float[] nxs = new float[slices + 1];
        float[] nzs = new float[slices + 1];
        for (int j = 0; j <= slices; j++) {
            float th = Mth.TWO_PI * (j % slices) / slices;
            nxs[j] = Mth.cos(th);
            nzs[j] = Mth.sin(th);
        }

        for (int i = 0; i < stacks; i++) {
            boolean southPole = (i == 0);
            boolean northPole = (i + 1 == stacks);
            float phi0 = (float) (-Math.PI * 0.5 + Math.PI * i / stacks);
            float phi1 = (float) (-Math.PI * 0.5 + Math.PI * (i + 1) / stacks);
            float cp0 = southPole ? 0.0f : Mth.cos(phi0);
            float sp0 = southPole ? -1.0f : Mth.sin(phi0);
            float cp1 = northPole ? 0.0f : Mth.cos(phi1);
            float sp1 = northPole ? 1.0f : Mth.sin(phi1);

            for (int j = 0; j < slices; j++) {
                float x00 = southPole ? 0.0f : cp0 * nxs[j];
                float y00 = sp0;
                float z00 = southPole ? 0.0f : cp0 * nzs[j];

                float x10 = northPole ? 0.0f : cp1 * nxs[j];
                float y10 = sp1;
                float z10 = northPole ? 0.0f : cp1 * nzs[j];

                float x11 = northPole ? 0.0f : cp1 * nxs[j + 1];
                float y11 = sp1;
                float z11 = northPole ? 0.0f : cp1 * nzs[j + 1];

                float x01 = southPole ? 0.0f : cp0 * nxs[j + 1];
                float y01 = sp0;
                float z01 = southPole ? 0.0f : cp0 * nzs[j + 1];

                float[] c00 = evalCoreVertexColor(x00, y00, z00, stagePos, timeSec, gain);
                float[] c10 = evalCoreVertexColor(x10, y10, z10, stagePos, timeSec, gain);
                float[] c11 = evalCoreVertexColor(x11, y11, z11, stagePos, timeSec, gain);
                float[] c01 = evalCoreVertexColor(x01, y01, z01, stagePos, timeSec, gain);

                vc.addVertex(mat, x00 * radius, y00 * radius, z00 * radius).setColor(c00[0], c00[1], c00[2], 1.0f);
                vc.addVertex(mat, x10 * radius, y10 * radius, z10 * radius).setColor(c10[0], c10[1], c10[2], 1.0f);
                vc.addVertex(mat, x11 * radius, y11 * radius, z11 * radius).setColor(c11[0], c11[1], c11[2], 1.0f);
                vc.addVertex(mat, x01 * radius, y01 * radius, z01 * radius).setColor(c01[0], c01[1], c01[2], 1.0f);
            }
        }
    }

    private static void drawBoilingPhotosphere(
            VertexConsumer vc,
            Matrix4f mat,
            float baseRadius,
            int stacks,
            int slices,
            float toCamX,
            float toCamY,
            float toCamZ,
            float stagePos,
            float timeSec,
            float appear,
            float intensity
    ) {
        float[] col = evalInnerGlowColor(stagePos);
        float baseAlpha = Mth.lerp(intensity, 0.30f, 0.48f) * appear;
        float[] cxs = new float[slices + 1];
        float[] czs = new float[slices + 1];
        for (int j = 0; j <= slices; j++) {
            float th = Mth.TWO_PI * (j % slices) / slices;
            cxs[j] = Mth.cos(th);
            czs[j] = Mth.sin(th);
        }

        for (int i = 0; i < stacks; i++) {
            boolean southPole = (i == 0);
            boolean northPole = (i + 1 == stacks);
            float phi0 = (float) (-Math.PI * 0.5 + Math.PI * i / stacks);
            float phi1 = (float) (-Math.PI * 0.5 + Math.PI * (i + 1) / stacks);
            float cp0 = southPole ? 0.0f : Mth.cos(phi0);
            float sp0 = southPole ? -1.0f : Mth.sin(phi0);
            float cp1 = northPole ? 0.0f : Mth.cos(phi1);
            float sp1 = northPole ? 1.0f : Mth.sin(phi1);

            for (int j = 0; j < slices; j++) {
                float x00 = southPole ? 0.0f : cp0 * cxs[j];
                float y00 = sp0;
                float z00 = southPole ? 0.0f : cp0 * czs[j];

                float x10 = northPole ? 0.0f : cp1 * cxs[j];
                float y10 = sp1;
                float z10 = northPole ? 0.0f : cp1 * czs[j];

                float x11 = northPole ? 0.0f : cp1 * cxs[j + 1];
                float y11 = sp1;
                float z11 = northPole ? 0.0f : cp1 * czs[j + 1];

                float x01 = southPole ? 0.0f : cp0 * cxs[j + 1];
                float y01 = sp0;
                float z01 = southPole ? 0.0f : cp0 * czs[j + 1];

                float w00 = evalTurbulence3D(x00, y00, z00, -timeSec * 1.15f, 0.22f) * 2.0f - 1.0f;
                float w10 = evalTurbulence3D(x10, y10, z10, -timeSec * 1.15f, 0.22f) * 2.0f - 1.0f;
                float w11 = evalTurbulence3D(x11, y11, z11, -timeSec * 1.15f, 0.22f) * 2.0f - 1.0f;
                float w01 = evalTurbulence3D(x01, y01, z01, -timeSec * 1.15f, 0.22f) * 2.0f - 1.0f;

                float r00 = baseRadius * (1.0f + 0.055f * w00);
                float r10 = baseRadius * (1.0f + 0.055f * w10);
                float r11 = baseRadius * (1.0f + 0.055f * w11);
                float r01 = baseRadius * (1.0f + 0.055f * w01);

                float a00 = evalPhotosphereAlpha(x00, y00, z00, toCamX, toCamY, toCamZ, baseAlpha);
                float a10 = evalPhotosphereAlpha(x10, y10, z10, toCamX, toCamY, toCamZ, baseAlpha);
                float a11 = evalPhotosphereAlpha(x11, y11, z11, toCamX, toCamY, toCamZ, baseAlpha);
                float a01 = evalPhotosphereAlpha(x01, y01, z01, toCamX, toCamY, toCamZ, baseAlpha);

                vc.addVertex(mat, x00 * r00, y00 * r00, z00 * r00).setColor(col[0], col[1], col[2], a00);
                vc.addVertex(mat, x10 * r10, y10 * r10, z10 * r10).setColor(col[0], col[1], col[2], a10);
                vc.addVertex(mat, x11 * r11, y11 * r11, z11 * r11).setColor(col[0], col[1], col[2], a11);
                vc.addVertex(mat, x01 * r01, y01 * r01, z01 * r01).setColor(col[0], col[1], col[2], a01);
            }
        }
    }

    private static float evalPhotosphereAlpha(
            float nx, float ny, float nz,
            float toCamX, float toCamY, float toCamZ,
            float baseAlpha
    ) {
        float absDot = Math.abs(nx * toCamX + ny * toCamY + nz * toCamZ);
        float rim = 1.0f - absDot;
        float weight = 0.22f + 0.78f * rim * Mth.sqrt(rim);
        return baseAlpha * weight;
    }

    private static void drawSolarProminences(
            VertexConsumer vc,
            Matrix4f mat,
            float starR,
            float timeSec,
            float toCamX,
            float toCamY,
            float toCamZ,
            float stagePos,
            float appear,
            float intensity
    ) {
        float[] baseCol = evalInnerGlowColor(stagePos);
        float[] tipCol = evalMidCoronaColor(stagePos);
        float spinY = timeSec * 0.14f;
        float cySpin = Mth.cos(spinY);
        float sySpin = Mth.sin(spinY);
        int segs = 14;
        float alphaBase = Mth.lerp(intensity, 0.48f, 0.72f) * appear;

        for (int p = 0; p < PROM_COUNT; p++) {
            float az = PROM_AZ[p];
            float lat = PROM_LAT[p];
            float cLat = Mth.cos(lat);
            float n0x = cLat * Mth.cos(az);
            float n0y = Mth.sin(lat);
            float n0z = cLat * Mth.sin(az);

            float nx = n0x * cySpin - n0z * sySpin;
            float ny = n0y;
            float nz = n0x * sySpin + n0z * cySpin;

            float tx = -nz;
            float ty = 0.0f;
            float tz = nx;
            float tLen = Mth.sqrt(tx * tx + tz * tz);
            if (tLen < 0.001f) {
                tx = 1.0f;
                tz = 0.0f;
            } else {
                tx /= tLen;
                tz /= tLen;
            }
            float bx = ny * tz - nz * ty;
            float by = nz * tx - nx * tz;
            float bz = nx * ty - ny * tx;

            float ct = Mth.cos(PROM_TILT[p]);
            float st = Mth.sin(PROM_TILT[p]);
            float dx = tx * ct + bx * st;
            float dy = ty * ct + by * st;
            float dz = tz * ct + bz * st;

            float breathe = 0.90f + 0.10f * Mth.sin(timeSec * 2.1f + PROM_PHASE[p]);
            float peakMul = PROM_HEIGHT[p] * breathe;
            float halfSpan = PROM_SPAN[p];

            float[] px = new float[segs + 1];
            float[] py = new float[segs + 1];
            float[] pz = new float[segs + 1];
            float[] hw = new float[segs + 1];
            float[] al = new float[segs + 1];

            for (int i = 0; i <= segs; i++) {
                float u = (float) i / segs;
                float ang = (u * 2.0f - 1.0f) * halfSpan;
                float arch = Mth.sin(u * Mth.PI);
                float r = starR * Mth.lerp(arch, 0.94f, peakMul);
                float ca = Mth.cos(ang);
                float sa = Mth.sin(ang);
                px[i] = (nx * ca + dx * sa) * r;
                py[i] = (ny * ca + dy * sa) * r;
                pz[i] = (nz * ca + dz * sa) * r;
                hw[i] = starR * Mth.lerp(arch, 0.13f, 0.045f);
                al[i] = alphaBase * Mth.lerp(arch, 0.95f, 0.08f) * (1.0f - 0.88f * arch * arch);
            }

            for (int i = 0; i < segs; i++) {
                float u0 = (float) i / segs;
                float u1 = (float) (i + 1) / segs;
                float a0 = Mth.sin(u0 * Mth.PI);
                float a1 = Mth.sin(u1 * Mth.PI);
                float sx = px[i + 1] - px[i];
                float sy = py[i + 1] - py[i];
                float sz = pz[i + 1] - pz[i];

                float wx = sy * toCamZ - sz * toCamY;
                float wy = sz * toCamX - sx * toCamZ;
                float wz = sx * toCamY - sy * toCamX;
                float wLen = Mth.sqrt(wx * wx + wy * wy + wz * wz);
                if (wLen < 0.0001f) {
                    continue;
                }
                wx /= wLen;
                wy /= wLen;
                wz /= wLen;

                float r0 = Mth.lerp(a0, baseCol[0], tipCol[0]);
                float g0 = Mth.lerp(a0, baseCol[1], tipCol[1]);
                float b0 = Mth.lerp(a0, baseCol[2], tipCol[2]);
                float r1 = Mth.lerp(a1, baseCol[0], tipCol[0]);
                float g1 = Mth.lerp(a1, baseCol[1], tipCol[1]);
                float b1 = Mth.lerp(a1, baseCol[2], tipCol[2]);

                vc.addVertex(mat, px[i] - wx * hw[i], py[i] - wy * hw[i], pz[i] - wz * hw[i]).setColor(r0, g0, b0, 0.0f);
                vc.addVertex(mat, px[i] + wx * hw[i], py[i] + wy * hw[i], pz[i] + wz * hw[i]).setColor(r0, g0, b0, al[i]);
                vc.addVertex(mat, px[i + 1] + wx * hw[i + 1], py[i + 1] + wy * hw[i + 1], pz[i + 1] + wz * hw[i + 1]).setColor(r1, g1, b1, al[i + 1]);
                vc.addVertex(mat, px[i + 1] - wx * hw[i + 1], py[i + 1] - wy * hw[i + 1], pz[i + 1] - wz * hw[i + 1]).setColor(r1, g1, b1, 0.0f);

                vc.addVertex(mat, px[i] + wx * hw[i], py[i] + wy * hw[i], pz[i] + wz * hw[i]).setColor(r0, g0, b0, al[i]);
                vc.addVertex(mat, px[i] + wx * hw[i] * 2.1f, py[i] + wy * hw[i] * 2.1f, pz[i] + wz * hw[i] * 2.1f).setColor(r0, g0, b0, 0.0f);
                vc.addVertex(mat, px[i + 1] + wx * hw[i + 1] * 2.1f, py[i + 1] + wy * hw[i + 1] * 2.1f, pz[i + 1] + wz * hw[i + 1] * 2.1f).setColor(r1, g1, b1, 0.0f);
                vc.addVertex(mat, px[i + 1] + wx * hw[i + 1], py[i + 1] + wy * hw[i + 1], pz[i + 1] + wz * hw[i + 1]).setColor(r1, g1, b1, al[i + 1]);
            }
        }
    }

    private static void drawAsymmetricStarRays(
            VertexConsumer vc,
            Matrix4f mat,
            float starR,
            float timeSec,
            float toCamX,
            float toCamY,
            float toCamZ,
            float stagePos,
            float appear,
            float intensity
    ) {
        float rx = -toCamZ;
        float ry = 0.0f;
        float rz = toCamX;
        float rLen = Mth.sqrt(rx * rx + rz * rz);
        if (rLen < 0.001f) {
            rx = 1.0f;
            rz = 0.0f;
        } else {
            rx /= rLen;
            rz /= rLen;
        }
        float ux = toCamY * rz - toCamZ * ry;
        float uy = toCamZ * rx - toCamX * rz;
        float uz = toCamX * ry - toCamY * rx;

        float[] innerCol = evalInnerGlowColor(stagePos);
        float[] outerCol = evalMidCoronaColor(stagePos);
        float slowSpin = timeSec * 0.055f;
        float baseAlpha = Mth.lerp(intensity, 0.24f, 0.42f) * appear;

        for (int i = 0; i < RAY_COUNT; i++) {
            float ang = RAY_ANGLE[i] + slowSpin;
            float ca = Mth.cos(ang);
            float sa = Mth.sin(ang);
            float dx = rx * ca + ux * sa;
            float dy = ry * ca + uy * sa;
            float dz = rz * ca + uz * sa;

            float px = -rx * sa + ux * ca;
            float py = -ry * sa + uy * ca;
            float pz = -rz * sa + uz * ca;

            float breath = 0.78f + 0.22f * Mth.sin(timeSec * 1.6f + RAY_PHASE[i]);
            float len = starR * RAY_LENGTH[i] * breath;
            float startD = starR * 0.85f;
            float wBase = starR * RAY_WIDTH[i];
            float a = baseAlpha * breath;

            float bx = dx * startD;
            float by = dy * startD;
            float bz = dz * startD;
            float tx = dx * len;
            float ty = dy * len;
            float tz = dz * len;

            vc.addVertex(mat, bx, by, bz).setColor(innerCol[0], innerCol[1], innerCol[2], a);
            vc.addVertex(mat, bx + px * wBase, by + py * wBase, bz + pz * wBase).setColor(outerCol[0], outerCol[1], outerCol[2], 0.0f);
            vc.addVertex(mat, tx, ty, tz).setColor(outerCol[0], outerCol[1], outerCol[2], 0.0f);
            vc.addVertex(mat, bx, by, bz).setColor(innerCol[0], innerCol[1], innerCol[2], a);

            vc.addVertex(mat, bx - px * wBase, by - py * wBase, bz - pz * wBase).setColor(outerCol[0], outerCol[1], outerCol[2], 0.0f);
            vc.addVertex(mat, bx, by, bz).setColor(innerCol[0], innerCol[1], innerCol[2], a);
            vc.addVertex(mat, tx, ty, tz).setColor(outerCol[0], outerCol[1], outerCol[2], 0.0f);
            vc.addVertex(mat, bx - px * wBase, by - py * wBase, bz - pz * wBase).setColor(outerCol[0], outerCol[1], outerCol[2], 0.0f);
        }
    }

    private static void drawSpiralPlasmaVortex(
            VertexConsumer vc,
            Matrix4f mat,
            float starR,
            float timeSec,
            float toCamX,
            float toCamY,
            float toCamZ,
            float stagePos,
            float appear,
            float intensity,
            boolean imploding,
            float imp
    ) {
        float[] innerCol = evalInnerGlowColor(stagePos);
        float[] midCol = evalMidCoronaColor(stagePos);
        float[] outerCol = evalNebulaColor(stagePos);
        float speedBoost = imploding ? (1.0f + 1.8f * imp) : (1.0f + 0.6f * intensity);
        float baseAlpha = Mth.lerp(intensity, 0.34f, 0.56f) * appear;
        int steps = 26;

        for (int arm = 0; arm < SPIRAL_ARMS; arm++) {
            float spin = timeSec * ARM_SPEED[arm] * speedBoost + ARM_OFFSET[arm];
            float tiltX = ARM_TILT_X[arm];
            float tiltZ = ARM_TILT_Z[arm];
            float[] px = new float[steps + 1];
            float[] py = new float[steps + 1];
            float[] pz = new float[steps + 1];
            float[] hw = new float[steps + 1];
            float[] cr = new float[steps + 1];
            float[] cg = new float[steps + 1];
            float[] cb = new float[steps + 1];
            float[] al = new float[steps + 1];

            for (int i = 0; i <= steps; i++) {
                float u = (float) i / steps;
                float rad = starR * Mth.lerp(u, 3.20f, 1.04f);
                float wave = Mth.sin(u * 9.0f - timeSec * 2.8f + arm * 1.9f) * starR * 0.08f * (1.0f - u);
                float ang = spin + u * 3.15f;
                float[] pt = rotateTilt(Mth.cos(ang) * (rad + wave), wave * 0.6f, Mth.sin(ang) * (rad + wave), tiltX, tiltZ);
                px[i] = pt[0];
                py[i] = pt[1];
                pz[i] = pt[2];

                float flow = 0.65f + 0.35f * Mth.sin(u * 14.0f - timeSec * 4.5f + arm * 2.2f);
                hw[i] = starR * Mth.lerp(u, 0.09f, 0.22f) * (0.85f + 0.15f * flow);
                float tipFade = Mth.clamp(u / 0.22f, 0.0f, 1.0f);
                float coreFade = Mth.clamp((1.0f - u) / 0.12f, 0.0f, 1.0f);
                al[i] = baseAlpha * tipFade * coreFade * flow * (0.45f + 0.55f * u);

                if (u < 0.5f) {
                    float t = u * 2.0f;
                    cr[i] = Mth.lerp(t, outerCol[0], midCol[0]);
                    cg[i] = Mth.lerp(t, outerCol[1], midCol[1]);
                    cb[i] = Mth.lerp(t, outerCol[2], midCol[2]);
                } else {
                    float t = (u - 0.5f) * 2.0f;
                    cr[i] = Mth.lerp(t, midCol[0], innerCol[0]);
                    cg[i] = Mth.lerp(t, midCol[1], innerCol[1]);
                    cb[i] = Mth.lerp(t, midCol[2], innerCol[2]);
                }
            }

            for (int i = 0; i < steps; i++) {
                float sx = px[i + 1] - px[i];
                float sy = py[i + 1] - py[i];
                float sz = pz[i + 1] - pz[i];
                float wx = sy * toCamZ - sz * toCamY;
                float wy = sz * toCamX - sx * toCamZ;
                float wz = sx * toCamY - sy * toCamX;
                float wLen = Mth.sqrt(wx * wx + wy * wy + wz * wz);
                if (wLen < 0.0001f) {
                    continue;
                }
                wx /= wLen;
                wy /= wLen;
                wz /= wLen;

                vc.addVertex(mat, px[i] - wx * hw[i], py[i] - wy * hw[i], pz[i] - wz * hw[i]).setColor(cr[i], cg[i], cb[i], 0.0f);
                vc.addVertex(mat, px[i], py[i], pz[i]).setColor(cr[i], cg[i], cb[i], al[i]);
                vc.addVertex(mat, px[i + 1], py[i + 1], pz[i + 1]).setColor(cr[i + 1], cg[i + 1], cb[i + 1], al[i + 1]);
                vc.addVertex(mat, px[i + 1] - wx * hw[i + 1], py[i + 1] - wy * hw[i + 1], pz[i + 1] - wz * hw[i + 1]).setColor(cr[i + 1], cg[i + 1], cb[i + 1], 0.0f);

                vc.addVertex(mat, px[i], py[i], pz[i]).setColor(cr[i], cg[i], cb[i], al[i]);
                vc.addVertex(mat, px[i] + wx * hw[i], py[i] + wy * hw[i], pz[i] + wz * hw[i]).setColor(cr[i], cg[i], cb[i], 0.0f);
                vc.addVertex(mat, px[i + 1] + wx * hw[i + 1], py[i + 1] + wy * hw[i + 1], pz[i + 1] + wz * hw[i + 1]).setColor(cr[i + 1], cg[i + 1], cb[i + 1], 0.0f);
                vc.addVertex(mat, px[i + 1], py[i + 1], pz[i + 1]).setColor(cr[i + 1], cg[i + 1], cb[i + 1], al[i + 1]);
            }
        }
    }

    private static void drawSoftBlastSphere(
            VertexConsumer vc,
            Matrix4f mat,
            float radius,
            int stacks,
            int slices,
            float toCamX,
            float toCamY,
            float toCamZ,
            float r,
            float g,
            float b,
            float baseAlpha
    ) {
        if (baseAlpha <= 0.004f || radius <= 0.05f) {
            return;
        }
        for (int i = 0; i < stacks; i++) {
            float phi0 = (float) (-Math.PI * 0.5 + Math.PI * i / stacks);
            float phi1 = (float) (-Math.PI * 0.5 + Math.PI * (i + 1) / stacks);
            float cp0 = Mth.cos(phi0), sp0 = Mth.sin(phi0);
            float cp1 = Mth.cos(phi1), sp1 = Mth.sin(phi1);

            for (int j = 0; j < slices; j++) {
                float th0 = Mth.TWO_PI * j / slices;
                float th1 = Mth.TWO_PI * (j + 1) / slices;
                float ct0 = Mth.cos(th0), st0 = Mth.sin(th0);
                float ct1 = Mth.cos(th1), st1 = Mth.sin(th1);

                float nx00 = cp0 * ct0, ny00 = sp0, nz00 = cp0 * st0;
                float nx10 = cp1 * ct0, ny10 = sp1, nz10 = cp1 * st0;
                float nx11 = cp1 * ct1, ny11 = sp1, nz11 = cp1 * st1;
                float nx01 = cp0 * ct1, ny01 = sp0, nz01 = cp0 * st1;

                float a00 = evalRimAlpha(nx00, ny00, nz00, toCamX, toCamY, toCamZ, baseAlpha);
                float a10 = evalRimAlpha(nx10, ny10, nz10, toCamX, toCamY, toCamZ, baseAlpha);
                float a11 = evalRimAlpha(nx11, ny11, nz11, toCamX, toCamY, toCamZ, baseAlpha);
                float a01 = evalRimAlpha(nx01, ny01, nz01, toCamX, toCamY, toCamZ, baseAlpha);

                vc.addVertex(mat, nx00 * radius, ny00 * radius, nz00 * radius).setColor(r, g, b, a00);
                vc.addVertex(mat, nx10 * radius, ny10 * radius, nz10 * radius).setColor(r, g, b, a10);
                vc.addVertex(mat, nx11 * radius, ny11 * radius, nz11 * radius).setColor(r, g, b, a11);
                vc.addVertex(mat, nx01 * radius, ny01 * radius, nz01 * radius).setColor(r, g, b, a01);
            }
        }
    }

    private static float evalRimAlpha(
            float nx, float ny, float nz,
            float toCamX, float toCamY, float toCamZ,
            float baseAlpha
    ) {
        float absDot = Math.abs(nx * toCamX + ny * toCamY + nz * toCamZ);
        float fresnel = 1.0f - absDot;
        float weight = 0.28f + 0.72f * fresnel * fresnel;
        return baseAlpha * weight;
    }

    private static void drawCameraRadialHalo(
            VertexConsumer vc,
            Matrix4f mat,
            float toCamX,
            float toCamY,
            float toCamZ,
            float radius,
            float r,
            float g,
            float b,
            float a
    ) {
        float rx = -toCamZ;
        float ry = 0.0f;
        float rz = toCamX;
        float rLen = Mth.sqrt(rx * rx + rz * rz);
        if (rLen < 0.001f) {
            rx = 1.0f;
            rz = 0.0f;
        } else {
            rx /= rLen;
            rz /= rLen;
        }
        float ux = toCamY * rz - toCamZ * ry;
        float uy = toCamZ * rx - toCamX * rz;
        float uz = toCamX * ry - toCamY * rx;

        int segs = 32;
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.TWO_PI * i / segs;
            float a1 = Mth.TWO_PI * (i + 1) / segs;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            float x0 = (rx * c0 + ux * s0) * radius;
            float y0 = (ry * c0 + uy * s0) * radius;
            float z0 = (rz * c0 + uz * s0) * radius;
            float x1 = (rx * c1 + ux * s1) * radius;
            float y1 = (ry * c1 + uy * s1) * radius;
            float z1 = (rz * c1 + uz * s1) * radius;

            vc.addVertex(mat, 0.0f, 0.0f, 0.0f).setColor(r, g, b, a);
            vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, 0.0f);
            vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, 0.0f);
            vc.addVertex(mat, 0.0f, 0.0f, 0.0f).setColor(r, g, b, a);
        }
    }

    private static void drawApocalypticSparks(
            VertexConsumer vc,
            Matrix4f mat,
            float starR,
            float timeSec,
            float toCamX,
            float toCamY,
            float toCamZ,
            float appear
    ) {
        for (int i = 0; i < SPARK_COUNT; i++) {
            float cycle = (timeSec * SPARK_SPEED[i] + SPARK_PHASE[i]) % 1.0f;
            float env = Mth.sin(cycle * Mth.PI) * appear;
            if (env <= 0.02f) {
                continue;
            }
            float az = SPARK_AZ[i] + timeSec * 0.18f;
            float cp = Mth.cos(SPARK_PITCH[i]);
            float dx = cp * Mth.cos(az);
            float dy = Mth.sin(SPARK_PITCH[i]);
            float dz = cp * Mth.sin(az);

            float dStart = Mth.lerp(cycle, starR * 1.15f, starR * 2.85f);
            float dEnd = dStart + starR * 0.36f;

            float px = dy * toCamZ - dz * toCamY;
            float py = dz * toCamX - dx * toCamZ;
            float pz = dx * toCamY - dy * toCamX;
            float pLen = Mth.sqrt(px * px + py * py + pz * pz);
            float halfW = Math.max(0.18f, starR * 0.018f);
            if (pLen < 0.001f) {
                px = halfW;
                py = 0.0f;
                pz = 0.0f;
            } else {
                px = (px / pLen) * halfW;
                py = (py / pLen) * halfW;
                pz = (pz / pLen) * halfW;
            }

            float sx = dx * dStart;
            float sy = dy * dStart;
            float sz = dz * dStart;
            float ex = dx * dEnd;
            float ey = dy * dEnd;
            float ez = dz * dEnd;

            vc.addVertex(mat, sx - px, sy - py, sz - pz).setColor(1.0f, 0.92f, 0.72f, 0.0f);
            vc.addVertex(mat, sx + px, sy + py, sz + pz).setColor(1.0f, 0.92f, 0.72f, 0.0f);
            vc.addVertex(mat, ex + px * 0.4f, ey + py * 0.4f, ez + pz * 0.4f).setColor(1.0f, 0.80f, 0.44f, 0.72f * env);
            vc.addVertex(mat, ex - px * 0.4f, ey - py * 0.4f, ez - pz * 0.4f).setColor(1.0f, 0.80f, 0.44f, 0.72f * env);
        }
    }

    private static void drawShockBandDoubleFade(
            VertexConsumer vc,
            Matrix4f mat,
            float rIn,
            float rOut,
            float tiltX,
            float tiltZ,
            float spin,
            float r,
            float g,
            float b,
            float a,
            int segs
    ) {
        if (a <= 0.004f) {
            return;
        }
        float rMid = 0.5f * (rIn + rOut);
        drawRingBandGradient(vc, mat, rIn, rMid, tiltX, tiltZ, spin, r, g, b, 0.0f, r, g, b, a, segs);
        drawRingBandGradient(vc, mat, rMid, rOut, tiltX, tiltZ, spin, r, g, b, a, r, g, b, 0.0f, segs);
    }

    private static void drawFlatTiltedRing(
            VertexConsumer vc,
            Matrix4f mat,
            float rIn,
            float rOut,
            float tiltX,
            float tiltZ,
            float spin,
            float r,
            float g,
            float b,
            float a
    ) {
        if (a <= 0.004f) {
            return;
        }
        drawRingBandGradient(vc, mat, rIn, rOut, tiltX, tiltZ, spin, r, g, b, a, r, g, b, 0.0f, 64);
    }

    private static void drawRingBandGradient(
            VertexConsumer vc,
            Matrix4f mat,
            float rIn,
            float rOut,
            float tiltX,
            float tiltZ,
            float spin,
            float r0,
            float g0,
            float b0,
            float a0,
            float r1,
            float g1,
            float b1,
            float a1,
            int segs
    ) {
        for (int i = 0; i < segs; i++) {
            float ang0 = spin + Mth.TWO_PI * i / segs;
            float ang1 = spin + Mth.TWO_PI * (i + 1) / segs;
            float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
            float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);

            float[] p0 = rotateTilt(c0 * rIn, 0.0f, s0 * rIn, tiltX, tiltZ);
            float[] p1 = rotateTilt(c0 * rOut, 0.0f, s0 * rOut, tiltX, tiltZ);
            float[] p2 = rotateTilt(c1 * rOut, 0.0f, s1 * rOut, tiltX, tiltZ);
            float[] p3 = rotateTilt(c1 * rIn, 0.0f, s1 * rIn, tiltX, tiltZ);

            vc.addVertex(mat, p0[0], p0[1], p0[2]).setColor(r0, g0, b0, a0);
            vc.addVertex(mat, p1[0], p1[1], p1[2]).setColor(r1, g1, b1, a1);
            vc.addVertex(mat, p2[0], p2[1], p2[2]).setColor(r1, g1, b1, a1);
            vc.addVertex(mat, p3[0], p3[1], p3[2]).setColor(r0, g0, b0, a0);
        }
    }

    private static float[] rotateTilt(float x, float y, float z, float tiltX, float tiltZ) {
        float cx = Mth.cos(tiltX), sx = Mth.sin(tiltX);
        float y1 = y * cx - z * sx;
        float z1 = y * sx + z * cx;
        float cz = Mth.cos(tiltZ), sz = Mth.sin(tiltZ);
        float x2 = x * cz - y1 * sz;
        float y2 = x * sz + y1 * cz;
        return new float[] { x2, y2, z1 };
    }
}
