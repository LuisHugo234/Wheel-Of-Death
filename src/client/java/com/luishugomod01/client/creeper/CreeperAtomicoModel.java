package com.luishugomod01.client.creeper;

import com.luishugomod01.client.CreeperRenderStateAccessor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class CreeperAtomicoModel extends EntityModel<CreeperRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "creeper_atomico"), "main");

    private final ModelPart body;
    private final ModelPart reactorCore;
    private final ModelPart head;
    private final ModelPart brainL;
    private final ModelPart brainR;
    private final ModelPart brainCrest;
    private final ModelPart legFl;
    private final ModelPart legFr;
    private final ModelPart legBl;
    private final ModelPart legBr;

    public CreeperAtomicoModel(ModelPart root) {
        super(root);
        ModelPart rootPart = root.getChild("root");
        this.body = rootPart.getChild("body");
        this.reactorCore = this.body.getChild("reactor_core");
        this.head = this.body.getChild("head");
        this.brainL = this.head.getChild("brain_l");
        this.brainR = this.head.getChild("brain_r");
        this.brainCrest = this.head.getChild("brain_crest");
        this.legFl = this.body.getChild("leg_fl");
        this.legFr = this.body.getChild("leg_fr");
        this.legBl = this.body.getChild("leg_bl");
        this.legBr = this.body.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -5.8F, -1.6F, 7.0F, 11.6F, 3.6F, new CubeDeformation(0.0F))
                .texOffs(24, 0).addBox(-4.3F, -4.2F, -2.5F, 2.3F, 8.2F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(24, 0).addBox(2.0F, -4.2F, -2.5F, 2.3F, 8.2F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(42, 0).addBox(-4.5F, -6.2F, -2.6F, 9.0F, 2.6F, 5.2F, new CubeDeformation(0.0F))
                .texOffs(72, 0).addBox(-4.2F, 3.4F, -2.3F, 8.4F, 2.6F, 4.6F, new CubeDeformation(0.0F))
                .texOffs(100, 0).addBox(-3.2F, -4.4F, 1.8F, 6.4F, 8.8F, 2.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("reactor_core", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-2.0F, -2.0F, -0.6F, 4.0F, 4.0F, 1.2F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.2F, -1.9F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(34, 22).addBox(-4.4F, -8.3F, -4.5F, 8.8F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(58, 22).addBox(-5.2F, -6.8F, -1.5F, 1.2F, 4.5F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(58, 22).addBox(4.0F, -6.8F, -1.5F, 1.2F, 4.5F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(70, 22).addBox(-4.3F, -9.0F, -4.3F, 8.6F, 1.6F, 8.6F, new CubeDeformation(0.0F))
                .texOffs(84, 42).addBox(-3.6F, -11.6F, -4.3F, 3.0F, 2.6F, 2.6F, new CubeDeformation(0.0F))
                .texOffs(84, 42).addBox(0.6F, -11.6F, -4.3F, 3.0F, 2.6F, 2.6F, new CubeDeformation(0.0F))
                .texOffs(84, 42).addBox(-3.6F, -11.6F, 1.7F, 3.0F, 2.6F, 2.6F, new CubeDeformation(0.0F))
                .texOffs(84, 42).addBox(0.6F, -11.6F, 1.7F, 3.0F, 2.6F, 2.6F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        head.addOrReplaceChild("brain_l", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-4.1F, -13.3F, -4.0F, 3.9F, 4.5F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("brain_r", CubeListBuilder.create()
                .texOffs(28, 42).addBox(0.2F, -13.3F, -4.0F, 3.9F, 4.5F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("brain_crest", CubeListBuilder.create()
                .texOffs(56, 42).addBox(-2.0F, -13.8F, -3.2F, 4.0F, 4.0F, 6.4F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 6.0F, -4.0F));
        body.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(18, 62).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.0F, 6.0F, -4.0F));
        body.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(36, 62).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 6.0F, 4.0F));
        body.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(54, 62).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.0F, 6.0F, 4.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setupAnim(CreeperRenderState state) {
        super.setupAnim(state);
        float age = (state instanceof CreeperRenderStateAccessor acc && acc.ruleta$getAgeInTicks() > 0.0F)
                ? acc.ruleta$getAgeInTicks()
                : state.ageInTicks;

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        float pulseA = 1.0F + 0.042F * Mth.sin(age * 0.28F);
        float pulseB = 1.0F + 0.036F * Mth.cos(age * 0.28F);
        this.brainL.xScale = pulseA;
        this.brainL.yScale = pulseB;
        this.brainR.xScale = pulseA;
        this.brainR.yScale = pulseB;
        this.brainCrest.yScale = 1.0F + 0.045F * Mth.sin(age * 0.32F);

        this.reactorCore.zRot = age * 0.07F;

        float legSwing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
        this.legFl.xRot = legSwing;
        this.legBr.xRot = legSwing;
        this.legFr.xRot = -legSwing;
        this.legBl.xRot = -legSwing;
    }
}
