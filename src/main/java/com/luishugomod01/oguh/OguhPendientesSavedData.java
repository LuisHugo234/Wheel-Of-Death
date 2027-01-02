package com.luishugomod01.oguh;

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

public final class OguhPendientesSavedData extends SavedData {

    public static final String TIPO_VIDA = "VIDA";
    public static final String TIPO_CORAZON_CALIZ = "CORAZON_CALIZ";

    public record CastigoPendiente(String tipoCastigo, String tituloCorto, String causaMuerte) {
        public static final Codec<CastigoPendiente> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.optionalFieldOf("tipoCastigo", TIPO_VIDA).forGetter(CastigoPendiente::tipoCastigo),
                Codec.STRING.optionalFieldOf("tituloCorto", "").forGetter(CastigoPendiente::tituloCorto),
                Codec.STRING.optionalFieldOf("causaMuerte", "").forGetter(CastigoPendiente::causaMuerte)
        ).apply(instance, CastigoPendiente::new));
    }

    private static final Codec<Map<String, CastigoPendiente>> RAW_MAP_CODEC = Codec.unboundedMap(Codec.STRING, CastigoPendiente.CODEC);

    public static final Codec<OguhPendientesSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RAW_MAP_CODEC.optionalFieldOf("pendientes", Map.of()).forGetter(OguhPendientesSavedData::toRawMap)
    ).apply(instance, OguhPendientesSavedData::new));

    public static final SavedDataType<OguhPendientesSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("oguh_pendientes"),
            OguhPendientesSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private final Map<UUID, CastigoPendiente> pendientes = new HashMap<>();

    public OguhPendientesSavedData() {
    }

    private OguhPendientesSavedData(Map<String, CastigoPendiente> raw) {
        if (raw != null) {
            for (Map.Entry<String, CastigoPendiente> entry : raw.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    if (entry.getValue() != null) {
                        this.pendientes.put(uuid, entry.getValue());
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    private Map<String, CastigoPendiente> toRawMap() {
        Map<String, CastigoPendiente> out = new HashMap<>();
        for (Map.Entry<UUID, CastigoPendiente> entry : this.pendientes.entrySet()) {
            if (entry.getValue() != null) {
                out.put(entry.getKey().toString(), entry.getValue());
            }
        }
        return out;
    }

    public static OguhPendientesSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public void registrar(UUID uuid, String tipoCastigo, String tituloCorto, String causaMuerte) {
        if (uuid == null) {
            return;
        }
        String tipo = tipoCastigo != null && !tipoCastigo.isBlank() ? tipoCastigo : TIPO_VIDA;
        CastigoPendiente previo = this.pendientes.get(uuid);
        if (previo != null && TIPO_VIDA.equals(previo.tipoCastigo()) && !TIPO_VIDA.equals(tipo)) {
            return;
        }
        String titulo = tituloCorto != null ? tituloCorto : "";
        String causa = causaMuerte != null ? causaMuerte : "";
        this.pendientes.put(uuid, new CastigoPendiente(tipo, titulo, causa));
        this.setDirty();
    }

    public boolean tiene(UUID uuid) {
        return uuid != null && this.pendientes.containsKey(uuid);
    }

    public CastigoPendiente consumir(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        CastigoPendiente removed = this.pendientes.remove(uuid);
        if (removed != null) {
            this.setDirty();
        }
        return removed;
    }

    public void limpiarTodos() {
        if (!this.pendientes.isEmpty()) {
            this.pendientes.clear();
            this.setDirty();
        }
    }

    public void forzarGuardado() {
        this.setDirty();
    }
}
