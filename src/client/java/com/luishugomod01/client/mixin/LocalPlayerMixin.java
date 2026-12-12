package com.luishugomod01.client.mixin;

import com.luishugomod01.lugo.MomentoLugoServerManager;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(method = "canDropItems", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearDropClienteLugo(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (self.level() != null && self.level().dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)) {
            cir.setReturnValue(false);
        }
    }
}
