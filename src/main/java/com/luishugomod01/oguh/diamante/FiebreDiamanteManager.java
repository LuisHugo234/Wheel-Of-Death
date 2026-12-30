package com.luishugomod01.oguh.diamante;

import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.OguhCompletadoFeedback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FiebreDiamanteManager {

    public static final int DURATION_TICKS = 6000;
    private static final long CIERRE_ANTICIPADO_TICKS = 80L;
    private static final DustParticleOptions PARTICULA_DIAMANTE = new DustParticleOptions(0x2CF5FF, 1.35f);

    private static boolean active = false;
    private static boolean cierreAnticipadoIniciado = false;
    private static boolean castigoEjecutado = false;
    private static long tickFin = 0L;
    private static final Set<UUID> SALVADOS = new HashSet<>();

    private FiebreDiamanteManager() {
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isCierreAnticipado() {
        return cierreAnticipadoIniciado;
    }

    public static long getTickFin() {
        return tickFin;
    }

    public static boolean esJugadorSalvado(UUID uuid) {
        return uuid != null && SALVADOS.contains(uuid);
    }

    public static void iniciar(MinecraftServer srv, List<ServerPlayer> vivos, long currentTick) {
        active = true;
        cierreAnticipadoIniciado = false;
        castigoEjecutado = false;
        tickFin = currentTick + DURATION_TICKS;
        SALVADOS.clear();
    }

    public static boolean tick(MinecraftServer srv, long currentTick) {
        if (!active) {
            return true;
        }
        if (!cierreAnticipadoIniciado) {
            verificarVictoriaAnticipada(srv, currentTick);
        }
        if (currentTick >= tickFin) {
            if (!cierreAnticipadoIniciado && !castigoEjecutado) {
                castigoEjecutado = true;
                for (ServerPlayer sp : obtenerParticipantesVivos(srv)) {
                    if (!SALVADOS.contains(sp.getUUID())) {
                        MomentoOguhServerManager.aplicarCastigoFatalOguh(
                                sp,
                                "§cNO PICO UN DIAMANTE NATURAL A TIEMPO (-1 VIDA)",
                                Component.literal(sp.getScoreboardName() + " no encontro un diamante natural a tiempo en Fiebre del Diamante")
                        );
                    }
                }
            }
            return true;
        }
        return false;
    }

    public static void manejarBloqueRoto(ServerLevel serverLevel, ServerPlayer player, BlockPos pos, BlockState state) {
        if (serverLevel == null || pos == null || !DiamanteOguhSavedData.esMenaDiamante(state)) {
            return;
        }
        boolean eraColocada = DiamanteOguhSavedData.consumirSiEraColocada(serverLevel, pos);
        if (!active || player == null || !esParticipanteVivo(player)) {
            return;
        }
        if (SALVADOS.contains(player.getUUID())) {
            return;
        }
        if (eraColocada) {
            Component aviso = Component.literal("§cEsa mena fue colocada por un jugador. Debes picar una mena natural!");
            player.sendOverlayMessage(aviso);
            player.sendSystemMessage(aviso);
            return;
        }
        if (!player.hasCorrectToolForDrops(state)) {
            player.sendOverlayMessage(Component.literal("§cNecesitas pico de hierro o superior para cosechar el diamante."));
            return;
        }
        SALVADOS.add(player.getUUID());
        OguhCompletadoFeedback.notificarCompletado(player);
        Vec3 c = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        serverLevel.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 16, 0.45, 0.45, 0.45, 0.08);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y, c.z, 12, 0.50, 0.50, 0.50, 0.05);
        serverLevel.sendParticles(PARTICULA_DIAMANTE, c.x, c.y, c.z, 20, 0.50, 0.50, 0.50, 0.04);
        MinecraftServer srv = serverLevel.getServer();
        if (srv != null) {
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e" + player.getScoreboardName() + " §fha picado su diamante y esta §aa salvo."),
                    false
            );
            MomentoOguhServerManager.sincronizarHudJugadorInmediato(srv, player);
            verificarVictoriaAnticipada(srv, srv.getTickCount());
        }
    }

    private static void verificarVictoriaAnticipada(MinecraftServer srv, long currentTick) {
        if (srv == null || cierreAnticipadoIniciado) {
            return;
        }
        List<ServerPlayer> vivos = obtenerParticipantesVivos(srv);
        if (vivos.isEmpty()) {
            return;
        }
        for (ServerPlayer sp : vivos) {
            if (!SALVADOS.contains(sp.getUUID())) {
                return;
            }
        }
        cierreAnticipadoIniciado = true;
        tickFin = Math.min(tickFin, currentTick + CIERRE_ANTICIPADO_TICKS);
    }

    public static void detener() {
        limpiarEstadoEnMemoria();
    }

    public static void limpiarEstadoEnMemoria() {
        active = false;
        cierreAnticipadoIniciado = false;
        castigoEjecutado = false;
        tickFin = 0L;
        SALVADOS.clear();
    }

    private static boolean esParticipanteVivo(ServerPlayer p) {
        return p != null && p.isAlive() && !p.isSpectator() && !p.isCreative() && !p.hasDisconnected();
    }

    private static List<ServerPlayer> obtenerParticipantesVivos(MinecraftServer srv) {
        List<ServerPlayer> vivos = new ArrayList<>();
        if (srv == null) {
            return vivos;
        }
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (esParticipanteVivo(sp)) {
                vivos.add(sp);
            }
        }
        return vivos;
    }
}
