package com.luishugomod01.client.bleaze;

import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.entity.BleazeOrbeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;

public class BleazeOrbeRenderer extends EntityRenderer<BleazeOrbeEntity, EntityRenderState> {

    private final OrbCoreModel orbModel;

    public BleazeOrbeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.orbModel = new OrbCoreModel(createOrbLayer().bakeRoot());
    }

    private static LayerDefinition createOrbLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("orb", CubeListBuilder.create()
                        .texOffs(44, 42).addBox(-2.2F, -2.2F, -2.2F, 4.4F, 4.4F, 4.4F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);
        collector.submitModel(
                this.orbModel,
                state,
                poseStack,
                RenderTypes.eyes(BleazeModel.CHARGE_GLOW_TEXTURE),
                0x00F000F0,
                OverlayTexture.NO_OVERLAY,
                0xFFFFFFFF,
                null,
                state.outlineColor
        );
        collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            float r = 0.34F;
            emitHaloBox(vc, mat, r, 0.45F, 0.96F, 1.0F, 0.48F);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }

    private static void emitHaloBox(VertexConsumer vc, Matrix4f mat, float s, float r, float g, float b, float a) {
        vc.addVertex(mat, -s, -s, s).setColor(r, g, b, a);
        vc.addVertex(mat, s, -s, s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, s, s).setColor(r, g, b, a);

        vc.addVertex(mat, s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, -s).setColor(r, g, b, a);

        vc.addVertex(mat, -s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, -s, s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, s, s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, s, -s).setColor(r, g, b, a);

        vc.addVertex(mat, s, -s, s).setColor(r, g, b, a);
        vc.addVertex(mat, s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, s).setColor(r, g, b, a);

        vc.addVertex(mat, -s, s, s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, s).setColor(r, g, b, a);
        vc.addVertex(mat, s, s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, s, -s).setColor(r, g, b, a);

        vc.addVertex(mat, -s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, s, -s, -s).setColor(r, g, b, a);
        vc.addVertex(mat, s, -s, s).setColor(r, g, b, a);
        vc.addVertex(mat, -s, -s, s).setColor(r, g, b, a);
    }

    private static final class OrbCoreModel extends EntityModel<EntityRenderState> {
        private final ModelPart orb;

        private OrbCoreModel(ModelPart root) {
            super(root);
            this.orb = root.getChild("orb");
        }

        @Override
        public void setupAnim(EntityRenderState state) {
            super.setupAnim(state);
            float spin = state.ageInTicks * 0.28F;
            this.orb.yRot = spin;
            this.orb.xRot = spin * 0.7F;
        }
    }
}
