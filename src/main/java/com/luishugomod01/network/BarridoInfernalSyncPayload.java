package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BarridoInfernalSyncPayload(
        boolean active,
        String dimensionId,
        double hubX,
        double hubY,
        double hubZ,
        int ringRadius,
        int fase,
        int tier,
        int tiempoRestanteSeg,
        int saltosSobrevividos,
        int rachaSaltos,
        float lowAngleDeg,
        float lowSpeedDegPerSec,
        boolean highBarActive,
        float highBarDeployProgress,
        float highAngleDeg,
        float highSpeedDegPerSec,
        int sectorStatesMask,
        int sectorWarningProgressMs,
        int alertaEvento,
        int golpeRecienteId,
        double ultimoImpactoX,
        double ultimoImpactoY,
        double ultimoImpactoZ,
        boolean enfocarCamara
) implements CustomPacketPayload {

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_PREPARACION = 1;
    public static final int FASE_JUGANDO = 2;
    public static final int FASE_CELEBRACION = 3;
    public static final int FASE_CAIDO = 4;

    public static final int SECTOR_SOLIDO = 0;
    public static final int SECTOR_TEMBLANDO = 1;
    public static final int SECTOR_CAIDO = 2;

    public static final int ALERTA_NINGUNA = 0;
    public static final int ALERTA_FRENO_SORPRESA = 1;
    public static final int ALERTA_CAMBIO_SENTIDO = 2;
    public static final int ALERTA_BARRA_ALTA = 3;
    public static final int ALERTA_SECTOR_CAYENDO = 4;

    public static final CustomPacketPayload.Type<BarridoInfernalSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("barrido_infernal_sync"));

    public static final StreamCodec<ByteBuf, BarridoInfernalSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.dimensionId() == null ? "" : p.dimensionId());
                buf.writeDouble(p.hubX());
                buf.writeDouble(p.hubY());
                buf.writeDouble(p.hubZ());
                ByteBufCodecs.VAR_INT.encode(buf, p.ringRadius());
                ByteBufCodecs.VAR_INT.encode(buf, p.fase());
                ByteBufCodecs.VAR_INT.encode(buf, p.tier());
                ByteBufCodecs.VAR_INT.encode(buf, p.tiempoRestanteSeg());
                ByteBufCodecs.VAR_INT.encode(buf, p.saltosSobrevividos());
                ByteBufCodecs.VAR_INT.encode(buf, p.rachaSaltos());
                buf.writeFloat(p.lowAngleDeg());
                buf.writeFloat(p.lowSpeedDegPerSec());
                buf.writeBoolean(p.highBarActive());
                buf.writeFloat(p.highBarDeployProgress());
                buf.writeFloat(p.highAngleDeg());
                buf.writeFloat(p.highSpeedDegPerSec());
                ByteBufCodecs.VAR_INT.encode(buf, p.sectorStatesMask());
                ByteBufCodecs.VAR_INT.encode(buf, p.sectorWarningProgressMs());
                ByteBufCodecs.VAR_INT.encode(buf, p.alertaEvento());
                ByteBufCodecs.VAR_INT.encode(buf, p.golpeRecienteId());
                buf.writeDouble(p.ultimoImpactoX());
                buf.writeDouble(p.ultimoImpactoY());
                buf.writeDouble(p.ultimoImpactoZ());
                buf.writeBoolean(p.enfocarCamara());
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double hubX = buf.readDouble();
                double hubY = buf.readDouble();
                double hubZ = buf.readDouble();
                int ringRadius = Math.max(9, Math.min(16, ByteBufCodecs.VAR_INT.decode(buf)));
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int tier = Math.max(1, Math.min(4, ByteBufCodecs.VAR_INT.decode(buf)));
                int tiempoRestanteSeg = ByteBufCodecs.VAR_INT.decode(buf);
                int saltosSobrevividos = ByteBufCodecs.VAR_INT.decode(buf);
                int rachaSaltos = ByteBufCodecs.VAR_INT.decode(buf);
                float lowAngleDeg = buf.readFloat();
                float lowSpeedDegPerSec = buf.readFloat();
                boolean highBarActive = buf.readBoolean();
                float highBarDeployProgress = buf.readFloat();
                float highAngleDeg = buf.readFloat();
                float highSpeedDegPerSec = buf.readFloat();
                int sectorStatesMask = ByteBufCodecs.VAR_INT.decode(buf);
                int sectorWarningProgressMs = ByteBufCodecs.VAR_INT.decode(buf);
                int alertaEvento = ByteBufCodecs.VAR_INT.decode(buf);
                int golpeRecienteId = ByteBufCodecs.VAR_INT.decode(buf);
                double ultimoImpactoX = buf.readDouble();
                double ultimoImpactoY = buf.readDouble();
                double ultimoImpactoZ = buf.readDouble();
                boolean enfocarCamara = buf.readBoolean();
                return new BarridoInfernalSyncPayload(
                        active, dimensionId, hubX, hubY, hubZ, ringRadius,
                        fase, tier, tiempoRestanteSeg, saltosSobrevividos, rachaSaltos,
                        lowAngleDeg, lowSpeedDegPerSec,
                        highBarActive, highBarDeployProgress, highAngleDeg, highSpeedDegPerSec,
                        sectorStatesMask, sectorWarningProgressMs, alertaEvento,
                        golpeRecienteId, ultimoImpactoX, ultimoImpactoY, ultimoImpactoZ,
                        enfocarCamara
                );
            }
    );

    public static BarridoInfernalSyncPayload inactivo() {
        return new BarridoInfernalSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D, 12,
                FASE_INACTIVO, 1, 0, 0, 0,
                0.0F, 0.0F, false, 0.0F, 0.0F, 0.0F,
                0, 0, ALERTA_NINGUNA, 0, 0.0D, 0.0D, 0.0D, false
        );
    }

    public int getSectorState(int sector) {
        if (sector < 0 || sector >= 8) {
            return SECTOR_CAIDO;
        }
        return (this.sectorStatesMask >>> (sector * 2)) & 3;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
