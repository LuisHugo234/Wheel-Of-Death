package com.luishugomod01.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class SantuarioOguhSavedData extends SavedData {

    public record BloqueSnapshot(String dimensionId, BlockPos pos, BlockState state) {
        public static final Codec<BloqueSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.optionalFieldOf("dimensionId", Level.OVERWORLD.identifier().toString()).forGetter(BloqueSnapshot::dimensionId),
                BlockPos.CODEC.fieldOf("pos").forGetter(BloqueSnapshot::pos),
                BlockState.CODEC.fieldOf("state").forGetter(BloqueSnapshot::state)
        ).apply(instance, BloqueSnapshot::new));
    }

    public static final Codec<SantuarioOguhSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BloqueSnapshot.CODEC.listOf().optionalFieldOf("bloques", List.of()).forGetter(SantuarioOguhSavedData::getBloques)
    ).apply(instance, SantuarioOguhSavedData::new));

    public static final SavedDataType<SantuarioOguhSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("santuario_oguh"),
            SantuarioOguhSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private final List<BloqueSnapshot> bloques = new ArrayList<>();

    public SantuarioOguhSavedData() {
    }

    private SantuarioOguhSavedData(List<BloqueSnapshot> loaded) {
        if (loaded != null) {
            this.bloques.addAll(loaded);
        }
    }

    public static SantuarioOguhSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public List<BloqueSnapshot> getBloques() {
        return new ArrayList<>(this.bloques);
    }

    public boolean isEmpty() {
        return this.bloques.isEmpty();
    }

    public void guardarBloques(String dimensionId, Map<BlockPos, BlockState> mapa) {
        this.bloques.clear();
        String dim = dimensionId != null && !dimensionId.isBlank() ? dimensionId : Level.OVERWORLD.identifier().toString();
        if (mapa != null) {
            for (Map.Entry<BlockPos, BlockState> entry : mapa.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    this.bloques.add(new BloqueSnapshot(dim, entry.getKey().immutable(), entry.getValue()));
                }
            }
        }
        this.setDirty();
    }

    public void limpiar() {
        if (!this.bloques.isEmpty()) {
            this.bloques.clear();
            this.setDirty();
        }
    }

    public void forzarGuardado() {
        this.setDirty();
    }
}
