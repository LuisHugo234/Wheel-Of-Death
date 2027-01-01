package com.luishugomod01.ruleta;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.BloodMoonSyncPayload;
import com.luishugomod01.network.ConejismoInvertSyncPayload;
import com.luishugomod01.network.RanaCamaraRollPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AntiRelogManager {

    public static final int PENALIDAD_FROGZILLA = 1;
    public static final int PENALIDAD_PARASITO = 2;

    private static final Map<UUID, Integer> SORDERA_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> CONEJISMO_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> RANA_ROLL_TICKS = new HashMap<>();
    private static final Map<UUID, Float> RANA_ROLL_ANGLE = new HashMap<>();
    private static final Map<UUID, Integer> COMBAT_LOG_CC = new HashMap<>();

    private AntiRelogManager() {
    }

    public static Map<UUID, Integer> getSorderaTicks() {
        return SORDERA_TICKS;
    }

    public static Map<UUID, Integer> getConejismoTicks() {
        return CONEJISMO_TICKS;
    }

    public static Map<UUID, Integer> getRanaRollTicks() {
        return RANA_ROLL_TICKS;
    }

    public static Map<UUID, Float> getRanaRollAngles() {
        return RANA_ROLL_ANGLE;
    }

    public static Map<UUID, Integer> getCombatLogCcPenalties() {
        return COMBAT_LOG_CC;
    }

    public static int getSorderaRemainingTicks(UUID uuid) {
        if (uuid == null) {
            return 0;
        }
        return Math.max(0, SORDERA_TICKS.getOrDefault(uuid, 0));
    }

    public static void registrarSordera(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) {
            return;
        }
        UUID uuid = player.getUUID();
        int prev = SORDERA_TICKS.getOrDefault(uuid, 0);
        SORDERA_TICKS.put(uuid, Math.max(prev, ticks));
    }

    public static void limpiarSordera(UUID uuid) {
        if (uuid != null) {
            SORDERA_TICKS.remove(uuid);
        }
    }

    public static void registrarConejismo(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) {
            return;
        }
        UUID uuid = player.getUUID();
        int prev = CONEJISMO_TICKS.getOrDefault(uuid, 0);
        int updated = Math.max(prev, ticks);
        CONEJISMO_TICKS.put(uuid, updated);
        if (!player.hasDisconnected() && player.connection != null) {
            ServerPlayNetworking.send(player, new ConejismoInvertSyncPayload(updated));
        }
    }

    public static void registrarRanaRoll(ServerPlayer player, float angle, int ticks) {
        if (player == null || ticks <= 0) {
            return;
        }
        UUID uuid = player.getUUID();
        int prev = RANA_ROLL_TICKS.getOrDefault(uuid, 0);
        int updated = Math.max(prev, ticks);
        RANA_ROLL_ANGLE.put(uuid, angle);
        RANA_ROLL_TICKS.put(uuid, updated);
        if (!player.hasDisconnected() && player.connection != null) {
            ServerPlayNetworking.send(player, new RanaCamaraRollPayload(angle, updated));
        }
    }

    public static void onPlayerDisconnect(ServerPlayer player, MinecraftServer server, boolean devoradoFrogzilla, boolean poseidoParasito) {
        if (player == null || server == null) {
            return;
        }
        UUID uuid = player.getUUID();
        int flags = COMBAT_LOG_CC.getOrDefault(uuid, 0);
        if (devoradoFrogzilla) {
            flags |= PENALIDAD_FROGZILLA;
        }
        if (poseidoParasito) {
            flags |= PENALIDAD_PARASITO;
        }
        if (flags > 0) {
            COMBAT_LOG_CC.put(uuid, flags);
        }
        boolean tieneEstado = SORDERA_TICKS.containsKey(uuid)
                || CONEJISMO_TICKS.containsKey(uuid)
                || RANA_ROLL_TICKS.containsKey(uuid)
                || COMBAT_LOG_CC.containsKey(uuid)
                || Ruleta_Hardcore.getCorduraJugador().containsKey(uuid);
        if (tieneEstado) {
            RuletaPersistencia.guardar(server);
        }
    }

    public static void onPlayerJoin(ServerPlayer player, MinecraftServer server) {
        if (player == null || server == null) {
            return;
        }
        UUID uuid = player.getUUID();
        if (!player.hasDisconnected() && player.connection != null) {
            int conejismo = CONEJISMO_TICKS.getOrDefault(uuid, 0);
            if (conejismo > 0) {
                ServerPlayNetworking.send(player, new ConejismoInvertSyncPayload(conejismo));
            }
            int ranaTicks = RANA_ROLL_TICKS.getOrDefault(uuid, 0);
            if (ranaTicks > 0) {
                float angle = RANA_ROLL_ANGLE.getOrDefault(uuid, 180.0F);
                ServerPlayNetworking.send(player, new RanaCamaraRollPayload(angle, ranaTicks));
            }
        }
        if (COMBAT_LOG_CC.containsKey(uuid)) {
            Ruleta_Hardcore.programarTarea(server.getTickCount() + 20L, () -> aplicarPenalidadCombatLog(server, uuid));
        }
    }

    private static void aplicarPenalidadCombatLog(MinecraftServer server, UUID uuid) {
        if (server == null || uuid == null || !COMBAT_LOG_CC.containsKey(uuid)) {
            return;
        }
        ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
        if (sp == null || sp.hasDisconnected() || sp.connection == null) {
            return;
        }
        if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        Integer flags = COMBAT_LOG_CC.remove(uuid);
        if (flags == null || flags <= 0) {
            return;
        }
        RuletaPersistencia.guardar(server);
        if (sp.level() instanceof ServerLevel sLvl) {
            sp.hurtServer(sLvl, sLvl.damageSources().magic(), 12.0F);
        }
        sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
        sp.sendSystemMessage(Component.literal("§c[PermaRuleta] §7Penalizacion por desconexion durante captura: recibes dano y Lentitud II."));
    }

    public static void tick(MinecraftServer server, long currentTick) {
        if (server == null) {
            return;
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (sp == null || sp.hasDisconnected()) {
                continue;
            }
            UUID uuid = sp.getUUID();
            boolean invalid = !sp.isAlive() || sp.isSpectator();
            if (invalid) {
                boolean hadSordera = SORDERA_TICKS.remove(uuid) != null;
                boolean hadConejismo = CONEJISMO_TICKS.remove(uuid) != null;
                boolean hadRana = RANA_ROLL_TICKS.remove(uuid) != null;
                RANA_ROLL_ANGLE.remove(uuid);
                if (sp.connection != null) {
                    if (hadSordera) {
                        ServerPlayNetworking.send(sp, crearPayloadSorderaReset());
                    }
                    if (hadConejismo) {
                        ServerPlayNetworking.send(sp, new ConejismoInvertSyncPayload(0));
                    }
                    if (hadRana) {
                        ServerPlayNetworking.send(sp, new RanaCamaraRollPayload(0.0F, 0));
                    }
                }
                continue;
            }

            Integer sordera = SORDERA_TICKS.get(uuid);
            if (sordera != null) {
                int rem = sordera - 1;
                if (rem <= 0) {
                    SORDERA_TICKS.remove(uuid);
                } else {
                    SORDERA_TICKS.put(uuid, rem);
                }
            }

            Integer conejismo = CONEJISMO_TICKS.get(uuid);
            if (conejismo != null) {
                int rem = conejismo - 1;
                if (rem <= 0) {
                    CONEJISMO_TICKS.remove(uuid);
                } else {
                    CONEJISMO_TICKS.put(uuid, rem);
                }
            }

            Integer rana = RANA_ROLL_TICKS.get(uuid);
            if (rana != null) {
                int rem = rana - 1;
                if (rem <= 0) {
                    RANA_ROLL_TICKS.remove(uuid);
                    RANA_ROLL_ANGLE.remove(uuid);
                } else {
                    RANA_ROLL_TICKS.put(uuid, rem);
                }
            }
        }
        if (currentTick > 0L && currentTick % 1200L == 0L) {
            Ruleta_Hardcore.purgarEstadosExpirados(server, currentTick);
        }
    }

    public static void limpiarJugador(ServerPlayer player, boolean enviarPayloads) {
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        SORDERA_TICKS.remove(uuid);
        CONEJISMO_TICKS.remove(uuid);
        RANA_ROLL_TICKS.remove(uuid);
        RANA_ROLL_ANGLE.remove(uuid);
        if (enviarPayloads && !player.hasDisconnected() && player.connection != null) {
            ServerPlayNetworking.send(player, new ConejismoInvertSyncPayload(0));
            ServerPlayNetworking.send(player, new RanaCamaraRollPayload(0.0F, 0));
        }
    }

    public static void limpiarTodo(MinecraftServer server) {
        limpiarMemoria();
        if (server == null) {
            return;
        }
        ConejismoInvertSyncPayload resetConejismo = new ConejismoInvertSyncPayload(0);
        RanaCamaraRollPayload resetRana = new RanaCamaraRollPayload(0.0F, 0);
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (sp != null && !sp.hasDisconnected() && sp.connection != null) {
                ServerPlayNetworking.send(sp, resetConejismo);
                ServerPlayNetworking.send(sp, resetRana);
            }
        }
    }

    public static void limpiarMemoria() {
        SORDERA_TICKS.clear();
        CONEJISMO_TICKS.clear();
        RANA_ROLL_TICKS.clear();
        RANA_ROLL_ANGLE.clear();
        COMBAT_LOG_CC.clear();
    }

    private static BloodMoonSyncPayload crearPayloadSorderaReset() {
        return new BloodMoonSyncPayload(
                CursosActivos.isBloodMoonActive(),
                CursosActivos.isEclipseActive(),
                CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion(),
                CursosActivos.isCuevasTenebrosas(),
                CursosActivos.isMaresAcidos(),
                CursosActivos.isGritoPrimal(),
                CursosActivos.isSombraParpadeante(),
                CursosActivos.isReyDeLoProfundo(),
                -1
        );
    }
}
