package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record ChoqueEsferasSyncPayload(
        boolean active,
        String dimensionId,
        double centerX,
        double floorY,
        double centerZ,
        int radioInicial,
        int radioActual,
        boolean bordeTemblando,
        int fase,
        int etapaEncogimiento,
        int alertaEvento,
        int golpeRecienteId,
        double ultimoChoqueX,
        double ultimoChoqueY,
        double ultimoChoqueZ,
        int turboCooldownTicks,
        int turboMaxCooldownTicks,
        boolean enfocarCamara,
        List<EsferaJugador> jugadores,
        List<EsferaBot> bots
) implements CustomPacketPayload {

    public record EsferaJugador(
            UUID playerId,
            int colorRgb,
            boolean embistiendo,
            boolean eliminado,
            int squashTicks
    ) {
    }

    public record EsferaBot(
            int botId,
            double x,
            double y,
            double z,
            double vx,
            double vz,
            int colorRgb,
            boolean embistiendo,
            int squashTicks
    ) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_PREPARACION = 1;
    public static final int FASE_JUGANDO = 2;
    public static final int FASE_CELEBRACION = 3;

    public static final int ALERTA_NINGUNA = 0;
    public static final int ALERTA_BORDE_CAYENDO = 1;
    public static final int ALERTA_MUERTE_SUBITA = 2;
    public static final int ALERTA_EMBISTE_LISTO = 3;

    public static final CustomPacketPayload.Type<ChoqueEsferasSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("choque_esferas_sync"));

    public static final StreamCodec<ByteBuf, ChoqueEsferasSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.dimensionId() == null ? "" : p.dimensionId());
                buf.writeDouble(p.centerX());
                buf.writeDouble(p.floorY());
                buf.writeDouble(p.centerZ());
                ByteBufCodecs.VAR_INT.encode(buf, p.radioInicial());
                ByteBufCodecs.VAR_INT.encode(buf, p.radioActual());
                buf.writeBoolean(p.bordeTemblando());
                ByteBufCodecs.VAR_INT.encode(buf, p.fase());
                ByteBufCodecs.VAR_INT.encode(buf, p.etapaEncogimiento());
                ByteBufCodecs.VAR_INT.encode(buf, p.alertaEvento());
                ByteBufCodecs.VAR_INT.encode(buf, p.golpeRecienteId());
                buf.writeDouble(p.ultimoChoqueX());
                buf.writeDouble(p.ultimoChoqueY());
                buf.writeDouble(p.ultimoChoqueZ());
                ByteBufCodecs.VAR_INT.encode(buf, p.turboCooldownTicks());
                ByteBufCodecs.VAR_INT.encode(buf, p.turboMaxCooldownTicks());
                buf.writeBoolean(p.enfocarCamara());
                List<EsferaJugador> jList = p.jugadores();
                int jCount = jList == null ? 0 : Math.min(20, jList.size());
                ByteBufCodecs.VAR_INT.encode(buf, jCount);
                for (int i = 0; i < jCount; i++) {
                    EsferaJugador ej = jList.get(i);
                    buf.writeLong(ej.playerId().getMostSignificantBits());
                    buf.writeLong(ej.playerId().getLeastSignificantBits());
                    buf.writeInt(ej.colorRgb());
                    buf.writeBoolean(ej.embistiendo());
                    buf.writeBoolean(ej.eliminado());
                    ByteBufCodecs.VAR_INT.encode(buf, ej.squashTicks());
                }
                List<EsferaBot> bList = p.bots();
                int bCount = bList == null ? 0 : Math.min(8, bList.size());
                ByteBufCodecs.VAR_INT.encode(buf, bCount);
                for (int i = 0; i < bCount; i++) {
                    EsferaBot eb = bList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, eb.botId());
                    buf.writeDouble(eb.x());
                    buf.writeDouble(eb.y());
                    buf.writeDouble(eb.z());
                    buf.writeDouble(eb.vx());
                    buf.writeDouble(eb.vz());
                    buf.writeInt(eb.colorRgb());
                    buf.writeBoolean(eb.embistiendo());
                    ByteBufCodecs.VAR_INT.encode(buf, eb.squashTicks());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double centerX = buf.readDouble();
                double floorY = buf.readDouble();
                double centerZ = buf.readDouble();
                int radioInicial = Math.max(4, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                int radioActual = Math.max(2, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                boolean bordeTemblando = buf.readBoolean();
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int etapaEncogimiento = Math.max(0, Math.min(3, ByteBufCodecs.VAR_INT.decode(buf)));
                int alertaEvento = ByteBufCodecs.VAR_INT.decode(buf);
                int golpeRecienteId = ByteBufCodecs.VAR_INT.decode(buf);
                double ultimoChoqueX = buf.readDouble();
                double ultimoChoqueY = buf.readDouble();
                double ultimoChoqueZ = buf.readDouble();
                int turboCooldownTicks = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int turboMaxCooldownTicks = Math.max(1, ByteBufCodecs.VAR_INT.decode(buf));
                boolean enfocarCamara = buf.readBoolean();
                int jCount = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<EsferaJugador> jList;
                if (jCount == 0) {
                    jList = List.of();
                } else {
                    List<EsferaJugador> tmpJ = new ArrayList<>(jCount);
                    for (int i = 0; i < jCount; i++) {
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        int colorRgb = buf.readInt();
                        boolean embistiendo = buf.readBoolean();
                        boolean eliminado = buf.readBoolean();
                        int squashTicks = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                        tmpJ.add(new EsferaJugador(new UUID(msb, lsb), colorRgb, embistiendo, eliminado, squashTicks));
                    }
                    jList = Collections.unmodifiableList(tmpJ);
                }
                int bCount = Math.max(0, Math.min(8, ByteBufCodecs.VAR_INT.decode(buf)));
                List<EsferaBot> bList;
                if (bCount == 0) {
                    bList = List.of();
                } else {
                    List<EsferaBot> tmpB = new ArrayList<>(bCount);
                    for (int i = 0; i < bCount; i++) {
                        int botId = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        double vx = buf.readDouble();
                        double vz = buf.readDouble();
                        int colorRgb = buf.readInt();
                        boolean embistiendo = buf.readBoolean();
                        int squashTicks = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                        tmpB.add(new EsferaBot(botId, x, y, z, vx, vz, colorRgb, embistiendo, squashTicks));
                    }
                    bList = Collections.unmodifiableList(tmpB);
                }
                return new ChoqueEsferasSyncPayload(
                        active, dimensionId, centerX, floorY, centerZ,
                        radioInicial, radioActual, bordeTemblando,
                        fase, etapaEncogimiento, alertaEvento,
                        golpeRecienteId, ultimoChoqueX, ultimoChoqueY, ultimoChoqueZ,
                        turboCooldownTicks, turboMaxCooldownTicks, enfocarCamara,
                        jList, bList
                );
            }
    );

    public static ChoqueEsferasSyncPayload inactivo() {
        return new ChoqueEsferasSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D,
                10, 10, false, FASE_INACTIVO, 0, ALERTA_NINGUNA,
                0, 0.0D, 0.0D, 0.0D,
                0, 70, false,
                List.of(), List.of()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
