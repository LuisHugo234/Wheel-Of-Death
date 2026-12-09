package com.luishugomod01.client.parasito;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class ParasitoSculkModel extends EntityModel<ParasitoSculkRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath("ruleta_hardcore", "parasito_sculk"), "main");
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/parasito_sculk.png");
    public static final Identifier EYES_TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/parasito_sculk_eyes.png");

    private final ModelPart bodyFront;
    private final ModelPart bodyMid;
    private final ModelPart bodyRear;
    private final ModelPart tailTip;
    private final ModelPart head;
    private final ModelPart leftTendril;
    private final ModelPart rightTendril;
    private final ModelPart leftJawUpper;
    private final ModelPart rightJawUpper;
    private final ModelPart leftJawLower;
    private final ModelPart rightJawLower;
    private final ModelPart leftLeg1;
    private final ModelPart leftLeg1Lower;
    private final ModelPart rightLeg1;
    private final ModelPart rightLeg1Lower;
    private final ModelPart leftLeg2;
    private final ModelPart leftLeg2Lower;
    private final ModelPart rightLeg2;
    private final ModelPart rightLeg2Lower;
    private final ModelPart leftLeg3;
    private final ModelPart leftLeg3Lower;
    private final ModelPart rightLeg3;
    private final ModelPart rightLeg3Lower;

    public ParasitoSculkModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.bodyFront = root.getChild("body_front");
        this.leftTendril = this.bodyFront.getChild("left_tendril");
        this.rightTendril = this.bodyFront.getChild("right_tendril");
        this.head = this.bodyFront.getChild("head");
        this.leftJawUpper = this.head.getChild("left_jaw_upper");
        this.rightJawUpper = this.head.getChild("right_jaw_upper");
        this.leftJawLower = this.head.getChild("left_jaw_lower");
        this.rightJawLower = this.head.getChild("right_jaw_lower");
        this.leftLeg1 = this.bodyFront.getChild("left_leg_1");
        this.leftLeg1Lower = this.leftLeg1.getChild("left_leg_1_lower");
        this.rightLeg1 = this.bodyFront.getChild("right_leg_1");
        this.rightLeg1Lower = this.rightLeg1.getChild("right_leg_1_lower");
        this.leftLeg2 = this.bodyFront.getChild("left_leg_2");
        this.leftLeg2Lower = this.leftLeg2.getChild("left_leg_2_lower");
        this.rightLeg2 = this.bodyFront.getChild("right_leg_2");
        this.rightLeg2Lower = this.rightLeg2.getChild("right_leg_2_lower");
        this.bodyMid = this.bodyFront.getChild("body_mid");
        this.leftLeg3 = this.bodyMid.getChild("left_leg_3");
        this.leftLeg3Lower = this.leftLeg3.getChild("left_leg_3_lower");
        this.rightLeg3 = this.bodyMid.getChild("right_leg_3");
        this.rightLeg3Lower = this.rightLeg3.getChild("right_leg_3_lower");
        this.bodyRear = this.bodyMid.getChild("body_rear");
        this.tailTip = this.bodyRear.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bodyFront = partdefinition.addOrReplaceChild("body_front", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                        .texOffs(30, 11).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 20.0F, -1.0F));

        bodyFront.addOrReplaceChild("left_tendril", CubeListBuilder.create()
                        .texOffs(52, 11).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -3.0F, 0.0F, 0.4363F, 0.0F, -0.2618F));

        bodyFront.addOrReplaceChild("right_tendril", CubeListBuilder.create()
                        .texOffs(52, 11).addBox(0.0F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -3.0F, 0.0F, 0.4363F, 0.0F, 0.2618F));

        PartDefinition head = bodyFront.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, -3.0F));

        head.addOrReplaceChild("left_jaw_upper", CubeListBuilder.create()
                        .texOffs(57, 11).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, -1.0F, -4.0F, -0.2618F, -0.3142F, 0.0F));

        head.addOrReplaceChild("right_jaw_upper", CubeListBuilder.create()
                        .texOffs(57, 11).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.5F, -1.0F, -4.0F, -0.2618F, 0.3142F, 0.0F));

        head.addOrReplaceChild("left_jaw_lower", CubeListBuilder.create()
                        .texOffs(57, 11).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 1.0F, -4.0F, 0.2618F, -0.3142F, 0.0F));

        head.addOrReplaceChild("right_jaw_lower", CubeListBuilder.create()
                        .texOffs(57, 11).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.5F, 1.0F, -4.0F, 0.2618F, 0.3142F, 0.0F));

        PartDefinition leftLeg1 = bodyFront.addOrReplaceChild("left_leg_1", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-3.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(-3.0F, 0.5F, -2.0F));
        leftLeg1.addOrReplaceChild("left_leg_1_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(-1.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(-3.0F, 0.0F, 0.0F));

        PartDefinition rightLeg1 = bodyFront.addOrReplaceChild("right_leg_1", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(0.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(3.0F, 0.5F, -2.0F));
        rightLeg1.addOrReplaceChild("right_leg_1_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(0.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(3.0F, 0.0F, 0.0F));

        PartDefinition leftLeg2 = bodyFront.addOrReplaceChild("left_leg_2", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-3.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(-3.0F, 0.5F, 1.0F));
        leftLeg2.addOrReplaceChild("left_leg_2_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(-1.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(-3.0F, 0.0F, 0.0F));

        PartDefinition rightLeg2 = bodyFront.addOrReplaceChild("right_leg_2", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(0.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(3.0F, 0.5F, 1.0F));
        rightLeg2.addOrReplaceChild("right_leg_2_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(0.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(3.0F, 0.0F, 0.0F));

        PartDefinition bodyMid = bodyFront.addOrReplaceChild("body_mid", CubeListBuilder.create()
                        .texOffs(25, 0).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 3.0F));

        PartDefinition leftLeg3 = bodyMid.addOrReplaceChild("left_leg_3", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-3.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(-2.5F, 0.5F, 2.0F));
        leftLeg3.addOrReplaceChild("left_leg_3_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(-1.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(-3.0F, 0.0F, 0.0F));

        PartDefinition rightLeg3 = bodyMid.addOrReplaceChild("right_leg_3", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(0.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(2.5F, 0.5F, 2.0F));
        rightLeg3.addOrReplaceChild("right_leg_3_lower", CubeListBuilder.create()
                        .texOffs(47, 11).addBox(0.0F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(3.0F, 0.0F, 0.0F));

        PartDefinition bodyRear = bodyMid.addOrReplaceChild("body_rear", CubeListBuilder.create()
                        .texOffs(0, 11).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 5.0F));

        bodyRear.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                        .texOffs(17, 11).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 4.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(ParasitoSculkRenderState state) {
        super.setupAnim(state);
        this.resetPose();
        ParasitoSculkAnimations.apply(
                state,
                this.bodyFront,
                this.bodyMid,
                this.bodyRear,
                this.tailTip,
                this.head,
                this.leftTendril,
                this.rightTendril,
                this.leftJawUpper,
                this.rightJawUpper,
                this.leftJawLower,
                this.rightJawLower,
                this.leftLeg1,
                this.leftLeg1Lower,
                this.rightLeg1,
                this.rightLeg1Lower,
                this.leftLeg2,
                this.leftLeg2Lower,
                this.rightLeg2,
                this.rightLeg2Lower,
                this.leftLeg3,
                this.leftLeg3Lower,
                this.rightLeg3,
                this.rightLeg3Lower
        );
    }
}
