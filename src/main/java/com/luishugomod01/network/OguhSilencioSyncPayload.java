package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OguhSilencioSyncPayload(
        boolean activo,
        float ruidoPct,
        boolean haciendoRuido,
        boolean silencioSeguro,
        String detalleRuido
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OguhSilencioSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("oguh_silencio_sync"));

    public static OguhSilencioSyncPayload inactivo() {
        return new OguhSilencioSyncPayload(false, 0.0f, false, true, "");
    }

    public static final StreamCodec<ByteBuf, OguhSilencioSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OguhSilencioSyncPayload decode(ByteBuf buf) {
            boolean act = buf.readBoolean();
            float pct = buf.readFloat();
            boolean haciendo = buf.readBoolean();
            boolean seguro = buf.readBoolean();
            String det = ByteBufCodecs.STRING_UTF8.decode(buf);
            return new OguhSilencioSyncPayload(act, pct, haciendo, seguro, det);
        }

        @Override
        public void encode(ByteBuf buf, OguhSilencioSyncPayload value) {
            buf.writeBoolean(value.activo());
            buf.writeFloat(value.ruidoPct());
            buf.writeBoolean(value.haciendoRuido());
            buf.writeBoolean(value.silencioSeguro());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.detalleRuido() != null ? value.detalleRuido() : "");
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
