package com.luishugomod01.client.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.oguh.OguhMomentClientManager;
import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.SillasLocasSyncPayload;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    // Color de niebla carmesí oscuro: #4A0409 (RGB: 74, 4, 9)
    @Unique
    private static final float FOG_TARGET_R = 74.0f / 255.0f;
    @Unique
    private static final float FOG_TARGET_G = 4.0f / 255.0f;
    @Unique
    private static final float FOG_TARGET_B = 9.0f / 255.0f;

    @Shadow
    private FogType getFogType(Camera camera) {
        throw new AssertionError();
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void ruleta$aplicarNieblaDensaLunaSangre(
            Camera camera,
            int renderDistanceChunks,
            DeltaTracker deltaTracker,
            float darkenWorldAmount,
            ClientLevel level,
            CallbackInfoReturnable<FogData> cir
    ) {
        FogType fogType = this.getFogType(camera);

        // Mares Ácidos (Nivel 6): El agua en el Overworld se vuelve verde corrosiva
        if (fogType == FogType.WATER && BloodMoonClientState.isMaresAcidosActive()
                && level.dimension().equals(Level.OVERWORLD)) {
            FogData fogData = cir.getReturnValue();
            fogData.environmentalStart = 0.0f;
            fogData.environmentalEnd = 14.0f;
            fogData.renderDistanceStart = 0.0f;
            fogData.renderDistanceEnd = 14.0f;
            fogData.color.x = 0.08f;
            fogData.color.y = 0.72f;
            fogData.color.z = 0.14f;
            return;
        }

        if (fogType != FogType.ATMOSPHERIC && fogType != FogType.NONE) {
            return;
        }

        FogData fogData = cir.getReturnValue();
        LocalPlayer player = Minecraft.getInstance().player;

        // Cuevas Tenebrosas (Nivel 1):
        // - Farol (cualquier variante/mano): visibilidad natural abierta de cueva (sin fullbright artificial)
        // - Antorcha (cualquier variante/mano, sin farol): quita los pulsos de Oscuridad, pero mantiene niebla oscura cerrada (5-20 bloques)
        if (BloodMoonClientState.isCuevasTenebrosasActive() && player != null && player.getY() < 0.0) {
            ItemStack main = player.getItemBySlot(EquipmentSlot.MAINHAND);
            ItemStack off = player.getItemBySlot(EquipmentSlot.OFFHAND);
            boolean tieneFarol = Ruleta_Hardcore.esFarol(main) || Ruleta_Hardcore.esFarol(off);
            boolean tieneAntorcha = Ruleta_Hardcore.esAntorcha(main) || Ruleta_Hardcore.esAntorcha(off);
            if (!tieneFarol && tieneAntorcha) {
                fogData.environmentalStart = Math.min(fogData.environmentalStart, 5.0f);
                fogData.environmentalEnd = Math.min(fogData.environmentalEnd, 20.0f);
                fogData.renderDistanceStart = Math.min(fogData.renderDistanceStart, 5.0f);
                fogData.renderDistanceEnd = Math.min(fogData.renderDistanceEnd, 22.0f);
                fogData.skyEnd = Math.min(fogData.skyEnd, 22.0f);
                fogData.cloudEnd = Math.min(fogData.cloudEnd, 22.0f);
                fogData.color.x = 0.02f;
                fogData.color.y = 0.02f;
                fogData.color.z = 0.03f;
            }
        }

        // Niebla espesa progresiva de Cordura (aplica en todas las dimensiones, manteniendo visibilidad jugable en 0%)
        int corduraPct = VidasClientState.getCorduraPct();
        if (corduraPct >= 0 && corduraPct < 75) {
            float t = Mth.clamp((75.0f - corduraPct) / 75.0f, 0.0f, 1.0f);
            float envStart = Mth.lerp(t, 48.0f, 12.0f);
            float envEnd = Mth.lerp(t, 140.0f, 42.0f);
            float farEnd = Mth.lerp(t, 160.0f, 56.0f);
            fogData.environmentalStart = Math.min(fogData.environmentalStart, envStart);
            fogData.environmentalEnd = Math.min(fogData.environmentalEnd, envEnd);
            fogData.renderDistanceEnd = Math.min(fogData.renderDistanceEnd, farEnd);
            fogData.skyEnd = Math.min(fogData.skyEnd, farEnd);
            fogData.cloudEnd = Math.min(fogData.cloudEnd, farEnd);
        }

        if (SillasLocasClientManager.isActive()) {
            SillasLocasSyncPayload sl = SillasLocasClientManager.getPayload();
            if (sl != null && level.dimension().identifier().toString().equals(sl.dimensionId())) {
                float[] theme = new float[3];
                SillasLocasClientManager.getClubThemeFloats(theme);
                fogData.environmentalStart = Math.min(fogData.environmentalStart, 22.0f);
                fogData.environmentalEnd = Math.min(fogData.environmentalEnd, 68.0f);
                fogData.renderDistanceStart = Math.min(fogData.renderDistanceStart, 22.0f);
                fogData.renderDistanceEnd = Math.min(fogData.renderDistanceEnd, 68.0f);
                if (sl.fase() == SillasLocasSyncPayload.FASE_VEREDICTO) {
                    fogData.color.x = 0.08f;
                    fogData.color.y = 0.015f;
                    fogData.color.z = 0.02f;
                } else {
                    fogData.color.x = 0.018f + theme[0] * 0.035f;
                    fogData.color.y = 0.018f + theme[1] * 0.035f;
                    fogData.color.z = 0.030f + theme[2] * 0.045f;
                }
                return;
            }
        }

        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float renderDistBlocks = (float) (renderDistanceChunks * 16);

        // ¿Contaminación? (Nivel 4): Niebla verde tóxica sobre la capa Y=160
        if (BloodMoonClientState.isContaminacionActive() && player != null && player.getY() > 152.0) {
            float contamFactor = Mth.clamp((float) ((player.getY() - 152.0) / 10.0), 0.0f, 1.0f);
            float contamStart = Math.min(fogData.environmentalStart, 8.0f);
            float contamEnd = Math.min(fogData.environmentalEnd, 36.0f);
            fogData.environmentalStart = Mth.lerp(contamFactor, fogData.environmentalStart, contamStart);
            fogData.environmentalEnd = Mth.lerp(contamFactor, fogData.environmentalEnd, contamEnd);
            fogData.renderDistanceStart = Mth.lerp(contamFactor, fogData.renderDistanceStart, contamStart);
            fogData.renderDistanceEnd = Mth.lerp(contamFactor, fogData.renderDistanceEnd, contamEnd);

            fogData.color.x = Mth.lerp(contamFactor, fogData.color.x, 0.14f);
            fogData.color.y = Mth.lerp(contamFactor, fogData.color.y, 0.48f);
            fogData.color.z = Mth.lerp(contamFactor, fogData.color.z, 0.12f);
        }

        // Eclipse Solar (Nivel 6): acercar la niebla ligeramente al jugador y darle un tono gris carbón oscuro (#050505)
        float eclipseIntensity = BloodMoonClientState.getEclipseIntensity(partialTick);
        if (eclipseIntensity > 0.001f) {
            float targetStart = renderDistBlocks * 0.30f;
            float targetEnd = renderDistBlocks * 0.70f;
            fogData.environmentalStart = Mth.lerp(eclipseIntensity, fogData.environmentalStart, targetStart);
            fogData.environmentalEnd = Mth.lerp(eclipseIntensity, fogData.environmentalEnd, targetEnd);
            fogData.renderDistanceStart = Mth.lerp(eclipseIntensity, fogData.renderDistanceStart, targetStart);
            fogData.renderDistanceEnd = Mth.lerp(eclipseIntensity, fogData.renderDistanceEnd, targetEnd);

            float darkCoal = 5.0f / 255.0f;
            fogData.color.x = Mth.lerp(eclipseIntensity, fogData.color.x, darkCoal);
            fogData.color.y = Mth.lerp(eclipseIntensity, fogData.color.y, darkCoal);
            fogData.color.z = Mth.lerp(eclipseIntensity, fogData.color.z, darkCoal);
        }

        // Luna de Sangre (Nivel 6)
        float intensity = BloodMoonClientState.getIntensity(partialTick);
        if (intensity > 0.001f) {
            // FogStart al 25% y FogEnd al 65% de la distancia de renderizado actual
            float targetFogStart = renderDistBlocks * 0.25f;
            float targetFogEnd = renderDistBlocks * 0.65f;

            fogData.environmentalStart = Mth.lerp(intensity, fogData.environmentalStart, targetFogStart);
            fogData.environmentalEnd = Mth.lerp(intensity, fogData.environmentalEnd, targetFogEnd);
            fogData.renderDistanceStart = Mth.lerp(intensity, fogData.renderDistanceStart, targetFogStart);
            fogData.renderDistanceEnd = Mth.lerp(intensity, fogData.renderDistanceEnd, targetFogEnd);

            // Interpolar el color de la niebla hacia rojo carmesí oscuro (#4A0409)
            fogData.color.x = Mth.lerp(intensity, fogData.color.x, FOG_TARGET_R);
            fogData.color.y = Mth.lerp(intensity, fogData.color.y, FOG_TARGET_G);
            fogData.color.z = Mth.lerp(intensity, fogData.color.z, FOG_TARGET_B);
        }

        // Ritual de Revivir: baña la niebla con luz dorada celestial temporalmente
        float ritualSky = ReviveRitualClientManager.getSkyIntensity();
        if (ritualSky > 0.001f) {
            float blend = ritualSky * 0.70f;
            fogData.color.x = Mth.lerp(blend, fogData.color.x, 0.96f);
            fogData.color.y = Mth.lerp(blend, fogData.color.y, 0.78f);
            fogData.color.z = Mth.lerp(blend, fogData.color.z, 0.36f);
        }

        // Momento Oguh: no alterar el color de la niebla base ni las nubes vanilla al aparecer/expandirse la mancha;
        // únicamente despejar el inicio de niebla de distancia mientras la grieta está abierta para evitar recortes.
        if (OguhMomentClientManager.isActive()) {
            long now = System.currentTimeMillis();
            boolean hasBursts = !OguhMomentClientManager.getActiveBursts().isEmpty();
            if (hasBursts
                    || OguhMomentClientManager.getRiftOpenProgress(now) > 0.005f
                    || OguhMomentClientManager.getCrackLengthProgress(now) > 0.005f) {
                float minClear = Math.max(128.0f, renderDistBlocks * 1.02f);
                fogData.renderDistanceStart = Math.max(fogData.renderDistanceStart, minClear);
                fogData.renderDistanceEnd = Math.max(fogData.renderDistanceEnd, minClear + 64.0f);
                fogData.environmentalStart = Math.max(fogData.environmentalStart, minClear);
                fogData.environmentalEnd = Math.max(fogData.environmentalEnd, minClear + 96.0f);
            }
        }

        if (SupernovaOguhClientManager.isActive()) {
            if (SupernovaOguhClientManager.isJugadorEnBunker()) {
                fogData.environmentalStart = Math.max(fogData.environmentalStart, 42.0f);
                fogData.environmentalEnd = Math.max(fogData.environmentalEnd, 140.0f);
                fogData.renderDistanceStart = Math.max(fogData.renderDistanceStart, 60.0f);
                fogData.renderDistanceEnd = Math.max(fogData.renderDistanceEnd, 160.0f);
                fogData.color.x = 0.055f;
                fogData.color.y = 0.050f;
                fogData.color.z = 0.068f;
            } else {
                float blend = SupernovaOguhClientManager.getSkyCover01();
                int fase = SupernovaOguhClientManager.getFase();
                int remTicks = SupernovaOguhClientManager.getTiempoRestanteTicks();
                float tr;
                float tg;
                float tb;
                if (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO && remTicks > 1200) {
                    float u = Mth.clamp((3600.0f - remTicks) / 2400.0f, 0.0f, 1.0f);
                    tr = Mth.lerp(u, 61.0f / 255.0f, 107.0f / 255.0f);
                    tg = Mth.lerp(u, 36.0f / 255.0f, 56.0f / 255.0f);
                    tb = Mth.lerp(u, 77.0f / 255.0f, 71.0f / 255.0f);
                } else if (fase == SupernovaOguhSyncPayload.FASE_CRECIENDO) {
                    float u = Mth.clamp((1200.0f - remTicks) / 1040.0f, 0.0f, 1.0f);
                    tr = Mth.lerp(u, 107.0f / 255.0f, 235.0f / 255.0f);
                    tg = Mth.lerp(u, 56.0f / 255.0f, 122.0f / 255.0f);
                    tb = Mth.lerp(u, 71.0f / 255.0f, 36.0f / 255.0f);
                } else if (fase == SupernovaOguhSyncPayload.FASE_SELLANDO) {
                    float u = 1.0f - Mth.clamp(remTicks / 160.0f, 0.0f, 1.0f);
                    tr = 1.0f;
                    tg = Mth.lerp(u, 214.0f / 255.0f, 242.0f / 255.0f);
                    tb = Mth.lerp(u, 143.0f / 255.0f, 204.0f / 255.0f);
                } else if (fase == SupernovaOguhSyncPayload.FASE_DETONACION) {
                    float detSec = SupernovaOguhClientManager.getDetonationElapsedSec();
                    float u = Mth.clamp(detSec / 15.0f, 0.0f, 1.0f);
                    tr = Mth.lerp(u, 1.0f, 224.0f / 255.0f);
                    tg = Mth.lerp(u, 242.0f / 255.0f, 87.0f / 255.0f);
                    tb = Mth.lerp(u, 204.0f / 255.0f, 41.0f / 255.0f);
                } else {
                    tr = 128.0f / 255.0f;
                    tg = 56.0f / 255.0f;
                    tb = 66.0f / 255.0f;
                }
                fogData.color.x = Mth.lerp(blend, fogData.color.x, tr);
                fogData.color.y = Mth.lerp(blend, fogData.color.y, tg);
                fogData.color.z = Mth.lerp(blend, fogData.color.z, tb);
                fogData.environmentalStart = Math.max(48.0f, renderDistBlocks * 0.36f);
                fogData.environmentalEnd = Math.max(225.0f, renderDistBlocks * 1.32f);
                fogData.renderDistanceStart = Math.max(150.0f, renderDistBlocks * 0.88f);
                fogData.renderDistanceEnd = Math.max(235.0f, renderDistBlocks * 1.38f);
                fogData.skyEnd = Math.max(fogData.skyEnd, 240.0f);
            }
        }
    }
}
