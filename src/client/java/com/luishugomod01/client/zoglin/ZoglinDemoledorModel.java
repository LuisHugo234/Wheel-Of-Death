package com.luishugomod01.client.zoglin;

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

public class ZoglinDemoledorModel extends EntityModel<ZoglinDemoledorRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath("ruleta_hardcore", "zoglin_demoledor"), "main");
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/zoglin_demoledor.png");
    public static final Identifier EYES_TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/zoglin_demoledor_eyes.png");

    final ModelPart body;
    final ModelPart tail;
    final ModelPart head;
    final ModelPart leftEar;
    final ModelPart rightEar;
    final ModelPart frontLeftLeg;
    final ModelPart frontRightLeg;
    final ModelPart backLeftLeg;
    final ModelPart backRightLeg;

    public ZoglinDemoledorModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.head = this.body.getChild("head");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition root = meshdefinition.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9.0F, -9.0F, -12.0F, 18.0F, 14.0F, 24.0F)
                        .texOffs(9, 95).addBox(-7.0F, -10.0F, -12.0F, 14.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        body.addOrReplaceChild("armor_left_shoulder",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(0.0F, -3.0F, -5.0F, 2.0F, 6.0F, 10.0F)
                        .texOffs(92, 66).addBox(0.0F, 3.0F, -4.0F, 1.0F, 3.0F, 8.0F),
                PartPose.offset(9.0F, -5.0F, -6.0F));
        body.addOrReplaceChild("armor_right_shoulder",
                CubeListBuilder.create()
                        .texOffs(25, 66).addBox(-2.0F, -3.0F, -5.0F, 2.0F, 6.0F, 10.0F)
                        .texOffs(0, 83).addBox(-1.0F, 3.0F, -4.0F, 1.0F, 3.0F, 8.0F),
                PartPose.offset(-9.0F, -5.0F, -6.0F));
        body.addOrReplaceChild("crest_1",
                CubeListBuilder.create()
                        .texOffs(19, 83).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, -9.0F, -0.3840F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("crest_2",
                CubeListBuilder.create()
                        .texOffs(112, 83).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, -4.0F, -0.3491F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("crest_3",
                CubeListBuilder.create()
                        .texOffs(76, 95).addBox(-1.0F, -4.0F, -2.0F, 2.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.3142F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("crest_4",
                CubeListBuilder.create()
                        .texOffs(72, 105).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 6.0F, -0.2793F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("crest_5",
                CubeListBuilder.create()
                        .texOffs(81, 105).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 10.0F, -0.2618F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 12.0F, -0.4363F, 0.0000F, 0.0000F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 39).addBox(-8.0F, -6.0F, -14.0F, 16.0F, 12.0F, 14.0F)
                        .texOffs(75, 83).addBox(-7.0F, 1.0F, -18.0F, 14.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -11.0F, 0.4887F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("head_ram_plate",
                CubeListBuilder.create()
                        .texOffs(30, 83).addBox(-8.0F, -3.0F, -3.0F, 16.0F, 3.0F, 6.0F)
                        .texOffs(45, 105).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 1.0F, 5.0F),
                PartPose.offset(0.0F, -5.0F, -12.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(87, 95).addBox(0.0F, 0.0F, -3.0F, 8.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(8.0F, -3.0F, -5.0F, 0.0000F, 0.0000F, 0.6500F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-8.0F, 0.0F, -3.0F, 8.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-8.0F, -3.0F, -5.0F, 0.0000F, 0.0000F, -0.6500F));
        PartDefinition leftTusk = head.addOrReplaceChild("left_tusk",
                CubeListBuilder.create()
                        .texOffs(50, 95).addBox(-1.0F, -4.0F, -2.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(7.0F, 4.0F, -16.0F, 0.6109F, 0.0000F, -0.2443F));
        leftTusk.addOrReplaceChild("left_tusk_tip",
                CubeListBuilder.create()
                        .texOffs(27, 105).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.4887F, 0.0000F, -0.1745F));
        PartDefinition rightTusk = head.addOrReplaceChild("right_tusk",
                CubeListBuilder.create()
                        .texOffs(63, 95).addBox(-2.0F, -4.0F, -2.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-7.0F, 4.0F, -16.0F, 0.6109F, 0.0000F, 0.2443F));
        rightTusk.addOrReplaceChild("right_tusk_tip",
                CubeListBuilder.create()
                        .texOffs(36, 105).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.4887F, 0.0000F, 0.1745F));
        root.addOrReplaceChild("front_left_leg",
                CubeListBuilder.create()
                        .texOffs(61, 39).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offset(6.0F, 12.0F, -8.0F));
        root.addOrReplaceChild("front_right_leg",
                CubeListBuilder.create()
                        .texOffs(86, 39).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offset(-6.0F, 12.0F, -8.0F));
        root.addOrReplaceChild("back_left_leg",
                CubeListBuilder.create()
                        .texOffs(50, 66).addBox(-2.0F, 0.0F, -3.0F, 5.0F, 11.0F, 5.0F),
                PartPose.offset(6.0F, 13.0F, 8.0F));
        root.addOrReplaceChild("back_right_leg",
                CubeListBuilder.create()
                        .texOffs(71, 66).addBox(-3.0F, 0.0F, -3.0F, 5.0F, 11.0F, 5.0F),
                PartPose.offset(-6.0F, 13.0F, 8.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(ZoglinDemoledorRenderState state) {
        super.setupAnim(state);
        ZoglinDemoledorAnimations.apply(this, state);
    }
}
