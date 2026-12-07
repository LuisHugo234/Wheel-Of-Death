package com.luishugomod01.client.carcelero;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.entity.CarceleroCadenasEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class CarceleroCadenasRenderer extends MobRenderer<CarceleroCadenasEntity, CarceleroCadenasRenderState, CarceleroCadenasModel> {

    private static final float[][] MACE_DRIP_LOCAL_OFFSETS = new float[][] {
            { 0.0F / 16.0F, 4.2F / 16.0F, -15.0F / 16.0F },
            { -2.1F / 16.0F, 4.2F / 16.0F, -13.2F / 16.0F },
            { 2.1F / 16.0F, 4.2F / 16.0F, -16.8F / 16.0F }
    };
    private static final float[] DROP_CYCLE_TICKS = new float[] { 28.0F, 32.0F, 26.0F };
    private static final float[] DROP_PHASE_TICKS = new float[] { 0.0F, 9.0F, 17.0F };

    private final Map<Integer, int[]> lastDropCycleByEntity = new HashMap<>();

    private static final Identifier[] LAVA_FRAMES = new Identifier[] {
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_0.png"),
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_1.png"),
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_2.png"),
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_3.png"),
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_4.png"),
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/carcelero_cadenas_lava_5.png")
    };

    public CarceleroCadenasRenderer(EntityRendererProvider.Context context) {
        super(context, new CarceleroCadenasModel(context.bakeLayer(CarceleroCadenasModel.LAYER_LOCATION)), 0.78F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CarceleroCadenasRenderState state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                int frame = Math.floorMod((int) (state.ageInTicks / 3.0F), LAVA_FRAMES.length);
                float pulse = 0.82F + 0.18F * Mth.sin(state.ageInTicks * (state.isAnvilSlamming ? 0.55F : 0.22F));
                int r = 255;
                int g = state.isAnvilSlamming ? (int) Mth.lerp(pulse, 185.0F, 240.0F) : (int) Mth.lerp(pulse, 145.0F, 200.0F);
                int b = state.isAnvilSlamming ? (int) Mth.lerp(pulse, 85.0F, 140.0F) : (int) Mth.lerp(pulse, 40.0F, 80.0F);
                int a = (int) Mth.clamp(215.0F * pulse + (state.isAnvilSlamming ? 40.0F : 0.0F), 175.0F, 255.0F);
                int tint = (a << 24) | (r << 16) | (g << 8) | b;
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(LAVA_FRAMES[frame]),
                        0x00F000F0,
                        OverlayTexture.NO_OVERLAY,
                        tint,
                        null,
                        0
                );
            }
        });
    }

    @Override
    public CarceleroCadenasRenderState createRenderState() {
        return new CarceleroCadenasRenderState();
    }

    @Override
    public void extractRenderState(CarceleroCadenasEntity entity, CarceleroCadenasRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.throwChainAnimationState.copyFrom(entity.throwChainAnimationState);
        state.anvilSlamAnimationState.copyFrom(entity.anvilSlamAnimationState);
        state.meleeAnimationState.copyFrom(entity.meleeAnimationState);
        state.entityId = entity.getId();
        Vec3 entityPos = entity.getPosition(partialTicks);
        state.entityX = entityPos.x;
        state.entityY = entityPos.y;
        state.entityZ = entityPos.z;
        state.isAnvilSlamming = entity.isAnvilSlamming();

        state.hasChain = false;
        int targetId = entity.getChainedTargetId();
        if (targetId != -1 && Minecraft.getInstance().level != null) {
            Entity target = Minecraft.getInstance().level.getEntity(targetId);
            if (target != null && target.isAlive()) {
                Vec3 carceleroPos = entity.getPosition(partialTicks);
                Vec3 targetPos = target.getPosition(partialTicks);
                float bodyYawRad = Mth.lerp(partialTicks, entity.yBodyRotO, entity.yBodyRot) * ((float) Math.PI / 180.0F);
                double handOffX = Math.cos(bodyYawRad) * 0.55;
                double handOffZ = Math.sin(bodyYawRad) * 0.55;
                double sx = carceleroPos.x + handOffX;
                double sy = carceleroPos.y + 0.92;
                double sz = carceleroPos.z + handOffZ;
                double ex = targetPos.x;
                double ey = targetPos.y + target.getBbHeight() * 0.55;
                double ez = targetPos.z;

                double dx = ex - sx;
                double dy = ey - sy;
                double dz = ez - sz;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

                state.hasChain = true;
                state.chainStartX = (float) (sx - carceleroPos.x);
                state.chainStartY = (float) (sy - carceleroPos.y);
                state.chainStartZ = (float) (sz - carceleroPos.z);
                state.chainEndX = (float) (ex - carceleroPos.x);
                state.chainEndY = (float) (ey - carceleroPos.y);
                state.chainEndZ = (float) (ez - carceleroPos.z);
                state.chainTension = Mth.clamp((float) ((dist - 2.5) / 2.5), 0.0F, 1.0F);
            }
        }
    }

    @Override
    public void submit(CarceleroCadenasRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(state, poseStack, collector, cameraState);
        if (!state.isInvisible && state.entityId != -1) {
            PoseStack localStack = new PoseStack();
            localStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));
            localStack.scale(-1.0F, -1.0F, 1.0F);
            localStack.translate(0.0F, -1.501F, 0.0F);
            this.model.setupAnim(state);
            this.model.translateToWeapon(localStack);
            Matrix4f weaponMat = localStack.last().pose();

            float[] dropRx = new float[MACE_DRIP_LOCAL_OFFSETS.length];
            float[] dropRy = new float[MACE_DRIP_LOCAL_OFFSETS.length];
            float[] dropRz = new float[MACE_DRIP_LOCAL_OFFSETS.length];
            float[] dropStretch = new float[MACE_DRIP_LOCAL_OFFSETS.length];
            float[] dropTipRadius = new float[MACE_DRIP_LOCAL_OFFSETS.length];
            float[] dropProgress = new float[MACE_DRIP_LOCAL_OFFSETS.length];

            Minecraft mc = Minecraft.getInstance();
            int[] prevCycles = this.lastDropCycleByEntity.computeIfAbsent(state.entityId, id -> new int[] { -1, -1, -1 });

            for (int i = 0; i < MACE_DRIP_LOCAL_OFFSETS.length; i++) {
                Vector3f pos = new Vector3f(
                        MACE_DRIP_LOCAL_OFFSETS[i][0],
                        MACE_DRIP_LOCAL_OFFSETS[i][1],
                        MACE_DRIP_LOCAL_OFFSETS[i][2]
                );
                weaponMat.transformPosition(pos);
                dropRx[i] = pos.x;
                dropRy[i] = pos.y;
                dropRz[i] = pos.z;

                float cycleFloat = (state.ageInTicks + DROP_PHASE_TICKS[i]) / DROP_CYCLE_TICKS[i];
                int cycleIndex = (int) Math.floor(cycleFloat);
                float t = cycleFloat - cycleIndex;
                dropProgress[i] = t;
                float stretch = 0.04F + 0.16F * (t * t);
                dropStretch[i] = stretch;
                dropTipRadius[i] = 0.018F + 0.014F * Mth.sin(t * Mth.PI);

                if (prevCycles[i] != -1 && cycleIndex != prevCycles[i] && mc.level != null && !mc.isPaused()) {
                    mc.level.addParticle(
                            ParticleTypes.FALLING_LAVA,
                            state.entityX + pos.x,
                            state.entityY + pos.y - 0.18,
                            state.entityZ + pos.z,
                            0.0, -0.02, 0.0
                    );
                }
                prevCycles[i] = cycleIndex;
            }

            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                for (int i = 0; i < MACE_DRIP_LOCAL_OFFSETS.length; i++) {
                    float t = dropProgress[i];
                    float alpha = Mth.clamp(0.95F - t * 0.25F, 0.55F, 0.95F);
                    emitViscousDrop(
                            vc, mat,
                            dropRx[i], dropRy[i], dropRz[i],
                            dropStretch[i],
                            0.012F,
                            dropTipRadius[i],
                            alpha
                    );
                }
            });
        }
        if (state.hasChain) {
            float sag = (1.0F - state.chainTension) * 0.55F;
            float r = Mth.lerp(state.chainTension, 0.24F, 0.95F);
            float g = Mth.lerp(state.chainTension, 0.22F, 0.38F);
            float b = Mth.lerp(state.chainTension, 0.25F, 0.05F);
            collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.translucentNoDepthWrite(), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                int segs = 16;
                for (int i = 0; i < segs; i++) {
                    float t0 = (float) i / segs;
                    float t1 = (float) (i + 1) / segs;
                    float x0 = Mth.lerp(t0, state.chainStartX, state.chainEndX);
                    float y0 = Mth.lerp(t0, state.chainStartY, state.chainEndY) - sag * Mth.sin(t0 * Mth.PI);
                    float z0 = Mth.lerp(t0, state.chainStartZ, state.chainEndZ);
                    float x1 = Mth.lerp(t1, state.chainStartX, state.chainEndX);
                    float y1 = Mth.lerp(t1, state.chainStartY, state.chainEndY) - sag * Mth.sin(t1 * Mth.PI);
                    float z1 = Mth.lerp(t1, state.chainStartZ, state.chainEndZ);

                    boolean alt = (i % 2 == 0);
                    float w = alt ? 0.075F : 0.035F;
                    float h = alt ? 0.035F : 0.075F;
                    emitChainSegment(vc, mat, x0, y0, z0, x1, y1, z1, w, h, r, g, b, 0.92F);
                }
            });
            if (state.chainTension > 0.55F) {
                float glowAlpha = (state.chainTension - 0.55F) * 1.1F;
                collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    int segs = 12;
                    for (int i = 0; i < segs; i++) {
                        float t0 = (float) i / segs;
                        float t1 = (float) (i + 1) / segs;
                        float x0 = Mth.lerp(t0, state.chainStartX, state.chainEndX);
                        float y0 = Mth.lerp(t0, state.chainStartY, state.chainEndY) - sag * Mth.sin(t0 * Mth.PI);
                        float z0 = Mth.lerp(t0, state.chainStartZ, state.chainEndZ);
                        float x1 = Mth.lerp(t1, state.chainStartX, state.chainEndX);
                        float y1 = Mth.lerp(t1, state.chainStartY, state.chainEndY) - sag * Mth.sin(t1 * Mth.PI);
                        float z1 = Mth.lerp(t1, state.chainStartZ, state.chainEndZ);
                        emitChainSegment(vc, mat, x0, y0, z0, x1, y1, z1, 0.095F, 0.095F, 1.0F, 0.35F, 0.0F, glowAlpha * 0.55F);
                    }
                });
            }
        }
    }

    private static void emitViscousDrop(
            VertexConsumer vc, Matrix4f mat,
            float x, float y, float z,
            float stretch,
            float topR, float tipR,
            float alpha
    ) {
        float yMid = y - stretch * 0.65F;
        float yBot = y - stretch;
        float neckR = topR * 0.55F;

        float rTop = 1.0F;
        float gTop = 0.415F;
        float bTop = 0.0F;

        float rBot = 1.0F;
        float gBot = 0.82F;
        float bBot = 0.28F;

        emitDropQuad(vc, mat, x - topR, y, z, x + topR, y, z, x + neckR, yMid, z, x - neckR, yMid, z, rTop, gTop, bTop, alpha, rBot, gBot, bBot, alpha);
        emitDropQuad(vc, mat, x, y, z - topR, x, y, z + topR, x, yMid, z + neckR, x, yMid, z - neckR, rTop, gTop, bTop, alpha, rBot, gBot, bBot, alpha);

        emitDropQuad(vc, mat, x - neckR, yMid, z, x + neckR, yMid, z, x + tipR, yBot, z, x - tipR, yBot, z, rBot, gBot, bBot, alpha, rBot, gBot, bBot, alpha * 0.9F);
        emitDropQuad(vc, mat, x, yMid, z - neckR, x, yMid, z + neckR, x, yBot, z + tipR, x, yBot, z - tipR, rBot, gBot, bBot, alpha, rBot, gBot, bBot, alpha * 0.9F);
    }

    private static void emitDropQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x1, y1, z1).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x2, y2, z2).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x3, y3, z3).setColor(r1, g1, b1, a1);

        vc.addVertex(mat, x3, y3, z3).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x2, y2, z2).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x1, y1, z1).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
    }

    private static void emitChainSegment(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float w, float h,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, x0 - w, y0, z0 - w).setColor(r, g, b, a);
        vc.addVertex(mat, x0 + w, y0, z0 + w).setColor(r, g, b, a);
        vc.addVertex(mat, x1 + w, y1, z1 + w).setColor(r, g, b, a);
        vc.addVertex(mat, x1 - w, y1, z1 - w).setColor(r, g, b, a);

        vc.addVertex(mat, x0, y0 - h, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x0, y0 + h, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1 + h, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1 - h, z1).setColor(r, g, b, a);
    }

    @Override
    public Identifier getTextureLocation(CarceleroCadenasRenderState state) {
        return CarceleroCadenasModel.TEXTURE;
    }
}
