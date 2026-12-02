package com.luishugomod01.client.oguh;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public final class OguhExtraWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static BanishedPlayerModel banishedWide;
    private static BanishedPlayerModel banishedSlim;
    private static EntityModelSet cachedModelSet;

    private OguhExtraWorldRenderer() {}

    private static final class BanishedPlayerModel extends PlayerModel {
        BanishedPlayerModel(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            float sec = Mth.clamp(state.ageInTicks, 0.0f, 5.6f);

            if (sec < 0.80f) {
                float u = sec / 0.80f;
                float shiver = Mth.sin(sec * 32.0f) * (0.015f + 0.025f * u);
                this.head.xRot = Mth.lerp(u, 0.18f, 0.58f) + shiver;
                this.head.yRot = Mth.sin(sec * 13.0f) * 0.05f;
                this.head.zRot = shiver * 0.6f;
                this.rightArm.xRot = 0.08f;
                this.leftArm.xRot = 0.08f;
                this.rightArm.zRot = 0.06f + Math.abs(shiver) * 0.4f;
                this.leftArm.zRot = -0.06f - Math.abs(shiver) * 0.4f;
                this.rightLeg.xRot = 0.03f;
                this.leftLeg.xRot = -0.03f;
            } else if (sec < 2.20f) {
                float struggleWave = Mth.sin((sec - 0.80f) * 8.5f);
                if (sec < 1.55f) {
                    float u = (sec - 0.80f) / 0.75f;
                    float raise = Mth.sin(u * Mth.PI);
                    this.head.xRot = Mth.lerp(u, 0.58f, -0.18f) + Mth.sin(sec * 38.0f) * 0.04f;
                    this.head.yRot = Mth.sin(sec * 24.0f) * 0.14f;
                    this.head.zRot = Mth.cos(sec * 30.0f) * 0.06f;
                    this.rightArm.xRot = -0.45f * raise + struggleWave * 0.24f;
                    this.leftArm.xRot = -0.45f * raise - struggleWave * 0.24f;
                    this.rightArm.zRot = 0.12f + 0.46f * raise;
                    this.leftArm.zRot = -0.12f - 0.46f * raise;
                    this.rightLeg.xRot = struggleWave * 0.16f;
                    this.leftLeg.xRot = -struggleWave * 0.16f;
                } else {
                    float u = (sec - 1.55f) / 0.65f;
                    float shiver = Mth.sin(sec * 50.0f) * 0.036f;
                    this.head.xRot = Mth.lerp(u, -0.18f, -0.58f) + shiver;
                    this.head.yRot = Mth.sin(sec * 32.0f) * 0.05f;
                    this.head.zRot = shiver * 0.8f;
                    this.rightArm.xRot = Mth.lerp(u, -0.35f, -0.18f);
                    this.leftArm.xRot = Mth.lerp(u, -0.35f, -0.18f);
                    this.rightArm.zRot = Mth.lerp(u, 0.22f, -0.05f);
                    this.leftArm.zRot = Mth.lerp(u, -0.22f, 0.05f);
                    this.rightLeg.xRot = 0.04f;
                    this.leftLeg.xRot = -0.04f;
                }
            } else if (sec < 3.20f) {
                float u = (sec - 2.20f) / 1.00f;
                float panic = Mth.sin(sec * 64.0f) * (0.04f + 0.04f * u);
                this.head.xRot = Mth.lerp(u, -0.58f, -0.76f) + panic;
                this.head.yRot = Mth.sin(sec * 42.0f) * 0.08f;
                this.head.zRot = panic * 0.9f;
                this.rightArm.xRot = -0.22f + panic * 0.35f;
                this.leftArm.xRot = -0.22f - panic * 0.35f;
                this.rightArm.zRot = -0.06f;
                this.leftArm.zRot = 0.06f;
                this.rightLeg.xRot = 0.14f + panic * 0.45f;
                this.leftLeg.xRot = -0.12f - panic * 0.45f;
            } else {
                float u = Mth.clamp((sec - 3.20f) / 1.40f, 0.0f, 1.0f);
                float reachEase = 1.0f - (1.0f - u) * (1.0f - u);
                float panic = Mth.sin(sec * 68.0f) * 0.055f;
                this.head.xRot = -0.82f + panic;
                this.head.yRot = Mth.sin(sec * 46.0f) * 0.09f;
                this.head.zRot = panic;
                this.rightArm.xRot = Mth.lerp(reachEase, -0.22f, -2.75f) + Mth.sin(sec * 22.0f) * 0.14f;
                this.rightArm.zRot = Mth.lerp(reachEase, -0.06f, 0.22f);
                this.leftArm.xRot = -0.35f - panic * 0.4f;
                this.leftArm.zRot = 0.06f;
                this.rightLeg.xRot = 0.18f;
                this.leftLeg.xRot = -0.16f;
            }
        }
    }

    private static void ensureModelsLoaded() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getEntityModels() == null) {
            return;
        }
        EntityModelSet set = mc.getEntityModels();
        if (cachedModelSet != set) {
            banishedWide = new BanishedPlayerModel(set.bakeLayer(ModelLayers.PLAYER), false);
            banishedSlim = new BanishedPlayerModel(set.bakeLayer(ModelLayers.PLAYER_SLIM), true);
            cachedModelSet = set;
        }
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        List<OguhExtraClientManager.ActiveMeteor> meteors = OguhExtraClientManager.getActiveMeteors();
        List<OguhExtraClientManager.ActiveBanishment> banishments = OguhExtraClientManager.getActiveBanishments();
        if (meteors.isEmpty() && banishments.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        String currentDim = mc.level.dimension().identifier().toString();
        Vec3 camPos = cameraState.pos;

        for (OguhExtraClientManager.ActiveMeteor m : meteors) {
            if (!m.dimensionId.equals(currentDim)) {
                continue;
            }
            long elapsed = now - m.startTimeMs;
            if (elapsed < 0L || elapsed >= (long) m.warningMs + m.fireMs) {
                continue;
            }
            double dx = m.impactX - camPos.x;
            double dy = m.impactY - camPos.y;
            double dz = m.impactZ - camPos.z;
            if (dx * dx + dz * dz > 160.0 * 160.0) {
                continue;
            }
            renderMeteorEvent(poseStack, collector, m, dx, dy, dz, elapsed);
        }

        if (!banishments.isEmpty()) {
            ensureModelsLoaded();
            long nowNano = System.nanoTime();
            for (OguhExtraClientManager.ActiveBanishment b : banishments) {
                if (b.isExpired(now) || !b.dimensionId.equals(currentDim)) {
                    continue;
                }
                double dx = b.x - camPos.x;
                double dy = b.y - camPos.y;
                double dz = b.z - camPos.z;
                if (dx * dx + dz * dz > 160.0 * 160.0) {
                    continue;
                }
                renderBanishment(mc, poseStack, collector, b, dx, dy, dz, Mth.clamp(b.normalizedSeconds(nowNano), 0.0f, 5.6f));
            }
        }
    }

    private static void renderMeteorEvent(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            OguhExtraClientManager.ActiveMeteor m,
            double dx, double dy, double dz,
            long elapsed
    ) {
        if (elapsed < m.warningMs) {
            float p = Mth.clamp((float) elapsed / (float) m.warningMs, 0.0f, 1.0f);
            float urgent = p > 0.75f ? (0.65f + 0.35f * Mth.sin(elapsed * 0.032f)) : 1.0f;
            float fadeIn = Mth.clamp(elapsed / 180.0f, 0.0f, 1.0f);
            float alpha = fadeIn * urgent;

            poseStack.pushPose();
            poseStack.translate(dx, dy + 0.04, dz);
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                int segs = 36;
                float rOuter = m.radius;
                float rInner = Math.max(0.25f, m.radius - 0.24f);
                float fillAlpha = (0.14f + 0.16f * p) * alpha;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

                    drawQuadHoriz(vc, mat,
                            c0 * rInner, s0 * rInner,
                            c0 * rOuter, s0 * rOuter,
                            c1 * rOuter, s1 * rOuter,
                            c1 * rInner, s1 * rInner,
                            1.0f, 0.14f, 0.24f, 0.90f * alpha);

                    drawTriangleHoriz(vc, mat,
                            0.0f, 0.0f,
                            c0 * rInner, s0 * rInner,
                            c1 * rInner, s1 * rInner,
                            0.95f, 0.06f, 0.16f, fillAlpha);
                }

                float shrinkR = Mth.lerp(p, m.radius * 0.96f, 0.12f);
                float shrinkIn = Math.max(0.02f, shrinkR - 0.14f);
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                    drawQuadHoriz(vc, mat,
                            c0 * shrinkIn, s0 * shrinkIn,
                            c0 * shrinkR, s0 * shrinkR,
                            c1 * shrinkR, s1 * shrinkR,
                            c1 * shrinkIn, s1 * shrinkIn,
                            1.0f, 0.55f, 0.62f, 0.85f * alpha);
                }
            });
            poseStack.popPose();

            if (elapsed >= 150L) {
                float t = Mth.clamp((float) (elapsed - 150L) / (float) (m.warningMs - 150L), 0.0f, 1.0f);
                float fallT = t * t * (0.25f + 0.75f * t);
                float relStartX = (float) (m.startX - m.impactX);
                float relStartY = (float) (m.startY - m.impactY);
                float relStartZ = (float) (m.startZ - m.impactZ);
                float mx = Mth.lerp(fallT, relStartX, 0.0f);
                float my = Mth.lerp(fallT, relStartY, 0.35f);
                float mz = Mth.lerp(fallT, relStartZ, 0.0f);

                float dirX = -relStartX;
                float dirY = -relStartY;
                float dirZ = -relStartZ;
                float len = Math.max(0.01f, Mth.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ));
                dirX /= len; dirY /= len; dirZ /= len;

                poseStack.pushPose();
                poseStack.translate(dx + mx, dy + my, dz + mz);
                float tailLen = 5.5f + 2.5f * t;
                float tailX = -dirX * tailLen;
                float tailY = -dirY * tailLen;
                float tailZ = -dirZ * tailLen;

                collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawOctahedron(vc, mat, 0.55f, 1.0f, 0.92f, 0.95f, 0.95f);
                    drawOctahedron(vc, mat, 0.92f, 0.85f, 0.08f, 0.35f, 0.45f);
                    drawEnergyTail(vc, mat, tailX, tailY, tailZ, 0.45f);
                });
                poseStack.popPose();
            }
            return;
        }

        long fireElapsed = elapsed - m.warningMs;
        float fireP = Mth.clamp((float) fireElapsed / (float) m.fireMs, 0.0f, 1.0f);
        float fadeOut = fireP > 0.78f ? 1.0f - (fireP - 0.78f) / 0.22f : 1.0f;

        poseStack.pushPose();
        poseStack.translate(dx, dy + 0.04, dz);
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            if (fireElapsed < 480L) {
                float impT = (float) fireElapsed / 480.0f;
                float impR = Mth.lerp(1.0f - (1.0f - impT) * (1.0f - impT), 0.6f, m.radius * 1.45f);
                float impA = (1.0f - impT) * (1.0f - impT) * 0.85f;
                int segs = 28;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    drawQuadHoriz(vc, mat,
                            Mth.cos(a0) * Math.max(0.2f, impR - 0.4f), Mth.sin(a0) * Math.max(0.2f, impR - 0.4f),
                            Mth.cos(a0) * impR, Mth.sin(a0) * impR,
                            Mth.cos(a1) * impR, Mth.sin(a1) * impR,
                            Mth.cos(a1) * Math.max(0.2f, impR - 0.4f), Mth.sin(a1) * Math.max(0.2f, impR - 0.4f),
                            1.0f, 0.25f, 0.85f, impA);
                }
            }

            float patchR = 2.25f;
            int segs = 24;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                drawTriangleHoriz(vc, mat,
                        0.0f, 0.0f,
                        Mth.cos(a0) * patchR, Mth.sin(a0) * patchR,
                        Mth.cos(a1) * patchR, Mth.sin(a1) * patchR,
                        0.55f, 0.08f, 0.85f, 0.28f * fadeOut);
            }

            int flames = 14;
            for (int f = 0; f < flames; f++) {
                float a = f * 2.39996f;
                float r = (f == 0) ? 0.1f : (0.45f + ((f % 4) * 0.46f));
                float fx = Mth.cos(a) * r;
                float fz = Mth.sin(a) * r;
                float wave = Mth.sin(elapsed * 0.011f + f * 1.7f);
                float h = (0.95f + (f % 3) * 0.35f + wave * 0.25f) * fadeOut;
                float w = 0.28f + (f % 2) * 0.08f;
                drawPurpleFlameCross(vc, mat, fx, fz, w, h, 0.78f * fadeOut);
            }
        });
        poseStack.popPose();
    }

    private static void renderBanishment(
            Minecraft mc,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            OguhExtraClientManager.ActiveBanishment b,
            double dx, double dy, double dz,
            float sec
    ) {
        float sealScale;
        float sealAlpha;
        if (sec < 0.35f) {
            float u = sec / 0.35f;
            float inv = 1.0f - u;
            sealScale = 1.0f - inv * inv * inv;
            sealAlpha = Mth.clamp(sec / 0.14f, 0.0f, 1.0f);
        } else if (sec < 4.80f) {
            sealScale = 1.0f + 0.015f * Mth.sin(sec * 6.5f);
            sealAlpha = 1.0f;
        } else if (sec < 4.92f) {
            float u = (sec - 4.80f) / 0.12f;
            sealScale = 1.0f + 0.09f * Mth.sin(u * Mth.PI);
            sealAlpha = 1.0f;
        } else {
            float u = Mth.clamp((sec - 4.92f) / 0.48f, 0.0f, 1.0f);
            float snap = u * u * u;
            sealScale = Math.max(0.0f, 1.0f - snap);
            sealAlpha = 1.0f - u * u;
        }

        float pitOpen;
        if (sec >= 2.05f && sec < 4.80f) {
            float u = Mth.clamp((sec - 2.05f) / 0.50f, 0.0f, 1.0f);
            pitOpen = 1.0f - (1.0f - u) * (1.0f - u) * (1.0f - u);
        } else if (sec >= 4.80f) {
            float u = Mth.clamp((sec - 4.80f) / 0.72f, 0.0f, 1.0f);
            pitOpen = (1.0f - u) * (1.0f - u);
        } else {
            pitOpen = 0.0f;
        }

        float playerYOff = 0.035f;
        if (sec >= 2.20f && sec < 2.70f) {
            if (sec < 2.42f) {
                float u = (sec - 2.20f) / 0.22f;
                float inv = 1.0f - u;
                float ease = 1.0f - inv * inv * inv * inv;
                playerYOff = Mth.lerp(ease, 0.035f, -0.56f);
            } else {
                float u = (sec - 2.42f) / 0.28f;
                playerYOff = -0.56f + Mth.sin(sec * 75.0f) * 0.025f * (1.0f - u * 0.4f);
            }
        } else if (sec >= 2.70f) {
            float u = Mth.clamp((sec - 2.70f) / 2.10f, 0.0f, 1.0f);
            float ease = u * u * (0.35f + 0.65f * u);
            playerYOff = Mth.lerp(ease, -0.56f, -2.28f);
        }

        float baseAngleRad = (float) Math.toRadians(b.baseYawDeg);

        if (sealScale > 0.01f && sealAlpha > 0.01f) {
            poseStack.pushPose();
            poseStack.translate(dx, dy + 0.03, dz);
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) ->
                    renderTribalSealDark(vc, pose.pose(), sealScale, sealAlpha, pitOpen));
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) ->
                    renderTribalSealGlow(vc, pose.pose(), sec, sealScale, sealAlpha, pitOpen, baseAngleRad));
            poseStack.popPose();
        }

        if (playerYOff > -2.12f && sec < 4.82f && banishedWide != null && banishedSlim != null) {
            renderClippedBanishedPlayer(mc, poseStack, collector, b, dx, dy, dz, sec, playerYOff);
        }

        if (sec >= 0.80f && sec < 5.20f) {
            poseStack.pushPose();
            poseStack.translate(dx, dy, dz);
            renderInfernalChainsAndRings(poseStack, collector, sec, baseAngleRad, playerYOff, pitOpen);
            poseStack.popPose();
        }

        if (pitOpen > 0.02f && sealScale > 0.01f && sealAlpha > 0.01f && sec >= 2.15f && sec < 4.95f) {
            poseStack.pushPose();
            poseStack.translate(dx, dy + 0.03, dz);
            renderAbyssVerticalEffects(poseStack, collector, sec, sealScale, sealAlpha, pitOpen);
            poseStack.popPose();
        }
    }

    private static void renderTribalSealDark(
            VertexConsumer vc,
            Matrix4f mat,
            float sealScale,
            float sealAlpha,
            float pitOpen
    ) {
        int segs = 40;
        float discR = 2.66f * sealScale;
        float discAlpha = 0.68f * sealAlpha;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            emitQuad3DGradient(vc, mat,
                    0.0f, -0.004f, 0.0f, 0.055f, 0.008f, 0.02f, discAlpha,
                    c0 * discR, -0.004f, s0 * discR, 0.055f, 0.008f, 0.02f, 0.0f,
                    c1 * discR, -0.004f, s1 * discR, 0.055f, 0.008f, 0.02f, 0.0f,
                    0.0f, -0.004f, 0.0f, 0.055f, 0.008f, 0.02f, discAlpha);
        }

        if (pitOpen > 0.01f) {
            float pitR = 1.28f * pitOpen * sealScale;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                emitQuad3DGradient(vc, mat,
                        0.0f, 0.004f, 0.0f, 0.012f, 0.002f, 0.010f, 0.99f * sealAlpha,
                        c0 * pitR, 0.004f, s0 * pitR, 0.028f, 0.004f, 0.018f, 0.96f * sealAlpha,
                        c1 * pitR, 0.004f, s1 * pitR, 0.028f, 0.004f, 0.018f, 0.96f * sealAlpha,
                        0.0f, 0.004f, 0.0f, 0.012f, 0.002f, 0.010f, 0.99f * sealAlpha);
            }
        }
    }

    private static void renderAbyssVerticalEffects(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            float sec,
            float sealScale,
            float sealAlpha,
            float pitOpen
    ) {
        float pitR = 1.24f * pitOpen * sealScale;

        if (sec >= 2.20f) {
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                float colEnv = Mth.clamp((sec - 2.20f) / 0.40f, 0.0f, 1.0f) * Mth.clamp((4.95f - sec) / 0.50f, 0.0f, 1.0f);
                int ribbons = 5;
                for (int r = 0; r < ribbons; r++) {
                    float a = (float) (r * Math.PI * 2.0 / ribbons) + sec * 0.85f;
                    float radB = pitR * (0.84f + (r % 2) * 0.14f);
                    float radT = radB * 0.72f;
                    float h = (0.58f + 0.16f * Mth.sin(sec * 7.5f + r)) * colEnv;
                    float w = 0.14f;
                    float nx = -Mth.sin(a) * w;
                    float nz = Mth.cos(a) * w;
                    float bx = Mth.cos(a) * radB;
                    float bz = Mth.sin(a) * radB;
                    float tx = Mth.cos(a + 0.35f) * radT;
                    float tz = Mth.sin(a + 0.35f) * radT;
                    emitQuad3DGradient(vc, mat,
                            bx - nx, 0.02f, bz - nz, 0.04f, 0.005f, 0.02f, 0.34f * colEnv,
                            bx + nx, 0.02f, bz + nz, 0.04f, 0.005f, 0.02f, 0.34f * colEnv,
                            tx + nx * 0.55f, h, tz + nz * 0.55f, 0.08f, 0.01f, 0.04f, 0.0f,
                            tx - nx * 0.55f, h, tz - nz * 0.55f, 0.08f, 0.01f, 0.04f, 0.0f);
                }
            });
        }

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float auraEnv = Mth.clamp((sec - 2.15f) / 0.40f, 0.0f, 1.0f) * Mth.clamp((4.95f - sec) / 0.35f, 0.0f, 1.0f);
            int cylSegs = 12;
            float rBot = pitR * 0.88f;
            float rTop = pitR * 0.52f;
            float colH = 2.65f * pitOpen;
            for (int i = 0; i < cylSegs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / cylSegs) + sec * 0.35f;
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / cylSegs) + sec * 0.35f;
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                emitQuad3DGradient(vc, mat,
                        c0 * rBot, 0.02f, s0 * rBot, 0.58f, 0.02f, 0.14f, 0.24f * auraEnv,
                        c1 * rBot, 0.02f, s1 * rBot, 0.58f, 0.02f, 0.14f, 0.24f * auraEnv,
                        c1 * rTop, colH, s1 * rTop, 0.38f, 0.02f, 0.22f, 0.0f,
                        c0 * rTop, colH, s0 * rTop, 0.38f, 0.02f, 0.22f, 0.0f);
            }

            if (sec >= 2.20f) {
                int sparks = 12;
                for (int s = 0; s < sparks; s++) {
                    float cycle = (sec * (1.25f + (s % 4) * 0.20f) + s * 0.37f) % 1.0f;
                    float ang = s * 2.39996f + sec * 0.8f;
                    float rad = (0.35f + (s % 4) * 0.20f) * pitR * (1.0f - cycle * 0.35f);
                    float sx = Mth.cos(ang) * rad;
                    float sz = Mth.sin(ang) * rad;
                    float sy = 0.04f + cycle * 1.55f;
                    float sh = 0.14f + 0.08f * (1.0f - cycle);
                    float sa = Mth.sin(cycle * Mth.PI) * 0.85f * sealAlpha;
                    float cr = (s % 3 == 0) ? 1.0f : 1.0f;
                    float cg = (s % 3 == 0) ? 0.72f : 0.231f;
                    float cb = (s % 3 == 0) ? 0.55f : 0.122f;
                    emitQuad3DGradient(vc, mat,
                            sx - 0.018f, sy, sz, cr, cg, cb, sa,
                            sx + 0.018f, sy, sz, cr, cg, cb, sa,
                            sx + 0.010f, sy + sh, sz, cr, cg, cb, 0.0f,
                            sx - 0.010f, sy + sh, sz, cr, cg, cb, 0.0f);
                }
            }
        });
    }

    private static void renderTribalSealGlow(
            VertexConsumer vc,
            Matrix4f mat,
            float sec,
            float sealScale,
            float sealAlpha,
            float pitOpen,
            float baseAngleRad
    ) {
        float spinSpeed = sec < 0.80f ? 1.15f : (sec < 2.20f ? 0.52f : 0.72f);
        float rotOuter = baseAngleRad + sec * 0.28f * spinSpeed;
        float rotMid = baseAngleRad - sec * 0.62f * spinSpeed;
        float rotInner = baseAngleRad + sec * 0.44f;

        float bloodR = 0.80f, bloodG = 0.0f, bloodB = 0.094f;
        float emberR = 1.0f, emberG = 0.231f, emberB = 0.122f;
        float flashR = 1.0f, flashG = 0.82f, flashB = 0.79f;

        float flashPulse = 0.75f + 0.25f * Mth.sin(sec * 9.0f);
        if (sec >= 1.05f && sec < 1.50f) {
            flashPulse = 1.15f;
        }

        int segs = 48;
        float rHaloOut = 3.16f * sealScale;
        float rOuter = 2.62f * sealScale;
        float rOuterIn = 2.24f * sealScale;

        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs) + rotOuter;
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs) + rotOuter;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            emitQuad3DGradient(vc, mat,
                    c0 * rOuter, 0.002f, s0 * rOuter, bloodR, bloodG, bloodB, 0.52f * sealAlpha,
                    c0 * rHaloOut, 0.002f, s0 * rHaloOut, bloodR, bloodG, bloodB, 0.0f,
                    c1 * rHaloOut, 0.002f, s1 * rHaloOut, bloodR, bloodG, bloodB, 0.0f,
                    c1 * rOuter, 0.002f, s1 * rOuter, bloodR, bloodG, bloodB, 0.52f * sealAlpha);

            drawRingBandY(vc, mat, c0, s0, c1, s1, rOuter - 0.10f * sealScale, rOuter, 0.004f,
                    emberR, emberG, emberB, 0.94f * sealAlpha);
            drawRingBandY(vc, mat, c0, s0, c1, s1, rOuter - 0.055f * sealScale, rOuter - 0.02f * sealScale, 0.006f,
                    flashR, flashG, flashB, 0.58f * flashPulse * sealAlpha);
            drawRingBandY(vc, mat, c0, s0, c1, s1, rOuterIn, rOuterIn + 0.08f * sealScale, 0.004f,
                    bloodR, bloodG, bloodB, 0.90f * sealAlpha);
            drawRingBandY(vc, mat, c0, s0, c1, s1, rOuterIn + 0.025f * sealScale, rOuterIn + 0.055f * sealScale, 0.006f,
                    emberR, emberG, emberB, 0.72f * sealAlpha);
        }

        for (int i = 0; i < 6; i++) {
            float a = baseAngleRad + (float) (i * Math.PI / 3.0);
            float ax = Mth.cos(a) * 1.98f * sealScale;
            float az = Mth.sin(a) * 1.98f * sealScale;
            drawTribalDiamond(vc, mat, ax, 0.009f, az, a, 0.24f * sealScale, 0.16f * sealScale,
                    emberR, emberG, emberB, 0.95f * sealAlpha);
            drawTribalDiamond(vc, mat, ax, 0.011f, az, a, 0.12f * sealScale, 0.08f * sealScale,
                    flashR, flashG, flashB, 0.95f * sealAlpha);
        }

        int midArcs = 8;
        float midInR = 1.48f * sealScale;
        float midOutR = 2.12f * sealScale;
        for (int i = 0; i < midArcs; i++) {
            float segStart = (float) (i * Math.PI * 2.0 / midArcs) + rotMid + 0.09f;
            float segEnd = (float) ((i + 1) * Math.PI * 2.0 / midArcs) + rotMid - 0.09f;
            int arcSteps = 5;
            for (int k = 0; k < arcSteps; k++) {
                float a0 = Mth.lerp((float) k / arcSteps, segStart, segEnd);
                float a1 = Mth.lerp((float) (k + 1) / arcSteps, segStart, segEnd);
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                drawRingBandY(vc, mat, c0, s0, c1, s1, midOutR - 0.065f * sealScale, midOutR, 0.005f,
                        emberR, emberG, emberB, 0.90f * sealAlpha);
                drawRingBandY(vc, mat, c0, s0, c1, s1, midInR, midInR + 0.065f * sealScale, 0.005f,
                        bloodR, bloodG, bloodB, 0.90f * sealAlpha);
            }

            float joinA = (float) (i * Math.PI * 2.0 / midArcs) + rotMid;
            float jx = Mth.cos(joinA) * 1.80f * sealScale;
            float jz = Mth.sin(joinA) * 1.80f * sealScale;
            drawTribalDiamond(vc, mat, jx, 0.007f, jz, joinA, 0.22f * sealScale, 0.13f * sealScale,
                    emberR, emberG, emberB, 0.92f * sealAlpha);
            drawTribalDiamond(vc, mat, jx, 0.009f, jz, joinA, 0.10f * sealScale, 0.055f * sealScale,
                    flashR, flashG, flashB, 0.88f * sealAlpha);
        }

        int glyphCount = 16;
        for (int g = 0; g < glyphCount; g++) {
            float ga = (float) ((g + 0.5) * Math.PI * 2.0 / glyphCount) + rotMid;
            drawTribalGlyph(vc, mat, ga, 1.80f * sealScale, 0.22f * sealScale, g % 4,
                    emberR, emberG, emberB, flashR, flashG, flashB, sealAlpha);
        }

        float starMaxR = 1.44f * sealScale;
        float starMinR = Math.max(0.08f, 1.24f * pitOpen) * sealScale;
        float starBrightness = sec < 2.35f ? 1.0f : Mth.lerp(pitOpen, 1.0f, 0.58f);
        if (starMaxR > starMinR + 0.05f) {
            for (int sq = 0; sq < 2; sq++) {
                float sqOff = sq * (float) (Math.PI * 0.25) + rotInner;
                for (int e = 0; e < 4; e++) {
                    float a0 = sqOff + (float) (e * Math.PI * 0.5);
                    float a1 = sqOff + (float) ((e + 1) * Math.PI * 0.5);
                    float x0 = Mth.cos(a0) * starMaxR, z0 = Mth.sin(a0) * starMaxR;
                    float x1 = Mth.cos(a1) * starMaxR, z1 = Mth.sin(a1) * starMaxR;
                    drawClippedGroundBeam(vc, mat, x0, z0, x1, z1, starMinR, 0.055f * sealScale, 0.006f,
                            emberR, emberG, emberB, 0.92f * starBrightness * sealAlpha);
                    drawClippedGroundBeam(vc, mat, x0, z0, x1, z1, starMinR, 0.022f * sealScale, 0.008f,
                            flashR, flashG, flashB, 0.78f * starBrightness * sealAlpha);
                }
            }

            for (int r = 0; r < 8; r++) {
                float a = rotInner + (float) (r * Math.PI * 0.25);
                float c = Mth.cos(a), s = Mth.sin(a);
                float r0 = Math.max(starMinR, 0.22f * sealScale);
                float r1 = starMaxR;
                if (r1 > r0 + 0.04f) {
                    drawGroundSegment(vc, mat, c * r0, s * r0, c * r1, s * r1, 0.048f * sealScale, 0.007f,
                            bloodR, bloodG, bloodB, 0.90f * sealAlpha);
                    drawGroundSegment(vc, mat, c * r0, s * r0, c * r1, s * r1, 0.018f * sealScale, 0.009f,
                            flashR, flashG, flashB, 0.85f * starBrightness * sealAlpha);
                }
            }
        }

        if (pitOpen <= 0.65f) {
            float coreGlow = (1.0f - pitOpen / 0.65f) * sealAlpha;
            float coreR = 0.58f * sealScale;
            for (int i = 0; i < 24; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / 24);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / 24);
                emitQuad3DGradient(vc, mat,
                        0.0f, 0.008f, 0.0f, flashR, flashG, flashB, 0.72f * coreGlow,
                        Mth.cos(a0) * coreR, 0.008f, Mth.sin(a0) * coreR, emberR, emberG, emberB, 0.0f,
                        Mth.cos(a1) * coreR, 0.008f, Mth.sin(a1) * coreR, emberR, emberG, emberB, 0.0f,
                        0.0f, 0.008f, 0.0f, flashR, flashG, flashB, 0.72f * coreGlow);
            }
        }

        if (sec < 0.55f) {
            float u = sec / 0.55f;
            float waveR = Mth.lerp(1.0f - (1.0f - u) * (1.0f - u), 0.25f, 3.35f);
            float waveA = (1.0f - u) * (1.0f - u) * 0.85f;
            for (int i = 0; i < 36; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / 36);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / 36);
                drawRingBandY(vc, mat, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1),
                        Math.max(0.08f, waveR - 0.22f), waveR, 0.014f, emberR, emberG, emberB, waveA);
            }
        }

        if (pitOpen > 0.02f) {
            float pitR = 1.24f * pitOpen * sealScale;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                drawRingBandY(vc, mat, c0, s0, c1, s1, pitR * 0.94f, pitR * 1.08f, 0.009f,
                        emberR, emberG, emberB, 0.95f * sealAlpha);
                drawRingBandY(vc, mat, c0, s0, c1, s1, pitR * 0.98f, pitR * 1.03f, 0.011f,
                        flashR, flashG, flashB, 0.85f * sealAlpha);
            }

            int spirals = 6;
            int steps = 16;
            for (int sp = 0; sp < spirals; sp++) {
                float baseSp = (float) (sp * Math.PI * 2.0 / spirals) - sec * 3.4f;
                boolean purple = (sp % 2 == 1);
                float sr = purple ? 0.68f : 1.0f;
                float sg = purple ? 0.10f : 0.14f;
                float sb = purple ? 0.92f : 0.24f;
                for (int k = 0; k < steps; k++) {
                    float f0 = (float) k / steps;
                    float f1 = (float) (k + 1) / steps;
                    float r0 = Mth.lerp(f0, pitR * 0.95f, 0.05f);
                    float r1 = Mth.lerp(f1, pitR * 0.95f, 0.05f);
                    float ang0 = baseSp + f0 * 3.1f;
                    float ang1 = baseSp + f1 * 3.1f;
                    float w = 0.065f * (1.0f - f0 * 0.65f) * pitOpen;
                    float aSeg = (1.0f - f0 * 0.55f) * 0.88f * sealAlpha;
                    drawGroundSegment(vc, mat,
                            Mth.cos(ang0) * r0, Mth.sin(ang0) * r0,
                            Mth.cos(ang1) * r1, Mth.sin(ang1) * r1,
                            w, 0.008f, sr, sg, sb, aSeg);
                }
            }

            if (sec >= 2.20f) {
                for (int ring = 0; ring < 3; ring++) {
                    float cycle = (sec * 1.15f + ring * 0.333f) % 1.0f;
                    float rOut = Mth.lerp(cycle, pitR * 0.98f, 0.12f);
                    float rIn = Math.max(0.04f, rOut - 0.065f * pitOpen);
                    float ra = Mth.sin(cycle * Mth.PI) * 0.78f * sealAlpha;
                    boolean purpleRing = (ring == 1);
                    float rr = purpleRing ? 0.72f : emberR;
                    float rg = purpleRing ? 0.12f : emberG;
                    float rb = purpleRing ? 0.94f : emberB;
                    for (int i = 0; i < 32; i++) {
                        float a0 = (float) (i * Math.PI * 2.0 / 32);
                        float a1 = (float) ((i + 1) * Math.PI * 2.0 / 32);
                        drawRingBandY(vc, mat, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1),
                                rIn, rOut, 0.010f, rr, rg, rb, ra);
                    }
                }
            }
        }

        if (sec >= 4.80f) {
            float implosionU = Mth.clamp((sec - 4.80f) / 0.65f, 0.0f, 1.0f);
            float contractR = Mth.lerp(implosionU * implosionU, 2.95f, 0.08f);
            float contractA = Mth.sin(implosionU * Mth.PI) * 0.95f;
            for (int i = 0; i < 36; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / 36);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / 36);
                drawRingBandY(vc, mat, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1),
                        Math.max(0.02f, contractR - 0.26f), contractR, 0.015f, flashR, flashG, flashB, contractA);
            }
            if (sec >= 5.05f) {
                float burstU = Mth.clamp((sec - 5.05f) / 0.52f, 0.0f, 1.0f);
                float burstA = (1.0f - burstU) * (1.0f - burstU);
                float coreBurstR = Mth.lerp(burstU, 0.35f, 1.85f);
                for (int i = 0; i < 24; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / 24);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / 24);
                    emitQuad3DGradient(vc, mat,
                            0.0f, 0.018f, 0.0f, flashR, flashG, flashB, 0.95f * burstA,
                            Mth.cos(a0) * coreBurstR, 0.018f, Mth.sin(a0) * coreBurstR, emberR, emberG, emberB, 0.0f,
                            Mth.cos(a1) * coreBurstR, 0.018f, Mth.sin(a1) * coreBurstR, emberR, emberG, emberB, 0.0f,
                            0.0f, 0.018f, 0.0f, flashR, flashG, flashB, 0.95f * burstA);
                }
            }
        }
    }

    private static void renderInfernalChainsAndRings(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            float sec,
            float baseAngleRad,
            float playerYOff,
            float pitOpen
    ) {
        float impactHot = sec >= 2.20f
                ? Mth.clamp((sec - 2.20f) / 0.50f, 0.0f, 1.0f)
                : 0.12f;
        float retractT = sec >= 4.80f ? Mth.clamp((sec - 4.80f) / 0.38f, 0.0f, 1.0f) : 0.0f;
        float vibAmp = sec >= 2.20f ? (0.016f + 0.024f * Mth.clamp((sec - 2.20f) / 2.2f, 0.0f, 1.0f)) : 0.0f;
        float globalAlpha = 1.0f - retractT * retractT;

        if (globalAlpha <= 0.01f) {
            return;
        }

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            renderChainGeometryPass(vc, mat, sec, baseAngleRad, playerYOff, pitOpen, retractT, vibAmp, globalAlpha, impactHot, false);
        });

        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            renderChainGeometryPass(vc, mat, sec, baseAngleRad, playerYOff, pitOpen, retractT, vibAmp, globalAlpha, impactHot, true);

            if (sec >= 1.12f && sec < 1.56f) {
                float u = (sec - 1.12f) / 0.44f;
                float burstA = (1.0f - u) * (1.0f - u);
                for (int s = 0; s < 12; s++) {
                    float sa = (float) (s * Math.PI * 2.0 / 12) + 0.3f;
                    float dist = 0.28f + u * (0.85f + (s % 3) * 0.22f);
                    float sy = 0.90f + ((s % 4) - 1.5f) * 0.18f + u * 0.20f;
                    float sx = Mth.cos(sa) * dist;
                    float sz = Mth.sin(sa) * dist;
                    float dx = Mth.cos(sa) * 0.12f;
                    float dz = Mth.sin(sa) * 0.12f;
                    emitQuad3DGradient(vc, mat,
                            sx, sy - 0.03f, sz, 1.0f, 0.25f, 0.14f, burstA,
                            sx + dx, sy + 0.015f, sz + dz, 1.0f, 0.78f, 0.52f, burstA,
                            sx + dx, sy + 0.045f, sz + dz, 1.0f, 0.78f, 0.52f, burstA,
                            sx, sy + 0.012f, sz, 1.0f, 0.25f, 0.14f, burstA);
                }
            }
        });
    }

    private static void renderChainGeometryPass(
            VertexConsumer vc,
            Matrix4f mat,
            float sec,
            float baseAngleRad,
            float playerYOff,
            float pitOpen,
            float retractT,
            float vibAmp,
            float globalAlpha,
            float impactHot,
            boolean emberPass
    ) {
        if (sec >= 0.80f && sec < 4.82f) {
            float wrapFormT = Mth.clamp((sec - 0.80f) / 0.95f, 0.0f, 1.0f);
            float tightenT = Mth.clamp((sec - 1.30f) / 0.35f, 0.0f, 1.0f);
            float coilRadius = Mth.lerp(tightenT, 0.49f, 0.36f);
            drawSpiralBodyChains3D(vc, mat, playerYOff, coilRadius, wrapFormT, sec, pitOpen, globalAlpha, emberPass, impactHot);
        }

        if (sec >= 0.95f) {
            float tautT = sec >= 2.20f ? Mth.clamp((sec - 2.20f) / 0.14f, 0.0f, 1.0f) : 0.0f;
            for (int c = 0; c < 6; c++) {
                float shootT = Mth.clamp((sec - (0.95f + c * 0.03f)) / 0.20f, 0.0f, 1.0f);
                if (shootT <= 0.01f) {
                    continue;
                }
                float shootEase = 1.0f - (1.0f - shootT) * (1.0f - shootT);
                float a = baseAngleRad + (float) (c * Math.PI / 3.0);
                float ax = Mth.cos(a) * 1.98f;
                float az = Mth.sin(a) * 1.98f;
                float ay = 0.05f;

                float attachRelY = (c % 3 == 0) ? 1.26f : ((c % 3 == 1) ? 0.98f : 0.76f);
                float targetY = Math.max(-0.36f, attachRelY + playerYOff);
                float tx = Mth.cos(a + 0.06f) * 0.35f;
                float tz = Mth.sin(a + 0.06f) * 0.35f;

                float startX = Mth.lerp(retractT, ax, 0.0f);
                float startY = Mth.lerp(retractT, ay, -0.25f);
                float startZ = Mth.lerp(retractT, az, 0.0f);

                float endX = Mth.lerp(shootEase, ax, Mth.lerp(retractT, tx, 0.0f));
                float endY = Mth.lerp(shootEase, ay, Mth.lerp(retractT, targetY, -0.35f));
                float endZ = Mth.lerp(shootEase, az, Mth.lerp(retractT, tz, 0.0f));
                float ctrlX = Mth.cos(a) * Mth.lerp(retractT, 1.14f, 0.65f);
                float ctrlZ = Mth.sin(a) * Mth.lerp(retractT, 1.14f, 0.65f);
                float sag = Mth.lerp(tautT, -0.30f * shootEase, 0.0f);
                float ctrlY = endY < 0.35f
                        ? Math.max(0.14f, (startY + endY) * 0.5f + 0.16f)
                        : Math.max(0.08f, (startY + endY) * 0.5f + sag);

                if (!emberPass) {
                    drawIronStake(vc, mat, ax, az, a, globalAlpha);
                }
                drawChain3D(vc, mat, startX, startY, startZ, ctrlX, ctrlY, ctrlZ, endX, endY, endZ,
                        sec, vibAmp, pitOpen, globalAlpha, emberPass, impactHot);
            }
        }
    }

    private static void drawSpiralBodyChains3D(
            VertexConsumer vc,
            Matrix4f mat,
            float playerYOff,
            float baseRadius,
            float wrapFormT,
            float sec,
            float pitOpen,
            float alpha,
            boolean emberPass,
            float hotLevel
    ) {
        int totalLinks = 46;
        int visibleLinks = Math.max(1, Math.round(totalLinks * wrapFormT));
        float turns = 3.5f;
        float yStart = 0.18f;
        float yEnd = 1.44f;

        for (int k = 0; k < visibleLinks; k++) {
            float f = (k + 0.5f) / totalLinks;
            float ang = f * turns * Mth.TWO_PI + 0.45f;
            float ca = Mth.cos(ang), sa = Mth.sin(ang);

            float radiusScale = f < 0.25f ? 0.88f : (f > 0.72f ? 1.06f : 1.0f);
            float r = baseRadius * radiusScale;
            float cx = ca * r;
            float cz = sa * r;
            float cy = Mth.lerp(f, yStart, yEnd) + playerYOff;

            float minAllowedY = (cx * cx + cz * cz) < (1.16f * pitOpen) * (1.16f * pitOpen) ? -0.25f : 0.032f;
            if (cy < minAllowedY || cy < 0.032f) {
                continue;
            }

            float dAng = turns * Mth.TWO_PI;
            float dy = yEnd - yStart;
            float tx = -sa * r * dAng;
            float ty = dy;
            float tz = ca * r * dAng;
            float tLen = Math.max(0.001f, Mth.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tLen; ty /= tLen; tz /= tLen;

            float ux = ca;
            float uy = 0.0f;
            float uz = sa;

            float vx = ty * uz - tz * uy;
            float vy = tz * ux - tx * uz;
            float vz = tx * uy - ty * ux;
            float vLen = Math.max(0.001f, Mth.sqrt(vx * vx + vy * vy + vz * vz));
            vx /= vLen; vy /= vLen; vz /= vLen;

            boolean alt = (k % 2 == 0);
            float ax = alt ? ux : vx, ay = alt ? uy : vy, az = alt ? uz : vz;
            float bx = alt ? vx : -ux, by = alt ? vy : -uy, bz = alt ? vz : -uz;
            float vib = sec >= 2.20f ? Mth.sin(sec * 70.0f + k) * 0.009f : 0.0f;
            drawChainLink3D(vc, mat, cx + ux * vib, cy, cz + uz * vib, tx, ty, tz, ax, ay, az, bx, by, bz,
                    0.108f, 0.064f, 0.025f, emberPass, hotLevel, alpha);
        }
    }

    private static void drawIronStake(VertexConsumer vc, Matrix4f mat, float cx, float cz, float ang, float alpha) {
        float c = Mth.cos(ang), s = Mth.sin(ang);
        float rx = -s * 0.06f, rz = c * 0.06f;
        float fx = c * 0.06f, fz = s * 0.06f;
        drawPrismBox(vc, mat,
                cx - rx - fx, 0.02f, cz - rz - fz,
                cx + rx + fx, 0.15f, cz + rz + fz,
                0.094f, 0.071f, 0.086f, alpha);
    }

    private static void drawChain3D(
            VertexConsumer vc,
            Matrix4f mat,
            float x0, float y0, float z0,
            float cx0, float cy0, float cz0,
            float x1, float y1, float z1,
            float sec,
            float vibAmp,
            float pitOpen,
            float alpha,
            boolean emberPass,
            float hotLevel
    ) {
        float chordLen = Mth.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
        if (chordLen < 0.08f) {
            return;
        }
        float approxLen = Mth.sqrt((cx0 - x0) * (cx0 - x0) + (cy0 - y0) * (cy0 - y0) + (cz0 - z0) * (cz0 - z0))
                + Mth.sqrt((x1 - cx0) * (x1 - cx0) + (y1 - cy0) * (y1 - cy0) + (z1 - cz0) * (z1 - cz0));
        float step = 0.195f;
        int count = Math.max(1, (int) (Math.max(chordLen, approxLen * 0.92f) / step));
        for (int k = 0; k < count; k++) {
            float f = (k + 0.5f) / count;
            float inv = 1.0f - f;
            float px = inv * inv * x0 + 2.0f * inv * f * cx0 + f * f * x1;
            float py = inv * inv * y0 + 2.0f * inv * f * cy0 + f * f * y1;
            float pz = inv * inv * z0 + 2.0f * inv * f * cz0 + f * f * z1;

            float dtx = 2.0f * inv * (cx0 - x0) + 2.0f * f * (x1 - cx0);
            float dty = 2.0f * inv * (cy0 - y0) + 2.0f * f * (y1 - cy0);
            float dtz = 2.0f * inv * (cz0 - z0) + 2.0f * f * (z1 - cz0);
            float tLen = Math.max(0.001f, Mth.sqrt(dtx * dtx + dty * dty + dtz * dtz));
            float tx = dtx / tLen, ty = dty / tLen, tz = dtz / tLen;

            float refX = Math.abs(ty) < 0.9f ? 0.0f : 1.0f;
            float refY = Math.abs(ty) < 0.9f ? 1.0f : 0.0f;
            float refZ = 0.0f;

            float ux = ty * refZ - tz * refY;
            float uy = tz * refX - tx * refZ;
            float uz = tx * refY - ty * refX;
            float uLen = Math.max(0.001f, Mth.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= uLen; uy /= uLen; uz /= uLen;

            float vx = ty * uz - tz * uy;
            float vy = tz * ux - tx * uz;
            float vz = tx * uy - ty * ux;

            if (vibAmp > 0.0f) {
                float vib = Mth.sin(sec * 78.0f + k * 1.4f) * vibAmp * Mth.sin(f * Mth.PI);
                px += ux * vib;
                py += uy * vib;
                pz += uz * vib;
            }

            float minAllowedY = (px * px + pz * pz) < (1.16f * pitOpen) * (1.16f * pitOpen) ? -0.35f : 0.036f;
            if (py < minAllowedY) {
                if (minAllowedY > 0.0f) {
                    py = minAllowedY;
                } else {
                    continue;
                }
            }

            boolean alt = (k % 2 == 0);
            float ax = alt ? ux : vx, ay = alt ? uy : vy, az = alt ? uz : vz;
            float bx = alt ? vx : -ux, by = alt ? vy : -uy, bz = alt ? vz : -uz;
            drawChainLink3D(vc, mat, px, py, pz, tx, ty, tz, ax, ay, az, bx, by, bz,
                    0.140f, 0.085f, 0.032f, emberPass, hotLevel, alpha);
        }
    }

    private static void drawCoiledChainRing3D(
            VertexConsumer vc,
            Matrix4f mat,
            float centerY,
            float radius,
            float tiltAngle,
            float sec,
            float pitOpen,
            float alpha,
            boolean emberPass,
            float hotLevel
    ) {
        int links = 14;
        float cosTilt = Mth.cos(tiltAngle);
        float sinTilt = Mth.sin(tiltAngle);
        for (int k = 0; k < links; k++) {
            float a = (float) (k * Math.PI * 2.0 / links) + 0.15f;
            float ca = Mth.cos(a), sa = Mth.sin(a);
            float lx = ca * radius;
            float lz = sa * radius;
            float cy = centerY + lx * sinTilt;
            float cx = lx * cosTilt;
            float cz = lz;

            float minAllowedY = (cx * cx + cz * cz) < (1.16f * pitOpen) * (1.16f * pitOpen) ? -0.25f : 0.032f;
            if (cy < minAllowedY) {
                continue;
            }

            float tx = -sa * cosTilt;
            float ty = -sa * sinTilt;
            float tz = ca;
            float tLen = Math.max(0.001f, Mth.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tLen; ty /= tLen; tz /= tLen;

            float ux = ca * cosTilt;
            float uy = ca * sinTilt;
            float uz = sa;
            float uLen = Math.max(0.001f, Mth.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= uLen; uy /= uLen; uz /= uLen;

            float vx = ty * uz - tz * uy;
            float vy = tz * ux - tx * uz;
            float vz = tx * uy - ty * ux;

            boolean alt = (k % 2 == 0);
            float ax = alt ? ux : vx, ay = alt ? uy : vy, az = alt ? uz : vz;
            float bx = alt ? vx : -ux, by = alt ? vy : -uy, bz = alt ? vz : -uz;
            float vib = sec >= 2.50f ? Mth.sin(sec * 68.0f + k) * 0.008f : 0.0f;
            drawChainLink3D(vc, mat, cx + ux * vib, cy, cz + uz * vib, tx, ty, tz, ax, ay, az, bx, by, bz,
                    0.092f, 0.055f, 0.022f, emberPass, hotLevel, alpha);
        }
    }

    private static void drawChainLink3D(
            VertexConsumer vc,
            Matrix4f mat,
            float cx, float cy, float cz,
            float tx, float ty, float tz,
            float ax, float ay, float az,
            float bx, float by, float bz,
            float halfLen,
            float halfWid,
            float barThick,
            boolean emberPass,
            float hotLevel,
            float alpha
    ) {
        float innerLen = Math.max(0.02f, halfLen - barThick);
        float innerWid = Math.max(0.015f, halfWid - barThick);
        float r, g, b, a;
        if (emberPass) {
            r = 1.0f;
            g = Mth.lerp(hotLevel, 0.271f, 0.44f);
            b = Mth.lerp(hotLevel, 0.125f, 0.20f);
            a = Mth.lerp(hotLevel, 0.28f, 0.92f) * alpha;
            float eb = barThick * 0.56f;
            drawOrientedBar(vc, mat, cx + ax * innerWid, cy + ay * innerWid, cz + az * innerWid,
                    tx, ty, tz, ax, ay, az, bx, by, bz, innerLen, eb, eb, r, g, b, a);
            drawOrientedBar(vc, mat, cx - ax * innerWid, cy - ay * innerWid, cz - az * innerWid,
                    tx, ty, tz, ax, ay, az, bx, by, bz, innerLen, eb, eb, r, g, b, a);
            drawOrientedBar(vc, mat, cx + tx * innerLen, cy + ty * innerLen, cz + tz * innerLen,
                    ax, ay, az, tx, ty, tz, bx, by, bz, halfWid, eb, eb, r, g, b, a);
            drawOrientedBar(vc, mat, cx - tx * innerLen, cy - ty * innerLen, cz - tz * innerLen,
                    ax, ay, az, tx, ty, tz, bx, by, bz, halfWid, eb, eb, r, g, b, a);
        } else {
            r = 0.290f;
            g = 0.267f;
            b = 0.322f;
            a = 0.98f * alpha;
            drawOrientedBar(vc, mat, cx + ax * innerWid, cy + ay * innerWid, cz + az * innerWid,
                    tx, ty, tz, ax, ay, az, bx, by, bz, innerLen, barThick, barThick, r, g, b, a);
            drawOrientedBar(vc, mat, cx - ax * innerWid, cy - ay * innerWid, cz - az * innerWid,
                    tx, ty, tz, ax, ay, az, bx, by, bz, innerLen, barThick, barThick, r, g, b, a);
            drawOrientedBar(vc, mat, cx + tx * innerLen, cy + ty * innerLen, cz + tz * innerLen,
                    ax, ay, az, tx, ty, tz, bx, by, bz, halfWid, barThick, barThick, r * 1.15f, g * 1.15f, b * 1.15f, a);
            drawOrientedBar(vc, mat, cx - tx * innerLen, cy - ty * innerLen, cz - tz * innerLen,
                    ax, ay, az, tx, ty, tz, bx, by, bz, halfWid, barThick, barThick, r * 1.15f, g * 1.15f, b * 1.15f, a);
        }
    }

    private static void drawOrientedBar(
            VertexConsumer vc,
            Matrix4f mat,
            float cx, float cy, float cz,
            float dx, float dy, float dz,
            float ux, float uy, float uz,
            float vx, float vy, float vz,
            float hl, float hu, float hv,
            float r, float g, float b, float a
    ) {
        float lx = dx * hl, ly = dy * hl, lz = dz * hl;
        float px = ux * hu, py = uy * hu, pz = uz * hu;
        float qx = vx * hv, qy = vy * hv, qz = vz * hv;

        float x000 = cx - lx - px - qx, y000 = cy - ly - py - qy, z000 = cz - lz - pz - qz;
        float x100 = cx + lx - px - qx, y100 = cy + ly - py - qy, z100 = cz + lz - pz - qz;
        float x110 = cx + lx + px - qx, y110 = cy + ly + py - qy, z110 = cz + lz + pz - qz;
        float x010 = cx - lx + px - qx, y010 = cy - ly + py - qy, z010 = cz - lz + pz - qz;
        float x001 = cx - lx - px + qx, y001 = cy - ly - py + qy, z001 = cz - lz - pz + qz;
        float x101 = cx + lx - px + qx, y101 = cy + ly - py + qy, z101 = cz + lz - pz + qz;
        float x111 = cx + lx + px + qx, y111 = cy + ly + py + qy, z111 = cz + lz + pz + qz;
        float x011 = cx - lx + px + qx, y011 = cy - ly + py + qy, z011 = cz - lz + pz + qz;

        emitQuad3D(vc, mat, x010, y010, z010, x110, y110, z110, x111, y111, z111, x011, y011, z011, r, g, b, a);
        emitQuad3D(vc, mat, x000, y000, z000, x001, y001, z001, x101, y101, z101, x100, y100, z100, r * 0.72f, g * 0.72f, b * 0.72f, a);
        emitQuad3D(vc, mat, x001, y001, z001, x011, y011, z011, x111, y111, z111, x101, y101, z101, r * 0.88f, g * 0.88f, b * 0.88f, a);
        emitQuad3D(vc, mat, x000, y000, z000, x100, y100, z100, x110, y110, z110, x010, y010, z010, r * 0.88f, g * 0.88f, b * 0.88f, a);
        emitQuad3D(vc, mat, x000, y000, z000, x010, y010, z010, x011, y011, z011, x001, y001, z001, r * 0.80f, g * 0.80f, b * 0.80f, a);
        emitQuad3D(vc, mat, x100, y100, z100, x101, y101, z101, x111, y111, z111, x110, y110, z110, r * 0.80f, g * 0.80f, b * 0.80f, a);
    }

    private static void drawPrismBox(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        emitQuad3D(vc, mat, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, r, g, b, a);
        emitQuad3D(vc, mat, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, r * 0.85f, g * 0.85f, b * 0.85f, a);
        emitQuad3D(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r * 0.85f, g * 0.85f, b * 0.85f, a);
        emitQuad3D(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r * 0.78f, g * 0.78f, b * 0.78f, a);
        emitQuad3D(vc, mat, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, r * 0.78f, g * 0.78f, b * 0.78f, a);
    }

    private static void renderClippedBanishedPlayer(
            Minecraft mc,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            OguhExtraClientManager.ActiveBanishment b,
            double dx, double dy, double dz,
            float sec,
            float playerYOff
    ) {
        PlayerInfo info = mc.getConnection() != null ? mc.getConnection().getPlayerInfo(b.playerUuid) : null;
        PlayerSkin skin = info != null ? info.getSkin() : DefaultPlayerSkin.get(b.playerUuid);
        Identifier skinTex = skin.body().texturePath();
        boolean isSlim = skin.model() == PlayerModelType.SLIM;

        AvatarRenderState avatarState = new AvatarRenderState();
        avatarState.skin = skin;
        avatarState.showHat = true;
        avatarState.showJacket = true;
        avatarState.showLeftSleeve = true;
        avatarState.showRightSleeve = true;
        avatarState.showLeftPants = true;
        avatarState.showRightPants = true;
        avatarState.ageInTicks = sec;

        int tint = ARGB.color(255, 255, 224, 228);
        BanishedPlayerModel model = isSlim ? banishedSlim : banishedWide;
        float burnRim = sec >= 2.20f ? 1.0f : 0.0f;

        poseStack.pushPose();
        poseStack.translate(dx, dy, dz);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skinTex), (pose, vc) -> {
            PoseStack localStack = new PoseStack();
            localStack.translate(0.0f, playerYOff, 0.0f);
            localStack.rotateDegrees(Axis.YP, -(b.baseYawDeg + 180.0f));
            float s = 0.9375f;
            localStack.scale(-s, -s, s);
            localStack.translate(0.0f, -1.501f, 0.0f);

            model.setupAnim(avatarState);
            PlaneClippingVertexConsumer clipVc = new PlaneClippingVertexConsumer(vc, pose, 0.032f, burnRim);
            model.renderToBuffer(localStack, clipVc, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tint);
            clipVc.finish();
        });
        poseStack.popPose();
    }

    private static final class PlaneClippingVertexConsumer implements VertexConsumer {
        private static final class Vtx {
            float x, y, z;
            float r, g, b, a;
            float u, v;
            int u1, v1;
            int u2, v2;
            float nx, ny, nz;
        }

        private final VertexConsumer delegate;
        private final PoseStack.Pose targetPose;
        private final float clipY;
        private final float burnRim;
        private final Vtx[] quad = {new Vtx(), new Vtx(), new Vtx(), new Vtx()};
        private final Vtx[] polyA = {new Vtx(), new Vtx(), new Vtx(), new Vtx(), new Vtx(), new Vtx()};
        private final Vtx[] polyB = {new Vtx(), new Vtx(), new Vtx(), new Vtx(), new Vtx(), new Vtx()};
        private int count = 0;
        private Vtx active = quad[0];

        PlaneClippingVertexConsumer(VertexConsumer delegate, PoseStack.Pose targetPose, float clipY, float burnRim) {
            this.delegate = delegate;
            this.targetPose = targetPose;
            this.clipY = clipY;
            this.burnRim = burnRim;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (count == 4) {
                flushQuad();
            }
            active = quad[count++];
            active.x = x;
            active.y = y;
            active.z = z;
            active.r = 1.0f;
            active.g = 1.0f;
            active.b = 1.0f;
            active.a = 1.0f;
            active.u = 0.0f;
            active.v = 0.0f;
            active.u1 = 0;
            active.v1 = 10;
            active.u2 = 240;
            active.v2 = 240;
            active.nx = 0.0f;
            active.ny = 1.0f;
            active.nz = 0.0f;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            active.r = r / 255.0f;
            active.g = g / 255.0f;
            active.b = b / 255.0f;
            active.a = a / 255.0f;
            return this;
        }

        @Override
        public VertexConsumer setColor(int argb) {
            active.a = ((argb >>> 24) & 0xFF) / 255.0f;
            active.r = ((argb >>> 16) & 0xFF) / 255.0f;
            active.g = ((argb >>> 8) & 0xFF) / 255.0f;
            active.b = (argb & 0xFF) / 255.0f;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            active.u = u;
            active.v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            active.u1 = u;
            active.v1 = v;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            active.u2 = u;
            active.v2 = v;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float nx, float ny, float nz) {
            active.nx = nx;
            active.ny = ny;
            active.nz = nz;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }

        void finish() {
            if (count == 4) {
                flushQuad();
            }
            count = 0;
        }

        private void flushQuad() {
            count = 0;
            boolean allAbove = true;
            boolean allBelow = true;
            for (int i = 0; i < 4; i++) {
                if (quad[i].y < clipY) {
                    allAbove = false;
                } else {
                    allBelow = false;
                }
            }
            if (allBelow) {
                return;
            }
            if (allAbove) {
                emitFinalQuad(quad[0], quad[1], quad[2], quad[3]);
                return;
            }

            int outCount = 0;
            for (int i = 0; i < 4; i++) {
                Vtx cur = quad[i];
                Vtx prev = quad[(i + 3) & 3];
                boolean curIn = cur.y >= clipY;
                boolean prevIn = prev.y >= clipY;
                if (curIn) {
                    if (!prevIn) {
                        float t = (clipY - prev.y) / (cur.y - prev.y);
                        copyLerp(prev, cur, t, polyA[outCount++]);
                    }
                    copyVtx(cur, polyA[outCount++]);
                } else if (prevIn) {
                    float t = (clipY - prev.y) / (cur.y - prev.y);
                    copyLerp(prev, cur, t, polyA[outCount++]);
                }
            }

            if (outCount == 3) {
                emitFinalQuad(polyA[0], polyA[1], polyA[2], polyA[2]);
            } else if (outCount == 4) {
                emitFinalQuad(polyA[0], polyA[1], polyA[2], polyA[3]);
            } else if (outCount >= 5) {
                emitFinalQuad(polyA[0], polyA[1], polyA[2], polyA[3]);
                emitFinalQuad(polyA[0], polyA[3], polyA[4], polyA[4]);
            }
        }

        private void emitFinalQuad(Vtx v0, Vtx v1, Vtx v2, Vtx v3) {
            emitOne(v0);
            emitOne(v1);
            emitOne(v2);
            emitOne(v3);
        }

        private void emitOne(Vtx v) {
            float cr = v.r;
            float cg = v.g;
            float cb = v.b;
            if (burnRim > 0.01f) {
                float dist = Math.max(0.0f, v.y - clipY);
                if (dist < 0.22f) {
                    float k = (1.0f - dist / 0.22f) * 0.72f * burnRim;
                    cr = Mth.lerp(k, cr, 1.0f);
                    cg = Mth.lerp(k, cg, 0.22f);
                    cb = Mth.lerp(k, cb, 0.12f);
                }
            }
            delegate.addVertex(targetPose, v.x, v.y, v.z)
                    .setColor(cr, cg, cb, v.a)
                    .setUv(v.u, v.v)
                    .setUv1(v.u1, v.v1)
                    .setUv2(v.u2, v.v2)
                    .setNormal(targetPose, v.nx, v.ny, v.nz);
        }

        private static void copyVtx(Vtx src, Vtx dst) {
            dst.x = src.x; dst.y = src.y; dst.z = src.z;
            dst.r = src.r; dst.g = src.g; dst.b = src.b; dst.a = src.a;
            dst.u = src.u; dst.v = src.v;
            dst.u1 = src.u1; dst.v1 = src.v1;
            dst.u2 = src.u2; dst.v2 = src.v2;
            dst.nx = src.nx; dst.ny = src.ny; dst.nz = src.nz;
        }

        private static void copyLerp(Vtx a, Vtx b, float t, Vtx dst) {
            float k = Mth.clamp(t, 0.0f, 1.0f);
            dst.x = Mth.lerp(k, a.x, b.x);
            dst.y = Mth.lerp(k, a.y, b.y);
            dst.z = Mth.lerp(k, a.z, b.z);
            dst.r = Mth.lerp(k, a.r, b.r);
            dst.g = Mth.lerp(k, a.g, b.g);
            dst.b = Mth.lerp(k, a.b, b.b);
            dst.a = Mth.lerp(k, a.a, b.a);
            dst.u = Mth.lerp(k, a.u, b.u);
            dst.v = Mth.lerp(k, a.v, b.v);
            dst.u1 = a.u1;
            dst.v1 = a.v1;
            dst.u2 = a.u2;
            dst.v2 = a.v2;
            Vector3f n = new Vector3f(
                    Mth.lerp(k, a.nx, b.nx),
                    Mth.lerp(k, a.ny, b.ny),
                    Mth.lerp(k, a.nz, b.nz)
            );
            if (n.lengthSquared() > 1.0e-5f) {
                n.normalize();
            } else {
                n.set(0.0f, 1.0f, 0.0f);
            }
            dst.nx = n.x;
            dst.ny = n.y;
            dst.nz = n.z;
        }
    }

    private static void drawRingBandY(
            VertexConsumer vc, Matrix4f mat,
            float c0, float s0, float c1, float s1,
            float rIn, float rOut, float y,
            float r, float g, float b, float a
    ) {
        emitQuad3D(vc, mat,
                c0 * rIn, y, s0 * rIn,
                c0 * rOut, y, s0 * rOut,
                c1 * rOut, y, s1 * rOut,
                c1 * rIn, y, s1 * rIn,
                r, g, b, a);
    }

    private static void drawTribalDiamond(
            VertexConsumer vc, Matrix4f mat,
            float cx, float y, float cz,
            float ang, float len, float wid,
            float r, float g, float b, float a
    ) {
        float c = Mth.cos(ang), s = Mth.sin(ang);
        float rx = -s * wid * 0.5f, rz = c * wid * 0.5f;
        float fx = c * len * 0.5f, fz = s * len * 0.5f;
        emitQuad3D(vc, mat,
                cx - fx, y, cz - fz,
                cx + rx, y, cz + rz,
                cx + fx, y, cz + fz,
                cx - rx, y, cz - rz,
                r, g, b, a);
    }

    private static void drawTribalGlyph(
            VertexConsumer vc, Matrix4f mat,
            float ang, float midR, float size, int variant,
            float r, float g, float b,
            float fr, float fg, float fb,
            float alpha
    ) {
        float c = Mth.cos(ang), s = Mth.sin(ang);
        float tx = -s, tz = c;
        float cx = c * midR, cz = s * midR;
        float w = size * 0.14f;

        if (variant == 0) {
            drawGroundSegment(vc, mat, cx - c * size * 0.7f, cz - s * size * 0.7f, cx + c * size * 0.7f, cz + s * size * 0.7f, w, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx - tx * size * 0.55f, cz - tz * size * 0.55f, cx + c * size * 0.55f, cz + s * size * 0.55f, w * 0.9f, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx + tx * size * 0.55f, cz + tz * size * 0.55f, cx + c * size * 0.55f, cz + s * size * 0.55f, w * 0.9f, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx - c * size * 0.45f, cz - s * size * 0.45f, cx + c * size * 0.55f, cz + s * size * 0.55f, w * 0.45f, 0.008f, fr, fg, fb, alpha * 0.75f);
        } else if (variant == 1) {
            drawGroundSegment(vc, mat, cx - tx * size * 0.65f - c * size * 0.55f, cz - tz * size * 0.65f - s * size * 0.55f,
                    cx + tx * size * 0.65f + c * size * 0.55f, cz + tz * size * 0.65f + s * size * 0.55f, w, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx + tx * size * 0.65f - c * size * 0.55f, cz + tz * size * 0.65f - s * size * 0.55f,
                    cx - tx * size * 0.65f + c * size * 0.55f, cz - tz * size * 0.65f + s * size * 0.55f, w, 0.006f, r, g, b, alpha * 0.92f);
        } else if (variant == 2) {
            drawGroundSegment(vc, mat, cx - tx * size * 0.55f - c * size * 0.65f, cz - tz * size * 0.55f - s * size * 0.65f,
                    cx - tx * size * 0.55f + c * size * 0.65f, cz - tz * size * 0.55f + s * size * 0.65f, w * 0.9f, 0.006f, r, g, b, alpha * 0.90f);
            drawGroundSegment(vc, mat, cx + tx * size * 0.55f - c * size * 0.65f, cz + tz * size * 0.55f - s * size * 0.65f,
                    cx + tx * size * 0.55f + c * size * 0.65f, cz + tz * size * 0.55f + s * size * 0.65f, w * 0.9f, 0.006f, r, g, b, alpha * 0.90f);
            drawGroundSegment(vc, mat, cx - tx * size * 0.55f, cz - tz * size * 0.55f,
                    cx + tx * size * 0.55f, cz + tz * size * 0.55f, w * 0.85f, 0.007f, fr, fg, fb, alpha * 0.78f);
        } else {
            drawGroundSegment(vc, mat, cx - c * size * 0.72f, cz - s * size * 0.72f, cx + c * size * 0.72f, cz + s * size * 0.72f, w, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx - tx * size * 0.62f, cz - tz * size * 0.62f, cx + tx * size * 0.62f, cz + tz * size * 0.62f, w * 0.85f, 0.006f, r, g, b, alpha * 0.92f);
            drawGroundSegment(vc, mat, cx + tx * size * 0.55f + c * size * 0.28f, cz + tz * size * 0.55f + s * size * 0.28f,
                    cx - tx * size * 0.55f - c * size * 0.28f, cz - tz * size * 0.55f - s * size * 0.28f, w * 0.45f, 0.008f, fr, fg, fb, alpha * 0.72f);
        }
    }

    private static void drawClippedGroundBeam(
            VertexConsumer vc, Matrix4f mat,
            float x0, float z0, float x1, float z1,
            float minR, float halfW, float y,
            float r, float g, float b, float a
    ) {
        int sub = 6;
        for (int i = 0; i < sub; i++) {
            float f0 = (float) i / sub;
            float f1 = (float) (i + 1) / sub;
            float sx0 = Mth.lerp(f0, x0, x1);
            float sz0 = Mth.lerp(f0, z0, z1);
            float sx1 = Mth.lerp(f1, x0, x1);
            float sz1 = Mth.lerp(f1, z0, z1);
            float mx = (sx0 + sx1) * 0.5f;
            float mz = (sz0 + sz1) * 0.5f;
            if (mx * mx + mz * mz < minR * minR) {
                continue;
            }
            drawGroundSegment(vc, mat, sx0, sz0, sx1, sz1, halfW, y, r, g, b, a);
        }
    }

    private static void drawGroundSegment(
            VertexConsumer vc, Matrix4f mat,
            float x0, float z0, float x1, float z1,
            float halfW, float y,
            float r, float g, float b, float a
    ) {
        float dx = x1 - x0;
        float dz = z1 - z0;
        float len = Mth.sqrt(dx * dx + dz * dz);
        if (len < 0.005f) {
            return;
        }
        float nx = (-dz / len) * halfW;
        float nz = (dx / len) * halfW;
        emitQuad3D(vc, mat,
                x0 - nx, y, z0 - nz,
                x0 + nx, y, z0 + nz,
                x1 + nx, y, z1 + nz,
                x1 - nx, y, z1 - nz,
                r, g, b, a);
    }

    private static void drawPurpleCrimsonFlameCross(VertexConsumer vc, Matrix4f mat, float cx, float cz, float halfW, float h, float alpha) {
        emitQuad3DGradient(vc, mat,
                cx - halfW, 0.02f, cz, 0.85f, 0.08f, 0.28f, alpha,
                cx + halfW, 0.02f, cz, 0.85f, 0.08f, 0.28f, alpha,
                cx + halfW * 0.14f, h, cz, 0.72f, 0.14f, 0.95f, 0.0f,
                cx - halfW * 0.14f, h, cz, 0.72f, 0.14f, 0.95f, 0.0f);
        emitQuad3DGradient(vc, mat,
                cx, 0.02f, cz - halfW, 0.98f, 0.24f, 0.42f, alpha * 0.85f,
                cx, 0.02f, cz + halfW, 0.98f, 0.24f, 0.42f, alpha * 0.85f,
                cx, h, cz + halfW * 0.14f, 0.88f, 0.42f, 1.0f, 0.0f,
                cx, h, cz - halfW * 0.14f, 0.88f, 0.42f, 1.0f, 0.0f);
    }

    private static void emitQuad3DGradient(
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

    private static void drawPurpleFlameCross(VertexConsumer vc, Matrix4f mat, float cx, float cz, float halfW, float h, float alpha) {
        emitQuad3D(vc, mat,
                cx - halfW, 0.0f, cz,
                cx + halfW, 0.0f, cz,
                cx + halfW * 0.15f, h, cz,
                cx - halfW * 0.15f, h, cz,
                0.78f, 0.16f, 0.95f, alpha);
        emitQuad3D(vc, mat,
                cx, 0.0f, cz - halfW,
                cx, 0.0f, cz + halfW,
                cx, h, cz + halfW * 0.15f,
                cx, h, cz - halfW * 0.15f,
                0.95f, 0.55f, 1.0f, alpha * 0.85f);
    }

    private static void drawOctahedron(VertexConsumer vc, Matrix4f mat, float r, float cr, float cg, float cb, float ca) {
        float[][] dirs = {{1, 0, 0}, {0, 0, 1}, {-1, 0, 0}, {0, 0, -1}};
        for (int i = 0; i < 4; i++) {
            float[] a = dirs[i];
            float[] b = dirs[(i + 1) % 4];
            emitQuad3D(vc, mat,
                    0, r, 0,
                    a[0] * r, 0, a[2] * r,
                    b[0] * r, 0, b[2] * r,
                    0, r, 0,
                    cr, cg, cb, ca);
            emitQuad3D(vc, mat,
                    0, -r, 0,
                    b[0] * r, 0, b[2] * r,
                    a[0] * r, 0, a[2] * r,
                    0, -r, 0,
                    cr, cg, cb, ca);
        }
    }

    private static void drawEnergyTail(VertexConsumer vc, Matrix4f mat, float tx, float ty, float tz, float baseW) {
        emitQuad3D(vc, mat,
                -baseW, 0.0f, 0.0f,
                baseW, 0.0f, 0.0f,
                tx + baseW * 0.1f, ty, tz,
                tx - baseW * 0.1f, ty, tz,
                1.0f, 0.25f, 0.45f, 0.72f);
        emitQuad3D(vc, mat,
                0.0f, 0.0f, -baseW,
                0.0f, 0.0f, baseW,
                tx, ty, tz + baseW * 0.1f,
                tx, ty, tz - baseW * 0.1f,
                0.82f, 0.15f, 0.95f, 0.65f);
    }

    private static void drawQuadHoriz(
            VertexConsumer vc, Matrix4f mat,
            float x0, float z0, float x1, float z1, float x2, float z2, float x3, float z3,
            float r, float g, float b, float a
    ) {
        emitQuad3D(vc, mat, x0, 0.0f, z0, x1, 0.0f, z1, x2, 0.0f, z2, x3, 0.0f, z3, r, g, b, a);
    }

    private static void drawTriangleHoriz(
            VertexConsumer vc, Matrix4f mat,
            float x0, float z0, float x1, float z1, float x2, float z2,
            float r, float g, float b, float a
    ) {
        emitQuad3D(vc, mat, x0, 0.0f, z0, x1, 0.0f, z1, x2, 0.0f, z2, x0, 0.0f, z0, r, g, b, a);
    }

    private static void emitQuad3D(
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

        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
    }
}
