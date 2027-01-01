package com.luishugomod01.client.mixin;

import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import com.luishugomod01.client.oguh.OguhMomentClientManager;
import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {

    private static boolean esSonidoCabezazoOguhBloqueado(SoundInstance sound) {
        if (!SupernovaOguhClientManager.shouldSuppressOguhHeadbuttAudio() || sound == null) {
            return false;
        }
        SoundSource src = sound.getSource();
        if (src != SoundSource.UI && src != SoundSource.MASTER) {
            return false;
        }
        Identifier id = sound.getIdentifier();
        if (id == null) {
            return false;
        }
        return id.equals(SoundEvents.WARDEN_HEARTBEAT.location())
                || id.equals(SoundEvents.WITHER_HURT.location())
                || id.equals(SoundEvents.LIGHTNING_BOLT_IMPACT.location())
                || id.equals(SoundEvents.WARDEN_SONIC_BOOM.location())
                || id.equals(SoundEvents.WARDEN_SONIC_CHARGE.location());
    }

    private static boolean esCanalSilenciadoPorSordera(SoundInstance sound) {
        if (sound == null) {
            return false;
        }
        SoundSource src = sound.getSource();
        return src != SoundSource.UI && src != SoundSource.MASTER;
    }

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearSonidosSorderaYSombra(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (BloodMoonClientState.isPlayerDeafened() && esCanalSilenciadoPorSordera(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            return;
        }
        if (esSonidoCabezazoOguhBloqueado(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            return;
        }
        boolean silenciarAmbiente = BloodMoonClientState.isSilencioSepulcralActive()
                || OguhMomentClientManager.shouldMuteAmbientSounds();
        if (silenciarAmbiente && sound != null) {
            SoundSource source = sound.getSource();
            boolean permitirTruenoSupernova = !BloodMoonClientState.isSilencioSepulcralActive()
                    && SupernovaOguhClientManager.isActive()
                    && source == SoundSource.WEATHER;
            if (!permitirTruenoSupernova && (source == SoundSource.AMBIENT || source == SoundSource.MUSIC || source == SoundSource.WEATHER)) {
                cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            }
        }
    }

    @Inject(method = "playDelayed(Lnet/minecraft/client/resources/sounds/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearSonidosDiferidosSorderaYSombra(SoundInstance sound, int delay, CallbackInfo ci) {
        if (BloodMoonClientState.isPlayerDeafened() && esCanalSilenciadoPorSordera(sound)) {
            ci.cancel();
            return;
        }
        if (esSonidoCabezazoOguhBloqueado(sound)) {
            ci.cancel();
            return;
        }
        boolean silenciarAmbiente = BloodMoonClientState.isSilencioSepulcralActive()
                || OguhMomentClientManager.shouldMuteAmbientSounds();
        if (silenciarAmbiente && sound != null) {
            SoundSource source = sound.getSource();
            boolean permitirTruenoSupernova = !BloodMoonClientState.isSilencioSepulcralActive()
                    && SupernovaOguhClientManager.isActive()
                    && source == SoundSource.WEATHER;
            if (!permitirTruenoSupernova && (source == SoundSource.AMBIENT || source == SoundSource.MUSIC || source == SoundSource.WEATHER)) {
                ci.cancel();
            }
        }
    }
}
