package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ParasitoSculkSyncPayload(
        boolean active,
        int parasitoEntityId,
        String sequenceCodes,
        int currentIndex,
        boolean errorFlash,
        float steerX,
        float steerZ,
        boolean steerJump,
        float steerYawDelta
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParasitoSculkSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("parasito_sculk_sync"));

    public static final StreamCodec<ByteBuf, ParasitoSculkSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.VAR_INT.encode(buf, payload.parasitoEntityId());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.sequenceCodes() == null ? "" : payload.sequenceCodes());
                ByteBufCodecs.VAR_INT.encode(buf, payload.currentIndex());
                buf.writeBoolean(payload.errorFlash());
                buf.writeFloat(payload.steerX());
                buf.writeFloat(payload.steerZ());
                buf.writeBoolean(payload.steerJump());
                buf.writeFloat(payload.steerYawDelta());
            },
            buf -> new ParasitoSculkSyncPayload(
                    buf.readBoolean(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    buf.readBoolean(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readBoolean(),
                    buf.readFloat()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
