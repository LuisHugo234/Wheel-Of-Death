package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record LugoDiceAccionPayload(int bandera) implements CustomPacketPayload {

    public static final int BANDERA_BLANCA = 1;
    public static final int BANDERA_ROJA = 2;

    public static final CustomPacketPayload.Type<LugoDiceAccionPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("lugo_dice_accion"));

    public static final StreamCodec<ByteBuf, LugoDiceAccionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> ByteBufCodecs.VAR_INT.encode(buf, payload.bandera()),
            buf -> new LugoDiceAccionPayload(ByteBufCodecs.VAR_INT.decode(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
