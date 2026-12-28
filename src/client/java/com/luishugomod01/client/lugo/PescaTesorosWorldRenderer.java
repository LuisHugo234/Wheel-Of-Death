package com.luishugomod01.client.lugo;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

import java.util.List;

public final class PescaTesorosWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static final float[][] BUNTING_COLORS = {
            { 1.0F, 0.35F, 0.32F },
            { 1.0F, 0.85F, 0.22F },
            { 0.14F, 0.90F, 0.96F },
            { 0.98F, 0.98F, 1.0F }
    };

    private PescaTesorosWorldRenderer() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!PescaTesorosClientManager.isActive()) {
            return;
        }
        PescaTesorosSyncPayload p = PescaTesorosClientManager.getPayload();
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
        long nowMs = System.currentTimeMillis();
        float timeSec = (nowMs % 3600000L) * 0.001F;
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double waterY = p.waterY();
        double pierY = waterY + 1.0D;
        boolean goldenWave = p.oleadaDorada();

        for (PescaTesorosClientManager.ItemVisualState iv : PescaTesorosClientManager.getItems()) {
            PescaTesorosClientManager.updateItemInterpolation(iv, nowMs);
        }
        for (PescaTesorosClientManager.BotVisualState bv : PescaTesorosClientManager.getBots()) {
            PescaTesorosClientManager.updateBotInterpolation(bv, nowMs);
        }

        renderLaneBuoysSolid(poseStack, collector, p, camPos, timeSec);
        renderPierBuntingSolid(poseStack, collector, p, pierY, camPos, timeSec);
        for (PescaTesorosClientManager.ItemVisualState iv : PescaTesorosClientManager.getItems()) {
            if (!iv.atrapado) {
                renderLagoonItemSolid(poseStack, collector, iv.tipo, iv.x, waterY, iv.z, iv.vx, iv.faseAnim, timeSec, camPos);
            }
        }
        for (PescaTesorosClientManager.BotVisualState bv : PescaTesorosClientManager.getBots()) {
            renderFisherBotSolid(poseStack, collector, bv, pierY, timeSec, camPos);
        }
        for (PescaTesorosClientManager.CastVisualState cv : PescaTesorosClientManager.getCasts()) {
            renderCastAndLineSolid(poseStack, collector, mc, cv, waterY, pierY, nowMs, timeSec, partialTick, camPos);
        }

        renderLighthouseBeamAdditive(poseStack, collector, p, waterY, timeSec, goldenWave, camPos);
        renderWaterRipplesAdditive(poseStack, collector, waterY, timeSec, goldenWave, camPos);
        renderPufferHazardAurasAdditive(poseStack, collector, waterY, timeSec, camPos);
        renderChestHalosAdditive(poseStack, collector, waterY, timeSec, goldenWave, camPos);
        renderGoldenBurstsAdditive(poseStack, collector, waterY, nowMs, camPos);
        renderSplashRipplesAdditive(poseStack, collector, waterY, nowMs, goldenWave, camPos);
        if (PescaTesorosClientManager.isCharging() && mc.player != null) {
            renderLocalAimPreviewAdditive(poseStack, collector, mc, waterY, timeSec, goldenWave, partialTick, camPos);
        }
    }

    private static void renderLaneBuoysSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            PescaTesorosSyncPayload p, Vec3 camPos, float timeSec
    ) {
        double lagoonHalfW = (p.pierHalfWidth() <= 9) ? 16.0D : 22.0D;
        double[] zLanes = {
                p.pierZ() - PescaTesorosSyncPayload.CARRIL_1_OFFSET,
                p.pierZ() - PescaTesorosSyncPayload.CARRIL_2_OFFSET,
                p.pierZ() - PescaTesorosSyncPayload.CARRIL_3_OFFSET
        };
        double[] xSides = {
                p.centerX() - (lagoonHalfW - 0.8D),
                p.centerX() + (lagoonHalfW - 0.8D)
        };
        for (int li = 0; li < zLanes.length; li++) {
            for (int si = 0; si < xSides.length; si++) {
                float bob = Mth.sin(timeSec * 2.8F + li * 1.4F + si * 2.1F) * 0.08F;
                float tilt = Mth.sin(timeSec * 2.1F + li + si) * 5.0F;
                poseStack.pushPose();
                poseStack.translate(xSides[si] - camPos.x, (p.waterY() + bob) - camPos.y, zLanes[li] - camPos.z);
                poseStack.rotateDegrees(Axis.ZP, tilt);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.34F, -0.05F, -0.34F, 0.34F, 0.22F, 0.34F, 0.94F, 0.20F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.28F, 0.22F, -0.28F, 0.28F, 0.42F, 0.28F, 0.96F, 0.96F, 0.98F, 1.0F);
                    drawSolidBox(vc, pose, -0.20F, 0.42F, -0.20F, 0.20F, 0.58F, 0.20F, 0.94F, 0.20F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.05F, 0.58F, -0.05F, 0.05F, 1.08F, 0.05F, 0.85F, 0.88F, 0.92F, 1.0F);
                    drawSolidBox(vc, pose, -0.13F, 1.06F, -0.13F, 0.13F, 1.26F, 0.13F, 1.0F, 0.86F, 0.18F, 1.0F);
                });
                poseStack.popPose();
            }
        }
    }

    private static void renderPierBuntingSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            PescaTesorosSyncPayload p, double pierY, Vec3 camPos, float timeSec
    ) {
        double xStart = p.centerX() - p.pierHalfWidth();
        double xEnd = p.centerX() + p.pierHalfWidth();
        double zLine = p.pierZ() + 4.0D;
        double yTop = pierY + 3.1D;

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            for (double px = xStart; px + 0.1D < xEnd; px += 6.0D) {
                double segEnd = Math.min(xEnd, px + 6.0D);
                int count = 6;
                for (int i = 0; i < count; i++) {
                    float u0 = (float) i / (float) count;
                    float u1 = (float) (i + 1) / (float) count;
                    float x0 = (float) Mth.lerp(u0, px, segEnd);
                    float x1 = (float) Mth.lerp(u1, px, segEnd);
                    float y0 = (float) (yTop - 4.0D * u0 * (1.0D - u0) * 0.55D);
                    float y1 = (float) (yTop - 4.0D * u1 * (1.0D - u1) * 0.55D);
                    float xm = (x0 + x1) * 0.5F;
                    float ym = (y0 + y1) * 0.5F;
                    float sway = Mth.sin(timeSec * 3.0F + xm * 0.6F) * 0.08F;
                    float[] col = BUNTING_COLORS[Math.floorMod(i + (int) Math.round(px), BUNTING_COLORS.length)];
                    drawSolidBox(vc, pose, x0, y0 - 0.025F, (float) zLine - 0.025F, x1, y1 + 0.025F, (float) zLine + 0.025F, 0.25F, 0.20F, 0.16F, 1.0F);
                    drawQuad(vc, pose,
                            xm - 0.24F, ym - 0.02F, (float) zLine,
                            xm + 0.24F, ym - 0.02F, (float) zLine,
                            xm + 0.02F, ym - 0.46F, (float) zLine + sway,
                            xm - 0.02F, ym - 0.46F, (float) zLine + sway,
                            0, 0, -1, col[0], col[1], col[2], 1.0F);
                    drawQuad(vc, pose,
                            xm + 0.24F, ym - 0.02F, (float) zLine,
                            xm - 0.24F, ym - 0.02F, (float) zLine,
                            xm - 0.02F, ym - 0.46F, (float) zLine + sway,
                            xm + 0.02F, ym - 0.46F, (float) zLine + sway,
                            0, 0, 1, col[0] * 0.92F, col[1] * 0.92F, col[2] * 0.92F, 1.0F);
                }
            }
        });
        poseStack.popPose();
    }

    private static void renderLagoonItemSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            int tipo, double x, double baseY, double z, double vx,
            int faseAnim, float timeSec, Vec3 camPos
    ) {
        float phase = timeSec * 3.2F + faseAnim * 0.04F;
        float bob = Mth.sin(phase) * 0.09F;
        poseStack.pushPose();
        poseStack.translate(x - camPos.x, (baseY + 0.18D + bob) - camPos.y, z - camPos.z);

        switch (tipo) {
            case PescaTesorosSyncPayload.TIPO_PEZ_TROPICAL -> {
                if (vx < 0.0D) {
                    poseStack.rotateDegrees(Axis.YP, 180.0F);
                }
                float tailWag = Mth.sin(timeSec * 12.0F + faseAnim) * 18.0F;
                poseStack.rotateDegrees(Axis.ZP, Mth.sin(phase * 0.8F) * 5.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.34F, -0.18F, -0.14F, 0.34F, 0.24F, 0.14F, 1.0F, 0.48F, 0.08F, 1.0F);
                    drawSolidBox(vc, pose, -0.06F, -0.19F, -0.155F, 0.12F, 0.25F, 0.155F, 0.98F, 0.98F, 1.0F, 1.0F);
                    drawSolidBox(vc, pose, 0.30F, -0.10F, -0.10F, 0.48F, 0.14F, 0.10F, 1.0F, 0.62F, 0.16F, 1.0F);
                    drawSolidBox(vc, pose, -0.16F, 0.24F, -0.04F, 0.18F, 0.44F, 0.04F, 0.08F, 0.86F, 0.94F, 1.0F);
                    drawSolidBox(vc, pose, 0.34F, 0.04F, -0.115F, 0.42F, 0.11F, -0.09F, 0.08F, 0.08F, 0.12F, 1.0F);
                    drawSolidBox(vc, pose, 0.34F, 0.04F, 0.09F, 0.42F, 0.11F, 0.115F, 0.08F, 0.08F, 0.12F, 1.0F);
                });
                poseStack.pushPose();
                poseStack.translate(-0.34F, 0.02F, 0.0F);
                poseStack.rotateDegrees(Axis.YP, tailWag);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.32F, -0.22F, -0.04F, 0.0F, 0.22F, 0.04F, 0.08F, 0.86F, 0.94F, 1.0F);
                    drawSolidBox(vc, pose, -0.20F, -0.12F, -0.045F, 0.0F, 0.12F, 0.045F, 1.0F, 0.84F, 0.22F, 1.0F);
                });
                poseStack.popPose();
            }
            case PescaTesorosSyncPayload.TIPO_ESTRELLA_DORADA -> {
                poseStack.translate(0.0F, 0.24F, 0.0F);
                poseStack.rotateDegrees(Axis.YP, (timeSec * 110.0F + faseAnim) % 360.0F);
                poseStack.rotateDegrees(Axis.XP, 20.0F);
                for (int i = 0; i < 5; i++) {
                    poseStack.pushPose();
                    poseStack.rotateDegrees(Axis.ZP, i * 72.0F);
                    collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                        drawSolidBox(vc, pose, -0.12F, 0.04F, -0.09F, 0.12F, 0.44F, 0.09F, 1.0F, 0.82F, 0.12F, 1.0F);
                        drawSolidBox(vc, pose, -0.07F, 0.42F, -0.06F, 0.07F, 0.62F, 0.06F, 1.0F, 0.94F, 0.36F, 1.0F);
                    });
                    poseStack.popPose();
                }
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.16F, -0.16F, -0.12F, 0.16F, 0.16F, 0.12F, 1.0F, 0.97F, 0.68F, 1.0F);
                });
            }
            case PescaTesorosSyncPayload.TIPO_COFRE_TESORO -> {
                poseStack.rotateDegrees(Axis.YP, Mth.sin(timeSec * 1.4F + faseAnim) * 14.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.46F, -0.08F, -0.34F, 0.46F, 0.34F, 0.34F, 0.46F, 0.24F, 0.10F, 1.0F);
                    drawSolidBox(vc, pose, -0.48F, 0.34F, -0.36F, 0.48F, 0.64F, 0.36F, 0.56F, 0.30F, 0.12F, 1.0F);
                    drawSolidBox(vc, pose, -0.49F, 0.28F, -0.37F, 0.49F, 0.38F, 0.37F, 1.0F, 0.82F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, -0.38F, -0.09F, -0.37F, -0.26F, 0.66F, 0.37F, 1.0F, 0.82F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, 0.26F, -0.09F, -0.37F, 0.38F, 0.66F, 0.37F, 1.0F, 0.82F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, -0.10F, 0.20F, 0.34F, 0.10F, 0.42F, 0.42F, 1.0F, 0.92F, 0.36F, 1.0F);
                });
            }
            case PescaTesorosSyncPayload.TIPO_COFRE_REAL -> {
                poseStack.rotateDegrees(Axis.YP, Mth.sin(timeSec * 1.8F + faseAnim) * 16.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.56F, -0.08F, -0.40F, 0.56F, 0.40F, 0.40F, 0.08F, 0.66F, 0.78F, 1.0F);
                    drawSolidBox(vc, pose, -0.58F, 0.40F, -0.42F, 0.58F, 0.76F, 0.42F, 0.12F, 0.78F, 0.88F, 1.0F);
                    drawSolidBox(vc, pose, -0.60F, 0.34F, -0.44F, 0.60F, 0.45F, 0.44F, 1.0F, 0.84F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, -0.48F, -0.10F, -0.44F, -0.34F, 0.80F, 0.44F, 1.0F, 0.84F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, 0.34F, -0.10F, -0.44F, 0.48F, 0.80F, 0.44F, 1.0F, 0.84F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, -0.12F, 0.24F, 0.40F, 0.12F, 0.50F, 0.49F, 1.0F, 0.96F, 0.48F, 1.0F);
                });
                poseStack.pushPose();
                poseStack.translate(0.0F, 1.18F + Mth.sin(timeSec * 4.5F + faseAnim) * 0.10F, 0.0F);
                poseStack.rotateDegrees(Axis.YP, (timeSec * 140.0F) % 360.0F);
                poseStack.rotateDegrees(Axis.XP, 45.0F);
                poseStack.rotateDegrees(Axis.ZP, 45.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.19F, -0.19F, -0.19F, 0.19F, 0.19F, 0.19F, 0.38F, 1.0F, 1.0F, 1.0F);
                });
                poseStack.popPose();
            }
            case PescaTesorosSyncPayload.TIPO_BOTA_VIEJA -> {
                poseStack.rotateDegrees(Axis.YP, (timeSec * 42.0F + faseAnim) % 360.0F);
                poseStack.rotateDegrees(Axis.ZP, 22.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.22F, -0.12F, -0.18F, 0.26F, 0.02F, 0.18F, 0.22F, 0.17F, 0.13F, 1.0F);
                    drawSolidBox(vc, pose, -0.20F, 0.02F, -0.16F, 0.34F, 0.22F, 0.16F, 0.38F, 0.26F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, -0.20F, 0.22F, -0.16F, 0.08F, 0.66F, 0.16F, 0.42F, 0.30F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.23F, 0.62F, -0.18F, 0.11F, 0.72F, 0.18F, 0.56F, 0.54F, 0.50F, 1.0F);
                });
            }
            case PescaTesorosSyncPayload.TIPO_PEZ_GLOBO -> {
                float puff = 1.0F + 0.09F * Mth.sin(timeSec * 7.0F + faseAnim);
                poseStack.scale(puff, puff, puff);
                poseStack.translate(0.0F, 0.20F, 0.0F);
                poseStack.rotateDegrees(Axis.YP, (timeSec * 65.0F + faseAnim) % 360.0F);
                collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                    drawSolidBox(vc, pose, -0.36F, -0.30F, -0.36F, 0.36F, 0.28F, 0.36F, 0.42F, 0.12F, 0.56F, 1.0F);
                    drawSolidBox(vc, pose, -0.32F, 0.10F, -0.32F, 0.32F, 0.38F, 0.32F, 0.26F, 0.06F, 0.38F, 1.0F);
                    drawSolidBox(vc, pose, -0.30F, -0.34F, -0.30F, 0.30F, -0.22F, 0.30F, 0.58F, 0.18F, 0.44F, 1.0F);

                    drawSolidBox(vc, pose, -0.56F, -0.07F, -0.07F, -0.36F, 0.07F, 0.07F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.66F, -0.04F, -0.04F, -0.56F, 0.04F, 0.04F, 0.98F, 0.96F, 1.0F, 1.0F);
                    drawSolidBox(vc, pose, 0.36F, -0.07F, -0.07F, 0.56F, 0.07F, 0.07F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, 0.56F, -0.04F, -0.04F, 0.66F, 0.04F, 0.04F, 0.98F, 0.96F, 1.0F, 1.0F);

                    drawSolidBox(vc, pose, -0.07F, -0.07F, -0.56F, 0.07F, 0.07F, -0.36F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.04F, -0.04F, -0.66F, 0.04F, 0.04F, -0.56F, 0.98F, 0.96F, 1.0F, 1.0F);
                    drawSolidBox(vc, pose, -0.07F, -0.07F, 0.36F, 0.07F, 0.07F, 0.56F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.04F, -0.04F, 0.56F, 0.04F, 0.04F, 0.66F, 0.98F, 0.96F, 1.0F, 1.0F);

                    drawSolidBox(vc, pose, -0.07F, 0.38F, -0.07F, 0.07F, 0.58F, 0.07F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.04F, 0.58F, -0.04F, 0.04F, 0.68F, 0.04F, 0.98F, 0.96F, 1.0F, 1.0F);

                    drawSolidBox(vc, pose, -0.46F, 0.24F, -0.46F, -0.28F, 0.42F, -0.28F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, 0.28F, 0.24F, -0.46F, 0.46F, 0.42F, -0.28F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, -0.46F, 0.24F, 0.28F, -0.28F, 0.42F, 0.46F, 0.95F, 0.16F, 0.20F, 1.0F);
                    drawSolidBox(vc, pose, 0.28F, 0.24F, 0.28F, 0.46F, 0.42F, 0.46F, 0.95F, 0.16F, 0.20F, 1.0F);

                    drawSolidBox(vc, pose, -0.25F, 0.00F, 0.35F, -0.09F, 0.16F, 0.40F, 0.98F, 0.96F, 1.0F, 1.0F);
                    drawSolidBox(vc, pose, 0.09F, 0.00F, 0.35F, 0.25F, 0.16F, 0.40F, 0.98F, 0.96F, 1.0F, 1.0F);
                    drawSolidBox(vc, pose, -0.19F, 0.03F, 0.39F, -0.11F, 0.12F, 0.43F, 0.08F, 0.04F, 0.10F, 1.0F);
                    drawSolidBox(vc, pose, 0.11F, 0.03F, 0.39F, 0.19F, 0.12F, 0.43F, 0.08F, 0.04F, 0.10F, 1.0F);
                    drawSolidBox(vc, pose, -0.28F, 0.16F, 0.37F, -0.06F, 0.23F, 0.44F, 0.95F, 0.14F, 0.18F, 1.0F);
                    drawSolidBox(vc, pose, 0.06F, 0.16F, 0.37F, 0.28F, 0.23F, 0.44F, 0.95F, 0.14F, 0.18F, 1.0F);
                });
            }
            default -> {
            }
        }
        poseStack.popPose();
    }

    private static void renderFisherBotSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            PescaTesorosClientManager.BotVisualState bv, double pierY, float timeSec, Vec3 camPos
    ) {
        float cr = ((bv.colorRgb >> 16) & 0xFF) / 255.0F;
        float cg = ((bv.colorRgb >> 8) & 0xFF) / 255.0F;
        float cb = (bv.colorRgb & 0xFF) / 255.0F;
        float bob = Mth.sin(timeSec * 3.0F + bv.botId * 1.7F) * 0.025F;
        float rodPitch = bv.cargando ? -32.0F : (bv.aturdido ? 18.0F : 22.0F);

        poseStack.pushPose();
        poseStack.translate(bv.x - camPos.x, pierY - camPos.y, bv.z - camPos.z);
        poseStack.rotateDegrees(Axis.YP, -bv.yawDeg);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, -0.22F, 0.0F, -0.11F, -0.04F, 0.72F, 0.11F, 0.20F, 0.28F, 0.42F, 1.0F);
            drawSolidBox(vc, pose, 0.04F, 0.0F, -0.11F, 0.22F, 0.72F, 0.11F, 0.20F, 0.28F, 0.42F, 1.0F);
            drawSolidBox(vc, pose, -0.25F, 0.72F, -0.15F, 0.25F, 1.42F + bob, 0.15F, cr, cg, cb, 1.0F);
            drawSolidBox(vc, pose, -0.42F, 0.86F, -0.10F, -0.25F, 1.40F + bob, 0.10F, cr * 0.88F, cg * 0.88F, cb * 0.88F, 1.0F);

            drawSolidBox(vc, pose, -0.24F, 1.42F + bob, -0.24F, 0.24F, 1.90F + bob, 0.24F, 0.94F, 0.82F, 0.70F, 1.0F);
            drawSolidBox(vc, pose, -0.16F, 1.62F + bob, 0.23F, -0.07F, 1.70F + bob, 0.26F, 0.10F, 0.10F, 0.14F, 1.0F);
            drawSolidBox(vc, pose, 0.07F, 1.62F + bob, 0.23F, 0.16F, 1.70F + bob, 0.26F, 0.10F, 0.10F, 0.14F, 1.0F);

            drawSolidBox(vc, pose, -0.46F, 1.84F + bob, -0.46F, 0.46F, 1.92F + bob, 0.46F, 0.94F, 0.80F, 0.46F, 1.0F);
            drawSolidBox(vc, pose, -0.26F, 1.92F + bob, -0.26F, 0.26F, 2.04F + bob, 0.26F, cr, cg, cb, 1.0F);
            drawSolidBox(vc, pose, -0.25F, 2.04F + bob, -0.25F, 0.25F, 2.18F + bob, 0.25F, 0.94F, 0.80F, 0.46F, 1.0F);
        });

        poseStack.pushPose();
        poseStack.translate(0.34F, 1.34F + bob, 0.06F);
        poseStack.rotateDegrees(Axis.XP, rodPitch);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, -0.09F, -0.10F, -0.09F, 0.09F, 0.10F, 0.50F, cr * 0.88F, cg * 0.88F, cb * 0.88F, 1.0F);
            drawSolidBox(vc, pose, -0.04F, -0.04F, 0.45F, 0.04F, 0.04F, 1.75F, 0.48F, 0.30F, 0.14F, 1.0F);
            drawSolidBox(vc, pose, -0.06F, -0.10F, 0.58F, 0.06F, 0.06F, 0.72F, 1.0F, 0.84F, 0.22F, 1.0F);
        });
        poseStack.popPose();

        if (bv.aturdido) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 2.38F + bob, 0.0F);
            poseStack.rotateDegrees(Axis.YP, (timeSec * 280.0F) % 360.0F);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                for (int i = 0; i < 3; i++) {
                    float a = (float) (Math.PI * 2.0D * i / 3.0D);
                    float sx = Mth.cos(a) * 0.42F;
                    float sz = Mth.sin(a) * 0.42F;
                    drawSolidBox(vc, pose, sx - 0.07F, -0.07F, sz - 0.07F, sx + 0.07F, 0.07F, sz + 0.07F, 1.0F, 0.90F, 0.20F, 1.0F);
                }
            });
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static double[] computeLocalRodTipWorldPos(Camera camera, Minecraft mc) {
        Vec3 camPos = camera.position();
        Vector3fc fwd = camera.forwardVector();
        Vector3fc left = camera.leftVector();
        Vector3fc up = camera.upVector();
        double rightX = -left.x();
        double rightY = -left.y();
        double rightZ = -left.z();

        float armSign = (mc.player != null && mc.player.getMainArm() == HumanoidArm.RIGHT) ? 1.0F : -1.0F;
        double fwdDist = 0.88D;
        double rightDist = armSign * 0.36D;
        double upDist = -0.14D;

        if (PescaTesorosClientManager.isCharging()) {
            float p = PescaTesorosClientManager.getChargePower();
            fwdDist -= 0.08D * p;
            upDist += 0.12D * p;
            rightDist += armSign * 0.02D * p;
        } else {
            float whipT = PescaTesorosClientManager.getCastWhipProgress();
            if (whipT > 0.0F) {
                float ease = (float) Math.pow(whipT, 0.65D);
                float whip = Mth.sin(ease * (float) Math.PI);
                fwdDist += 0.12D * whip;
                upDist -= 0.10D * whip;
            } else if (PescaTesorosClientManager.isLocalReeling() || PescaTesorosClientManager.getCatchTugProgress() > 0.0F) {
                float tugT = PescaTesorosClientManager.getCatchTugProgress();
                float tug = tugT > 0.0F ? Mth.sin(tugT * (float) Math.PI) : 0.0F;
                upDist += 0.04D + 0.08D * tug;
            } else if (PescaTesorosClientManager.isLocalLineOut()) {
                fwdDist += 0.04D;
                upDist -= 0.02D;
            }
        }

        return new double[] {
                camPos.x + fwd.x() * fwdDist + rightX * rightDist + up.x() * upDist,
                camPos.y + fwd.y() * fwdDist + rightY * rightDist + up.y() * upDist,
                camPos.z + fwd.z() * fwdDist + rightZ * rightDist + up.z() * upDist
        };
    }

    private static double[] computeBotRodTipWorldPos(PescaTesorosClientManager.BotVisualState bv, double pierY, float timeSec) {
        float bob = Mth.sin(timeSec * 3.0F + bv.botId * 1.7F) * 0.025F;
        float rodPitchDeg = bv.cargando ? -32.0F : (bv.aturdido ? 18.0F : 22.0F);
        double pitchRad = Math.toRadians(rodPitchDeg);
        double localX = 0.34D;
        double localY = 1.34D + bob - Math.sin(pitchRad) * 1.75D;
        double localZ = 0.06D + Math.cos(pitchRad) * 1.75D;
        double yawRad = Math.toRadians(-bv.yawDeg);
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        return new double[] {
                bv.x + localX * cosY + localZ * sinY,
                pierY + localY,
                bv.z - localX * sinY + localZ * cosY
        };
    }

    private static void renderCastAndLineSolid(
            PoseStack poseStack, SubmitNodeCollector collector,
            Minecraft mc, PescaTesorosClientManager.CastVisualState cv,
            double waterY, double pierY, long nowMs, float timeSec, float partialTick, Vec3 camPos
    ) {
        double sx = cv.startX;
        double sy = cv.startY;
        double sz = cv.startZ;
        boolean esLocal = mc.player != null && cv.ownerId != null && cv.ownerId.equals(mc.player.getUUID());
        if (esLocal && !PescaTesorosClientManager.isCinematicActive()) {
            double[] tip = computeLocalRodTipWorldPos(mc.gameRenderer.mainCamera(), mc);
            sx = tip[0];
            sy = tip[1];
            sz = tip[2];
        } else if (cv.ownerId != null && mc.level != null) {
            for (AbstractClientPlayer cp : mc.level.players()) {
                if (cp.getUUID().equals(cv.ownerId)) {
                    Vec3 pos = cp.getPosition(partialTick);
                    double yawRad = Math.toRadians(cp.getViewYRot(partialTick));
                    double fwdX = -Math.sin(yawRad);
                    double fwdZ = Math.cos(yawRad);
                    double rightX = -fwdZ;
                    double rightZ = fwdX;
                    sx = pos.x + rightX * 0.34D + fwdX * 1.15D;
                    sy = pos.y + 1.48D;
                    sz = pos.z + rightZ * 0.34D + fwdZ * 1.15D;
                    break;
                }
            }
        } else if (cv.botId >= 0) {
            PescaTesorosClientManager.BotVisualState bv = PescaTesorosClientManager.getBot(cv.botId);
            if (bv != null) {
                double[] tip = computeBotRodTipWorldPos(bv, pierY, timeSec);
                sx = tip[0];
                sy = tip[1];
                sz = tip[2];
            }
        }

        float t = PescaTesorosClientManager.getInterpolatedCastProgress(cv, nowMs);
        double bx;
        double by;
        double bz;
        if (cv.estado == PescaTesorosSyncPayload.CAST_VOLANDO) {
            double hDist = Math.hypot(cv.targetX - sx, cv.targetZ - sz);
            double arcH = 1.15D + Math.min(1.15D, hDist * 0.06D);
            bx = Mth.lerp(t, sx, cv.targetX);
            bz = Mth.lerp(t, sz, cv.targetZ);
            by = Mth.lerp(t, sy, waterY + 0.08D) + 4.0D * t * (1.0D - t) * arcH;
        } else if (cv.estado == PescaTesorosSyncPayload.CAST_EN_AGUA) {
            bx = cv.targetX;
            bz = cv.targetZ;
            by = waterY + 0.06D + Mth.sin(timeSec * 8.0F + cv.castId) * 0.03D;
        } else {
            bx = Mth.lerp(t, cv.targetX, sx);
            bz = Mth.lerp(t, cv.targetZ, sz);
            by = Mth.lerp(t, waterY + 0.12D, sy) + 4.0D * t * (1.0D - t) * 0.35D;
        }

        final double fsx = sx;
        final double fsy = sy;
        final double fsz = sz;
        final double fbx = bx;
        final double fby = by;
        final double fbz = bz;
        final double sag = (cv.estado == PescaTesorosSyncPayload.CAST_EN_AGUA)
                ? 0.42D
                : (cv.estado == PescaTesorosSyncPayload.CAST_VOLANDO
                        ? 0.12D
                        : (cv.tipoCapturado >= 0 ? 0.06D : 0.14D));
        final double minLineY = waterY + 0.04D;

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            int segs = 14;
            for (int i = 0; i < segs; i++) {
                float u0 = (float) i / (float) segs;
                float u1 = (float) (i + 1) / (float) segs;
                double x0 = Mth.lerp(u0, fsx, fbx);
                double y0 = Math.max(minLineY, Mth.lerp(u0, fsy, fby) - 4.0D * u0 * (1.0D - u0) * sag);
                double z0 = Mth.lerp(u0, fsz, fbz);
                double x1 = Mth.lerp(u1, fsx, fbx);
                double y1 = Math.max(minLineY, Mth.lerp(u1, fsy, fby) - 4.0D * u1 * (1.0D - u1) * sag);
                double z1 = Mth.lerp(u1, fsz, fbz);
                float halfW = Mth.lerp(u0, 0.006F, 0.011F);
                drawCameraRibbonSegment(vc, pose,
                        x0, y0, z0, x1, y1, z1,
                        camPos.x, camPos.y, camPos.z,
                        halfW, 0.94F, 0.96F, 1.0F);
            }
        });
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(bx - camPos.x, by - camPos.y, bz - camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
            drawSolidBox(vc, pose, -0.075F, -0.07F, -0.075F, 0.075F, 0.01F, 0.075F, 0.96F, 0.96F, 0.98F, 1.0F);
            drawSolidBox(vc, pose, -0.075F, 0.01F, -0.075F, 0.075F, 0.09F, 0.075F, 0.94F, 0.18F, 0.18F, 1.0F);
            drawSolidBox(vc, pose, -0.014F, -0.17F, -0.014F, 0.014F, -0.07F, 0.014F, 0.78F, 0.82F, 0.88F, 1.0F);
        });
        poseStack.popPose();

        if (cv.estado == PescaTesorosSyncPayload.CAST_RECOGIENDO && cv.tipoCapturado >= 0) {
            renderLagoonItemSolid(poseStack, collector, cv.tipoCapturado, bx, by - 0.42D, bz, 0.0D, cv.castId * 23, timeSec, camPos);
        }
    }

    private static void drawCameraRibbonSegment(
            VertexConsumer vc, PoseStack.Pose pose,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double cx, double cy, double cz,
            float halfW, float r, float g, float b
    ) {
        double tx = x1 - x0;
        double ty = y1 - y0;
        double tz = z1 - z0;
        double mx = (x0 + x1) * 0.5D - cx;
        double my = (y0 + y1) * 0.5D - cy;
        double mz = (z0 + z1) * 0.5D - cz;
        double px = ty * mz - tz * my;
        double py = tz * mx - tx * mz;
        double pz = tx * my - ty * mx;
        double len = Math.sqrt(px * px + py * py + pz * pz);
        if (len < 1.0E-5D) {
            px = halfW;
            py = 0.0D;
            pz = 0.0D;
        } else {
            double inv = halfW / len;
            px *= inv;
            py *= inv;
            pz *= inv;
        }
        drawQuad(vc, pose,
                (float) (x0 - px), (float) (y0 - py), (float) (z0 - pz),
                (float) (x1 - px), (float) (y1 - py), (float) (z1 - pz),
                (float) (x1 + px), (float) (y1 + py), (float) (z1 + pz),
                (float) (x0 + px), (float) (y0 + py), (float) (z0 + pz),
                0.0F, 1.0F, 0.0F, r, g, b, 1.0F);
    }

    private static void renderLighthouseBeamAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            PescaTesorosSyncPayload p, double waterY, float timeSec, boolean goldenWave, Vec3 camPos
    ) {
        double lagoonHalfW = (p.pierHalfWidth() <= 9) ? 16.0D : 22.0D;
        double lx = p.centerX() + lagoonHalfW + 5.0D;
        double ly = waterY + 14.5D;
        double lz = p.pierZ() - 24.0D;
        float speed = goldenWave ? 1.15F : 0.65F;
        float yaw = timeSec * speed;
        float br = 1.0F;
        float bg = goldenWave ? 0.88F : 0.94F;
        float bb = goldenWave ? 0.36F : 0.68F;
        float alpha = goldenWave ? 0.28F : 0.20F;

        poseStack.pushPose();
        poseStack.translate(lx - camPos.x, ly - camPos.y, lz - camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int side = 0; side < 2; side++) {
                float a = yaw + side * (float) Math.PI;
                float dx = Mth.cos(a);
                float dz = Mth.sin(a);
                float px = -dz;
                float pz = dx;
                float len = 28.0F;
                float r0 = 0.85F;
                float r1 = 4.6F;
                vc.addVertex(mat, dx * 1.1F - px * r0, -0.5F, dz * 1.1F - pz * r0).setColor(br, bg, bb, alpha);
                vc.addVertex(mat, dx * 1.1F + px * r0, 0.5F, dz * 1.1F + pz * r0).setColor(br, bg, bb, alpha);
                vc.addVertex(mat, dx * len + px * r1, -2.5F, dz * len + pz * r1).setColor(br, bg, bb, 0.0F);
                vc.addVertex(mat, dx * len - px * r1, -4.5F, dz * len - pz * r1).setColor(br, bg, bb, 0.0F);

                vc.addVertex(mat, dx * 1.1F - px * r0, 0.0F, dz * 1.1F - pz * r0).setColor(br, bg, bb, alpha * 0.85F);
                vc.addVertex(mat, dx * 1.1F + px * r0, 0.0F, dz * 1.1F + pz * r0).setColor(br, bg, bb, alpha * 0.85F);
                vc.addVertex(mat, dx * len + px * r1, -3.5F, dz * len + pz * r1).setColor(br, bg, bb, 0.0F);
                vc.addVertex(mat, dx * len - px * r1, -3.5F, dz * len - pz * r1).setColor(br, bg, bb, 0.0F);
            }
        });
        poseStack.popPose();
    }

    private static void renderWaterRipplesAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double waterY, float timeSec, boolean goldenWave, Vec3 camPos
    ) {
        poseStack.pushPose();
        poseStack.translate(-camPos.x, (waterY + 0.03D) - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (PescaTesorosClientManager.ItemVisualState iv : PescaTesorosClientManager.getItems()) {
                if (iv.atrapado || iv.tipo == PescaTesorosSyncPayload.TIPO_PEZ_GLOBO) {
                    continue;
                }
                float p = (timeSec * 0.9F + iv.faseAnim * 0.05F) % 1.0F;
                float rIn = 0.35F + p * 0.75F;
                float rOut = rIn + 0.12F;
                float a = (1.0F - p) * (goldenWave ? 0.44F : 0.36F);
                float cr = goldenWave ? 1.0F : 0.75F;
                float cg = goldenWave ? 0.90F : 0.96F;
                float cb = goldenWave ? 0.45F : 1.0F;
                drawHorizRingAt(vc, mat, (float) iv.x, 0.0F, (float) iv.z, rIn, rOut, 18, cr, cg, cb, a);
            }
        });
        poseStack.popPose();
    }

    private static void renderPufferHazardAurasAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double waterY, float timeSec, Vec3 camPos
    ) {
        poseStack.pushPose();
        poseStack.translate(-camPos.x, (waterY + 0.036D) - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (PescaTesorosClientManager.ItemVisualState iv : PescaTesorosClientManager.getItems()) {
                if (iv.atrapado || iv.tipo != PescaTesorosSyncPayload.TIPO_PEZ_GLOBO) {
                    continue;
                }
                float pulse = 0.65F + 0.35F * Mth.sin(timeSec * 6.5F + iv.faseAnim);
                drawDiscAt(vc, mat, (float) iv.x, 0.0F, (float) iv.z, 1.08F, 18, 0.72F, 0.14F, 0.56F, 0.30F * pulse);
                drawHorizRingAt(vc, mat, (float) iv.x, 0.004F, (float) iv.z, 0.76F, 0.98F, 22, 0.96F, 0.18F, 0.32F, 0.68F * pulse);
            }
        });
        poseStack.popPose();
    }

    private static void renderChestHalosAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double waterY, float timeSec, boolean goldenWave, Vec3 camPos
    ) {
        poseStack.pushPose();
        poseStack.translate(-camPos.x, (waterY + 0.04D) - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (PescaTesorosClientManager.ItemVisualState iv : PescaTesorosClientManager.getItems()) {
                if (iv.atrapado) {
                    continue;
                }
                if (iv.tipo != PescaTesorosSyncPayload.TIPO_COFRE_TESORO
                        && iv.tipo != PescaTesorosSyncPayload.TIPO_COFRE_REAL) {
                    continue;
                }
                boolean real = iv.tipo == PescaTesorosSyncPayload.TIPO_COFRE_REAL;
                float pulse = 0.68F + 0.32F * Mth.sin(timeSec * 4.5F + iv.faseAnim);
                float boost = goldenWave ? 1.25F : 1.0F;
                float cr = real ? (goldenWave ? 0.85F : 0.45F) : 1.0F;
                float cg = real ? 0.95F : 0.84F;
                float cb = real ? (goldenWave ? 0.55F : 1.0F) : 0.22F;
                drawDiscAt(vc, mat, (float) iv.x, 0.0F, (float) iv.z, real ? 1.65F : 1.25F, 18, cr, cg, cb, (real ? 0.34F : 0.24F) * pulse * boost);
                drawVerticalCylinderAt(vc, mat, (float) iv.x, (float) iv.z, 0.0F, real ? 2.6F : 1.7F, real ? 0.72F : 0.56F, 14, cr, cg, cb, 0.16F * pulse * boost);
            }
        });
        poseStack.popPose();
    }

    private static void renderGoldenBurstsAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double waterY, long nowMs, Vec3 camPos
    ) {
        List<PescaTesorosClientManager.GoldenBurst> bursts = PescaTesorosClientManager.getAndPruneGoldenBursts(nowMs);
        if (bursts.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(-camPos.x, (waterY + 0.05D) - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (PescaTesorosClientManager.GoldenBurst gb : bursts) {
                float p = PescaTesorosClientManager.getGoldenBurstProgress(gb, nowMs);
                float a = (1.0F - p) * (gb.royal ? 0.72F : 0.56F);
                float cr = gb.royal ? 0.65F : 1.0F;
                float cg = gb.royal ? 1.0F : 0.88F;
                float cb = gb.royal ? 0.88F : 0.24F;
                float ringR = 0.55F + p * (gb.royal ? 3.0F : 2.3F);
                drawHorizRingAt(vc, mat, (float) gb.x, 0.0F, (float) gb.z, ringR, ringR + 0.28F, 24, cr, cg, cb, a);
                drawVerticalCylinderAt(vc, mat, (float) gb.x, (float) gb.z, 0.0F, 1.5F + p * (gb.royal ? 6.2F : 4.2F), 0.55F + p * 0.45F, 16, 1.0F, 0.92F, 0.35F, a * 0.55F);
            }
        });
        poseStack.popPose();
    }

    private static void renderSplashRipplesAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            double waterY, long nowMs, boolean goldenWave, Vec3 camPos
    ) {
        List<PescaTesorosClientManager.SplashRipple> ripples = PescaTesorosClientManager.getAndPruneRipples(nowMs);
        if (ripples.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(-camPos.x, (waterY + 0.035D) - camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (PescaTesorosClientManager.SplashRipple sr : ripples) {
                float p = PescaTesorosClientManager.getRippleProgress(sr, nowMs);
                float r1 = 0.25F + p * 2.05F;
                float r2 = 0.15F + p * 1.35F;
                float a = (1.0F - p) * 0.78F;
                drawHorizRingAt(vc, mat, (float) sr.x, 0.0F, (float) sr.z, r1, r1 + 0.20F, 22, goldenWave ? 1.0F : 0.88F, 0.98F, goldenWave ? 0.60F : 1.0F, a);
                drawHorizRingAt(vc, mat, (float) sr.x, 0.004F, (float) sr.z, r2, r2 + 0.14F, 18, goldenWave ? 1.0F : 0.35F, goldenWave ? 0.85F : 0.95F, goldenWave ? 0.25F : 1.0F, a * 0.65F);
            }
        });
        poseStack.popPose();
    }

    private static void renderLocalAimPreviewAdditive(
            PoseStack poseStack, SubmitNodeCollector collector,
            Minecraft mc, double waterY, float timeSec, boolean goldenWave, float partialTick, Vec3 camPos
    ) {
        double[] start = computeLocalRodTipWorldPos(mc.gameRenderer.mainCamera(), mc);
        double[] target = PescaTesorosClientManager.computeLocalAimTarget(mc.player, partialTick);
        if (target == null) {
            return;
        }
        int status = PescaTesorosClientManager.getAimTargetStatus(target[0], target[1]);
        float rr;
        float rg;
        float rb;
        float pulse;
        if (status == PescaTesorosClientManager.AIM_TREASURE) {
            rr = 0.17F;
            rg = 1.0F;
            rb = 0.47F;
            pulse = 0.82F + 0.18F * Mth.sin(timeSec * 10.0F);
        } else if (status == PescaTesorosClientManager.AIM_HAZARD) {
            rr = 1.0F;
            rg = 0.23F;
            rb = 0.23F;
            pulse = 0.84F + 0.16F * Mth.sin(timeSec * 12.0F);
        } else {
            rr = 1.0F;
            rg = goldenWave ? 0.90F : 0.96F;
            rb = goldenWave ? 0.46F : 0.72F;
            pulse = 0.85F + 0.15F * Mth.sin(timeSec * 6.0F);
        }

        float power01 = PescaTesorosClientManager.getChargePower();
        double arcH = 1.15D + power01 * 1.15D;
        float ty = (float) (waterY + 0.05D);
        float tx = (float) target[0];
        float tz = (float) target[1];

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawHorizRingAt(vc, mat, tx, ty - 0.005F, tz, 1.28F, 1.78F, 36, 0.03F, 0.08F, 0.18F, 0.72F);
            drawDiscAt(vc, mat, tx, ty - 0.005F, tz, 0.34F, 18, 0.03F, 0.08F, 0.18F, 0.65F);
        });

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int segs = 14;
            for (int i = 0; i < segs; i++) {
                float u0 = 0.08F + (0.90F * i) / segs;
                float u1 = u0 + (0.48F / segs);
                double x0 = Mth.lerp(u0, start[0], target[0]);
                double z0 = Mth.lerp(u0, start[2], target[1]);
                double y0 = Mth.lerp(u0, start[1], waterY + 0.05D) + 4.0D * u0 * (1.0D - u0) * arcH;
                double x1 = Mth.lerp(u1, start[0], target[0]);
                double z1 = Mth.lerp(u1, start[2], target[1]);
                double y1 = Mth.lerp(u1, start[1], waterY + 0.05D) + 4.0D * u1 * (1.0D - u1) * arcH;
                float flow = 0.55F + 0.45F * Mth.sin(u0 * 14.0F - timeSec * 10.0F);
                float a = (0.38F + 0.42F * u0) * flow;
                float taper = u0 < 0.25F ? Mth.lerp((u0 - 0.08F) / 0.17F, 0.008F, 0.022F) : 0.022F;
                drawAdditiveArcSegment(vc, mat, x0, y0, z0, x1, y1, z1, camPos.x, camPos.y, camPos.z, taper, rr, rg, rb, a);
            }

            drawHorizRingAt(vc, mat, tx, ty + 0.002F, tz, 1.38F, 1.66F, 36, rr, rg, rb, 0.92F * pulse);
            drawDiscAt(vc, mat, tx, ty + 0.003F, tz, 0.22F, 18, rr, rg, rb, 0.92F * pulse);

            float tickIn = 0.72F;
            float tickOut = 1.92F;
            float tw = 0.08F;
            vc.addVertex(mat, tx - tickOut, ty + 0.004F, tz - tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx - tickIn, ty + 0.004F, tz - tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx - tickIn, ty + 0.004F, tz + tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx - tickOut, ty + 0.004F, tz + tw).setColor(rr, rg, rb, 0.90F * pulse);

            vc.addVertex(mat, tx + tickIn, ty + 0.004F, tz - tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tickOut, ty + 0.004F, tz - tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tickOut, ty + 0.004F, tz + tw).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tickIn, ty + 0.004F, tz + tw).setColor(rr, rg, rb, 0.90F * pulse);

            vc.addVertex(mat, tx - tw, ty + 0.004F, tz - tickOut).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tw, ty + 0.004F, tz - tickOut).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tw, ty + 0.004F, tz - tickIn).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx - tw, ty + 0.004F, tz - tickIn).setColor(rr, rg, rb, 0.90F * pulse);

            vc.addVertex(mat, tx - tw, ty + 0.004F, tz + tickIn).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tw, ty + 0.004F, tz + tickIn).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx + tw, ty + 0.004F, tz + tickOut).setColor(rr, rg, rb, 0.90F * pulse);
            vc.addVertex(mat, tx - tw, ty + 0.004F, tz + tickOut).setColor(rr, rg, rb, 0.90F * pulse);
        });
        poseStack.popPose();
    }

    private static void drawAdditiveArcSegment(
            VertexConsumer vc, Matrix4f mat,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double cx, double cy, double cz,
            float halfW, float r, float g, float b, float a
    ) {
        double tx = x1 - x0;
        double ty = y1 - y0;
        double tz = z1 - z0;
        double mx = (x0 + x1) * 0.5D - cx;
        double my = (y0 + y1) * 0.5D - cy;
        double mz = (z0 + z1) * 0.5D - cz;
        double px = ty * mz - tz * my;
        double py = tz * mx - tx * mz;
        double pz = tx * my - ty * mx;
        double len = Math.sqrt(px * px + py * py + pz * pz);
        if (len < 1.0E-5D) {
            px = halfW;
            py = 0.0D;
            pz = 0.0D;
        } else {
            double inv = halfW / len;
            px *= inv;
            py *= inv;
            pz *= inv;
        }
        vc.addVertex(mat, (float) (x0 - px), (float) (y0 - py), (float) (z0 - pz)).setColor(r, g, b, a);
        vc.addVertex(mat, (float) (x1 - px), (float) (y1 - py), (float) (z1 - pz)).setColor(r, g, b, a);
        vc.addVertex(mat, (float) (x1 + px), (float) (y1 + py), (float) (z1 + pz)).setColor(r, g, b, a);
        vc.addVertex(mat, (float) (x0 + px), (float) (y0 + py), (float) (z0 + pz)).setColor(r, g, b, a);
    }

    private static void drawDiscAt(VertexConsumer vc, Matrix4f mat, float cx, float y, float cz, float radius, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            vc.addVertex(mat, cx, y, cz).setColor(r, g, b, a);
            vc.addVertex(mat, cx + Mth.cos(a0) * radius, y, cz + Mth.sin(a0) * radius).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, cx + Mth.cos(a1) * radius, y, cz + Mth.sin(a1) * radius).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, cx, y, cz).setColor(r, g, b, a);
        }
    }

    private static void drawHorizRingAt(VertexConsumer vc, Matrix4f mat, float cx, float y, float cz, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, cx + c0 * rIn, y, cz + s0 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c0 * rOut, y, cz + s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c1 * rOut, y, cz + s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c1 * rIn, y, cz + s1 * rIn).setColor(r, g, b, a);
        }
    }

    private static void drawVerticalCylinderAt(VertexConsumer vc, Matrix4f mat, float cx, float cz, float y0, float y1, float radius, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float x0 = cx + Mth.cos(a0) * radius;
            float z0 = cz + Mth.sin(a0) * radius;
            float x1 = cx + Mth.cos(a1) * radius;
            float z1 = cz + Mth.sin(a1) * radius;
            vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
            vc.addVertex(mat, x1, y0, z1).setColor(r, g, b, a);
            vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, 0.0F);
            vc.addVertex(mat, x0, y1, z0).setColor(r, g, b, 0.0F);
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
