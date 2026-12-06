package com.luishugomod01.client.ghast;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.ghast.GhastModel;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

public class GhastDemoniacoModel extends EntityModel<GhastRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "ghast_demoniaco"), "main");

    private final ModelPart[] tentacles = new ModelPart[9];

    public GhastDemoniacoModel(ModelPart root) {
        super(root);
        for (int i = 0; i < this.tentacles.length; i++) {
            this.tentacles[i] = root.getChild("tentacle" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(68, 0).addBox(-8.3F, -5.8F, -8.4F, 16.6F, 1.6F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(68, 6).addBox(-8.3F, 6.5F, -8.3F, 16.6F, 1.6F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(108, 0).addBox(-8.5F, -4.6F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(108, 0).addBox(7.5F, -4.6F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(68, 14).addBox(-5.5F, -9.2F, -5.5F, 3.0F, 1.4F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(68, 14).addBox(2.5F, -9.2F, -5.5F, 3.0F, 1.4F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(140, 0).addBox(-4.5F, -5.0F, 7.6F, 9.0F, 10.0F, 1.2F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 17.6F, 0.0F));

        PartDefinition hornFl = body.addOrReplaceChild("horn_fl", CubeListBuilder.create()
                .texOffs(68, 30).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.2F, -7.8F, -4.5F, -0.31F, -0.21F, -0.56F));
        PartDefinition hornFlMid = hornFl.addOrReplaceChild("horn_fl_mid", CubeListBuilder.create()
                .texOffs(84, 30).addBox(-1.15F, -4.0F, -1.15F, 2.3F, 4.0F, 2.3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.49F, -0.28F, -0.35F));
        hornFlMid.addOrReplaceChild("horn_fl_tip", CubeListBuilder.create()
                .texOffs(98, 30).addBox(-0.75F, -3.8F, -0.75F, 1.5F, 3.8F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.31F, -0.17F, 0.21F));

        PartDefinition hornFr = body.addOrReplaceChild("horn_fr", CubeListBuilder.create()
                .texOffs(68, 30).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.2F, -7.8F, -4.5F, -0.31F, 0.21F, 0.56F));
        PartDefinition hornFrMid = hornFr.addOrReplaceChild("horn_fr_mid", CubeListBuilder.create()
                .texOffs(84, 30).addBox(-1.15F, -4.0F, -1.15F, 2.3F, 4.0F, 2.3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.49F, 0.28F, 0.35F));
        hornFrMid.addOrReplaceChild("horn_fr_tip", CubeListBuilder.create()
                .texOffs(98, 30).addBox(-0.75F, -3.8F, -0.75F, 1.5F, 3.8F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.31F, 0.17F, -0.21F));

        PartDefinition hornBl = body.addOrReplaceChild("horn_bl", CubeListBuilder.create()
                .texOffs(68, 30).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.6F, -7.8F, 3.8F, -0.42F, -0.17F, -0.45F));
        PartDefinition hornBlMid = hornBl.addOrReplaceChild("horn_bl_mid", CubeListBuilder.create()
                .texOffs(84, 30).addBox(-1.15F, -4.0F, -1.15F, 2.3F, 4.0F, 2.3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.56F, -0.24F, -0.28F));
        hornBlMid.addOrReplaceChild("horn_bl_tip", CubeListBuilder.create()
                .texOffs(98, 30).addBox(-0.75F, -3.8F, -0.75F, 1.5F, 3.8F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.24F, -0.14F, 0.24F));

        PartDefinition hornBr = body.addOrReplaceChild("horn_br", CubeListBuilder.create()
                .texOffs(68, 30).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.6F, -7.8F, 3.8F, -0.42F, 0.17F, 0.45F));
        PartDefinition hornBrMid = hornBr.addOrReplaceChild("horn_br_mid", CubeListBuilder.create()
                .texOffs(84, 30).addBox(-1.15F, -4.0F, -1.15F, 2.3F, 4.0F, 2.3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.56F, 0.24F, 0.28F));
        hornBrMid.addOrReplaceChild("horn_br_tip", CubeListBuilder.create()
                .texOffs(98, 30).addBox(-0.75F, -3.8F, -0.75F, 1.5F, 3.8F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.24F, 0.14F, -0.24F));

        RandomSource rng = RandomSource.createThreadLocalInstance(1660L);
        for (int i = 0; i < 9; i++) {
            float x = (((float) (i % 3) - (float) (i / 3 % 2) * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
            float z = (((float) (i / 3) / 2.0F * 2.0F - 1.0F) * 5.0F);
            int len = rng.nextInt(7) + 10;
            partdefinition.addOrReplaceChild("tentacle" + i, CubeListBuilder.create()
                    .texOffs(0, 36).addBox(-1.0F, 0.0F, -1.0F, 2.0F, len, 2.0F, new CubeDeformation(0.0F)),
                    PartPose.offset(x, 24.6F, z));
        }

        return LayerDefinition.create(meshdefinition, 256, 256).apply(MeshTransformer.scaling(4.5F));
    }

    @Override
    public void setupAnim(GhastRenderState state) {
        super.setupAnim(state);
        GhastModel.animateTentacles(state, this.tentacles);
    }
}
