package com.luishugomod01.client.lugo;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.network.SillasLocasSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class SillasLocasWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static final int DISC_LAT = 8;
    private static final int DISC_LON = 16;
    private static final float[][][] UNIT_DISC = buildSphere(DISC_LAT, DISC_LON);
    private static final long TRAIL_DURATION_MS = 650L;
    private static final int MAX_TRAILS = 48;

    private static final float[][] CONFETTI_COLORS = {
            {1.0F, 0.16F, 0.91F},
            {0.0F, 0.94F, 1.0F},
            {1.0F, 0.82F, 0.18F},
            {0.17F, 1.0F, 0.47F},
            {0.62F, 0.31F, 0.93F},
            {1.0F, 0.98F, 1.0F}
    };

    private static final class FloorTrail {
        final int gx;
        final int gz;
        long stampMs;
        float r;
        float g;
        float b;
        boolean boosted;

        FloorTrail(int gx, int gz, long stampMs, float r, float g, float b) {
            this.gx = gx;
            this.gz = gz;
            this.stampMs = stampMs;
            this.r = r;
            this.g = g;
            this.b = b;
        }
    }

    private static final Map<Long, FloorTrail> FLOOR_TRAILS = new HashMap<>();

    private SillasLocasWorldRenderer() {
    }

    public static void resetTrails() {
        FLOOR_TRAILS.clear();
    }

    private static float[][][] buildSphere(int lat, int lon) {
        float[][][] g = new float[lat + 1][lon + 1][3];
        for (int i = 0; i <= lat; i++) {
            double theta = (Math.PI * i) / lat;
            float sinT = (float) Math.sin(theta);
            float cosT = (float) Math.cos(theta);
            for (int j = 0; j <= lon; j++) {
                double phi = (Math.PI * 2.0D * j) / lon;
                g[i][j][0] = sinT * (float) Math.cos(phi);
                g[i][j][1] = cosT;
                g[i][j][2] = sinT * (float) Math.sin(phi);
            }
        }
        return g;
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!SillasLocasClientManager.isActive()) {
            return;
        }
        SillasLocasSyncPayload p = SillasLocasClientManager.getPayload();
        if (p == null) {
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
        long nowAbs = System.currentTimeMillis();
        long nowRel = SillasLocasClientManager.getRelativeTimeMs();
        float beatPulse = SillasLocasClientManager.getBeatPulse();
        float[] theme = new float[3];
        SillasLocasClientManager.getClubThemeFloats(theme);

        for (SillasLocasClientManager.BotVisualState bs : SillasLocasClientManager.getBots()) {
            if (!bs.eliminado) {
                SillasLocasClientManager.updateBotInterpolation(bs, nowAbs);
            }
        }

        if (p.fase() == SillasLocasSyncPayload.FASE_BAILE) {
            recordFloorTrails(mc, p, nowAbs, theme);
        }

        renderDiscoBallSolid(poseStack, collector, p, camPos, nowRel, beatPulse, theme);
        renderEqualizerBarsSolid(poseStack, collector, p, camPos, nowRel, beatPulse, theme);
        if (p.sillas() != null) {
            for (SillasLocasSyncPayload.SillaEstado se : p.sillas()) {
                renderVipChairSolid(poseStack, collector, se, p, camPos, nowRel, theme);
            }
        }
        for (SillasLocasClientManager.BotVisualState bs : SillasLocasClientManager.getBots()) {
            if (!bs.eliminado) {
                renderDiscoBotSolid(poseStack, collector, bs, p.fase(), beatPulse, camPos);
            }
        }
        if (p.fase() == SillasLocasSyncPayload.FASE_CELEBRACION) {
            renderCelebrationConfettiSolid(poseStack, collector, p, camPos, nowRel);
        }

        renderFloorTrailsAdditive(poseStack, collector, p.floorY(), camPos, nowAbs);
        if (p.fase() == SillasLocasSyncPayload.FASE_BAILE) {
            renderDanceFlowChevronsAdditive(poseStack, collector, p, camPos, nowRel, theme);
        }
        renderDanceRingAdditive(poseStack, collector, p, camPos, beatPulse, theme);
        if (p.penalizados() != null && !p.penalizados().isEmpty()) {
            for (SillasLocasSyncPayload.PenalizadoEstado pe : p.penalizados()) {
                renderPenaltyIndicatorAdditive(poseStack, collector, pe, p.floorY(), camPos, nowRel);
            }
        }
        renderDiscoBallLightsAdditive(poseStack, collector, p, camPos, nowRel, beatPulse, theme);
        if (p.sillas() != null) {
            for (SillasLocasSyncPayload.SillaEstado se : p.sillas()) {
                renderChairLightsAdditive(poseStack, collector, se, p, camPos, theme);
            }
        }
        if (p.fase() == SillasLocasSyncPayload.FASE_VEREDICTO && p.eliminados() != null) {
            for (SillasLocasSyncPayload.EliminadoEstado ee : p.eliminados()) {
                renderRedSpotlightAdditive(poseStack, collector, ee.x(), ee.y(), ee.z(), camPos, nowRel);
            }
        }
        for (SillasLocasClientManager.BotVisualState bs : SillasLocasClientManager.getBots()) {
            if (!bs.eliminado && p.fase() == SillasLocasSyncPayload.FASE_VEREDICTO && !bs.sentado) {
                renderRedSpotlightAdditive(poseStack, collector, bs.x, bs.y, bs.z, camPos, nowRel);
            }
        }
    }

    private static void recordFloorTrails(Minecraft mc, SillasLocasSyncPayload p, long nowAbs, float[] theme) {
        if (mc.level != null) {
            boolean ritmoBoost = SillasLocasClientManager.getEstadoRitmoLocal() == SillasLocasSyncPayload.RITMO_ACTIVO;
            for (AbstractClientPlayer cp : mc.level.players()) {
                double dx = cp.getX() - p.centerX();
                double dz = cp.getZ() - p.centerZ();
                double r = Math.hypot(dx, dz);
                if (r >= p.danceRingMinR() - 0.5D && r <= p.arenaRadius() - 0.5D && cp.getY() <= p.floorY() + 1.0D) {
                    boolean esLocal = mc.player != null && mc.player.getUUID().equals(cp.getUUID());
                    if (esLocal && ritmoBoost) {
                        addTrail(cp.getX(), cp.getZ(), nowAbs, Mth.lerp(0.35F, theme[0], 1.0F), Mth.lerp(0.35F, theme[1], 1.0F), Mth.lerp(0.35F, theme[2], 1.0F), true);
                    } else {
                        addTrail(cp.getX(), cp.getZ(), nowAbs, theme[0], theme[1], theme[2], false);
                    }
                }
            }
        }
        for (SillasLocasClientManager.BotVisualState bs : SillasLocasClientManager.getBots()) {
            if (bs.eliminado || bs.sentado) {
                continue;
            }
            float br = ((bs.colorRgb >> 16) & 0xFF) / 255.0F;
            float bg = ((bs.colorRgb >> 8) & 0xFF) / 255.0F;
            float bb = (bs.colorRgb & 0xFF) / 255.0F;
            addTrail(bs.x, bs.z, nowAbs, br, bg, bb, false);
        }
    }

    private static void addTrail(double x, double z, long nowAbs, float r, float g, float b, boolean boosted) {
        int gx = Mth.floor(x / 2.0D);
        int gz = Mth.floor(z / 2.0D);
        long key = ((long) gx << 32) | (gz & 0xFFFFFFFFL);
        FloorTrail existing = FLOOR_TRAILS.get(key);
        if (existing != null) {
            existing.stampMs = nowAbs;
            existing.r = r;
            existing.g = g;
            existing.b = b;
            existing.boosted = boosted;
            return;
        }
        if (FLOOR_TRAILS.size() >= MAX_TRAILS) {
            return;
        }
        FloorTrail ft = new FloorTrail(gx, gz, nowAbs, r, g, b);
        ft.boosted = boosted;
        FLOOR_TRAILS.put(key, ft);
    }

    private static void renderDiscoBallSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, long nowRel, float beatPulse, float[] theme
    ) {
        boolean baile = p.fase() == SillasLocasSyncPayload.FASE_BAILE;
        boolean amague = p.fase() == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA;
        boolean veredicto = p.fase() == SillasLocasSyncPayload.FASE_VEREDICTO;
        boolean celeb = p.fase() == SillasLocasSyncPayload.FASE_CELEBRACION;

        float spin = baile ? (nowRel * 0.065F) : (celeb ? (nowRel * 0.095F) : (amague ? ((nowRel * 0.015F) % 360.0F) : (nowRel * 0.018F)));
        float ballRadius = 1.82F + beatPulse * 0.08F;
        double ballY = p.floorY() + 14.0D;

        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, ballY - camPos.y, p.centerZ() - camPos.z);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, -0.09F, ballRadius, -0.09F, 0.09F, 7.2F, 0.09F, 0.10F, 0.11F, 0.16F, 1.0F);
        });

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, spin);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            long timeBucket = nowRel / 65L;
            for (int i = 0; i < DISC_LAT; i++) {
                for (int j = 0; j < DISC_LON; j++) {
                    float[] v00 = UNIT_DISC[i][j];
                    float[] v01 = UNIT_DISC[i][j + 1];
                    float[] v11 = UNIT_DISC[i + 1][j + 1];
                    float[] v10 = UNIT_DISC[i + 1][j];
                    int glint = Math.floorMod(i * 13 + j * 19 + (int) timeBucket, 8);
                    float cr;
                    float cg;
                    float cb;
                    if (veredicto) {
                        cr = (glint <= 1) ? 1.0F : 0.65F;
                        cg = (glint <= 1) ? 0.50F : 0.12F;
                        cb = (glint <= 1) ? 0.50F : 0.14F;
                    } else if (glint <= 1) {
                        cr = 1.0F;
                        cg = 1.0F;
                        cb = 1.0F;
                    } else if (glint == 2 && (baile || celeb)) {
                        cr = celeb ? 1.0F : Mth.lerp(0.45F, theme[0], 1.0F);
                        cg = celeb ? 0.90F : Mth.lerp(0.45F, theme[1], 1.0F);
                        cb = celeb ? 0.32F : Mth.lerp(0.45F, theme[2], 1.0F);
                    } else if (glint % 2 == 0) {
                        cr = 0.92F;
                        cg = 0.95F;
                        cb = 1.0F;
                    } else {
                        cr = 0.66F;
                        cg = 0.72F;
                        cb = 0.84F;
                    }
                    drawQuad(vc, pose,
                            v00[0] * ballRadius, v00[1] * ballRadius, v00[2] * ballRadius,
                            v01[0] * ballRadius, v01[1] * ballRadius, v01[2] * ballRadius,
                            v11[0] * ballRadius, v11[1] * ballRadius, v11[2] * ballRadius,
                            v10[0] * ballRadius, v10[1] * ballRadius, v10[2] * ballRadius,
                            v00[0], v00[1], v00[2], cr, cg, cb, 1.0F);
                }
            }
        });
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderEqualizerBarsSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, long nowRel, float beatPulse, float[] theme
    ) {
        if (p.fase() == SillasLocasSyncPayload.FASE_VEREDICTO) {
            return;
        }
        boolean activo = p.fase() == SillasLocasSyncPayload.FASE_BAILE || p.fase() == SillasLocasSyncPayload.FASE_CELEBRACION;
        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, p.floorY() + 3.2D - camPos.y, (p.centerZ() - p.arenaRadius() - 1.05D) - camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            int bars = 12;
            float spacing = 0.72F;
            float startX = -((bars - 1) * spacing) * 0.5F;
            for (int i = 0; i < bars; i++) {
                float wave = Math.abs(Mth.sin(nowRel * 0.008F + i * 0.75F));
                float h = activo ? (1.2F + wave * 3.8F + beatPulse * 1.4F) : 0.65F;
                float x0 = startX + i * spacing - 0.22F;
                float x1 = x0 + 0.44F;
                float dim = activo ? 1.0F : 0.45F;
                float cr = (((i & 1) == 0) ? theme[0] : Mth.lerp(0.4F, theme[0], 1.0F)) * dim;
                float cg = (((i & 1) == 0) ? theme[1] : Mth.lerp(0.4F, theme[1], 1.0F)) * dim;
                float cb = (((i & 1) == 0) ? theme[2] : Mth.lerp(0.4F, theme[2], 1.0F)) * dim;
                drawSolidBox(vc, pose, x0, 0.0F, -0.08F, x1, h, 0.08F, cr, cg, cb, 1.0F);
            }
        });
        poseStack.popPose();
    }

    private static void renderVipChairSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload.SillaEstado se, SillasLocasSyncPayload p,
            Vec3 camPos, long nowRel, float[] theme
    ) {
        float cr = ((se.colorRgb() >> 16) & 0xFF) / 255.0F;
        float cg = ((se.colorRgb() >> 8) & 0xFF) / 255.0F;
        float cb = (se.colorRgb() & 0xFF) / 255.0F;
        boolean locked = !se.desbloqueada();
        float shade = locked ? 0.58F : 1.0F;

        float legR = (se.esUltimaDorada() ? 1.0F : 0.28F) * shade;
        float legG = (se.esUltimaDorada() ? 0.82F : 0.30F) * shade;
        float legB = (se.esUltimaDorada() ? 0.20F : 0.38F) * shade;
        float rimR = (se.esUltimaDorada() ? 1.0F : (locked ? theme[0] : cr)) * shade;
        float rimG = (se.esUltimaDorada() ? 0.92F : (locked ? theme[1] : cg)) * shade;
        float rimB = (se.esUltimaDorada() ? 0.28F : (locked ? theme[2] : cb)) * shade;

        poseStack.pushPose();
        poseStack.translate(se.x() - camPos.x, p.floorY() - camPos.y, se.z() - camPos.z);

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -se.yawDeg());
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, -0.34F, 0.0F, -0.36F, -0.26F, 0.48F, -0.28F, legR, legG, legB, 1.0F);
            drawSolidBox(vc, pose, 0.26F, 0.0F, -0.36F, 0.34F, 0.48F, -0.28F, legR, legG, legB, 1.0F);
            drawSolidBox(vc, pose, -0.34F, 0.0F, 0.24F, -0.26F, 0.48F, 0.32F, legR, legG, legB, 1.0F);
            drawSolidBox(vc, pose, 0.26F, 0.0F, 0.24F, 0.34F, 0.48F, 0.32F, legR, legG, legB, 1.0F);

            drawSolidBox(vc, pose, -0.40F, 0.46F, -0.40F, 0.40F, 0.54F, 0.38F, rimR, rimG, rimB, 1.0F);
            drawSolidBox(vc, pose, -0.35F, 0.52F, -0.34F, 0.35F, 0.62F, 0.33F, se.esUltimaDorada() ? 0.95F : 0.16F, se.esUltimaDorada() ? 0.72F : 0.18F, se.esUltimaDorada() ? 0.12F : 0.24F, 1.0F);

            drawSolidBox(vc, pose, -0.38F, 0.54F, -0.46F, -0.28F, 1.48F, -0.38F, legR, legG, legB, 1.0F);
            drawSolidBox(vc, pose, 0.28F, 0.54F, -0.46F, 0.38F, 1.48F, -0.38F, legR, legG, legB, 1.0F);
            drawSolidBox(vc, pose, -0.38F, 1.32F, -0.46F, 0.38F, 1.48F, -0.38F, rimR, rimG, rimB, 1.0F);
            drawSolidBox(vc, pose, -0.28F, 0.90F, -0.45F, 0.28F, 1.04F, -0.39F, rimR * 0.9F, rimG * 0.9F, rimB * 0.9F, 1.0F);

            if (se.esUltimaDorada()) {
                drawSolidBox(vc, pose, -0.20F, 1.48F, -0.46F, -0.08F, 1.72F, -0.38F, 1.0F, 0.92F, 0.24F, 1.0F);
                drawSolidBox(vc, pose, -0.06F, 1.48F, -0.46F, 0.06F, 1.84F, -0.38F, 1.0F, 0.98F, 0.52F, 1.0F);
                drawSolidBox(vc, pose, 0.08F, 1.48F, -0.46F, 0.20F, 1.72F, -0.38F, 1.0F, 0.92F, 0.24F, 1.0F);
            }
        });
        poseStack.popPose();

        if (!locked && !se.ocupada()) {
            float br = 1.0F;
            float bg = se.esUltimaDorada() ? 0.88F : 0.98F;
            float bb = se.esUltimaDorada() ? 0.20F : 0.88F;
            float bob = Mth.sin(nowRel * 0.008F + se.chairId()) * 0.18F;
            float spin = (nowRel % 3000L) / 3000.0F * 360.0F;

            poseStack.pushPose();
            poseStack.translate(0.0F, 2.55F + bob, 0.0F);
            poseStack.rotateDegrees(Axis.YP, spin);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                float w = 0.32F;
                float h = 0.65F;
                drawQuad(vc, pose, -w, h, w, 0, 0, 0, 0, 0, 0, w, h, w, 0, -0.4F, 0.9F, br, bg, bb, 1.0F);
                drawQuad(vc, pose, w, h, -w, 0, 0, 0, 0, 0, 0, -w, h, -w, 0, -0.4F, -0.9F, br * 0.9F, bg * 0.9F, bb * 0.9F, 1.0F);
                drawQuad(vc, pose, w, h, w, 0, 0, 0, 0, 0, 0, w, h, -w, 0.9F, -0.4F, 0, br * 0.95F, bg * 0.95F, bb * 0.95F, 1.0F);
                drawQuad(vc, pose, -w, h, -w, 0, 0, 0, 0, 0, 0, -w, h, w, -0.9F, -0.4F, 0, br * 0.85F, bg * 0.85F, bb * 0.85F, 1.0F);
                drawQuad(vc, pose, -w, h, w, w, h, w, w, h, -w, -w, h, -w, 0, 1, 0, 1.0F, 0.98F, 0.55F, 1.0F);
            });
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void renderDiscoBotSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasClientManager.BotVisualState bs, int fase, float beatPulse, Vec3 camPos
    ) {
        float cr = ((bs.colorRgb >> 16) & 0xFF) / 255.0F;
        float cg = ((bs.colorRgb >> 8) & 0xFF) / 255.0F;
        float cb = (bs.colorRgb & 0xFF) / 255.0F;
        boolean bailando = fase == SillasLocasSyncPayload.FASE_BAILE;
        float armLift = bailando ? (135.0F + Mth.sin(bs.dancePhase) * 28.0F) : Mth.sin(bs.dancePhase) * 24.0F;

        poseStack.pushPose();
        poseStack.translate(bs.x - camPos.x, bs.y - camPos.y, bs.z - camPos.z);
        poseStack.rotateDegrees(Axis.YP, -bs.yawDeg);

        if (bs.sentado) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.22F, 0.62F, -0.10F, -0.04F, 0.80F, 0.38F, cr * 0.65F, cg * 0.65F, cb * 0.65F, 1.0F);
                drawSolidBox(vc, pose, 0.04F, 0.62F, -0.10F, 0.22F, 0.80F, 0.38F, cr * 0.65F, cg * 0.65F, cb * 0.65F, 1.0F);
                drawSolidBox(vc, pose, -0.22F, 0.14F, 0.24F, -0.04F, 0.64F, 0.42F, cr * 0.60F, cg * 0.60F, cb * 0.60F, 1.0F);
                drawSolidBox(vc, pose, 0.04F, 0.14F, 0.24F, 0.22F, 0.64F, 0.42F, cr * 0.60F, cg * 0.60F, cb * 0.60F, 1.0F);

                drawSolidBox(vc, pose, -0.24F, 0.78F, -0.16F, 0.24F, 1.44F, 0.12F, cr, cg, cb, 1.0F);
                drawSolidBox(vc, pose, -0.24F, 1.44F, -0.24F, 0.24F, 1.92F, 0.24F, 0.96F, 0.86F, 0.78F, 1.0F);
                drawSolidBox(vc, pose, -0.26F, 1.58F, 0.22F, 0.26F, 1.74F, 0.28F, 0.06F, 0.08F, 0.12F, 1.0F);
                drawSolidBox(vc, pose, -0.21F, 1.65F, 0.28F, -0.06F, 1.70F, 0.30F, 0.0F, 0.96F, 1.0F, 1.0F);
                drawSolidBox(vc, pose, 0.06F, 1.65F, 0.28F, 0.21F, 1.70F, 0.30F, 1.0F, 0.18F, 0.90F, 1.0F);
                drawSolidBox(vc, pose, -0.40F, 1.02F, -0.10F, -0.24F, 1.40F, 0.08F, cr * 0.86F, cg * 0.86F, cb * 0.86F, 1.0F);
                drawSolidBox(vc, pose, 0.24F, 1.02F, -0.10F, 0.40F, 1.40F, 0.08F, cr * 0.86F, cg * 0.86F, cb * 0.86F, 1.0F);
            });
        } else {
            float legSwing = Mth.sin(bs.dancePhase) * 24.0F;
            poseStack.pushPose();
            poseStack.translate(-0.13F, 0.72F, 0.0F);
            poseStack.rotateDegrees(Axis.XP, legSwing);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.10F, -0.72F, -0.10F, 0.10F, 0.0F, 0.10F, cr * 0.65F, cg * 0.65F, cb * 0.65F, 1.0F);
            });
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.13F, 0.72F, 0.0F);
            poseStack.rotateDegrees(Axis.XP, -legSwing);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.10F, -0.72F, -0.10F, 0.10F, 0.0F, 0.10F, cr * 0.65F, cg * 0.65F, cb * 0.65F, 1.0F);
            });
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(-0.35F, 1.38F, 0.0F);
            poseStack.rotateDegrees(Axis.XP, -armLift);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.10F, -0.60F, -0.10F, 0.10F, 0.0F, 0.10F, cr * 0.88F, cg * 0.88F, cb * 0.88F, 1.0F);
            });
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.35F, 1.38F, 0.0F);
            poseStack.rotateDegrees(Axis.XP, -(bailando ? (135.0F - Mth.sin(bs.dancePhase) * 28.0F) : -armLift));
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.10F, -0.60F, -0.10F, 0.10F, 0.0F, 0.10F, cr * 0.88F, cg * 0.88F, cb * 0.88F, 1.0F);
            });
            poseStack.popPose();

            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                drawSolidBox(vc, pose, -0.24F, 0.72F, -0.14F, 0.24F, 1.42F, 0.14F, cr, cg, cb, 1.0F);
                drawSolidBox(vc, pose, -0.24F, 1.42F + beatPulse * 0.03F, -0.24F, 0.24F, 1.90F + beatPulse * 0.03F, 0.24F, 0.96F, 0.86F, 0.78F, 1.0F);
                drawSolidBox(vc, pose, -0.26F, 1.58F + beatPulse * 0.03F, 0.22F, 0.26F, 1.74F + beatPulse * 0.03F, 0.28F, 0.06F, 0.08F, 0.12F, 1.0F);
                drawSolidBox(vc, pose, -0.21F, 1.65F + beatPulse * 0.03F, 0.28F, -0.06F, 1.70F + beatPulse * 0.03F, 0.30F, 0.0F, 0.96F, 1.0F, 1.0F);
                drawSolidBox(vc, pose, 0.06F, 1.65F + beatPulse * 0.03F, 0.28F, 0.21F, 1.70F + beatPulse * 0.03F, 0.30F, 1.0F, 0.18F, 0.90F, 1.0F);
            });
        }

        poseStack.popPose();
    }

    private static void renderCelebrationConfettiSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, long nowRel
    ) {
        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, p.floorY() - camPos.y, p.centerZ() - camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            int count = 80;
            float maxR = p.arenaRadius() - 1.5F;
            float tSec = nowRel * 0.001F;
            for (int i = 0; i < count; i++) {
                float seedA = (i * 2.39996F);
                float r = 1.5F + ((i * 7) % 100) / 100.0F * maxR;
                float speed = 2.6F + (i % 5) * 0.55F;
                float fall = (tSec * speed + (i * 0.73F)) % 13.5F;
                float y = 14.5F - fall;
                if (y < 0.2F) {
                    continue;
                }
                float swayX = Mth.sin(tSec * 2.2F + i) * 0.55F;
                float swayZ = Mth.cos(tSec * 1.9F + i * 1.3F) * 0.55F;
                float cx = Mth.cos(seedA + tSec * 0.35F) * r + swayX;
                float cz = Mth.sin(seedA + tSec * 0.35F) * r + swayZ;
                float[] col = CONFETTI_COLORS[i % CONFETTI_COLORS.length];
                drawSolidBox(vc, pose, cx - 0.14F, y - 0.04F, cz - 0.10F, cx + 0.14F, y + 0.04F, cz + 0.10F, col[0], col[1], col[2], 1.0F);
            }
        });
        poseStack.popPose();
    }

    private static void renderFloorTrailsAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double floorY, Vec3 camPos, long nowAbs
    ) {
        if (FLOOR_TRAILS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Long, FloorTrail>> it = FLOOR_TRAILS.entrySet().iterator();
        while (it.hasNext()) {
            if (nowAbs - it.next().getValue().stampMs >= TRAIL_DURATION_MS) {
                it.remove();
            }
        }
        if (FLOOR_TRAILS.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(-camPos.x, floorY + 0.025D - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (FloorTrail t : FLOOR_TRAILS.values()) {
                float frac = 1.0F - ((nowAbs - t.stampMs) / (float) TRAIL_DURATION_MS);
                if (frac <= 0.02F) {
                    continue;
                }
                float pad = t.boosted ? 0.04F : 0.12F;
                float x0 = t.gx * 2.0F + pad;
                float z0 = t.gz * 2.0F + pad;
                float x1 = (t.gx + 1) * 2.0F - pad;
                float z1 = (t.gz + 1) * 2.0F - pad;
                float a = frac * frac * (t.boosted ? 0.44F : 0.28F);
                vc.addVertex(mat, x0, 0.0F, z0).setColor(t.r, t.g, t.b, a);
                vc.addVertex(mat, x1, 0.0F, z0).setColor(t.r, t.g, t.b, a);
                vc.addVertex(mat, x1, 0.0F, z1).setColor(t.r, t.g, t.b, a);
                vc.addVertex(mat, x0, 0.0F, z1).setColor(t.r, t.g, t.b, a);
            }
        });
        poseStack.popPose();
    }

    private static void renderPenaltyIndicatorAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload.PenalizadoEstado pe, double floorY, Vec3 camPos, long nowRel
    ) {
        if (pe.nivel() >= 3) {
            renderRedSpotlightAdditive(poseStack, collector, pe.x(), pe.y(), pe.z(), camPos, nowRel);
            return;
        }
        float pulse = 0.55F + 0.45F * Math.abs(Mth.sin(nowRel * 0.018F));
        poseStack.pushPose();
        poseStack.translate(pe.x() - camPos.x, floorY + 0.032D - camPos.y, pe.z() - camPos.z);
        if (pe.nivel() == 2) {
            float spin = (nowRel % 1800L) / 1800.0F * 360.0F;
            poseStack.rotateDegrees(Axis.YP, spin);
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawDisc(vc, mat, 0.0F, 0.0F, 0.0F, 1.25F, 22, 1.0F, 0.12F, 0.12F, 0.28F * pulse);
                drawHorizRing(vc, mat, 0.004F, 0.78F, 1.15F, 28, 1.0F, 0.12F, 0.12F, 0.85F * pulse);
                float arm = 0.86F;
                float w = 0.11F;
                drawRotatedBar(vc, mat, 0.008F, arm, w, 0.7853982F, 1.0F, 0.18F, 0.14F, 0.92F * pulse);
                drawRotatedBar(vc, mat, 0.008F, arm, w, -0.7853982F, 1.0F, 0.18F, 0.14F, 0.92F * pulse);
                for (int i = 0; i < 4; i++) {
                    float a = (float) (Math.PI * 0.5D * i);
                    float sx = Mth.cos(a) * 1.18F;
                    float sz = Mth.sin(a) * 1.18F;
                    vc.addVertex(mat, sx - 0.09F, 0.02F, sz - 0.09F).setColor(1.0F, 0.28F, 0.18F, 0.85F * pulse);
                    vc.addVertex(mat, sx + 0.09F, 0.02F, sz - 0.09F).setColor(1.0F, 0.28F, 0.18F, 0.85F * pulse);
                    vc.addVertex(mat, sx + 0.09F, 0.02F, sz + 0.09F).setColor(1.0F, 0.28F, 0.18F, 0.85F * pulse);
                    vc.addVertex(mat, sx - 0.09F, 0.02F, sz + 0.09F).setColor(1.0F, 0.28F, 0.18F, 0.85F * pulse);
                }
            });
        } else {
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawDisc(vc, mat, 0.0F, 0.0F, 0.0F, 1.10F, 20, 1.0F, 0.50F, 0.08F, 0.24F * pulse);
                drawHorizRing(vc, mat, 0.004F, 0.65F, 1.02F, 24, 1.0F, 0.58F, 0.10F, 0.72F * pulse);
            });
        }
        poseStack.popPose();
    }

    private static void drawRotatedBar(VertexConsumer vc, Matrix4f mat, float y, float halfLen, float halfW, float angleRad, float r, float g, float b, float a) {
        float c = Mth.cos(angleRad);
        float s = Mth.sin(angleRad);
        float dx = c * halfLen;
        float dz = s * halfLen;
        float px = -s * halfW;
        float pz = c * halfW;
        vc.addVertex(mat, -dx - px, y, -dz - pz).setColor(r, g, b, a);
        vc.addVertex(mat, dx - px, y, dz - pz).setColor(r, g, b, a);
        vc.addVertex(mat, dx + px, y, dz + pz).setColor(r, g, b, a);
        vc.addVertex(mat, -dx + px, y, -dz + pz).setColor(r, g, b, a);
    }

    private static void renderDanceFlowChevronsAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, long nowRel, float[] theme
    ) {
        float rMid = (float) ((p.danceRingMinR() + p.arenaRadius()) * 0.5D);
        float spin = nowRel * 0.00085F;
        int count = 6;
        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, p.floorY() + 0.022D - camPos.y, p.centerZ() - camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int i = 0; i < count; i++) {
                float baseAng = spin + (float) ((Math.PI * 2.0D * i) / count);
                float tipAng = baseAng + 0.14F;
                float rIn = rMid - 0.72F;
                float rOut = rMid + 0.72F;
                float bx0 = Mth.cos(baseAng) * rIn;
                float bz0 = Mth.sin(baseAng) * rIn;
                float bx1 = Mth.cos(baseAng) * rOut;
                float bz1 = Mth.sin(baseAng) * rOut;
                float tx = Mth.cos(tipAng) * rMid;
                float tz = Mth.sin(tipAng) * rMid;
                float nx = Mth.cos(baseAng + 0.05F) * rMid;
                float nz = Mth.sin(baseAng + 0.05F) * rMid;
                vc.addVertex(mat, nx, 0.0F, nz).setColor(theme[0], theme[1], theme[2], 0.22F);
                vc.addVertex(mat, bx0, 0.0F, bz0).setColor(theme[0], theme[1], theme[2], 0.06F);
                vc.addVertex(mat, tx, 0.0F, tz).setColor(1.0F, 1.0F, 1.0F, 0.24F);
                vc.addVertex(mat, nx, 0.0F, nz).setColor(theme[0], theme[1], theme[2], 0.22F);
                vc.addVertex(mat, nx, 0.0F, nz).setColor(theme[0], theme[1], theme[2], 0.22F);
                vc.addVertex(mat, tx, 0.0F, tz).setColor(1.0F, 1.0F, 1.0F, 0.24F);
                vc.addVertex(mat, bx1, 0.0F, bz1).setColor(theme[0], theme[1], theme[2], 0.06F);
                vc.addVertex(mat, nx, 0.0F, nz).setColor(theme[0], theme[1], theme[2], 0.22F);
            }
        });
        poseStack.popPose();
    }

    private static void renderDanceRingAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, float beatPulse, float[] theme
    ) {
        boolean showRing = p.fase() == SillasLocasSyncPayload.FASE_BAILE
                || p.fase() == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA;
        float flashProg = SillasLocasClientManager.getRingFlashProgress();
        if (!showRing && flashProg < 0.0F) {
            return;
        }

        float rMin = (float) p.danceRingMinR();
        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, p.floorY() + 0.025D - camPos.y, p.centerZ() - camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            if (showRing) {
                boolean amague = p.fase() == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA;
                float cr = amague ? 1.0F : theme[0];
                float cg = amague ? 0.85F : theme[1];
                float cb = amague ? 0.20F : theme[2];
                float a = 0.42F + beatPulse * 0.26F;
                drawHorizRing(vc, mat, 0.0F, rMin - 0.14F, rMin + 0.16F, 56, cr, cg, cb, a);
                drawHorizRing(vc, mat, 0.005F, rMin - 0.42F, rMin + 0.42F, 56, cr, cg, cb, a * 0.35F);
                drawVerticalCylinder(vc, mat, 0.0F, 0.22F, rMin, 56, cr, cg, cb, a * 0.55F);
            }
            if (flashProg >= 0.0F) {
                float rExp = Mth.lerp(flashProg, rMin, p.arenaRadius() + 0.8F);
                float a = (1.0F - flashProg) * 0.52F;
                drawHorizRing(vc, mat, 0.02F, rExp - 0.32F, rExp + 0.32F, 56, 1.0F, 0.96F, 0.82F, a);
            }
        });
        poseStack.popPose();
    }

    private static void renderDiscoBallLightsAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload p, Vec3 camPos, long nowRel, float beatPulse, float[] theme
    ) {
        boolean baile = p.fase() == SillasLocasSyncPayload.FASE_BAILE;
        boolean amague = p.fase() == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA;
        boolean buscar = p.fase() == SillasLocasSyncPayload.FASE_BUSCAR_SILLA;
        boolean veredicto = p.fase() == SillasLocasSyncPayload.FASE_VEREDICTO;
        boolean celeb = p.fase() == SillasLocasSyncPayload.FASE_CELEBRACION;
        boolean apagon = baile && p.modificadorRonda() == SillasLocasSyncPayload.MOD_APAGON_RELAMPAGO;
        boolean strobeOn = apagon && (p.beatCounter() % 4 == 0) && beatPulse > 0.45F;

        float ballRadius = 1.82F + beatPulse * 0.08F;
        double ballY = p.floorY() + 14.0D;

        poseStack.pushPose();
        poseStack.translate(p.centerX() - camPos.x, ballY - camPos.y, p.centerZ() - camPos.z);

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float glowR = veredicto ? 1.0F : (celeb ? 1.0F : (buscar ? 1.0F : theme[0]));
            float glowG = veredicto ? 0.18F : (celeb ? 0.88F : (buscar ? 0.96F : theme[1]));
            float glowB = veredicto ? 0.18F : (celeb ? 0.28F : (buscar ? 0.78F : theme[2]));
            drawHorizRing(vc, mat, 0.0F, ballRadius * 0.92F, ballRadius * 1.55F, 28, glowR, glowG, glowB, 0.28F + beatPulse * 0.22F);

            int rays = 12;
            float raySpin = nowRel * 0.0018F;
            for (int i = 0; i < rays; i++) {
                float a = raySpin + (float) ((Math.PI * 2.0D * i) / rays);
                float len = 2.8F + 0.9F * Math.abs(Mth.sin(nowRel * 0.005F + i));
                float rx = Mth.cos(a);
                float rz = Mth.sin(a);
                float px = -rz * 0.12F;
                float pz = rx * 0.12F;
                float ra = 0.24F + beatPulse * 0.16F;
                vc.addVertex(mat, rx * ballRadius - px, 0.0F, rz * ballRadius - pz).setColor(1.0F, 1.0F, 1.0F, ra);
                vc.addVertex(mat, rx * ballRadius + px, 0.0F, rz * ballRadius + pz).setColor(1.0F, 1.0F, 1.0F, ra);
                vc.addVertex(mat, rx * (ballRadius + len), 0.0F, rz * (ballRadius + len)).setColor(glowR, glowG, glowB, 0.0F);
                vc.addVertex(mat, rx * (ballRadius + len), 0.0F, rz * (ballRadius + len)).setColor(glowR, glowG, glowB, 0.0F);
            }

            if (baile || amague || celeb) {
                boolean glitchOn = !amague || (((nowRel / 90L) & 1L) == 0L);
                if (glitchOn && (!apagon || strobeOn)) {
                    int beamCount = 8;
                    float sweepSpeed = p.modificadorRonda() == SillasLocasSyncPayload.MOD_HORA_LOCA ? 0.0024F : 0.0014F;
                    float baseSweep = nowRel * sweepSpeed;
                    for (int i = 0; i < beamCount; i++) {
                        float ang = (float) ((Math.PI * 2.0D * i) / beamCount) + baseSweep;
                        float dist = p.arenaRadius() * (0.58F + 0.26F * Mth.sin(nowRel * 0.0025F + i * 1.3F));
                        float bx = Mth.cos(ang) * dist;
                        float bz = Mth.sin(ang) * dist;
                        float px = -Mth.sin(ang) * 1.45F;
                        float pz = Mth.cos(ang) * 1.45F;

                        float br;
                        float bg;
                        float bb;
                        float alphaTop;
                        if (strobeOn) {
                            br = 1.0F;
                            bg = 1.0F;
                            bb = 1.0F;
                            alphaTop = 0.22F;
                        } else if (amague) {
                            br = 1.0F;
                            bg = 0.78F;
                            bb = 0.22F;
                            alphaTop = 0.18F;
                        } else if (celeb) {
                            br = 1.0F;
                            bg = (i % 2 == 0) ? 0.86F : 0.96F;
                            bb = (i % 2 == 0) ? 0.22F : 0.88F;
                            alphaTop = 0.18F;
                        } else {
                            boolean alt = (i & 1) == 0;
                            br = alt ? theme[0] : Mth.lerp(0.55F, theme[0], 1.0F);
                            bg = alt ? theme[1] : Mth.lerp(0.55F, theme[1], 1.0F);
                            bb = alt ? theme[2] : Mth.lerp(0.55F, theme[2], 1.0F);
                            alphaTop = 0.14F + beatPulse * 0.08F;
                        }

                        vc.addVertex(mat, -px * 0.18F, -0.4F, -pz * 0.18F).setColor(br, bg, bb, alphaTop);
                        vc.addVertex(mat, px * 0.18F, -0.4F, pz * 0.18F).setColor(br, bg, bb, alphaTop);
                        vc.addVertex(mat, bx + px, -13.98F, bz + pz).setColor(br, bg, bb, 0.0F);
                        vc.addVertex(mat, bx - px, -13.98F, bz - pz).setColor(br, bg, bb, 0.0F);

                        drawDisc(vc, mat, bx, -13.98F, bz, 2.35F + beatPulse * 0.45F, 16, br, bg, bb, Math.min(0.42F, alphaTop * 2.0F));
                    }
                }
            } else if (buscar && p.sillas() != null) {
                for (SillasLocasSyncPayload.SillaEstado se : p.sillas()) {
                    if (!se.desbloqueada() || se.ocupada()) {
                        continue;
                    }
                    float tx = (float) (se.x() - p.centerX());
                    float tz = (float) (se.z() - p.centerZ());
                    float br = 1.0F;
                    float bg = se.esUltimaDorada() ? 0.88F : 0.96F;
                    float bb = se.esUltimaDorada() ? 0.22F : 0.86F;
                    float perpLen = Math.max(0.001F, (float) Math.hypot(tx, tz));
                    float px = (perpLen > 0.1F ? -tz / perpLen : 1.0F) * 1.15F;
                    float pz = (perpLen > 0.1F ? tx / perpLen : 0.0F) * 1.15F;
                    vc.addVertex(mat, -px * 0.16F, -0.4F, -pz * 0.16F).setColor(br, bg, bb, 0.22F);
                    vc.addVertex(mat, px * 0.16F, -0.4F, pz * 0.16F).setColor(br, bg, bb, 0.22F);
                    vc.addVertex(mat, tx + px, -13.98F, tz + pz).setColor(br, bg, bb, 0.02F);
                    vc.addVertex(mat, tx - px, -13.98F, tz - pz).setColor(br, bg, bb, 0.02F);
                }
            }
        });

        poseStack.popPose();
    }

    private static void renderChairLightsAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            SillasLocasSyncPayload.SillaEstado se, SillasLocasSyncPayload p, Vec3 camPos, float[] theme
    ) {
        boolean locked = !se.desbloqueada();
        poseStack.pushPose();
        poseStack.translate(se.x() - camPos.x, p.floorY() - camPos.y, se.z() - camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            if (locked) {
                float rimR = se.esUltimaDorada() ? 1.0F : theme[0];
                float rimG = se.esUltimaDorada() ? 0.90F : theme[1];
                float rimB = se.esUltimaDorada() ? 0.24F : theme[2];
                drawHorizRing(vc, mat, 0.03F, 0.62F, 0.78F, 18, rimR, rimG, rimB, 0.30F);
            } else if (se.ocupada()) {
                drawHorizRing(vc, mat, 0.035F, 0.68F, 0.88F, 24, 0.16F, 1.0F, 0.45F, 0.55F);
            } else {
                float br = 1.0F;
                float bg = se.esUltimaDorada() ? 0.88F : 0.98F;
                float bb = se.esUltimaDorada() ? 0.20F : 0.88F;
                drawDisc(vc, mat, 0.0F, 0.025F, 0.0F, 1.50F, 20, br, bg, bb, 0.34F);
                drawHorizRing(vc, mat, 0.04F, 0.64F, 0.92F, 24, br, bg, bb, 0.72F);
                drawVerticalCylinder(vc, mat, 0.04F, 6.2F, 0.68F, 16, br, bg, bb, 0.18F);
            }
        });
        poseStack.popPose();
    }

    private static void renderRedSpotlightAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double x, double y, double z, Vec3 camPos, long nowRel
    ) {
        float pulse = 0.65F + 0.35F * Mth.sin(nowRel * 0.025F);
        poseStack.pushPose();
        poseStack.translate(x - camPos.x, y - camPos.y, z - camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawDisc(vc, mat, 0.0F, 0.03F, 0.0F, 1.40F, 18, 1.0F, 0.14F, 0.14F, 0.34F * pulse);
            drawHorizRing(vc, mat, 0.045F, 0.38F, 1.18F, 20, 1.0F, 0.16F, 0.16F, 0.68F * pulse);
            drawVerticalCone(vc, mat, 9.8F, 0.04F, 0.40F, 1.72F, 18, 1.0F, 0.16F, 0.16F, 0.24F * pulse);
        });
        poseStack.popPose();
    }

    private static void drawDisc(VertexConsumer vc, Matrix4f mat, float cx, float y, float cz, float radius, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float x0 = cx + Mth.cos(a0) * radius;
            float z0 = cz + Mth.sin(a0) * radius;
            float x1 = cx + Mth.cos(a1) * radius;
            float z1 = cz + Mth.sin(a1) * radius;
            vc.addVertex(mat, cx, y, cz).setColor(r, g, b, a);
            vc.addVertex(mat, x0, y, z0).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, x1, y, z1).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, cx, y, cz).setColor(r, g, b, a);
        }
    }

    private static void drawHorizRing(VertexConsumer vc, Matrix4f mat, float y, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, y, s0 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rOut, y, s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rOut, y, s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rIn, y, s1 * rIn).setColor(r, g, b, a);
        }
    }

    private static void drawVerticalCylinder(VertexConsumer vc, Matrix4f mat, float y0, float y1, float radius, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float x0 = Mth.cos(a0) * radius;
            float z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius;
            float z1 = Mth.sin(a1) * radius;
            vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
            vc.addVertex(mat, x1, y0, z1).setColor(r, g, b, a);
            vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, x0, y1, z0).setColor(r, g, b, 0.0F);
        }
    }

    private static void drawVerticalCone(VertexConsumer vc, Matrix4f mat, float yTop, float yBot, float rTop, float rBot, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float tx0 = Mth.cos(a0) * rTop;
            float tz0 = Mth.sin(a0) * rTop;
            float tx1 = Mth.cos(a1) * rTop;
            float tz1 = Mth.sin(a1) * rTop;
            float bx0 = Mth.cos(a0) * rBot;
            float bz0 = Mth.sin(a0) * rBot;
            float bx1 = Mth.cos(a1) * rBot;
            float bz1 = Mth.sin(a1) * rBot;
            vc.addVertex(mat, bx0, yBot, bz0).setColor(r, g, b, a * 0.20F);
            vc.addVertex(mat, bx1, yBot, bz1).setColor(r, g, b, a * 0.20F);
            vc.addVertex(mat, tx1, yTop, tz1).setColor(r, g, b, a);
            vc.addVertex(mat, tx0, yTop, tz0).setColor(r, g, b, a);
        }
    }

    private static void drawSolidBox(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        drawQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r * 0.9F, g * 0.9F, b * 0.9F, a);
        drawQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawQuad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a);
        drawQuad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.8F, g * 0.8F, b * 0.8F, a);
    }

    private static void drawQuad(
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
}
