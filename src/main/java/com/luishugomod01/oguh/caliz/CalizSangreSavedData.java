package com.luishugomod01.oguh.caliz;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CalizSangreSavedData extends SavedData {

    private static final Codec<Map<String, Integer>> RAW_MAP_CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT);

    public static final Codec<CalizSangreSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RAW_MAP_CODEC.optionalFieldOf("corazonesPerdidos", Map.of()).forGetter(CalizSangreSavedData::toRawMap)
    ).apply(instance, CalizSangreSavedData::new));

    public static final SavedDataType<CalizSangreSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("caliz_sangre_vidas"),
            CalizSangreSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private final Map<UUID, Integer> corazonesPerdidos = new HashMap<>();

    public CalizSangreSavedData() {
    }

    private CalizSangreSavedData(Map<String, Integer> raw) {
        if (raw != null) {
            for (Map.Entry<String, Integer> entry : raw.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    int count = Math.max(0, entry.getValue() != null ? entry.getValue() : 0);
                    if (count > 0) {
                        this.corazonesPerdidos.put(uuid, count);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    private Map<String, Integer> toRawMap() {
        Map<String, Integer> out = new HashMap<>();
        for (Map.Entry<UUID, Integer> entry : this.corazonesPerdidos.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                out.put(entry.getKey().toString(), entry.getValue());
            }
        }
        return out;
    }

    public static CalizSangreSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public int getCorazonesPerdidos(UUID uuid) {
        if (uuid == null) {
            return 0;
        }
        return Math.max(0, this.corazonesPerdidos.getOrDefault(uuid, 0));
    }

    public int incrementarCorazonPerdido(UUID uuid) {
        if (uuid == null) {
            return 0;
        }
        int nuevo = getCorazonesPerdidos(uuid) + 1;
        this.corazonesPerdidos.put(uuid, nuevo);
        this.setDirty();
        return nuevo;
    }

    public boolean limpiarJugador(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        if (this.corazonesPerdidos.remove(uuid) != null) {
            this.setDirty();
            return true;
        }
        return false;
    }

    public void limpiarTodos() {
        if (!this.corazonesPerdidos.isEmpty()) {
            this.corazonesPerdidos.clear();
            this.setDirty();
        }
    }

    public Map<UUID, Integer> getMapaCopia() {
        return new HashMap<>(this.corazonesPerdidos);
    }
}
