package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.ConstruirMemoriaClientManager;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
public abstract class ToastManagerMixin {

    @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
    private void ruleta$suprimirToastsEnConstruirMemoria(Toast toast, CallbackInfo ci) {
        if (ConstruirMemoriaClientManager.isActive()
                && (toast instanceof RecipeToast || toast instanceof AdvancementToast)) {
            ci.cancel();
        }
    }
}
