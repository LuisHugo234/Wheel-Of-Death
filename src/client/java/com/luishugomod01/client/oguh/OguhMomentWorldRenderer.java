package com.luishugomod01.client.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.DataInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

/**
 * Renderizador 3D en el cielo para el Momento Oguh:
 * - Geometría unificada de grieta con curva suavizada, puntas afinadas a grosor cero sin cruces,
 *   cinta continua de vértices compartidos en tonos rojo carmesí/magenta y relleno estrellado sin rendijas.
 * - Recorte exacto en espacio homogéneo 3D contra cada trapecio interior de la grieta, con Oguh centrado
 *   cómodamente para mostrar su corona y cruz completas sin sobresalir.
 * - Onda expansiva única ancha y difusa de energía rojo brillante y corona radial visible de fragmentos
 *   rojos alargados detrás de la grieta y la calavera.
 */
public final class OguhMomentWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;

    private static final Identifier TEX_SKULL =
            Ruleta_Hardcore.id("textures/entity/oguh_calavera.png");
    private static final Identifier TEX_SKULL_GLOW =
            Ruleta_Hardcore.id("textures/entity/oguh_calavera_glow.png");
    private static final Identifier TEX_STARRY_VOID =
            Ruleta_Hardcore.id("textures/entity/ritual/oguh_starry_void.png");
    private static final Identifier TEX_SPARK_ORB =
            Ruleta_Hardcore.id("textures/particle/oguh_spark_orb.png");

    private static final String MESH_RESOURCE_PATH = "/assets/ruleta_hardcore/vfx/oguh_mesh.bin";

    private static final int RIFT_SEGMENTS = 96;
    private static final float Y_PORTAL_PLANE = 26.0f;
    /** Desplazamiento del borde hacia la camara para evitar Z-fighting con el relleno morado. */
    private static final float RIBBON_FRONT_OFFSET = 0.04f;
    private static final float RIFT_HALF_LENGTH = 32.5f;
    private static final float RIFT_FRONT_SOFT_Y = 30.0f;
    /** La onda/chispas solo se atenuan pegadas al labio (bajo el brillo); sin anillo oscuro alrededor de la grieta. */
    private static final float RIFT_WAVE_CLEAR_MARGIN = 1.65f;
    private static final float RIFT_WAVE_CLEAR_FADE = 2.5f;
    private static final float OGUH_MIN_Y = Y_PORTAL_PLANE + 0.65f;
    private static final float SKULL_CLIP_INSET = 0.30f;

    private static final float[] CRACK_CENTER_Z = new float[RIFT_SEGMENTS + 1];
    private static final float[] UPPER_LIP_JAG = new float[RIFT_SEGMENTS + 1];
    private static final float[] LOWER_LIP_JAG = new float[RIFT_SEGMENTS + 1];

    static {
        Random rnd = new Random(8472619L);
        float[] cA = new float[RIFT_SEGMENTS + 1];
        float[] uA = new float[RIFT_SEGMENTS + 1];
        float[] lA = new float[RIFT_SEGMENTS + 1];

        for (int i = 1; i < RIFT_SEGMENTS; i++) {
            float u = (float) i / (float) RIFT_SEGMENTS;
            float env = Mth.sin(u * Mth.PI);
            cA[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 1.10f * env;
            uA[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 1.35f * env * (0.35f + 1.3f * rnd.nextFloat());
            lA[i] = (rnd.nextFloat() * 2.0f - 1.0f) * 1.15f * env * (0.35f + 1.3f * rnd.nextFloat());
        }
        // Suavizado Gaussiano de 5 pasadas para eliminar picos rígidos y evitar pliegues en los quiebres del borde
        float[] tmp = new float[RIFT_SEGMENTS + 1];
        for (int pass = 0; pass < 1; pass++) {
            smoothArrayPass(cA, tmp);
            smoothArrayPass(uA, tmp);
            smoothArrayPass(lA, tmp);
        }
        System.arraycopy(cA, 0, CRACK_CENTER_Z, 0, RIFT_SEGMENTS + 1);
        System.arraycopy(uA, 0, UPPER_LIP_JAG, 0, RIFT_SEGMENTS + 1);
        System.arraycopy(lA, 0, LOWER_LIP_JAG, 0, RIFT_SEGMENTS + 1);
    }

    private static void smoothArrayPass(float[] arr, float[] tmp) {
        tmp[0] = 0.0f;
        tmp[RIFT_SEGMENTS] = 0.0f;
        for (int i = 1; i < RIFT_SEGMENTS; i++) {
            tmp[i] = 0.25f * arr[i - 1] + 0.50f * arr[i] + 0.25f * arr[i + 1];
        }
        System.arraycopy(tmp, 0, arr, 0, RIFT_SEGMENTS + 1);
    }

    private static float[] skullBaseQuads;
    private static float[] skullGlowQuads;
    private static boolean meshAttempted = false;

    private OguhMomentWorldRenderer() {}

    private static void ensureMeshLoaded() {
        if (meshAttempted) {
            return;
        }
        meshAttempted = true;
        try (InputStream raw = OguhMomentWorldRenderer.class.getResourceAsStream(MESH_RESOURCE_PATH)) {
            if (raw == null) {
                Ruleta_Hardcore.LOGGER.error("No se encontro la malla 3D de Oguh: {}", MESH_RESOURCE_PATH);
                return;
            }
            try (DataInputStream in = new DataInputStream(raw)) {
                byte[] magic = new byte[4];
                in.readFully(magic);
                if (!"OGUH".equals(new String(magic, StandardCharsets.US_ASCII))) {
                    return;
                }
                int version = in.readInt();
                int groupCount = in.readInt();
                if (version < 1 || groupCount < 2) {
                    return;
                }
                skullBaseQuads = readQuadGroup(in);
                skullGlowQuads = readQuadGroup(in);
            }
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error cargando malla 3D de Oguh", e);
        }
    }

    private static float[] readQuadGroup(DataInputStream in) throws Exception {
        int quadCount = in.readInt();
        float[] data = new float[quadCount * 23];
        for (int i = 0; i < data.length; i++) {
            data[i] = in.readFloat();
        }
        return data;
    }

    /** Perfil compartido de coordenadas exactas de la grieta en Y = Y_PORTAL_PLANE para este frame. */
    private static final class RiftProfile {
        final float activeHalfLen;
        final float openProgress;
        final float[] xs = new float[RIFT_SEGMENTS + 1];
        final float[] zTops = new float[RIFT_SEGMENTS + 1];
        final float[] zBots = new float[RIFT_SEGMENTS + 1];
        final float[] tipTaper = new float[RIFT_SEGMENTS + 1];

        RiftProfile(float crackProgress, float openProgress) {
            this.activeHalfLen = RIFT_HALF_LENGTH * Mth.clamp(crackProgress, 0.0f, 1.0f);
            this.openProgress = openProgress;
            float clampedOpen = Mth.clamp(openProgress, 0.0f, 1.0f);

            for (int k = 0; k <= RIFT_SEGMENTS; k++) {
                float u01 = (float) k / (float) RIFT_SEGMENTS;
                float uSym = u01 * 2.0f - 1.0f;
                float absU = Math.abs(uSym);

                float px = Mth.lerp(u01, -this.activeHalfLen, this.activeHalfLen);
                this.xs[k] = px;

                // Muestrear centro y ondulación suave en la posición mundial real px
                float centerZ = sampleArrayAtWorldX(CRACK_CENTER_Z, px);
                float jagUp = sampleArrayAtWorldX(UPPER_LIP_JAG, px);
                float jagLow = sampleArrayAtWorldX(LOWER_LIP_JAG, px);

                float hw = 0.0f;
                if (absU < 0.999f && openProgress > 0.0f) {
                    // Envolvente suave que cae a 0 exacto con derivada controlada en ambas puntas
                    float wingTaper = (float) Math.pow(1.0f - absU, 1.35);
                    float centerBulge = (float) Math.exp(-(uSym * uSym) / (0.46f * 0.46f)) * (1.0f - absU * absU);
                    hw = (wingTaper * 3.95f + centerBulge * 5.35f) * openProgress;
                }

                float tipEnv = Mth.sin(u01 * Mth.PI);
                float smoothEdge = Mth.clamp(Math.min(u01, 1.0f - u01) / 0.15f, 0.0f, 1.0f);
                this.tipTaper[k] = smoothEdge * smoothEdge * (3.0f - 2.0f * smoothEdge);

                float jagScale = clampedOpen * tipEnv * this.tipTaper[k];
                this.zTops[k] = centerZ - hw + jagUp * jagScale;
                this.zBots[k] = centerZ + hw + jagLow * jagScale;
                float minGap = 2.0f * hw * 0.35f;
                if (this.zBots[k] - this.zTops[k] < minGap) {
                    float mid = 0.5f * (this.zBots[k] + this.zTops[k]);
                    this.zTops[k] = mid - minGap * 0.5f;
                    this.zBots[k] = mid + minGap * 0.5f;
                }
            }
        }

        private static float sampleArrayAtWorldX(float[] arr, float px) {
            float norm = Mth.clamp((px + RIFT_HALF_LENGTH) / (2.0f * RIFT_HALF_LENGTH), 0.0f, 1.0f) * RIFT_SEGMENTS;
            int i0 = Math.clamp((int) Math.floor(norm), 0, RIFT_SEGMENTS - 1);
            float frac = norm - i0;
            return Mth.lerp(frac, arr[i0], arr[i0 + 1]);
        }

        float sampleUpperAt(float px) {
            if (this.activeHalfLen <= 1.0E-4f) return 0.0f;
            float norm = Mth.clamp((px + this.activeHalfLen) / (2.0f * this.activeHalfLen), 0.0f, 1.0f) * RIFT_SEGMENTS;
            int i0 = Math.clamp((int) Math.floor(norm), 0, RIFT_SEGMENTS - 1);
            return Mth.lerp(norm - i0, this.zTops[i0], this.zTops[i0 + 1]);
        }

        float sampleLowerAt(float px) {
            if (this.activeHalfLen <= 1.0E-4f) return 0.0f;
            float norm = Mth.clamp((px + this.activeHalfLen) / (2.0f * this.activeHalfLen), 0.0f, 1.0f) * RIFT_SEGMENTS;
            int i0 = Math.clamp((int) Math.floor(norm), 0, RIFT_SEGMENTS - 1);
            return Mth.lerp(norm - i0, this.zBots[i0], this.zBots[i0 + 1]);
        }
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!OguhMomentClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }

        long now = System.currentTimeMillis();
        float crackProgress = OguhMomentClientManager.getCrackLengthProgress(now);
        float openProgress = OguhMomentClientManager.getRiftOpenProgress(now);
        List<OguhMomentClientManager.CabezazoBurst> bursts = OguhMomentClientManager.getActiveBursts();

        if (crackProgress <= 0.004f && openProgress <= 0.004f && bursts.isEmpty()) {
            return;
        }

        ensureMeshLoaded();

        RiftProfile profile = new RiftProfile(crackProgress, openProgress);
        float riftYawDeg = OguhMomentClientManager.getFixedRiftYawDeg();
        long seqElapsed = OguhMomentClientManager.getSequenceElapsedMs(now);
        float flash = OguhMomentClientManager.getLatestCabezazoFlash(now);

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -riftYawDeg + 180.0f);

        // 1. Onda única roja difusa y corona radial de fragmentos DETRÁS de la grieta y la calavera
        if (!bursts.isEmpty()) {
            float renderBlocks = mc.options.getEffectiveRenderDistance() * 16.0f;
            float horizonR = Math.max(120.0f, renderBlocks * 0.92f);
            submitCabezazoShockwavesAndSparks(poseStack, collector, now, bursts, horizonR, profile);
        }

        // 2. Relleno morado estrellado usando las MISMAS coordenadas de vértices del borde (con ligero solapamiento bajo el núcleo)
        if (openProgress > 0.010f && profile.activeHalfLen > 0.25f) {
            submitCosmicSpaceInterior(poseStack, collector, profile, seqElapsed);
        }

        // 3. Oguh centrado cómodamente y recortado con exactitud matemática al polígono interior de la grieta
        if (openProgress > 0.035f && profile.activeHalfLen > 1.0f && skullBaseQuads != null) {
            submitClippedColossalOguh(poseStack, collector, now, profile, seqElapsed, flash);
        }

        // 4. Cinta continua de vértices compartidos y puntas afinadas a cero en resplandor rojo carmesí/magenta
        if (crackProgress > 0.004f && profile.activeHalfLen > 0.15f) {
            submitContinuousRiftBorders(poseStack, collector, profile, crackProgress, openProgress, seqElapsed,
                    Math.max(flash, OguhMomentClientManager.getRiftTension(now)));
        }

        poseStack.popPose();
    }

    /** Inset (negativo) del relleno: constante en el cuerpo y creciente hacia las puntas para que el brillo las envuelva sin dejar morado oscuro expuesto. */
    private static float fillInset(RiftProfile profile, int i, float tuck) {
        float open = Mth.clamp(-tuck / 0.12f, 0.0f, 1.0f);
        float base = 0.12f + 0.55f * (1.0f - profile.tipTaper[i]);
        float gap = Math.max(0.0f, profile.zBots[i] - profile.zTops[i]);
        return -Math.min(base, gap * 0.45f) * open;
    }

    private static void submitCosmicSpaceInterior(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            RiftProfile profile,
            long seqElapsed
    ) {
        // Ligero solapamiento bajo el núcleo brillante del contorno para garantizar cero rendijas negras
        // Negativo: el relleno queda metido hacia adentro, cubierto por el nucleo luminoso (sin franja negra exterior)
        float tuck = -0.12f * Mth.clamp(profile.openProgress * 3.5f, 0.0f, 1.0f);

        // 1. Base sólida morada oscura (Y = 40.6, detrás de Oguh en Y = 27.5..35.5)
        float yBase = 40.6f;
        float scaleBase = yBase / Y_PORTAL_PLANE;
        int baseTint = ARGB.color(255, 56, 18, 88);

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEX_STARRY_VOID), (pose, vc) -> {
            for (int i = 0; i < RIFT_SEGMENTS; i++) {
                float ov0 = fillInset(profile, i, tuck);
                float ov1 = fillInset(profile, i + 1, tuck);
                float x0 = profile.xs[i] * scaleBase;
                float x1 = profile.xs[i + 1] * scaleBase;
                float zTop0 = (profile.zTops[i] - ov0) * scaleBase;
                float zBot0 = (profile.zBots[i] + ov0) * scaleBase;
                float zTop1 = (profile.zTops[i + 1] - ov1) * scaleBase;
                float zBot1 = (profile.zBots[i + 1] + ov1) * scaleBase;
                if (zBot0 <= zTop0 && zBot1 <= zTop1) continue;

                emitTexturedQuadDoubleSided(vc, pose,
                        x0, yBase, zTop0, x0 * 0.025f, zTop0 * 0.025f,
                        x1, yBase, zTop1, x1 * 0.025f, zTop1 * 0.025f,
                        x1, yBase, zBot1, x1 * 0.025f, zBot1 * 0.025f,
                        x0, yBase, zBot0, x0 * 0.025f, zBot0 * 0.025f,
                        baseTint, 0.0f, -1.0f, 0.0f);
            }
        });
        poseStack.popPose();

        // 2. Capa nebulosa morada/magenta y estrellas principales
        float ySpace1 = 39.9f;
        float scale1 = ySpace1 / Y_PORTAL_PLANE;
        float uOff1 = 0.0f;
        float vOff1 = 0.0f;
        int tint1 = ARGB.color(255, 245, 215, 255);

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.eyes(TEX_STARRY_VOID), (pose, vc) -> {
            for (int i = 0; i < RIFT_SEGMENTS; i++) {
                float ov0 = fillInset(profile, i, tuck);
                float ov1 = fillInset(profile, i + 1, tuck);
                float x0 = profile.xs[i] * scale1;
                float x1 = profile.xs[i + 1] * scale1;
                float zTop0 = (profile.zTops[i] - ov0) * scale1;
                float zBot0 = (profile.zBots[i] + ov0) * scale1;
                float zTop1 = (profile.zTops[i + 1] - ov1) * scale1;
                float zBot1 = (profile.zBots[i + 1] + ov1) * scale1;
                if (zBot0 <= zTop0 && zBot1 <= zTop1) continue;

                emitTexturedQuadDoubleSided(vc, pose,
                        x0, ySpace1, zTop0, x0 * 0.038f + uOff1, zTop0 * 0.038f + vOff1,
                        x1, ySpace1, zTop1, x1 * 0.038f + uOff1, zTop1 * 0.038f + vOff1,
                        x1, ySpace1, zBot1, x1 * 0.038f + uOff1, zBot1 * 0.038f + vOff1,
                        x0, ySpace1, zBot0, x0 * 0.038f + uOff1, zBot0 * 0.038f + vOff1,
                        tint1, 0.0f, -1.0f, 0.0f);
            }
        });
        poseStack.popPose();

        // 3. Capa secundaria de paralaje estelar
        float ySpace2 = 39.2f;
        float scale2 = ySpace2 / Y_PORTAL_PLANE;
        float uOff2 = 0.37f;
        float vOff2 = 0.61f;
        int tint2 = ARGB.color(165, 235, 145, 255);

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.eyes(TEX_STARRY_VOID), (pose, vc) -> {
            for (int i = 0; i < RIFT_SEGMENTS; i++) {
                float ov0 = fillInset(profile, i, tuck);
                float ov1 = fillInset(profile, i + 1, tuck);
                float x0 = profile.xs[i] * scale2;
                float x1 = profile.xs[i + 1] * scale2;
                float zTop0 = (profile.zTops[i] - ov0) * scale2;
                float zBot0 = (profile.zBots[i] + ov0) * scale2;
                float zTop1 = (profile.zTops[i + 1] - ov1) * scale2;
                float zBot1 = (profile.zBots[i + 1] + ov1) * scale2;
                if (zBot0 <= zTop0 && zBot1 <= zTop1) continue;

                emitTexturedQuadDoubleSided(vc, pose,
                        x0, ySpace2, zTop0, x0 * 0.058f + uOff2, zTop0 * 0.058f + vOff2,
                        x1, ySpace2, zTop1, x1 * 0.058f + uOff2, zTop1 * 0.058f + vOff2,
                        x1, ySpace2, zBot1, x1 * 0.058f + uOff2, zBot1 * 0.058f + vOff2,
                        x0, ySpace2, zBot0, x0 * 0.058f + uOff2, zBot0 * 0.058f + vOff2,
                        tint2, 0.0f, -1.0f, 0.0f);
            }
        });
        poseStack.popPose();
    }

    private static void submitClippedColossalOguh(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            long now,
            RiftProfile profile,
            long seqElapsed,
            float flash
    ) {
        float lunge = OguhMomentClientManager.getCabezazoLungeOffset(now);
        float posLunge = Math.max(0.0f, lunge);

        float breatheY = Mth.sin(seqElapsed * 0.0024f) * 0.20f;
        float idleTiltZ = Mth.sin(seqElapsed * 0.0017f) * 2.4f;
        float idlePitch = Mth.cos(seqElapsed * 0.0021f) * 1.8f;

        // Escala reducida ~10% (6.78 -> 6.10) y desplazada ligeramente hacia abajo (+Z en pantalla = +1.48)
        // para que la corona completa y la cruz roja queden centradas cómodamente dentro del interior morado.
        float skullY = 31.8f + breatheY - lunge * 3.9f;
        float skullScale = 7.4f * (1.0f + posLunge * 0.16f);
        float skullCenterZ = 1.80f + posLunge * 0.35f;

        Matrix4f localModelMat = new Matrix4f()
                .translate(0.0f, skullY, skullCenterZ)
                .rotateX((float) Math.toRadians(-90.0f + idlePitch - posLunge * 8.0f))
                .rotateZ((float) Math.toRadians(idleTiltZ))
                .scale(skullScale, skullScale, skullScale);
        Matrix3f localNormalMat = new Matrix3f(localModelMat).invert().transpose();

        int baseTint = ARGB.color(255, 255, 255, 255);
        int glowAlpha = Math.clamp(Math.round((0.92f + 0.08f * Mth.sin(seqElapsed * 0.009f) + posLunge * 0.25f + flash * 0.20f) * 255.0f), 0, 255);
        int glowTint = ARGB.color(glowAlpha, 255, 240, 244);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEX_SKULL),
                (pose, vc) -> emitExactPolygonClippedQuads(vc, pose, skullBaseQuads, localModelMat, localNormalMat, profile, baseTint));

        if (skullGlowQuads != null) {
            collector.submitCustomGeometry(poseStack, RenderTypes.eyes(TEX_SKULL_GLOW),
                    (pose, vc) -> emitExactPolygonClippedQuads(vc, pose, skullGlowQuads, localModelMat, localNormalMat, profile, glowTint));
        }
    }

    /**
     * Recorte exacto en espacio homogéneo 3D contra cada trapecio interior [xs[s]..xs[s+1], zTops..zBots]
     * de la grieta: ningún píxel puede sobresalir jamás fuera del polígono de la abertura.
     */
    private static void emitExactPolygonClippedQuads(
            VertexConsumer vc,
            PoseStack.Pose riftPose,
            float[] data,
            Matrix4f modelMat,
            Matrix3f normalMat,
            RiftProfile profile,
            int argb
    ) {
        float halfLen = profile.activeHalfLen;
        if (halfLen <= 0.1f) {
            return;
        }
        float stripW = (2.0f * halfLen) / (float) RIFT_SEGMENTS;

        Vector3f tmpPos = new Vector3f();
        Vector3f tmpNrm = new Vector3f();

        float[] baseQuad = new float[4 * 5];
        float[] polyA = new float[16 * 5];
        float[] polyB = new float[16 * 5];

        for (int i = 0; i < data.length; i += 23) {
            tmpNrm.set(data[i], data[i + 1], data[i + 2]).mul(normalMat).normalize();
            float nx = tmpNrm.x * 0.35f;
            float ny = -0.90f + tmpNrm.y * 0.10f;
            float nz = tmpNrm.z * 0.35f;
            float nLen = Mth.sqrt(nx * nx + ny * ny + nz * nz);
            if (nLen > 1.0E-4f) {
                nx /= nLen;
                ny /= nLen;
                nz /= nLen;
            }

            float minPx = Float.POSITIVE_INFINITY;
            float maxPx = Float.NEGATIVE_INFINITY;
            float minPz = Float.POSITIVE_INFINITY;
            float maxPz = Float.NEGATIVE_INFINITY;

            for (int v = 0; v < 4; v++) {
                int base = i + 3 + v * 5;
                tmpPos.set(data[base], data[base + 1], data[base + 2]).mulPosition(modelMat);
                float rx = tmpPos.x;
                // Compresion monotona de la parte frontal: nada de Oguh pasa por delante del plano del borde brillante
                float ryRaw = Math.max(4.0f, tmpPos.y);
                float ry = ryRaw >= RIFT_FRONT_SOFT_Y ? ryRaw : (OGUH_MIN_Y + (ryRaw - 4.0f) / (RIFT_FRONT_SOFT_Y - 4.0f) * (RIFT_FRONT_SOFT_Y - OGUH_MIN_Y));
                float rz = tmpPos.z;
                float invProj = Y_PORTAL_PLANE / ry;
                float px = rx * invProj;
                float pz = rz * invProj;

                int o = v * 5;
                baseQuad[o] = rx;
                baseQuad[o + 1] = ry;
                baseQuad[o + 2] = rz;
                baseQuad[o + 3] = data[base + 3];
                baseQuad[o + 4] = data[base + 4];

                if (px < minPx) minPx = px;
                if (px > maxPx) maxPx = px;
                if (pz < minPz) minPz = pz;
                if (pz > maxPz) maxPz = pz;
            }

            if (maxPx <= -halfLen || minPx >= halfLen) {
                continue;
            }

            int sMin = Math.clamp((int) Math.floor((minPx + halfLen) / stripW), 0, RIFT_SEGMENTS - 1);
            int sMax = Math.clamp((int) Math.floor((maxPx + halfLen) / stripW), 0, RIFT_SEGMENTS - 1);

            float strictMaxTop = Float.NEGATIVE_INFINITY;
            float strictMinTop = Float.POSITIVE_INFINITY;
            float strictMinBot = Float.POSITIVE_INFINITY;
            float strictMaxBot = Float.NEGATIVE_INFINITY;
            for (int s = sMin; s <= sMax + 1; s++) {
                int idx = Math.min(s, RIFT_SEGMENTS);
                float zt = profile.zTops[idx];
                float zb = profile.zBots[idx];
                if (zt > strictMaxTop) strictMaxTop = zt;
                if (zt < strictMinTop) strictMinTop = zt;
                if (zb < strictMinBot) strictMinBot = zb;
                if (zb > strictMaxBot) strictMaxBot = zb;
            }

            // Rechazo rápido si el quad está completamente fuera del rango vertical de todas las tiras que toca
            if (maxPz <= strictMinTop || minPz >= strictMaxBot || strictMaxBot - strictMinTop <= 0.02f) {
                continue;
            }

            // Vía rápida: 100% contenido dentro de la abertura sin tocar ningún borde
            if (minPx >= -halfLen + 0.05f && maxPx <= halfLen - 0.05f
                    && minPz >= strictMaxTop + SKULL_CLIP_INSET + 0.03f && maxPz <= strictMinBot - SKULL_CLIP_INSET - 0.03f) {
                emitSingleVertex5(vc, riftPose, baseQuad, 0, argb, nx, ny, nz);
                emitSingleVertex5(vc, riftPose, baseQuad, 5, argb, nx, ny, nz);
                emitSingleVertex5(vc, riftPose, baseQuad, 10, argb, nx, ny, nz);
                emitSingleVertex5(vc, riftPose, baseQuad, 15, argb, nx, ny, nz);
                continue;
            }

            // Recorte exacto en 3D contra cada trapecio convexo s = sMin .. sMax del polígono de la grieta
            for (int s = sMin; s <= sMax; s++) {
                float xL = profile.xs[s];
                float xR = profile.xs[s + 1];
                float zT0 = profile.zTops[s];
                float zT1 = profile.zTops[s + 1];
                float zB0 = profile.zBots[s];
                float zB1 = profile.zBots[s + 1];
                // Margen interior: ningun vertice de Oguh llega al borde luminoso
                float in0 = Math.min(SKULL_CLIP_INSET, Math.max(0.0f, zB0 - zT0) * 0.2f);
                float in1 = Math.min(SKULL_CLIP_INSET, Math.max(0.0f, zB1 - zT1) * 0.2f);
                zT0 += in0; zB0 -= in0; zT1 += in1; zB1 -= in1;

                if (xR - xL <= 1.0E-5f || (zB0 - zT0 <= 0.015f && zB1 - zT1 <= 0.015f)) {
                    continue;
                }

                System.arraycopy(baseQuad, 0, polyA, 0, 20);
                int count = 4;

                // Plano izquierdo: Y_P * rx - xL * ry >= 0
                count = clip3DAgainstPlane(polyA, count, polyB, Y_PORTAL_PLANE, -xL, 0.0f);
                if (count < 3) continue;

                // Plano derecho: -Y_P * rx + xR * ry >= 0
                count = clip3DAgainstPlane(polyB, count, polyA, -Y_PORTAL_PLANE, xR, 0.0f);
                if (count < 3) continue;

                // Plano superior exacto: Y_P * rz - (zT0 * ry + slopeT * (Y_P * rx - xL * ry)) >= 0
                float slopeT = (zT1 - zT0) / (xR - xL);
                float aTop = -slopeT * Y_PORTAL_PLANE;
                float bTop = slopeT * xL - zT0;
                count = clip3DAgainstPlane(polyA, count, polyB, aTop, bTop, Y_PORTAL_PLANE);
                if (count < 3) continue;

                // Plano inferior exacto: (zB0 * ry + slopeB * (Y_P * rx - xL * ry)) - Y_P * rz >= 0
                float slopeB = (zB1 - zB0) / (xR - xL);
                float aBot = slopeB * Y_PORTAL_PLANE;
                float bBot = zB0 - slopeB * xL;
                count = clip3DAgainstPlane(polyB, count, polyA, aBot, bBot, -Y_PORTAL_PLANE);
                if (count < 3) continue;

                if (count == 4) {
                    emitSingleVertex5(vc, riftPose, polyA, 0, argb, nx, ny, nz);
                    emitSingleVertex5(vc, riftPose, polyA, 5, argb, nx, ny, nz);
                    emitSingleVertex5(vc, riftPose, polyA, 10, argb, nx, ny, nz);
                    emitSingleVertex5(vc, riftPose, polyA, 15, argb, nx, ny, nz);
                } else {
                    for (int t = 1; t < count - 1; t++) {
                        int i0 = 0;
                        int i1 = t * 5;
                        int i2 = (t + 1) * 5;
                        emitSingleVertex5(vc, riftPose, polyA, i0, argb, nx, ny, nz);
                        emitSingleVertex5(vc, riftPose, polyA, i1, argb, nx, ny, nz);
                        emitSingleVertex5(vc, riftPose, polyA, i2, argb, nx, ny, nz);
                        emitSingleVertex5Nudged(vc, riftPose, polyA, i2, i0, argb, nx, ny, nz);
                    }
                }
            }
        }
    }

    /** Recorta un polígono 3D (x, y, z, u, v) contra el semiespacio homogéneo ax * x + ay * y + az * z >= 0. */
    private static int clip3DAgainstPlane(
            float[] inPoly,
            int inCount,
            float[] outPoly,
            float ax, float ay, float az
    ) {
        int outCount = 0;
        int prevOff = (inCount - 1) * 5;
        float prevD = ax * inPoly[prevOff] + ay * inPoly[prevOff + 1] + az * inPoly[prevOff + 2];

        for (int idx = 0; idx < inCount; idx++) {
            int currOff = idx * 5;
            float currD = ax * inPoly[currOff] + ay * inPoly[currOff + 1] + az * inPoly[currOff + 2];

            boolean prevIn = prevD >= 0.0f;
            boolean currIn = currD >= 0.0f;

            if (prevIn != currIn) {
                float denom = prevD - currD;
                float t = Math.abs(denom) > 1.0E-7f ? Mth.clamp(prevD / denom, 0.0f, 1.0f) : 0.5f;
                int dst = outCount * 5;
                outPoly[dst] = Mth.lerp(t, inPoly[prevOff], inPoly[currOff]);
                outPoly[dst + 1] = Mth.lerp(t, inPoly[prevOff + 1], inPoly[currOff + 1]);
                outPoly[dst + 2] = Mth.lerp(t, inPoly[prevOff + 2], inPoly[currOff + 2]);
                outPoly[dst + 3] = Mth.lerp(t, inPoly[prevOff + 3], inPoly[currOff + 3]);
                outPoly[dst + 4] = Mth.lerp(t, inPoly[prevOff + 4], inPoly[currOff + 4]);
                outCount++;
            }

            if (currIn) {
                System.arraycopy(inPoly, currOff, outPoly, outCount * 5, 5);
                outCount++;
            }

            prevOff = currOff;
            prevD = currD;
        }
        return outCount;
    }

    private static void emitSingleVertex5(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float[] buf,
            int off,
            int argb,
            float nx, float ny, float nz
    ) {
        vc.addVertex(pose, buf[off], buf[off + 1], buf[off + 2])
                .setColor(argb)
                .setUv(buf[off + 3], buf[off + 4])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }

    private static void emitSingleVertex5Nudged(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float[] buf,
            int off,
            int towardOff,
            int argb,
            float nx, float ny, float nz
    ) {
        float x = Mth.lerp(1.0E-4f, buf[off], buf[towardOff]);
        float y = Mth.lerp(1.0E-4f, buf[off + 1], buf[towardOff + 1]);
        float z = Mth.lerp(1.0E-4f, buf[off + 2], buf[towardOff + 2]);
        vc.addVertex(pose, x, y, z)
                .setColor(argb)
                .setUv(buf[off + 3], buf[off + 4])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }

    /**
     * Contorno brillante generado como una tira continua (ribbon) de vértices compartidos,
     * normales promediadas sin pliegues, grosor afinado a cero exacto en ambas puntas
     * y paleta rojo carmesí/magenta integrada con el espiral.
     */
    private static void submitContinuousRiftBorders(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            RiftProfile profile,
            float crackProgress,
            float openProgress,
            long seqElapsed,
            float flash
    ) {
        float pulse = 0.93f + 0.07f * Mth.sin(seqElapsed * 0.011f) + flash * 0.55f;
        float ribbonWidth = 1.70f * (1.0f + 0.50f * flash);
        final float[] zTopsR = flash > 0.02f ? profile.zTops.clone() : profile.zTops;
        final float[] zBotsR = flash > 0.02f ? profile.zBots.clone() : profile.zBots;
        if (flash > 0.02f) {
            // Vibracion breve del contorno al impactar el cabezazo
            for (int k = 0; k < zTopsR.length; k++) {
                float env = profile.tipTaper[k] * flash * 0.34f;
                zTopsR[k] += Mth.sin(seqElapsed * 0.11f + k * 1.9f) * env;
                zBotsR[k] += Mth.sin(seqElapsed * 0.13f + k * 2.3f + 1.0f) * env;
            }
        }

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();

            drawSharedVertexCrimsonRibbon(vc, mat, profile.xs, zTopsR, profile.tipTaper,
                    Y_PORTAL_PLANE - RIBBON_FRONT_OFFSET, ribbonWidth, pulse, profile.zTops, profile.zBots, true);

            if (openProgress > 0.010f) {
                drawSharedVertexCrimsonRibbon(vc, mat, profile.xs, zBotsR, profile.tipTaper,
                        Y_PORTAL_PLANE - RIBBON_FRONT_OFFSET, ribbonWidth, pulse, profile.zTops, profile.zBots, false);
            }

            // Chispas sutiles a lo largo de la fisura mientras se propaga / tensa (antes de abrirse)
            if (openProgress < 0.06f && crackProgress < 0.9995f + 0.001f && crackProgress > 0.02f) {
                Random srnd = new Random((seqElapsed / 70L) * 7919L + 13L);
                float yS = Y_PORTAL_PLANE - RIBBON_FRONT_OFFSET - 0.01f;
                for (int sp = 0; sp < 9; sp++) {
                    float frac = (sp < 5) ? (0.82f + 0.18f * srnd.nextFloat()) : srnd.nextFloat();
                    float sign = srnd.nextBoolean() ? 1.0f : -1.0f;
                    float sx = sign * frac * profile.activeHalfLen;
                    int idx = Mth.clamp(Math.round((sx + profile.activeHalfLen) / (2.0f * profile.activeHalfLen) * RIFT_SEGMENTS), 0, RIFT_SEGMENTS);
                    float sz = zTopsR[idx] + (srnd.nextFloat() - 0.5f) * 0.25f;
                    float sSize = 0.18f + 0.30f * srnd.nextFloat();
                    float a = (0.35f + 0.45f * srnd.nextFloat()) * Mth.clamp(1.0f - openProgress * 16.0f, 0.0f, 1.0f) * profile.tipTaper[idx] + 0.1f;
                    a = Mth.clamp(a, 0.0f, 0.8f);
                    emit3DQuadGradient(vc, mat,
                            sx - sSize, yS, sz, 1.0f, 0.75f, 0.95f, a,
                            sx, yS, sz - sSize * 2.2f, 0.95f, 0.30f, 0.85f, 0.0f,
                            sx + sSize, yS, sz, 1.0f, 0.75f, 0.95f, a,
                            sx, yS, sz + sSize * 2.2f, 0.95f, 0.30f, 0.85f, 0.0f);
                }
            }
            float branchVis = Mth.clamp(crackProgress, 0.0f, 1.0f) * Mth.clamp(1.0f - openProgress * 1.65f, 0.0f, 1.0f);
            if (branchVis > 0.03f) {
                float[] branchFracs = {0.28f, 0.41f, 0.50f, 0.61f, 0.73f};
                float[] branchAngles = {-0.68f, 0.62f, -0.54f, 0.72f, -0.58f};
                float[] bTaper = {0.95f, 0.78f, 0.55f, 0.28f, 0.0f};
                for (int b = 0; b < branchFracs.length; b++) {
                    int idx = Math.round(branchFracs[b] * RIFT_SEGMENTS);
                    float[] bxs = new float[5];
                    float[] bzs = new float[5];
                    bxs[0] = profile.xs[idx];
                    bzs[0] = profile.zTops[idx];
                    float ang = branchAngles[b];
                    for (int s = 1; s < 5; s++) {
                        bxs[s] = bxs[s - 1] + Mth.cos(ang) * 1.45f;
                        bzs[s] = bzs[s - 1] + Mth.sin(ang) * 1.45f + ((s % 2 == 0) ? 0.24f : -0.20f);
                    }
                    drawSharedVertexCrimsonRibbon(vc, mat, bxs, bzs, bTaper, Y_PORTAL_PLANE - RIBBON_FRONT_OFFSET + 0.01f, 0.42f, branchVis * 0.75f, null, null, true);
                }
            }
        });
        poseStack.popPose();
    }

    /**
     * Construye una única tira continua multicapa de 5 rieles con vértices 100% compartidos en cada unión:
     * - Normal promediada suavizada y acotada para evitar cualquier auto-intersección o nudo brillante.
     * - Afinado estricto a grosor 0.0 en ambos extremos (sin cruces ni pellizcos en las puntas).
     * - Coloración rojo carmesí / magenta profunda integrada con las nubes del espiral (sin blanco/rosa neón).
     */
    private static void drawSharedVertexCrimsonRibbon(
            VertexConsumer vc,
            Matrix4f mat,
            float[] xs,
            float[] zs,
            float[] taper,
            float y,
            float maxHalfWidth,
            float intensity,
            float[] zTopsRef,
            float[] zBotsRef,
            boolean isTop
    ) {
        int n = xs.length;
        if (n < 2 || intensity <= 0.004f) return;

        float[] nxArr = new float[n];
        float[] nzArr = new float[n];
        float[] alphaScale = new float[n];

        for (int i = 0; i < n; i++) {
            int iPrev = Math.max(0, i - 2);
            int iNext = Math.min(n - 1, i + 2);
            float tx = xs[iNext] - xs[iPrev];
            float tz = zs[iNext] - zs[iPrev];
            float tLen = Math.max(1.0E-4f, Mth.sqrt(tx * tx + tz * tz));
            tx /= tLen;
            tz /= tLen;

            // Normal promediada suave con componente horizontal limitada para impedir que los rieles se doblen sobre sí mismos
            float nx = Mth.clamp(-tz, -0.32f, 0.32f);
            float nz = tx >= 0.0f ? Math.max(0.88f, tx) : Math.min(-0.88f, tx);
            float nLen = Mth.sqrt(nx * nx + nz * nz);
            float shape = taper[i];
            float width = maxHalfWidth;
            if (zTopsRef != null && zBotsRef != null) {
                // Grosor minimo visible en todo el borde; cierre suave solo en el ultimo segmento de cada punta
                float endClose = (i == 0 || i == n - 1) ? 0.0f : ((i == 1 || i == n - 2) ? 0.8f : 1.0f);
                shape = Math.max(taper[i], 0.85f) * endClose;
                float localHalfHeight = Math.max(0.0f, (zBotsRef[i] - zTopsRef[i]) * 0.5f);
                // Clamp del desplazamiento hacia adentro para que los rieles nunca se crucen
                width = Math.min(maxHalfWidth, Math.max(localHalfHeight * 0.4f, 0.55f));
            }
            nxArr[i] = (nx / nLen) * width * shape;
            nzArr[i] = (nz / nLen) * width * shape;
            alphaScale[i] = Mth.clamp(intensity, 0.0f, 1.2f) * Mth.clamp(shape * 1.35f, 0.0f, 1.0f);
        }

        // 5 rieles transversales compartidos: exterior(-1) -> medio(-0.34) -> núcleo(0) -> medio(+0.34) -> exterior(+1)
        float[] railOffsets = {-1.00f, -0.34f, 0.00f, 0.34f, 1.00f};
        float[] railR = {0.45f, 0.78f, 1.00f, 0.78f, 0.45f};
        float[] railG = {0.05f, 0.18f, 0.88f, 0.18f, 0.05f};
        float[] railB = {0.95f, 1.00f, 0.98f, 1.00f, 0.95f};
        float[] railA = {0.00f, 0.48f, 0.92f, 0.48f, 0.00f};

        for (int r = 0; r < 4; r++) {
            float offA = railOffsets[r];
            float offB = railOffsets[r + 1];
            float rA = railR[r], gA = railG[r], bA = railB[r], baseAA = railA[r];
            float rB = railR[r + 1], gB = railG[r + 1], bB = railB[r + 1], baseAB = railA[r + 1];

            for (int i = 0; i < n - 1; i++) {
                float a0A = Mth.clamp(baseAA * alphaScale[i], 0.0f, 1.0f);
                float a0B = Mth.clamp(baseAB * alphaScale[i], 0.0f, 1.0f);
                float a1A = Mth.clamp(baseAA * alphaScale[i + 1], 0.0f, 1.0f);
                float a1B = Mth.clamp(baseAB * alphaScale[i + 1], 0.0f, 1.0f);
                if (a0A <= 0.002f && a0B <= 0.002f && a1A <= 0.002f && a1B <= 0.002f) {
                    continue;
                }

                float x0A = xs[i] + nxArr[i] * offA;
                float z0A = zs[i] + nzArr[i] * offA;
                float x0B = xs[i] + nxArr[i] * offB;
                float z0B = zs[i] + nzArr[i] * offB;

                float x1B = xs[i + 1] + nxArr[i + 1] * offB;
                float z1B = zs[i + 1] + nzArr[i + 1] * offB;
                float x1A = xs[i + 1] + nxArr[i + 1] * offA;
                float z1A = zs[i + 1] + nzArr[i + 1] * offA;

                // Vértices exactos compartidos en orden secuencial perimetral (0A -> 0B -> 1B -> 1A)
                emit3DQuadGradient(vc, mat,
                        x0A, y, z0A, rA, gA, bA, a0A,
                        x0B, y, z0B, rB, gB, bB, a0B,
                        x1B, y, z1B, rB, gB, bB, a1B,
                        x1A, y, z1A, rA, gA, bA, a1A);
            }
        }
    }

    private static float computeSkyWaveRadius(float phiRad, float horizonR) {
        float t = Mth.clamp((phiRad - 0.24f) / 0.88f, 0.0f, 1.0f);
        float s = t * t * (3.0f - 2.0f * t);
        return Mth.lerp(s, 46.5f, horizonR);
    }

    private static float computeRiftClearanceFade(float vx, float vy, float vz, RiftProfile profile) {
        if (profile.activeHalfLen <= 0.1f || vy <= 2.0f) {
            return 1.0f;
        }
        float invProj = Y_PORTAL_PLANE / vy;
        float px = vx * invProj;
        float pz = vz * invProj;

        float dxOut = Math.abs(px) - profile.activeHalfLen;
        if (dxOut >= RIFT_WAVE_CLEAR_FADE) {
            return 1.0f;
        }
        float xMask = dxOut <= 0.0f ? 0.0f : Mth.clamp(dxOut / RIFT_WAVE_CLEAR_FADE, 0.0f, 1.0f);

        float zUp = profile.sampleUpperAt(px) - RIFT_WAVE_CLEAR_MARGIN;
        float zLow = profile.sampleLowerAt(px) + RIFT_WAVE_CLEAR_MARGIN;

        float dzOut = 0.0f;
        if (pz < zUp) {
            dzOut = zUp - pz;
        } else if (pz > zLow) {
            dzOut = pz - zLow;
        }
        if (dzOut >= RIFT_WAVE_CLEAR_FADE) {
            return 1.0f;
        }
        float zMask = Mth.clamp(dzOut / RIFT_WAVE_CLEAR_FADE, 0.0f, 1.0f);
        float m = Math.max(xMask, zMask);
        return m * m * (3.0f - 2.0f * m);
    }

    /**
     * Onda expansiva única, ancha y difuminada de energía rojo brillante (cero líneas blancas duras ni doble anillo)
     * + corona radial prominente de fragmentos rojos en forma de gota/rombo alargado orientados hacia afuera.
     */
    private static void submitCabezazoShockwavesAndSparks(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            long now,
            List<OguhMomentClientManager.CabezazoBurst> bursts,
            float horizonR,
            RiftProfile profile
    ) {
        int segs = 128;

        // 1. Único anillo ancho y muy difuminado de energía rojo brillante detrás de la grieta y la calavera
        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();

            for (OguhMomentClientManager.CabezazoBurst burst : bursts) {
                long dt = now - burst.impactStartMs;
                if (dt < 0L || dt >= 2650L) continue;

                float rt = (float) dt / 2650.0f;
                float decel = 1.0f - (float) Math.pow(1.0f - rt, 3.05);
                float centerPhi = (float) Math.toRadians(Mth.lerp(decel, 8.0f, 105.0f));

                float farT = Mth.clamp((rt - 0.42f) / 0.58f, 0.0f, 1.0f);
                float ringFade = 1.0f - (farT * farT * (3.0f - 2.0f * farT));

                float halfWidthRad = (float) Math.toRadians(Mth.lerp(rt, 7.8f, 13.5f));
                emitSingleWideDiffusedRedWave(vc, mat, horizonR, segs, centerPhi, halfWidthRad, ringFade, profile);
            }
        });
        poseStack.popPose();

        // 2. Corona radial prominente de fragmentos de energía rojo brillante en forma de gota/rombo alargado
        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.eyes(TEX_SPARK_ORB), (pose, vc) -> {
            for (OguhMomentClientManager.CabezazoBurst burst : bursts) {
                long dt = now - burst.impactStartMs;
                if (dt < 0L || dt >= 3650L) continue;

                Random srnd = new Random(burst.seed);
                int shardCount = 96;

                for (int i = 0; i < shardCount; i++) {
                    long delayMs = srnd.nextInt(140);
                    float lifeMs = 2250.0f + srnd.nextFloat() * 1350.0f;
                    float localDt = (float) (dt - delayMs);
                    if (localDt <= 0.0f || localDt >= lifeMs) {
                        srnd.nextFloat(); srnd.nextFloat(); srnd.nextFloat(); srnd.nextFloat(); srnd.nextFloat();
                        continue;
                    }

                    float pt = localDt / lifeMs;
                    float azimuth = (float) (i * Math.PI * 2.0 / shardCount) + (srnd.nextFloat() - 0.5f) * 0.28f;
                    float speedRoll = srnd.nextFloat();
                    float speedFactor = 0.52f + speedRoll * 0.98f;
                    float sizeRoll = srnd.nextFloat();
                    float opacityRoll = 0.62f + 0.38f * srnd.nextFloat();
                    float stretchRoll = srnd.nextFloat();

                    float startDeg = 7.8f + (i % 4) * 1.1f;
                    float maxDeg = Math.min(102.0f, 48.0f + speedFactor * 48.0f);
                    float moveEase = 1.0f - (float) Math.pow(1.0f - pt, 2.55 + speedRoll * 0.75);
                    float phi = (float) Math.toRadians(Mth.lerp(moveEase, startDeg, maxDeg));

                    float r = computeSkyWaveRadius(phi, horizonR) + 0.45f;
                    float cx = r * Mth.sin(phi) * Mth.cos(azimuth);
                    float cy = r * Mth.cos(phi);
                    float cz = r * Mth.sin(phi) * Mth.sin(azimuth);

                    float riftClear = computeRiftClearanceFade(cx, cy, cz, profile);
                    if (riftClear <= 0.015f) continue;

                    float inFade = Mth.clamp(pt / 0.07f, 0.0f, 1.0f);
                    float farPt = Mth.clamp((pt - 0.38f) / 0.62f, 0.0f, 1.0f);
                    float outFade = 1.0f - (farPt * farPt * (3.0f - 2.0f * farPt));
                    float pulse = 0.88f + 0.12f * Mth.sin(dt * 0.017f + i * 1.9f);
                    float alpha = Mth.clamp(inFade * outFade * opacityRoll * pulse * riftClear, 0.0f, 1.0f);
                    if (alpha <= 0.015f) continue;

                    // Fragmentos mucho más visibles con silueta de gota/rombo alargado orientados radialmente hacia afuera
                    float angularWidth = (0.0135f + sizeRoll * 0.0175f) * (1.0f - pt * 0.22f);
                    float stretch = 2.35f + stretchRoll * 1.35f + (1.0f - pt) * speedRoll * 0.90f;
                    float halfWid = r * angularWidth;
                    float halfLen = halfWid * stretch;

                    int gTint = Math.clamp(Math.round(35.0f + sizeRoll * 75.0f), 0, 255);
                    int bTint = Math.clamp(Math.round(45.0f + sizeRoll * 65.0f), 0, 255);

                    emitRadiallyElongatedShardBillboard(vc, pose, cx, cy, cz, azimuth, phi, halfLen, halfWid, alpha, gTint, bTint);
                }
            }
        });
        poseStack.popPose();
    }

    /**
     * Único anillo ancho con perfil de campana suave de 7 paradas radiales compartidas
     * en rojo sangre / rojo brillante puro (sin núcleo blanco duro ni anillos secundarios).
     */
    private static void emitSingleWideDiffusedRedWave(
            VertexConsumer vc,
            Matrix4f mat,
            float horizonR,
            int segs,
            float centerPhi,
            float halfWidth,
            float ringFade,
            RiftProfile profile
    ) {
        if (ringFade <= 0.004f) return;

        float[] stops = {-1.00f, -0.62f, -0.28f, 0.00f, 0.28f, 0.62f, 1.00f};
        float[] stopR = {0.65f, 0.88f, 0.98f, 1.00f, 0.98f, 0.88f, 0.65f};
        float[] stopG = {0.02f, 0.04f, 0.08f, 0.14f, 0.08f, 0.04f, 0.02f};
        float[] stopB = {0.06f, 0.09f, 0.13f, 0.17f, 0.13f, 0.09f, 0.06f};
        float[] stopA = {0.00f, 0.24f, 0.58f, 0.84f, 0.58f, 0.24f, 0.00f};

        int nStops = stops.length;
        float[] yRing = new float[nStops];
        float[] radRing = new float[nStops];
        for (int k = 0; k < nStops; k++) {
            float phi = Math.max(0.02f, centerPhi + stops[k] * halfWidth);
            float r = computeSkyWaveRadius(phi, horizonR);
            yRing[k] = r * Mth.cos(phi);
            radRing[k] = r * Mth.sin(phi);
        }

        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            for (int k = 0; k < nStops - 1; k++) {
                float x00 = c0 * radRing[k], z00 = s0 * radRing[k], y0 = yRing[k];
                float x01 = c0 * radRing[k + 1], z01 = s0 * radRing[k + 1], y1 = yRing[k + 1];
                float x11 = c1 * radRing[k + 1], z11 = s1 * radRing[k + 1];
                float x10 = c1 * radRing[k], z10 = s1 * radRing[k];

                float a00 = stopA[k] * ringFade * computeRiftClearanceFade(x00, y0, z00, profile);
                float a01 = stopA[k + 1] * ringFade * computeRiftClearanceFade(x01, y1, z01, profile);
                float a11 = stopA[k + 1] * ringFade * computeRiftClearanceFade(x11, y1, z11, profile);
                float a10 = stopA[k] * ringFade * computeRiftClearanceFade(x10, y0, z10, profile);

                if (a00 <= 0.002f && a01 <= 0.002f && a11 <= 0.002f && a10 <= 0.002f) {
                    continue;
                }

                emit3DQuadGradient(vc, mat,
                        x00, y0, z00, stopR[k], stopG[k], stopB[k], a00,
                        x01, y1, z01, stopR[k + 1], stopG[k + 1], stopB[k + 1], a01,
                        x11, y1, z11, stopR[k + 1], stopG[k + 1], stopB[k + 1], a11,
                        x10, y0, z10, stopR[k], stopG[k], stopB[k], a10);
            }
        }
    }

    private static void emitRadiallyElongatedShardBillboard(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float cx, float cy, float cz,
            float azimuth,
            float phi,
            float halfLen,
            float halfWid,
            float alpha,
            int gTint,
            int bTint
    ) {
        float ca = Mth.cos(azimuth), sa = Mth.sin(azimuth);
        float cp = Mth.cos(phi), sp = Mth.sin(phi);

        float len = Math.max(1.0E-4f, Mth.sqrt(cx * cx + cy * cy + cz * cz));
        float fx = -cx / len, fy = -cy / len, fz = -cz / len;

        float dirX = cp * ca;
        float dirY = -sp;
        float dirZ = cp * sa;
        float dotF = dirX * fx + dirY * fy + dirZ * fz;
        float rx = dirX - dotF * fx;
        float ry = dirY - dotF * fy;
        float rz = dirZ - dotF * fz;
        float rLen = Mth.sqrt(rx * rx + ry * ry + rz * rz);
        if (rLen < 1.0E-4f) {
            rx = ca; ry = 0.0f; rz = sa;
            rLen = Math.max(1.0E-4f, Mth.sqrt(rx * rx + rz * rz));
        }
        rx = (rx / rLen) * halfLen;
        ry = (ry / rLen) * halfLen;
        rz = (rz / rLen) * halfLen;

        float tx = fy * rz - fz * ry;
        float ty = fz * rx - fx * rz;
        float tz = fx * ry - fy * rx;
        float tLen = Math.max(1.0E-4f, Mth.sqrt(tx * tx + ty * ty + tz * tz));
        tx = (tx / tLen) * halfWid;
        ty = (ty / tLen) * halfWid;
        tz = (tz / tLen) * halfWid;

        int argb = ARGB.color(Math.clamp(Math.round(alpha * 255.0f), 0, 255), 255, gTint, bTint);

        emitTexturedQuadDoubleSided(vc, pose,
                cx - rx - tx, cy - ry - ty, cz - rz - tz, 0.0f, 1.0f,
                cx + rx - tx, cy + ry - ty, cz + rz - tz, 1.0f, 1.0f,
                cx + rx + tx, cy + ry + ty, cz + rz + tz, 1.0f, 0.0f,
                cx - rx + tx, cy - ry + ty, cz - rz + tz, 0.0f, 0.0f,
                argb, fx, fy, fz);
    }

    private static void emit3DQuadGradient(
            VertexConsumer vc,
            Matrix4f mat,
            float x0, float y0, float z0, float r0, float g0, float b0, float a0,
            float x1, float y1, float z1, float r1, float g1, float b1, float a1,
            float x2, float y2, float z2, float r2, float g2, float b2, float a2,
            float x3, float y3, float z3, float r3, float g3, float b3, float a3
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x1, y1, z1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x2, y2, z2).setColor(r2, g2, b2, a2);
        vc.addVertex(mat, x3, y3, z3).setColor(r3, g3, b3, a3);

        vc.addVertex(mat, x3, y3, z3).setColor(r3, g3, b3, a3);
        vc.addVertex(mat, x2, y2, z2).setColor(r2, g2, b2, a2);
        vc.addVertex(mat, x1, y1, z1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
    }

    private static void emitTexturedQuadDoubleSided(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float x0, float y0, float z0, float u0, float v0,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            int argb,
            float nx, float ny, float nz
    ) {
        vc.addVertex(pose, x0, y0, z0).setColor(argb).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(argb).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(argb).setUv(u2, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(argb).setUv(u3, v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);

        vc.addVertex(pose, x3, y3, z3).setColor(argb).setUv(u3, v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(argb).setUv(u2, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(argb).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x0, y0, z0).setColor(argb).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }
}
