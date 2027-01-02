package com.luishugomod01.vidas;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ControlledSpectatorSavedData extends SavedData {

    public record TempSpectatorRecord(
            int mode,
            int ticksRestantes,
            boolean waitOguh,
            String returnDim,
            double x,
            double y,
            double z,
            float yRot,
            float xRot
    ) {
        public static final Codec<TempSpectatorRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.optionalFieldOf("mode", ControlledSpectatorServerManager.MODE_NONE).forGetter(TempSpectatorRecord::mode),
                Codec.INT.optionalFieldOf("ticksRestantes", 0).forGetter(TempSpectatorRecord::ticksRestantes),
                Codec.BOOL.optionalFieldOf("waitOguh", false).forGetter(TempSpectatorRecord::waitOguh),
                Codec.STRING.optionalFieldOf("returnDim", Level.OVERWORLD.identifier().toString()).forGetter(TempSpectatorRecord::returnDim),
                Codec.DOUBLE.optionalFieldOf("x", 0.0).forGetter(TempSpectatorRecord::x),
                Codec.DOUBLE.optionalFieldOf("y", 80.0).forGetter(TempSpectatorRecord::y),
                Codec.DOUBLE.optionalFieldOf("z", 0.0).forGetter(TempSpectatorRecord::z),
                Codec.FLOAT.optionalFieldOf("yRot", 0.0F).forGetter(TempSpectatorRecord::yRot),
                Codec.FLOAT.optionalFieldOf("xRot", 0.0F).forGetter(TempSpectatorRecord::xRot)
        ).apply(instance, TempSpectatorRecord::new));
    }

    private static final Codec<Map<String, TempSpectatorRecord>> RAW_MAP_CODEC = Codec.unboundedMap(Codec.STRING, TempSpectatorRecord.CODEC);

    public static final Codec<ControlledSpectatorSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RAW_MAP_CODEC.optionalFieldOf("temporales", Map.of()).forGetter(ControlledSpectatorSavedData::toRawMap)
    ).apply(instance, ControlledSpectatorSavedData::new));

    public static final SavedDataType<ControlledSpectatorSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("controlled_spectator"),
            ControlledSpectatorSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private final Map<UUID, TempSpectatorRecord> temporales = new HashMap<>();

    public ControlledSpectatorSavedData() {
    }

    private ControlledSpectatorSavedData(Map<String, TempSpectatorRecord> raw) {
        if (raw != null) {
            for (Map.Entry<String, TempSpectatorRecord> entry : raw.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    if (entry.getValue() != null) {
                        this.temporales.put(uuid, entry.getValue());
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    private Map<String, TempSpectatorRecord> toRawMap() {
        Map<String, TempSpectatorRecord> out = new HashMap<>();
        for (Map.Entry<UUID, TempSpectatorRecord> entry : this.temporales.entrySet()) {
            if (entry.getValue() != null) {
                out.put(entry.getKey().toString(), entry.getValue());
            }
        }
        return out;
    }

    public static ControlledSpectatorSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public Map<UUID, TempSpectatorRecord> getMapaCopia() {
        return new HashMap<>(this.temporales);
    }

    public void reemplazarTodos(Map<UUID, TempSpectatorRecord> nuevos) {
        this.temporales.clear();
        if (nuevos != null) {
            this.temporales.putAll(nuevos);
        }
        this.setDirty();
    }

    public void remover(UUID uuid) {
        if (uuid != null && this.temporales.remove(uuid) != null) {
            this.setDirty();
        }
    }

    public void limpiarTodos() {
        if (!this.temporales.isEmpty()) {
            this.temporales.clear();
            this.setDirty();
        }
    }

    public void forzarGuardado() {
        this.setDirty();
    }
}
