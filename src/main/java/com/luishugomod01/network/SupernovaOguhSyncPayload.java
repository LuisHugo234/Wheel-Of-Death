package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SupernovaOguhSyncPayload(
        boolean active,
        String dimensionId,
        double starX,
        double starY,
        double starZ,
        double bunkerX,
        double bunkerY,
        double bunkerZ,
        int fase,
        int tiempoRestanteTicks,
        int tiempoTotalTicks,
        float intensidad01,
        boolean jugadorEnBunker,
        boolean compuertaCerrada
) implements CustomPacketPayload {

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_CRECIENDO = 1;
    public static final int FASE_SELLANDO = 2;
    public static final int FASE_DETONACION = 3;
    public static final int FASE_DISIPANDO = 4;

    public static final CustomPacketPayload.Type<SupernovaOguhSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("supernova_oguh_sync"));

    public static SupernovaOguhSyncPayload inactivo() {
        return new SupernovaOguhSyncPayload(
                false, "", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
                FASE_INACTIVO, 0, 0, 0.0f, false, false
        );
    }

    public static final StreamCodec<ByteBuf, SupernovaOguhSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SupernovaOguhSyncPayload decode(ByteBuf buf) {
            boolean active = buf.readBoolean();
            String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
            double starX = buf.readDouble();
            double starY = buf.readDouble();
            double starZ = buf.readDouble();
            double bunkerX = buf.readDouble();
            double bunkerY = buf.readDouble();
            double bunkerZ = buf.readDouble();
            int fase = ByteBufCodecs.VAR_INT.decode(buf);
            int tiempoRestanteTicks = ByteBufCodecs.VAR_INT.decode(buf);
            int tiempoTotalTicks = ByteBufCodecs.VAR_INT.decode(buf);
            float intensidad01 = buf.readFloat();
            boolean jugadorEnBunker = buf.readBoolean();
            boolean compuertaCerrada = buf.readBoolean();
            return new SupernovaOguhSyncPayload(
                    active, dimensionId,
                    starX, starY, starZ,
                    bunkerX, bunkerY, bunkerZ,
                    fase, tiempoRestanteTicks, tiempoTotalTicks,
                    intensidad01, jugadorEnBunker, compuertaCerrada
            );
        }

        @Override
        public void encode(ByteBuf buf, SupernovaOguhSyncPayload value) {
            buf.writeBoolean(value.active());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.dimensionId() != null ? value.dimensionId() : "");
            buf.writeDouble(value.starX());
            buf.writeDouble(value.starY());
            buf.writeDouble(value.starZ());
            buf.writeDouble(value.bunkerX());
            buf.writeDouble(value.bunkerY());
            buf.writeDouble(value.bunkerZ());
            ByteBufCodecs.VAR_INT.encode(buf, value.fase());
            ByteBufCodecs.VAR_INT.encode(buf, value.tiempoRestanteTicks());
            ByteBufCodecs.VAR_INT.encode(buf, value.tiempoTotalTicks());
            buf.writeFloat(value.intensidad01());
            buf.writeBoolean(value.jugadorEnBunker());
            buf.writeBoolean(value.compuertaCerrada());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
