package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record MomentoOguhRetoSyncPayload(
        boolean activo,
        String retoId,
        String titulo,
        String regla,
        String faseTexto,
        int segundosRestantes,
        int segundosTotalesFase,
        boolean cumpliendo,
        String estadoJugador,
        boolean mostrarTarjetaJugador,
        String etiquetaTarjeta,
        UUID objetivoUuid,
        String objetivoNombre,
        int objetivoX,
        int objetivoY,
        int objetivoZ,
        boolean tieneZonaSegura,
        double santuarioX,
        double santuarioY,
        double santuarioZ,
        float santuarioRadio
) implements CustomPacketPayload {

    private static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static MomentoOguhRetoSyncPayload inactivo() {
        return new MomentoOguhRetoSyncPayload(
                false, "", "", "", "", 0, 0, true, "",
                false, "", EMPTY_UUID, "", 0, 0, 0,
                false, 0.0, 0.0, 0.0, 0.0f
        );
    }

    public static final CustomPacketPayload.Type<MomentoOguhRetoSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("momento_oguh_reto_sync"));

    public static final StreamCodec<ByteBuf, MomentoOguhRetoSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public MomentoOguhRetoSyncPayload decode(ByteBuf buf) {
            boolean activo = buf.readBoolean();
            String retoId = ByteBufCodecs.STRING_UTF8.decode(buf);
            String titulo = ByteBufCodecs.STRING_UTF8.decode(buf);
            String regla = ByteBufCodecs.STRING_UTF8.decode(buf);
            String faseTexto = ByteBufCodecs.STRING_UTF8.decode(buf);
            int segRest = ByteBufCodecs.VAR_INT.decode(buf);
            int segTot = ByteBufCodecs.VAR_INT.decode(buf);
            boolean cumpliendo = buf.readBoolean();
            String estado = ByteBufCodecs.STRING_UTF8.decode(buf);
            boolean mostrarTarjeta = buf.readBoolean();
            String etiquetaTarjeta = ByteBufCodecs.STRING_UTF8.decode(buf);
            UUID objUuid = UUIDUtil.STREAM_CODEC.decode(buf);
            String objNombre = ByteBufCodecs.STRING_UTF8.decode(buf);
            int ox = ByteBufCodecs.VAR_INT.decode(buf);
            int oy = ByteBufCodecs.VAR_INT.decode(buf);
            int oz = ByteBufCodecs.VAR_INT.decode(buf);
            boolean tieneZona = buf.readBoolean();
            double sx = buf.readDouble();
            double sy = buf.readDouble();
            double sz = buf.readDouble();
            float sRad = buf.readFloat();
            return new MomentoOguhRetoSyncPayload(
                    activo, retoId, titulo, regla, faseTexto, segRest, segTot, cumpliendo, estado,
                    mostrarTarjeta, etiquetaTarjeta, objUuid, objNombre, ox, oy, oz,
                    tieneZona, sx, sy, sz, sRad
            );
        }

        @Override
        public void encode(ByteBuf buf, MomentoOguhRetoSyncPayload v) {
            buf.writeBoolean(v.activo());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.retoId());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.titulo());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.regla());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.faseTexto());
            ByteBufCodecs.VAR_INT.encode(buf, v.segundosRestantes());
            ByteBufCodecs.VAR_INT.encode(buf, v.segundosTotalesFase());
            buf.writeBoolean(v.cumpliendo());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.estadoJugador());
            buf.writeBoolean(v.mostrarTarjetaJugador());
            ByteBufCodecs.STRING_UTF8.encode(buf, v.etiquetaTarjeta());
            UUIDUtil.STREAM_CODEC.encode(buf, v.objetivoUuid() != null ? v.objetivoUuid() : EMPTY_UUID);
            ByteBufCodecs.STRING_UTF8.encode(buf, v.objetivoNombre());
            ByteBufCodecs.VAR_INT.encode(buf, v.objetivoX());
            ByteBufCodecs.VAR_INT.encode(buf, v.objetivoY());
            ByteBufCodecs.VAR_INT.encode(buf, v.objetivoZ());
            buf.writeBoolean(v.tieneZonaSegura());
            buf.writeDouble(v.santuarioX());
            buf.writeDouble(v.santuarioY());
            buf.writeDouble(v.santuarioZ());
            buf.writeFloat(v.santuarioRadio());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
