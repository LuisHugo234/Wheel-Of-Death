package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SillasLocasSentarsePayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SillasLocasSentarsePayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("sillas_locas_sentarse"));

    public static final StreamCodec<ByteBuf, SillasLocasSentarsePayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
            },
            buf -> new SillasLocasSentarsePayload()
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
