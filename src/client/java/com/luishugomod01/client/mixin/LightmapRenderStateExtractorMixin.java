package com.luishugomod01.client.mixin;

import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.oguh.OguhMomentClientManager;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.SillasLocasSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {

    @Inject(method = "extract", at = @At("TAIL"))
    private void ruleta$aplicarReflejoRojoLightmap(
            LightmapRenderState state,
            float partialTick,
            CallbackInfo ci
    ) {
        if (!state.needsUpdate) {
            return;
        }

        // Cuevas Tenebrosas (Nivel 1): se maneja de forma idéntica en ambas manos (sin fullbright artificial)
        LocalPlayer player = Minecraft.getInstance().player;

        // Eclipse Solar (Nivel 6): reducir drásticamente el nivel de luz global del Overworld hacia una penumbra fría y lúgubre
        float eclipseIntensity = BloodMoonClientState.getEclipseIntensity(partialTick);
        if (eclipseIntensity > 0.001f) {
            if (state.skyLightColor != null) {
                float sr = Mth.lerp(eclipseIntensity, state.skyLightColor.x(), 0.07f);
                float sg = Mth.lerp(eclipseIntensity, state.skyLightColor.y(), 0.08f);
                float sb = Mth.lerp(eclipseIntensity, state.skyLightColor.z(), 0.13f);
                state.skyLightColor = new Vector3f(sr, sg, sb);
            }
            if (state.ambientColor != null && !(BloodMoonClientState.isCuevasTenebrosasActive() && player != null && player.getY() < 0.0)) {
                float ar = Mth.lerp(eclipseIntensity * 0.85f, state.ambientColor.x(), 0.02f);
                float ag = Mth.lerp(eclipseIntensity * 0.85f, state.ambientColor.y(), 0.02f);
                float ab = Mth.lerp(eclipseIntensity * 0.85f, state.ambientColor.z(), 0.04f);
                state.ambientColor = new Vector3f(ar, ag, ab);
            }
        }

        float intensity = BloodMoonClientState.getIntensity(partialTick);
        if (intensity > 0.001f) {
            // Bañar la luz del cielo nocturno con un reflejo rojo carmesí tenue sobre bloques, agua y entidades
            if (state.skyLightColor != null) {
                float skyBlend = intensity * 0.75f;
                float sr = Mth.lerp(skyBlend, state.skyLightColor.x(), 0.90f);
                float sg = Mth.lerp(skyBlend, state.skyLightColor.y(), 0.14f);
                float sb = Mth.lerp(skyBlend, state.skyLightColor.z(), 0.18f);
                state.skyLightColor = new Vector3f(sr, sg, sb);
            }

            // Ligero tinte carmesí en la luz ambiental mínima
            if (state.ambientColor != null) {
                float ambBlend = intensity * 0.55f;
                float ar = Mth.lerp(ambBlend, state.ambientColor.x(), 0.16f);
                float ag = Mth.lerp(ambBlend, state.ambientColor.y(), 0.02f);
                float ab = Mth.lerp(ambBlend, state.ambientColor.z(), 0.03f);
                state.ambientColor = new Vector3f(ar, ag, ab);
            }

            // Ligero matiz rojizo cálido en las fuentes de luz de bloques
            if (state.blockLightTint != null) {
                float blkBlend = intensity * 0.25f;
                float br = Mth.lerp(blkBlend, state.blockLightTint.x(), 1.0f);
                float bg = Mth.lerp(blkBlend, state.blockLightTint.y(), 0.80f);
                float bb = Mth.lerp(blkBlend, state.blockLightTint.z(), 0.80f);
                state.blockLightTint = new Vector3f(br, bg, bb);
            }
        }

        // Iluminación temporal celestial durante el Ritual de Revivir
        float ritualSky = ReviveRitualClientManager.getSkyIntensity();
        if (ritualSky > 0.001f) {
            if (state.skyLightColor != null) {
                float blend = ritualSky * 0.70f;
                float sr = Mth.lerp(blend, state.skyLightColor.x(), 1.0f);
                float sg = Mth.lerp(blend, state.skyLightColor.y(), 0.88f);
                float sb = Mth.lerp(blend, state.skyLightColor.z(), 0.52f);
                state.skyLightColor = new Vector3f(sr, sg, sb);
            }
            if (state.ambientColor != null) {
                float blend = ritualSky * 0.45f;
                float ar = Mth.lerp(blend, state.ambientColor.x(), 0.22f);
                float ag = Mth.lerp(blend, state.ambientColor.y(), 0.18f);
                float ab = Mth.lerp(blend, state.ambientColor.z(), 0.08f);
                state.ambientColor = new Vector3f(ar, ag, ab);
            }
        }

        // Pulso sutil únicamente en impactos de cabezazo sin alterar el ciclo de iluminación de día/noche
        if (OguhMomentClientManager.isActive()) {
            long now = System.currentTimeMillis();
            float flash = OguhMomentClientManager.getLatestCabezazoFlash(now);
            if (flash > 0.005f && state.skyLightColor != null) {
                float pulse = flash * 0.28f;
                state.skyLightColor = new Vector3f(
                        Mth.lerp(pulse, state.skyLightColor.x(), 1.0f),
                        Mth.lerp(pulse, state.skyLightColor.y(), 0.24f),
                        Mth.lerp(pulse, state.skyLightColor.z(), 0.28f)
                );
            }
        }

        if (SillasLocasClientManager.isActive()) {
            SillasLocasSyncPayload sl = SillasLocasClientManager.getPayload();
            Minecraft mc = Minecraft.getInstance();
            if (sl != null && mc != null && mc.level != null
                    && mc.level.dimension().identifier().toString().equals(sl.dimensionId())) {
                float[] theme = new float[3];
                SillasLocasClientManager.getClubThemeFloats(theme);
                float ar;
                float ag;
                float ab;
                if (sl.fase() == SillasLocasSyncPayload.FASE_VEREDICTO) {
                    ar = 0.09f;
                    ag = 0.015f;
                    ab = 0.02f;
                } else if (sl.fase() == SillasLocasSyncPayload.FASE_AMAGUE_PAUSA) {
                    boolean blink = ((System.currentTimeMillis() / 90L) & 1L) == 0L;
                    ar = blink ? 0.14f : 0.02f;
                    ag = blink ? 0.10f : 0.02f;
                    ab = 0.03f;
                } else if (sl.fase() == SillasLocasSyncPayload.FASE_BUSCAR_SILLA) {
                    ar = 0.035f;
                    ag = 0.035f;
                    ab = 0.045f;
                } else if (sl.fase() == SillasLocasSyncPayload.FASE_CELEBRACION) {
                    ar = 0.16f;
                    ag = 0.13f;
                    ab = 0.05f;
                } else {
                    float dim = (sl.modificadorRonda() == SillasLocasSyncPayload.MOD_APAGON_RELAMPAGO) ? 0.025f : 0.06f;
                    ar = 0.02f + theme[0] * dim;
                    ag = 0.02f + theme[1] * dim;
                    ab = 0.03f + theme[2] * dim;
                }
                state.skyLightColor = new Vector3f(ar * 0.6f, ag * 0.6f, ab * 0.6f);
                state.ambientColor = new Vector3f(ar, ag, ab);
            }
        }
    }
}
