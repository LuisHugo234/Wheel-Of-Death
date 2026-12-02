package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OguhMeteoroPayload(
        boolean limpiarTodo,
        String dimensionId,
        double startX,
        double startY,
        double startZ,
        double impactX,
        double impactY,
        double impactZ,
        float radius,
        int warningMs,
        int fireMs
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OguhMeteoroPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("oguh_meteoro"));

    public static OguhMeteoroPayload limpiar() {
        return new OguhMeteoroPayload(true, "", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0f, 0, 0);
    }

    public static final StreamCodec<ByteBuf, OguhMeteoroPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OguhMeteoroPayload decode(ByteBuf buf) {
            boolean limpiar = buf.readBoolean();
            String dim = ByteBufCodecs.STRING_UTF8.decode(buf);
            double sx = buf.readDouble();
            double sy = buf.readDouble();
            double sz = buf.readDouble();
            double ix = buf.readDouble();
            double iy = buf.readDouble();
            double iz = buf.readDouble();
            float rad = buf.readFloat();
            int warn = ByteBufCodecs.VAR_INT.decode(buf);
            int fire = ByteBufCodecs.VAR_INT.decode(buf);
            return new OguhMeteoroPayload(limpiar, dim, sx, sy, sz, ix, iy, iz, rad, warn, fire);
        }

        @Override
        public void encode(ByteBuf buf, OguhMeteoroPayload value) {
            buf.writeBoolean(value.limpiarTodo());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.dimensionId() != null ? value.dimensionId() : "");
            buf.writeDouble(value.startX());
            buf.writeDouble(value.startY());
            buf.writeDouble(value.startZ());
            buf.writeDouble(value.impactX());
            buf.writeDouble(value.impactY());
            buf.writeDouble(value.impactZ());
            buf.writeFloat(value.radius());
            ByteBufCodecs.VAR_INT.encode(buf, value.warningMs());
            ByteBufCodecs.VAR_INT.encode(buf, value.fireMs());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
