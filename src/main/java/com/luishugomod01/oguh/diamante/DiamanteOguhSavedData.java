package com.luishugomod01.oguh.diamante;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DiamanteOguhSavedData extends SavedData {

    private static final Codec<Map<String, List<Long>>> RAW_MAP_CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG.listOf());

    public static final Codec<DiamanteOguhSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RAW_MAP_CODEC.optionalFieldOf("menasColocadas", Map.of()).forGetter(DiamanteOguhSavedData::toRawMap)
    ).apply(instance, DiamanteOguhSavedData::new));

    public static final SavedDataType<DiamanteOguhSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("diamante_oguh_colocadas"),
            DiamanteOguhSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private final Map<String, Set<Long>> menasPorDimension = new HashMap<>();

    public DiamanteOguhSavedData() {
    }

    private DiamanteOguhSavedData(Map<String, List<Long>> raw) {
        if (raw != null) {
            for (Map.Entry<String, List<Long>> entry : raw.entrySet()) {
                String dimId = entry.getKey();
                List<Long> positions = entry.getValue();
                if (dimId != null && !dimId.isEmpty() && positions != null && !positions.isEmpty()) {
                    this.menasPorDimension.put(dimId, new HashSet<>(positions));
                }
            }
        }
    }

    private Map<String, List<Long>> toRawMap() {
        Map<String, List<Long>> out = new HashMap<>();
        for (Map.Entry<String, Set<Long>> entry : this.menasPorDimension.entrySet()) {
            Set<Long> positions = entry.getValue();
            if (positions != null && !positions.isEmpty()) {
                out.put(entry.getKey(), new ArrayList<>(positions));
            }
        }
        return out;
    }

    public static boolean esMenaDiamante(BlockState state) {
        return state != null && (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE));
    }

    public static DiamanteOguhSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static String obtenerDimId(ServerLevel level) {
        return level.dimension().identifier().toString();
    }

    public static void registrarMenaColocada(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return;
        }
        MinecraftServer srv = level.getServer();
        if (srv == null) {
            return;
        }
        DiamanteOguhSavedData data = get(srv);
        String dimId = obtenerDimId(level);
        if (data.menasPorDimension.computeIfAbsent(dimId, k -> new HashSet<>()).add(pos.asLong())) {
            data.setDirty();
        }
    }

    public static boolean esMenaColocada(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        MinecraftServer srv = level.getServer();
        if (srv == null) {
            return false;
        }
        DiamanteOguhSavedData data = get(srv);
        Set<Long> set = data.menasPorDimension.get(obtenerDimId(level));
        return set != null && set.contains(pos.asLong());
    }

    public static boolean consumirSiEraColocada(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        MinecraftServer srv = level.getServer();
        if (srv == null) {
            return false;
        }
        DiamanteOguhSavedData data = get(srv);
        String dimId = obtenerDimId(level);
        Set<Long> set = data.menasPorDimension.get(dimId);
        if (set == null) {
            return false;
        }
        boolean removed = set.remove(pos.asLong());
        if (removed) {
            if (set.isEmpty()) {
                data.menasPorDimension.remove(dimId);
            }
            data.setDirty();
        }
        return removed;
    }
}
