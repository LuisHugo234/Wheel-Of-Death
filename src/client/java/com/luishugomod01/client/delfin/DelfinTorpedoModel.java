package com.luishugomod01.client.delfin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class DelfinTorpedoModel extends EntityModel<DelfinTorpedoRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "delfin_torpedo"), "main");

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/delfin_torpedo.png");

    public static final Identifier EYES_TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/delfin_torpedo_eyes.png");

    public static final Identifier ARMED_GLOW_TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/delfin_torpedo_armed_glow.png");

    private final ModelPart rootPart;
    private final ModelPart body;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart tailBase;
    private final ModelPart tailTip;
    private final ModelPart propeller;

    public DelfinTorpedoModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.rootPart = root.getChild("root");
        this.body = this.rootPart.getChild("body");
        this.leftFin = this.body.getChild("left_fin");
        this.rightFin = this.body.getChild("right_fin");
        this.tailBase = this.body.getChild("tail_base");
        this.tailTip = this.tailBase.getChild("tail_tip");
        this.propeller = this.tailTip.getChild("propeller");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -3.7F, -5.0F, 8.0F, 7.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.8F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, -5.0F));

        head.addOrReplaceChild("snout_warhead", CubeListBuilder.create()
                        .texOffs(26, 19).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 25).addBox(-2.0F, -1.5F, -5.0F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 25).addBox(-1.0F, -1.0F, -6.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.8F, -6.0F));

        body.addOrReplaceChild("dorsal_fin", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(50, 0).addBox(-0.5F, -5.5F, 1.2F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, -0.6109F, 0.0F, 0.0F));

        body.addOrReplaceChild("left_fin", CubeListBuilder.create()
                        .texOffs(40, 8).addBox(0.0F, -0.5F, -1.5F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.0F, 2.0F, -2.0F, 0.0F, -0.5236F, 0.3840F));

        body.addOrReplaceChild("right_fin", CubeListBuilder.create()
                        .texOffs(40, 8).addBox(-6.0F, -0.5F, -1.5F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, 2.0F, -2.0F, 0.0F, 0.5236F, -0.3840F));

        PartDefinition tailBase = body.addOrReplaceChild("tail_base", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.2F, 7.0F));

        PartDefinition tailTip = tailBase.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.2F, 5.5F));

        tailTip.addOrReplaceChild("tail_fluke", CubeListBuilder.create()
                        .texOffs(16, 41).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.2F, 4.0F));

        tailTip.addOrReplaceChild("propeller", CubeListBuilder.create()
                        .texOffs(40, 13).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(48, 13).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 18).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.2F, 7.1F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(DelfinTorpedoRenderState state) {
        super.setupAnim(state);
        this.resetPose();
        DelfinTorpedoAnimations.apply(
                state,
                this.body,
                this.tailBase,
                this.tailTip,
                this.leftFin,
                this.rightFin,
                this.propeller
        );
    }
}
