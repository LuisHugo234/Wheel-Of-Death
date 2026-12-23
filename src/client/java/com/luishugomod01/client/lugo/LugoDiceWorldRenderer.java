package com.luishugomod01.client.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.LugoDiceSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class LugoDiceWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final float PX = 0.26F;
    private static final Identifier SKIN_ID = Ruleta_Hardcore.id("textures/lugo/lugo_dice_skin.png");
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static Identifier resolvedSkin = null;
    private static boolean skinChecked = false;

    private LugoDiceWorldRenderer() {
    }

    private static Identifier getSkinTexture(Minecraft mc) {
        if (!skinChecked) {
            skinChecked = true;
            if (mc.getResourceManager().getResource(SKIN_ID).isPresent()) {
                resolvedSkin = SKIN_ID;
            } else {
                resolvedSkin = DefaultPlayerSkin.getDefaultTexture();
            }
        }
        return resolvedSkin != null ? resolvedSkin : DefaultPlayerSkin.getDefaultTexture();
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!LugoDiceClientManager.isActive()) {
            return;
        }
        LugoDiceSyncPayload p = LugoDiceClientManager.getPayload();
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
        Identifier skinTex = getSkinTexture(mc);
        long elapsed = LugoDiceClientManager.getElapsedMs();
        float progress = LugoDiceClientManager.getProgress();
        float rightArmDeg = LugoDiceClientManager.getRightArmDeg();
        float leftArmDeg = LugoDiceClientManager.getLeftArmDeg();
        float rightArmPitch = LugoDiceClientManager.getArmForwardPitchDeg(true);
        float leftArmPitch = LugoDiceClientManager.getArmForwardPitchDeg(false);
        float headYaw = LugoDiceClientManager.getHeadYawDeg();
        float headPitch = LugoDiceClientManager.getHeadPitchDeg();
        float headRoll = LugoDiceClientManager.getHeadRollDeg();
        float torsoLean = LugoDiceClientManager.getTorsoLeanDeg();
        float torsoPitch = LugoDiceClientManager.getTorsoPitchDeg();
        float breath = Mth.sin(elapsed * 0.0032F) * 0.06F;

        poseStack.pushPose();
        poseStack.translate(p.hostX() - camPos.x, p.hostY() - camPos.y, p.hostZ() - camPos.z);

        renderLeg(poseStack, collector, skinTex, -2.0F, 0, 16, 0, 32);
        renderLeg(poseStack, collector, skinTex, 2.0F, 16, 48, 0, 48);

        poseStack.pushPose();
        poseStack.translate(0.0F, 12.0F * PX + breath, 0.0F);
        poseStack.rotateDegrees(Axis.ZP, torsoLean);
        poseStack.rotateDegrees(Axis.XP, torsoPitch);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skinTex), (pose, vc) -> {
            drawSkinBox(vc, pose, -4.0F * PX, 0.0F, -2.0F * PX, 8.0F * PX, 12.0F * PX, 4.0F * PX, 16, 16, 8, 12, 4, 0.0F);
            drawSkinBox(vc, pose, -4.0F * PX, 0.0F, -2.0F * PX, 8.0F * PX, 12.0F * PX, 4.0F * PX, 16, 32, 8, 12, 4, 0.25F * PX);
        });

        poseStack.pushPose();
        poseStack.translate(0.0F, 12.0F * PX, 0.0F);
        poseStack.rotateDegrees(Axis.YP, headYaw);
        poseStack.rotateDegrees(Axis.XP, headPitch);
        poseStack.rotateDegrees(Axis.ZP, headRoll);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skinTex), (pose, vc) -> {
            drawSkinBox(vc, pose, -4.0F * PX, 0.0F, -4.0F * PX, 8.0F * PX, 8.0F * PX, 8.0F * PX, 0, 0, 8, 8, 8, 0.0F);
            drawSkinBox(vc, pose, -4.0F * PX, 0.0F, -4.0F * PX, 8.0F * PX, 8.0F * PX, 8.0F * PX, 32, 0, 8, 8, 8, 0.5F * PX);
        });
        poseStack.popPose();

        renderArmWithFlag(poseStack, collector, skinTex, -6.35F * PX, 10.0F * PX, rightArmDeg, rightArmPitch,
                40, 16, 40, 32, true, elapsed, progress, p.fase());

        renderArmWithFlag(poseStack, collector, skinTex, 6.35F * PX, 10.0F * PX, leftArmDeg, leftArmPitch,
                32, 48, 48, 48, false, elapsed, progress, p.fase());

        poseStack.popPose();
        poseStack.popPose();

        if (p.fase() == LugoDiceSyncPayload.FASE_ORDEN_BLANCA || p.fase() == LugoDiceSyncPayload.FASE_ORDEN_ROJA) {
            boolean esBlanca = p.fase() == LugoDiceSyncPayload.FASE_ORDEN_BLANCA;
            float sideX = esBlanca ? -7.0F : 7.0F;
            float r = esBlanca ? 0.96F : 1.0F;
            float g = esBlanca ? 0.98F : 0.18F;
            float b = esBlanca ? 1.0F : 0.16F;
            float pulse = 0.26F + 0.09F * Mth.sin(elapsed * 0.02F);
            poseStack.pushPose();
            poseStack.translate((p.hostX() + sideX) - camPos.x, (p.hostY() + 1.5D) - camPos.y, (p.hostZ() + 3.0D) - camPos.z);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawSpotlightCone(vc, mat, 11.0F, 0.95F, 0.55F, 16, r, g, b, pulse);
            });
            poseStack.popPose();
        }

        if (p.jugadores() != null && !p.jugadores().isEmpty()) {
            renderEfectosJugadores(poseStack, collector, mc, p, camPos, elapsed);
        }
    }

    private static void renderLeg(
            PoseStack poseStack, SubmitNodeCollector collector, Identifier skinTex,
            float centerXpx, int uBase, int vBase, int uOver, int vOver
    ) {
        poseStack.pushPose();
        poseStack.translate(centerXpx * PX, 0.0F, 0.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skinTex), (pose, vc) -> {
            drawSkinBox(vc, pose, -2.0F * PX, 0.0F, -2.0F * PX, 4.0F * PX, 12.0F * PX, 4.0F * PX, uBase, vBase, 4, 12, 4, 0.0F);
            drawSkinBox(vc, pose, -2.0F * PX, 0.0F, -2.0F * PX, 4.0F * PX, 12.0F * PX, 4.0F * PX, uOver, vOver, 4, 12, 4, 0.25F * PX);
        });
        poseStack.popPose();
    }

    private static void renderArmWithFlag(
            PoseStack poseStack, SubmitNodeCollector collector, Identifier skinTex,
            float shoulderX, float shoulderY, float raiseDeg, float forwardPitchDeg,
            int uBase, int vBase, int uOver, int vOver,
            boolean isWhiteFlag, long elapsed, float progress, int fase
    ) {
        poseStack.pushPose();
        poseStack.translate(shoulderX, shoulderY, 0.0F);
        poseStack.rotateDegrees(Axis.ZP, isWhiteFlag ? -raiseDeg : raiseDeg);
        poseStack.rotateDegrees(Axis.XP, -forwardPitchDeg);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skinTex), (pose, vc) -> {
            drawSkinBox(vc, pose, -2.0F * PX, -10.0F * PX, -2.0F * PX, 4.0F * PX, 12.0F * PX, 4.0F * PX, uBase, vBase, 4, 12, 4, 0.0F);
            drawSkinBox(vc, pose, -2.0F * PX, -10.0F * PX, -2.0F * PX, 4.0F * PX, 12.0F * PX, 4.0F * PX, uOver, vOver, 4, 12, 4, 0.25F * PX);
        });

        float unfoldT = Mth.clamp((raiseDeg - 28.0F) / 72.0F, 0.0F, 1.0F);
        float poleTiltX = Mth.lerp(unfoldT, -10.0F, 0.0F);
        float clothScale = Mth.lerp(unfoldT, 0.24F, 1.0F);
        float poleLen = Mth.lerp(unfoldT, 2.35F, 4.2F);

        boolean ordenActiva = isWhiteFlag
                ? fase == LugoDiceSyncPayload.FASE_ORDEN_BLANCA
                : fase == LugoDiceSyncPayload.FASE_ORDEN_ROJA;
        boolean amagueRetroceso = (isWhiteFlag ? fase == LugoDiceSyncPayload.FASE_AMAGUE_BLANCA : fase == LugoDiceSyncPayload.FASE_AMAGUE_ROJA)
                && progress >= 0.45F;

        poseStack.pushPose();
        poseStack.translate(0.0F, -9.2F * PX, 0.0F);
        poseStack.rotateDegrees(Axis.XP, poleTiltX);
        renderBandera3D(poseStack, collector, isWhiteFlag, elapsed, isWhiteFlag ? 1.0F : -1.0F, poleLen, 3.2F * clothScale, 2.2F, ordenActiva);

        if (ordenActiva) {
            float dirX = isWhiteFlag ? 1.0F : -1.0F;
            float r = isWhiteFlag ? 0.98F : 1.0F;
            float g = isWhiteFlag ? 0.98F : 0.30F;
            float b = isWhiteFlag ? 1.0F : 0.22F;
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                for (int i = 0; i < 5; i++) {
                    float t = ((elapsed * 0.0022F) + i * 0.2F) % 1.0F;
                    float sx = dirX * (3.25F * clothScale + t * 0.85F);
                    float sy = -poleLen + 0.3F + (i * 0.42F) + Mth.sin(elapsed * 0.014F + i * 1.4F) * 0.14F;
                    float sz = Mth.cos(elapsed * 0.012F + i * 1.7F) * 0.12F;
                    float size = (1.0F - t) * 0.14F;
                    float alpha = (1.0F - t) * 0.85F;
                    drawBeam(vc, mat, sx - size, sy, sz, sx + size, sy, sz, size * 0.45F, r, g, b, alpha);
                    drawBeam(vc, mat, sx, sy - size, sz, sx, sy + size, sz, size * 0.45F, r, g, b, alpha);
                }
            });
        } else if (amagueRetroceso) {
            float a = Mth.clamp((1.0F - progress) * 1.6F, 0.0F, 0.9F);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawRing(vc, mat, 0.0F, -poleLen * 0.50F, 0.0F, 0.55F, 0.82F, 14, 1.0F, 0.88F, 0.18F, a);
            });
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderBandera3D(
            PoseStack poseStack, SubmitNodeCollector collector,
            boolean isWhite, long elapsed, float dirX, float poleLen, float clothW, float clothH,
            boolean highlightTrim
    ) {
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
            float rPole = 0.90F, gPole = 0.72F, bPole = 0.24F;
            float pw = Math.max(0.035F, poleLen * 0.024F);
            drawSolidBox(vc, pose, -pw, -poleLen, -pw, pw, 0.0F, pw, rPole, gPole, bPole, 1.0F);
            drawSolidBox(vc, pose, -pw * 1.7F, -poleLen - pw * 2.4F, -pw * 1.7F, pw * 1.7F, -poleLen, pw * 1.7F, 1.0F, 0.85F, 0.25F, 1.0F);

            float cr = isWhite ? 0.98F : 0.92F;
            float cg = isWhite ? 0.98F : 0.14F;
            float cb = isWhite ? 1.00F : 0.16F;
            float tr = highlightTrim ? (isWhite ? 1.0F : 1.0F) : (isWhite ? 0.82F : 0.95F);
            float tg = highlightTrim ? (isWhite ? 0.96F : 0.88F) : (isWhite ? 0.79F : 0.78F);
            float tb = highlightTrim ? (isWhite ? 0.70F : 0.30F) : (isWhite ? 0.64F : 0.22F);

            int segs = 4;
            float segLen = clothH / segs;
            float yStart = -poleLen;
            float waveSpeed = elapsed * 0.011F;
            float prevZ = 0.0F;
            for (int i = 0; i < segs; i++) {
                float y0 = yStart + i * segLen;
                float y1 = y0 + segLen;
                float f1 = (i + 1.0F) / segs;
                float wave = Mth.sin(waveSpeed + i * 1.1F) * clothW * 0.09F * f1;
                float xOuter = clothW * dirX;
                float shade = 0.92F + 0.08F * Mth.cos(waveSpeed + i);
                drawDoubleFaceQuad(vc, pose,
                        0.0F, y0, prevZ,
                        0.0F, y1, wave,
                        xOuter, y1, wave,
                        xOuter, y0, prevZ,
                        cr * shade, cg * shade, cb * shade, 1.0F);
                drawDoubleFaceQuad(vc, pose,
                        xOuter * 0.86F, y0, prevZ,
                        xOuter * 0.86F, y1, wave,
                        xOuter, y1, wave,
                        xOuter, y0, prevZ,
                        tr, tg, tb, 1.0F);
                prevZ = wave;
            }
        });
    }

    private static void renderEfectosJugadores(PoseStack poseStack, SubmitNodeCollector collector, Minecraft mc, LugoDiceSyncPayload p, Vec3 camPos, long elapsed) {
        double baseY = p.hostY() - 1.5D;
        int localChoice = LugoDiceClientManager.getDisplayedLocalChoice();
        for (LugoDiceSyncPayload.EstadoJugador e : p.jugadores()) {
            if (e == null) {
                continue;
            }
            boolean isLocal = mc.player != null && mc.player.getUUID().equals(e.playerId());
            double wx = isLocal ? mc.player.getX() : e.px();
            double wy = isLocal ? mc.player.getY() : e.py();
            double wz = isLocal ? mc.player.getZ() : e.pz();
            double rx = wx - camPos.x;
            double ry = wy - camPos.y;
            double rz = wz - camPos.z;

            if (isLocal) {
                float bob = Mth.sin(elapsed * 0.0065F) * 0.14F;
                float spin = (elapsed * 0.11F) % 360.0F;
                poseStack.pushPose();
                poseStack.translate(rx, ry + 2.55D + bob, rz);
                poseStack.rotateDegrees(Axis.YP, spin);
                collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE_TEX), (pose, vc) -> {
                    drawInvertedArrow(vc, pose, 0.34F, 0.52F, 1.0F, 0.85F, 0.18F, 0.96F);
                    drawInvertedArrow(vc, pose, 0.19F, 0.32F, 0.22F, 0.96F, 1.0F, 0.98F);
                });
                poseStack.popPose();

                if (e.resultado() != LugoDiceSyncPayload.RESULTADO_FALLO && e.resultado() != LugoDiceSyncPayload.RESULTADO_AMAGUE) {
                    float pulse = 0.70F + 0.28F * Mth.sin(elapsed * 0.009F);
                    poseStack.pushPose();
                    poseStack.translate(rx, (baseY + 1.04D) - camPos.y, rz);
                    collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                        Matrix4f mat = pose.pose();
                        drawHorizRing(vc, mat, 1.32F, 1.52F, 24, 1.0F, 0.84F, 0.22F, pulse);
                        drawHorizRing(vc, mat, 0.88F, 1.00F, 20, 0.25F, 0.95F, 1.0F, pulse * 0.55F);
                    });
                    poseStack.popPose();

                    poseStack.pushPose();
                    poseStack.translate(rx, ry + 0.95D, rz);
                    collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                        Matrix4f mat = pose.pose();
                        drawHorizRing(vc, mat, 0.56F, 0.66F, 20, 1.0F, 0.88F, 0.28F, pulse * 0.45F);
                    });
                    poseStack.popPose();
                }
            }

            int raisedFlag = LugoDiceClientManager.getPlayerRaisedFlag(e.playerId());
            float raiseProg = LugoDiceClientManager.getPlayerRaiseProgress(e.playerId());
            if ((raisedFlag == 1 || raisedFlag == 2) && raiseProg > 0.05F) {
                boolean esBlanca = raisedFlag == 1;
                float clamped = Mth.clamp(raiseProg, 0.0F, 1.0F);
                float sideX = esBlanca ? -1.0F : 1.0F;
                float armRad = clamped * 2.85F;
                float handX = sideX * (0.36F + 0.14F * clamped);
                float handY = 1.42F - Mth.cos(armRad) * 0.60F;
                float handZ = -Mth.sin(armRad) * 0.18F;
                float poleLen = 1.35F * clamped;
                float clothW = 1.15F * clamped;
                float clothH = 0.80F * clamped;
                poseStack.pushPose();
                poseStack.translate(rx + handX, ry + handY, rz + handZ);
                poseStack.rotateDegrees(Axis.ZP, 180.0F + sideX * (10.0F * clamped));
                renderBandera3D(poseStack, collector, esBlanca, elapsed, esBlanca ? 1.0F : -1.0F, poleLen, clothW, clothH, true);
                poseStack.popPose();
            }

            if (e.resultado() == LugoDiceSyncPayload.RESULTADO_ACIERTO) {
                poseStack.pushPose();
                poseStack.translate(rx, ry + 0.12D, rz);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawHorizRing(vc, mat, 0.75F, 1.05F, 16, 0.18F, 0.94F, 0.42F, 0.75F);
                });
                poseStack.popPose();
            } else if (e.resultado() == LugoDiceSyncPayload.RESULTADO_FALLO || e.resultado() == LugoDiceSyncPayload.RESULTADO_AMAGUE) {
                poseStack.pushPose();
                poseStack.translate(rx, ry, rz);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawSpotlightCone(vc, mat, 12.0F, 0.35F, 1.85F, 16, 1.0F, 0.16F, 0.14F, 0.28F);
                    drawBeam(vc, mat, -0.75F, 2.55F, 0.0F, 0.75F, 3.85F, 0.0F, 0.12F, 1.0F, 0.16F, 0.16F, 0.95F);
                    drawBeam(vc, mat, 0.75F, 2.55F, 0.0F, -0.75F, 3.85F, 0.0F, 0.12F, 1.0F, 0.16F, 0.16F, 0.95F);
                });
                poseStack.popPose();
            }
        }
    }

    private static void drawInvertedArrow(VertexConsumer vc, PoseStack.Pose pose, float halfW, float height, float r, float g, float b, float a) {
        drawSolidQuad(vc, pose, -halfW, height, -halfW, halfW, height, -halfW, halfW, height, halfW, -halfW, height, halfW, 0, 1, 0, r, g, b, a);
        drawDoubleFaceQuad(vc, pose, -halfW, height, halfW, halfW, height, halfW, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, r, g, b, a);
        drawDoubleFaceQuad(vc, pose, halfW, height, -halfW, -halfW, height, -halfW, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, r * 0.92F, g * 0.92F, b * 0.92F, a);
        drawDoubleFaceQuad(vc, pose, -halfW, height, -halfW, -halfW, height, halfW, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawDoubleFaceQuad(vc, pose, halfW, height, halfW, halfW, height, -halfW, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, r * 0.95F, g * 0.95F, b * 0.95F, a);
    }

    private static void drawSkinBox(
            VertexConsumer vc, PoseStack.Pose pose,
            float x, float y, float z,
            float w, float h, float d,
            int u, int v, int tw, int th, int td,
            float inflate
    ) {
        float x0 = x - inflate, x1 = x + w + inflate;
        float y0 = y - inflate, y1 = y + h + inflate;
        float z0 = z - inflate, z1 = z + d + inflate;

        float uTop0 = (u + td) / 64.0F, uTop1 = (u + td + tw) / 64.0F;
        float vTop0 = v / 64.0F, vTop1 = (v + td) / 64.0F;

        float uBot0 = (u + td + tw) / 64.0F, uBot1 = (u + td + 2 * tw) / 64.0F;
        float vBot0 = v / 64.0F, vBot1 = (v + td) / 64.0F;

        float uRight0 = u / 64.0F, uRight1 = (u + td) / 64.0F;
        float uFront0 = (u + td) / 64.0F, uFront1 = (u + td + tw) / 64.0F;
        float uLeft0 = (u + td + tw) / 64.0F, uLeft1 = (u + 2 * td + tw) / 64.0F;
        float uBack0 = (u + 2 * td + tw) / 64.0F, uBack1 = (u + 2 * td + 2 * tw) / 64.0F;
        float vSide0 = (v + td) / 64.0F, vSide1 = (v + td + th) / 64.0F;

        drawUvQuad(vc, pose, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, uFront0, vSide0, uFront1, vSide1, 0, 0, 1, 1.0F);
        drawUvQuad(vc, pose, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, uBack0, vSide0, uBack1, vSide1, 0, 0, -1, 0.88F);
        drawUvQuad(vc, pose, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, uRight0, vSide0, uRight1, vSide1, -1, 0, 0, 0.92F);
        drawUvQuad(vc, pose, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, uLeft0, vSide0, uLeft1, vSide1, 1, 0, 0, 0.92F);
        drawUvQuad(vc, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, uTop0, vTop0, uTop1, vTop1, 0, 1, 0, 1.0F);
        drawUvQuad(vc, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, uBot0, vBot0, uBot1, vBot1, 0, -1, 0, 0.80F);
    }

    private static void drawUvQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float v0, float u1, float v1,
            float nx, float ny, float nz,
            float shade
    ) {
        Matrix4f mat = pose.pose();
        vc.addVertex(mat, x0, y0, z0).setColor(shade, shade, shade, 1.0F).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(shade, shade, shade, 1.0F).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x2, y2, z2).setColor(shade, shade, shade, 1.0F).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(mat, x3, y3, z3).setColor(shade, shade, shade, 1.0F).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }

    private static void drawSolidBox(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        drawSolidQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a);
        drawSolidQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r * 0.9F, g * 0.9F, b * 0.9F, a);
        drawSolidQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawSolidQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, a);
        drawSolidQuad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a);
        drawSolidQuad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r * 0.8F, g * 0.8F, b * 0.8F, a);
    }

    private static void drawDoubleFaceQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r, float g, float b, float a
    ) {
        drawSolidQuad(vc, pose, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, 0, 1, 0, r, g, b, a);
        drawSolidQuad(vc, pose, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, 0, -1, 0, r * 0.94F, g * 0.94F, b * 0.94F, a);
    }

    private static void drawSolidQuad(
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

    private static void drawRing(VertexConsumer vc, Matrix4f mat, float cx, float cy, float cz, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, cx + c0 * rIn, cy + s0 * rIn, cz).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c0 * rOut, cy + s0 * rOut, cz).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c1 * rOut, cy + s1 * rOut, cz).setColor(r, g, b, a);
            vc.addVertex(mat, cx + c1 * rIn, cy + s1 * rIn, cz).setColor(r, g, b, a);
        }
    }

    private static void drawHorizRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rOut, 0.0F, s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rOut, 0.0F, s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, a);
        }
    }

    private static void drawSpotlightCone(VertexConsumer vc, Matrix4f mat, float height, float rTop, float rBot, int segs, float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rTop, height, s0 * rTop).setColor(r, g, b, a * 0.65F);
            vc.addVertex(mat, c0 * rBot, 0.0F, s0 * rBot).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rBot, 0.0F, s1 * rBot).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rTop, height, s1 * rTop).setColor(r, g, b, a * 0.65F);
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

        vc.addVertex(mat, ax - side.x, ay - side.y, az - side.z).setColor(r, g, b, a);
        vc.addVertex(mat, ax + side.x, ay + side.y, az + side.z).setColor(r, g, b, a);
        vc.addVertex(mat, bx + side.x, by + side.y, bz + side.z).setColor(r, g, b, a);
        vc.addVertex(mat, bx - side.x, by - side.y, bz - side.z).setColor(r, g, b, a);

        vc.addVertex(mat, ax - perp.x, ay - perp.y, az - perp.z).setColor(r, g, b, a);
        vc.addVertex(mat, ax + perp.x, ay + perp.y, az + perp.z).setColor(r, g, b, a);
        vc.addVertex(mat, bx + perp.x, by + perp.y, bz + perp.z).setColor(r, g, b, a);
        vc.addVertex(mat, bx - perp.x, by - perp.y, bz - perp.z).setColor(r, g, b, a);
    }
}
