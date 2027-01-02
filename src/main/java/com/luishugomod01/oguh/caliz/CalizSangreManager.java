package com.luishugomod01.oguh.caliz;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.CalizSangreOrbePayload;
import com.luishugomod01.network.CalizSangreSyncPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.OguhCompletadoFeedback;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class CalizSangreManager {

    public static final int DURATION_TICKS = 3600;
    private static final float SOLO_META = 50.0f;
    private static final float MULTI_META_PER_PLAYER = 45.0f;
    private static final float MULTI_MIN_PERSONAL = 15.0f;
    private static final long EVAP_IDLE_SOLO_TICKS = 360L;
    private static final long EVAP_IDLE_MULTI_TICKS = 240L;
    private static final long EVAP_INTERVAL_TICKS = 40L;
    private static final float EVAP_RATE = 0.01f;
    private static final long VICTORIA_DELAY_TICKS = 60L;
    private static final long DEUDA_EXTENSION_MIN_TICKS = 500L;
    private static final long QUEBRADO_DISPLAY_TICKS = 80L;
    private static final long NIGHT_TRANSITION_TICKS = 40L;
    private static final double MIN_MAX_HEALTH_HP = 4.0D;
    private static final double ORB_MAX_DIST_SQR = 96.0D * 96.0D;
    private static final Identifier MAX_HEALTH_PENALTY_ID = Ruleta_Hardcore.id("caliz_sangre_penalizacion_vida");

    private static boolean active = false;
    private static boolean evaporando = false;
    private static boolean sellado = false;
    private static boolean quebrado = false;
    private static boolean victoriaInmediataDisparada = false;
    private static boolean aviso50Enviado = false;
    private static boolean aviso80Enviado = false;
    private static boolean avisoDeudaEnviado = false;
    private static boolean modoSolitario = false;
    private static boolean dirtySync = false;

    private static float progresoGlobalCorazones = 0.0f;
    private static float metaGlobalCorazones = SOLO_META;
    private static float minimoPersonalCorazones = SOLO_META;

    private static long tickInicio = 0L;
    private static long tickFin = 0L;
    private static long ultimoGolpeValidoTick = 0L;
    private static long proximoDrenajeTick = 0L;

    private static boolean nocheTemporalActiva = false;
    private static long originalClockTotalTicks = 0L;
    private static long targetMidnightTotalTicks = 0L;
    private static long nocheInicioTick = 0L;

    private static final Set<UUID> PARTICIPANTES = new HashSet<>();
    private static final Set<UUID> NOTIFICADOS_COMPLETADO = new HashSet<>();
    private static final Map<UUID, Float> APORTE_INDIVIDUAL = new HashMap<>();
    private static final Map<UUID, String> NOMBRES_CACHE = new HashMap<>();
    private static final Map<UUID, Float> ULTIMO_GOLPE_DELTA_PENDIENTE = new HashMap<>();

    private CalizSangreManager() {
    }

    public static boolean isActive() {
        return active;
    }

    public static float getProgresoGlobal() {
        return progresoGlobalCorazones;
    }

    public static float getMetaGlobal() {
        return metaGlobalCorazones;
    }

    public static float getMinimoPersonal() {
        return minimoPersonalCorazones;
    }

    public static float getAporteJugador(UUID uuid) {
        if (uuid == null) {
            return 0.0f;
        }
        return APORTE_INDIVIDUAL.getOrDefault(uuid, 0.0f);
    }

    public static boolean isEvaporando() {
        return evaporando;
    }

    public static boolean isSellado() {
        return sellado;
    }

    public static boolean isQuebrado() {
        return quebrado;
    }

    public static long getTickFin() {
        return tickFin;
    }

    public static int getSegundosRestantes(long currentTick) {
        long rem = Math.max(0L, tickFin - currentTick);
        return (int) ((rem + 19L) / 20L);
    }

    public static void limpiarEstadoEnMemoria() {
        active = false;
        evaporando = false;
        sellado = false;
        quebrado = false;
        victoriaInmediataDisparada = false;
        aviso50Enviado = false;
        aviso80Enviado = false;
        avisoDeudaEnviado = false;
        modoSolitario = false;
        dirtySync = false;
        progresoGlobalCorazones = 0.0f;
        metaGlobalCorazones = SOLO_META;
        minimoPersonalCorazones = SOLO_META;
        tickInicio = 0L;
        tickFin = 0L;
        ultimoGolpeValidoTick = 0L;
        proximoDrenajeTick = 0L;
        nocheTemporalActiva = false;
        originalClockTotalTicks = 0L;
        targetMidnightTotalTicks = 0L;
        nocheInicioTick = 0L;
        PARTICIPANTES.clear();
        NOTIFICADOS_COMPLETADO.clear();
        APORTE_INDIVIDUAL.clear();
        NOMBRES_CACHE.clear();
        ULTIMO_GOLPE_DELTA_PENDIENTE.clear();
    }

    public static void iniciar(MinecraftServer srv, List<ServerPlayer> vivos, long currentTick) {
        limpiarEstadoEnMemoria();
        if (srv == null) {
            return;
        }
        active = true;
        tickInicio = currentTick;
        tickFin = currentTick + DURATION_TICKS;
        ultimoGolpeValidoTick = currentTick;

        int n = Math.max(1, vivos.size());
        modoSolitario = (n == 1);
        if (modoSolitario) {
            metaGlobalCorazones = SOLO_META;
            minimoPersonalCorazones = SOLO_META;
        } else {
            metaGlobalCorazones = MULTI_META_PER_PLAYER * n;
            minimoPersonalCorazones = MULTI_MIN_PERSONAL;
        }

        for (ServerPlayer sp : vivos) {
            UUID id = sp.getUUID();
            PARTICIPANTES.add(id);
            APORTE_INDIVIDUAL.put(id, 0.0f);
            NOMBRES_CACHE.put(id, sp.getScoreboardName());
        }

        iniciarNocheTemporalSiEsDia(srv, currentTick);
        sincronizarTodos(srv, currentTick);
    }

    public static void detener(MinecraftServer srv) {
        if (srv != null) {
            restaurarNocheTemporal(srv);
            CalizSangreSyncPayload inactivo = CalizSangreSyncPayload.inactivo();
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(sp, inactivo);
            }
        }
        limpiarEstadoEnMemoria();
    }

    public static boolean tick(MinecraftServer srv, long currentTick) {
        if (!active || srv == null) {
            return false;
        }

        actualizarTransicionNoche(srv, currentTick);

        if (victoriaInmediataDisparada || quebrado) {
            if (dirtySync || currentTick % 4L == 0L) {
                sincronizarTodos(srv, currentTick);
            }
            return currentTick >= tickFin;
        }

        if (sellado) {
            if (todosVivosCumplenMinimo(srv)) {
                dispararVictoriaInmediata(srv, currentTick);
            }
        } else {
            long idleLimit = modoSolitario ? EVAP_IDLE_SOLO_TICKS : EVAP_IDLE_MULTI_TICKS;
            if (progresoGlobalCorazones > 0.0f && progresoGlobalCorazones < metaGlobalCorazones && (currentTick - ultimoGolpeValidoTick) >= idleLimit) {
                if (!evaporando) {
                    evaporando = true;
                    proximoDrenajeTick = currentTick + EVAP_INTERVAL_TICKS;
                    dirtySync = true;
                }
                if (currentTick >= proximoDrenajeTick) {
                    proximoDrenajeTick = currentTick + EVAP_INTERVAL_TICKS;
                    float drain = metaGlobalCorazones * EVAP_RATE;
                    progresoGlobalCorazones = Math.max(0.0f, progresoGlobalCorazones - drain);
                    if (progresoGlobalCorazones <= 0.0f) {
                        evaporando = false;
                    }
                    dirtySync = true;
                }
            } else if (evaporando) {
                evaporando = false;
                dirtySync = true;
            }
        }

        if (currentTick >= tickFin) {
            resolverEnCero(srv, currentTick);
            sincronizarTodos(srv, currentTick);
            return false;
        }

        if (dirtySync || currentTick % 4L == 0L) {
            sincronizarTodos(srv, currentTick);
        }
        return false;
    }

    public static void registrarDanoValido(LivingEntity victim, DamageSource source, float hpBefore, float hpAfter) {
        if (!active || quebrado || victim == null || source == null || hpBefore <= 0.0f) {
            return;
        }
        if (!(victim.level() instanceof ServerLevel sLvl)) {
            return;
        }
        MinecraftServer srv = sLvl.getServer();
        if (srv == null) {
            return;
        }
        if (!esVictimaHostilValida(victim)) {
            return;
        }
        if (esDanoProhibido(source)) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        if (sp.hasDisconnected() || !sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        if (source.getDirectEntity() != sp && !(source.getDirectEntity() instanceof Projectile)) {
            return;
        }

        UUID uuid = sp.getUUID();
        if (!PARTICIPANTES.isEmpty() && !PARTICIPANTES.contains(uuid)) {
            return;
        }

        float danoReal = Math.max(0.0f, hpBefore - Math.max(0.0f, hpAfter));
        float aporteHp = Math.min(danoReal, hpBefore);
        if (aporteHp <= 0.01f) {
            return;
        }

        float corazones = aporteHp / 2.0f;
        long currentTick = srv.getTickCount();

        if (sellado && APORTE_INDIVIDUAL.getOrDefault(uuid, 0.0f) >= minimoPersonalCorazones) {
            return;
        }

        evaporando = false;
        ultimoGolpeValidoTick = currentTick;
        PARTICIPANTES.add(uuid);
        NOMBRES_CACHE.put(uuid, sp.getScoreboardName());
        float prevAporte = APORTE_INDIVIDUAL.getOrDefault(uuid, 0.0f);
        APORTE_INDIVIDUAL.merge(uuid, corazones, Float::sum);
        float newAporte = APORTE_INDIVIDUAL.getOrDefault(uuid, 0.0f);
        ULTIMO_GOLPE_DELTA_PENDIENTE.merge(uuid, corazones, Float::sum);

        if (!sellado) {
            float prevRatio = metaGlobalCorazones > 0.0f ? (progresoGlobalCorazones / metaGlobalCorazones) : 0.0f;
            progresoGlobalCorazones = Math.min(metaGlobalCorazones, progresoGlobalCorazones + corazones);
            float newRatio = metaGlobalCorazones > 0.0f ? (progresoGlobalCorazones / metaGlobalCorazones) : 1.0f;

            if (!aviso50Enviado && prevRatio < 0.50f && newRatio >= 0.50f) {
                aviso50Enviado = true;
                anunciarHito(srv, "§cEl Caliz de Sangre ha alcanzado la mitad de su capacidad.", 0.85f);
            }
            if (!aviso80Enviado && prevRatio < 0.80f && newRatio >= 0.80f) {
                aviso80Enviado = true;
                anunciarHito(srv, "§6El Caliz de Sangre esta a punto de rebosar!", 1.18f);
            }
            if (progresoGlobalCorazones >= metaGlobalCorazones - 0.001f) {
                progresoGlobalCorazones = metaGlobalCorazones;
                sellado = true;
                evaporando = false;
                if (todosVivosCumplenMinimo(srv)) {
                    dispararVictoriaInmediata(srv, currentTick);
                } else {
                    for (ServerPlayer vivo : obtenerJugadoresSupervivenciaVivos(srv)) {
                        if (APORTE_INDIVIDUAL.getOrDefault(vivo.getUUID(), 0.0f) >= minimoPersonalCorazones - 0.001f
                                && NOTIFICADOS_COMPLETADO.add(vivo.getUUID())) {
                            OguhCompletadoFeedback.notificarCompletado(vivo);
                        }
                    }
                    if (tickFin - currentTick < DEUDA_EXTENSION_MIN_TICKS) {
                        tickFin = currentTick + DEUDA_EXTENSION_MIN_TICKS;
                    }
                    if (!avisoDeudaEnviado) {
                        avisoDeudaEnviado = true;
                        anunciarHito(srv, "§eEl Caliz de Sangre esta sellado, pero hay jugadores con DEUDA PERSONAL. Completen 15 corazones antes de 00:00.", 1.05f);
                    }
                }
            }
        } else {
            if (prevAporte < minimoPersonalCorazones - 0.001f
                    && newAporte >= minimoPersonalCorazones - 0.001f
                    && NOTIFICADOS_COMPLETADO.add(uuid)) {
                OguhCompletadoFeedback.notificarCompletado(sp);
            }
            if (!victoriaInmediataDisparada && todosVivosCumplenMinimo(srv)) {
                dispararVictoriaInmediata(srv, currentTick);
            }
        }

        float llenadoRatio = metaGlobalCorazones > 0.0f ? Mth.clamp(progresoGlobalCorazones / metaGlobalCorazones, 0.0f, 1.0f) : 0.0f;
        enviarOrbesCercanos(sLvl, victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(), corazones, uuid, llenadoRatio);
        dirtySync = true;
    }

    public static void sincronizarJugador(ServerPlayer player) {
        if (!active || player == null || player.hasDisconnected()) {
            return;
        }
        MinecraftServer srv = player.level().getServer();
        if (srv == null || srv.overworld() == null) {
            return;
        }
        List<CalizSangreSyncPayload.TopEntry> top3 = construirTop3();
        ServerPlayNetworking.send(player, construirPayload(player, srv.getTickCount(), top3, false));
    }

    public static void aplicarModificadorVida(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MinecraftServer srv = player.level().getServer();
        if (srv == null || srv.overworld() == null) {
            return;
        }
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) {
            return;
        }
        int perdidos = CalizSangreSavedData.get(srv.overworld()).getCorazonesPerdidos(player.getUUID());
        attr.removeModifier(MAX_HEALTH_PENALTY_ID);
        if (perdidos > 0) {
            double baseWithoutSelf = attr.getValue();
            double rawPenalty = -2.0D * perdidos;
            double maxAllowedPenalty = Math.min(0.0D, MIN_MAX_HEALTH_HP - baseWithoutSelf);
            double finalPenalty = Math.max(rawPenalty, maxAllowedPenalty);
            if (finalPenalty < 0.0D) {
                attr.addOrReplacePermanentModifier(new AttributeModifier(
                        MAX_HEALTH_PENALTY_ID,
                        finalPenalty,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }
        float maxHp = player.getMaxHealth();
        if (player.getHealth() > maxHp) {
            player.setHealth(maxHp);
        }
    }

    public static void limpiarCorazonesTodos(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        CalizSangreSavedData.get(srv.overworld()).limpiarTodos();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            aplicarModificadorVida(sp);
        }
    }

    public static boolean limpiarCorazonesJugador(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        MinecraftServer srv = player.level().getServer();
        if (srv == null) {
            return false;
        }
        boolean had = CalizSangreSavedData.get(srv.overworld()).limpiarJugador(player.getUUID());
        aplicarModificadorVida(player);
        return had;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> construirSubcomandoLimpiarCorazones() {
        return Commands.literal("limpiar_corazones")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .executes(ctx -> {
                    limpiarCorazonesTodos(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Corazones perdidos del Caliz de Sangre restaurados para todos los jugadores."), true);
                    return 1;
                })
                .then(Commands.argument("jugador", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "jugador");
                            limpiarCorazonesJugador(target);
                            ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Corazones perdidos del Caliz de Sangre restaurados para " + target.getScoreboardName() + "."), true);
                            return 1;
                        }));
    }

    private static void dispararVictoriaInmediata(MinecraftServer srv, long currentTick) {
        if (victoriaInmediataDisparada) {
            return;
        }
        victoriaInmediataDisparada = true;
        evaporando = false;
        sellado = true;
        tickFin = currentTick + VICTORIA_DELAY_TICKS;
        dirtySync = true;
        srv.getPlayerList().broadcastSystemMessage(
                Component.literal("§6El Caliz de Sangre ha sido colmado. Todos sobreviven."),
                false
        );
        if (!modoSolitario && !APORTE_INDIVIDUAL.isEmpty()) {
            List<CalizSangreSyncPayload.TopEntry> top = construirTop3();
            if (!top.isEmpty()) {
                CalizSangreSyncPayload.TopEntry mvp = top.getFirst();
                String amt = Math.abs(mvp.corazones() - Math.rint(mvp.corazones())) < 0.05f
                        ? String.valueOf(Math.round(mvp.corazones()))
                        : String.format(java.util.Locale.ROOT, "%.1f", mvp.corazones());
                srv.getPlayerList().broadcastSystemMessage(
                        Component.literal("§eMayor aportador: §f" + mvp.nombre() + " §7(" + amt + " corazones)"),
                        false
                );
            }
        }
        if (NOTIFICADOS_COMPLETADO.isEmpty()) {
            OguhCompletadoFeedback.notificarCompletadoATodos(srv);
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                NOTIFICADOS_COMPLETADO.add(sp.getUUID());
            }
        } else {
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                if (NOTIFICADOS_COMPLETADO.add(sp.getUUID())) {
                    OguhCompletadoFeedback.notificarCompletado(sp);
                }
            }
        }
    }

    public static boolean debeCastigarAlFinal(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        if (!sellado) {
            return true;
        }
        return APORTE_INDIVIDUAL.getOrDefault(uuid, 0.0f) < minimoPersonalCorazones - 0.001f;
    }

    private static void resolverEnCero(MinecraftServer srv, long currentTick) {
        CalizSangreSavedData data = CalizSangreSavedData.get(srv.overworld());
        if (!sellado) {
            quebrado = true;
            evaporando = false;
            tickFin = currentTick + QUEBRADO_DISPLAY_TICKS;
            dirtySync = true;
            List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);
            for (ServerPlayer sp : vivos) {
                data.incrementarCorazonPerdido(sp.getUUID());
                aplicarModificadorVida(sp);
                MomentoOguhServerManager.marcarCastigadoLegalmente(sp.getUUID());
                sp.sendOverlayMessage(Component.literal("§4-1 CORAZON DE VIDA MAXIMA"));
            }
            reproducirSonidoQuiebre(srv);
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§cEl Caliz de Sangre quedo incompleto. Todos pierden 1 corazon de vida maxima."),
                    false
            );
            return;
        }

        List<ServerPlayer> deudores = new ArrayList<>();
        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            if (APORTE_INDIVIDUAL.getOrDefault(sp.getUUID(), 0.0f) < minimoPersonalCorazones - 0.001f) {
                deudores.add(sp);
            }
        }
        if (deudores.isEmpty()) {
            dispararVictoriaInmediata(srv, currentTick);
            return;
        }

        quebrado = true;
        evaporando = false;
        tickFin = currentTick + QUEBRADO_DISPLAY_TICKS;
        dirtySync = true;
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < deudores.size(); i++) {
            ServerPlayer sp = deudores.get(i);
            data.incrementarCorazonPerdido(sp.getUUID());
            aplicarModificadorVida(sp);
            MomentoOguhServerManager.marcarCastigadoLegalmente(sp.getUUID());
            sp.sendOverlayMessage(Component.literal("§4DEUDA IMPAGA: -1 CORAZON MAXIMO"));
            if (i > 0) {
                names.append(", ");
            }
            names.append(sp.getScoreboardName());
        }
        reproducirSonidoQuiebre(srv);
        srv.getPlayerList().broadcastSystemMessage(
                Component.literal("§cEl Caliz de Sangre se sello, pero no pagaron su deuda: §e" + names + "§c (-1 corazon de vida maxima)."),
                false
        );
    }

    private static void reproducirSonidoQuiebre(MinecraftServer srv) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0f, 0.7f);
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.45f, 0.6f);
        }
    }

    private static void anunciarHito(MinecraftServer srv, String mensaje, float pitch) {
        srv.getPlayerList().broadcastSystemMessage(Component.literal(mensaje), false);
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 0.85f, pitch);
        }
    }

    private static void enviarOrbesCercanos(
            ServerLevel level,
            double x,
            double y,
            double z,
            float corazones,
            UUID atacanteUuid,
            float llenadoRatio
    ) {
        String dimId = level.dimension().identifier().toString();
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(x, y, z) <= ORB_MAX_DIST_SQR) {
                boolean local = viewer.getUUID().equals(atacanteUuid);
                ServerPlayNetworking.send(viewer, new CalizSangreOrbePayload(
                        dimId, x, y, z, corazones, local, llenadoRatio
                ));
            }
        }
    }

    private static void sincronizarTodos(MinecraftServer srv, long currentTick) {
        dirtySync = false;
        List<CalizSangreSyncPayload.TopEntry> top3 = construirTop3();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, construirPayload(sp, currentTick, top3, true));
        }
    }

    private static CalizSangreSyncPayload construirPayload(
            ServerPlayer sp,
            long currentTick,
            List<CalizSangreSyncPayload.TopEntry> top3,
            boolean consumirDelta
    ) {
        UUID id = sp.getUUID();
        float delta = consumirDelta
                ? ULTIMO_GOLPE_DELTA_PENDIENTE.getOrDefault(id, 0.0f)
                : 0.0f;
        if (consumirDelta) {
            ULTIMO_GOLPE_DELTA_PENDIENTE.remove(id);
        }
        int remTicks = (int) Math.max(0L, tickFin - currentTick);
        return new CalizSangreSyncPayload(
                true,
                progresoGlobalCorazones,
                metaGlobalCorazones,
                APORTE_INDIVIDUAL.getOrDefault(id, 0.0f),
                minimoPersonalCorazones,
                evaporando,
                sellado,
                quebrado,
                remTicks,
                delta,
                top3
        );
    }

    private static List<CalizSangreSyncPayload.TopEntry> construirTop3() {
        List<Map.Entry<UUID, Float>> entries = new ArrayList<>(APORTE_INDIVIDUAL.entrySet());
        entries.sort(Comparator.comparing(Map.Entry<UUID, Float>::getValue).reversed()
                .thenComparing(e -> NOMBRES_CACHE.getOrDefault(e.getKey(), "")));
        List<CalizSangreSyncPayload.TopEntry> out = new ArrayList<>(3);
        int limit = Math.min(3, entries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<UUID, Float> e = entries.get(i);
            out.add(new CalizSangreSyncPayload.TopEntry(
                    NOMBRES_CACHE.getOrDefault(e.getKey(), "Jugador"),
                    e.getValue()
            ));
        }
        return out;
    }

    private static boolean todosVivosCumplenMinimo(MinecraftServer srv) {
        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            if (APORTE_INDIVIDUAL.getOrDefault(sp.getUUID(), 0.0f) < minimoPersonalCorazones - 0.001f) {
                return false;
            }
        }
        return true;
    }

    private static List<ServerPlayer> obtenerJugadoresSupervivenciaVivos(MinecraftServer srv) {
        List<ServerPlayer> res = new ArrayList<>();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.isAlive() && !sp.isSpectator() && !sp.isCreative() && !sp.hasDisconnected()) {
                res.add(sp);
            }
        }
        return res;
    }

    private static boolean esVictimaHostilValida(LivingEntity victim) {
        if (victim instanceof Player || victim instanceof TamableAnimal
                || victim instanceof AbstractVillager || victim instanceof ArmorStand) {
            return false;
        }
        if (victim.entityTags().contains("alucinacion_cordura")) {
            return false;
        }
        return victim instanceof Enemy || victim instanceof Monster;
    }

    private static boolean esDanoProhibido(DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.CAMPFIRE)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.THORNS)
                || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.FREEZE)
                || source.is(DamageTypes.STARVE)
                || source.is(DamageTypes.WITHER)
                || source.is(DamageTypes.STALAGMITE)
                || source.is(DamageTypes.FALLING_BLOCK)
                || source.is(DamageTypes.FLY_INTO_WALL);
    }

    private static void iniciarNocheTemporalSiEsDia(MinecraftServer srv, long currentTick) {
        Optional<Holder<WorldClock>> clockOpt = srv.overworld().dimensionType().defaultClock();
        if (clockOpt.isEmpty()) {
            return;
        }
        Holder<WorldClock> clock = clockOpt.get();
        long cur = srv.clockManager().getInstance(clock).totalTicks();
        long tod = Math.floorMod(cur, 24000L);
        if (tod < 13000L || tod > 23000L) {
            originalClockTotalTicks = cur;
            targetMidnightTotalTicks = (cur - tod) + 18000L;
            nocheInicioTick = currentTick;
            nocheTemporalActiva = true;
        }
    }

    private static void actualizarTransicionNoche(MinecraftServer srv, long currentTick) {
        if (!nocheTemporalActiva) {
            return;
        }
        long elapsed = currentTick - nocheInicioTick;
        if (elapsed > NIGHT_TRANSITION_TICKS) {
            return;
        }
        Optional<Holder<WorldClock>> clockOpt = srv.overworld().dimensionType().defaultClock();
        if (clockOpt.isEmpty()) {
            nocheTemporalActiva = false;
            return;
        }
        float t = Mth.clamp((float) elapsed / (float) NIGHT_TRANSITION_TICKS, 0.0f, 1.0f);
        long interp = Math.round(Mth.lerp((double) t, (double) originalClockTotalTicks, (double) targetMidnightTotalTicks));
        srv.clockManager().setTotalTicks(clockOpt.get(), interp);
    }

    private static void restaurarNocheTemporal(MinecraftServer srv) {
        if (!nocheTemporalActiva) {
            return;
        }
        long elapsed = Math.max(0L, srv.getTickCount() - nocheInicioTick);
        long restoreTicks = originalClockTotalTicks + elapsed;
        nocheTemporalActiva = false;
        Optional<Holder<WorldClock>> clockOpt = srv.overworld().dimensionType().defaultClock();
        clockOpt.ifPresent(clock -> srv.clockManager().setTotalTicks(clock, restoreTicks));
    }
}
