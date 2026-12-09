package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ParasitoSculkKeyPayload(int keyIndex) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParasitoSculkKeyPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("parasito_sculk_key"));

    public static final StreamCodec<ByteBuf, ParasitoSculkKeyPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> ByteBufCodecs.VAR_INT.encode(buf, payload.keyIndex()),
            buf -> new ParasitoSculkKeyPayload(ByteBufCodecs.VAR_INT.decode(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
