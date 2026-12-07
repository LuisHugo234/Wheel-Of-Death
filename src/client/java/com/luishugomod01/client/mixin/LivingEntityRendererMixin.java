package com.luishugomod01.client.mixin;

import com.luishugomod01.client.CampeonRenderStateAccessor;
import com.luishugomod01.client.CreeperRenderStateAccessor;
import com.luishugomod01.client.GhastRenderStateAccessor;
import com.luishugomod01.client.IronGolemRenderStateAccessor;
import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import com.luishugomod01.client.coloso.ColosoRuinaModel;
import com.luishugomod01.client.creeper.CreeperAtomicoDomeModel;
import com.luishugomod01.client.creeper.CreeperAtomicoModel;
import com.luishugomod01.client.creeper.CreeperCosmicoModel;
import com.luishugomod01.client.creeper.CreeperFantasmaModel;
import com.luishugomod01.client.creeper.CreeperAntimateriaModel;
import com.luishugomod01.client.creeper.CreeperTermonuclearModel;
import com.luishugomod01.client.elder.ReyProfundoModel;
import com.luishugomod01.client.ghast.GhastDemoniacoModel;
import com.luishugomod01.client.nigromante.NigromanteModel;
import com.luishugomod01.client.nigromante.NigromanteRenderStateAccessor;
import com.luishugomod01.client.vfx.ModVfxRenderTypes;
import com.luishugomod01.client.vidas.VidasRenderStateAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.ElderGuardianRenderer;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.StrayRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<S extends LivingEntityRenderState, M extends EntityModel<? super S>> {

    @Unique
    private static final Identifier NIGROMANTE_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/nigromante_criptas_eyes.png");

    @Unique
    private static final Identifier FANTASMA_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_fantasma_eyes.png");

    @Unique
    private static final Identifier TERMONUCLEAR_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_termonuclear_eyes.png");

    @Unique
    private static final Identifier COSMICO_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_cosmico_eyes.png");

    @Unique
    private static final Identifier ANTIMATERIA_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_antimateria_eyes.png");

    @Unique
    private static final Identifier COLOSO_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/coloso_ruina_eyes.png");

    @Unique
    private static final Identifier ATOMICO_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_atomico_eyes.png");

    @Unique
    private static final Identifier ATOMICO_DOME_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/creeper_atomico_dome.png");

    @Unique
    private static final Identifier GHAST_DEMONIACO_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/ghast_demoniaco_eyes.png");

    @Unique
    private static final Identifier REY_PROFUNDO_EYES_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/rey_profundo_eyes.png");

    @Unique
    private static final Identifier COSMIC_SWIRL_TEXTURE = Identifier.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");

    @Unique
    private static final Identifier CHAMPION_AURA_TEXTURE = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/champion_aura.png");

    @Shadow
    protected M model;

    @Unique
    private M ruleta$savedVanillaModel;

    @Unique
    private Identifier ruleta$activeEyesTexture;

    @Unique
    private NigromanteModel ruleta$nigromanteModel;

    @Unique
    private CreeperFantasmaModel ruleta$creeperFantasmaModel;

    @Unique
    private CreeperAntimateriaModel ruleta$creeperAntimateriaModel;

    @Unique
    private CreeperTermonuclearModel ruleta$creeperTermonuclearModel;

    @Unique
    private CreeperCosmicoModel ruleta$creeperCosmicoModel;

    @Unique
    private ColosoRuinaModel ruleta$colosoRuinaModel;

    @Unique
    private ReyProfundoModel ruleta$reyProfundoModel;

    @Unique
    private CreeperAtomicoModel ruleta$creeperAtomicoModel;

    @Unique
    private CreeperAtomicoDomeModel ruleta$creeperAtomicoDomeModel;

    @Unique
    private GhastDemoniacoModel ruleta$ghastDemoniacoModel;

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void ruleta$extraerCampeonTier(LivingEntity entity, S state, float partialTick, CallbackInfo ci) {
        if (state instanceof CampeonRenderStateAccessor acc) {
            byte tier = (entity instanceof com.luishugomod01.ruleta.CampeonCaosAccessor cAcc) ? cAcc.ruleta$getCampeonTier() : 0;
            acc.ruleta$setCampeonTier(tier);
            if (tier > 0) {
                state.lightCoords = LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(state.lightCoords), 9), LightCoordsUtil.sky(state.lightCoords));
            }
        }
    }

    @Inject(method = "getModelTint(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)I", at = @At("RETURN"), cancellable = true)
    private void ruleta$aplicarTinteCampeon(S state, CallbackInfoReturnable<Integer> cir) {
        if (state instanceof CampeonRenderStateAccessor acc) {
            byte tier = acc.ruleta$getCampeonTier();
            if (tier > 0 && cir.getReturnValueI() == -1) {
                int tint = switch (tier) {
                    case 1 -> 0xFFFF7A7A;
                    case 2 -> 0xFF8EFF80;
                    case 3 -> 0xFFC482FF;
                    case 4 -> 0xFFFFE670;
                    case 5 -> 0xFFBDF4FF;
                    default -> -1;
                };
                if (tint != -1) {
                    cir.setReturnValue(tint);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$swapToCustomModel(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo ci) {
        if (state instanceof VidasRenderStateAccessor acc && acc.ruleta$isHiddenByRitual()) {
            ci.cancel();
            return;
        }
        if ((Object) this instanceof StrayRenderer && state instanceof NigromanteRenderStateAccessor acc && acc.ruleta$isNigromante()) {
            if (this.ruleta$nigromanteModel == null) {
                this.ruleta$nigromanteModel = new NigromanteModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(NigromanteModel.LAYER_LOCATION)
                );
            }
            this.ruleta$savedVanillaModel = this.model;
            this.ruleta$activeEyesTexture = NIGROMANTE_EYES_TEXTURE;
            this.model = (M) this.ruleta$nigromanteModel;
        } else if ((Object) this instanceof ElderGuardianRenderer && BloodMoonClientState.isReyDeLoProfundoActive()) {
            if (this.ruleta$reyProfundoModel == null) {
                this.ruleta$reyProfundoModel = new ReyProfundoModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(ReyProfundoModel.LAYER_LOCATION)
                );
            }
            this.ruleta$savedVanillaModel = this.model;
            this.ruleta$activeEyesTexture = REY_PROFUNDO_EYES_TEXTURE;
            this.model = (M) this.ruleta$reyProfundoModel;
        } else if ((Object) this instanceof IronGolemRenderer
                && state instanceof IronGolemRenderStateAccessor acc && acc.ruleta$isColosoRuina()) {
            if (this.ruleta$colosoRuinaModel == null) {
                this.ruleta$colosoRuinaModel = new ColosoRuinaModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(ColosoRuinaModel.LAYER_LOCATION)
                );
            }
            this.ruleta$savedVanillaModel = this.model;
            this.ruleta$activeEyesTexture = COLOSO_EYES_TEXTURE;
            this.model = (M) this.ruleta$colosoRuinaModel;
        } else if ((Object) this instanceof CreeperRenderer && state instanceof CreeperRenderStateAccessor acc) {
            boolean isFantasma = acc.ruleta$isFantasma();
            boolean isCosmico = acc.ruleta$isCosmico();
            boolean isAntimateria = acc.ruleta$isAntimateria();
            boolean isTermonuclear = acc.ruleta$isTermonuclear();
            boolean isAtomico = acc.ruleta$isAtomico();
            if (isFantasma) {
                if (this.ruleta$creeperFantasmaModel == null) {
                    this.ruleta$creeperFantasmaModel = new CreeperFantasmaModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperFantasmaModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$savedVanillaModel = this.model;
                this.ruleta$activeEyesTexture = FANTASMA_EYES_TEXTURE;
                this.model = (M) this.ruleta$creeperFantasmaModel;
            } else if (isCosmico) {
                if (this.ruleta$creeperCosmicoModel == null) {
                    this.ruleta$creeperCosmicoModel = new CreeperCosmicoModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperCosmicoModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$savedVanillaModel = this.model;
                this.ruleta$activeEyesTexture = COSMICO_EYES_TEXTURE;
                this.model = (M) this.ruleta$creeperCosmicoModel;
            } else if (isTermonuclear) {
                if (this.ruleta$creeperTermonuclearModel == null) {
                    this.ruleta$creeperTermonuclearModel = new CreeperTermonuclearModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperTermonuclearModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$savedVanillaModel = this.model;
                this.ruleta$activeEyesTexture = TERMONUCLEAR_EYES_TEXTURE;
                this.model = (M) this.ruleta$creeperTermonuclearModel;
            } else if (isAntimateria) {
                if (this.ruleta$creeperAntimateriaModel == null) {
                    this.ruleta$creeperAntimateriaModel = new CreeperAntimateriaModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperAntimateriaModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$savedVanillaModel = this.model;
                this.ruleta$activeEyesTexture = ANTIMATERIA_EYES_TEXTURE;
                this.model = (M) this.ruleta$creeperAntimateriaModel;
            } else if (isAtomico) {
                if (this.ruleta$creeperAtomicoModel == null) {
                    this.ruleta$creeperAtomicoModel = new CreeperAtomicoModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperAtomicoModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$savedVanillaModel = this.model;
                this.ruleta$activeEyesTexture = ATOMICO_EYES_TEXTURE;
                this.model = (M) this.ruleta$creeperAtomicoModel;
            }
        } else if ((Object) this instanceof GhastRenderer
                && state instanceof GhastRenderStateAccessor acc && acc.ruleta$isGhastDemoniaco()) {
            if (this.ruleta$ghastDemoniacoModel == null) {
                this.ruleta$ghastDemoniacoModel = new GhastDemoniacoModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(GhastDemoniacoModel.LAYER_LOCATION)
                );
            }
            this.ruleta$savedVanillaModel = this.model;
            this.ruleta$activeEyesTexture = GHAST_DEMONIACO_EYES_TEXTURE;
            this.model = (M) this.ruleta$ghastDemoniacoModel;
        }
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z"
            )
    )
    private void ruleta$submitCustomModelGlow(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo ci) {
        if (this.ruleta$savedVanillaModel != null && this.ruleta$activeEyesTexture != null && !state.isInvisible) {
            int tintColor = -1;

            // Creeper Termonuclear: brillo emisivo progresivo según temperatura real (0..100%)
            if (this.ruleta$activeEyesTexture == TERMONUCLEAR_EYES_TEXTURE && state instanceof CreeperRenderStateAccessor acc) {
                int temp = acc.ruleta$getTemperaturaTermonuclear();
                float age = acc.ruleta$getAgeInTicks() > 0.0F ? acc.ruleta$getAgeInTicks() : state.ageInTicks;
                if (temp < 35) {
                    float f = temp / 35.0F;
                    int r = (int) Mth.lerp(f, 135.0F, 225.0F);
                    int g = (int) Mth.lerp(f, 55.0F, 110.0F);
                    int b = (int) Mth.lerp(f, 20.0F, 35.0F);
                    tintColor = ARGB.color(255, r, g, b);
                } else if (temp < 70) {
                    float f = (temp - 35) / 35.0F;
                    int r = 255;
                    int g = (int) Mth.lerp(f, 120.0F, 185.0F);
                    int b = (int) Mth.lerp(f, 35.0F, 75.0F);
                    tintColor = ARGB.color(255, r, g, b);
                } else {
                    float pulse = 0.5F + 0.5F * Mth.sin(age * 0.55F);
                    int r = 255;
                    int g = (int) Mth.lerp(pulse, 95.0F, 255.0F);
                    int b = (int) Mth.lerp(pulse, 30.0F, 220.0F);
                    tintColor = ARGB.color(255, r, g, b);
                }
            }

            collector.submitModel(
                    this.model,
                    state,
                    poseStack,
                    RenderTypes.eyes(this.ruleta$activeEyesTexture),
                    15728880,
                    OverlayTexture.NO_OVERLAY,
                    tintColor,
                    null,
                    state.outlineColor
            );

            if (this.ruleta$activeEyesTexture == ATOMICO_EYES_TEXTURE && state instanceof CreeperRenderState creeperState) {
                if (this.ruleta$creeperAtomicoDomeModel == null) {
                    this.ruleta$creeperAtomicoDomeModel = new CreeperAtomicoDomeModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(CreeperAtomicoDomeModel.LAYER_LOCATION)
                    );
                }
                this.ruleta$creeperAtomicoDomeModel.setupAnim(creeperState);
                collector.submitModel(
                        this.ruleta$creeperAtomicoDomeModel,
                        creeperState,
                        poseStack,
                        RenderTypes.entityTranslucent(ATOMICO_DOME_TEXTURE),
                        state.lightCoords,
                        OverlayTexture.NO_OVERLAY,
                        -1,
                        null,
                        state.outlineColor
                );
            }

            // Creeper Cósmico: capa eléctrica/cósmica giratoria ceñida al modelo custom
            if (this.ruleta$activeEyesTexture == COSMICO_EYES_TEXTURE) {
                float age = (state instanceof CreeperRenderStateAccessor acc && acc.ruleta$getAgeInTicks() > 0.0F)
                        ? acc.ruleta$getAgeInTicks()
                        : state.ageInTicks;
                float uOff = (age * 0.012F) % 1.0F;
                float vOff = (age * 0.008F) % 1.0F;
                collector.submitModel(
                        this.model,
                        state,
                        poseStack,
                        RenderTypes.energySwirl(COSMIC_SWIRL_TEXTURE, uOff, vOff),
                        15728880,
                        OverlayTexture.NO_OVERLAY,
                        ARGB.color(135, 165, 95, 255),
                        null,
                        state.outlineColor
                );
            }
        }
        if (state instanceof CampeonRenderStateAccessor acc && acc.ruleta$getCampeonTier() > 0 && !state.isInvisible) {
            byte tier = acc.ruleta$getCampeonTier();
            int auraColor = switch (tier) {
                case 1 -> 0xFF681418;
                case 2 -> 0xFF1A6B0C;
                case 3 -> 0xFF4B1C75;
                case 4 -> 0xFF6E5808;
                case 5 -> 0xFF266570;
                default -> 0;
            };
            if (auraColor != 0) {
                float uOff = (state.ageInTicks * 0.008F) % 1.0F;
                float vOff = (state.ageInTicks * 0.006F) % 1.0F;
                collector.submitModel(
                        this.model,
                        state,
                        poseStack,
                        RenderTypes.energySwirl(CHAMPION_AURA_TEXTURE, uOff, vOff),
                        15728880,
                        OverlayTexture.NO_OVERLAY,
                        auraColor,
                        null,
                        state.outlineColor
                );
            }
        }
    }

    @Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z", at = @At("HEAD"), cancellable = true)
    private void ruleta$skipVanillaLayers(S state, CallbackInfoReturnable<Boolean> cir) {
        if (this.ruleta$savedVanillaModel != null) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("RETURN")
    )
    private void ruleta$restoreVanillaModel(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo ci) {
        if (this.ruleta$savedVanillaModel != null) {
            this.model = this.ruleta$savedVanillaModel;
            this.ruleta$savedVanillaModel = null;
            this.ruleta$activeEyesTexture = null;
        }
        if (state instanceof CampeonRenderStateAccessor acc && acc.ruleta$getCampeonTier() > 0 && !state.isInvisible) {
            byte tier = acc.ruleta$getCampeonTier();
            int rgb = switch (tier) {
                case 1 -> 0xFF2E38;
                case 2 -> 0x39FF14;
                case 3 -> 0xA23BFF;
                case 4 -> 0xFFD000;
                case 5 -> 0x6CEEFF;
                default -> 0;
            };
            if (rgb != 0) {
                float cr = ((rgb >> 16) & 0xFF) / 255.0F;
                float cg = ((rgb >> 8) & 0xFF) / 255.0F;
                float cb = (rgb & 0xFF) / 255.0F;
                float radius = Math.max(0.45F, state.boundingBoxWidth * 0.85F);
                float rot = state.ageInTicks * 0.06F;
                collector.submitCustomGeometry(poseStack, ModVfxRenderTypes.additiveNoDepthWrite(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    int segs = 36;
                    float innerIn = radius * 0.86F;
                    float innerOut = radius * 0.94F;
                    for (int i = 0; i < segs; i++) {
                        float a0 = (float) (i * Math.PI * 2.0 / segs);
                        float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                        ruleta$emitGroundArcQuad(vc, mat, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1),
                                innerIn, innerOut, cr, cg, cb, 0.35F, cr, cg, cb, 0.35F);
                    }
                    int arcSegs = 14;
                    float arcSpan = 1.35F;
                    float arcIn = radius * 0.91F;
                    float arcOut = radius * 1.03F;
                    for (int arc = 0; arc < 2; arc++) {
                        float baseAngle = rot + arc * Mth.PI;
                        for (int i = 0; i < arcSegs; i++) {
                            float t0 = (float) i / arcSegs;
                            float t1 = (float) (i + 1) / arcSegs;
                            float a0 = baseAngle + (t0 - 0.5F) * arcSpan;
                            float a1 = baseAngle + (t1 - 0.5F) * arcSpan;
                            float alpha0 = Mth.sin(t0 * Mth.PI) * 0.65F;
                            float alpha1 = Mth.sin(t1 * Mth.PI) * 0.65F;
                            ruleta$emitGroundArcQuad(vc, mat, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1),
                                    arcIn, arcOut, cr, cg, cb, alpha0, cr, cg, cb, alpha1);
                        }
                    }
                });
            }
        }
    }

    @Unique
    private static void ruleta$emitGroundArcQuad(
            VertexConsumer vc,
            Matrix4f mat,
            float c0, float s0,
            float c1, float s1,
            float rIn, float rOut,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1
    ) {
        float y = 0.03F;
        float ix0 = c0 * rIn, iz0 = s0 * rIn;
        float ox0 = c0 * rOut, oz0 = s0 * rOut;
        float ix1 = c1 * rIn, iz1 = s1 * rIn;
        float ox1 = c1 * rOut, oz1 = s1 * rOut;

        vc.addVertex(mat, ix0, y, iz0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, ox0, y, oz0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, ox1, y, oz1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ix1, y, iz1).setColor(r1, g1, b1, a1);

        vc.addVertex(mat, ix1, y, iz1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ox1, y, oz1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, ox0, y, oz0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, ix0, y, iz0).setColor(r0, g0, b0, a0);
    }
}
