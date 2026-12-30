package com.luishugomod01.client.gui;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.Ruleta_HardcoreClient;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.MomentoOguhRetoSyncPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OguhChallengeHudOverlay implements HudElement {

    private static final Identifier TEX_OGUH_ICON =
            Ruleta_Hardcore.id("textures/gui/fantasma_muerte_sheet.png");
    private static final int OGUH_SHEET_FRAME = 256;
    private static final int OGUH_SHEET_H = 256 * 24;

    // Paleta
    private static final int RGB_PANEL = 0x0E0A14;
    private static final int RGB_DANGER = 0xE0245E;
    private static final int RGB_SAFE = 0x10B981;
    private static final int RGB_CORAL = 0xFF4D6D;
    private static final int RGB_MAGENTA = 0xE040FB;
    private static final int RGB_TEXT = 0xE5E7EB;
    private static final int RGB_GOLD = 0xFFD166;
    private static final int RGB_CYAN = 0x7DD3FC;
    private static final int RGB_MINT = 0x4ADE80;

    private static final Pattern RESALTADO = Pattern.compile(
            "(Y\\s*(?:>=|<=|>|<|\u2265|\u2264)\\s*-?\\d+)"
                    + "|((?:>=|<=|<|>|\u2265|\u2264)\\s*\\d+\\s*bloques?)"
                    + "|((?i:sin armadura(?: equipada)?))"
                    + "|(\\b(?:Nether|End)\\b|(?i:sellad[oa]s?))");

    private static MomentoOguhRetoSyncPayload estadoActual = null;
    private static int ultimoSegundoSonido = -1;
    private static boolean avisoOculto = false;

    public static void toggleAvisoOculto() {
        avisoOculto = !avisoOculto;
    }

    public static boolean isAvisoOculto() {
        return avisoOculto;
    }

    public static void actualizarDesdePayload(MomentoOguhRetoSyncPayload payload) {
        if (payload == null || !payload.activo()) {
            reset();
            return;
        }
        if (estadoActual == null || !payload.retoId().equals(estadoActual.retoId())) {
            ultimoSegundoSonido = -1;
            avisoOculto = false;
        }
        estadoActual = payload;

        int seg = payload.segundosRestantes();
        if (seg > 0 && seg <= 10 && seg != ultimoSegundoSonido) {
            ultimoSegundoSonido = seg;
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                float pitch = seg <= 3 ? 1.55f : 1.20f;
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.55f));
            }
        }
    }

    public static void reset() {
        estadoActual = null;
        ultimoSegundoSonido = -1;
        avisoOculto = false;
        ForjaOguhClientState.reset();
    }

    public static MomentoOguhRetoSyncPayload getEstadoActual() {
        return estadoActual;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        MomentoOguhRetoSyncPayload data = estadoActual;
        if (data == null || !data.activo()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        long now = System.currentTimeMillis();
        OguhHudScale scale = OguhHudScale.compute(mc, extractor);
        boolean mostrarDebugF3 = mc.debugEntries != null && mc.debugEntries.isOverlayVisible();

        extractor.pose().pushMatrix();
        extractor.pose().scale(scale.scaleFactor(), scale.scaleFactor());
        renderizarRelojSuperior(extractor, mc, scale, data, now);
        renderizarPanelMision(extractor, mc, scale, data, now, mostrarDebugF3);
        extractor.pose().popMatrix();
    }

    // ------------------------------------------------------------------------------------------
    // Utilidades de dibujo
    // ------------------------------------------------------------------------------------------
    private static int argb(int alpha, int rgb) {
        return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int mix(int rgbA, int rgbB, float t) {
        int r = Math.round(Mth.lerp(t, (rgbA >> 16) & 255, (rgbB >> 16) & 255));
        int g = Math.round(Mth.lerp(t, (rgbA >> 8) & 255, (rgbB >> 8) & 255));
        int b = Math.round(Mth.lerp(t, rgbA & 255, rgbB & 255));
        return (r << 16) | (g << 8) | b;
    }

    /** Franja horizontal que se difumina hacia los costados (sin bordes laterales duros). */
    private static void franjaDifuminada(GuiGraphicsExtractor ex, int x, int y, int w, int h, int rgb, int aTop, int aBot) {
        float fade = w * 0.30f;
        for (int i = 0; i < w; i++) {
            float e = Mth.clamp(Math.min(i + 0.5f, w - i - 0.5f) / fade, 0.0f, 1.0f);
            e = e * e * (3.0f - 2.0f * e);
            int a0 = Math.round(aTop * e);
            int a1 = Math.round(aBot * e);
            if (a0 <= 0 && a1 <= 0) continue;
            ex.fillGradient(x + i, y, x + i + 1, y + h, argb(a0, rgb), argb(a1, rgb));
        }
    }

    private static void lineaDifuminada(GuiGraphicsExtractor ex, int x, int y, int w, int h, int rgb, int alpha) {
        franjaDifuminada(ex, x, y, w, h, rgb, alpha, alpha);
    }

    private static void textoSombra(GuiGraphicsExtractor ex, Minecraft mc, String s, int x, int y, int color) {
        ex.text(mc.font, s, x + 1, y + 1, 0xAA000000, false);
        ex.text(mc.font, s, x, y, color, true);
    }

    private static Component estilo(String texto, int rgb, boolean negrita) {
        return Component.literal(texto).withStyle(Style.EMPTY.withColor(rgb).withBold(negrita));
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.replaceAll("\u00A7.", "");
    }

    /** Descripcion en blanco suave con los datos clave resaltados en dorado / cian. */
    private static Component resaltar(String raw) {
        String s = limpiar(raw);
        MutableComponent out = Component.empty();
        Matcher m = RESALTADO.matcher(s);
        int last = 0;
        while (m.find()) {
            if (m.start() > last) {
                out.append(estilo(s.substring(last, m.start()), RGB_TEXT, false));
            }
            int col = (m.group(1) != null || m.group(3) != null) ? RGB_GOLD : RGB_CYAN;
            out.append(estilo(m.group(), col, true));
            last = m.end();
        }
        if (last < s.length()) {
            out.append(estilo(s.substring(last), RGB_TEXT, false));
        }
        return out;
    }

    private static Component etiquetaMomento() {
        String t = "MOMENTO OGUH";
        MutableComponent out = Component.empty();
        for (int i = 0; i < t.length(); i++) {
            float u = t.length() > 1 ? (float) i / (t.length() - 1) : 0.0f;
            out.append(estilo(String.valueOf(t.charAt(i)), mix(RGB_CORAL, RGB_MAGENTA, u), true));
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------
    // Banner del temporizador
    // ------------------------------------------------------------------------------------------
    private void renderizarRelojSuperior(
            GuiGraphicsExtractor extractor,
            Minecraft mc,
            OguhHudScale scale,
            MomentoOguhRetoSyncPayload data,
            long now
    ) {
        int centerX = scale.virtualW() / 2;
        int boxY = Math.max(28, scale.getVidasBottomVirtualY(mc) + 6);

        int seg = Math.max(0, data.segundosRestantes());
        String tiempoTxt = String.format("%02d:%02d", seg / 60, seg % 60);

        boolean safe = data.cumpliendo();
        boolean urgente = seg < 15 && !safe;
        float pulso = urgente ? 0.5f + 0.5f * Mth.sin(now * 0.012f) : 0.0f;
        int accent = safe ? RGB_SAFE : RGB_DANGER;

        int bannerW = 200;
        int bannerH = 24;
        int bx = centerX - bannerW / 2;

        franjaDifuminada(extractor, bx, boxY, bannerW, bannerH, RGB_PANEL, 0xCC, 0x55);
        lineaDifuminada(extractor, bx, boxY, bannerW, 1, accent, 0xFF);
        lineaDifuminada(extractor, bx, boxY + 1, bannerW, 2, accent, 0x30);

        float clockScale = 1.40f;
        String clockBold = "\u00A7l" + tiempoTxt;
        int clockW = mc.font.width(clockBold);
        int clockCol = safe ? 0xFF38F278 : (urgente ? (0xFF000000 | mix(0xFFFFFF, 0xFF2A45, pulso)) : 0xFFFFFFFF);
        extractor.pose().pushMatrix();
        extractor.pose().translate(centerX, boxY + 6);
        extractor.pose().scale(clockScale, clockScale);
        extractor.text(mc.font, Component.literal(clockBold), -clockW / 2 + 1, 1, 0xCC000000, false);
        extractor.text(mc.font, Component.literal(clockBold), -clockW / 2, 0, clockCol, true);
        extractor.pose().popMatrix();
    }

    // ------------------------------------------------------------------------------------------
    // Panel de mision unificado
    // ------------------------------------------------------------------------------------------
    private void renderizarPanelMision(
            GuiGraphicsExtractor extractor,
            Minecraft mc,
            OguhHudScale scale,
            MomentoOguhRetoSyncPayload data,
            long now,
            boolean mostrarDebugF3
    ) {
        float opacity = mostrarDebugF3 ? 0.78f : 1.0f;
        int tintColor = (Math.round(255.0f * opacity) << 24) | 0x00FFFFFF;
        String tecla = Ruleta_HardcoreClient.getNombreTeclaAvisoOguh();

        if (avisoOculto) {
            if (mostrarDebugF3) {
                return;
            }
            Component hintHidden = Component.empty()
                    .append(estilo("Presiona [", 0xC8CCD4, false))
                    .append(estilo(tecla, 0xE8D08A, false))
                    .append(estilo("] para ver aviso", 0xC8CCD4, false));
            extractor.pose().pushMatrix();
            extractor.pose().translate(10, 10);
            extractor.pose().scale(0.75f, 0.75f);
            extractor.text(mc.font, hintHidden, 0, 0, 0xCCFFFFFF, true);
            extractor.pose().popMatrix();
            return;
        }

        boolean safe = data.cumpliendo();
        boolean hayTarjeta = data.mostrarTarjetaJugador() && !data.objetivoNombre().isEmpty();
        boolean hayForjaIcono = "forja_oguh".equals(data.retoId()) && ForjaOguhClientState.hasItem();

        float headerScale = 0.88f;
        float bodyScale = 0.82f;
        float hintScale = 0.78f;
        int iconSize = 18;
        int wrapVirtualW = 260;
        int wrapRawW = Math.round(wrapVirtualW / bodyScale);
        int bodyLineH = 9;

        Component etiqueta = etiquetaMomento();
        Component titulo = estilo(limpiar(data.titulo()), 0xFFFFFF, true);
        List<FormattedCharSequence> reglaLineas = mc.font.split(resaltar(data.regla()), wrapRawW);

        String estadoRaw = limpiar(data.estadoJugador()).trim();
        List<FormattedCharSequence> estadoLineas = List.of();
        if (!hayForjaIcono && !estadoRaw.isEmpty()) {
            if (Character.isLetterOrDigit(estadoRaw.charAt(0))
                    || estadoRaw.charAt(0) == '\u00A1' || estadoRaw.charAt(0) == '\u00BF') {
                estadoRaw = (safe ? "\u2713 " : "\u25B2 ") + estadoRaw;
            }
            int estadoRgb = safe ? RGB_MINT : 0xFF8A9B;
            estadoLineas = mc.font.split(estilo(estadoRaw, estadoRgb, safe), wrapRawW);
        }

        Component tarjetaSup = null;
        Component tarjetaCoords = null;
        int headSize = 16;
        if (hayTarjeta) {
            double dx = mc.player.getX() - (data.objetivoX() + 0.5);
            double dy = mc.player.getY() - data.objetivoY();
            double dz = mc.player.getZ() - (data.objetivoZ() + 0.5);
            int dist = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
            tarjetaSup = Component.empty()
                    .append(estilo(limpiar(data.etiquetaTarjeta()) + " ", 0xC4C7CE, false))
                    .append(estilo(data.objetivoNombre(), RGB_GOLD, true));
            tarjetaCoords = Component.empty()
                    .append(estilo("X: " + data.objetivoX() + "  Y: " + data.objetivoY() + "  Z: " + data.objetivoZ(), RGB_CYAN, false))
                    .append(estilo("  \u2022  ", 0x8A8F98, false))
                    .append(estilo(dist + "m", 0xFFFFFF, true));
        }

        int totalH = iconSize + 4 + reglaLineas.size() * bodyLineH;
        if (hayTarjeta) {
            totalH += 3 + headSize;
        }
        if (hayForjaIcono) {
            totalH += 5 + 20;
        } else if (!estadoLineas.isEmpty()) {
            totalH += 3 + estadoLineas.size() * bodyLineH;
        }
        totalH += 4 + 8;

        int blockW = 260;
        int leftX = mostrarDebugF3 ? Math.max(10, (scale.virtualW() - blockW) / 2) : 10;
        int timerBottomY = Math.max(28, scale.getVidasBottomVirtualY(mc) + 6) + 24;
        int topY = mostrarDebugF3 ? (timerBottomY + 8) : 10;

        if (mostrarDebugF3) {
            franjaDifuminada(extractor, leftX - 12, topY - 4, blockW + 24, totalH + 7,
                    0x09060D, Math.round(0x52 * opacity), Math.round(0x36 * opacity));
        } else {
            int veilW = 240;
            int veilSteps = 12;
            for (int s = 0; s < veilSteps; s++) {
                float u = (float) s / veilSteps;
                float fade = 1.0f - u;
                int a = Math.round(0x36 * fade * fade * opacity);
                if (a <= 1) {
                    continue;
                }
                int x0 = leftX - 4 + Math.round(u * veilW);
                int x1 = leftX - 4 + Math.round(((float) (s + 1) / veilSteps) * veilW);
                extractor.fill(x0, topY - 3, x1, topY + totalH + 2, argb(a, 0x09060D));
            }
        }

        extractor.pose().pushMatrix();
        extractor.pose().translate(leftX, topY);
        float is = iconSize / (float) OGUH_SHEET_FRAME;
        extractor.pose().scale(is, is);
        extractor.blit(RenderPipelines.GUI_TEXTURED, TEX_OGUH_ICON, 0, 0, 0.0f, 0.0f,
                OGUH_SHEET_FRAME, OGUH_SHEET_FRAME, OGUH_SHEET_FRAME, OGUH_SHEET_H, tintColor);
        extractor.pose().popMatrix();

        int tx = leftX + iconSize + 5;
        extractor.pose().pushMatrix();
        extractor.pose().translate(tx, topY + 1);
        extractor.pose().scale(headerScale, headerScale);
        extractor.text(mc.font, etiqueta, 0, 0, tintColor, true);
        extractor.pose().popMatrix();

        extractor.pose().pushMatrix();
        extractor.pose().translate(tx, topY + 10);
        extractor.pose().scale(headerScale, headerScale);
        extractor.text(mc.font, titulo, 0, 0, tintColor, true);
        extractor.pose().popMatrix();

        int y = topY + iconSize + 4;
        for (FormattedCharSequence line : reglaLineas) {
            extractor.pose().pushMatrix();
            extractor.pose().translate(leftX, y);
            extractor.pose().scale(bodyScale, bodyScale);
            extractor.text(mc.font, line, 0, 0, tintColor, true);
            extractor.pose().popMatrix();
            y += bodyLineH;
        }

        if (hayTarjeta) {
            y += 3;
            Identifier skinTex = obtenerTexturaSkinJugador(mc, data.objetivoUuid());
            float hs = headSize / 8.0f;
            extractor.pose().pushMatrix();
            extractor.pose().translate(leftX, y);
            extractor.pose().scale(hs, hs);
            extractor.blit(RenderPipelines.GUI_TEXTURED, skinTex, 0, 0, 8.0f, 8.0f, 8, 8, 64, 64, tintColor);
            extractor.blit(RenderPipelines.GUI_TEXTURED, skinTex, 0, 0, 40.0f, 8.0f, 8, 8, 64, 64, tintColor);
            extractor.pose().popMatrix();

            int ttx = leftX + headSize + 5;
            extractor.pose().pushMatrix();
            extractor.pose().translate(ttx, y + 1);
            extractor.pose().scale(0.80f, 0.80f);
            extractor.text(mc.font, tarjetaSup, 0, 0, tintColor, true);
            extractor.pose().popMatrix();

            extractor.pose().pushMatrix();
            extractor.pose().translate(ttx, y + 9);
            extractor.pose().scale(0.80f, 0.80f);
            extractor.text(mc.font, tarjetaCoords, 0, 0, tintColor, true);
            extractor.pose().popMatrix();
            y += headSize;
        }

        if (hayForjaIcono) {
            y += 5;
            ItemStack itemStack = ForjaOguhClientState.getItemStack();
            extractor.pose().pushMatrix();
            extractor.pose().translate(leftX, y);
            extractor.pose().scale(1.25f, 1.25f);
            extractor.fakeItem(itemStack, 0, 0);
            extractor.pose().popMatrix();

            int itx = leftX + 24;
            Component nombreItem = itemStack.getHoverName().copy()
                    .withStyle(Style.EMPTY.withColor(0xFFF7E0).withBold(true));
            Component estadoForja = estilo(safe ? "\u2713 A salvo" : "\u25B2 Pendiente", safe ? RGB_MINT : 0xFFB366, safe);

            extractor.pose().pushMatrix();
            extractor.pose().translate(itx, y + 2);
            extractor.pose().scale(0.86f, 0.86f);
            extractor.text(mc.font, nombreItem, 0, 0, tintColor, true);
            extractor.pose().popMatrix();

            extractor.pose().pushMatrix();
            extractor.pose().translate(itx, y + 11);
            extractor.pose().scale(0.78f, 0.78f);
            extractor.text(mc.font, estadoForja, 0, 0, tintColor, true);
            extractor.pose().popMatrix();
            y += 20;
        } else if (!estadoLineas.isEmpty()) {
            y += 3;
            for (FormattedCharSequence sLine : estadoLineas) {
                extractor.pose().pushMatrix();
                extractor.pose().translate(leftX, y);
                extractor.pose().scale(bodyScale, bodyScale);
                extractor.text(mc.font, sLine, 0, 0, tintColor, true);
                extractor.pose().popMatrix();
                y += bodyLineH;
            }
        }

        y += 4;
        Component hint = Component.empty()
                .append(estilo("Presiona [", 0xC8CCD4, false))
                .append(estilo(tecla, 0xE8D08A, false))
                .append(estilo("] para ocultar aviso", 0xC8CCD4, false));
        extractor.pose().pushMatrix();
        extractor.pose().translate(leftX, y);
        extractor.pose().scale(hintScale, hintScale);
        extractor.text(mc.font, hint, 0, 0, tintColor, true);
        extractor.pose().popMatrix();
    }

    private static Identifier obtenerTexturaSkinJugador(Minecraft mc, UUID uuid) {
        if (uuid == null) {
            return DefaultPlayerSkin.getDefaultTexture();
        }
        PlayerInfo info = mc.getConnection() != null ? mc.getConnection().getPlayerInfo(uuid) : null;
        PlayerSkin skin = info != null ? info.getSkin() : DefaultPlayerSkin.get(uuid);
        return skin.body().texturePath();
    }
}
