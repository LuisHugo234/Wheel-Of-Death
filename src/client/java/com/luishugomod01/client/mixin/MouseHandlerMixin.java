package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.oguh.OguhExtraClientManager;
import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.vidas.ConejismoClientState;
import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import com.luishugomod01.network.LugoDiceAccionPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ThrowablePotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearGiroCamaraEnCinematica(double movementTime, CallbackInfo ci) {
        if (ReviveRitualClientManager.isLocalPlayerInCinematic()
                || OguhExtraClientManager.isLocalPlayerBanished()
                || LugoDiceClientManager.isCinematicActive()
                || ChoqueEsferasClientManager.isActive()) {
            ci.cancel();
            return;
        }
        if (ParasitoSculkClientState.isActive()) {
            this.accumulatedDX *= 0.15;
            this.accumulatedDY *= 0.15;
        }
        if (ConejismoClientState.isInverted() && !ControlledSpectatorClientManager.isControlledCameraActive()) {
            this.accumulatedDX = -this.accumulatedDX;
            this.accumulatedDY = -this.accumulatedDY;
        }
    }

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void ruleta$cambiarObjetivoEspectador(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        if (ChoqueEsferasClientManager.isPlayingInputActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.mouseHandler.isMouseGrabbed() && (mc.gui == null || mc.gui.screen() == null)) {
                int btn = buttonInfo.button();
                if (action == 1 && btn == InputConstants.MOUSE_BUTTON_RIGHT) {
                    ChoqueEsferasClientManager.intentarEnviarTurbo();
                    ci.cancel();
                    return;
                }
            }
        }
        if (PescaTesorosClientManager.isActive()) {
            Minecraft mc = Minecraft.getInstance();
            int btn = buttonInfo.button();
            if (btn == InputConstants.MOUSE_BUTTON_RIGHT) {
                if (action == 0 && PescaTesorosClientManager.isCharging()) {
                    PescaTesorosClientManager.onRightMouseRelease();
                    ci.cancel();
                    return;
                }
                if (PescaTesorosClientManager.isPlayingInputActive()
                        && mc != null && mc.mouseHandler.isMouseGrabbed()
                        && (mc.gui == null || mc.gui.screen() == null)) {
                    if (action == 1) {
                        PescaTesorosClientManager.onRightMousePress();
                    } else if (action == 0) {
                        PescaTesorosClientManager.onRightMouseRelease();
                    }
                    ci.cancel();
                    return;
                }
                if (mc != null && mc.mouseHandler.isMouseGrabbed() && (mc.gui == null || mc.gui.screen() == null)) {
                    ci.cancel();
                    return;
                }
            }
        }
        if (SillasLocasClientManager.isPlayingInputActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.mouseHandler.isMouseGrabbed() && (mc.gui == null || mc.gui.screen() == null)) {
                int btn = buttonInfo.button();
                if (action == 1 && btn == InputConstants.MOUSE_BUTTON_RIGHT) {
                    SillasLocasClientManager.intentarSentarse();
                    ci.cancel();
                    return;
                }
            }
        }
        if (LugoDiceClientManager.isActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.mouseHandler.isMouseGrabbed() && (mc.gui == null || mc.gui.screen() == null)) {
                int btn = buttonInfo.button();
                if (btn == InputConstants.MOUSE_BUTTON_LEFT
                        || btn == InputConstants.MOUSE_BUTTON_RIGHT
                        || btn == InputConstants.MOUSE_BUTTON_MIDDLE) {
                    if (action == 1 && LugoDiceClientManager.isPlayingInputActive()) {
                        if (btn == InputConstants.MOUSE_BUTTON_LEFT) {
                            LugoDiceClientManager.enviarEleccion(LugoDiceAccionPayload.BANDERA_BLANCA);
                        } else if (btn == InputConstants.MOUSE_BUTTON_RIGHT) {
                            LugoDiceClientManager.enviarEleccion(LugoDiceAccionPayload.BANDERA_ROJA);
                        }
                    }
                    ci.cancel();
                    return;
                }
            }
        }
        if (ParasitoSculkClientState.isActive()) {
            Minecraft mc = Minecraft.getInstance();
            int btn = buttonInfo.button();
            if (mc != null && mc.mouseHandler.isMouseGrabbed()) {
                if (btn == 0 || btn == 2) {
                    ci.cancel();
                    return;
                }
                if (btn == 1) {
                    boolean permitido = mc.player != null
                            && (ruleta$esConsumiblePermitido(mc.player.getMainHandItem())
                            || ruleta$esConsumiblePermitido(mc.player.getOffhandItem()));
                    if (!permitido) {
                        ci.cancel();
                    }
                    return;
                }
            }
        }
        if (!ControlledSpectatorClientManager.isControlledCameraActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || !mc.mouseHandler.isMouseGrabbed()) {
            return;
        }
        int btn = buttonInfo.button();
        if (action == 1 && btn == 0) {
            ControlledSpectatorClientManager.requestSwitchTarget(-1);
            ci.cancel();
        } else if (action == 1 && btn == 1) {
            ControlledSpectatorClientManager.requestSwitchTarget(1);
            ci.cancel();
        } else if (btn == 0 || btn == 1 || btn == 2) {
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearScrollLugoDice(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (!LugoDiceClientManager.isActive() && !PescaTesorosClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && (mc.gui == null || mc.gui.screen() == null)) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean ruleta$esConsumiblePermitido(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.has(DataComponents.CONSUMABLE)
                || stack.has(DataComponents.FOOD)
                || stack.getItem() instanceof PotionItem
                || stack.getItem() instanceof ThrowablePotionItem
                || stack.is(Items.MILK_BUCKET);
    }
}
