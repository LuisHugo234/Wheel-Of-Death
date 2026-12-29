package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CalizSangreOrbePayload(
        String dimensionId,
        double x,
        double y,
        double z,
        float corazones,
        boolean golpeLocal,
        float llenadoRatio
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CalizSangreOrbePayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("caliz_sangre_orbe"));

    public static final StreamCodec<ByteBuf, CalizSangreOrbePayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CalizSangreOrbePayload decode(ByteBuf buf) {
            String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float corazones = buf.readFloat();
            boolean golpeLocal = buf.readBoolean();
            float llenadoRatio = buf.readFloat();
            return new CalizSangreOrbePayload(dimensionId, x, y, z, corazones, golpeLocal, llenadoRatio);
        }

        @Override
        public void encode(ByteBuf buf, CalizSangreOrbePayload value) {
            ByteBufCodecs.STRING_UTF8.encode(buf, value.dimensionId() != null ? value.dimensionId() : "");
            buf.writeDouble(value.x());
            buf.writeDouble(value.y());
            buf.writeDouble(value.z());
            buf.writeFloat(value.corazones());
            buf.writeBoolean(value.golpeLocal());
            buf.writeFloat(value.llenadoRatio());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
