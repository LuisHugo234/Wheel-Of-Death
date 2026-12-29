package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record CalizSangreSyncPayload(
        boolean active,
        float progresoGlobal,
        float metaGlobal,
        float tuAporte,
        float minimoPersonal,
        boolean evaporando,
        boolean sellado,
        boolean quebrado,
        int tiempoRestanteTicks,
        float ultimoGolpeDelta,
        List<TopEntry> top3
) implements CustomPacketPayload {

    public record TopEntry(String nombre, float corazones) {
    }

    public static final CustomPacketPayload.Type<CalizSangreSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("caliz_sangre_sync"));

    public static CalizSangreSyncPayload inactivo() {
        return new CalizSangreSyncPayload(
                false, 0.0f, 1.0f, 0.0f, 0.0f,
                false, false, false, 0, 0.0f, List.of()
        );
    }

    public static final StreamCodec<ByteBuf, CalizSangreSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CalizSangreSyncPayload decode(ByteBuf buf) {
            boolean active = buf.readBoolean();
            float progresoGlobal = buf.readFloat();
            float metaGlobal = buf.readFloat();
            float tuAporte = buf.readFloat();
            float minimoPersonal = buf.readFloat();
            boolean evaporando = buf.readBoolean();
            boolean sellado = buf.readBoolean();
            boolean quebrado = buf.readBoolean();
            int tiempoRestanteTicks = ByteBufCodecs.VAR_INT.decode(buf);
            float ultimoGolpeDelta = buf.readFloat();
            int count = Math.clamp(ByteBufCodecs.VAR_INT.decode(buf), 0, 3);
            List<TopEntry> top3 = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                String nombre = ByteBufCodecs.STRING_UTF8.decode(buf);
                float corazones = buf.readFloat();
                top3.add(new TopEntry(nombre, corazones));
            }
            return new CalizSangreSyncPayload(
                    active,
                    progresoGlobal,
                    metaGlobal,
                    tuAporte,
                    minimoPersonal,
                    evaporando,
                    sellado,
                    quebrado,
                    tiempoRestanteTicks,
                    ultimoGolpeDelta,
                    top3
            );
        }

        @Override
        public void encode(ByteBuf buf, CalizSangreSyncPayload value) {
            buf.writeBoolean(value.active());
            buf.writeFloat(value.progresoGlobal());
            buf.writeFloat(value.metaGlobal());
            buf.writeFloat(value.tuAporte());
            buf.writeFloat(value.minimoPersonal());
            buf.writeBoolean(value.evaporando());
            buf.writeBoolean(value.sellado());
            buf.writeBoolean(value.quebrado());
            ByteBufCodecs.VAR_INT.encode(buf, value.tiempoRestanteTicks());
            buf.writeFloat(value.ultimoGolpeDelta());
            List<TopEntry> list = value.top3() != null ? value.top3() : List.of();
            int count = Math.min(3, list.size());
            ByteBufCodecs.VAR_INT.encode(buf, count);
            for (int i = 0; i < count; i++) {
                TopEntry entry = list.get(i);
                ByteBufCodecs.STRING_UTF8.encode(buf, entry.nombre() != null ? entry.nombre() : "");
                buf.writeFloat(entry.corazones());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
