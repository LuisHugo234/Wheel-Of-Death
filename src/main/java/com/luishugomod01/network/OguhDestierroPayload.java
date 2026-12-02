package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record OguhDestierroPayload(
        UUID jugadorUuid,
        String nombreJugador,
        String dimensionId,
        double x,
        double y,
        double z,
        int durationMs,
        boolean cancelar
) implements CustomPacketPayload {

    private static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static final CustomPacketPayload.Type<OguhDestierroPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("oguh_destierro"));

    public static final StreamCodec<ByteBuf, OguhDestierroPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OguhDestierroPayload decode(ByteBuf buf) {
            UUID uuid = UUIDUtil.STREAM_CODEC.decode(buf);
            String nombre = ByteBufCodecs.STRING_UTF8.decode(buf);
            String dim = ByteBufCodecs.STRING_UTF8.decode(buf);
            double px = buf.readDouble();
            double py = buf.readDouble();
            double pz = buf.readDouble();
            int dur = ByteBufCodecs.VAR_INT.decode(buf);
            boolean canc = buf.readBoolean();
            return new OguhDestierroPayload(uuid, nombre, dim, px, py, pz, dur, canc);
        }

        @Override
        public void encode(ByteBuf buf, OguhDestierroPayload value) {
            UUIDUtil.STREAM_CODEC.encode(buf, value.jugadorUuid() != null ? value.jugadorUuid() : EMPTY_UUID);
            ByteBufCodecs.STRING_UTF8.encode(buf, value.nombreJugador() != null ? value.nombreJugador() : "");
            ByteBufCodecs.STRING_UTF8.encode(buf, value.dimensionId() != null ? value.dimensionId() : "");
            buf.writeDouble(value.x());
            buf.writeDouble(value.y());
            buf.writeDouble(value.z());
            ByteBufCodecs.VAR_INT.encode(buf, value.durationMs());
            buf.writeBoolean(value.cancelar());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
