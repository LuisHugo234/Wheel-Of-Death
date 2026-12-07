package com.luishugomod01.client.carcelero;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class CarceleroCadenasModel extends EntityModel<CarceleroCadenasRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "carcelero_cadenas"), "main");

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/carcelero_cadenas.png");

    private final ModelPart rootPart;
    private final ModelPart pelvis;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart weapon;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;

    public final KeyframeAnimation idleAnimation;
    public final KeyframeAnimation walkAnimation;
    public final KeyframeAnimation throwChainAnimation;
    public final KeyframeAnimation anvilSlamAnimation;
    public final KeyframeAnimation meleeAnimation;

    public CarceleroCadenasModel(ModelPart root) {
        super(root);
        this.rootPart = root.getChild("root");
        this.pelvis = this.rootPart.getChild("pelvis");
        this.torso = this.pelvis.getChild("torso");
        this.head = this.torso.getChild("head");
        this.rightArm = this.torso.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.weapon = this.rightForearm.getChild("weapon");
        this.leftArm = this.torso.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.rightLeg = this.pelvis.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftLeg = this.pelvis.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");

        this.idleAnimation = CarceleroCadenasAnimations.IDLE.bake(root);
        this.walkAnimation = CarceleroCadenasAnimations.WALK.bake(root);
        this.throwChainAnimation = CarceleroCadenasAnimations.THROW_CHAIN.bake(root);
        this.anvilSlamAnimation = CarceleroCadenasAnimations.ANVIL_SLAM.bake(root);
        this.meleeAnimation = CarceleroCadenasAnimations.MELEE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 3.5F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(24, 0).addBox(-2.5F, -2.0F, -3.5F, 5.0F, 2.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(34, 0).addBox(-5.2F, 0.2F, -3.5F, 3.0F, 3.8F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(34, 5).addBox(-1.5F, 0.2F, -3.6F, 3.0F, 4.2F, 1.1F, new CubeDeformation(0.0F))
                        .texOffs(34, 0).addBox(2.2F, 0.2F, -3.5F, 3.0F, 3.8F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 37).addBox(-4.5F, 0.5F, 2.5F, 9.0F, 3.0F, 0.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -17.0F, 0.0F));

        PartDefinition torso = pelvis.addOrReplaceChild("torso", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.8F, -3.0F, -2.7F, 9.6F, 4.2F, 5.4F, new CubeDeformation(0.0F))
                        .texOffs(0, 12).addBox(-4.1F, -12.6F, -2.3F, 8.2F, 10.1F, 4.6F, new CubeDeformation(0.0F))
                        .texOffs(0, 32).addBox(-6.0F, -14.0F, -3.6F, 12.0F, 2.8F, 7.2F, new CubeDeformation(0.0F))
                        .texOffs(0, 44).addBox(-6.2F, -8.5F, -3.6F, 12.4F, 2.0F, 7.2F, new CubeDeformation(0.0F))
                        .texOffs(0, 56).addBox(-5.8F, -3.5F, -3.4F, 11.6F, 2.5F, 6.8F, new CubeDeformation(0.0F))
                        .texOffs(44, 0).addBox(-5.5F, -13.0F, -3.9F, 1.7F, 11.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(52, 0).addBox(3.8F, -13.0F, -3.9F, 1.7F, 11.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(60, 0).addBox(-0.9F, -13.0F, -4.0F, 1.8F, 11.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(44, 16).addBox(-5.5F, -13.0F, 2.7F, 1.7F, 11.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(52, 16).addBox(3.8F, -13.0F, 2.7F, 1.7F, 11.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(68, 110).addBox(-3.0F, -11.2F, 2.3F, 6.0F, 8.7F, 2.7F, new CubeDeformation(0.0F))
                        .texOffs(84, 100).addBox(-4.5F, -13.2F, 3.6F, 9.0F, 3.7F, 2.4F, new CubeDeformation(0.0F))
                        .texOffs(84, 110).addBox(-4.2F, -4.2F, 3.5F, 8.4F, 2.7F, 2.3F, new CubeDeformation(0.0F))
                        .texOffs(106, 100).addBox(-3.4F, -10.8F, 5.1F, 1.0F, 7.8F, 1.1F, new CubeDeformation(0.0F))
                        .texOffs(122, 100).addBox(2.4F, -10.8F, 5.1F, 1.0F, 7.8F, 1.1F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        torso.addOrReplaceChild("vent_left", CubeListBuilder.create()
                        .texOffs(106, 112).addBox(-1.5F, -3.3F, -1.2F, 3.0F, 3.6F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.7F, -11.5F, 4.2F, -0.6109F, 0.0F, 0.2443F));

        torso.addOrReplaceChild("vent_right", CubeListBuilder.create()
                        .texOffs(106, 120).addBox(-1.5F, -3.3F, -1.2F, 3.0F, 3.6F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.7F, -11.5F, 4.2F, -0.6109F, 0.0F, -0.2443F));

        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.2F, -7.2F, -3.2F, 6.4F, 7.0F, 6.4F, new CubeDeformation(0.0F))
                        .texOffs(68, 14).addBox(-4.4F, -8.6F, -4.4F, 8.8F, 2.4F, 8.8F, new CubeDeformation(0.0F))
                        .texOffs(104, 26).addBox(-4.6F, -6.8F, -4.9F, 9.2F, 1.4F, 1.4F, new CubeDeformation(0.0F))
                        .texOffs(68, 28).addBox(-4.3F, -6.5F, 2.6F, 8.6F, 6.5F, 1.7F, new CubeDeformation(0.0F))
                        .texOffs(94, 0).addBox(2.8F, -6.5F, -4.2F, 1.5F, 6.5F, 7.2F, new CubeDeformation(0.05F))
                        .texOffs(94, 16).addBox(-4.3F, -6.5F, -4.2F, 1.5F, 6.5F, 7.2F, new CubeDeformation(0.05F))
                        .texOffs(110, 0).addBox(-2.2F, -6.4F, -4.5F, 1.2F, 6.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(110, 10).addBox(1.0F, -6.4F, -4.5F, 1.2F, 6.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(104, 22).addBox(-4.1F, -3.8F, -4.6F, 8.2F, 1.2F, 1.2F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        head.addOrReplaceChild("horn_left_base", CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-0.4F, -1.8F, -1.0F, 2.0F, 2.6F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.0F, -6.0F, 0.2F, -0.3840F, 0.0F, 0.5585F));

        head.addOrReplaceChild("horn_left_tip", CubeListBuilder.create()
                        .texOffs(116, 8).addBox(-0.4F, -2.7F, -0.4F, 1.2F, 3.0F, 1.2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.2F, -7.5F, 0.8F, -0.8029F, 0.0F, 0.2793F));

        head.addOrReplaceChild("horn_right_base", CubeListBuilder.create()
                        .texOffs(116, 16).addBox(-1.6F, -1.8F, -1.0F, 2.0F, 2.6F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, -6.0F, 0.2F, -0.3840F, 0.0F, -0.5585F));

        head.addOrReplaceChild("horn_right_tip", CubeListBuilder.create()
                        .texOffs(116, 24).addBox(-0.8F, -2.7F, -0.4F, 1.2F, 3.0F, 1.2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.2F, -7.5F, 0.8F, -0.8029F, 0.0F, -0.2793F));

        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-2.8F, -2.8F, -3.4F, 5.3F, 4.8F, 6.8F, new CubeDeformation(0.0F))
                        .texOffs(56, 112).addBox(-2.0F, -6.0F, -0.8F, 1.6F, 2.6F, 1.6F, new CubeDeformation(0.0F))
                        .texOffs(0, 80).addBox(-2.2F, 1.5F, -2.2F, 4.4F, 5.5F, 4.4F, new CubeDeformation(0.0F)),
                PartPose.offset(-8.0F, -12.0F, 0.0F));

        rightArm.addOrReplaceChild("right_pauldron_tier", CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-2.9F, -2.6F, -3.0F, 5.2F, 3.4F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-0.5F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                        .texOffs(18, 80).addBox(-2.4F, -0.2F, -2.5F, 4.8F, 6.7F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 7.0F, 0.0F));

        rightForearm.addOrReplaceChild("weapon", CubeListBuilder.create()
                        .texOffs(72, 80).addBox(-1.0F, -0.5F, -12.0F, 2.0F, 2.0F, 17.0F, new CubeDeformation(0.0F))
                        .texOffs(72, 100).addBox(-1.6F, -1.1F, 4.8F, 3.2F, 3.2F, 2.4F, new CubeDeformation(0.0F))
                        .texOffs(86, 42).addBox(-3.8F, -3.2F, -18.5F, 7.6F, 7.4F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(110, 78).addBox(-3.0F, -4.2F, -17.8F, 6.0F, 1.4F, 5.6F, new CubeDeformation(0.0F))
                        .texOffs(110, 89).addBox(-3.0F, 3.8F, -17.8F, 6.0F, 1.4F, 5.6F, new CubeDeformation(0.0F))
                        .texOffs(86, 60).addBox(-2.6F, -2.2F, -22.0F, 5.2F, 5.4F, 3.7F, new CubeDeformation(0.0F))
                        .texOffs(110, 42).addBox(-1.5F, -6.0F, -16.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(110, 42).addBox(-0.8F, -8.0F, -15.8F, 1.6F, 2.2F, 1.6F, new CubeDeformation(0.0F))
                        .texOffs(110, 52).addBox(-1.5F, 4.0F, -16.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(110, 52).addBox(-0.8F, 6.8F, -15.8F, 1.6F, 2.2F, 1.6F, new CubeDeformation(0.0F))
                        .texOffs(110, 62).addBox(-5.4F, -1.0F, -16.5F, 1.8F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(110, 70).addBox(3.6F, -1.0F, -16.5F, 1.8F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 7.0F, -1.0F));

        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(28, 68).addBox(-2.5F, -2.8F, -3.4F, 5.3F, 4.8F, 6.8F, new CubeDeformation(0.0F))
                        .texOffs(56, 112).addBox(0.4F, -6.0F, -0.8F, 1.6F, 2.6F, 1.6F, new CubeDeformation(0.0F))
                        .texOffs(36, 80).addBox(-2.2F, 1.5F, -2.2F, 4.4F, 5.5F, 4.4F, new CubeDeformation(0.0F)),
                PartPose.offset(8.0F, -12.0F, 0.0F));

        leftArm.addOrReplaceChild("left_pauldron_tier", CubeListBuilder.create()
                        .texOffs(28, 68).addBox(-2.3F, -2.6F, -3.0F, 5.2F, 3.4F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.5F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                        .texOffs(54, 80).addBox(-2.4F, -0.2F, -2.5F, 4.8F, 6.7F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(56, 68).addBox(-2.7F, 1.0F, -2.8F, 5.4F, 1.2F, 5.6F, new CubeDeformation(0.0F))
                        .texOffs(56, 68).addBox(-2.7F, 2.8F, -2.8F, 5.4F, 1.2F, 5.6F, new CubeDeformation(0.0F))
                        .texOffs(56, 68).addBox(-2.8F, 4.8F, -2.9F, 5.6F, 1.9F, 5.8F, new CubeDeformation(0.0F))
                        .texOffs(78, 68).addBox(-0.9F, 6.5F, -0.5F, 1.8F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(78, 68).addBox(-0.5F, 8.1F, -0.9F, 1.0F, 2.0F, 1.8F, new CubeDeformation(0.0F))
                        .texOffs(78, 68).addBox(-0.9F, 9.7F, -0.5F, 1.8F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(78, 68).addBox(-0.5F, 11.3F, -0.9F, 1.0F, 2.0F, 1.8F, new CubeDeformation(0.0F))
                        .texOffs(56, 68).addBox(-1.1F, 12.9F, -1.1F, 2.2F, 1.4F, 2.2F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 7.0F, 0.0F));

        PartDefinition rightLeg = pelvis.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-2.2F, -0.2F, -2.5F, 4.4F, 8.2F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-3.0F, 0.0F, 0.0F));

        rightLeg.addOrReplaceChild("right_shin", CubeListBuilder.create()
                        .texOffs(20, 96).addBox(-2.4F, -0.2F, -2.7F, 4.8F, 6.7F, 5.4F, new CubeDeformation(0.0F))
                        .texOffs(56, 112).addBox(-1.6F, -1.6F, -3.4F, 3.2F, 3.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(0, 112).addBox(-2.7F, 5.2F, -3.2F, 5.4F, 1.4F, 6.3F, new CubeDeformation(0.0F))
                        .texOffs(0, 112).addBox(-2.6F, 6.2F, -3.8F, 5.2F, 2.8F, 6.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        PartDefinition leftLeg = pelvis.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-2.2F, -0.2F, -2.5F, 4.4F, 8.2F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.0F, 0.0F, 0.0F));

        leftLeg.addOrReplaceChild("left_shin", CubeListBuilder.create()
                        .texOffs(20, 96).addBox(-2.4F, -0.2F, -2.7F, 4.8F, 6.7F, 5.4F, new CubeDeformation(0.0F))
                        .texOffs(56, 112).addBox(-1.6F, -1.6F, -3.4F, 3.2F, 3.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(30, 112).addBox(-2.7F, 5.2F, -3.2F, 5.4F, 1.4F, 6.3F, new CubeDeformation(0.0F))
                        .texOffs(0, 112).addBox(-2.6F, 6.2F, -3.8F, 5.2F, 2.8F, 6.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(CarceleroCadenasRenderState state) {
        super.setupAnim(state);
        this.resetPose();
        this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.0F, 2.5F);
        this.throwChainAnimation.apply(state.throwChainAnimationState, state.ageInTicks);
        this.anvilSlamAnimation.apply(state.anvilSlamAnimationState, state.ageInTicks);
        this.meleeAnimation.apply(state.meleeAnimationState, state.ageInTicks);
        this.head.yRot += state.yRot * ((float) Math.PI / 180.0F) * 0.5F;
        this.head.xRot += state.xRot * ((float) Math.PI / 180.0F) * 0.5F;
    }

    public void translateToWeapon(PoseStack poseStack) {
        this.rootPart.translateAndRotate(poseStack);
        this.pelvis.translateAndRotate(poseStack);
        this.torso.translateAndRotate(poseStack);
        this.rightArm.translateAndRotate(poseStack);
        this.rightForearm.translateAndRotate(poseStack);
        this.weapon.translateAndRotate(poseStack);
    }
}
