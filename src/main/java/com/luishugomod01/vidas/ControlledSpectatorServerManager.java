package com.luishugomod01.vidas;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.entity.HombreRocaEntity;
import com.luishugomod01.entity.RocaProyectilEntity;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.network.MuerteFantasmaPayload;
import com.luishugomod01.network.SpectatorSyncPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.caliz.CalizSangreManager;
import com.luishugomod01.ruleta.CursosActivos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class ControlledSpectatorServerManager {

    public static final long DURACION_RESPAWN_TICKS = 102L;
    public static final int MODE_NONE = 0;
    public static final int MODE_TIMER = 1;
    public static final int MODE_WAIT_OGUH = 2;
    public static final int MODE_PERMANENT = 3;
    public static final int MODE_LUGO = 4;

    private static final class SpectatorEntry {
        int mode;
        UUID targetUuid;
        ResourceKey<Level> anchorDim;
        double anchorX;
        double anchorY;
        double anchorZ;
        float returnYRot;
        float returnXRot;
        int returnGameModeId;
        long respawnAtTick;
        boolean pendingRespawnOnJoin;
        UUID lastSentTargetUuid;
        int lastSentMode = -1;
        int lastSentAliveCount = -1;
    }

    private static final Map<UUID, SpectatorEntry> ESTADOS = new HashMap<>();
    private static final Set<UUID> PROCESANDO_MUERTE = new HashSet<>();

    private ControlledSpectatorServerManager() {
    }

    public static boolean estaEnEspectadorControlado(UUID uuid) {
        return uuid != null && ESTADOS.containsKey(uuid);
    }

    public static void limpiarEstadoEnMemoria() {
        ESTADOS.clear();
        PROCESANDO_MUERTE.clear();
    }

    public static void onServerStarted(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        ESTADOS.clear();
        Map<UUID, ControlledSpectatorSavedData.TempSpectatorRecord> cargados =
                ControlledSpectatorSavedData.get(srv.overworld()).getMapaCopia();
        long now = srv.getTickCount();
        boolean oguhActivo = MomentoOguhServerManager.isSecuenciaActiva();
        for (Map.Entry<UUID, ControlledSpectatorSavedData.TempSpectatorRecord> e : cargados.entrySet()) {
            UUID uuid = e.getKey();
            ControlledSpectatorSavedData.TempSpectatorRecord rec = e.getValue();
            if (rec == null || (rec.mode() != MODE_TIMER && rec.mode() != MODE_WAIT_OGUH)) {
                continue;
            }
            SpectatorEntry entry = new SpectatorEntry();
            entry.mode = rec.mode();
            Identifier dimId = Identifier.tryParse(rec.returnDim());
            entry.anchorDim = dimId != null ? ResourceKey.create(Registries.DIMENSION, dimId) : Level.OVERWORLD;
            entry.anchorX = rec.x();
            entry.anchorY = rec.y();
            entry.anchorZ = rec.z();
            entry.returnYRot = rec.yRot();
            entry.returnXRot = rec.xRot();
            if (rec.mode() == MODE_WAIT_OGUH && !oguhActivo) {
                entry.pendingRespawnOnJoin = true;
            } else if (rec.mode() == MODE_TIMER) {
                if (rec.ticksRestantes() <= 0) {
                    entry.pendingRespawnOnJoin = true;
                } else {
                    entry.respawnAtTick = now + rec.ticksRestantes();
                }
            }
            ESTADOS.put(uuid, entry);
        }
    }

    public static void guardarPersistente(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        long now = srv.getTickCount();
        Map<UUID, ControlledSpectatorSavedData.TempSpectatorRecord> out = new HashMap<>();
        for (Map.Entry<UUID, SpectatorEntry> e : ESTADOS.entrySet()) {
            SpectatorEntry entry = e.getValue();
            if (entry == null || (entry.mode != MODE_TIMER && entry.mode != MODE_WAIT_OGUH)) {
                continue;
            }
            int ticksRestantes = entry.mode == MODE_TIMER
                    ? (int) Math.max(0L, entry.respawnAtTick - now)
                    : 0;
            String dim = entry.anchorDim != null ? entry.anchorDim.identifier().toString() : Level.OVERWORLD.identifier().toString();
            out.put(e.getKey(), new ControlledSpectatorSavedData.TempSpectatorRecord(
                    entry.mode,
                    ticksRestantes,
                    entry.mode == MODE_WAIT_OGUH,
                    dim,
                    entry.anchorX,
                    entry.anchorY,
                    entry.anchorZ,
                    entry.returnYRot,
                    entry.returnXRot
            ));
        }
        ControlledSpectatorSavedData.get(srv.overworld()).reemplazarTodos(out);
    }

    public static void onServerStopping(MinecraftServer srv) {
        guardarPersistente(srv);
        limpiarEstadoEnMemoria();
    }

    public static void limpiarPersistente(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        ControlledSpectatorSavedData.get(srv.overworld()).limpiarTodos();
    }

    public static void manejarMuerteSinPantalla(ServerPlayer sp, DamageSource damageSource, Component deathMessageOverride, Runnable dropLootCallback) {
        if (sp == null) {
            return;
        }
        UUID uuid = sp.getUUID();
        if (!PROCESANDO_MUERTE.add(uuid)) {
            return;
        }
        try {
            if (!(sp.level() instanceof ServerLevel sLvl)) {
                return;
            }
            MinecraftServer srv = sLvl.getServer();

            Component deathMessage = deathMessageOverride != null
                    ? deathMessageOverride
                    : sp.getCombatTracker().getDeathMessage();

            sp.gameEvent(GameEvent.ENTITY_DIE);

            if (sLvl.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)) {
                PlayerTeam team = sp.getTeam();
                if (team == null || team.getDeathMessageVisibility() == Team.Visibility.ALWAYS) {
                    srv.getPlayerList().broadcastSystemMessage(deathMessage, false);
                } else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
                    srv.getPlayerList().broadcastSystemToTeam(sp, deathMessage);
                } else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM) {
                    srv.getPlayerList().broadcastSystemToAllExceptTeam(sp, deathMessage);
                }
            }

            if (sLvl.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
                for (Mob mob : sLvl.getEntitiesOfClass(Mob.class, sp.getBoundingBox().inflate(32.0))) {
                    if (mob instanceof NeutralMob neutral && neutral.isAngryAt(sp, sLvl)) {
                        neutral.playerDied(sLvl, sp);
                    }
                }
            }

            Ruleta_Hardcore.removerCadenasVacio(sp);
            if (dropLootCallback != null) {
                dropLootCallback.run();
            }

            if (!sLvl.getGameRules().get(GameRules.KEEP_INVENTORY)) {
                sp.experienceLevel = 0;
                sp.experienceProgress = 0.0f;
                sp.totalExperience = 0;
            }

            sLvl.getScoreboard().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, sp, ScoreAccess::increment);
            LivingEntity killer = sp.getKillCredit();
            if (killer != null) {
                sp.awardStat(Stats.ENTITY_KILLED_BY.get(killer.getType()));
                killer.awardKillScore(sp, damageSource);
            }

            sp.awardStat(Stats.DEATHS);
            sp.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
            sp.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
            Ruleta_Hardcore.reiniciarDescansoJugador(sp);
            com.luishugomod01.entity.ParasitoSculkEntity.liberarSiEstaPoseido(sp);
            sp.setLastDeathLocation(Optional.of(GlobalPos.of(sLvl.dimension(), sp.blockPosition())));

            sp.stopRiding();
            sp.clearFire();
            sp.setTicksFrozen(0);
            sp.setAirSupply(sp.getMaxAirSupply());
            sp.removeAllEffects();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.fallDistance = 0.0f;
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().setFoodLevel(20);
            sp.getFoodData().setSaturation(5.0f);

            if (damageSource.getEntity() instanceof HombreRocaEntity || damageSource.getDirectEntity() instanceof RocaProyectilEntity) {
                sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), Ruleta_Hardcore.HOMBRE_ROCA_KILL_SOUND, SoundSource.HOSTILE, 2.0F, 1.0F);
            }

            int nuevasVidas = 1;
            if (sp instanceof VidasJugadorAccessor accessor) {
                if (!accessor.ruleta$isVidasInicializadas()) {
                    accessor.ruleta$setVidas(CursosActivos.getVidasIniciales());
                    accessor.ruleta$setVidasInicializadas(true);
                }
                int vidasActuales = accessor.ruleta$getVidas();
                nuevasVidas = Math.max(0, vidasActuales - 1);
                accessor.ruleta$setVidas(nuevasVidas);
                Ruleta_Hardcore.sincronizarVidasJugador(sp);
            }

            sp.setGameMode(GameType.SPECTATOR);

            SpectatorEntry entry = new SpectatorEntry();
            entry.anchorDim = sLvl.dimension();
            entry.anchorX = sp.getX();
            entry.anchorY = sp.getY();
            entry.anchorZ = sp.getZ();

            if (nuevasVidas <= 0) {
                entry.mode = MODE_PERMANENT;
                entry.respawnAtTick = 0L;
            } else if (MomentoOguhServerManager.isSecuenciaActiva()) {
                entry.mode = MODE_WAIT_OGUH;
                entry.respawnAtTick = 0L;
            } else {
                entry.mode = MODE_TIMER;
                entry.respawnAtTick = srv.getTickCount() + DURACION_RESPAWN_TICKS;
            }

            ESTADOS.put(uuid, entry);
            if (entry.mode == MODE_TIMER || entry.mode == MODE_WAIT_OGUH) {
                guardarPersistente(srv);
            }

            if (entry.mode == MODE_TIMER) {
                entry.targetUuid = null;
                enviarSyncTimer(sp, entry);
            } else {
                sp.setCamera(sp);
                List<ServerPlayer> vivos = entry.mode == MODE_LUGO
                    ? obtenerObjetivosLugo(srv, uuid)
                    : obtenerObjetivosVivos(srv, uuid);
                ServerPlayer inicial = vivos.isEmpty() ? null : vivos.getFirst();
                entry.targetUuid = inicial != null ? inicial.getUUID() : null;
                sincronizarPosicionYSync(sp, entry, inicial, vivos.size(), srv, true);
            }

            MomentoOguhServerManager.onPlayerDeath(sp, srv);

            MuerteFantasmaPayload muertePayload = new MuerteFantasmaPayload(
                    uuid,
                    sp.getScoreboardName(),
                    deathMessage,
                    nuevasVidas,
                    CursosActivos.getVidasIniciales(),
                    nuevasVidas <= 0
            );
            for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, muertePayload);
            }

            if (nuevasVidas <= 0) {
                sp.sendSystemMessage(Component.literal("§4§l[PermaRuleta] ☠ ¡Te has quedado sin vidas! Has sido eliminado y ahora estás en modo Espectador permanente."));
                srv.getPlayerList().broadcastSystemMessage(
                        Component.literal("§4§l☠ [PermaRuleta] §c" + sp.getScoreboardName() + " ha perdido su última vida y ha sido eliminado permanentemente."),
                        false
                );
            } else {
                sp.sendSystemMessage(Component.literal("§c§l[PermaRuleta] ♥ Has muerto. Te quedan §e§l" + nuevasVidas + " §cvidas."));
                srv.getPlayerList().broadcastSystemMessage(
                        Component.literal("§c[PermaRuleta] " + sp.getScoreboardName() + " perdió una vida. Vidas restantes: §e" + nuevasVidas),
                        false
                );
            }

            if (CursosActivos.isRuletaAutomatica()) {
                Ruleta_Hardcore.programarGiroAutomaticoTrasMuerte(srv);
            }

            reasignarObservadoresDe(srv, uuid);
        } finally {
            PROCESANDO_MUERTE.remove(uuid);
        }
    }

    public static void tick(MinecraftServer srv) {
        if (ESTADOS.isEmpty() || srv == null) {
            return;
        }
        long currentTick = srv.getTickCount();
        List<UUID> uuids = new ArrayList<>(ESTADOS.keySet());
        for (UUID uuid : uuids) {
            SpectatorEntry entry = ESTADOS.get(uuid);
            if (entry == null) {
                continue;
            }
            ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);

            if (entry.mode == MODE_TIMER && currentTick >= entry.respawnAtTick) {
                if (sp != null && !sp.hasDisconnected()) {
                    respawnearJugadorEnSpawn(sp, srv);
                } else {
                    entry.pendingRespawnOnJoin = true;
                    guardarPersistente(srv);
                }
                continue;
            }

            if (entry.mode == MODE_WAIT_OGUH && !MomentoOguhServerManager.isSecuenciaActiva()) {
                if (sp != null && !sp.hasDisconnected()) {
                    respawnearJugadorEnSpawn(sp, srv);
                } else {
                    entry.pendingRespawnOnJoin = true;
                    guardarPersistente(srv);
                }
                continue;
            }

            if (sp == null || sp.hasDisconnected()) {
                continue;
            }

            if (sp.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
                sp.setGameMode(GameType.SPECTATOR);
            }
            if (entry.mode == MODE_TIMER) {
                continue;
            }

            List<ServerPlayer> vivos = entry.mode == MODE_LUGO
                    ? obtenerObjetivosLugo(srv, uuid)
                    : obtenerObjetivosVivos(srv, uuid);
            ServerPlayer target = buscarObjetivoValido(vivos, entry.targetUuid);
            if (target == null && !vivos.isEmpty()) {
                target = vivos.getFirst();
                entry.targetUuid = target.getUUID();
            } else if (target == null) {
                entry.targetUuid = null;
            }

            if (target != null) {
                sp.setCamera(sp);
            }

            boolean forceSync = (currentTick % 5 == 0);
            sincronizarPosicionYSync(sp, entry, target, vivos.size(), srv, forceSync);
        }
    }

    public static void cambiarObjetivo(ServerPlayer sp, MinecraftServer srv, int delta) {
        if (sp == null || srv == null) {
            return;
        }
        SpectatorEntry entry = ESTADOS.get(sp.getUUID());
        if (entry == null || entry.mode == MODE_TIMER) {
            return;
        }
        List<ServerPlayer> vivos = entry.mode == MODE_LUGO
                ? obtenerObjetivosLugo(srv, sp.getUUID())
                : obtenerObjetivosVivos(srv, sp.getUUID());
        if (vivos.isEmpty()) {
            entry.targetUuid = null;
            sincronizarPosicionYSync(sp, entry, null, 0, srv, true);
            return;
        }
        if (vivos.size() == 1) {
            ServerPlayer unico = vivos.getFirst();
            entry.targetUuid = unico.getUUID();
            sincronizarPosicionYSync(sp, entry, unico, 1, srv, true);
            return;
        }

        int currentIndex = -1;
        if (entry.targetUuid != null) {
            for (int i = 0; i < vivos.size(); i++) {
                if (vivos.get(i).getUUID().equals(entry.targetUuid)) {
                    currentIndex = i;
                    break;
                }
            }
        }
        int step = delta >= 0 ? 1 : -1;
        int nextIndex = currentIndex < 0 ? 0 : Math.floorMod(currentIndex + step, vivos.size());
        ServerPlayer nextTarget = vivos.get(nextIndex);
        entry.targetUuid = nextTarget.getUUID();
        sincronizarPosicionYSync(sp, entry, nextTarget, vivos.size(), srv, true);
    }

    public static void alFinalizarMomentoOguh(MinecraftServer srv) {
        if (ESTADOS.isEmpty() || srv == null) {
            return;
        }
        for (UUID uuid : new ArrayList<>(ESTADOS.keySet())) {
            SpectatorEntry entry = ESTADOS.get(uuid);
            if (entry == null || entry.mode != MODE_WAIT_OGUH) {
                continue;
            }
            ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                if (sp instanceof VidasJugadorAccessor acc && acc.ruleta$getVidas() <= 0) {
                    entry.mode = MODE_PERMANENT;
                    List<ServerPlayer> vivos = entry.mode == MODE_LUGO
                    ? obtenerObjetivosLugo(srv, uuid)
                    : obtenerObjetivosVivos(srv, uuid);
                    ServerPlayer target = buscarObjetivoValido(vivos, entry.targetUuid);
                    if (target == null && !vivos.isEmpty()) {
                        target = vivos.getFirst();
                    }
                    entry.targetUuid = target != null ? target.getUUID() : null;
                    sincronizarPosicionYSync(sp, entry, target, vivos.size(), srv, true);
                } else {
                    respawnearJugadorEnSpawn(sp, srv);
                }
            } else {
                entry.pendingRespawnOnJoin = true;
            }
        }
        guardarPersistente(srv);
    }

    public static void respawnearJugadorEnSpawn(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        ESTADOS.remove(sp.getUUID());
        guardarPersistente(srv);
        ServerPlayNetworking.send(sp, SpectatorSyncPayload.inactivo());

        if (sp instanceof VidasJugadorAccessor acc && acc.ruleta$isVidasInicializadas() && acc.ruleta$getVidas() <= 0) {
            return;
        }

        TeleportTransition transition = sp.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
        ServerLevel destLevel = transition.newLevel() != null ? transition.newLevel() : srv.overworld();
        Vec3 pos = transition.position();

        sp.teleportTo(destLevel, pos.x, pos.y, pos.z, Set.of(), transition.yRot(), transition.xRot(), true);
        sp.setCamera(sp);
        sp.setGameMode(GameType.SURVIVAL);
        sp.clearFire();
        sp.setTicksFrozen(0);
        sp.setAirSupply(sp.getMaxAirSupply());
        sp.removeAllEffects();
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0f;
        CalizSangreManager.aplicarModificadorVida(sp);
        sp.setHealth(sp.getMaxHealth());
        sp.getFoodData().setFoodLevel(20);
        sp.getFoodData().setSaturation(5.0f);
        sp.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 4, false, false, false));
        sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false, false));
        Ruleta_Hardcore.aplicarMochilaMaldita(sp);
        reengancharEspectadoresSinObjetivo(srv);
    }

    public static void salirDeEspectadorControlado(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        ESTADOS.remove(sp.getUUID());
        if (sp.level() instanceof ServerLevel sLvl) {
            guardarPersistente(sLvl.getServer());
        }
        if (!sp.hasDisconnected() && sp.connection != null) {
            ServerPlayNetworking.send(sp, SpectatorSyncPayload.inactivo());
        }
        if (sp.level() instanceof ServerLevel sLvl) {
            reengancharEspectadoresSinObjetivo(sLvl.getServer());
        }
    }

    public static void onPlayerJoin(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        UUID uuid = sp.getUUID();
        SpectatorEntry entry = ESTADOS.get(uuid);
        boolean sinVidas = sp instanceof VidasJugadorAccessor acc
                && acc.ruleta$isVidasInicializadas()
                && acc.ruleta$getVidas() <= 0;

        if (entry != null) {
            boolean listoPorTimer = entry.mode == MODE_TIMER && srv.getTickCount() >= entry.respawnAtTick;
            boolean listoPorOguh = entry.mode == MODE_WAIT_OGUH && !MomentoOguhServerManager.isSecuenciaActiva();
            if (!sinVidas && (entry.pendingRespawnOnJoin || listoPorTimer || listoPorOguh)) {
                respawnearJugadorEnSpawn(sp, srv);
                return;
            }
            if (sinVidas) {
                entry.mode = MODE_PERMANENT;
                entry.pendingRespawnOnJoin = false;
            }
            sp.setGameMode(GameType.SPECTATOR);
            if (entry.mode == MODE_TIMER) {
                entry.targetUuid = null;
                enviarSyncTimer(sp, entry);
                return;
            }
            sp.setCamera(sp);
            List<ServerPlayer> vivos = entry.mode == MODE_LUGO
                    ? obtenerObjetivosLugo(srv, uuid)
                    : obtenerObjetivosVivos(srv, uuid);
            ServerPlayer target = buscarObjetivoValido(vivos, entry.targetUuid);
            if (target == null && !vivos.isEmpty()) {
                target = vivos.getFirst();
            }
            entry.targetUuid = target != null ? target.getUUID() : null;
            sincronizarPosicionYSync(sp, entry, target, vivos.size(), srv, true);
            return;
        }

        if (sinVidas) {
            SpectatorEntry perm = new SpectatorEntry();
            perm.mode = MODE_PERMANENT;
            perm.anchorDim = sp.level().dimension();
            perm.anchorX = sp.getX();
            perm.anchorY = sp.getY();
            perm.anchorZ = sp.getZ();
            ESTADOS.put(uuid, perm);
            sp.setGameMode(GameType.SPECTATOR);
            sp.setCamera(sp);
            List<ServerPlayer> vivos = obtenerObjetivosVivos(srv, uuid);
            ServerPlayer target = vivos.isEmpty() ? null : vivos.getFirst();
            perm.targetUuid = target != null ? target.getUUID() : null;
            sincronizarPosicionYSync(sp, perm, target, vivos.size(), srv, true);
            return;
        }

        ServerPlayNetworking.send(sp, SpectatorSyncPayload.inactivo());
        reengancharEspectadoresSinObjetivo(srv);
    }

    public static void onPlayerDisconnect(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        if (estaEspecteandoMomentoLugo(sp.getUUID())) {
            salirEspecteoMomentoLugo(sp, srv);
            return;
        }
        reasignarObservadoresDe(srv, sp.getUUID());
    }

    public static boolean estaEspecteandoMomentoLugo(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        SpectatorEntry entry = ESTADOS.get(uuid);
        return entry != null && entry.mode == MODE_LUGO;
    }

    public static void iniciarEspecteoMomentoLugo(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        UUID uuid = sp.getUUID();
        SpectatorEntry entry = new SpectatorEntry();
        entry.mode = MODE_LUGO;
        entry.anchorDim = sp.level().dimension();
        entry.anchorX = sp.getX();
        entry.anchorY = sp.getY();
        entry.anchorZ = sp.getZ();
        entry.returnYRot = sp.getYRot();
        entry.returnXRot = sp.getXRot();
        entry.returnGameModeId = sp.gameMode.getGameModeForPlayer().getId();
        ESTADOS.put(uuid, entry);

        sp.setGameMode(GameType.SPECTATOR);
        sp.setCamera(sp);
        List<ServerPlayer> vivos = obtenerObjetivosLugo(srv, uuid);
        ServerPlayer target = vivos.isEmpty() ? null : vivos.getFirst();
        entry.targetUuid = target != null ? target.getUUID() : null;
        sincronizarPosicionYSync(sp, entry, target, vivos.size(), srv, true);
    }

    public static void salirEspecteoMomentoLugoSinTeleporte(ServerPlayer sp) {
        if (sp == null) {
            return;
        }
        SpectatorEntry entry = ESTADOS.get(sp.getUUID());
        if (entry == null || entry.mode != MODE_LUGO) {
            return;
        }
        ESTADOS.remove(sp.getUUID());
        if (!sp.hasDisconnected() && sp.connection != null) {
            ServerPlayNetworking.send(sp, SpectatorSyncPayload.inactivo());
            sp.setCamera(sp);
        }
    }

    public static void salirEspecteoMomentoLugo(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        SpectatorEntry entry = ESTADOS.get(sp.getUUID());
        if (entry == null || entry.mode != MODE_LUGO) {
            return;
        }
        ESTADOS.remove(sp.getUUID());
        if (!sp.hasDisconnected() && sp.connection != null) {
            ServerPlayNetworking.send(sp, SpectatorSyncPayload.inactivo());
            ServerLevel dest = entry.anchorDim != null ? srv.getLevel(entry.anchorDim) : null;
            if (dest == null) {
                dest = srv.overworld();
            }
            sp.setCamera(sp);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.teleportTo(dest, entry.anchorX, entry.anchorY, entry.anchorZ, Set.of(), entry.returnYRot, entry.returnXRot, true);
            sp.setGameMode(GameType.byId(entry.returnGameModeId));
            sp.setDeltaMovement(Vec3.ZERO);
            sp.resetFallDistance();
            sp.needsSync = true;
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false, false));
            sp.sendOverlayMessage(Component.empty());
            sp.connection.send(new ClientboundClearTitlesPacket(true));
        }
    }

    public static void reasignarObservadoresMomentoLugo(MinecraftServer srv, UUID objetivoCaido) {
        if (srv == null || ESTADOS.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, SpectatorEntry> e : new ArrayList<>(ESTADOS.entrySet())) {
            SpectatorEntry entry = e.getValue();
            if (entry == null || entry.mode != MODE_LUGO) {
                continue;
            }
            UUID specUuid = e.getKey();
            if (specUuid.equals(objetivoCaido)) {
                continue;
            }
            if (objetivoCaido.equals(entry.targetUuid)) {
                ServerPlayer spec = srv.getPlayerList().getPlayer(specUuid);
                if (spec != null && !spec.hasDisconnected()) {
                    List<ServerPlayer> vivos = obtenerObjetivosLugo(srv, specUuid);
                    ServerPlayer nuevo = vivos.isEmpty() ? null : vivos.getFirst();
                    entry.targetUuid = nuevo != null ? nuevo.getUUID() : null;
                    sincronizarPosicionYSync(spec, entry, nuevo, vivos.size(), srv, true);
                } else {
                    entry.targetUuid = null;
                }
            }
        }
    }

    public static void finalizarTodosEspectadoresMomentoLugo(MinecraftServer srv) {
        if (srv == null || ESTADOS.isEmpty()) {
            return;
        }
        for (UUID uuid : new ArrayList<>(ESTADOS.keySet())) {
            SpectatorEntry entry = ESTADOS.get(uuid);
            if (entry != null && entry.mode == MODE_LUGO) {
                ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
                if (sp != null) {
                    salirEspecteoMomentoLugo(sp, srv);
                } else {
                    ESTADOS.remove(uuid);
                }
            }
        }
    }

    private static List<ServerPlayer> obtenerObjetivosLugo(MinecraftServer srv, UUID excluirUuid) {
        List<ServerPlayer> list = new ArrayList<>();
        for (ServerPlayer p : MomentoLugoServerManager.getParticipantesVivos(srv)) {
            if (!p.getUUID().equals(excluirUuid)) {
                list.add(p);
            }
        }
        list.sort(Comparator.comparing(ServerPlayer::getScoreboardName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ServerPlayer::getUUID));
        return list;
    }

    private static void reasignarObservadoresDe(MinecraftServer srv, UUID objetivoCaido) {
        for (Map.Entry<UUID, SpectatorEntry> e : new ArrayList<>(ESTADOS.entrySet())) {
            UUID specUuid = e.getKey();
            if (specUuid.equals(objetivoCaido)) {
                continue;
            }
            SpectatorEntry entry = e.getValue();
            if (entry != null && objetivoCaido.equals(entry.targetUuid)) {
                ServerPlayer spec = srv.getPlayerList().getPlayer(specUuid);
                if (spec != null && !spec.hasDisconnected()) {
                    List<ServerPlayer> vivos = obtenerObjetivosVivos(srv, specUuid);
                    ServerPlayer nuevo = vivos.isEmpty() ? null : vivos.getFirst();
                    entry.targetUuid = nuevo != null ? nuevo.getUUID() : null;
                    sincronizarPosicionYSync(spec, entry, nuevo, vivos.size(), srv, true);
                } else {
                    entry.targetUuid = null;
                }
            }
        }
    }

    private static void reengancharEspectadoresSinObjetivo(MinecraftServer srv) {
        if (ESTADOS.isEmpty() || srv == null) {
            return;
        }
        for (Map.Entry<UUID, SpectatorEntry> e : new ArrayList<>(ESTADOS.entrySet())) {
            SpectatorEntry entry = e.getValue();
            if (entry == null || entry.mode == MODE_TIMER || entry.targetUuid != null) {
                continue;
            }
            UUID specUuid = e.getKey();
            ServerPlayer spec = srv.getPlayerList().getPlayer(specUuid);
            if (spec == null || spec.hasDisconnected()) {
                continue;
            }
            List<ServerPlayer> vivos = obtenerObjetivosVivos(srv, specUuid);
            if (!vivos.isEmpty()) {
                ServerPlayer target = vivos.getFirst();
                entry.targetUuid = target.getUUID();
                spec.setCamera(spec);
                sincronizarPosicionYSync(spec, entry, target, vivos.size(), srv, true);
            }
        }
    }

    private static List<ServerPlayer> obtenerObjetivosVivos(MinecraftServer srv, UUID excluirUuid) {
        List<ServerPlayer> list = new ArrayList<>();
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            if (p.getUUID().equals(excluirUuid)) {
                continue;
            }
            if (p.hasDisconnected() || !p.isAlive() || p.isSpectator() || p.isCreative()) {
                continue;
            }
            if (ESTADOS.containsKey(p.getUUID())) {
                continue;
            }
            list.add(p);
        }
        list.sort(Comparator.comparing(ServerPlayer::getScoreboardName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ServerPlayer::getUUID));
        return list;
    }

    private static ServerPlayer buscarObjetivoValido(List<ServerPlayer> vivos, UUID targetUuid) {
        if (targetUuid == null) {
            return null;
        }
        for (ServerPlayer p : vivos) {
            if (p.getUUID().equals(targetUuid)) {
                return p;
            }
        }
        return null;
    }

    private static void enviarSyncTimer(ServerPlayer sp, SpectatorEntry entry) {
        String dimId = entry.anchorDim != null ? entry.anchorDim.identifier().toString() : Level.OVERWORLD.identifier().toString();
        ServerPlayNetworking.send(sp, new SpectatorSyncPayload(
                true,
                MODE_TIMER,
                SpectatorSyncPayload.EMPTY_UUID,
                "",
                0,
                entry.anchorX,
                entry.anchorY,
                entry.anchorZ,
                dimId
        ));
    }

    private static void sincronizarPosicionYSync(
            ServerPlayer sp,
            SpectatorEntry entry,
            ServerPlayer target,
            int aliveCount,
            MinecraftServer srv,
            boolean forceSync
    ) {
        if (target != null && target.level() instanceof ServerLevel tLvl) {
            Set<Relative> rotRelatives = Set.of(Relative.Y_ROT, Relative.X_ROT);
            double tx = target.getX();
            double ty = target.getY() + 1.8;
            double tz = target.getZ();
            if (sp.level() != tLvl || sp.distanceToSqr(tx, ty, tz) > 2.25) {
                sp.teleportTo(tLvl, tx, ty, tz, rotRelatives, 0.0f, 0.0f, false);
            }
            sp.setDeltaMovement(Vec3.ZERO);
        }

        UUID targetId = target != null ? target.getUUID() : SpectatorSyncPayload.EMPTY_UUID;
        boolean changed = forceSync
                || !targetId.equals(entry.lastSentTargetUuid)
                || entry.mode != entry.lastSentMode
                || aliveCount != entry.lastSentAliveCount;

        if (changed) {
            entry.lastSentTargetUuid = targetId;
            entry.lastSentMode = entry.mode;
            entry.lastSentAliveCount = aliveCount;
            String targetName = target != null ? target.getScoreboardName() : "";
            String dimId = entry.anchorDim != null ? entry.anchorDim.identifier().toString() : Level.OVERWORLD.identifier().toString();
            ServerPlayNetworking.send(sp, new SpectatorSyncPayload(
                    true,
                    entry.mode,
                    targetId,
                    targetName,
                    aliveCount,
                    entry.anchorX,
                    entry.anchorY,
                    entry.anchorZ,
                    dimId
            ));
        }
    }
}
