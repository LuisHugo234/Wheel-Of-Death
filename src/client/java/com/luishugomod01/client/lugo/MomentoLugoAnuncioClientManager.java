package com.luishugomod01.client.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.gui.RuletaHudOverlay;
import com.luishugomod01.network.MomentoLugoAnuncioPayload;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public final class MomentoLugoAnuncioClientManager {

    private static final Identifier OGG_ID = Identifier.fromNamespaceAndPath("ruleta_hardcore", "sounds/event/momento_lugo_anuncio.ogg");
    private static final Identifier[] SPARKLE_TEX_IDS = new Identifier[] {
            Ruleta_Hardcore.id("momento_lugo_sparkle_1"),
            Ruleta_Hardcore.id("momento_lugo_sparkle_2"),
            Ruleta_Hardcore.id("momento_lugo_sparkle_3"),
            Ruleta_Hardcore.id("momento_lugo_sparkle_4"),
            Ruleta_Hardcore.id("momento_lugo_sparkle_5")
    };
    private static final int[] SPARKLE_SIZES = new int[] { 7, 7, 9, 5, 5 };
    private static final long PRE_RULETA_MS = 5000L;
    private static final Identifier WHITE_TEX_ID = Ruleta_Hardcore.id("momento_lugo_white");
    private static final Identifier POST_EFFECT_ID = Ruleta_Hardcore.id("lugo_disco");

    private static final float[] MELODIA_NOTAS = new float[] { 1.0F, 1.189F, 1.335F, 1.498F, 1.782F, 1.498F, 1.335F, 1.189F };
    private static final int[] PALETA_DISCO = new int[] {
            0x00FFFF,
            0xFF00DD,
            0xFFEE00,
            0x00FF55,
            0xFF4D00,
            0xAA00FF
    };

    private static boolean active = false;
    private static boolean preRuletaPending = false;
    private static long preRuletaStartMs = 0L;
    private static long startTimeMs = 0L;
    private static long duracionMs = 16000L;
    private static long seed = 0L;
    private static final List<PlayerSkin> SKINS_ASIGNADAS = new ArrayList<>(13);
    private static SoundInstance sonidoCustom = null;
    private static boolean usaSonidoCustom = false;
    private static int ultimoBeatIndex = -1;
    private static boolean act2SoundPlayed = false;
    private static boolean act3SoundPlayed = false;
    private static boolean act4SoundPlayed = false;
    private static boolean finaleSoundPlayed = false;

    private static boolean texturasRegistradas = false;
    private static LugoBbModel cachedBbModel = null;
    private static boolean modelLoadAttempted = false;

    private MomentoLugoAnuncioClientManager() {
    }

    public static void ensureTextures(Minecraft mc) {
        if (texturasRegistradas || mc == null) {
            return;
        }
        texturasRegistradas = true;

        for (int v = 0; v < SPARKLE_TEX_IDS.length; v++) {
            int sz = SPARKLE_SIZES[v];
            NativeImage img = new NativeImage(sz, sz, true);
            for (int y = 0; y < sz; y++) {
                for (int x = 0; x < sz; x++) {
                    boolean on = switch (v) {
                        case 0 -> (x == 3 && y >= 1 && y <= 5) || (y == 3 && x >= 1 && x <= 5);
                        case 1 -> (x == 3 && (y <= 1 || y >= 5))
                                || (y == 3 && (x <= 1 || x >= 5))
                                || ((x == 2 || x == 4) && (y == 2 || y == 4));
                        case 2 -> x == 4 || y == 4 || (Math.abs(x - 4) == 1 && Math.abs(y - 4) == 1);
                        case 3 -> x == y || x + y == 4;
                        default -> (x == 2 && y >= 1 && y <= 3) || (y == 2 && x >= 1 && x <= 3);
                    };
                    img.setPixel(x, y, on ? 0xFFFFFFFF : 0x00000000);
                }
            }
            int variantIdx = v;
            DynamicTexture tex = new DynamicTexture(() -> "momento_lugo_sparkle_" + (variantIdx + 1), img) {
                @Override
                public void upload() {
                    super.upload();
                    this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                }
            };
            tex.upload();
            mc.getTextureManager().register(SPARKLE_TEX_IDS[v], tex);
        }

        NativeImage whiteImg = new NativeImage(4, 4, true);
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                whiteImg.setPixel(x, y, 0xFFFFFFFF);
            }
        }
        DynamicTexture whiteTex = new DynamicTexture(() -> "momento_lugo_white", whiteImg);
        whiteTex.upload();
        mc.getTextureManager().register(WHITE_TEX_ID, whiteTex);
    }

    public static Identifier getSparkleTexture(int variant) {
        return SPARKLE_TEX_IDS[Math.floorMod(variant, SPARKLE_TEX_IDS.length)];
    }

    public static int getSparkleBaseSize(int variant) {
        return SPARKLE_SIZES[Math.floorMod(variant, SPARKLE_SIZES.length)];
    }

    public static Identifier getWhiteTexture() {
        return WHITE_TEX_ID;
    }

    public static void updateFromPayload(MomentoLugoAnuncioPayload payload) {
        if (payload == null || !payload.active()) {
            detenerYLimpiar();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        detenerSonidoActual(mc);

        active = false;
        preRuletaPending = true;
        preRuletaStartMs = System.currentTimeMillis();
        duracionMs = Math.max(1000L, payload.duracionTicks() * 50L);
        seed = payload.seed();
        ultimoBeatIndex = -1;
        act2SoundPlayed = false;
        act3SoundPlayed = false;
        act4SoundPlayed = false;
        finaleSoundPlayed = false;
        usaSonidoCustom = false;
        sonidoCustom = null;

        construirPoolSkins(mc, payload.jugadoresPool(), seed);
        RuletaHudOverlay.iniciarGiroDesvanecidoLugo(PRE_RULETA_MS);
    }

    private static void construirPoolSkins(Minecraft mc, List<UUID> poolUuids, long rngSeed) {
        SKINS_ASIGNADAS.clear();
        List<PlayerSkin> unicas = new ArrayList<>();
        ClientPacketListener conn = mc != null ? mc.getConnection() : null;
        if (conn != null && poolUuids != null) {
            for (UUID uuid : poolUuids) {
                PlayerInfo info = conn.getPlayerInfo(uuid);
                if (info != null && info.getSkin() != null) {
                    unicas.add(info.getSkin());
                }
            }
        }
        if (unicas.isEmpty() && mc != null && mc.player != null) {
            unicas.add(mc.player.getSkin());
        }
        if (unicas.isEmpty()) {
            unicas.add(DefaultPlayerSkin.get(UUID.nameUUIDFromBytes("MomentoLugo".getBytes())));
        }

        List<PlayerSkin> barajadas = new ArrayList<>(unicas);
        Collections.shuffle(barajadas, new Random(rngSeed));

        int idx = 0;
        PlayerSkin prev = null;
        for (int slot = 0; slot < 13; slot++) {
            PlayerSkin chosen = barajadas.get(idx % barajadas.size());
            if (barajadas.size() >= 2 && chosen.equals(prev)) {
                idx++;
                chosen = barajadas.get(idx % barajadas.size());
            }
            SKINS_ASIGNADAS.add(chosen);
            prev = chosen;
            idx++;
        }
    }

    public static void tick(Minecraft mc) {
        if (mc == null) {
            return;
        }
        if (preRuletaPending) {
            if (System.currentTimeMillis() - preRuletaStartMs >= PRE_RULETA_MS) {
                preRuletaPending = false;
                active = true;
                startTimeMs = System.currentTimeMillis();
                if (mc.getResourceManager().getResource(OGG_ID).isPresent()) {
                    usaSonidoCustom = true;
                    sonidoCustom = SimpleSoundInstance.forUI(Ruleta_Hardcore.SONIDO_MOMENTO_LUGO_ANUNCIO, 1.0F, 0.9F);
                    mc.getSoundManager().play(sonidoCustom);
                } else {
                    usaSonidoCustom = false;
                    sonidoCustom = null;
                }
            }
            return;
        }
        if (!active) {
            return;
        }
        float elapsedSec = (System.currentTimeMillis() - startTimeMs) / 1000.0F;
        if (elapsedSec >= (duracionMs / 1000.0F) + 0.25F) {
            detenerYLimpiar();
            return;
        }
        if (usaSonidoCustom) {
            return;
        }

        if (!act2SoundPlayed && elapsedSec >= 4.7F) {
            act2SoundPlayed = true;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.15F, 0.75F));
        }
        if (!act3SoundPlayed && elapsedSec >= 8.0F) {
            act3SoundPlayed = true;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.25F, 0.80F));
        }
        if (!act4SoundPlayed && elapsedSec >= 12.0F) {
            act4SoundPlayed = true;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.4F, 0.85F));
        }
        if (!finaleSoundPlayed && elapsedSec >= 15.4F) {
            finaleSoundPlayed = true;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.15F, 0.85F));
        }

        int beatIdx = (int) Math.floor(elapsedSec * 2.5D);
        if (beatIdx > ultimoBeatIndex) {
            ultimoBeatIndex = beatIdx;
            float pitch = MELODIA_NOTAS[beatIdx % MELODIA_NOTAS.length];
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), pitch, 0.55F));
            if (beatIdx % 2 == 0) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.75F + (beatIdx % 4 == 0 ? 0.0F : 0.25F), 0.65F));
            }
            if (beatIdx % 4 == 2) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), pitch * 1.25F, 0.45F));
            }
        }
    }

    public static void reset() {
        detenerYLimpiar();
        cachedBbModel = null;
        modelLoadAttempted = false;
    }

    private static void detenerYLimpiar() {
        active = false;
        preRuletaPending = false;
        RuletaHudOverlay.detenerGiroDesvanecidoLugo();
        detenerSonidoActual(Minecraft.getInstance());
        SKINS_ASIGNADAS.clear();
        usaSonidoCustom = false;
        ultimoBeatIndex = -1;
    }

    private static void detenerSonidoActual(Minecraft mc) {
        if (sonidoCustom != null && mc != null) {
            mc.getSoundManager().stop(sonidoCustom);
        }
        sonidoCustom = null;
    }

    public static boolean isActive() {
        return active;
    }

    public static float getElapsedSeconds() {
        return Math.max(0.0F, (System.currentTimeMillis() - startTimeMs) / 1000.0F);
    }

    public static float getDurationSeconds() {
        return duracionMs / 1000.0F;
    }

    public static long getSeed() {
        return seed;
    }

    public static float getBeat() {
        return getElapsedSeconds() * 2.5F;
    }

    public static float getBeatPulse(float beat) {
        float frac = beat - (float) Math.floor(beat);
        return (float) Math.pow(Math.max(0.0D, 1.0D - frac * 2.2D), 2.0D);
    }

    public static float getGlobalEnvelope(float t, float dur) {
        float envIn = Mth.clamp(t / 0.35F, 0.0F, 1.0F);
        float envOut = t >= (dur - 0.9F) ? Mth.clamp((dur - t) / 0.9F, 0.0F, 1.0F) : 1.0F;
        return envIn * envOut;
    }

    public static int getDiscoColor(float beat) {
        return getDiscoColorOffset(beat, 0);
    }

    public static int getDiscoColorOffset(float beat, int offset) {
        int idx = Math.floorMod((int) Math.floor(beat) + offset, PALETA_DISCO.length);
        int nextIdx = (idx + 1) % PALETA_DISCO.length;
        float frac = beat - (float) Math.floor(beat);
        float blend = Mth.clamp((frac - 0.65F) / 0.35F, 0.0F, 1.0F);
        int c0 = PALETA_DISCO[idx];
        int c1 = PALETA_DISCO[nextIdx];
        int r = Math.round(Mth.lerp(blend, (c0 >> 16) & 0xFF, (c1 >> 16) & 0xFF));
        int g = Math.round(Mth.lerp(blend, (c0 >> 8) & 0xFF, (c1 >> 8) & 0xFF));
        int b = Math.round(Mth.lerp(blend, c0 & 0xFF, c1 & 0xFF));
        return (r << 16) | (g << 8) | b;
    }

    public static float getFovDelta() {
        if (!active) {
            return 0.0F;
        }
        float t = getElapsedSeconds();
        float dur = getDurationSeconds();
        float env = getGlobalEnvelope(t, dur);
        if (env <= 0.01F || t >= 15.4F) {
            return 0.0F;
        }
        float beat = t * 2.5F;
        float pulse = getBeatPulse(beat);
        return -4.2F * pulse * env;
    }

    public static float getCameraRollDegrees() {
        if (!active) {
            return 0.0F;
        }
        float t = getElapsedSeconds();
        if (t < 0.0F || t >= 15.4F) {
            return 0.0F;
        }
        float env = Mth.clamp(t / 0.35F, 0.0F, 1.0F) * Mth.clamp((15.4F - t) / 0.35F, 0.0F, 1.0F);
        float beat = t * 2.5F;
        return Mth.sin(beat * (float) Math.PI * 0.5F) * 1.6F * env;
    }

    public static boolean isWorldFilterActive() {
        if (!active) {
            return false;
        }
        float t = getElapsedSeconds();
        return t >= 0.0F && t < 15.4F;
    }

    public static Identifier getActivePostEffectId() {
        return isWorldFilterActive() ? POST_EFFECT_ID : null;
    }

    public static float getWorldFilterHueShift() {
        if (!isWorldFilterActive()) {
            return 0.0F;
        }
        float t = getElapsedSeconds();
        return (float) (((t * 0.62D) + Math.sin(t * 2.5D * Math.PI) * 0.04D) % 1.0D);
    }

    public static float getWorldFilterIntensity() {
        if (!isWorldFilterActive()) {
            return 0.0F;
        }
        float t = getElapsedSeconds();
        return Mth.clamp(t / 0.30F, 0.0F, 1.0F);
    }

    public static float getWorldFilterBeatPulse() {
        float intensity = getWorldFilterIntensity();
        if (intensity <= 0.001F) {
            return 0.0F;
        }
        return getBeatPulse(getElapsedSeconds() * 2.5F) * intensity;
    }

    public static int getSyncedDiscoRgb(float hueOffset) {
        float h = (getWorldFilterHueShift() + hueOffset) % 1.0F;
        if (h < 0.0F) {
            h += 1.0F;
        }
        return hsvToRgb(h, 0.90F, 1.0F);
    }

    public static int getChibiDiscoTint(float hueOffset) {
        float intensity = getWorldFilterIntensity();
        if (intensity <= 0.001F) {
            return 0xFFFFFFFF;
        }
        int discoRgb = getSyncedDiscoRgb(hueOffset);
        float blend = (0.46F + 0.06F * getWorldFilterBeatPulse()) * intensity;
        int r = Math.round(Mth.lerp(blend, 255.0F, (float) ((discoRgb >> 16) & 0xFF)));
        int g = Math.round(Mth.lerp(blend, 255.0F, (float) ((discoRgb >> 8) & 0xFF)));
        int b = Math.round(Mth.lerp(blend, 255.0F, (float) (discoRgb & 0xFF)));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int getChibiDiscoWash(float hueOffset) {
        float intensity = getWorldFilterIntensity();
        if (intensity <= 0.001F) {
            return 0;
        }
        int discoRgb = getSyncedDiscoRgb(hueOffset);
        float alpha = (0.24F + 0.06F * getWorldFilterBeatPulse()) * intensity;
        int a = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
        return (a << 24) | (discoRgb & 0x00FFFFFF);
    }

    private static int hsvToRgb(float h, float s, float v) {
        float h6 = (h - (float) Math.floor(h)) * 6.0F;
        int sector = (int) Math.floor(h6) % 6;
        float f = h6 - (float) Math.floor(h6);
        float p = v * (1.0F - s);
        float q = v * (1.0F - f * s);
        float t = v * (1.0F - (1.0F - f) * s);
        float rf;
        float gf;
        float bf;
        switch (sector) {
            case 0 -> { rf = v; gf = t; bf = p; }
            case 1 -> { rf = q; gf = v; bf = p; }
            case 2 -> { rf = p; gf = v; bf = t; }
            case 3 -> { rf = p; gf = q; bf = v; }
            case 4 -> { rf = t; gf = p; bf = v; }
            default -> { rf = v; gf = p; bf = q; }
        }
        int ri = Mth.clamp(Math.round(rf * 255.0F), 0, 255);
        int gi = Mth.clamp(Math.round(gf * 255.0F), 0, 255);
        int bi = Mth.clamp(Math.round(bf * 255.0F), 0, 255);
        return (ri << 16) | (gi << 8) | bi;
    }

    public static PlayerSkin getSkinForSlot(int globalSlot) {
        if (SKINS_ASIGNADAS.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
                return mc.player.getSkin();
            }
            return DefaultPlayerSkin.get(UUID.nameUUIDFromBytes("MomentoLugo".getBytes()));
        }
        return SKINS_ASIGNADAS.get(Math.floorMod(globalSlot, SKINS_ASIGNADAS.size()));
    }

    public static LugoBbModel getBbModel() {
        if (!modelLoadAttempted) {
            modelLoadAttempted = true;
            cachedBbModel = LugoBbModel.load();
        }
        return cachedBbModel;
    }
}
