package com.luishugomod01.client.gui;

import com.luishugomod01.client.lugo.ConstruirMemoriaClientManager;
import com.luishugomod01.client.lugo.BarridoInfernalClientManager;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.lugo.MomentoLugoClientState;
import com.luishugomod01.client.lugo.PaginasMortalesClientManager;
import com.luishugomod01.client.lugo.SplashToonClientManager;
import com.luishugomod01.client.lugo.TicTacBoomClientManager;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import com.luishugomod01.network.SplashToonSyncPayload;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class MomentoLugoHudOverlay implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.font == null) {
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        float vignetteAlpha = TicTacBoomClientManager.getVignetteAlpha();
        if (vignetteAlpha > 0.01F) {
            int vRgb = TicTacBoomClientManager.getVignetteRgb() & 0x00FFFFFF;
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (vignetteAlpha * f * f * 255.0F)));
                int col = (a << 24) | vRgb;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        float flashAlpha = TicTacBoomClientManager.getFlashAlpha();
        if (flashAlpha > 0.01F) {
            int a = Math.max(0, Math.min(255, (int) (flashAlpha * 255.0F)));
            extractor.fill(0, 0, sw, sh, (a << 24) | 0xFFFFFF);
        }

        float biFlashAlpha = BarridoInfernalClientManager.getHitFlashAlpha();
        if (biFlashAlpha > 0.01F) {
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (biFlashAlpha * f * f * 255.0F)));
                int col = (a << 24) | 0xFF6B1A;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        if (BarridoInfernalClientManager.isHudVisible()) {
            BarridoInfernalSyncPayload bi = BarridoInfernalClientManager.getPayload();
            if (bi != null) {
                int alert = BarridoInfernalClientManager.getActiveAlert();
                if (alert != BarridoInfernalSyncPayload.ALERTA_NINGUNA) {
                    double biGuiScale = mc.getWindow().getGuiScale();
                    if (biGuiScale <= 0.0D) {
                        biGuiScale = 1.0D;
                    }
                    int biTopHeartsY = Math.max(8, (int) Math.round(10.0D / biGuiScale * 2.0D));
                    int biMaxVidas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
                    int biHeartsH = (biMaxVidas <= 5)
                            ? Math.max(10, (int) Math.round(34.0D / biGuiScale))
                            : (Math.max(18, (int) Math.round(48.0D / biGuiScale)) + 11);
                    String alertTxt = switch (alert) {
                        case BarridoInfernalSyncPayload.ALERTA_FRENO_SORPRESA -> "§e§l¡FRENO SORPRESA!";
                        case BarridoInfernalSyncPayload.ALERTA_CAMBIO_SENTIDO -> "§b§l¡CAMBIO DE SENTIDO!";
                        case BarridoInfernalSyncPayload.ALERTA_BARRA_ALTA -> "§b§l¡BARRA ALTA!";
                        case BarridoInfernalSyncPayload.ALERTA_SECTOR_CAYENDO -> "§c§l¡SUELO CAYENDO!";
                        default -> null;
                    };
                    if (alertTxt != null) {
                        float ap = BarridoInfernalClientManager.getAlertProgress();
                        int popY = ap < 0.12F ? Math.round((1.0F - ap / 0.12F) * 6.0F) : 0;
                        int ay = Math.max(54, biTopHeartsY + biHeartsH + 46) - popY;
                        Component comp = Component.literal(alertTxt);
                        int bw = mc.font.width(comp) + 14;
                        int bx = (sw - bw) / 2;
                        int border = switch (alert) {
                            case BarridoInfernalSyncPayload.ALERTA_CAMBIO_SENTIDO -> 0xFF38E8FF;
                            case BarridoInfernalSyncPayload.ALERTA_BARRA_ALTA -> 0xFFE6EDF5;
                            case BarridoInfernalSyncPayload.ALERTA_SECTOR_CAYENDO -> 0xFFFF3B30;
                            default -> 0xFFFFD700;
                        };
                        extractor.fill(bx - 1, ay - 1, bx + bw + 1, ay + 12, border);
                        extractor.fill(bx, ay, bx + bw, ay + 11, 0xCC0B101A);
                        extractor.text(mc.font, comp, sw / 2 - mc.font.width(comp) / 2, ay + 1, 0xFFFFFFFF, true);
                    }
                }
            }
        }

        if (ChoqueEsferasClientManager.isHudVisible()) {
            ChoqueEsferasSyncPayload ce = ChoqueEsferasClientManager.getPayload();
            if (ce != null) {
                int ceAlert = ChoqueEsferasClientManager.getActiveAlert();
                if (ceAlert == ChoqueEsferasSyncPayload.ALERTA_BORDE_CAYENDO
                        || ceAlert == ChoqueEsferasSyncPayload.ALERTA_MUERTE_SUBITA) {
                    double ceGuiScale = mc.getWindow().getGuiScale();
                    if (ceGuiScale <= 0.0D) {
                        ceGuiScale = 1.0D;
                    }
                    int ceTopHeartsY = Math.max(8, (int) Math.round(10.0D / ceGuiScale * 2.0D));
                    int ceMaxVidas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
                    int ceHeartsH = (ceMaxVidas <= 5)
                            ? Math.max(10, (int) Math.round(34.0D / ceGuiScale))
                            : (Math.max(18, (int) Math.round(48.0D / ceGuiScale)) + 11);
                    String alertTxt = ceAlert == ChoqueEsferasSyncPayload.ALERTA_BORDE_CAYENDO
                            ? "§c§l¡EL BORDE SE DERRUMBA!"
                            : "§e§l¡MUERTE SUBITA!";
                    float ap = ChoqueEsferasClientManager.getAlertProgress();
                    int popY = ap < 0.12F ? Math.round((1.0F - ap / 0.12F) * 6.0F) : 0;
                    int ay = Math.max(54, ceTopHeartsY + ceHeartsH + 46) - popY;
                    Component comp = Component.literal(alertTxt);
                    int bw = mc.font.width(comp) + 14;
                    int bx = (sw - bw) / 2;
                    int border = ceAlert == ChoqueEsferasSyncPayload.ALERTA_BORDE_CAYENDO ? 0xFFFF3B30 : 0xFFFFD700;
                    extractor.fill(bx - 1, ay - 1, bx + bw + 1, ay + 12, border);
                    extractor.fill(bx, ay, bx + bw, ay + 11, 0xCC0B101A);
                    extractor.text(mc.font, comp, sw / 2 - mc.font.width(comp) / 2, ay + 1, 0xFFFFFFFF, true);
                }

                float cd = ChoqueEsferasClientManager.getDisplayedCooldownTicks();
                float charge = ChoqueEsferasClientManager.getTurboChargeProgress();
                boolean listo = charge >= 0.999F;
                int popY = Math.round(ChoqueEsferasClientManager.getTurboUsePopProgress() * 3.0F);
                int badgeW = 62;
                int badgeH = 26;
                int badgeX = Math.min(sw - badgeW - 6, sw / 2 + 104);
                int badgeY = sh - 34 - popY;
                int badgeBorder = listo ? 0xFF00E5FF : 0xAA4A5A70;

                extractor.fill(badgeX - 1, badgeY, badgeX + badgeW + 1, badgeY + badgeH, badgeBorder);
                extractor.fill(badgeX, badgeY - 1, badgeX + badgeW, badgeY + badgeH + 1, badgeBorder);
                extractor.fill(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, 0xCC0B101A);
                extractor.fill(badgeX + 1, badgeY, badgeX + badgeW - 1, badgeY + 1, listo ? 0x66FFFFFF : 0x22FFFFFF);

                int mx = badgeX + 4;
                int my = badgeY + 2;
                extractor.fill(mx + 2, my, mx + 14, my + 22, 0xFFE6EDF5);
                extractor.fill(mx + 1, my + 1, mx + 15, my + 21, 0xFFE6EDF5);
                extractor.fill(mx, my + 2, mx + 16, my + 20, 0xFFE6EDF5);

                extractor.fill(mx + 2, my + 1, mx + 14, my + 21, 0xFF141C28);
                extractor.fill(mx + 1, my + 2, mx + 15, my + 20, 0xFF141C28);

                extractor.fill(mx + 2, my + 2, mx + 7, my + 10, 0xFF1E293B);
                extractor.fill(mx + 9, my + 2, mx + 14, my + 10, 0xFF1E293B);
                if (listo) {
                    boolean pulseBright = ((System.currentTimeMillis() / 220L) & 1L) == 0L;
                    int rmbCol = pulseBright ? 0xFF3BF3FF : 0xFF00C9E8;
                    extractor.fill(mx + 9, my + 2, mx + 14, my + 10, rmbCol);
                    extractor.fill(mx + 10, my + 3, mx + 13, my + 5, 0x99FFFFFF);
                } else {
                    int fillH = Math.round(8.0F * charge);
                    if (fillH > 0) {
                        extractor.fill(mx + 9, my + 10 - fillH, mx + 14, my + 10, 0xFF00A8C6);
                    }
                }
                extractor.fill(mx + 7, my + 1, mx + 9, my + 10, 0xFF0B101A);
                extractor.fill(mx + 7, my + 3, mx + 9, my + 7, 0xFFCBD5E1);
                extractor.fill(mx + 1, my + 10, mx + 15, my + 11, 0xFFE6EDF5);

                Component labelComp = listo
                        ? Component.literal("§b§lTURBO")
                        : Component.literal(String.format("§7%.1fs", cd / 20.0F));
                int tx = mx + 20;
                int ty = badgeY + 9;
                extractor.text(mc.font, labelComp, tx, ty, 0xFFFFFFFF, true);
            }
        }

        if (PescaTesorosClientManager.isHudVisible()) {
            PescaTesorosSyncPayload pt = PescaTesorosClientManager.getPayload();
            if (pt != null) {
                boolean aturdido = PescaTesorosClientManager.getDisplayedStunTicks() > 0.0F
                        || pt.estadoCanaLocal() == PescaTesorosSyncPayload.CANA_ATURDIDO;
                boolean cargando = PescaTesorosClientManager.isCharging();
                boolean lista = !aturdido && pt.estadoCanaLocal() == PescaTesorosSyncPayload.CANA_LISTA;
                float power = cargando ? PescaTesorosClientManager.getChargePower() : 0.0F;

                int badgeW = aturdido ? 76 : 68;
                int badgeH = 26;
                int badgeX = Math.min(sw - badgeW - 6, sw / 2 + 104);
                int badgeY = sh - 34;
                int badgeBorder = aturdido ? 0xFFFF3B30 : (cargando ? 0xFFFFD700 : (lista ? 0xFF00E5FF : 0xAA4A5A70));

                extractor.fill(badgeX - 1, badgeY, badgeX + badgeW + 1, badgeY + badgeH, badgeBorder);
                extractor.fill(badgeX, badgeY - 1, badgeX + badgeW, badgeY + badgeH + 1, badgeBorder);
                extractor.fill(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, 0xCC0B101A);
                extractor.fill(badgeX + 1, badgeY, badgeX + badgeW - 1, badgeY + 1, (lista || cargando) ? 0x66FFFFFF : 0x22FFFFFF);

                int mx = badgeX + 4;
                int my = badgeY + 2;
                extractor.fill(mx + 2, my, mx + 14, my + 22, 0xFFE6EDF5);
                extractor.fill(mx + 1, my + 1, mx + 15, my + 21, 0xFFE6EDF5);
                extractor.fill(mx, my + 2, mx + 16, my + 20, 0xFFE6EDF5);
                extractor.fill(mx + 2, my + 1, mx + 14, my + 21, 0xFF141C28);
                extractor.fill(mx + 1, my + 2, mx + 15, my + 20, 0xFF141C28);
                extractor.fill(mx + 2, my + 2, mx + 7, my + 10, 0xFF1E293B);
                extractor.fill(mx + 9, my + 2, mx + 14, my + 10, 0xFF1E293B);
                if (aturdido) {
                    extractor.fill(mx + 9, my + 2, mx + 14, my + 10, 0xFFB91C1C);
                } else if (cargando) {
                    extractor.fill(mx + 9, my + 2, mx + 14, my + 10, 0xFFFFD700);
                    extractor.fill(mx + 10, my + 3, mx + 13, my + 5, 0xAAFFFFFF);
                } else if (lista) {
                    boolean pulseBright = ((System.currentTimeMillis() / 240L) & 1L) == 0L;
                    extractor.fill(mx + 9, my + 2, mx + 14, my + 10, pulseBright ? 0xFF3BF3FF : 0xFF00C9E8);
                    extractor.fill(mx + 10, my + 3, mx + 13, my + 5, 0x99FFFFFF);
                } else {
                    extractor.fill(mx + 9, my + 6, mx + 14, my + 10, 0xFF475569);
                }
                extractor.fill(mx + 7, my + 1, mx + 9, my + 10, 0xFF0B101A);
                extractor.fill(mx + 7, my + 3, mx + 9, my + 7, 0xFFCBD5E1);
                extractor.fill(mx + 1, my + 10, mx + 15, my + 11, 0xFFE6EDF5);

                int tx = mx + 20;
                if (aturdido) {
                    extractor.text(mc.font, Component.literal("§c§lATURDIDO"), tx, badgeY + 9, 0xFFFFFFFF, true);
                } else {
                    int segW = 12;
                    int segGap = 2;
                    int segY = badgeY + 14;
                    int segH = 8;
                    int activeLane = !cargando ? 0 : (power <= 0.33F ? 1 : (power <= 0.67F ? 2 : 3));
                    String laneHeader = cargando
                            ? ("§e§lC" + activeLane)
                            : (lista ? "§b1 §8| §b2 §8| §b3" : "§7...");
                    extractor.text(mc.font, Component.literal(laneHeader), tx, badgeY + 4, 0xFFFFFFFF, true);
                    for (int s = 1; s <= 3; s++) {
                        int sx = tx + (s - 1) * (segW + segGap);
                        int bg = 0xFF1E293B;
                        extractor.fill(sx, segY, sx + segW, segY + segH, bg);
                        if (cargando) {
                            float minP = s == 1 ? 0.0F : (s == 2 ? 0.33F : 0.67F);
                            float maxP = s == 1 ? 0.33F : (s == 2 ? 0.67F : 1.0F);
                            float frac = Math.max(0.0F, Math.min(1.0F, (power - minP) / (maxP - minP)));
                            if (frac > 0.0F) {
                                int col = s == 1 ? 0xFF22D3EE : (s == 2 ? 0xFFFACC15 : 0xFFFF9F1C);
                                int fw = Math.max(1, Math.round(segW * frac));
                                extractor.fill(sx, segY, sx + fw, segY + segH, col);
                            }
                        } else if (lista) {
                            extractor.fill(sx, segY + segH - 2, sx + segW, segY + segH, 0x6600E5FF);
                        }
                    }
                }
            }
        }

        float ldFlashAlpha = LugoDiceClientManager.getFeedbackFlashAlpha();
        if (ldFlashAlpha > 0.01F) {
            int ldRgb = LugoDiceClientManager.getFeedbackFlashRgb() & 0x00FFFFFF;
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (ldFlashAlpha * f * f * 255.0F)));
                int col = (a << 24) | ldRgb;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        if (LugoDiceClientManager.isHudVisible()) {
            LugoDiceSyncPayload ld = LugoDiceClientManager.getPayload();
            if (ld != null) {
                int fase = ld.fase();
                boolean esOrden = fase == LugoDiceSyncPayload.FASE_ORDEN_BLANCA || fase == LugoDiceSyncPayload.FASE_ORDEN_ROJA;
                LugoDiceSyncPayload.EstadoJugador local = LugoDiceClientManager.getLocalEstado();
                float prog = LugoDiceClientManager.getProgress();

                double ldGuiScale = mc.getWindow().getGuiScale();
                if (ldGuiScale <= 0.0D) {
                    ldGuiScale = 1.0D;
                }
                int ldTopHeartsY = Math.max(8, (int) Math.round(10.0D / ldGuiScale * 2.0D));
                int ldMaxVidas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
                int ldHeartsH = (ldMaxVidas <= 5)
                        ? Math.max(10, (int) Math.round(34.0D / ldGuiScale))
                        : (Math.max(18, (int) Math.round(48.0D / ldGuiScale)) + 11);

                int curY = ldTopHeartsY + ldHeartsH + 30;
                if (esOrden) {
                    int barW = Math.min(168, sw - 40);
                    int barH = 7;
                    int barX = (sw - barW) / 2;
                    int barRgb = prog < 0.45F ? 0x2EE66B : (prog < 0.72F ? 0xF5C542 : 0xFF3B30);
                    int borderCol = 0xFF000000 | barRgb;
                    extractor.fill(barX - 1, curY - 1, barX + barW + 1, curY + barH + 1, borderCol);
                    extractor.fill(barX, curY, barX + barW, curY + barH, 0xCC0B101A);
                    int fillW = Math.max(0, Math.min(barW, Math.round(barW * Math.max(0.0F, 1.0F - prog))));
                    if (fillW > 0) {
                        extractor.fill(barX, curY, barX + fillW, curY + barH, borderCol);
                        extractor.fill(barX, curY, barX + fillW, curY + 2, 0x66FFFFFF);
                    }
                    curY += barH + 6;
                }

                String badge = null;
                if (LugoDiceClientManager.isPostAmagueBannerVisible()) {
                    badge = "§e§l¡ERA UN AMAGUE!";
                } else if (local != null && local.resultado() == LugoDiceSyncPayload.RESULTADO_ACIERTO) {
                    badge = "§a§l¡CORRECTO!";
                } else if (ld.totalSalas() > 1) {
                    badge = "§b§lSALA " + ld.salaActual() + "/" + ld.totalSalas();
                }
                if (badge != null) {
                    Component badgeComp = Component.literal(badge);
                    int bw = mc.font.width(badgeComp) + 12;
                    int bx = (sw - bw) / 2;
                    extractor.fill(bx, curY - 1, bx + bw, curY + 11, 0xB80B101A);
                    extractor.text(mc.font, badgeComp, sw / 2 - mc.font.width(badgeComp) / 2, curY + 1, 0xFFFFFFFF, true);
                }

                int btnW = Math.min(138, Math.max(96, sw / 4));
                int btnH = 22;
                int btnY = sh - 46;
                int leftX = 12;
                int rightX = sw - btnW - 12;

                int localChoice = LugoDiceClientManager.getDisplayedLocalChoice();
                boolean selBlanca = localChoice == LugoDiceSyncPayload.ELECCION_BLANCA;
                boolean selRoja = localChoice == LugoDiceSyncPayload.ELECCION_ROJA;
                boolean acerto = local != null && local.resultado() == LugoDiceSyncPayload.RESULTADO_ACIERTO;

                int leftBorder = selBlanca ? (acerto ? 0xFF2EE66B : 0xFFFFFFFF) : 0xAACCCCCC;
                int leftBg = selBlanca ? (acerto ? 0xD8143B22 : 0xD8484D56) : 0xB80B101A;
                extractor.fill(leftX - 1, btnY - 1, leftX + btnW + 1, btnY + btnH + 1, leftBorder);
                extractor.fill(leftX, btnY, leftX + btnW, btnY + btnH, leftBg);
                Component leftTxt = Component.literal("§f§l[CLIC IZQ] §fBLANCA");
                extractor.text(mc.font, leftTxt, leftX + (btnW - mc.font.width(leftTxt)) / 2, btnY + 7, 0xFFFFFFFF, true);

                int rightBorder = selRoja ? (acerto ? 0xFF2EE66B : 0xFFFF3B30) : 0xAAC83232;
                int rightBg = selRoja ? (acerto ? 0xD8143B22 : 0xD85A1818) : 0xB80B101A;
                extractor.fill(rightX - 1, btnY - 1, rightX + btnW + 1, btnY + btnH + 1, rightBorder);
                extractor.fill(rightX, btnY, rightX + btnW, btnY + btnH, rightBg);
                Component rightTxt = Component.literal("§cROJA §c§l[CLIC DER]");
                extractor.text(mc.font, rightTxt, rightX + (btnW - mc.font.width(rightTxt)) / 2, btnY + 7, 0xFFFFFFFF, true);
            }
        }

        float pmImpactAlpha = PaginasMortalesClientManager.getImpactVignetteAlpha();
        if (pmImpactAlpha > 0.01F) {
            PaginasMortalesSyncPayload pm = PaginasMortalesClientManager.getPayload();
            int pmRgb = (pm != null && pm.jugadorAplastado()) ? 0xD92323 : 0x2EE66B;
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (pmImpactAlpha * f * f * 255.0F)));
                int col = (a << 24) | pmRgb;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        if (PaginasMortalesClientManager.isHudBarActive()) {
            PaginasMortalesSyncPayload pm = PaginasMortalesClientManager.getPayload();
            if (pm != null) {
                float prog = PaginasMortalesClientManager.getProgress();
                boolean enCaida = pm.fase() == PaginasMortalesSyncPayload.FASE_CAIDA;
                float remFrac = enCaida ? 0.0F : Math.max(0.0F, 1.0F - prog);
                int cardW = Math.min(196, sw - 28);
                int cardH = 28;
                int cardX = (sw - cardW) / 2;
                int cardY = sh - 124;

                int barRgb = enCaida ? 0xFF3B30 : (prog < 0.45F ? 0x2EE66B : (prog < 0.72F ? 0xF5C542 : 0xFF7A1A));
                int borderCol = 0xFF000000 | barRgb;
                extractor.fill(cardX - 1, cardY - 1, cardX + cardW + 1, cardY + cardH + 1, borderCol);
                extractor.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xCC0B101A);

                String txt = enCaida
                        ? "§c§lPAGINA #" + pm.ronda() + " §8| §fTIER " + pm.tier() + " §cCAYENDO!"
                        : "§e§lPAGINA #" + pm.ronda() + " §8| §fTIER " + pm.tier();
                Component label = Component.literal(txt);
                extractor.text(mc.font, label, sw / 2 - mc.font.width(label) / 2, cardY + 5, 0xFFFFFFFF, true);

                int barW = cardW - 20;
                int barH = 7;
                int barX = cardX + 10;
                int barY = cardY + 17;
                extractor.fill(barX, barY, barX + barW, barY + barH, 0xAA18202C);
                int fillW = enCaida ? barW : Math.max(0, Math.min(barW, Math.round(barW * remFrac)));
                if (fillW > 0) {
                    extractor.fill(barX, barY, barX + fillW, barY + barH, borderCol);
                    extractor.fill(barX, barY, barX + fillW, barY + 2, 0x66FFFFFF);
                }
            }
        }

        float cmRedAlpha = ConstruirMemoriaClientManager.getRedVignetteAlpha();
        if (cmRedAlpha > 0.01F) {
            int edgeH = Math.max(16, sh / 5);
            int edgeW = Math.max(16, sw / 5);
            int steps = 5;
            for (int i = 0; i < steps; i++) {
                float f = 1.0F - ((float) i / (float) steps);
                int a = Math.max(0, Math.min(255, (int) (cmRedAlpha * f * f * 255.0F)));
                int col = (a << 24) | 0xD92323;
                int yOff = (edgeH * i) / steps;
                int yStep = Math.max(1, edgeH / steps);
                extractor.fill(0, yOff, sw, yOff + yStep, col);
                extractor.fill(0, sh - yOff - yStep, sw, sh - yOff, col);
                int xOff = (edgeW * i) / steps;
                int xStep = Math.max(1, edgeW / steps);
                extractor.fill(xOff, 0, xOff + xStep, sh, col);
                extractor.fill(sw - xOff - xStep, 0, sw - xOff, sh, col);
            }
        }

        if (ConstruirMemoriaClientManager.isHudBarActive()) {
            ConstruirMemoriaSyncPayload cm = ConstruirMemoriaClientManager.getPayload();
            int pct = ConstruirMemoriaClientManager.getDisplayedPercent();
            int cardW = Math.min(204, sw - 28);
            int cardH = 30;
            int cardX = (sw - cardW) / 2;
            int cardY = sh - 108;

            int barRgb = 0x00E5FF;
            String verdict = "ESCANEANDO...";
            String vCode = "§b§l";
            if (cm != null && cm.fase() == ConstruirMemoriaSyncPayload.FASE_RESULTADO_RONDA) {
                int res = cm.estadoResultado();
                if (res == ConstruirMemoriaSyncPayload.RESULTADO_PERFECTO) {
                    barRgb = 0xFFD700;
                    verdict = "PERFECTO";
                    vCode = "§6§l";
                } else if (res == ConstruirMemoriaSyncPayload.RESULTADO_ELIMINADO) {
                    barRgb = 0xFF3B30;
                    verdict = "ELIMINADO";
                    vCode = "§c§l";
                } else {
                    barRgb = 0x2EE66B;
                    verdict = "APROBADO";
                    vCode = "§a§l";
                }
            } else if (pct >= 100) {
                barRgb = 0xFFD700;
            } else if (pct >= 70) {
                barRgb = 0x2EE66B;
            }

            int borderCol = 0xFF000000 | barRgb;
            extractor.fill(cardX - 1, cardY - 1, cardX + cardW + 1, cardY + cardH + 1, borderCol);
            extractor.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xC80B101A);

            Component label = Component.literal(vCode + verdict + " §8| §f" + pct + "%");
            extractor.text(mc.font, label, sw / 2 - mc.font.width(label) / 2, cardY + 5, 0xFFFFFFFF, true);

            int barW = cardW - 20;
            int barH = 8;
            int barX = cardX + 10;
            int barY = cardY + 17;
            extractor.fill(barX, barY, barX + barW, barY + barH, 0xAA18202C);
            int fillW = Math.max(0, Math.min(barW, (barW * pct) / 100));
            if (fillW > 0) {
                extractor.fill(barX, barY, barX + fillW, barY + barH, borderCol);
                extractor.fill(barX, barY, barX + fillW, barY + 2, 0x66FFFFFF);
            }
        }
        if (SplashToonClientManager.isHudVerdictActive()) {
            SplashToonSyncPayload st = SplashToonClientManager.getPayload();
            int pctN = SplashToonClientManager.getDisplayedNaranja();
            int pctC = SplashToonClientManager.getDisplayedCian();
            boolean enRevelacion = st != null && st.fase() == SplashToonSyncPayload.FASE_REVELACION_GANADOR;
            int ganador = st != null ? st.equipoGanador() : SplashToonSyncPayload.GANADOR_EMPATE;

            int cardW = Math.min(236, sw - 28);
            int cardH = 36;
            int cardX = (sw - cardW) / 2;
            int cardY = sh - 104;

            int borderCol = 0xFFD7A82E;
            String labelTxt = "§e§lCONTEO FINAL";
            if (enRevelacion) {
                if (ganador == SplashToonSyncPayload.GANADOR_NARANJA) {
                    borderCol = 0xFFFF8C1A;
                    labelTxt = "§6§lGANADOR: EQUIPO NARANJA §8(§6" + pctN + "% §7vs §b" + pctC + "%§8)";
                } else if (ganador == SplashToonSyncPayload.GANADOR_CIAN) {
                    borderCol = 0xFF1AD9E6;
                    labelTxt = "§b§lGANADOR: EQUIPO CIAN §8(§6" + pctN + "% §7vs §b" + pctC + "%§8)";
                } else {
                    borderCol = 0xFFFFD700;
                    labelTxt = "§e§lEMPATE §8(§6" + pctN + "% §7vs §b" + pctC + "%§8)";
                }
            }

            extractor.fill(cardX - 1, cardY - 1, cardX + cardW + 1, cardY + cardH + 1, borderCol);
            extractor.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xCC0B101A);

            Component label = Component.literal(labelTxt);
            extractor.text(mc.font, label, sw / 2 - mc.font.width(label) / 2, cardY + 5, 0xFFFFFFFF, true);

            int barW = cardW - 20;
            int barH = 11;
            int barX = cardX + 10;
            int barY = cardY + 18;
            extractor.fill(barX, barY, barX + barW, barY + barH, 0xAA18202C);

            int wN = Math.max(0, Math.min(barW, (barW * pctN) / 100));
            int wC = Math.max(0, Math.min(barW - wN, (barW * pctC) / 100));
            if (wN > 0) {
                extractor.fill(barX, barY, barX + wN, barY + barH, 0xFFFF8C1A);
                int hi = (enRevelacion && ganador == SplashToonSyncPayload.GANADOR_NARANJA) ? 0x99FFFFFF : 0x44FFFFFF;
                extractor.fill(barX, barY, barX + wN, barY + 2, hi);
            }
            if (wC > 0) {
                extractor.fill(barX + barW - wC, barY, barX + barW, barY + barH, 0xFF1AD9E6);
                int hi = (enRevelacion && ganador == SplashToonSyncPayload.GANADOR_CIAN) ? 0x99FFFFFF : 0x44FFFFFF;
                extractor.fill(barX + barW - wC, barY, barX + barW, barY + 2, hi);
            }
            int midX = barX + barW / 2;
            extractor.fill(midX, barY - 1, midX + 1, barY + barH + 1, 0xAAFFFFFF);

            if (!enRevelacion) {
                Component txtN = Component.literal("§6§l" + pctN + "%");
                Component txtC = Component.literal("§b§l" + pctC + "%");
                extractor.text(mc.font, txtN, barX + 3, barY + 2, 0xFFFFFFFF, true);
                extractor.text(mc.font, txtC, barX + barW - mc.font.width(txtC) - 3, barY + 2, 0xFFFFFFFF, true);
            }
        }
        double guiScale = mc.getWindow().getGuiScale();
        if (guiScale <= 0.0D) {
            guiScale = 1.0D;
        }

        int topHeartsY = Math.max(8, (int) Math.round(10.0D / guiScale * 2.0D));
        int maximas = VidasClientState.isSincronizado() ? VidasClientState.getVidasMaximas() : 3;
        int heartsBlockH = (maximas <= 5)
                ? Math.max(10, (int) Math.round(34.0D / guiScale))
                : (Math.max(18, (int) Math.round(48.0D / guiScale)) + 11);

        MomentoLugoHudPayload data = MomentoLugoClientState.getPayload();
        if (data != null && data.active() && data.fase() == 1) {
            int y = topHeartsY + heartsBlockH + 6;
            int seg = Math.max(0, data.segundosRestantes());
            String colorTiempo = seg <= 10 ? "§c§l" : "§e§l";
            String texto = "§6§lMomento Lugo §7inicia en " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60);
            Component comp = Component.literal(texto);
            int x = sw / 2 - mc.font.width(comp) / 2;
            extractor.text(mc.font, comp, x, y, 0xFFFFFFFF, true);
            return;
        }
        if (data != null && data.active() && data.fase() == 3) {
            int y = topHeartsY + heartsBlockH + 6;
            int seg = Math.max(0, data.segundosRestantes());
            String colorTiempo = seg <= 10 ? "§c§l" : "§e§l";
            String titulo = (data.titulo() != null && !data.titulo().isBlank()) ? data.titulo() : "Momento Lugo";
            Component topComp = Component.literal("§6§l" + titulo + " §8| " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60));
            extractor.text(mc.font, topComp, sw / 2 - mc.font.width(topComp) / 2, y, 0xFFFFFFFF, true);
            if (data.subtitulo() != null && !data.subtitulo().isBlank()) {
                Component subComp = Component.literal(data.subtitulo());
                extractor.text(mc.font, subComp, sw / 2 - mc.font.width(subComp) / 2, y + 11, 0xFFFFFFFF, true);
            }
            return;
        }

        MomentoLugoBriefingPayload briefing = MomentoLugoClientState.getBriefingPayload();
        if (briefing == null || !briefing.active()) {
            return;
        }

        int topY = topHeartsY + heartsBlockH + 6;
        int seg = Math.max(0, briefing.segundosRestantes());
        String colorTiempo = seg <= 5 ? "§c§l" : "§e§l";
        Component topComp = Component.literal("§6§l" + briefing.nombreMinijuego() + " §7inicia en " + colorTiempo + String.format("%02d:%02d", seg / 60, seg % 60));
        extractor.text(mc.font, topComp, sw / 2 - mc.font.width(topComp) / 2, topY, 0xFFFFFFFF, true);

        float scale = 0.85F;
        int panelW = Math.min(180, Math.max(150, sw / 3));
        int padLeft = 8;
        int padRight = 7;
        int padY = 7;
        int innerScaledW = Math.max(80, (int) ((panelW - padLeft - padRight) / scale));

        List<FormattedCharSequence> objLines = mc.font.split(
                Component.literal("§e" + briefing.objetivo()),
                innerScaledW
        );
        List<List<FormattedCharSequence>> ruleBlocks = new ArrayList<>();
        int totalRuleLines = 0;
        if (briefing.reglas() != null) {
            for (String regla : briefing.reglas()) {
                List<FormattedCharSequence> wrapped = mc.font.split(
                        Component.literal("§6• §f" + regla),
                        innerScaledW
                );
                ruleBlocks.add(wrapped);
                totalRuleLines += wrapped.size();
            }
        }
        List<FormattedCharSequence> footerLines = mc.font.split(
                Component.literal("§7" + briefing.infoPodio()),
                innerScaledW
        );

        int lineH = 10;
        int ruleBlockGaps = Math.max(0, ruleBlocks.size() - 1) * 2;
        int scaledContentH = 11 + 3 + objLines.size() * lineH + 4
                + totalRuleLines * lineH + ruleBlockGaps + 5 + footerLines.size() * lineH;

        int panelH = padY * 2 + (int) Math.ceil(scaledContentH * scale);
        int panelX = sw - panelW - 8;
        int panelY = Math.max(46, (sh - panelH) / 2 - 10);

        extractor.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0x880A0D14);
        extractor.fill(panelX, panelY, panelX + 2, panelY + panelH, 0xFFE6B422);

        extractor.pose().pushMatrix();
        extractor.pose().translate(panelX + padLeft, panelY + padY);
        extractor.pose().scale(scale, scale);

        int curY = 0;
        extractor.text(mc.font, Component.literal("§6§l✦ INSTRUCCIONES"), 0, curY, 0xFFFFFFFF, true);
        curY += 11 + 3;

        for (FormattedCharSequence seq : objLines) {
            extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
            curY += lineH;
        }
        curY += 4;

        for (int i = 0; i < ruleBlocks.size(); i++) {
            for (FormattedCharSequence seq : ruleBlocks.get(i)) {
                extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
                curY += lineH;
            }
            if (i + 1 < ruleBlocks.size()) {
                curY += 2;
            }
        }
        curY += 5;

        for (FormattedCharSequence seq : footerLines) {
            extractor.text(mc.font, seq, 0, curY, 0xFFFFFFFF, true);
            curY += lineH;
        }

        extractor.pose().popMatrix();
    }
}
