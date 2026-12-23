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

public record LugoDiceSyncPayload(
        boolean active,
        String dimensionId,
        double hostX,
        double hostY,
        double hostZ,
        int fase,
        int duracionMs,
        int ronda,
        int tier,
        int vivos,
        int totalJugadores,
        int salaActual,
        int totalSalas,
        boolean enfocarCamara,
        List<EstadoJugador> jugadores
) implements CustomPacketPayload {

    public record EstadoJugador(UUID playerId, double px, double py, double pz, int eleccion, int resultado) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_ESPERA = 1;
    public static final int FASE_AMAGUE_BLANCA = 2;
    public static final int FASE_AMAGUE_ROJA = 3;
    public static final int FASE_ORDEN_BLANCA = 4;
    public static final int FASE_ORDEN_ROJA = 5;
    public static final int FASE_VEREDICTO = 6;
    public static final int FASE_CELEBRACION = 7;

    public static final int ELECCION_NINGUNA = 0;
    public static final int ELECCION_BLANCA = 1;
    public static final int ELECCION_ROJA = 2;

    public static final int RESULTADO_PENDIENTE = 0;
    public static final int RESULTADO_ACIERTO = 1;
    public static final int RESULTADO_FALLO = 2;
    public static final int RESULTADO_AMAGUE = 3;

    public static final CustomPacketPayload.Type<LugoDiceSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("lugo_dice_sync"));

    public static final StreamCodec<ByteBuf, LugoDiceSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.dimensionId() == null ? "" : payload.dimensionId());
                buf.writeDouble(payload.hostX());
                buf.writeDouble(payload.hostY());
                buf.writeDouble(payload.hostZ());
                ByteBufCodecs.VAR_INT.encode(buf, payload.fase());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionMs());
                ByteBufCodecs.VAR_INT.encode(buf, payload.ronda());
                ByteBufCodecs.VAR_INT.encode(buf, payload.tier());
                ByteBufCodecs.VAR_INT.encode(buf, payload.vivos());
                ByteBufCodecs.VAR_INT.encode(buf, payload.totalJugadores());
                ByteBufCodecs.VAR_INT.encode(buf, payload.salaActual());
                ByteBufCodecs.VAR_INT.encode(buf, payload.totalSalas());
                buf.writeBoolean(payload.enfocarCamara());
                List<EstadoJugador> list = payload.jugadores();
                int count = list == null ? 0 : Math.min(20, list.size());
                ByteBufCodecs.VAR_INT.encode(buf, count);
                for (int i = 0; i < count; i++) {
                    EstadoJugador e = list.get(i);
                    buf.writeLong(e.playerId().getMostSignificantBits());
                    buf.writeLong(e.playerId().getLeastSignificantBits());
                    buf.writeDouble(e.px());
                    buf.writeDouble(e.py());
                    buf.writeDouble(e.pz());
                    ByteBufCodecs.VAR_INT.encode(buf, e.eleccion());
                    ByteBufCodecs.VAR_INT.encode(buf, e.resultado());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double hostX = buf.readDouble();
                double hostY = buf.readDouble();
                double hostZ = buf.readDouble();
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int duracionMs = ByteBufCodecs.VAR_INT.decode(buf);
                int ronda = ByteBufCodecs.VAR_INT.decode(buf);
                int tier = ByteBufCodecs.VAR_INT.decode(buf);
                int vivos = ByteBufCodecs.VAR_INT.decode(buf);
                int totalJugadores = ByteBufCodecs.VAR_INT.decode(buf);
                int salaActual = Math.max(1, ByteBufCodecs.VAR_INT.decode(buf));
                int totalSalas = Math.max(1, ByteBufCodecs.VAR_INT.decode(buf));
                boolean enfocarCamara = buf.readBoolean();
                int count = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<EstadoJugador> list;
                if (count == 0) {
                    list = List.of();
                } else {
                    List<EstadoJugador> tmp = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        double px = buf.readDouble();
                        double py = buf.readDouble();
                        double pz = buf.readDouble();
                        int eleccion = ByteBufCodecs.VAR_INT.decode(buf);
                        int resultado = ByteBufCodecs.VAR_INT.decode(buf);
                        tmp.add(new EstadoJugador(new UUID(msb, lsb), px, py, pz, eleccion, resultado));
                    }
                    list = Collections.unmodifiableList(tmp);
                }
                return new LugoDiceSyncPayload(
                        active,
                        dimensionId,
                        hostX,
                        hostY,
                        hostZ,
                        fase,
                        duracionMs,
                        ronda,
                        tier,
                        vivos,
                        totalJugadores,
                        salaActual,
                        totalSalas,
                        enfocarCamara,
                        list
                );
            }
    );

    public static LugoDiceSyncPayload inactivo() {
        return new LugoDiceSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D,
                FASE_INACTIVO, 0, 0, 1, 0, 0, 1, 1, false,
                List.of()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
