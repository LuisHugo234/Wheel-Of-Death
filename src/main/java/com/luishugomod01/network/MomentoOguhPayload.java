package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MomentoOguhPayload(String accion) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MomentoOguhPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("momento_oguh"));

    public static final StreamCodec<ByteBuf, MomentoOguhPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MomentoOguhPayload::accion,
            MomentoOguhPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
