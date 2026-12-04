package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SpectatorSwitchPayload(int delta) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SpectatorSwitchPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("spectator_switch"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpectatorSwitchPayload> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> buf.writeVarInt(value.delta()),
            buf -> new SpectatorSwitchPayload(buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
