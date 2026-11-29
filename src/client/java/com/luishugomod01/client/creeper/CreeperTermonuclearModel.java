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

public class CreeperTermonuclearModel extends EntityModel<CreeperRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "creeper_termonuclear"), "main");

    public static final Identifier GLOW_TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_termonuclear_glow.png");

    private final ModelPart body;
    private final ModelPart atomicCore;
    private final ModelPart reactorRotor;
    private final ModelPart chestDoorL;
    private final ModelPart chestDoorR;
    private final ModelPart shoulderL;
    private final ModelPart shoulderR;
    private final ModelPart bombTail;
    private final ModelPart finTop;
    private final ModelPart finBot;
    private final ModelPart finLeft;
    private final ModelPart finRight;
    private final ModelPart head;
    private final ModelPart detonator;
    private final ModelPart legFl;
    private final ModelPart legFr;
    private final ModelPart legBl;
    private final ModelPart legBr;

    public CreeperTermonuclearModel(ModelPart root) {
        super(root);
        ModelPart rootPart = root.getChild("root");
        this.body = rootPart.getChild("body");
        this.atomicCore = this.body.getChild("atomic_core");
        this.reactorRotor = this.body.getChild("reactor_rotor");
        this.chestDoorL = this.body.getChild("chest_door_l");
        this.chestDoorR = this.body.getChild("chest_door_r");
        this.shoulderL = this.body.getChild("shoulder_l");
        this.shoulderR = this.body.getChild("shoulder_r");
        this.bombTail = this.body.getChild("bomb_tail");
        this.finTop = this.bombTail.getChild("fin_top");
        this.finBot = this.bombTail.getChild("fin_bot");
        this.finLeft = this.bombTail.getChild("fin_left");
        this.finRight = this.bombTail.getChild("fin_right");
        this.head = this.body.getChild("head");
        this.detonator = this.head.getChild("detonator");
        this.legFl = this.body.getChild("leg_fl");
        this.legFr = this.body.getChild("leg_fr");
        this.legBl = this.body.getChild("leg_bl");
        this.legBr = this.body.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-5.00F, -3.50F, 1.00F, 10.00F, 7.00F, 4.00F, new CubeDeformation(0.00F))
                .texOffs(79, 0).addBox(-6.00F, -3.50F, -3.00F, 2.00F, 7.00F, 6.00F, new CubeDeformation(0.00F))
                .texOffs(96, 0).addBox(4.00F, -3.50F, -3.00F, 2.00F, 7.00F, 6.00F, new CubeDeformation(0.00F))
                .texOffs(113, 0).addBox(-6.00F, -6.50F, -4.00F, 12.00F, 3.00F, 8.00F, new CubeDeformation(0.00F))
                .texOffs(154, 0).addBox(-6.00F, 3.50F, -4.00F, 12.00F, 3.00F, 8.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, -12.50F, 0.00F));
        body.addOrReplaceChild("atomic_core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.00F, -3.50F, -2.50F, 6.00F, 7.00F, 5.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, 0.00F, -0.50F));
        body.addOrReplaceChild("reactor_rotor", CubeListBuilder.create()
                .texOffs(23, 0).addBox(-3.00F, -0.50F, -0.50F, 6.00F, 1.00F, 1.00F, new CubeDeformation(0.00F))
                .texOffs(38, 0).addBox(-0.50F, -3.00F, -0.50F, 1.00F, 6.00F, 1.00F, new CubeDeformation(0.00F))
                .texOffs(43, 0).addBox(-1.00F, -1.00F, -0.70F, 2.00F, 2.00F, 1.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, 0.00F, -2.90F));
        body.addOrReplaceChild("chest_door_l", CubeListBuilder.create()
                .texOffs(195, 0).addBox(0.00F, -3.50F, -0.50F, 4.00F, 7.00F, 1.00F, new CubeDeformation(0.00F)), PartPose.offset(-5.00F, 0.00F, -4.00F));
        body.addOrReplaceChild("chest_door_r", CubeListBuilder.create()
                .texOffs(206, 0).addBox(-4.00F, -3.50F, -0.50F, 4.00F, 7.00F, 1.00F, new CubeDeformation(0.00F)), PartPose.offset(5.00F, 0.00F, -4.00F));
        body.addOrReplaceChild("shoulder_l", CubeListBuilder.create()
                .texOffs(217, 0).addBox(-2.00F, -1.50F, -3.00F, 2.00F, 3.00F, 6.00F, new CubeDeformation(0.00F)), PartPose.offset(-6.00F, -4.00F, 0.00F));
        body.addOrReplaceChild("shoulder_r", CubeListBuilder.create()
                .texOffs(234, 0).addBox(0.00F, -1.50F, -3.00F, 2.00F, 3.00F, 6.00F, new CubeDeformation(0.00F)), PartPose.offset(6.00F, -4.00F, 0.00F));
        PartDefinition bomb_tail = body.addOrReplaceChild("bomb_tail", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-3.00F, -3.00F, 0.00F, 6.00F, 6.00F, 3.00F, new CubeDeformation(0.00F))
                .texOffs(19, 14).addBox(-4.00F, -2.50F, 2.00F, 8.00F, 5.00F, 3.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, 0.00F, 5.00F));
        bomb_tail.addOrReplaceChild("fin_top", CubeListBuilder.create()
                .texOffs(42, 14).addBox(-0.50F, -6.00F, -1.50F, 1.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, -2.50F, 1.50F));
        bomb_tail.addOrReplaceChild("fin_bot", CubeListBuilder.create()
                .texOffs(53, 14).addBox(-0.50F, 0.00F, -1.50F, 1.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, 2.50F, 1.50F));
        bomb_tail.addOrReplaceChild("fin_left", CubeListBuilder.create()
                .texOffs(64, 14).addBox(-6.00F, -0.50F, -1.50F, 6.00F, 1.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(-3.00F, 0.00F, 1.50F));
        bomb_tail.addOrReplaceChild("fin_right", CubeListBuilder.create()
                .texOffs(85, 14).addBox(0.00F, -0.50F, -1.50F, 6.00F, 1.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(3.00F, 0.00F, 1.50F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(106, 14).addBox(-4.00F, -8.00F, -4.00F, 8.00F, 8.00F, 8.00F, new CubeDeformation(0.00F))
                .texOffs(139, 14).addBox(-4.00F, -8.40F, -4.00F, 8.00F, 2.00F, 8.00F, new CubeDeformation(0.35F)), PartPose.offset(0.00F, -6.50F, 0.00F));
        head.addOrReplaceChild("detonator", CubeListBuilder.create()
                .texOffs(172, 14).addBox(-2.00F, -2.30F, -2.00F, 4.00F, 2.00F, 4.00F, new CubeDeformation(0.00F))
                .texOffs(189, 14).addBox(-1.00F, -4.30F, -1.00F, 2.00F, 2.00F, 2.00F, new CubeDeformation(0.00F))
                .texOffs(198, 14).addBox(-2.00F, -5.30F, -2.00F, 4.00F, 1.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(0.00F, -8.40F, 0.00F));
        body.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(215, 14).addBox(-2.00F, 0.00F, -2.00F, 4.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(-3.00F, 6.50F, -4.00F));
        body.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(232, 14).addBox(-2.00F, 0.00F, -2.00F, 4.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(3.00F, 6.50F, -4.00F));
        body.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-2.00F, 0.00F, -2.00F, 4.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(-3.00F, 6.50F, 4.00F));
        body.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(17, 31).addBox(-2.00F, 0.00F, -2.00F, 4.00F, 6.00F, 4.00F, new CubeDeformation(0.00F)), PartPose.offset(3.00F, 6.50F, 4.00F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setupAnim(CreeperRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float age = state.ageInTicks;
        int temp = 0;
        if (state instanceof CreeperRenderStateAccessor acc) {
            if (acc.ruleta$getAgeInTicks() > 0.0F) {
                age = acc.ruleta$getAgeInTicks();
            }
            temp = acc.ruleta$getTemperaturaTermonuclear();
        }
        float heat = Mth.clamp(temp / 100.0F, 0.0F, 1.0F);
        float swell = Math.max(state.swelling, heat > 0.70F ? (heat - 0.70F) / 0.30F : 0.0F);

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        float limbSwing = state.walkAnimationPos;
        float limbAmt = state.walkAnimationSpeed;
        float swing = Mth.cos(limbSwing * 0.6662F) * 1.15F * limbAmt;
        this.legFr.xRot = swing;
        this.legBl.xRot = swing;
        this.legFl.xRot = -swing;
        this.legBr.xRot = -swing;

        // Rotor central acelerando progresivamente con la carga nuclear
        float rotorSpeed = 0.08F + heat * heat * 0.92F;
        this.reactorRotor.zRot = age * rotorSpeed;

        // Transformación mecánica (compuertas, aletas de ojiva, hombreras y detonador superior)
        float open = Mth.clamp((heat - 0.20F) / 0.80F, 0.0F, 1.0F);
        this.chestDoorL.yRot = open * 0.94F;
        this.chestDoorR.yRot = -open * 0.94F;

        this.shoulderL.zRot = -open * 0.28F;
        this.shoulderR.zRot = open * 0.28F;

        this.finTop.xRot = -open * 0.42F;
        this.finBot.xRot = open * 0.42F;
        this.finLeft.yRot = -open * 0.40F;
        this.finRight.yRot = open * 0.40F;
        this.bombTail.z += open * 0.75F;

        // Baliza detonadora nuclear elevándose sobre la cabeza
        this.detonator.y -= open * 2.20F;

        // Núcleo atómico latiendo y expandiéndose al abrir las compuertas
        float corePulse = 1.0F + open * 0.14F + Mth.sin(age * (0.25F + heat * 0.85F)) * (0.03F + heat * 0.05F);
        this.atomicCore.xScale = corePulse;
        this.atomicCore.yScale = corePulse;
        this.atomicCore.zScale = corePulse;

        // Pulsación, hinchado y vibración crítica al acercarse a la detonación
        if (heat > 0.45F || swell > 0.05F) {
            float pulseFreq = 0.30F + heat * 0.95F;
            float pulse = Mth.sin(age * pulseFreq);
            float scalePulse = 1.0F + swell * 0.14F + pulse * (0.025F + swell * 0.055F);
            this.body.xScale = scalePulse;
            this.body.zScale = scalePulse;
            this.body.yScale = 1.0F + swell * 0.06F - pulse * (0.015F + swell * 0.025F);
            if (heat >= 0.75F) {
                float shake = (heat - 0.70F) * 2.2F;
                this.body.x += Mth.sin(age * 2.7F) * shake;
                this.head.zRot += Mth.cos(age * 3.1F) * shake * 0.06F;
            }
        }
    }
}
