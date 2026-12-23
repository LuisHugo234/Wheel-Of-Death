package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.lugo.PaginasMortalesClientManager;
import com.luishugomod01.client.vidas.VidasRenderStateAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class PlayerSquashRendererMixin {

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void ruleta$extractPaginasSquashed(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (state instanceof VidasRenderStateAccessor acc) {
            acc.ruleta$setPaginasSquashed(PaginasMortalesClientManager.isPlayerSquashed(avatar.getUUID()));
            if (LugoDiceClientManager.isActive()) {
                acc.ruleta$setLugoDiceRaisedFlag(LugoDiceClientManager.getPlayerRaisedFlag(avatar.getUUID()));
                acc.ruleta$setLugoDiceRaiseProgress(LugoDiceClientManager.getPlayerRaiseProgress(avatar.getUUID()));
            } else {
                acc.ruleta$setLugoDiceRaisedFlag(0);
                acc.ruleta$setLugoDiceRaiseProgress(0.0F);
            }
        }
    }

    @Inject(
            method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("HEAD")
    )
    private void ruleta$aplicarPancakeSquash(AvatarRenderState state, PoseStack poseStack, CallbackInfo ci) {
        if (state instanceof VidasRenderStateAccessor acc && acc.ruleta$isPaginasSquashed()) {
            float squashY = PaginasMortalesClientManager.getSquashScaleY();
            poseStack.translate(0.0F, -0.295F, 0.0F);
            poseStack.scale(1.58F, squashY, 1.58F);
        }
    }
}
