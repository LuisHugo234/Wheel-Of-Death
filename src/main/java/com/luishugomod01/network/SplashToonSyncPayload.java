package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SplashToonSyncPayload(
        boolean active,
        String dimensionId,
        double arenaCenterX,
        double arenaCenterY,
        double arenaCenterZ,
        int fase,
        int duracionMs,
        boolean powerUpActivo,
        double powerUpX,
        double powerUpY,
        double powerUpZ,
        int porcentajeNaranja,
        int porcentajeCian,
        int equipoGanador,
        boolean enfocarCamara
) implements CustomPacketPayload {

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_JUGANDO = 1;
    public static final int FASE_CONTEO_FINAL = 2;
    public static final int FASE_REVELACION_GANADOR = 3;

    public static final int GANADOR_EMPATE = 0;
    public static final int GANADOR_NARANJA = 1;
    public static final int GANADOR_CIAN = 2;

    public static final CustomPacketPayload.Type<SplashToonSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("splashtoon_sync"));

    public static final StreamCodec<ByteBuf, SplashToonSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.dimensionId() == null ? "" : payload.dimensionId());
                buf.writeDouble(payload.arenaCenterX());
                buf.writeDouble(payload.arenaCenterY());
                buf.writeDouble(payload.arenaCenterZ());
                ByteBufCodecs.VAR_INT.encode(buf, payload.fase());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionMs());
                buf.writeBoolean(payload.powerUpActivo());
                buf.writeDouble(payload.powerUpX());
                buf.writeDouble(payload.powerUpY());
                buf.writeDouble(payload.powerUpZ());
                ByteBufCodecs.VAR_INT.encode(buf, payload.porcentajeNaranja());
                ByteBufCodecs.VAR_INT.encode(buf, payload.porcentajeCian());
                ByteBufCodecs.VAR_INT.encode(buf, payload.equipoGanador());
                buf.writeBoolean(payload.enfocarCamara());
            },
            buf -> new SplashToonSyncPayload(
                    buf.readBoolean(),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    buf.readBoolean(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    buf.readBoolean()
            )
    );

    public static SplashToonSyncPayload inactivo() {
        return new SplashToonSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D,
                FASE_INACTIVO, 0,
                false, 0.0D, 0.0D, 0.0D,
                0, 0, GANADOR_EMPATE, false
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
