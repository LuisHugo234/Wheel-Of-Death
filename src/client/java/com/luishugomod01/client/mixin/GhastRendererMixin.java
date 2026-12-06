package com.luishugomod01.client.mixin;

import com.luishugomod01.client.GhastRenderStateAccessor;
import com.luishugomod01.ruleta.GhastDemoniacoAccessor;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GhastRenderer.class)
public abstract class GhastRendererMixin {

    @Unique
    private static final Identifier GHAST_DEMONIACO_TEXTURE =
            Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/ghast_demoniaco.png");

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/monster/Ghast;Lnet/minecraft/client/renderer/entity/state/GhastRenderState;F)V",
            at = @At("TAIL")
    )
    private void ruleta$extractGhastDemoniaco(Ghast ghast, GhastRenderState state, float partialTick, CallbackInfo ci) {
        boolean demoniaco = (ghast instanceof GhastDemoniacoAccessor acc && acc.ruleta$isGhastDemoniaco())
                || ghast.entityTags().contains("ghast_demoniaco");
        if (state instanceof GhastRenderStateAccessor acc) {
            acc.ruleta$setGhastDemoniaco(demoniaco);
        }
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/GhastRenderState;)Lnet/minecraft/resources/Identifier;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$texturaGhastDemoniaco(GhastRenderState state, CallbackInfoReturnable<Identifier> cir) {
        if (state instanceof GhastRenderStateAccessor acc && acc.ruleta$isGhastDemoniaco()) {
            cir.setReturnValue(GHAST_DEMONIACO_TEXTURE);
        }
    }
}
