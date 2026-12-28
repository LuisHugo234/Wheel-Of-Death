package com.luishugomod01.client.mixin;

import com.luishugomod01.client.frogzilla.FrogzillaClientState;
import com.luishugomod01.client.lugo.ConstruirMemoriaClientManager;
import com.luishugomod01.client.lugo.BarridoInfernalClientManager;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.lugo.MomentoLugoAnuncioClientManager;
import com.luishugomod01.client.lugo.PaginasMortalesClientManager;
import com.luishugomod01.client.lugo.SplashToonClientManager;
import com.luishugomod01.client.lugo.TicTacBoomClientManager;
import com.luishugomod01.client.oguh.OguhExtraClientManager;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    @Final
    private GameRenderState gameRenderState;

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarManoEnCinematica(
            CameraRenderState cameraRenderState,
            PlayerRenderState playerRenderState,
            GpuTextureView lightmap,
            CallbackInfo ci
    ) {
        if (ReviveRitualClientManager.isLocalPlayerInCinematic()
                || TicTacBoomClientManager.isCinematicActive()
                || ConstruirMemoriaClientManager.isCinematicActive()
                || SplashToonClientManager.isCinematicActive()
                || PaginasMortalesClientManager.isCinematicActive()
                || LugoDiceClientManager.isCinematicActive()
                || BarridoInfernalClientManager.isCinematicActive()
                || ChoqueEsferasClientManager.isCinematicActive()
                || SillasLocasClientManager.isCinematicActive()
                || PescaTesorosClientManager.isCinematicActive()
                || FrogzillaClientState.isDevoured()
                || OguhExtraClientManager.isLocalPlayerBanished()
                || ControlledSpectatorClientManager.isControlledCameraActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "extract", at = @At("TAIL"))
    private void ruleta$inyectarPostEffectMomentoLugo(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        Identifier discoEffect = MomentoLugoAnuncioClientManager.getActivePostEffectId();
        if (discoEffect != null && this.gameRenderState != null) {
            this.gameRenderState.requestedPostEffects.add(discoEffect);
        }
    }
}
