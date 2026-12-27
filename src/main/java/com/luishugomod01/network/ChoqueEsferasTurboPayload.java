package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ChoqueEsferasTurboPayload(float dirX, float dirZ) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChoqueEsferasTurboPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("choque_esferas_turbo"));

    public static final StreamCodec<ByteBuf, ChoqueEsferasTurboPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeFloat(p.dirX());
                buf.writeFloat(p.dirZ());
            },
            buf -> new ChoqueEsferasTurboPayload(buf.readFloat(), buf.readFloat())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
