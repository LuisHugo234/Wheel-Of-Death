package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ImpactoEscudoPayload(
        int defenderEntityId,
        int sourceWitchEntityId,
        float hitDirX,
        float hitDirY,
        float hitDirZ
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ImpactoEscudoPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("impacto_escudo"));

    public static final StreamCodec<FriendlyByteBuf, ImpactoEscudoPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.defenderEntityId());
                buf.writeVarInt(payload.sourceWitchEntityId());
                buf.writeFloat(payload.hitDirX());
                buf.writeFloat(payload.hitDirY());
                buf.writeFloat(payload.hitDirZ());
            },
            buf -> new ImpactoEscudoPayload(
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat()
            )
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
