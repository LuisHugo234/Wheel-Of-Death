package com.luishugomod01.client.mixin;

import com.luishugomod01.client.gui.MomentoLugoAnuncioOverlay;
import com.luishugomod01.client.gui.RuletaHudOverlay;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Shadow
    private boolean isHidden;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void ruleta$renderMomentoLugoAnuncioSobreF1(
            GuiGraphicsExtractor extractor,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        if (this.isHidden && RuletaHudOverlay.isGiroDesvanecidoLugoActivo()) {
            RuletaHudOverlay.renderizarGiroLugoSiOculto(extractor);
        }
        MomentoLugoAnuncioOverlay.render(extractor, deltaTracker);
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarMiraChoqueEsferas(
            GuiGraphicsExtractor extractor,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        if (ChoqueEsferasClientManager.isCinematicActive()
                || SillasLocasClientManager.isSeatedOrCelebration()
                || PescaTesorosClientManager.isCinematicActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarAvisoDesmontarSillasLocas(Component message, boolean animateColor, CallbackInfo ci) {
        if (SillasLocasClientManager.isActive()
                && message != null
                && message.getContents() instanceof TranslatableContents tc
                && "mount.onboard".equals(tc.getKey())) {
            ci.cancel();
        }
    }
}
