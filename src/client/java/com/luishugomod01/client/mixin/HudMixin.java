package com.luishugomod01.client.mixin;

import com.luishugomod01.client.gui.MomentoLugoAnuncioOverlay;
import com.luishugomod01.client.gui.RuletaHudOverlay;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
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
        if (ChoqueEsferasClientManager.isCinematicActive()) {
            ci.cancel();
        }
    }
}
