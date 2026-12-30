package com.luishugomod01.client.mixin;

import com.luishugomod01.client.lugo.ConstruirMemoriaWorldRenderer;
import com.luishugomod01.client.lugo.BarridoInfernalWorldRenderer;
import com.luishugomod01.client.lugo.ChoqueEsferasWorldRenderer;
import com.luishugomod01.client.lugo.SillasLocasWorldRenderer;
import com.luishugomod01.client.lugo.PescaTesorosWorldRenderer;
import com.luishugomod01.client.lugo.LugoDiceWorldRenderer;
import com.luishugomod01.client.lugo.PaginasMortalesWorldRenderer;
import com.luishugomod01.client.lugo.SplashToonWorldRenderer;
import com.luishugomod01.client.lugo.TicTacBoomWorldRenderer;
import com.luishugomod01.client.oguh.CalizSangreWorldRenderer;
import com.luishugomod01.client.oguh.OguhExtraWorldRenderer;
import com.luishugomod01.client.oguh.OguhMomentWorldRenderer;
import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import com.luishugomod01.client.oguh.SupernovaOguhWorldRenderer;
import com.luishugomod01.client.oguh.TornadosAbismoWorldRenderer;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.ritual.ReviveRitualWorldRenderer;
import com.luishugomod01.client.vfx.GroundShockwaveWorldRenderer;
import com.luishugomod01.client.vfx.ReflectShieldWorldRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "submitFeatures", at = @At("TAIL"))
    private void ruleta$renderizarRitualRevivir(
            LevelRenderState levelRenderState,
            SubmitNodeCollector collector,
            boolean renderOutline,
            CallbackInfo ci
    ) {
        if (levelRenderState == null || levelRenderState.cameraRenderState == null) {
            return;
        }
        PoseStack poseStack = new PoseStack();
        ReviveRitualWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        if (!SupernovaOguhClientManager.shouldOverrideSky()) {
            OguhMomentWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        }
        OguhExtraWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        CalizSangreWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        SupernovaOguhWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        TornadosAbismoWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        GroundShockwaveWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        ReflectShieldWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        TicTacBoomWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        ConstruirMemoriaWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        SplashToonWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        PaginasMortalesWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        LugoDiceWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        BarridoInfernalWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        ChoqueEsferasWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        SillasLocasWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
        PescaTesorosWorldRenderer.submit(poseStack, collector, levelRenderState.cameraRenderState);
    }
}
