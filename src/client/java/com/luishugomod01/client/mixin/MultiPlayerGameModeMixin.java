package com.luishugomod01.client.mixin;

import com.luishugomod01.lugo.MomentoLugoServerManager;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearDropGameModeLugo(LocalPlayer player, boolean dropAll, CallbackInfo ci) {
        if (player != null && player.level() != null && player.level().dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)) {
            ci.cancel();
        }
    }
}
