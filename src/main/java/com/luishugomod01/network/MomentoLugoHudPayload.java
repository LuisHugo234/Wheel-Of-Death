package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MomentoLugoHudPayload(
        boolean active,
        int fase,
        String titulo,
        String subtitulo,
        int segundosRestantes,
        int segundosTotales,
        int inscritosOVivos,
        int cupoOMaximo,
        int acentoRgb
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MomentoLugoHudPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("momento_lugo_hud"));

    public static final StreamCodec<ByteBuf, MomentoLugoHudPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.VAR_INT.encode(buf, payload.fase());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.titulo() == null ? "" : payload.titulo());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.subtitulo() == null ? "" : payload.subtitulo());
                ByteBufCodecs.VAR_INT.encode(buf, payload.segundosRestantes());
                ByteBufCodecs.VAR_INT.encode(buf, payload.segundosTotales());
                ByteBufCodecs.VAR_INT.encode(buf, payload.inscritosOVivos());
                ByteBufCodecs.VAR_INT.encode(buf, payload.cupoOMaximo());
                ByteBufCodecs.VAR_INT.encode(buf, payload.acentoRgb());
            },
            buf -> new MomentoLugoHudPayload(
                    buf.readBoolean(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf)
            )
    );

    public static MomentoLugoHudPayload inactivo() {
        return new MomentoLugoHudPayload(false, 0, "", "", 0, 1, 0, 0, 0xF5B82E);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
