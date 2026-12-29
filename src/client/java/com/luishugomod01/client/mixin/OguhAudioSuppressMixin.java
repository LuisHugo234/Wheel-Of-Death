package com.luishugomod01.client.mixin;

import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class OguhAudioSuppressMixin {

    private static boolean esSonidoCabezazoOguhSuprimido(SoundInstance sound) {
        if (!SupernovaOguhClientManager.shouldSuppressOguhHeadbuttAudio() || sound == null) {
            return false;
        }
        Identifier id = sound.getIdentifier();
        if (id == null) {
            return false;
        }
        boolean esSonicCharge = id.equals(SoundEvents.WARDEN_SONIC_CHARGE.location());
        boolean esSonicBoom = id.equals(SoundEvents.WARDEN_SONIC_BOOM.location());
        boolean esObjetivo = esSonicCharge
                || esSonicBoom
                || id.equals(SoundEvents.WITHER_HURT.location())
                || id.equals(SoundEvents.LIGHTNING_BOLT_IMPACT.location())
                || id.equals(SoundEvents.WARDEN_HEARTBEAT.location());
        if (!esObjetivo) {
            return false;
        }
        SoundSource src = sound.getSource();
        if (src == SoundSource.UI || src == SoundSource.MASTER) {
            return true;
        }
        if (esSonicCharge && SupernovaOguhClientManager.allowSupernovaSonicCharge()) {
            return false;
        }
        if (esSonicBoom && SupernovaOguhClientManager.allowSupernovaSonicBoom()) {
            return false;
        }
        return true;
    }

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
    private void ruleta$suprimirCabezazosOguhPlay(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (esSonidoCabezazoOguhSuprimido(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }

    @Inject(method = "playDelayed(Lnet/minecraft/client/resources/sounds/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
    private void ruleta$suprimirCabezazosOguhPlayDelayed(SoundInstance sound, int delay, CallbackInfo ci) {
        if (esSonidoCabezazoOguhSuprimido(sound)) {
            ci.cancel();
        }
    }
}
