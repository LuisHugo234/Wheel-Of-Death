package com.luishugomod01.client.mixin;

import com.luishugomod01.client.vidas.VidasRenderStateAccessor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerLugoDiceModelMixin extends HumanoidModel<AvatarRenderState> {

    protected PlayerLugoDiceModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL")
    )
    private void ruleta$animarBrazosLugoDice(AvatarRenderState state, CallbackInfo ci) {
        if (!(state instanceof VidasRenderStateAccessor acc)) {
            return;
        }
        int flag = acc.ruleta$getLugoDiceRaisedFlag();
        float prog = acc.ruleta$getLugoDiceRaiseProgress();
        if (flag == 0 || prog <= 0.001F) {
            return;
        }
        float t = Mth.clamp(prog, 0.0F, 1.25F);
        if (flag == 1) {
            this.leftArm.xRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.leftArm.xRot, -2.85F * Math.min(1.06F, 0.92F + 0.08F * t));
            this.leftArm.zRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.leftArm.zRot, -0.22F);
            this.leftArm.yRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.leftArm.yRot, 0.0F);
            this.rightArm.xRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.rightArm.xRot, 0.08F);
        } else if (flag == 2) {
            this.rightArm.xRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.rightArm.xRot, -2.85F * Math.min(1.06F, 0.92F + 0.08F * t));
            this.rightArm.zRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.rightArm.zRot, 0.22F);
            this.rightArm.yRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.rightArm.yRot, 0.0F);
            this.leftArm.xRot = Mth.lerp(Mth.clamp(prog, 0.0F, 1.0F), this.leftArm.xRot, 0.08F);
        }
    }
}
