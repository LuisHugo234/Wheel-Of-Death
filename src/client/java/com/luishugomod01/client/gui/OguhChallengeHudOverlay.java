package com.luishugomod01.client.gui;

import com.luishugomod01.Ruleta_Hardcore;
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

    public static void actualizarDesdePayload(MomentoOguhRetoSyncPayload payload) {
        if (payload == null || !payload.activo()) {
            reset();
            return;
        }
        if (estadoActual == null || !payload.retoId().equals(estadoActual.retoId())) {
            ultimoSegundoSonido = -1;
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

        int width = extractor.guiWidth();
        long now = System.currentTimeMillis();

        // Los efectos de pocion vanilla ocupan una fila por tipo (beneficos / daninos) y envuelven por ancho
        int perRow = Math.max(1, (width - 4) / 25);
        int nBen = 0;
        int nBad = 0;
        for (var effectInst : mc.player.getActiveEffects()) {
            if (effectInst.showIcon()) {
                if (effectInst.getEffect().value().isBeneficial()) {
                    nBen++;
                } else {
                    nBad++;
                }
            }
        }
        int effectRows = (nBen + perRow - 1) / perRow + (nBad + perRow - 1) / perRow;
        int panelTopY = effectRows > 0 ? 6 + effectRows * 30 : 10;

        renderizarRelojSuperior(extractor, mc, width, data, now);
        renderizarPanelMision(extractor, mc, width, panelTopY, data, now);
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
            int screenWidth,
            MomentoOguhRetoSyncPayload data,
            long now
    ) {
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0) guiScale = 1.0;

        int topHeartsY = Math.max(8, (int) Math.round(10.0 / guiScale * 2.0));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0 / guiScale))
                : (Math.max(18, (int) Math.round(48.0 / guiScale)) + 11);

        int centerX = screenWidth / 2;
        int boxY = topHeartsY + heartsBlockH + 5;

        int seg = Math.max(0, data.segundosRestantes());
        String tiempoTxt = String.format("%02d:%02d", seg / 60, seg % 60);
        String faseTxt = limpiar(data.faseTexto());

        boolean safe = data.cumpliendo();
        boolean urgente = seg < 15 && !safe;
        float pulso = urgente ? 0.5f + 0.5f * Mth.sin(now * 0.012f) : 0.0f;
        int accent = safe ? RGB_SAFE : RGB_DANGER;

        int faseW = mc.font.width(faseTxt);
        int bannerW = Math.max(200, faseW + 90);
        int bannerH = 40;
        int bx = centerX - bannerW / 2;

        franjaDifuminada(extractor, bx, boxY, bannerW, bannerH, RGB_PANEL, 0xCC, 0x55);
        // Linea superior fina de acento + leve resplandor bajo ella
        lineaDifuminada(extractor, bx, boxY, bannerW, 1, accent, 0xFF);
        lineaDifuminada(extractor, bx, boxY + 1, bannerW, 2, accent, 0x30);

        // Accion corta, limpia y nitida
        int faseCol = "ritual_de_silencio".equals(data.retoId())
                ? 0xFFFFFFFF
                : (safe ? mix(RGB_MINT, 0xFFFFFF, 0.25f) : 0xFFFFD6DE);
        textoSombra(extractor, mc, faseTxt, centerX - faseW / 2, boxY + 6, faseCol);

        // Reloj grande y en negrita
        float clockScale = 1.40f + 0.05f * pulso;
        String clockBold = "\u00A7l" + tiempoTxt;
        int clockW = mc.font.width(clockBold);
        int clockCol = urgente ? (0xFF000000 | mix(0xFFFFFF, 0xFF2A45, pulso)) : 0xFFFFFFFF;
        extractor.pose().pushMatrix();
        extractor.pose().translate(centerX, boxY + 17);
        extractor.pose().scale(clockScale, clockScale);
        extractor.text(mc.font, Component.literal(clockBold), -clockW / 2 + 1, 1, 0xCC000000, false);
        extractor.text(mc.font, Component.literal(clockBold), -clockW / 2, 0, clockCol, true);
        extractor.pose().popMatrix();

        // Barra de progreso de 2px que se vacia con el tiempo restante
        float ratio = data.segundosTotalesFase() > 0
                ? Mth.clamp((float) seg / (float) data.segundosTotalesFase(), 0.0f, 1.0f)
                : 0.0f;
        int barW = 104;
        int barX = centerX - barW / 2;
        int barY = boxY + bannerH - 6;
        extractor.fill(barX, barY, barX + barW, barY + 2, 0x44FFFFFF & 0x44FFFFFF);
        int fillW = Math.round(barW * ratio);
        if (fillW > 0) {
            int barRgb = urgente ? mix(RGB_DANGER, 0xFF4058, pulso) : (safe ? RGB_MINT : RGB_CORAL);
            extractor.fill(barX, barY, barX + fillW, barY + 2, argb(0xF0, barRgb));
        }
    }

    // ------------------------------------------------------------------------------------------
    // Panel de mision unificado
    // ------------------------------------------------------------------------------------------
    private void renderizarPanelMision(
            GuiGraphicsExtractor extractor,
            Minecraft mc,
            int screenWidth,
            int topY,
            MomentoOguhRetoSyncPayload data,
            long now
    ) {
        boolean safe = data.cumpliendo();
        int accent = safe ? RGB_SAFE : RGB_DANGER;
        boolean hayTarjeta = data.mostrarTarjetaJugador() && !data.objetivoNombre().isEmpty();

        int maxTextW = 176;
        int pad = 8;
        int barW = 3;
        int iconSize = 20;
        int lineH = 11;

        Component etiqueta = etiquetaMomento();
        Component titulo = estilo(limpiar(data.titulo()), 0xFFFFFF, true);
        List<FormattedCharSequence> reglaLineas = mc.font.split(resaltar(data.regla()), maxTextW);

        String estadoRaw = limpiar(data.estadoJugador()).trim();
        if (!estadoRaw.isEmpty() && (Character.isLetterOrDigit(estadoRaw.charAt(0))
                || estadoRaw.charAt(0) == '\u00A1' || estadoRaw.charAt(0) == '\u00BF')) {
            estadoRaw = (safe ? "\u2713 " : "\u25B2 ") + estadoRaw;
        }
        int estadoRgb = safe ? RGB_MINT : 0xFF8A9B;
        List<FormattedCharSequence> estadoLineas = mc.font.split(estilo(estadoRaw, estadoRgb, safe), maxTextW - 4);

        // Tarjeta del jugador objetivo (integrada)
        Component tarjetaSup = null;
        Component tarjetaCoords = null;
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
        int headSize = 22;

        int contentW = Math.max(mc.font.width(etiqueta), mc.font.width(titulo)) + iconSize + 8;
        contentW = Math.max(contentW, 150);
        for (FormattedCharSequence l : reglaLineas) contentW = Math.max(contentW, mc.font.width(l));
        for (FormattedCharSequence l : estadoLineas) contentW = Math.max(contentW, mc.font.width(l) + 4);
        if (hayTarjeta) {
            contentW = Math.max(contentW, headSize + 8 + Math.max(mc.font.width(tarjetaSup), mc.font.width(tarjetaCoords)));
        }

        int boxW = barW + pad * 2 + contentW;
        int headerH = iconSize;
        int descH = reglaLineas.size() * lineH;
        int cardH = hayTarjeta ? headSize : 0;
        int statusH = estadoLineas.size() * lineH + 8;

        int boxH = pad + headerH + 6 + 1 + 6 + descH + 6
                + (hayTarjeta ? (1 + 6 + cardH + 6) : 0)
                + statusH;

        int boxX = Math.max(8, screenWidth - boxW - 8);
        int right = boxX + boxW;

        // Fondo: degradado vertical suave (#0E0A14 ~84%)
        extractor.fillGradient(boxX, topY, right, topY + boxH, argb(0xD6, RGB_PANEL), argb(0xDE, 0x08060D));
        // Barra de acento izquierda de 3px
        extractor.fill(boxX, topY, boxX + barW, topY + boxH, argb(0xFF, accent));
        // Acentos de esquina (en lugar de marco cerrado)
        int cc = argb(0xCC, mix(accent, 0xFFFFFF, 0.25f));
        extractor.fill(right - 6, topY, right, topY + 1, cc);
        extractor.fill(right - 1, topY, right, topY + 6, cc);
        extractor.fill(right - 6, topY + boxH - 1, right, topY + boxH, cc);
        extractor.fill(right - 1, topY + boxH - 6, right, topY + boxH, cc);

        int cl = boxX + barW + pad;
        int cr = right - pad;
        int cw = cr - cl;
        int y = topY + pad;

        // Encabezado: icono de Oguh + etiqueta + nombre del reto
        float glow = 0.55f + 0.45f * Mth.sin(now * 0.004f);
        int glowRgb = mix(RGB_CORAL, RGB_MAGENTA, 0.5f);
        extractor.fillGradient(cl - 2, y - 2, cl + iconSize + 2, y + iconSize + 2,
                argb(Math.round(0x38 * glow), glowRgb), argb(Math.round(0x14 * glow), glowRgb));
        extractor.pose().pushMatrix();
        extractor.pose().translate(cl, y);
        float is = iconSize / (float) OGUH_SHEET_FRAME;
        extractor.pose().scale(is, is);
        extractor.blit(RenderPipelines.GUI_TEXTURED, TEX_OGUH_ICON, 0, 0, 0.0f, 0.0f,
                OGUH_SHEET_FRAME, OGUH_SHEET_FRAME, OGUH_SHEET_FRAME, OGUH_SHEET_H, 0xFFFFFFFF);
        extractor.pose().popMatrix();
        // Marco con esquinas del icono
        int ic = argb(0xDD, glowRgb);
        int ix0 = cl - 2, iy0 = y - 2, ix1 = cl + iconSize + 2, iy1 = y + iconSize + 2;
        extractor.fill(ix0, iy0, ix0 + 4, iy0 + 1, ic);
        extractor.fill(ix0, iy0, ix0 + 1, iy0 + 4, ic);
        extractor.fill(ix1 - 4, iy0, ix1, iy0 + 1, ic);
        extractor.fill(ix1 - 1, iy0, ix1, iy0 + 4, ic);
        extractor.fill(ix0, iy1 - 1, ix0 + 4, iy1, ic);
        extractor.fill(ix0, iy1 - 4, ix0 + 1, iy1, ic);
        extractor.fill(ix1 - 4, iy1 - 1, ix1, iy1, ic);
        extractor.fill(ix1 - 1, iy1 - 4, ix1, iy1, ic);

        int tx = cl + iconSize + 8;
        extractor.text(mc.font, etiqueta, tx, y + 1, 0xFFFFFFFF, true);
        extractor.text(mc.font, titulo, tx, y + 11, 0xFFFFFFFF, true);
        y += headerH + 6;

        // Divisor
        extractor.fill(cl, y, cr, y + 1, 0x26FFFFFF);
        y += 1 + 6;

        // Descripcion escaneable
        for (FormattedCharSequence line : reglaLineas) {
            extractor.text(mc.font, line, cl, y, 0xFFFFFFFF, true);
            y += lineH;
        }
        y += 6;

        // Tarjeta del jugador objetivo
        if (hayTarjeta) {
            extractor.fill(cl, y, cr, y + 1, 0x26FFFFFF);
            y += 1 + 6;
            int borderRgb = mix(RGB_GOLD, RGB_MAGENTA, 0.5f + 0.5f * Mth.sin(now * 0.003f));
            int hx = cl;
            int hy = y;
            extractor.fill(hx - 1, hy - 1, hx + headSize + 1, hy + headSize + 1, argb(0xFF, borderRgb));
            extractor.fill(hx, hy, hx + headSize, hy + headSize, 0xFF0A0508);
            Identifier skinTex = obtenerTexturaSkinJugador(mc, data.objetivoUuid());
            float hs = headSize / 8.0f;
            extractor.pose().pushMatrix();
            extractor.pose().translate(hx, hy);
            extractor.pose().scale(hs, hs);
            extractor.blit(RenderPipelines.GUI_TEXTURED, skinTex, 0, 0, 8.0f, 8.0f, 8, 8, 64, 64, 0xFFFFFFFF);
            extractor.blit(RenderPipelines.GUI_TEXTURED, skinTex, 0, 0, 40.0f, 8.0f, 8, 8, 64, 64, 0xFFFFFFFF);
            extractor.pose().popMatrix();
            int ttx = hx + headSize + 8;
            extractor.text(mc.font, tarjetaSup, ttx, hy + 2, 0xFFFFFFFF, true);
            extractor.text(mc.font, tarjetaCoords, ttx, hy + headSize - 10, 0xFFFFFFFF, true);
            y += cardH + 6;
        }

        // Banda de estado al pie (fondo tintado, sin borde)
        boolean pulseDanger = !safe && ((now / 260L) % 2L == 0L);
        int bandA = safe ? 0x42 : (pulseDanger ? 0x58 : 0x42);
        int bandRgb = safe ? 0x0F5A33 : 0x7A1030;
        extractor.fill(boxX + barW, y, right, topY + boxH, argb(bandA, bandRgb));
        int sy = y + 4;
        for (FormattedCharSequence sLine : estadoLineas) {
            extractor.text(mc.font, sLine, cl + 2, sy, 0xFFFFFFFF, true);
            sy += lineH;
        }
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
