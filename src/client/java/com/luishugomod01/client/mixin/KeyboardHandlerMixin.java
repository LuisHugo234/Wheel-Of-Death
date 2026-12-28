package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import com.luishugomod01.network.ParasitoSculkKeyPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ruleta$capturarQteParasitoSculk(long window, int action, KeyEvent keyEvent, CallbackInfo ci) {
        if (LugoDiceClientManager.isActive() || PescaTesorosClientManager.isActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.gui != null && mc.gui.screen() == null) {
                if (mc.options.keySwapOffhand.matches(keyEvent)
                        || mc.options.keyInventory.matches(keyEvent)
                        || mc.options.keyDrop.matches(keyEvent)) {
                    ci.cancel();
                    return;
                }
                for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
                    if (mc.options.keyHotbarSlots[i].matches(keyEvent)) {
                        ci.cancel();
                        return;
                    }
                }
            }
        }
        if (!ParasitoSculkClientState.isActive()) {
            return;
        }
        if (action == 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null || mc.gui.screen() != null) {
            return;
        }
        int key = keyEvent.key();
        if (key == InputConstants.KEY_ESCAPE) {
            return;
        }
        int qteIdx = ParasitoSculkClientState.mapGlfwKeyToQteIndex(key);
        if (qteIdx >= 0) {
            if (action == 1) {
                ClientPlayNetworking.send(new ParasitoSculkKeyPayload(qteIdx));
            }
            ci.cancel();
            return;
        }
        if (key == InputConstants.KEY_LSHIFT
                || key == InputConstants.KEY_RSHIFT
                || key == InputConstants.KEY_LCONTROL
                || key == InputConstants.KEY_RCONTROL
                || mc.options.keyChat.matches(keyEvent)
                || mc.options.keyCommand.matches(keyEvent)) {
            ci.cancel();
        }
    }
}
