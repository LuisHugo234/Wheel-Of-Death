package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OndaSueloPayload(
        String dimensionId,
        double x,
        double y,
        double z,
        float startRadius,
        float maxRadius,
        int durationMs,
        int rgbColor
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OndaSueloPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("onda_suelo"));

    public static final StreamCodec<FriendlyByteBuf, OndaSueloPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.dimensionId());
                buf.writeDouble(payload.x());
                buf.writeDouble(payload.y());
                buf.writeDouble(payload.z());
                buf.writeFloat(payload.startRadius());
                buf.writeFloat(payload.maxRadius());
                buf.writeVarInt(payload.durationMs());
                buf.writeInt(payload.rgbColor());
            },
            buf -> new OndaSueloPayload(
                    buf.readUtf(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readVarInt(),
                    buf.readInt()
            )
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
