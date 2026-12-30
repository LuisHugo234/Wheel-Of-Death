package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record TornadosAbismoSyncPayload(
        boolean active,
        int fase,
        float intensidad01,
        boolean dentroDelBunker,
        boolean enNether,
        int bunkerX,
        int bunkerZ,
        int tiempoRestanteTicks,
        List<TornadoData> tornados
) implements CustomPacketPayload {

    public record TornadoData(
            int id,
            double x,
            double y,
            double z,
            float baseRadius,
            float height,
            float spinPhase,
            int debrisRgb,
            boolean lightningFlash
    ) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_TORMENTA = 1;
    public static final int FASE_SELLANDO = 2;
    public static final int FASE_MEGA_CICLON = 3;

    public static final CustomPacketPayload.Type<TornadosAbismoSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("tornados_abismo_sync"));

    public static TornadosAbismoSyncPayload inactivo() {
        return new TornadosAbismoSyncPayload(
                false, FASE_INACTIVO, 0.0f, false, false, 0, 0, 0, List.of()
        );
    }

    public static final StreamCodec<ByteBuf, TornadosAbismoSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TornadosAbismoSyncPayload decode(ByteBuf buf) {
            boolean active = buf.readBoolean();
            int fase = ByteBufCodecs.VAR_INT.decode(buf);
            float intensidad01 = buf.readFloat();
            boolean dentroDelBunker = buf.readBoolean();
            boolean enNether = buf.readBoolean();
            int bunkerX = ByteBufCodecs.VAR_INT.decode(buf);
            int bunkerZ = ByteBufCodecs.VAR_INT.decode(buf);
            int tiempoRestanteTicks = ByteBufCodecs.VAR_INT.decode(buf);
            int count = Math.clamp(ByteBufCodecs.VAR_INT.decode(buf), 0, 4);
            List<TornadoData> list = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                int id = ByteBufCodecs.VAR_INT.decode(buf);
                double x = buf.readDouble();
                double y = buf.readDouble();
                double z = buf.readDouble();
                float baseRadius = buf.readFloat();
                float height = buf.readFloat();
                float spinPhase = buf.readFloat();
                int debrisRgb = buf.readInt();
                boolean lightningFlash = buf.readBoolean();
                list.add(new TornadoData(id, x, y, z, baseRadius, height, spinPhase, debrisRgb, lightningFlash));
            }
            return new TornadosAbismoSyncPayload(
                    active, fase, intensidad01, dentroDelBunker, enNether,
                    bunkerX, bunkerZ, tiempoRestanteTicks, list
            );
        }

        @Override
        public void encode(ByteBuf buf, TornadosAbismoSyncPayload value) {
            buf.writeBoolean(value.active());
            ByteBufCodecs.VAR_INT.encode(buf, value.fase());
            buf.writeFloat(value.intensidad01());
            buf.writeBoolean(value.dentroDelBunker());
            buf.writeBoolean(value.enNether());
            ByteBufCodecs.VAR_INT.encode(buf, value.bunkerX());
            ByteBufCodecs.VAR_INT.encode(buf, value.bunkerZ());
            ByteBufCodecs.VAR_INT.encode(buf, value.tiempoRestanteTicks());
            List<TornadoData> list = value.tornados() != null ? value.tornados() : List.of();
            int count = Math.min(4, list.size());
            ByteBufCodecs.VAR_INT.encode(buf, count);
            for (int i = 0; i < count; i++) {
                TornadoData t = list.get(i);
                ByteBufCodecs.VAR_INT.encode(buf, t.id());
                buf.writeDouble(t.x());
                buf.writeDouble(t.y());
                buf.writeDouble(t.z());
                buf.writeFloat(t.baseRadius());
                buf.writeFloat(t.height());
                buf.writeFloat(t.spinPhase());
                buf.writeInt(t.debrisRgb());
                buf.writeBoolean(t.lightningFlash());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
