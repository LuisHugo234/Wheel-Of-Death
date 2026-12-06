package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ConejismoInvertSyncPayload(int durationTicks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ConejismoInvertSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("conejismo_invert"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConejismoInvertSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> buf.writeVarInt(value.durationTicks()),
            buf -> new ConejismoInvertSyncPayload(buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
