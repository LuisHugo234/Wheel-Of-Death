package com.luishugomod01.client.gui;

import com.luishugomod01.client.lugo.LugoChibiScenePiPRenderState;
import com.luishugomod01.client.lugo.MomentoLugoAnuncioClientManager;
import com.luishugomod01.client.mixin.GuiGraphicsExtractorAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.ArrayList;
import java.util.List;

public class MomentoLugoAnuncioOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        render(extractor, deltaTracker);
    }

    public static void render(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        if (!MomentoLugoAnuncioClientManager.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return;
        }

        MomentoLugoAnuncioClientManager.ensureTextures(mc);

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float t = MomentoLugoAnuncioClientManager.getElapsedSeconds();
        float dur = MomentoLugoAnuncioClientManager.getDurationSeconds();
        if (t < MomentoLugoAnuncioClientManager.VISUAL_START_SECONDS || t > dur + 0.1F) {
            return;
        }

        float filterIntensity = MomentoLugoAnuncioClientManager.getWorldFilterIntensity();
        if (filterIntensity > 0.01F) {
            dibujarDestellosAmbientales(extractor, sw, sh, t, MomentoLugoAnuncioClientManager.getSeed(), filterIntensity);
        }

        float beat = MomentoLugoAnuncioClientManager.getBeatForSeconds(t);
        float pulse = t >= MomentoLugoAnuncioClientManager.BEAT_OFFSET_SECONDS
                ? MomentoLugoAnuncioClientManager.getBeatPulse(beat)
                : 0.0F;

        List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries = new ArrayList<>(8);

        if (t < 5.70F) {
            renderActo1(sw, sh, t, pulse, entries);
        } else if (t < 9.45F) {
            renderActo2(sw, sh, t, pulse, entries);
        } else if (t < 13.20F) {
            renderActo3(sw, sh, t, pulse, entries);
        } else {
            renderActo4(sw, sh, t, dur, pulse, entries);
        }

        if (!entries.isEmpty()) {
            extractor.nextStratum();
            ((GuiGraphicsExtractorAccessor) extractor).ruleta$getGuiRenderState().addPicturesInPictureState(
                    new LugoChibiScenePiPRenderState(
                            0, 0, sw, sh,
                            null,
                            PictureInPictureRenderState.getBounds(0, 0, sw, sh, null),
                            entries
                    )
            );
            extractor.nextStratum();
        }
    }

    private static void renderActo1(
            int sw,
            int sh,
            float t,
            float pulse,
            List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries
    ) {
        float enter = easeOutBack(Mth.clamp((t - 1.60F) / 0.26F, 0.0F, 1.0F));
        float exit = t >= 5.45F ? easeInCubic(Mth.clamp((t - 5.45F) / 0.25F, 0.0F, 1.0F)) : 0.0F;
        if (enter <= 0.01F || exit >= 0.99F) {
            return;
        }

        float scalePx = sh * 0.64F * (1.0F + 0.08F * pulse);
        float startY = sh * 1.85F;
        float targetY = sh * 1.04F;
        float cy = Mth.lerp(enter, startY, targetY) + exit * (sh * 0.85F);
        float cx = sw * 0.50F;

        agregarBailarin(0, cx, cy, scalePx, 0.0F, 0.0F, t, entries);
    }

    private static void renderActo2(
            int sw,
            int sh,
            float t,
            float pulse,
            List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries
    ) {
        float enter = easeOutBack(Mth.clamp((t - 5.70F) / 0.26F, 0.0F, 1.0F));
        float exit = t >= 9.20F ? easeInCubic(Mth.clamp((t - 9.20F) / 0.25F, 0.0F, 1.0F)) : 0.0F;
        float prog = enter * (1.0F - exit);
        if (prog <= 0.01F) {
            return;
        }

        float scalePx = sh * 0.44F * (1.0F + 0.08F * pulse);
        float off = sh * 0.55F;
        float[][] esquinas = new float[][] {
                { -off, -off, 0.0F, 0.0F, 135.0F },
                { sw + off, -off, sw, 0.0F, -135.0F },
                { -off, sh + off, 0.0F, sh, 45.0F },
                { sw + off, sh + off, sw, sh, -45.0F }
        };

        for (int i = 0; i < 4; i++) {
            float cx = Mth.lerp(prog, esquinas[i][0], esquinas[i][2]);
            float cy = Mth.lerp(prog, esquinas[i][1], esquinas[i][3]);
            float zRoll = esquinas[i][4];
            agregarBailarin(1 + i, cx, cy, scalePx, 0.0F, zRoll, t, entries);
        }
    }

    private static void renderActo3(
            int sw,
            int sh,
            float t,
            float pulse,
            List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries
    ) {
        float enter = easeOutBack(Mth.clamp((t - 9.45F) / 0.26F, 0.0F, 1.0F));
        float exit = t >= 12.95F ? easeInCubic(Mth.clamp((t - 12.95F) / 0.25F, 0.0F, 1.0F)) : 0.0F;
        float prog = enter * (1.0F - exit);
        if (prog <= 0.01F) {
            return;
        }

        float scalePx = sh * 0.36F * (1.0F + 0.08F * pulse);
        float off = sh * 0.55F;
        float edge = sh * 0.03F;
        float[][] cruz = new float[][] {
                { sw * 0.50F, -off, sw * 0.50F, -edge, 180.0F },
                { sw * 0.50F, sh + off, sw * 0.50F, sh + edge, 0.0F },
                { -off, sh * 0.50F, -edge, sh * 0.50F, 90.0F },
                { sw + off, sh * 0.50F, sw + edge, sh * 0.50F, -90.0F }
        };

        for (int i = 0; i < 4; i++) {
            float cx = Mth.lerp(prog, cruz[i][0], cruz[i][2]);
            float cy = Mth.lerp(prog, cruz[i][1], cruz[i][3]);
            float zRoll = cruz[i][4];
            agregarBailarin(5 + i, cx, cy, scalePx, 0.0F, zRoll, t, entries);
        }
    }

    private static void renderActo4(
            int sw,
            int sh,
            float t,
            float dur,
            float pulse,
            List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries
    ) {
        float enter = easeOutBack(Mth.clamp((t - 13.20F) / 0.26F, 0.0F, 1.0F));
        float exitStart = MomentoLugoAnuncioClientManager.FILTER_OFF_SECONDS;
        float exitSpan = Math.max(0.25F, dur - exitStart);
        float exit = t >= exitStart ? easeInCubic(Mth.clamp((t - exitStart) / exitSpan, 0.0F, 1.0F)) : 0.0F;
        float prog = enter * (1.0F - exit);
        if (prog <= 0.01F) {
            return;
        }

        float scalePx = sh * 0.32F * (1.0F + 0.08F * pulse);
        float off = sh * 0.55F;
        float edge = sh * 0.03F;
        float[][] ocho = new float[][] {
                { -off, -off, 0.0F, 0.0F, 135.0F },
                { sw + off, -off, sw, 0.0F, -135.0F },
                { -off, sh + off, 0.0F, sh, 45.0F },
                { sw + off, sh + off, sw, sh, -45.0F },
                { sw * 0.50F, -off, sw * 0.50F, -edge, 180.0F },
                { sw * 0.50F, sh + off, sw * 0.50F, sh + edge, 0.0F },
                { -off, sh * 0.50F, -edge, sh * 0.50F, 90.0F },
                { sw + off, sh * 0.50F, sw + edge, sh * 0.50F, -90.0F }
        };

        for (int i = 0; i < 8; i++) {
            float cx = Mth.lerp(prog, ocho[i][0], ocho[i][2]);
            float cy = Mth.lerp(prog, ocho[i][1], ocho[i][3]);
            float zRoll = ocho[i][4];
            agregarBailarin(1 + i, cx, cy, scalePx, 0.0F, zRoll, t, entries);
        }
    }

    private static void agregarBailarin(
            int globalSkinSlot,
            float cx,
            float cy,
            float scalePx,
            float rotYDeg,
            float zRollDeg,
            float animTimeSec,
            List<LugoChibiScenePiPRenderState.ChibiDrawEntry> entries
    ) {
        PlayerSkin skin = MomentoLugoAnuncioClientManager.getSkinForSlot(globalSkinSlot);
        Identifier skinTex = skin.body().texturePath();
        int tintArgb = MomentoLugoAnuncioClientManager.getChibiDiscoTint(0.0F);
        int washArgb = MomentoLugoAnuncioClientManager.getChibiDiscoWash(0.0F);

        entries.add(new LugoChibiScenePiPRenderState.ChibiDrawEntry(
                skinTex, cx, cy, 0.0F, scalePx, rotYDeg, zRollDeg, animTimeSec, tintArgb, washArgb
        ));
    }

    private static void dibujarDestellosAmbientales(
            GuiGraphicsExtractor extractor,
            int sw,
            int sh,
            float t,
            long seed,
            float intensity
    ) {
        for (int slot = 0; slot < 7; slot++) {
            float lifeDuration = 0.68F + (slot % 4) * 0.16F;
            float phaseOffset = slot * 0.29F;
            float shifted = t + phaseOffset;
            int cycleIndex = (int) Math.floor(shifted / lifeDuration);
            float cyclePos = (shifted - cycleIndex * lifeDuration) / lifeDuration;

            float life;
            if (cyclePos < 0.20F) {
                life = cyclePos / 0.20F;
            } else if (cyclePos < 0.70F) {
                float mid = (cyclePos - 0.20F) / 0.50F;
                life = 0.78F + 0.22F * Mth.sin(mid * (float) Math.PI * 2.0F);
            } else {
                life = Math.max(0.0F, 1.0F - (cyclePos - 0.70F) / 0.30F);
            }
            if (life <= 0.08F) {
                continue;
            }

            long h = seed ^ (slot * 0x9E3779B97F4A7C15L) ^ (cycleIndex * 0xBF58476D1CE4E5B9L);
            h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
            h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
            h ^= (h >>> 31);

            float rx = ((h & 0xFFFFL) / 65535.0F);
            float ry = (((h >>> 16) & 0xFFFFL) / 65535.0F);
            float nx = 0.10F + rx * 0.80F;
            float ny = 0.10F + ry * 0.78F;
            if (Math.abs(nx - 0.5F) < 0.08F && Math.abs(ny - 0.5F) < 0.08F) {
                nx = nx < 0.5F ? 0.39F : 0.61F;
            }

            int variant = Math.floorMod((int) (h >>> 32), 5);
            int scaleMult = ((h >>> 40) & 3L) == 0L ? 2 : 1;
            int baseSize = MomentoLugoAnuncioClientManager.getSparkleBaseSize(variant);
            int size = baseSize * scaleMult;
            Identifier tex = MomentoLugoAnuncioClientManager.getSparkleTexture(variant);

            int sx = Math.round(sw * nx) - size / 2;
            int sy = Math.round(sh * ny) - size / 2;
            float alpha = Math.min(1.0F, life * 0.95F) * intensity;

            extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    tex,
                    sx, sy,
                    0.0F, 0.0F,
                    size, size,
                    baseSize, baseSize,
                    baseSize, baseSize,
                    withAlpha(0xFFFFFF, alpha)
            );
        }
    }

    private static float easeInCubic(float x) {
        return x * x * x;
    }

    private static float easeOutBack(float x) {
        float c1 = 1.70158F;
        float c3 = c1 + 1.0F;
        float u = x - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }

    private static int withAlpha(int rgb, float alpha) {
        int a = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
