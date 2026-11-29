package com.luishugomod01.client.vfx;

import com.luishugomod01.network.ImpactoEscudoPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Escudo Hexagonal Geodésico Sci-Fi / Arcano (Poliedro de Goldberg: 162 celdas hexagonales/pentagonales):
 * - Permanece 100% invisible en reposo.
 * - Al recibir un impacto a distancia, se enciende en el punto exacto del golpe y propaga una
 *   onda hexagonal luminosa con halo Fresnel y chispas radiales alrededor de toda la esfera.
 * - Si el mob golpeado está siendo asistido por una Bruja Reflectante, traza además un pulso
 *   energético desde la bruja hacia el escudo del mob.
 */
public final class ReflectShieldWorldRenderer {

    private static final long IMPACT_DURATION_MS = 940L;

    private static final class HexCell {
        final float nx, ny, nz;
        final float[][] outer; // [k][3] vértices exteriores del hexágono/pentágono
        final float[][] inner; // [k][3] vértices interiores para el borde luminoso nítido

        HexCell(float nx, float ny, float nz, float[][] outer, float[][] inner) {
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
            this.outer = outer;
            this.inner = inner;
        }
    }

    private static final class ActiveImpact {
        final int defenderId;
        final int sourceWitchId;
        final float hitX, hitY, hitZ;
        final long startMs;

        ActiveImpact(ImpactoEscudoPayload p) {
            this.defenderId = p.defenderEntityId();
            this.sourceWitchId = p.sourceWitchEntityId();
            float len = Mth.sqrt(p.hitDirX() * p.hitDirX() + p.hitDirY() * p.hitDirY() + p.hitDirZ() * p.hitDirZ());
            if (len > 1.0E-4f) {
                this.hitX = p.hitDirX() / len;
                this.hitY = p.hitDirY() / len;
                this.hitZ = p.hitDirZ() / len;
            } else {
                this.hitX = 0.0f;
                this.hitY = 0.2f;
                this.hitZ = 1.0f;
            }
            this.startMs = System.currentTimeMillis();
        }
    }

    private static final List<HexCell> GOLDBERG_CELLS = buildGoldbergHexSphere();
    private static final List<ActiveImpact> ACTIVE_IMPACTS = new ArrayList<>();

    private ReflectShieldWorldRenderer() {}

    public static void registrarImpacto(ImpactoEscudoPayload payload) {
        if (ACTIVE_IMPACTS.size() >= 28) {
            ACTIVE_IMPACTS.removeFirst();
        }
        ACTIVE_IMPACTS.add(new ActiveImpact(payload));
    }

