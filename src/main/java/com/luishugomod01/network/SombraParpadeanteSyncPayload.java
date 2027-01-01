package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SombraParpadeanteSyncPayload(
        int targetEndermanId,
        boolean silencioSepulcral
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SombraParpadeanteSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("sombra_parpadeante_sync"));

    public static final StreamCodec<ByteBuf, SombraParpadeanteSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeInt(payload.targetEndermanId());
                buf.writeBoolean(payload.silencioSepulcral());
            },
            buf -> new SombraParpadeanteSyncPayload(
                    buf.readInt(),
                    buf.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
