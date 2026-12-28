package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PescaTesorosLanzarPayload(float power01, float aimYawDeg) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PescaTesorosLanzarPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("pesca_tesoros_lanzar"));

    public static final StreamCodec<ByteBuf, PescaTesorosLanzarPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeFloat(p.power01());
                buf.writeFloat(p.aimYawDeg());
            },
            buf -> new PescaTesorosLanzarPayload(buf.readFloat(), buf.readFloat())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
