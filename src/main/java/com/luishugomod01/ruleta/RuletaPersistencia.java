package com.luishugomod01.ruleta;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public class RuletaPersistencia {

    private static Path obtenerRutaArchivo(MinecraftServer server) {
        Path dataDir = server.getWorldPath(LevelResource.ROOT).resolve("data");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException ignored) {}
        return dataDir.resolve("ruleta_hardcore.dat");
    }

    public static void guardar(MinecraftServer server) {
        if (server == null) return;
        try {
            Path file = obtenerRutaArchivo(server);
            CompoundTag root = new CompoundTag();

            ListTag activasTag = new ListTag();
            for (String id : CursosActivos.obtenerIdsActivas()) {
                activasTag.add(StringTag.valueOf(id));
            }
            root.put("MaldicionesActivas", activasTag);

            ListTag consumidosTag = new ListTag();
            for (String id : CatalogoCastigos.obtenerIdsConsumidos()) {
                consumidosTag.add(StringTag.valueOf(id));
            }
            root.put("CastigosConsumidos", consumidosTag);
            root.putBoolean("IsBloodMoonActive", CursosActivos.isBloodMoonActive());
            root.putLong("UltimoDiaBloodMoon", CursosActivos.getUltimoDiaBloodMoon());
            root.putBoolean("IsEclipseActive", CursosActivos.isEclipseActive());
            root.putLong("UltimoDiaEclipse", CursosActivos.getUltimoDiaEclipse());
            root.putBoolean("MundoConfigurado", CursosActivos.isMundoConfigurado());
            root.putBoolean("RuletaAutomatica", CursosActivos.isRuletaAutomatica());
            root.putInt("VidasIniciales", CursosActivos.getVidasIniciales());

            CompoundTag rayosTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : Ruleta_Hardcore.getRayosImpactados().entrySet()) {
                rayosTag.putInt(entry.getKey().toString(), entry.getValue());
            }
            root.put("RayosImpactados", rayosTag);

            CompoundTag bleazeEscudoTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : Ruleta_Hardcore.getBloqueoEscudoBleaze().entrySet()) {
                if (entry.getValue() > 0) {
                    bleazeEscudoTag.putInt(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("BleazeEscudoBloqueado", bleazeEscudoTag);

            CompoundTag pesadillasTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : Ruleta_Hardcore.getDescansoPesadillas().entrySet()) {
                pesadillasTag.putInt(entry.getKey().toString(), Math.clamp(entry.getValue(), 0, Ruleta_Hardcore.DESCANSO_MAX_TICKS));
            }
            root.put("PesadillasDescanso", pesadillasTag);

            CompoundTag corduraTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : Ruleta_Hardcore.getCorduraJugador().entrySet()) {
                corduraTag.putInt(entry.getKey().toString(), Math.clamp(entry.getValue(), 0, 100));
            }
            root.put("CorduraJugador", corduraTag);

            CompoundTag sorderaTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : AntiRelogManager.getSorderaTicks().entrySet()) {
                if (entry.getValue() > 0) {
                    sorderaTag.putInt(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("SorderaTicks", sorderaTag);

            CompoundTag conejismoTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : AntiRelogManager.getConejismoTicks().entrySet()) {
                if (entry.getValue() > 0) {
                    conejismoTag.putInt(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("ConejismoTicks", conejismoTag);

            CompoundTag ranaTicksTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : AntiRelogManager.getRanaRollTicks().entrySet()) {
                if (entry.getValue() > 0) {
                    ranaTicksTag.putInt(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("RanaRollTicks", ranaTicksTag);

            CompoundTag ranaAngleTag = new CompoundTag();
            for (Map.Entry<UUID, Float> entry : AntiRelogManager.getRanaRollAngles().entrySet()) {
                if (AntiRelogManager.getRanaRollTicks().getOrDefault(entry.getKey(), 0) > 0) {
                    ranaAngleTag.putFloat(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("RanaRollAngle", ranaAngleTag);

            CompoundTag combatLogCcTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> entry : AntiRelogManager.getCombatLogCcPenalties().entrySet()) {
                if (entry.getValue() > 0) {
                    combatLogCcTag.putInt(entry.getKey().toString(), entry.getValue());
                }
            }
            root.put("CombatLogCcPenalty", combatLogCcTag);

            NbtIo.writeCompressed(root, file);
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error al guardar estado de la ruleta en disco", e);
        }
    }

    public static void cargar(MinecraftServer server) {
        if (server == null) return;
        try {
            Path file = obtenerRutaArchivo(server);
            if (!Files.exists(file)) return;

            CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());

            ListTag activasTag = root.getListOrEmpty("MaldicionesActivas");
            for (int i = 0; i < activasTag.size(); i++) {
                String id = activasTag.getStringOr(i, "");
                if (!id.isEmpty()) {
                    CursosActivos.activarPorId(id);
                }
            }

            ListTag consumidosTag = root.getListOrEmpty("CastigosConsumidos");
            for (int i = 0; i < consumidosTag.size(); i++) {
                String id = consumidosTag.getStringOr(i, "");
                if (!id.isEmpty()) {
                    CatalogoCastigos.marcarConsumido(id);
                }
            }

            CursosActivos.setBloodMoonActive(root.getBooleanOr("IsBloodMoonActive", false));
            CursosActivos.setUltimoDiaBloodMoon(root.getLongOr("UltimoDiaBloodMoon", -1L));
            CursosActivos.setEclipseActive(root.getBooleanOr("IsEclipseActive", false));
            CursosActivos.setUltimoDiaEclipse(root.getLongOr("UltimoDiaEclipse", -1L));
            CursosActivos.setMundoConfigurado(root.getBooleanOr("MundoConfigurado", false));
            CursosActivos.setRuletaAutomatica(root.getBooleanOr("RuletaAutomatica", true));
            CursosActivos.setVidasIniciales(root.getIntOr("VidasIniciales", 3));

            CompoundTag rayosTag = root.getCompoundOrEmpty("RayosImpactados");
            for (String key : rayosTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    Ruleta_Hardcore.getRayosImpactados().put(uuid, rayosTag.getIntOr(key, 0));
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag bleazeEscudoTag = root.getCompoundOrEmpty("BleazeEscudoBloqueado");
            for (String key : bleazeEscudoTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = bleazeEscudoTag.getIntOr(key, 0);
                    if (ticks > 0) {
                        Ruleta_Hardcore.getBloqueoEscudoBleaze().put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag pesadillasTag = root.getCompoundOrEmpty("PesadillasDescanso");
            for (String key : pesadillasTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = Math.clamp(pesadillasTag.getIntOr(key, Ruleta_Hardcore.DESCANSO_MAX_TICKS), 0, Ruleta_Hardcore.DESCANSO_MAX_TICKS);
                    Ruleta_Hardcore.getDescansoPesadillas().put(uuid, ticks);
                    Ruleta_Hardcore.inicializarFlagsDescansoCargado(uuid, ticks);
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag corduraTag = root.getCompoundOrEmpty("CorduraJugador");
            for (String key : corduraTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    Ruleta_Hardcore.getCorduraJugador().put(uuid, Math.clamp(corduraTag.getIntOr(key, 100), 0, 100));
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag sorderaTag = root.getCompoundOrEmpty("SorderaTicks");
            for (String key : sorderaTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = sorderaTag.getIntOr(key, 0);
                    if (ticks > 0) {
                        AntiRelogManager.getSorderaTicks().put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag conejismoTag = root.getCompoundOrEmpty("ConejismoTicks");
            for (String key : conejismoTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = conejismoTag.getIntOr(key, 0);
                    if (ticks > 0) {
                        AntiRelogManager.getConejismoTicks().put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag ranaTicksTag = root.getCompoundOrEmpty("RanaRollTicks");
            for (String key : ranaTicksTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = ranaTicksTag.getIntOr(key, 0);
                    if (ticks > 0) {
                        AntiRelogManager.getRanaRollTicks().put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag ranaAngleTag = root.getCompoundOrEmpty("RanaRollAngle");
            for (String key : ranaAngleTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    if (AntiRelogManager.getRanaRollTicks().getOrDefault(uuid, 0) > 0) {
                        AntiRelogManager.getRanaRollAngles().put(uuid, ranaAngleTag.getFloatOr(key, 180.0F));
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            CompoundTag combatLogCcTag = root.getCompoundOrEmpty("CombatLogCcPenalty");
            for (String key : combatLogCcTag.keySet()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int flags = combatLogCcTag.getIntOr(key, 0);
                    if (flags > 0) {
                        AntiRelogManager.getCombatLogCcPenalties().put(uuid, flags);
                    }
                } catch (IllegalArgumentException ignored) {}
            }

            if (CursosActivos.isPesadillas()) {
                server.overworld().getGameRules().set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101, server);
            }

            if (CursosActivos.isPermadeath()) {
                for (var lvl : server.getAllLevels()) {
                    lvl.getGameRules().set(GameRules.NATURAL_HEALTH_REGENERATION, false, server);
                }
            }

            Ruleta_Hardcore.LOGGER.info("Estado de PermaRuleta cargado: {} maldiciones activas restauradas.", activasTag.size());
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error al cargar estado de la ruleta desde disco", e);
        }
    }

    public static void limpiar(MinecraftServer server) {
        if (server == null) return;
        try {
            Path file = obtenerRutaArchivo(server);
            Files.deleteIfExists(file);
        } catch (Exception e) {
            Ruleta_Hardcore.LOGGER.error("Error al limpiar archivo de persistencia de la ruleta", e);
        }
    }
}
