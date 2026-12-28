package com.luishugomod01.client.mixin;

import com.luishugomod01.client.frogzilla.FrogzillaClientState;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.oguh.OguhExtraClientManager;
import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.vidas.ConejismoClientState;
import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {

    @Inject(method = "tick", at = @At("TAIL"))
    private void ruleta$bloquearMovimientoEnCinematica(CallbackInfo ci) {
        if (ReviveRitualClientManager.isLocalPlayerInCinematic()
                || FrogzillaClientState.isDevoured()
                || OguhExtraClientManager.isLocalPlayerBanished()
                || ControlledSpectatorClientManager.isControlledCameraActive()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
            return;
        }
        if (ChoqueEsferasClientManager.isPreparing() || PescaTesorosClientManager.isPreparing()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
            return;
        }
        if (ChoqueEsferasClientManager.isActive()) {
            Input orig = this.keyPresses;
            this.keyPresses = new Input(
                    orig.forward(),
                    orig.backward(),
                    orig.left(),
                    orig.right(),
                    false,
                    orig.shift(),
                    false
            );
            return;
        }
        if (ParasitoSculkClientState.isActive()) {
            float sx = ParasitoSculkClientState.getSteerX();
            float sz = ParasitoSculkClientState.getSteerZ();
            this.keyPresses = new Input(
                    sz > 0.0F,
                    sz < 0.0F,
                    sx > 0.0F,
                    sx < 0.0F,
                    ParasitoSculkClientState.isSteerJump(),
                    false,
                    false
            );
            this.moveVector = new Vec2(sx, sz);
            return;
        }
        if (ParasitoSculkClientState.shouldClearInput()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
            return;
        }
        if (ConejismoClientState.isInverted()) {
            Input orig = this.keyPresses;
            this.keyPresses = new Input(
                    orig.backward(),
                    orig.forward(),
                    orig.right(),
                    orig.left(),
                    orig.jump(),
                    orig.shift(),
                    orig.sprint()
            );
            this.moveVector = new Vec2(-this.moveVector.x, -this.moveVector.y);
        }
    }
}
