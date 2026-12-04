package com.luishugomod01.client.mixin;

import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectatorGui.class)
public abstract class SpectatorGuiMixin {

    @Inject(method = "onHotbarSelected", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearHotbarEspectador(int slot, CallbackInfo ci) {
        if (ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "onMouseScrolled", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearScrollEspectador(int delta, CallbackInfo ci) {
        if (ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "onHotbarActionKeyPressed", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearAccionEspectador(CallbackInfo ci) {
        if (ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHotbar", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarHotbarEspectador(GuiGraphicsExtractor extractor, CallbackInfo ci) {
        if (ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractAction", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarAccionEspectador(GuiGraphicsExtractor extractor, CallbackInfo ci) {
        if (ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }
}
