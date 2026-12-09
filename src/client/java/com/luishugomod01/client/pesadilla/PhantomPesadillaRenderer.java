package com.luishugomod01.client.pesadilla;

import com.luishugomod01.entity.PhantomPesadillaEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.phantom.PhantomModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PhantomPesadillaRenderer extends MobRenderer<PhantomPesadillaEntity, PhantomPesadillaRenderState, PhantomModel> {

    private static final Identifier TEXTURE_OSCURO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_oscuro.png");
    private static final Identifier TEXTURE_EXPLOSIVO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_explosivo.png");
    private static final Identifier TEXTURE_SOMNIFERO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_somnifero.png");

    private static final Identifier EYES_OSCURO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_oscuro_eyes.png");
    private static final Identifier EYES_EXPLOSIVO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_explosivo_eyes.png");
    private static final Identifier EYES_SOMNIFERO =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/phantom_somnifero_eyes.png");

    public PhantomPesadillaRenderer(EntityRendererProvider.Context context) {
        super(context, new PhantomModel(context.bakeLayer(ModelLayers.PHANTOM)), 0.75F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, PhantomPesadillaRenderState state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                Identifier eyesTex = getEyesTexture(state.tipoPesadilla);
                int tint;
                if (state.tipoPesadilla == PhantomPesadillaEntity.TIPO_EXPLOSIVO) {
                    float pulse = 0.5F + 0.5F * Mth.sin(state.ageInTicks * 0.40F);
                    int alpha = (int) Mth.lerp(pulse, 195.0F, 255.0F);
                    tint = (alpha << 24) | 0xFFFFFF;
                } else {
                    tint = 0xFFFFFFFF;
                }
                collector.submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        RenderTypes.eyes(eyesTex),
                        0x00F000F0,
                        OverlayTexture.NO_OVERLAY,
                        tint,
                        null,
                        0
                );
            }
        });
    }

    private static Identifier getEyesTexture(int tipo) {
        if (tipo == PhantomPesadillaEntity.TIPO_EXPLOSIVO) {
            return EYES_EXPLOSIVO;
        }
        if (tipo == PhantomPesadillaEntity.TIPO_SOMNIFERO) {
            return EYES_SOMNIFERO;
        }
        return EYES_OSCURO;
    }

    @Override
    protected void scale(PhantomPesadillaRenderState state, PoseStack poseStack) {
        float s = 1.0F + 0.15F * (float) state.size;
        poseStack.scale(s, s, s);
        poseStack.translate(0.0F, 1.3125F, 0.1875F);
    }

    @Override
    protected void setupRotations(PhantomPesadillaRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
    }

    @Override
    public PhantomPesadillaRenderState createRenderState() {
        return new PhantomPesadillaRenderState();
    }

    @Override
    public void extractRenderState(PhantomPesadillaEntity entity, PhantomPesadillaRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.tipoPesadilla = entity.getTipoPesadilla();
        state.flapTime = (float) (entity.getId() * 3) + state.ageInTicks;
        state.size = 1;
    }

    @Override
    public Identifier getTextureLocation(PhantomPesadillaRenderState state) {
        if (state.tipoPesadilla == PhantomPesadillaEntity.TIPO_EXPLOSIVO) {
            return TEXTURE_EXPLOSIVO;
        }
        if (state.tipoPesadilla == PhantomPesadillaEntity.TIPO_SOMNIFERO) {
            return TEXTURE_SOMNIFERO;
        }
        return TEXTURE_OSCURO;
    }
}
