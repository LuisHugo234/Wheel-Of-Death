package com.luishugomod01.client.bleaze;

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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BleazeModel extends EntityModel<BleazeRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "bleaze"), "main");

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/bleaze.png");

    public static final Identifier EYES_TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/bleaze_eyes.png");

    public static final Identifier CHARGE_GLOW_TEXTURE = Identifier.fromNamespaceAndPath(
            "ruleta_hardcore", "textures/entity/bleaze_charge_glow.png");

    private final ModelPart rootPart;
    private final ModelPart windBottom;
    private final ModelPart windMid;
    private final ModelPart windTop;
    private final ModelPart corePillar;
    private final ModelPart rodsUpper;
    private final ModelPart rodsLower;
    private final ModelPart head;

    public final KeyframeAnimation idleAnimation;
    public final KeyframeAnimation chargeAnimation;

    public BleazeModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
        this.rootPart = root.getChild("root");
        this.windBottom = this.rootPart.getChild("wind_bottom");
        this.windMid = this.rootPart.getChild("wind_mid");
        this.windTop = this.rootPart.getChild("wind_top");
        this.corePillar = this.rootPart.getChild("core_pillar");
        this.rodsUpper = this.rootPart.getChild("rods_upper");
        this.rodsLower = this.rootPart.getChild("rods_lower");
        this.head = this.rootPart.getChild("head");

        this.idleAnimation = BleazeAnimations.IDLE.bake(root);
        this.chargeAnimation = BleazeAnimations.CHARGE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("wind_bottom", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.25F, -2.25F, -2.25F, 4.5F, 4.5F, 4.5F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.5F, 0.0F));

        root.addOrReplaceChild("wind_mid", CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-4.0F, -2.5F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -9.25F, 0.0F));

        root.addOrReplaceChild("wind_top", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-5.5F, -2.5F, -5.5F, 11.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.25F, 0.0F));

        root.addOrReplaceChild("core_pillar", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        root.addOrReplaceChild("rods_upper", CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-0.75F, -3.75F, 6.45F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F))
                        .texOffs(44, 0).addBox(5.49F, -3.75F, -4.35F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F))
                        .texOffs(44, 0).addBox(-6.99F, -3.75F, -4.35F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.75F, 0.0F));

        root.addOrReplaceChild("rods_lower", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(3.93F, -3.75F, 1.95F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F))
                        .texOffs(52, 0).addBox(-0.75F, -3.75F, -6.15F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F))
                        .texOffs(52, 0).addBox(-5.43F, -3.75F, 1.95F, 1.5F, 7.5F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -8.75F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -18.5F, 0.0F));

        head.addOrReplaceChild("brow_right", CubeListBuilder.create()
                        .texOffs(32, 13).addBox(-2.0F, -0.4F, -0.5F, 4.0F, 0.8F, 0.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, -4.5F, -4.1F, 0.0F, 0.0F, 0.18F));

        head.addOrReplaceChild("brow_left", CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-2.0F, -0.4F, -0.5F, 4.0F, 0.8F, 0.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, -4.5F, -4.1F, 0.0F, 0.0F, -0.18F));

        PartDefinition hornRightBase = head.addOrReplaceChild("horn_right_base", CubeListBuilder.create()
                        .texOffs(44, 12).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.5F, -6.5F, -0.5F, 0.2618F, -0.5585F, -0.1745F));

        PartDefinition hornRightMid = hornRightBase.addOrReplaceChild("horn_right_mid", CubeListBuilder.create()
                        .texOffs(44, 20).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.1F, -0.1396F, -0.2967F, -0.0873F));

        PartDefinition hornRightCurve = hornRightMid.addOrReplaceChild("horn_right_curve", CubeListBuilder.create()
                        .texOffs(44, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.1F, -0.5760F, 0.2793F, 0.1047F));

        hornRightCurve.addOrReplaceChild("horn_right_tip", CubeListBuilder.create()
                        .texOffs(44, 35).addBox(-0.65F, -0.65F, 0.0F, 1.3F, 1.3F, 2.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.9F, -0.6807F, 0.4538F, 0.1222F));

        PartDefinition hornLeftBase = head.addOrReplaceChild("horn_left_base", CubeListBuilder.create()
                        .texOffs(44, 12).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.5F, -6.5F, -0.5F, 0.2618F, 0.5585F, 0.1745F));

        PartDefinition hornLeftMid = hornLeftBase.addOrReplaceChild("horn_left_mid", CubeListBuilder.create()
                        .texOffs(44, 20).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.1F, -0.1396F, 0.2967F, 0.0873F));

        PartDefinition hornLeftCurve = hornLeftMid.addOrReplaceChild("horn_left_curve", CubeListBuilder.create()
                        .texOffs(44, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.1F, -0.5760F, -0.2793F, -0.1047F));

        hornLeftCurve.addOrReplaceChild("horn_left_tip", CubeListBuilder.create()
                        .texOffs(44, 35).addBox(-0.65F, -0.65F, 0.0F, 1.3F, 1.3F, 2.8F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.9F, -0.6807F, -0.4538F, -0.1222F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(BleazeRenderState state) {
        super.setupAnim(state);
        this.resetPose();
        this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        this.chargeAnimation.apply(state.chargeAnimationState, state.ageInTicks);

        float t = state.ageInTicks;
        this.windTop.yRot = t * 0.14F;
        this.windMid.yRot = -t * 0.20F;
        this.windBottom.yRot = t * 0.27F;

        float charge = state.isCharging ? Mth.clamp(state.chargeProgress, 0.0F, 1.0F) : 0.0F;
        float rodSpeed = state.isCharging ? (0.06F + 0.28F * charge) : 0.055F;

        this.rodsUpper.yRot = t * rodSpeed;
        this.rodsUpper.xRot = charge * 0.26F;
        this.rodsUpper.z = -charge * 1.2F;

        this.rodsLower.yRot = -t * (rodSpeed * 1.15F);
        this.rodsLower.xRot = charge * 0.20F;
        this.rodsLower.z = -charge * 0.9F;

        this.head.yRot += state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot += state.xRot * ((float) Math.PI / 180.0F);
    }
}
