package com.luishugomod01.client.mixin;

import com.luishugomod01.client.bloodmoon.SombraParpadeanteClientState;
import com.luishugomod01.client.frogzilla.RanaCamaraClientState;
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
import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import com.luishugomod01.client.oguh.TornadosAbismoClientManager;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.vidas.ConejismoClientState;
import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    @Final
    private static Vector3fc UP;

    @Shadow
    @Final
    private static Vector3fc LEFT;

    @Shadow
    @Final
    private Quaternionf rotation;

    @Shadow
    @Final
    private Vector3f up;

    @Shadow
    @Final
    private Vector3f left;

    @Shadow
    private boolean detached;

    @Shadow
    private float xRot;

    @Shadow
    private float yRot;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(net.minecraft.world.phys.Vec3 pos);

    @Inject(method = "alignWithEntity", at = @At("HEAD"))
    private void ruleta$arrastreSombraParpadeante(float partialTick, CallbackInfo ci) {
        SombraParpadeanteClientState.applyFramePull(Minecraft.getInstance(), partialTick);
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void ruleta$aplicarCamaraCinematicaYShake(float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = (mc != null) ? mc.player : null;
        boolean suppressOguhHeadbuttShake = SupernovaOguhClientManager.shouldSuppressOguhHeadbuttAudio()
                && ReviveRitualClientManager.getActiveRituals().isEmpty();
        float reviveShakeYaw = suppressOguhHeadbuttShake ? 0.0f : ReviveRitualClientManager.getShakeYawOffset();
        float reviveShakePitch = suppressOguhHeadbuttShake ? 0.0f : ReviveRitualClientManager.getShakePitchOffset();
        float shakeYaw = reviveShakeYaw
                + TicTacBoomClientManager.getShakeYawOffset()
                + ConstruirMemoriaClientManager.getShakeYawOffset()
                + SplashToonClientManager.getShakeYawOffset()
                + PaginasMortalesClientManager.getShakeYawOffset()
                + LugoDiceClientManager.getShakeYawOffset()
                + BarridoInfernalClientManager.getShakeYawOffset()
                + ChoqueEsferasClientManager.getShakeYawOffset()
                + PescaTesorosClientManager.getShakeYawOffset()
                + SupernovaOguhClientManager.getShakeYawOffset()
                + TornadosAbismoClientManager.getShakeYawOffset();
        float shakePitch = reviveShakePitch
                + TicTacBoomClientManager.getShakePitchOffset()
                + ConstruirMemoriaClientManager.getShakePitchOffset()
                + SplashToonClientManager.getShakePitchOffset()
                + PaginasMortalesClientManager.getShakePitchOffset()
                + LugoDiceClientManager.getShakePitchOffset()
                + BarridoInfernalClientManager.getShakePitchOffset()
                + ChoqueEsferasClientManager.getShakePitchOffset()
                + PescaTesorosClientManager.getShakePitchOffset()
                + SupernovaOguhClientManager.getShakePitchOffset()
                + TornadosAbismoClientManager.getShakePitchOffset()
                + SombraParpadeanteClientState.getMicroShakePitch();

        if (player != null) {
            ReviveRitualClientManager.CameraPose cine = ReviveRitualClientManager.computeCinematicCamera(player, partialTick);
            if (cine == null) {
                cine = TicTacBoomClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = ConstruirMemoriaClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = SplashToonClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = PaginasMortalesClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = LugoDiceClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = BarridoInfernalClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = ChoqueEsferasClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = SillasLocasClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = PescaTesorosClientManager.computeCinematicCamera(player, partialTick);
            }
            if (cine == null) {
                cine = OguhExtraClientManager.computeBanishmentCamera(player, partialTick);
            }
            if (cine == null) {
                cine = ControlledSpectatorClientManager.computeSpectatorCamera(player, partialTick);
            }
            if (cine != null) {
                double distSq = cine.position().distanceToSqr(player.getEyePosition(partialTick));
                this.detached = OguhExtraClientManager.isLocalPlayerBanished()
                        || ControlledSpectatorClientManager.isControlledCameraActive()
                        || LugoDiceClientManager.isCinematicActive()
                        || ChoqueEsferasClientManager.isCinematicActive()
                        || SillasLocasClientManager.isCinematicActive()
                        || PescaTesorosClientManager.isCinematicActive()
                        || distSq > 0.55;
                this.setPosition(cine.position());
                this.setRotation(
                        cine.yRot() + shakeYaw,
                        Mth.clamp(cine.xRot() + shakePitch, -89.0f, 89.0f)
                );
                return;
            }
        }

        if (Math.abs(shakeYaw) > 0.001f || Math.abs(shakePitch) > 0.001f) {
            this.setRotation(
                    this.yRot + shakeYaw,
                    Mth.clamp(this.xRot + shakePitch, -89.0f, 89.0f)
            );
        }

        if (RanaCamaraClientState.hasActiveRoll()
                || ConejismoClientState.hasActiveRoll()
                || MomentoLugoAnuncioClientManager.isWorldFilterActive()
                || SombraParpadeanteClientState.getPullIntensity() > 0.55F) {
            float rollDeg = RanaCamaraClientState.getInterpolatedRollDegrees(partialTick)
                    + ConejismoClientState.getInterpolatedRollDegrees(partialTick)
                    + MomentoLugoAnuncioClientManager.getCameraRollDegrees()
                    + SombraParpadeanteClientState.getMicroShakeRoll();
            if (Math.abs(rollDeg) > 0.01f) {
                this.rotation.rotateZ((float) Math.toRadians(rollDeg));
                UP.rotate(this.rotation, this.up);
                LEFT.rotate(this.rotation, this.left);
            }
        }
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void ruleta$aplicarFovCinematico(float partialTick, CallbackInfoReturnable<Float> cir) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = (mc != null) ? mc.player : null;
        if (player == null) {
            return;
        }
        if (ChoqueEsferasClientManager.isCinematicActive()) {
            cir.setReturnValue(ChoqueEsferasClientManager.getFixedFov());
            return;
        }
        ReviveRitualClientManager.CameraPose cine = ReviveRitualClientManager.computeCinematicCamera(player, partialTick);
        if (cine == null) {
            cine = TicTacBoomClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = ConstruirMemoriaClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = SplashToonClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = PaginasMortalesClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = LugoDiceClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = BarridoInfernalClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = ChoqueEsferasClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = SillasLocasClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = PescaTesorosClientManager.computeCinematicCamera(player, partialTick);
        }
        if (cine == null) {
            cine = OguhExtraClientManager.computeBanishmentCamera(player, partialTick);
        }
        if (cine != null && Math.abs(cine.fovDelta()) > 0.01f) {
            float base = cir.getReturnValue();
            cir.setReturnValue(Mth.clamp(base + cine.fovDelta(), 38.0f, 110.0f));
        }
        if (MomentoLugoAnuncioClientManager.isActive()) {
            float lugoDelta = MomentoLugoAnuncioClientManager.getFovDelta();
            if (Math.abs(lugoDelta) > 0.01f) {
                float cur = cir.getReturnValue();
                cir.setReturnValue(Mth.clamp(cur + lugoDelta, 38.0f, 110.0f));
            }
        }
        float pull = SombraParpadeanteClientState.getPullIntensity();
        if (pull > 0.001F) {
            float cur = cir.getReturnValue();
            cir.setReturnValue(Mth.clamp(cur * (1.0F - 0.20F * pull), 35.0F, 110.0F));
        }
    }
}