    public static void reset() {
        ACTIVE_IMPACTS.clear();
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (ACTIVE_IMPACTS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        ClientLevel level = mc.level;
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = cameraState.pos;
        long now = System.currentTimeMillis();

        Iterator<ActiveImpact> it = ACTIVE_IMPACTS.iterator();
        while (it.hasNext()) {
            ActiveImpact imp = it.next();
            long elapsed = now - imp.startMs;
            if (elapsed >= IMPACT_DURATION_MS) {
                it.remove();
                continue;
            }
            if (elapsed < 0L) {
                continue;
            }

            Entity defEnt = level.getEntity(imp.defenderId);
            if (!(defEnt instanceof LivingEntity defender) || !defender.isAlive()) {
                it.remove();
                continue;
            }

            double entX = Mth.lerp(partialTick, defender.xo, defender.getX());
            double entY = Mth.lerp(partialTick, defender.yo, defender.getY()) + defender.getBbHeight() * 0.52;
            double entZ = Mth.lerp(partialTick, defender.zo, defender.getZ());

            double dx = entX - camPos.x;
            double dy = entY - camPos.y;
            double dz = entZ - camPos.z;
            if (dx * dx + dy * dy + dz * dz > 76.0 * 76.0) {
                continue;
            }

            float t = (float) elapsed / (float) IMPACT_DURATION_MS;
            float fadeEnv = t < 0.08f
                    ? (t / 0.08f)
                    : Mth.clamp(1.0f - (float) Math.pow((t - 0.08f) / 0.92f, 2.0), 0.0f, 1.0f);
            if (fadeEnv <= 0.005f) {
                continue;
            }

            // Escala esférica/elipsoidal envolviendo limpiamente el cuerpo de la bruja o mob protegido
            float expand = 1.0f + 0.045f * Mth.sin(t * Mth.PI);
            float radXZ = Math.max(0.92f, defender.getBbWidth() * 1.05f) * expand;
            float radY = Math.max(1.12f, defender.getBbHeight() * 0.68f) * expand;

            // La onda nace en el ángulo 0 (punto exacto del impacto) y recorre 0 -> PI hasta rodear por completo al mob
            float easedWave = 1.0f - (1.0f - t) * (1.0f - t);
            float waveAngle = easedWave * ((float) Math.PI + 0.75f);

            // Vector hacia la cámara para el brillo de borde Fresnel (esfera derecha de la referencia)
            float toCamLen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float viewX = toCamLen > 1.0E-4f ? (float) (-dx / toCamLen) : 0.0f;
            float viewY = toCamLen > 1.0E-4f ? (float) (-dy / toCamLen) : 0.0f;
            float viewZ = toCamLen > 1.0E-4f ? (float) (-dz / toCamLen) : 1.0f;

            poseStack.pushPose();
            poseStack.translate(dx, dy, dz);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();

                // Paleta Sci-Fi / Arcana Cian-Eléctrico idéntica a la imagen de referencia:
                // - Núcleo de impacto blanco-cian (#C8FFFF)
                // - Bordes hexagonales cian brillante (#28F0FF)
                // - Relleno y halo Fresnel azul-cian energético (#0096FF -> #00E5FF)
                for (HexCell cell : GOLDBERG_CELLS) {
                    float cosTheta = Mth.clamp(cell.nx * imp.hitX + cell.ny * imp.hitY + cell.nz * imp.hitZ, -1.0f, 1.0f);
                    float theta = (float) Math.acos(cosTheta);

                    // Si el frente de onda aún no llega a este hexágono, permanece invisible
                    if (theta > waveAngle + 0.34f) {
                        continue;
                    }

                    // 1. Destello intenso en el epicentro exacto del proyectil
                    float spotFade = Math.max(0.0f, 1.0f - t * 2.1f);
                    float spot = (float) Math.exp(-theta * theta * 4.6f) * spotFade;

                    // 2. Frente de onda viajando desde el impacto alrededor de todo el cuerpo
                    float deltaWave = theta - waveAngle;
                    float waveFront = (float) Math.exp(-(deltaWave * deltaWave) / 0.14f);

                    // 3. Estela hexagonal envolvente detrás del frente de onda
                    float wake = 0.0f;
                    if (theta <= waveAngle) {
                        float behind = (waveAngle - theta) / (float) Math.PI;
                        wake = Mth.clamp(0.46f * (1.0f - behind * 0.72f), 0.0f, 0.46f);
                    }

                    float activation = Mth.clamp(spot * 1.25f + waveFront * 0.95f + wake, 0.0f, 1.35f) * fadeEnv;
                    if (activation <= 0.012f) {
                        continue;
                    }

                    // Factor Fresnel: brilla más en el contorno exterior de la esfera (como la esfera derecha de la imagen)
                    float ndotv = Math.abs(cell.nx * viewX + cell.ny * viewY + cell.nz * viewZ);
                    float fresnel = (float) Math.pow(1.0f - Mth.clamp(ndotv, 0.0f, 1.0f), 2.1f);

                    float hotMix = Mth.clamp(spot + waveFront * 0.55f, 0.0f, 1.0f);
                    float edgeR = Mth.lerp(hotMix, 0.08f, 0.82f);
                    float edgeG = Mth.lerp(hotMix, 0.88f, 1.00f);
                    float edgeB = 1.00f;
                    float edgeAlpha = Mth.clamp((0.26f + 0.32f * fresnel) * activation, 0.0f, 0.78f);

                    float fillR = Mth.lerp(hotMix, 0.02f, 0.45f);
                    float fillG = Mth.lerp(hotMix, 0.56f, 0.94f);
                    float fillB = 1.00f;
                    float fillAlpha = Mth.clamp((0.035f + 0.14f * fresnel + 0.09f * spot) * activation, 0.0f, 0.34f);

                    int kLen = cell.outer.length;
                    float cxCell = cell.nx * radXZ;
                    float cyCell = cell.ny * radY;
                    float czCell = cell.nz * radXZ;

                    for (int k = 0; k < kLen; k++) {
                        int kn = (k + 1) % kLen;
                        float[] o0 = cell.outer[k];
                        float[] o1 = cell.outer[kn];
                        float[] i0 = cell.inner[k];
                        float[] i1 = cell.inner[kn];

                        // Borde luminoso nítido de cada hexágono
                        emitQuadTwoSided(vc, mat,
                                i0[0] * radXZ, i0[1] * radY, i0[2] * radXZ, edgeR, edgeG, edgeB, edgeAlpha * 0.75f,
                                o0[0] * radXZ, o0[1] * radY, o0[2] * radXZ, edgeR, edgeG, edgeB, edgeAlpha,
                                o1[0] * radXZ, o1[1] * radY, o1[2] * radXZ, edgeR, edgeG, edgeB, edgeAlpha,
                                i1[0] * radXZ, i1[1] * radY, i1[2] * radXZ, edgeR, edgeG, edgeB, edgeAlpha * 0.75f);

                        // Relleno translúcido energético interior + halo Fresnel
                        if (fillAlpha > 0.008f) {
                            emitTriTwoSided(vc, mat,
                                    cxCell, cyCell, czCell, fillR, fillG, fillB, fillAlpha * 0.65f,
                                    i0[0] * radXZ, i0[1] * radY, i0[2] * radXZ, fillR, fillG, fillB, fillAlpha,
                                    i1[0] * radXZ, i1[1] * radY, i1[2] * radXZ, fillR, fillG, fillB, fillAlpha);
                        }
                    }
                }

                // 4. Destellos / líneas de energía radiales disparándose desde el punto de impacto (como en la imagen)
                if (t < 0.62f) {
                    float sparkT = t / 0.62f;
                    float sparkAlpha = (1.0f - sparkT) * (1.0f - sparkT) * 0.75f;
                    drawImpactRadialStreaks(vc, mat, imp.hitX, imp.hitY, imp.hitZ, radXZ, radY, sparkT, sparkAlpha);
                }
            });
            poseStack.popPose();

            // 5. Complemento visual táctico: si el golpe fue contra un mob protegido por una Bruja,
            // trazar un haz energético cian conectando a la Bruja con el escudo del mob durante el impacto
            if (imp.sourceWitchId != -1 && imp.sourceWitchId != imp.defenderId && t < 0.75f) {
                Entity witchEnt = level.getEntity(imp.sourceWitchId);
                if (witchEnt instanceof LivingEntity witch && witch.isAlive()) {
                    double wx = Mth.lerp(partialTick, witch.xo, witch.getX()) - camPos.x;
                    double wy = Mth.lerp(partialTick, witch.yo, witch.getY()) + witch.getBbHeight() * 0.65 - camPos.y;
                    double wz = Mth.lerp(partialTick, witch.zo, witch.getZ()) - camPos.z;
                    float linkAlpha = (1.0f - t / 0.75f) * 0.52f;
                    submitSupportTetherBeam(poseStack, collector, wx, wy, wz, dx, dy, dz, linkAlpha);
                }
            }
        }
    }

    private static void drawImpactRadialStreaks(
            VertexConsumer vc,
            Matrix4f mat,
            float hx, float hy, float hz,
            float radXZ, float radY,
            float sparkT,
            float alpha
    ) {
        // Base ortonormal tangente al punto de impacto
        float upX = Math.abs(hy) < 0.9f ? 0.0f : 1.0f;
        float upY = Math.abs(hy) < 0.9f ? 1.0f : 0.0f;
        float upZ = 0.0f;

        float tx = upY * hz - upZ * hy;
        float ty = upZ * hx - upX * hz;
        float tz = upX * hy - upY * hx;
        float tLen = Mth.sqrt(tx * tx + ty * ty + tz * tz);
        if (tLen < 1.0E-4f) return;
        tx /= tLen; ty /= tLen; tz /= tLen;

        float bx = hy * tz - hz * ty;
        float by = hz * tx - hx * tz;
        float bz = hx * ty - hy * tx;

        int rays = 14;
        for (int i = 0; i < rays; i++) {
            float ang = (float) (i * Math.PI * 2.0 / rays) + (i % 2) * 0.18f;
            float spread = 0.28f + (i % 3) * 0.22f;
            float ca = Mth.cos(ang), sa = Mth.sin(ang);

            float dirX = hx + (tx * ca + bx * sa) * spread;
            float dirY = hy + (ty * ca + by * sa) * spread;
            float dirZ = hz + (tz * ca + bz * sa) * spread;
            float dLen = Mth.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
            dirX /= dLen; dirY /= dLen; dirZ /= dLen;

            float startDist = 1.00f + sparkT * 0.22f;
            float endDist = startDist + 0.32f + (i % 3) * 0.16f;
            float w = 0.022f;

            float sx = dirX * radXZ * startDist;
            float sy = dirY * radY * startDist;
            float sz = dirZ * radXZ * startDist;

            float ex = dirX * radXZ * endDist;
            float ey = dirY * radY * endDist;
            float ez = dirZ * radXZ * endDist;

            float px = (-sa * tx + ca * bx) * w;
            float py = (-sa * ty + ca * by) * w;
            float pz = (-sa * tz + ca * bz) * w;

            emitQuadTwoSided(vc, mat,
                    sx - px, sy - py, sz - pz, 0.72f, 0.98f, 1.0f, alpha,
                    sx + px, sy + py, sz + pz, 0.72f, 0.98f, 1.0f, alpha,
                    ex + px * 0.3f, ey + py * 0.3f, ez + pz * 0.3f, 0.10f, 0.82f, 1.0f, 0.0f,
                    ex - px * 0.3f, ey - py * 0.3f, ez - pz * 0.3f, 0.10f, 0.82f, 1.0f, 0.0f);
        }
    }

    private static void submitSupportTetherBeam(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            float alpha
    ) {
        if (alpha <= 0.01f) return;
        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int segs = 10;
            float halfW = 0.045f;
            for (int i = 0; i < segs; i++) {
                float u0 = (float) i / segs;
                float u1 = (float) (i + 1) / segs;

                float ax = (float) Mth.lerp(u0, x0, x1);
                float ay = (float) Mth.lerp(u0, y0, y1) + Mth.sin(u0 * Mth.PI) * 0.42f;
                float az = (float) Mth.lerp(u0, z0, z1);

                float bx = (float) Mth.lerp(u1, x0, x1);
                float by = (float) Mth.lerp(u1, y0, y1) + Mth.sin(u1 * Mth.PI) * 0.42f;
                float bz = (float) Mth.lerp(u1, z0, z1);

                emitQuadTwoSided(vc, mat,
                        ax, ay - halfW, az, 0.18f, 0.90f, 1.0f, alpha,
                        ax, ay + halfW, az, 0.75f, 0.98f, 1.0f, alpha,
                        bx, by + halfW, bz, 0.75f, 0.98f, 1.0f, alpha,
                        bx, by - halfW, bz, 0.18f, 0.90f, 1.0f, alpha);
                emitQuadTwoSided(vc, mat,
                        ax - halfW, ay, az, 0.18f, 0.90f, 1.0f, alpha * 0.8f,
                        ax + halfW, ay, az, 0.75f, 0.98f, 1.0f, alpha * 0.8f,
                        bx + halfW, by, bz, 0.75f, 0.98f, 1.0f, alpha * 0.8f,
                        bx - halfW, by, bz, 0.18f, 0.90f, 1.0f, alpha * 0.8f);
            }
        });
        poseStack.popPose();
    }

    private static void emitQuadTwoSided(
            VertexConsumer vc, Matrix4f mat,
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

    private static void emitTriTwoSided(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0, float r0, float g0, float b0, float a0,
            float x1, float y1, float z1, float r1, float g1, float b1, float a1,
            float x2, float y2, float z2, float r2, float g2, float b2, float a2
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x1, y1, z1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x2, y2, z2).setColor(r2, g2, b2, a2);
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);

        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x2, y2, z2).setColor(r2, g2, b2, a2);
        vc.addVertex(mat, x1, y1, z1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
    }

    /**
     * Construye el poliedro dual de Goldberg (150 hexágonos regulares + 12 pentágonos)
     * subdividiendo un icosaedro 2 veces sobre la esfera unitaria.
     */
    private static List<HexCell> buildGoldbergHexSphere() {
        List<float[]> verts = new ArrayList<>();
        float phi = (1.0f + (float) Math.sqrt(5.0)) * 0.5f;
        float[][] baseVerts = {
                {-1,  phi, 0}, { 1,  phi, 0}, {-1, -phi, 0}, { 1, -phi, 0},
                { 0, -1,  phi}, { 0,  1,  phi}, { 0, -1, -phi}, { 0,  1, -phi},
                { phi, 0, -1}, { phi, 0,  1}, {-phi, 0, -1}, {-phi, 0,  1}
        };
        for (float[] v : baseVerts) {
            verts.add(norm3(v[0], v[1], v[2]));
        }

        List<int[]> faces = new ArrayList<>(List.of(
                new int[]{0, 11, 5}, new int[]{0, 5, 1}, new int[]{0, 1, 7}, new int[]{0, 7, 10}, new int[]{0, 10, 11},
                new int[]{1, 5, 9}, new int[]{5, 11, 4}, new int[]{11, 10, 2}, new int[]{10, 7, 6}, new int[]{7, 1, 8},
                new int[]{3, 9, 4}, new int[]{3, 4, 2}, new int[]{3, 2, 6}, new int[]{3, 6, 8}, new int[]{3, 8, 9},
                new int[]{4, 9, 5}, new int[]{2, 4, 11}, new int[]{6, 2, 10}, new int[]{8, 6, 7}, new int[]{9, 8, 1}
        ));

        for (int sub = 0; sub < 2; sub++) {
            Map<Long, Integer> midCache = new HashMap<>();
            List<int[]> nextFaces = new ArrayList<>(faces.size() * 4);
            for (int[] f : faces) {
                int a = f[0], b = f[1], c = f[2];
                int ab = midpointIndex(verts, midCache, a, b);
                int bc = midpointIndex(verts, midCache, b, c);
                int ca = midpointIndex(verts, midCache, c, a);
                nextFaces.add(new int[]{a, ab, ca});
                nextFaces.add(new int[]{b, bc, ab});
                nextFaces.add(new int[]{c, ca, bc});
                nextFaces.add(new int[]{ab, bc, ca});
            }
            faces = nextFaces;
        }

        int vCount = verts.size();
        List<List<float[]>> incidentCentroids = new ArrayList<>(vCount);
        for (int i = 0; i < vCount; i++) {
            incidentCentroids.add(new ArrayList<>(6));
        }

        for (int[] f : faces) {
            float[] va = verts.get(f[0]);
            float[] vb = verts.get(f[1]);
            float[] vc = verts.get(f[2]);
            float[] centroid = norm3(va[0] + vb[0] + vc[0], va[1] + vb[1] + vc[1], va[2] + vb[2] + vc[2]);
            incidentCentroids.get(f[0]).add(centroid);
            incidentCentroids.get(f[1]).add(centroid);
            incidentCentroids.get(f[2]).add(centroid);
        }

        List<HexCell> cells = new ArrayList<>(vCount);
        for (int i = 0; i < vCount; i++) {
            float[] n = verts.get(i);
            List<float[]> pts = incidentCentroids.get(i);
            if (pts.size() < 5) continue;

            // Ordenar los centroides cíclicamente alrededor de la normal n
            float rx = Math.abs(n[1]) < 0.9f ? 0.0f : 1.0f;
            float ry = Math.abs(n[1]) < 0.9f ? 1.0f : 0.0f;
            float rz = 0.0f;

            float[] uAxis = norm3(ry * n[2] - rz * n[1], rz * n[0] - rx * n[2], rx * n[1] - ry * n[0]);
            float[] vAxis = norm3(n[1] * uAxis[2] - n[2] * uAxis[1], n[2] * uAxis[0] - n[0] * uAxis[2], n[0] * uAxis[1] - n[1] * uAxis[0]);

            pts.sort((p1, p2) -> {
                double a1 = Math.atan2(dot3(p1, vAxis), dot3(p1, uAxis));
                double a2 = Math.atan2(dot3(p2, vAxis), dot3(p2, uAxis));
                return Double.compare(a1, a2);
            });

            int kLen = pts.size();
            float[][] outer = new float[kLen][3];
            float[][] inner = new float[kLen][3];
            for (int k = 0; k < kLen; k++) {
                float[] p = pts.get(k);
                // Pequeña separación entre celdas vecinas para que la malla hexagonal se lea ultra nítida
                outer[k] = norm3(
                        Mth.lerp(0.04f, p[0], n[0]),
                        Mth.lerp(0.04f, p[1], n[1]),
                        Mth.lerp(0.04f, p[2], n[2])
                );
                inner[k] = norm3(
                        Mth.lerp(0.20f, p[0], n[0]),
                        Mth.lerp(0.20f, p[1], n[1]),
                        Mth.lerp(0.20f, p[2], n[2])
                );
            }
            cells.add(new HexCell(n[0], n[1], n[2], outer, inner));
        }
        return cells;
    }

    private static int midpointIndex(List<float[]> verts, Map<Long, Integer> cache, int i1, int i2) {
        long min = Math.min(i1, i2);
        long max = Math.max(i1, i2);
        long key = (min << 32) | max;
        Integer existing = cache.get(key);
        if (existing != null) return existing;

        float[] v1 = verts.get(i1);
        float[] v2 = verts.get(i2);
        float[] mid = norm3((v1[0] + v2[0]) * 0.5f, (v1[1] + v2[1]) * 0.5f, (v1[2] + v2[2]) * 0.5f);
        int idx = verts.size();
        verts.add(mid);
        cache.put(key, idx);
        return idx;
    }

    private static float[] norm3(float x, float y, float z) {
        float l = Mth.sqrt(x * x + y * y + z * z);
        return l > 1.0E-6f ? new float[]{x / l, y / l, z / l} : new float[]{0.0f, 1.0f, 0.0f};
    }

    private static float dot3(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }
}
