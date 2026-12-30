package com.luishugomod01.oguh.forja;

import com.luishugomod01.network.ForjaOguhSyncPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.OguhCompletadoFeedback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class ForjaOguhManager {

    public static final int DURATION_TICKS = 6000;
    public static final String DESCRIPCION_HUD = "Craftea tu objeto antes de 00:00. Quien no lo logre pierde 1 vida.";
    private static final long CIERRE_ANTICIPADO_TICKS = 80L;

    private static final List<Item> POOL_RECETAS = List.of(
            Items.CAKE,
            Items.BLAST_FURNACE,
            Items.LECTERN,
            Items.DISPENSER,
            Items.CRAFTER,
            Items.MAP,
            Items.HOPPER_MINECART,
            Items.TNT_MINECART,
            Items.ANVIL,
            Items.GLOW_ITEM_FRAME,
            Items.FERMENTED_SPIDER_EYE,
            Items.ARMOR_STAND,
            Items.BRICKS,
            Items.REPEATER,
            Items.CROSSBOW,
            Items.WRITABLE_BOOK,
            Items.TRAPPED_CHEST,
            Items.PUMPKIN_PIE,
            Items.OBSERVER,
            Items.COMPARATOR,
            Items.DAYLIGHT_DETECTOR,
            Items.REDSTONE_LAMP,
            Items.SOUL_CAMPFIRE,
            Items.COPPER_BULB.weathering().unaffected()
    );

    private static boolean active = false;
    private static boolean cierreAnticipadoIniciado = false;
    private static boolean castigoEjecutado = false;
    private static long tickFin = 0L;
    private static final Map<UUID, Item> objetivosPorJugador = new HashMap<>();
    private static final Map<UUID, Item> ultimaRecetaPorJugador = new HashMap<>();
    private static final List<Item> barajaDisponible = new ArrayList<>();
    private static final Set<UUID> SALVADOS = new HashSet<>();

    private ForjaOguhManager() {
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

    public static String getDescripcionHud() {
        return DESCRIPCION_HUD;
    }

    public static String getEstadoHud(UUID uuid) {
        return esJugadorSalvado(uuid) ? "A salvo" : "Pendiente";
    }

    public static void iniciar(MinecraftServer srv, List<ServerPlayer> vivos, long currentTick) {
        active = true;
        cierreAnticipadoIniciado = false;
        castigoEjecutado = false;
        tickFin = currentTick + DURATION_TICKS;
        objetivosPorJugador.clear();
        barajaDisponible.clear();
        SALVADOS.clear();
        rellenarBaraja();
        if (vivos != null) {
            for (ServerPlayer sp : vivos) {
                if (esParticipanteVivo(sp)) {
                    asignarObjetivoAJugador(sp, false);
                }
            }
        }
    }

    public static void enviarAvisosPrivadosIniciales(MinecraftServer srv) {
        if (!active || srv == null) {
            return;
        }
        for (ServerPlayer sp : obtenerParticipantesVivos(srv)) {
            Item obj = objetivosPorJugador.get(sp.getUUID());
            if (obj != null) {
                enviarAvisoPrivado(sp, obj);
            }
        }
    }

    public static void onPlayerJoin(MinecraftServer srv, ServerPlayer player) {
        if (!active || player == null || !esParticipanteVivo(player)) {
            return;
        }
        Item existente = objetivosPorJugador.get(player.getUUID());
        if (existente == null) {
            asignarObjetivoAJugador(player, true);
        } else {
            enviarPayloadJugador(player, existente);
        }
        if (srv != null) {
            MomentoOguhServerManager.sincronizarHudJugadorInmediato(srv, player);
        }
    }

    public static boolean tick(MinecraftServer srv, long currentTick) {
        if (!active) {
            return true;
        }
        for (ServerPlayer sp : obtenerParticipantesVivos(srv)) {
            if (!objetivosPorJugador.containsKey(sp.getUUID())) {
                asignarObjetivoAJugador(sp, true);
                MomentoOguhServerManager.sincronizarHudJugadorInmediato(srv, sp);
            }
        }
        if (!cierreAnticipadoIniciado) {
            verificarVictoriaAnticipada(srv, currentTick);
        }
        if (currentTick >= tickFin) {
            if (!cierreAnticipadoIniciado && !castigoEjecutado) {
                castigoEjecutado = true;
                String overlay = "§cNO CRAFTEO SU OBJETO A TIEMPO (-1 VIDA)";
                for (ServerPlayer sp : obtenerParticipantesVivos(srv)) {
                    if (!SALVADOS.contains(sp.getUUID())) {
                        Item obj = objetivosPorJugador.get(sp.getUUID());
                        Component causa = obj != null
                                ? Component.literal(sp.getScoreboardName() + " no crafteo ")
                                        .append(Component.translatable(obj.getDescriptionId()))
                                        .append(Component.literal(" a tiempo en Forja de Oguh"))
                                : Component.literal(sp.getScoreboardName() + " no crafteo su objeto a tiempo en Forja de Oguh");
                        MomentoOguhServerManager.aplicarCastigoFatalOguh(sp, overlay, causa);
                    }
                }
            }
            return true;
        }
        return false;
    }

    public static void onItemCrafted(ServerPlayer player, ItemStack craftedStack) {
        if (!active || player == null || craftedStack == null || craftedStack.isEmpty()) {
            return;
        }
        if (!esParticipanteVivo(player) || SALVADOS.contains(player.getUUID())) {
            return;
        }
        Item objetivo = objetivosPorJugador.get(player.getUUID());
        if (objetivo == null || !craftedStack.is(objetivo)) {
            return;
        }
        SALVADOS.add(player.getUUID());
        OguhCompletadoFeedback.notificarCompletado(player);
        ServerLevel serverLevel = (ServerLevel) player.level();
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.45, 0.55, 0.45, 0.05);
        serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.40, 0.50, 0.40, 0.07);
        MinecraftServer srv = serverLevel.getServer();
        if (srv != null) {
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e" + player.getScoreboardName() + " §fha crafteado su objeto y esta §aa salvo."),
                    false
            );
            MomentoOguhServerManager.sincronizarHudJugadorInmediato(srv, player);
            verificarVictoriaAnticipada(srv, srv.getTickCount());
        }
    }

    private static void rellenarBaraja() {
        barajaDisponible.addAll(POOL_RECETAS);
        Collections.shuffle(barajaDisponible, ThreadLocalRandom.current());
    }

    private static Item sacarRecetaParaJugador(UUID uuid) {
        if (barajaDisponible.isEmpty()) {
            rellenarBaraja();
        }
        Item previa = ultimaRecetaPorJugador.get(uuid);
        int idxElegido = 0;
        if (previa != null && barajaDisponible.size() > 1) {
            for (int i = 0; i < barajaDisponible.size(); i++) {
                if (barajaDisponible.get(i) != previa) {
                    idxElegido = i;
                    break;
                }
            }
        }
        return barajaDisponible.remove(idxElegido);
    }

    private static void asignarObjetivoAJugador(ServerPlayer player, boolean enviarAviso) {
        UUID uuid = player.getUUID();
        Item receta = sacarRecetaParaJugador(uuid);
        objetivosPorJugador.put(uuid, receta);
        ultimaRecetaPorJugador.put(uuid, receta);
        enviarPayloadJugador(player, receta);
        if (enviarAviso) {
            enviarAvisoPrivado(player, receta);
        }
    }

    private static void enviarAvisoPrivado(ServerPlayer player, Item item) {
        if (player == null || item == null || player.hasDisconnected() || player.connection == null) {
            return;
        }
        player.sendSystemMessage(
                Component.literal("Tu objeto: ").withStyle(ChatFormatting.YELLOW)
                        .append(Component.literal("Craftea ").withStyle(ChatFormatting.WHITE))
                        .append(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.AQUA))
                        .append(Component.literal(" antes de 00:00.").withStyle(ChatFormatting.WHITE))
        );
    }

    private static void enviarPayloadJugador(ServerPlayer player, Item item) {
        if (player == null || player.hasDisconnected() || player.connection == null) {
            return;
        }
        if (item == null) {
            ServerPlayNetworking.send(player, ForjaOguhSyncPayload.inactivo());
            return;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
        ServerPlayNetworking.send(player, new ForjaOguhSyncPayload(true, itemId));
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

    public static void detener(MinecraftServer srv) {
        active = false;
        cierreAnticipadoIniciado = false;
        castigoEjecutado = false;
        tickFin = 0L;
        objetivosPorJugador.clear();
        barajaDisponible.clear();
        SALVADOS.clear();
        if (srv != null) {
            ForjaOguhSyncPayload inactivo = ForjaOguhSyncPayload.inactivo();
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                if (sp != null && !sp.hasDisconnected() && sp.connection != null) {
                    ServerPlayNetworking.send(sp, inactivo);
                }
            }
        }
    }

    public static void limpiarEstadoEnMemoria() {
        detener(null);
        ultimaRecetaPorJugador.clear();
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
