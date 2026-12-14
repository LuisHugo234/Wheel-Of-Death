package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record MomentoLugoAnuncioPayload(
        boolean active,
        int duracionTicks,
        long seed,
        List<UUID> jugadoresPool
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MomentoLugoAnuncioPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("momento_lugo_anuncio"));

    public static final StreamCodec<ByteBuf, MomentoLugoAnuncioPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionTicks());
                buf.writeLong(payload.seed());
                List<UUID> lista = payload.jugadoresPool() == null ? List.of() : payload.jugadoresPool();
                ByteBufCodecs.VAR_INT.encode(buf, lista.size());
                for (UUID uuid : lista) {
                    buf.writeLong(uuid.getMostSignificantBits());
                    buf.writeLong(uuid.getLeastSignificantBits());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                int duracionTicks = ByteBufCodecs.VAR_INT.decode(buf);
                long seed = buf.readLong();
                int count = ByteBufCodecs.VAR_INT.decode(buf);
                List<UUID> pool = new ArrayList<>(Math.max(0, count));
                for (int i = 0; i < count; i++) {
                    long most = buf.readLong();
                    long least = buf.readLong();
                    pool.add(new UUID(most, least));
                }
                return new MomentoLugoAnuncioPayload(active, duracionTicks, seed, pool);
            }
    );

    public static MomentoLugoAnuncioPayload inactivo() {
        return new MomentoLugoAnuncioPayload(false, 0, 0L, List.of());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
